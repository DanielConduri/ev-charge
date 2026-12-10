package poc;

// Canal nuevo. No comparte interfaz con los demás: cada canal tiene su propio método.
public class WhatsApp {
    public void mandar(Notificacion n) {
        n.estado = "ENTREGADA";
        System.out.println("   -> WHATSAPP enviado a " + n.destinatario.nombre);
    }
}
