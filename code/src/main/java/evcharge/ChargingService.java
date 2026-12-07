package evcharge;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servicio de carga de la versión rota.
 * Las violaciones están marcadas con "VIOLACIÓN EXP-0X".
 */
public class ChargingService {

    private final Map<String, Vehicle> vehicles = new HashMap<>();
    // VIOLACIÓN EXP-01: los cargadores se guardan como Object porque no hay un contrato común
    private final Map<String, Object> chargers = new HashMap<>();
    private final Map<String, ChargingSession> sessions = new HashMap<>();
    private int sessionCounter = 0;

    public void reset() {
        vehicles.clear();
        chargers.clear();
        sessions.clear();
        sessionCounter = 0;
    }

    // ------------------------------------------------------------------ registro (RF-01, RF-02)

    public Vehicle registerVehicle(Vehicle v) {
        // No se valida la capacidad ni la energía (consecuencia de EXP-02)
        vehicles.put(v.id, v);
        return v;
    }

    public Object registerCharger(String type, String id, ConnectorType connector,
                                  BigDecimal maxPowerKw, OperationalStatus status) {
        Object c = switch (type) {
            case "AC" -> new ACCharger(id, connector, maxPowerKw, status);
            case "DC" -> new DCCharger(id, connector, maxPowerKw, status);
            case "WIRELESS" -> new WirelessCharger(id, connector, maxPowerKw, status);
            default -> throw new BusinessException(400, "-", "Tipo de cargador desconocido: " + type);
        };
        chargers.put(id, c);
        return c;
    }

    public Vehicle vehicle(String id) {
        Vehicle v = vehicles.get(id);
        if (v == null) throw new BusinessException(404, "RN-15", "No existe el vehículo " + id);
        return v;
    }

    public Object charger(String id) {
        Object c = chargers.get(id);
        if (c == null) throw new BusinessException(404, "RN-15", "No existe el cargador " + id);
        return c;
    }

    public ChargingSession session(String id) {
        ChargingSession s = sessions.get(id);
        if (s == null) throw new BusinessException(404, "-", "No existe la sesión " + id);
        return s;
    }

    // ------------------------------------------------------------------ compatibilidad (RF-03)

    public boolean isCompatible(Object charger, Vehicle v) {
        // VIOLACIÓN EXP-01: el servicio pregunta por tipos concretos
        if (charger instanceof ACCharger ac) return ac.isCompatibleWith(v); // incluye DCCharger por herencia (EXP-03A)
        if (charger instanceof WirelessCharger w) return w.isCompatibleWith(v);
        throw new IllegalStateException("Tipo de cargador no soportado");
    }

    // ------------------------------------------------------------------ iniciar sesión (RF-04)

    public ChargingSession startSession(String vehicleId, String chargerId, String tariff) {
        Vehicle v = vehicle(vehicleId);
        Object c = charger(chargerId);

        if (isOccupied(c)) {
            throw new BusinessException(409, "RN-02", "El cargador " + chargerId + " ya tiene una sesión activa");
        }
        if (statusOf(c) != OperationalStatus.EN_SERVICIO) {
            throw new BusinessException(409, "RN-03", "El cargador " + chargerId + " está fuera de servicio");
        }
        if (!isCompatible(c, v)) {
            throw new BusinessException(422, "RN-01", "El conector del cargador no es compatible con el vehículo");
        }
        if (v.battery.currentEnergyKWh.compareTo(v.battery.capacityKWh) >= 0) {
            throw new BusinessException(422, "RN-16", "La batería del vehículo ya está llena");
        }

        ChargingSession s = new ChargingSession("S-" + (++sessionCounter), vehicleId, chargerId, tariff);
        setOccupied(c, true);
        sessions.put(s.id, s);
        return s;
    }

    // ------------------------------------------------------------------ finalizar sesión (RF-05, RF-06)

