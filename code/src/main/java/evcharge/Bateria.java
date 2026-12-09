package evcharge;

import java.math.BigDecimal;

/**
 * Batería del vehículo.
 *
 * VIOLACIÓN EXP-02 (Encapsulamiento): los campos son públicos y no se validan.
 * Cualquiera puede escribir una energía mayor que la capacidad, o una capacidad negativa.
 */
public class Bateria {
    public BigDecimal capacidadKWh;       // VIOLACIÓN EXP-02
    public BigDecimal energiaActualKWh;  // VIOLACIÓN EXP-02

    public Bateria(BigDecimal capacidadKWh, BigDecimal energiaActualKWh) {
        this.capacidadKWh = capacidadKWh;
        this.energiaActualKWh = energiaActualKWh;
    }
}
