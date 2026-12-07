package evcharge;

import java.math.BigDecimal;

/**
 * Cargador inalámbrico.
 *
 * VIOLACIÓN EXP-03B (Herencia ausente, copy-paste): es una copia de ACCharger en vez de compartir código.
 * La lógica del límite de energía quedó duplicada y esta copia conserva el error original:
 * no limita la energía al espacio libre de la batería.
 */
public class WirelessCharger { // VIOLACIÓN EXP-03B
    public String id;
    public ConnectorType connector;
    public BigDecimal maxPowerKw;
    public OperationalStatus status;
    public boolean occupied;

    public WirelessCharger(String id, ConnectorType connector, BigDecimal maxPowerKw, OperationalStatus status) {
        this.id = id;
        this.connector = connector;
        this.maxPowerKw = maxPowerKw;
        this.status = status;
    }

    public boolean isCompatibleWith(Vehicle v) {
        return v.connectors.contains(connector);
    }

    public BigDecimal effectivePowerKw(Vehicle v) {
        return v.maxChargingPowerKw.min(maxPowerKw);
    }

    /** Copia del límite de energía con el error original (sin limitar). */
    public BigDecimal limitEnergy(BigDecimal energy, Battery battery) {
        return energy;
    }

    public void stopInduction() {
        // paso interno propio del cargador inalámbrico
    }
}
