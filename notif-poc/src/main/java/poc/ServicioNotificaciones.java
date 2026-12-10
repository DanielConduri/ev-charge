package poc;

public class ServicioNotificaciones {

    // VIOLACIÓN (abstracción): no existe un concepto "Canal". El servicio recibe Object
    // y conoce los detalles de cada clase con instanceof. Las reglas de negocio quedan
    // repartidas; el canal que no está en la lista cae en el else y se envía SIN validar.
    public void enviar(Object canal, Notificacion n) {
        if (canal instanceof Email) {          // también atrapa a Sms (hereda de Email)
            ((Email) canal).enviar(n);
        } else if (canal instanceof Push) {
            if (!n.destinatario.suscrito) { System.out.println("   -> PUSH rechazado: usuario desuscrito"); return; }
            ((Push) canal).notificar(n);
        } else {
            // WhatsApp llegó después y nadie agregó su rama: se envía directo.
            ((WhatsApp) canal).mandar(n);
        }
    }
}
