package evcharge;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

/**
 * Servicio de carga de la versión rota.
 * Las violaciones están marcadas con "VIOLACIÓN EXP-0X".
 */
public class ServicioDeCarga {

    private final Map<String, Vehiculo> vehiculos = new HashMap<>();
    // VIOLACIÓN EXP-01: los cargadores se guardan como Object porque no hay un contrato común
    private final Map<String, Object> cargadores = new HashMap<>();
    private final Map<String, SesionDeCarga> sesiones = new HashMap<>();
    private int contadorSesiones = 0;

    // ------------------------------------------------------------------ registro (RF-01, RF-02)

    public Vehiculo registrarVehiculo(Vehiculo vehiculo) {
        // No se valida la capacidad ni la energía (consecuencia de EXP-02)
        vehiculos.put(vehiculo.id, vehiculo);
        return vehiculo;
    }

    public Object registrarCargador(String tipo, String id, TipoConector conector,
                                  BigDecimal potenciaMaximaKw, EstadoOperativo estado) {
        Object cargador = switch (tipo) {
            case "AC" -> new CargadorLento(id, conector, potenciaMaximaKw, estado);
            case "DC" -> new CargadorRapido(id, conector, potenciaMaximaKw, estado);
            case "WIRELESS" -> new CargadorInalambrico(id, conector, potenciaMaximaKw, estado);
            default -> throw new ErrorDeNegocio(400, "-", "Tipo de cargador desconocido: " + tipo);
        };
        cargadores.put(id, cargador);
        return cargador;
    }

    public Vehiculo vehiculo(String id) {
        Vehiculo vehiculo = vehiculos.get(id);
        if (vehiculo == null) throw new ErrorDeNegocio(404, "RN-15", "No existe el vehículo " + id);
        return vehiculo;
    }

    public Object cargador(String id) {
        Object cargador = cargadores.get(id);
        if (cargador == null) throw new ErrorDeNegocio(404, "RN-15", "No existe el cargador " + id);
        return cargador;
    }

    public SesionDeCarga sesion(String id) {
        SesionDeCarga sesion = sesiones.get(id);
        if (sesion == null) throw new ErrorDeNegocio(404, "-", "No existe la sesión " + id);
        return sesion;
    }

    // ------------------------------------------------------------------ compatibilidad (RF-03)

    public boolean esCompatible(Object cargador, Vehiculo vehiculo) {
        // VIOLACIÓN EXP-01: el servicio pregunta por tipos concretos
        if (cargador instanceof CargadorLento cargadorLento) return cargadorLento.esCompatibleCon(vehiculo); // incluye CargadorRapido por herencia (EXP-03A)
        if (cargador instanceof CargadorInalambrico inalambrico) return inalambrico.esCompatibleCon(vehiculo);
        throw new IllegalStateException("Tipo de cargador no soportado");
    }

    // ------------------------------------------------------------------ iniciar sesión (RF-04)

    public SesionDeCarga iniciarSesion(String idVehiculo, String idCargador, String tarifa) {
        Vehiculo vehiculo = vehiculo(idVehiculo);
        Object cargador = cargador(idCargador);

        if (estaOcupado(cargador)) {
            throw new ErrorDeNegocio(409, "RN-02", "El cargador " + idCargador + " ya tiene una sesión activa");
        }
        if (estadoDe(cargador) != EstadoOperativo.EN_SERVICIO) {
            throw new ErrorDeNegocio(409, "RN-03", "El cargador " + idCargador + " está fuera de servicio");
        }
        if (!esCompatible(cargador, vehiculo)) {
            throw new ErrorDeNegocio(422, "RN-01", "El conector del cargador no es compatible con el vehículo");
        }
        if (vehiculo.bateria.energiaActualKWh.compareTo(vehiculo.bateria.capacidadKWh) >= 0) {
            throw new ErrorDeNegocio(422, "RN-16", "La batería del vehículo ya está llena");
        }

        SesionDeCarga sesion = new SesionDeCarga("S-" + (++contadorSesiones), idVehiculo, idCargador, tarifa);
        marcarOcupado(cargador, true);
        sesiones.put(sesion.id, sesion);
        return sesion;
    }

    // ------------------------------------------------------------------ finalizar sesión (RF-05, RF-06)

