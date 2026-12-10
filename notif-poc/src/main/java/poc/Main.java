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
    }

    // R4: un SMS tiene máximo 160 caracteres.
    static void herencia() {
        titulo("3. HERENCIA", "R4: SMS maximo 160 caracteres");
        Usuario caro = new Usuario("Caro", 10);
        String largo = "x".repeat(300);
        Notificacion n = new Notificacion(caro, largo);
        servicio.enviar(new Sms(), n);
        verificar("SMS de 300 caracteres rechazado", !"ENTREGADA".equals(n.estado));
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
