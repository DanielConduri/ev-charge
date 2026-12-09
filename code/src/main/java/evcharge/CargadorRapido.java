package evcharge;

import java.math.BigDecimal;

/**
 * Cargador de corriente continua (DC).
 *
 * VIOLACIÓN EXP-03A (Herencia): extiende CargadorLento solo para reutilizar código,
 * aunque un cargador DC "no es un" cargador AC. Hereda la lógica de conector y el tope de 22 kW,
 * y una operación que no le corresponde (cargarConCorrienteAlterna).
 */
public class CargadorRapido extends CargadorLento { // VIOLACIÓN EXP-03A

    public CargadorRapido(String id, TipoConector conector, BigDecimal potenciaMaximaKw, EstadoOperativo estado) {
        super(id, conector, potenciaMaximaKw, estado);
    }


    @Override
    public void cargarConCorrienteAlterna() {
        throw new UnsupportedOperationException("Un cargador DC no puede cargar con corriente alterna");
    }
}
