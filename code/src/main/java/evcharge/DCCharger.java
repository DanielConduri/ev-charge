package evcharge;

import java.math.BigDecimal;

/**
 * Cargador de corriente continua (DC).
 *
 * VIOLACIÓN EXP-03A (Herencia): extiende ACCharger solo para reutilizar código,
 * aunque un cargador DC "no es un" cargador AC. Hereda la lógica de conector y el tope de 22 kW,
 * y una operación que no le corresponde (chargeUsingAC).
 */
public class DCCharger extends ACCharger { // VIOLACIÓN EXP-03A

    public DCCharger(String id, ConnectorType connector, BigDecimal maxPowerKw, OperationalStatus status) {
        super(id, connector, maxPowerKw, status);
    }

    /** Paso interno propio de DC. */
    public void negotiateHandshake() {
        // negocia con el vehículo
    }

    @Override
    public void chargeUsingAC() {
        throw new UnsupportedOperationException("Un cargador DC no puede cargar con corriente alterna");
    }
}
