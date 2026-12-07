package evcharge;

import java.math.BigDecimal;

/**
 * Cargador de corriente alterna (AC).
 *
 * VIOLACIÓN EXP-01 (Abstracción): no existe un contrato común "Charger".
 * ACCharger, DCCharger y WirelessCharger no comparten interfaz.
 */
public class ACCharger {
    /** Tope de potencia de un cargador AC. */
    protected static final BigDecimal AC_LIMIT_KW = new BigDecimal("22");

    public String id;
    public ConnectorType connector;
    public BigDecimal maxPowerKw;
    public OperationalStatus status;
    public boolean occupied;

    public ACCharger(String id, ConnectorType connector, BigDecimal maxPowerKw, OperationalStatus status) {
        this.id = id;
        this.connector = connector;
        this.maxPowerKw = maxPowerKw;
        this.status = status;
    }

    /** Lógica de conector de AC: acepta cualquier vehículo con Type 2. */
    public boolean isCompatibleWith(Vehicle v) {
        return v.connectors.contains(ConnectorType.TYPE2) || v.connectors.contains(connector);
    }

    /** Potencia efectiva con el tope de 22 kW propio de la carga AC. */
    public BigDecimal effectivePowerKw(Vehicle v) {
        return v.maxChargingPowerKw.min(maxPowerKw.min(AC_LIMIT_KW));
    }

    /** Límite de energía: no supera el espacio libre de la batería (RN-08). */
    public BigDecimal limitEnergy(BigDecimal energy, Battery battery) {
        BigDecimal free = battery.capacityKWh.subtract(battery.currentEnergyKWh).max(BigDecimal.ZERO);
        return energy.min(free);
    }

    /** Paso interno del cargador AC que el servicio no debería conocer. */
    public void closeRelay() {
        // cierra el relé del cargador
    }

    /** Operación exclusiva de carga AC. */
    public void chargeUsingAC() {
        // carga con corriente alterna
    }
}
