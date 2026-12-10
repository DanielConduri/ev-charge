package poc;

public class Email {
    protected int limiteCaracteres() { return 10_000; }

    public String nombre() { return "EMAIL"; }

    // Contiene TODAS las reglas: suscripción, cuota, no reenviar entregada, límite de caracteres.
    public boolean enviar(Notificacion n) {
        Usuario u = n.destinatario;
        if (!u.suscrito) return fallar(n, "usuario desuscrito");
        if (u.usadas >= u.cuotaMensual) return fallar(n, "cuota agotada");
        if ("ENTREGADA".equals(n.estado)) return fallar(n, "ya fue entregada");
        if (n.mensaje.length() > 10_000) return fallar(n, "mensaje muy largo"); // límite fijo de email
        u.usadas++;
        n.estado = "ENTREGADA";
        System.out.println("   -> " + nombre() + " enviado a " + u.nombre + " (" + n.mensaje.length() + " car.)");
        return true;
    }

    protected boolean fallar(Notificacion n, String motivo) {
        n.estado = "FALLIDA";
        n.reintentos++;
        System.out.println("   -> " + nombre() + " rechazado: " + motivo);
        return false;
    }
}
