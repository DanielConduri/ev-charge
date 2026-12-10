package poc;

public class Email {
    protected int limiteCaracteres() { return 10_000; }

    public String nombre() { return "EMAIL"; }

    // Requisito propio del correo: todo email lleva un pie para darse de baja.
    protected String pieDeBaja() { return "\n--\nPara no recibir mas correos responde BAJA"; }

    // Texto que realmente sale por el canal: el mensaje más el pie de baja.
    public String componer(Notificacion n) { return n.mensaje + pieDeBaja(); }

    // Contiene TODAS las reglas: suscripción, cuota, no reenviar entregada, límite de caracteres.
    public boolean enviar(Notificacion n) {
        Usuario u = n.destinatario;
        if (!u.suscrito) return fallar(n, "usuario desuscrito");
        if (u.usadas >= u.cuotaMensual) return fallar(n, "cuota agotada");
        if ("ENTREGADA".equals(n.estado)) return fallar(n, "ya fue entregada");
        if (n.mensaje.length() > limiteCaracteres()) return fallar(n, "mensaje muy largo"); // cada canal su límite
        String texto = componer(n);            // se valida el mensaje, pero sale con el pie añadido
        u.usadas++;
        n.estado = "ENTREGADA";
        System.out.println("   -> " + nombre() + " enviado a " + u.nombre + " (" + texto.length() + " car.)");
        return true;
    }

    // VIOLACIÓN (encapsulamiento): Notificacion no controla sus propias transiciones de estado,
    // así que cualquier clase la escribe a su gusto. Aquí el propio canal, al rechazar el reenvío
    // de una notificación ya ENTREGADA (R3), la pasa a FALLIDA: rompe INV-02 sin que nadie lo impida.
    protected boolean fallar(Notificacion n, String motivo) {
        n.estado = "FALLIDA";
        n.reintentos++;
        System.out.println("   -> " + nombre() + " rechazado: " + motivo);
        return false;
    }
}
