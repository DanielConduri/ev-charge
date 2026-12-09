package evcharge;

import java.math.BigDecimal;
import java.util.List;

/** Vehículo eléctrico. */
public class Vehiculo {
    public String id;
    public Bateria bateria;
    public List<TipoConector> conectores;
    public BigDecimal potenciaMaximaVehiculoKw;

    public Vehiculo(String id, Bateria bateria,
                   List<TipoConector> conectores, BigDecimal potenciaMaximaVehiculoKw) {
        this.id = id;
        this.bateria = bateria;
        this.conectores = conectores;
        this.potenciaMaximaVehiculoKw = potenciaMaximaVehiculoKw;
    }
}
