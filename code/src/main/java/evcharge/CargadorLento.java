package evcharge;

import java.math.BigDecimal;

/**
 * Cargador de corriente alterna (AC).
 *
 * VIOLACIÓN EXP-01 (Abstracción): no existe un contrato común "Cargador".
 * CargadorLento, CargadorRapido y CargadorInalambrico no comparten interfaz.
 */
public class CargadorLento {
    /** Tope de potencia de un cargador AC. */
    protected static final BigDecimal LIMITE_AC_KW = new BigDecimal("22");

    public String id;
    public TipoConector conector;
    public BigDecimal potenciaMaximaKw;
    public EstadoOperativo estado;
    public boolean ocupado;

    public CargadorLento(String id, TipoConector conector, BigDecimal potenciaMaximaKw, EstadoOperativo estado) {
        this.id = id;
        this.conector = conector;
        this.potenciaMaximaKw = potenciaMaximaKw;
        this.estado = estado;
    }

    /** Lógica de conector de AC: acepta cualquier vehículo con Type 2. */
    public boolean esCompatibleCon(Vehiculo vehiculo) {
        return vehiculo.conectores.contains(TipoConector.TYPE2) || vehiculo.conectores.contains(conector);
    }

    /** Potencia efectiva con el tope de 22 kW propio de la carga AC. */
    public BigDecimal potenciaEfectivaKw(Vehiculo vehiculo) {
        return vehiculo.potenciaMaximaVehiculoKw.min(potenciaMaximaKw.min(LIMITE_AC_KW));
    }

    /** Límite de energía: no supera el espacio libre de la batería (RN-08). */
    public BigDecimal limitarEnergia(BigDecimal energia, Bateria bateria) {
        BigDecimal espacioLibre = bateria.capacidadKWh.subtract(bateria.energiaActualKWh).max(BigDecimal.ZERO);
        return energia.min(espacioLibre);
    }

    /** Paso interno del cargador AC que el servicio no debería conocer. */
    public void cerrarRele() {
        // cierra el relé del cargador
    }

    /** Operación exclusiva de carga AC. */
    public void cargarConCorrienteAlterna() {
        // carga con corriente alterna
    }
}
