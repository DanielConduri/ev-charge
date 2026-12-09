package evcharge;

import java.math.BigDecimal;

/**
 * Cargador inalámbrico.
 *
 * VIOLACIÓN EXP-03B (Herencia ausente, copy-paste): es una copia de CargadorLento en vez de compartir código.
 * La lógica del límite de energía quedó duplicada y esta copia conserva el error original:
 * no limita la energía al espacio libre de la batería.
 */
public class CargadorInalambrico { // VIOLACIÓN EXP-03B
    public String id;
    public TipoConector conector;
    public BigDecimal potenciaMaximaKw;
    public EstadoOperativo estado;
    public boolean ocupado;

    public CargadorInalambrico(String id, TipoConector conector, BigDecimal potenciaMaximaKw, EstadoOperativo estado) {
        this.id = id;
        this.conector = conector;
        this.potenciaMaximaKw = potenciaMaximaKw;
        this.estado = estado;
    }

    public boolean esCompatibleCon(Vehiculo vehiculo) {
        return vehiculo.conectores.contains(conector);
    }

    public BigDecimal potenciaEfectivaKw(Vehiculo vehiculo) {
        return vehiculo.potenciaMaximaVehiculoKw.min(potenciaMaximaKw);
    }

    /** Copia del límite de energía con el error original (sin limitar). */
    public BigDecimal limitarEnergia(BigDecimal energia, Bateria bateria) {
        return energia;
    }

}
