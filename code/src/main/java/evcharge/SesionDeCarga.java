package evcharge;

import java.math.BigDecimal;

/**
 * Sesión de carga.
 *
 * VIOLACIÓN EXP-02 (Encapsulamiento): estado y energía públicos, sin métodos de transición.
 */
public class SesionDeCarga {
    public String id;
    public String idVehiculo;
    public String idCargador;
    public String tarifa;                 // texto libre, ver EXP-04
    public EstadoSesion estado;          // VIOLACIÓN EXP-02
    public BigDecimal energiaEntregadaKWh; // VIOLACIÓN EXP-02
    public BigDecimal costo;

    public SesionDeCarga(String id, String idVehiculo, String idCargador, String tarifa) {
        this.id = id;
        this.idVehiculo = idVehiculo;
        this.idCargador = idCargador;
        this.tarifa = tarifa;
        this.estado = EstadoSesion.CARGANDO;
        this.energiaEntregadaKWh = BigDecimal.ZERO;
        this.costo = BigDecimal.ZERO;
    }
}
