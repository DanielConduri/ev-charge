package poc;

public class Notificacion {
    // VIOLACIÓN (encapsulamiento): el estado es un String público sin transiciones controladas.
    // Se puede pasar de "ENTREGADA" a "PENDIENTE" a mano y volver a enviarla.
    public String estado = "PENDIENTE"; // PENDIENTE, ENVIADA, ENTREGADA, FALLIDA
    public int reintentos;
    public Usuario destinatario;
    public String mensaje;

    public Notificacion(Usuario destinatario, String mensaje) {
        this.destinatario = destinatario;
        this.mensaje = mensaje;
    }
}
