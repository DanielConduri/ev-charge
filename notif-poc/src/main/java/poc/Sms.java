package poc;

// VIOLACIÓN (herencia): un SMS NO "es un" Email. Se hereda solo para reutilizar enviar().
// Sms sobrescribe limiteCaracteres() = 160, pero Email.enviar() valida con su propio
// límite fijo de 10.000, así que la regla "SMS máx. 160 caracteres" nunca se aplica.
public class Sms extends Email {
    @Override
    protected int limiteCaracteres() { return 160; }

    @Override
    public String nombre() { return "SMS"; }
}
