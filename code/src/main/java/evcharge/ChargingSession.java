package evcharge;

import java.math.BigDecimal;

/**
 * Sesión de carga.
 *
 * VIOLACIÓN EXP-02 (Encapsulamiento): estado y energía públicos, sin métodos de transición.
 */
public class ChargingSession {
    public String id;
    public String vehicleId;
    public String chargerId;
    public String tariff;                 // texto libre, ver EXP-04
    public SessionStatus status;          // VIOLACIÓN EXP-02
    public BigDecimal energyDeliveredKWh; // VIOLACIÓN EXP-02
    public BigDecimal cost;

    public ChargingSession(String id, String vehicleId, String chargerId, String tariff) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.chargerId = chargerId;
        this.tariff = tariff;
        this.status = SessionStatus.CARGANDO;
        this.energyDeliveredKWh = BigDecimal.ZERO;
        this.cost = BigDecimal.ZERO;
    }
}
