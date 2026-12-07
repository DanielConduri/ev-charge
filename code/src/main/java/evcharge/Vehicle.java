package evcharge;

import java.math.BigDecimal;
import java.util.List;

/** Vehículo eléctrico. */
public class Vehicle {
    public String id;
    public String brand;
    public String model;
    public Battery battery;
    public List<ConnectorType> connectors;
    public BigDecimal maxChargingPowerKw;

    public Vehicle(String id, String brand, String model, Battery battery,
                   List<ConnectorType> connectors, BigDecimal maxChargingPowerKw) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.battery = battery;
        this.connectors = connectors;
        this.maxChargingPowerKw = maxChargingPowerKw;
    }
}
