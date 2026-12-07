package evcharge;

import java.math.BigDecimal;

/**
 * Batería del vehículo.
 *
 * VIOLACIÓN EXP-02 (Encapsulamiento): los campos son públicos y no se validan.
 * Cualquiera puede escribir una energía mayor que la capacidad, o una capacidad negativa.
 */
public class Battery {
    public BigDecimal capacityKWh;       // VIOLACIÓN EXP-02
    public BigDecimal currentEnergyKWh;  // VIOLACIÓN EXP-02

    public Battery(BigDecimal capacityKWh, BigDecimal currentEnergyKWh) {
        this.capacityKWh = capacityKWh;
        this.currentEnergyKWh = currentEnergyKWh;
    }
}
