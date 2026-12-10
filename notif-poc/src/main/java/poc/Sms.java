package poc;

// VIOLACIÓN (herencia): un SMS NO "es un" Email. Se hereda solo para reutilizar enviar().
// El límite de 160 sí se respeta (limiteCaracteres() se sobrescribe y Email.enviar lo usa),
// pero Sms también hereda lo que solo tiene sentido en un correo: el pie de baja.
// Un SMS válido de 120 caracteres sale con 165 y rompe R4 sin que Sms haya hecho nada mal.
public class Sms extends Email {
    @Override
    protected int limiteCaracteres() { return 160; }
    
    @Override
    public String nombre() { return "SMS"; }
}
