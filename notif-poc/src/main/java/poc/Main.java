package poc;

import java.util.Arrays;
import java.util.List;

public class Main {
    static final ServicioNotificaciones servicio = new ServicioNotificaciones();

    public static void main(String[] args) {
        System.out.println("=== POC A: pilares de POO violados en un sistema de notificaciones ===");
        abstraccion();
        encapsulamiento();
        herencia();
        polimorfismo();
    }

    // R1: no enviar a quien canceló la suscripción.
    static void abstraccion() {
        titulo("1. ABSTRACCION", "R1: no enviar a un usuario desuscrito");
        Usuario ana = new Usuario("Ana", 10);
        ana.suscrito = false;
        Notificacion porEmail = new Notificacion(ana, "Oferta");
        Notificacion porWhats = new Notificacion(ana, "Oferta");
        servicio.enviar(new Email(), porEmail);
        servicio.enviar(new WhatsApp(), porWhats);
        verificar("Email a desuscrita", !"ENTREGADA".equals(porEmail.estado));
        verificar("WhatsApp a desuscrita", !"ENTREGADA".equals(porWhats.estado));
    }

    // R2: no superar la cuota mensual. R3: no reenviar una notificación entregada.
    static void encapsulamiento() {
        titulo("2. ENCAPSULAMIENTO", "R2: no superar la cuota / R3: no reenviar una entregada");
        Usuario beto = new Usuario("Beto", 1);
        Notificacion n = new Notificacion(beto, "Tu factura");
        Email email = new Email();
        email.enviar(n);                       // usa la única notificación de la cuota
        int enviados = 1;

        n.estado = "PENDIENTE";                // cualquiera puede "resetear" el estado
        beto.usadas = 0;                       // y la cuota
        if (email.enviar(n)) enviados++;

        verificar("Entregas con cuota=1 (enviados=" + enviados + ")", enviados <= beto.cuotaMensual);
        verificar("La misma notificacion se entrego una sola vez", enviados == 1);

        // INV-02: una notificación entregada no deja de estar entregada.
        Usuario eva = new Usuario("Eva", 10);
        Notificacion factura = new Notificacion(eva, "Tu recibo");
        email.enviar(factura);
        email.enviar(factura);                 // el reenvío se rechaza bien (R3)...
        verificar("Tras rechazar el reenvio sigue ENTREGADA (estado=" + factura.estado + ")",
                "ENTREGADA".equals(factura.estado));   // ...pero el canal le cambió el estado
    }

    // R4: un SMS tiene máximo 160 caracteres.
    static void herencia() {
        titulo("3. HERENCIA", "R4: SMS maximo 160 caracteres");
        Usuario caro = new Usuario("Caro", 10);
        Sms sms = new Sms();
        Notificacion n = new Notificacion(caro, "x".repeat(120));   // SMS válido: 120 <= 160
        servicio.enviar(sms, n);
        int salieron = sms.componer(n).length();                    // incluye el pie heredado de Email
        verificar("SMS valido de 120 car. se entrega", "ENTREGADA".equals(n.estado));
        verificar("SMS entregado con <=160 car. (salieron " + salieron + ")", salieron <= 160);
    }

    // R5: el total de una campaña es la suma del costo de cada canal usado.
    static void polimorfismo() {
        titulo("4. POLIMORFISMO", "R5: total de campana = suma del costo por canal");
        List<String> enviados = Arrays.asList("EMAIL", "SMS", "WHATSAPP", "WHATSAPP");
        double esperado = 0.01 + 0.05 + 0.08 + 0.08;
        double obtenido = new CalculadoraCostos().totalCampana(enviados);
        System.out.printf("   esperado=%.2f obtenido=%.2f%n", esperado, obtenido);
        verificar("Total de campana correcto", Math.abs(esperado - obtenido) < 1e-9);
    }

    static void titulo(String pilar, String regla) {
        System.out.println();
        System.out.println("--- " + pilar + " | " + regla + " ---");
    }

    static void verificar(String que, boolean ok) {
        System.out.println("   [" + (ok ? "OK  " : "ROTA") + "] " + que);
    }
}
