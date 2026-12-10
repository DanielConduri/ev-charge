package poc;

import java.util.List;

public class CalculadoraCostos {

    // VIOLACIÓN (polimorfismo): en vez de que cada canal sepa su costo (canal.costo()),
    // se decide con if sobre el texto del canal. Un canal o un nombre que no está en la
    // lista cuesta 0 sin avisar.
    public double costo(String canal) {
        if (canal.equals("EMAIL")) return 0.01;
        if (canal.equals("SMS")) return 0.05;
        if (canal.equals("PUSH")) return 0.00;
        // falta "WHATSAPP" (0.08): devuelve 0 en silencio
        return 0;
    }

    public double totalCampana(List<String> canalesEnviados) {
        double total = 0;
        for (String c : canalesEnviados) total += costo(c);
        return total;
    }
}