    public SesionDeCarga finalizarSesion(String idSesion, int minutos) {
        SesionDeCarga sesion = sesion(idSesion);
        if (sesion.estado != EstadoSesion.CARGANDO) {
            throw new ErrorDeNegocio(409, "RN-13", "La sesión " + idSesion + " ya está finalizada");
        }
        if (minutos <= 0) {
            throw new ErrorDeNegocio(422, "-", "Los minutos deben ser mayores que cero");
        }
        Vehiculo vehiculo = vehiculo(sesion.idVehiculo);
        Object cargador = cargador(sesion.idCargador);

        // VIOLACIÓN EXP-01: la potencia efectiva se calcula en el servicio, con una rama por tipo concreto
        // y un "else" por defecto que ignora el límite del cargador.
        BigDecimal potencia;
        if (cargador instanceof CargadorLento cargadorLento) {
            potencia = cargadorLento.potenciaEfectivaKw(vehiculo); // CargadorRapido entra aquí por herencia: tope de 22 kW (EXP-03A)
        } else {
            potencia = vehiculo.potenciaMaximaVehiculoKw;   // VIOLACIÓN EXP-01: un tipo nuevo ignora el límite del cargador
        }

        BigDecimal energia = potencia.multiply(BigDecimal.valueOf(minutos))
                .divide(BigDecimal.valueOf(60), 3, RoundingMode.HALF_UP);

        if (cargador instanceof CargadorLento cargadorLento) {
            energia = cargadorLento.limitarEnergia(energia, vehiculo.bateria);
        } else {
            energia = ((CargadorInalambrico) cargador).limitarEnergia(energia, vehiculo.bateria); // VIOLACIÓN EXP-03B: copia sin límite
        }

        // VIOLACIÓN EXP-02: se escribe directamente el campo público de la batería
        vehiculo.bateria.energiaActualKWh = vehiculo.bateria.energiaActualKWh.add(energia);

        sesion.energiaEntregadaKWh = energia;
        sesion.costo = calcularCosto(sesion.tarifa, energia);
        sesion.estado = EstadoSesion.FINALIZADA;

        // VIOLACIÓN EXP-01: el servicio conoce los pasos internos de cada tipo y se olvida de los tipos nuevos
        if (cargador instanceof CargadorLento cargadorLento) {
            cargadorLento.cerrarRele();
            cargadorLento.ocupado = false;
        }
        // Cualquier otro tipo (por ejemplo CargadorInalambrico) nunca se libera.

        return sesion;
    }

    // ------------------------------------------------------------------ tarifas (EXP-04)

    /**
     * VIOLACIÓN EXP-04 (Polimorfismo): el costo se decide con "if" sobre un texto
     * en vez de delegar en una política de tarifa. Un texto desconocido cobra cero sin avisar.
     */
    private BigDecimal calcularCosto(String tarifa, BigDecimal energia) {
        BigDecimal precioPorKWh;
        if (tarifa.equals("FLAT")) precioPorKWh = new BigDecimal("0.25");
        else if (tarifa.equals("NIGHT")) precioPorKWh = new BigDecimal("0.15");
        else precioPorKWh = BigDecimal.ZERO; // rama por defecto: TIERED, "night", etc.
        return energia.multiply(precioPorKWh).setScale(2, RoundingMode.HALF_UP);
    }

    // ------------------------------------------------------------------ ayudas con instanceof (EXP-01)

    private boolean estaOcupado(Object cargador) {
        if (cargador instanceof CargadorLento cargadorLento) return cargadorLento.ocupado;
        if (cargador instanceof CargadorInalambrico inalambrico) return inalambrico.ocupado;
        throw new IllegalStateException();
    }

    private void marcarOcupado(Object cargador, boolean value) {
        if (cargador instanceof CargadorLento cargadorLento) cargadorLento.ocupado = value;
        else if (cargador instanceof CargadorInalambrico inalambrico) inalambrico.ocupado = value;
    }

    private EstadoOperativo estadoDe(Object cargador) {
        if (cargador instanceof CargadorLento cargadorLento) return cargadorLento.estado;
        if (cargador instanceof CargadorInalambrico inalambrico) return inalambrico.estado;
        throw new IllegalStateException();
    }

    /** Operación heredada que no existe en DC (EXP-03A, fallo ruidoso). */
    public void cargarConCorrienteAlterna(String idCargador) {
        Object cargador = cargador(idCargador);
        if (cargador instanceof CargadorLento cargadorLento) {
            cargadorLento.cargarConCorrienteAlterna();
        } else {
            throw new ErrorDeNegocio(422, "-", "El cargador no es AC");
        }
    }

}