    public ChargingSession finishSession(String sessionId, int minutes) {
        ChargingSession s = session(sessionId);
        if (s.status != SessionStatus.CARGANDO) {
            throw new BusinessException(409, "RN-13", "La sesión " + sessionId + " ya está finalizada");
        }
        if (minutes <= 0) {
            throw new BusinessException(422, "-", "Los minutos deben ser mayores que cero");
        }
        Vehicle v = vehicle(s.vehicleId);
        Object c = charger(s.chargerId);

        // VIOLACIÓN EXP-01: la potencia efectiva se calcula en el servicio, con una rama por tipo concreto
        // y un "else" por defecto que ignora el límite del cargador.
        BigDecimal power;
        if (c instanceof ACCharger ac) {
            power = ac.effectivePowerKw(v); // DCCharger entra aquí por herencia: tope de 22 kW (EXP-03A)
        } else {
            power = v.maxChargingPowerKw;   // VIOLACIÓN EXP-01: un tipo nuevo ignora el límite del cargador
        }

        BigDecimal energy = power.multiply(BigDecimal.valueOf(minutes))
                .divide(BigDecimal.valueOf(60), 3, RoundingMode.HALF_UP);

        if (c instanceof ACCharger ac) {
            energy = ac.limitEnergy(energy, v.battery);
        } else {
            energy = ((WirelessCharger) c).limitEnergy(energy, v.battery); // VIOLACIÓN EXP-03B: copia sin límite
        }

        // VIOLACIÓN EXP-02: se escribe directamente el campo público de la batería
        v.battery.currentEnergyKWh = v.battery.currentEnergyKWh.add(energy);

        s.energyDeliveredKWh = energy;
        s.cost = costOf(s.tariff, energy);
        s.status = SessionStatus.FINALIZADA;

        // VIOLACIÓN EXP-01: el servicio conoce los pasos internos de cada tipo y se olvida de los tipos nuevos
        if (c instanceof ACCharger ac) {
            ac.closeRelay();
            ac.occupied = false;
        }
        // Cualquier otro tipo (por ejemplo WirelessCharger) nunca se libera.

        return s;
    }

    // ------------------------------------------------------------------ tarifas (EXP-04)

    /**
     * VIOLACIÓN EXP-04 (Polimorfismo): el costo se decide con "if" sobre un texto
     * en vez de delegar en una política de tarifa. Un texto desconocido cobra cero sin avisar.
     */
    private BigDecimal costOf(String tariff, BigDecimal energy) {
        BigDecimal rate;
        if (tariff.equals("FLAT")) rate = new BigDecimal("0.25");
        else if (tariff.equals("NIGHT")) rate = new BigDecimal("0.15");
        else rate = BigDecimal.ZERO; // rama por defecto: TIERED, "night", etc.
        return energy.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    // ------------------------------------------------------------------ ayudas con instanceof (EXP-01)

    private boolean isOccupied(Object c) {
        if (c instanceof ACCharger ac) return ac.occupied;
        if (c instanceof WirelessCharger w) return w.occupied;
        throw new IllegalStateException();
    }

    private void setOccupied(Object c, boolean value) {
        if (c instanceof ACCharger ac) ac.occupied = value;
        else if (c instanceof WirelessCharger w) w.occupied = value;
    }

    private OperationalStatus statusOf(Object c) {
        if (c instanceof ACCharger ac) return ac.status;
        if (c instanceof WirelessCharger w) return w.status;
        throw new IllegalStateException();
    }

    /** Operación heredada que no existe en DC (EXP-03A, fallo ruidoso). */
    public void chargeUsingAc(String chargerId) {
        Object c = charger(chargerId);
        if (c instanceof ACCharger ac) {
            ac.chargeUsingAC();
        } else {
            throw new BusinessException(422, "-", "El cargador no es AC");
        }
    }

    public List<String> chargerIds() {
        return List.copyOf(chargers.keySet());
    }
}
