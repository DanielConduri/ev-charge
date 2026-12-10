package poc;

public class Push {
    public void notificar(Notificacion n) {
        n.destinatario.usadas++;
        n.estado = "ENTREGADA";
        System.out.println("   -> PUSH enviado a " + n.destinatario.nombre);
    }
}
