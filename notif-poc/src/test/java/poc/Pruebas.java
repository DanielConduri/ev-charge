package poc;

import java.util.Arrays;
import java.util.Locale;

/**
 * Pruebas automáticas de la versión rota, sin librerías externas.
 *
 * DAÑO (se imprime DANO):    la prueba pasa ([OK]) cuando la violación produce el fallo esperado.
 * CONTROL: la prueba pasa ([OK]) cuando la regla sí se cumple en el camino sin violación.
 *
 * Termina con código 1 si alguna prueba falla.
 */
public class Pruebas {

    static final ServicioNotificaciones servicio = new ServicioNotificaciones();
    static int pasadas = 0;
    static int fallidas = 0;

    public static void main(String[] args) {
        System.out.println("=== Pruebas de notif-poc (version rota) ===");

        // EXP-01 · Abstracción · R1
        whatsAppSeEntregaAUnDesuscrito();
        emailRechazaAUnDesuscrito();
        pushNoRevisaLaCuota();

        // EXP-02 · Encapsulamiento · R2 y R3
        camposPublicosPermitenReenviarConCuotaUno();
        sinTocarLosCamposElSegundoEnvioSeRechaza();
        rechazarUnReenvioPasaUnaEntregadaAFallida();

        // EXP-03 · Herencia · R4
        smsValidoSaleConMasDe160PorElPieHeredado();
        smsDe300CaracteresSeRechaza();
        emailDeMasDe10000CaracteresSeRechaza();

        // EXP-04 · Polimorfismo · R5
        campanaConWhatsAppDaCeroSeisYNoCeroVeintidos();
        campanaSinWhatsAppSeCalculaBien();

        System.out.println();
        System.out.println("Resultado: " + pasadas + " pasadas, " + fallidas + " fallidas");
        if (fallidas > 0) System.exit(1);
    }

    // ---------- EXP-01 · Abstracción ----------

    static void whatsAppSeEntregaAUnDesuscrito() {
        Usuario u = new Usuario("Ana", 10);
        u.suscrito = false;
        Notificacion n = new Notificacion(u, "Oferta");
        servicio.enviar(new WhatsApp(), n);
        comprobar("DANO", "R1", "WhatsApp se entrega a un desuscrito", "ENTREGADA".equals(n.estado));
    }

    static void emailRechazaAUnDesuscrito() {
        Usuario u = new Usuario("Ana", 10);
        u.suscrito = false;
        Notificacion n = new Notificacion(u, "Oferta");
        servicio.enviar(new Email(), n);
        comprobar("CONTROL", "R1", "Email rechaza a un desuscrito", !"ENTREGADA".equals(n.estado));
    }

    static void pushNoRevisaLaCuota() {
        Usuario u = new Usuario("Dani", 1);
        servicio.enviar(new Push(), new Notificacion(u, "Aviso 1"));
        servicio.enviar(new Push(), new Notificacion(u, "Aviso 2"));
        comprobar("DANO", "R2", "Push no revisa la cuota (usadas=" + u.usadas + ", cuota=1)",
                u.usadas > u.cuotaMensual);
    }

    // ---------- EXP-02 · Encapsulamiento ----------

    static void camposPublicosPermitenReenviarConCuotaUno() {
        Usuario u = new Usuario("Beto", 1);
        Notificacion n = new Notificacion(u, "Tu factura");
        Email email = new Email();
        int entregas = 0;
        if (email.enviar(n)) entregas++;
        n.estado = "PENDIENTE";   // se escribe el estado desde fuera
        u.usadas = 0;             // y la cuota
        if (email.enviar(n)) entregas++;
        comprobar("DANO", "R2, R3", "Campos publicos permiten reenviar con cuota 1 (entregas=" + entregas + ")",
                entregas == 2);
    }

    static void sinTocarLosCamposElSegundoEnvioSeRechaza() {
        Usuario u = new Usuario("Beto", 1);
        Notificacion n = new Notificacion(u, "Tu factura");
        Email email = new Email();
        boolean primero = email.enviar(n);
        boolean segundo = email.enviar(n);
        comprobar("CONTROL", "R2, R3", "Sin tocar los campos, el segundo envio se rechaza",
                primero && !segundo && u.usadas == 1);
    }

    static void rechazarUnReenvioPasaUnaEntregadaAFallida() {
        Notificacion n = new Notificacion(new Usuario("Caro", 10), "Tu recibo");
        Email email = new Email();
        email.enviar(n);
        boolean segundo = email.enviar(n);
        comprobar("DANO", "R3", "Rechazar un reenvio pasa una entregada a FALLIDA (estado=" + n.estado + ")",
                !segundo && "FALLIDA".equals(n.estado));
    }

    // ---------- EXP-03 · Herencia ----------

    static void smsValidoSaleConMasDe160PorElPieHeredado() {
        Sms sms = new Sms();
        Notificacion n = new Notificacion(new Usuario("Caro", 10), "x".repeat(120));
        servicio.enviar(sms, n);
        int salieron = sms.componer(n).length();
        comprobar("DANO", "R4", "SMS valido de 120 car. sale con " + salieron + " por el pie heredado",
                "ENTREGADA".equals(n.estado) && salieron > 160);
    }

    static void smsDe300CaracteresSeRechaza() {
        Notificacion n = new Notificacion(new Usuario("Caro", 10), "x".repeat(300));
        servicio.enviar(new Sms(), n);
        comprobar("CONTROL", "R4", "SMS de 300 caracteres se rechaza (el limite propio si se usa)",
                !"ENTREGADA".equals(n.estado));
    }

    static void emailDeMasDe10000CaracteresSeRechaza() {
        Notificacion n = new Notificacion(new Usuario("Caro", 10), "x".repeat(10_001));
        servicio.enviar(new Email(), n);
        comprobar("CONTROL", "R4", "Email de mas de 10.000 caracteres se rechaza", !"ENTREGADA".equals(n.estado));
    }

    // ---------- EXP-04 · Polimorfismo ----------

    static void campanaConWhatsAppDaCeroSeisYNoCeroVeintidos() {
        double total = new CalculadoraCostos().totalCampana(Arrays.asList("EMAIL", "SMS", "WHATSAPP", "WHATSAPP"));
        comprobar("DANO", "R5", String.format(Locale.ROOT, "Campana con WhatsApp da %.2f y no 0.22", total),
                igual(total, 0.06) && !igual(total, 0.22));
    }

    static void campanaSinWhatsAppSeCalculaBien() {
        double total = new CalculadoraCostos().totalCampana(Arrays.asList("EMAIL", "SMS", "PUSH", "SMS"));
        comprobar("CONTROL", "R5", String.format(Locale.ROOT, "Campana sin WhatsApp se calcula bien (%.2f)", total),
                igual(total, 0.01 + 0.05 + 0.00 + 0.05));
    }

    // ---------- utilidades ----------

    static boolean igual(double a, double b) { return Math.abs(a - b) < 1e-9; }

    static void comprobar(String tipo, String regla, String que, boolean ok) {
        if (ok) pasadas++; else fallidas++;
        System.out.printf(Locale.ROOT, "[%s] %-7s %-6s %s%n", ok ? "OK  " : "FALLA", tipo, regla, que);
    }
}
