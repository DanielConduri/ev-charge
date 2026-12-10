package poc;

public class Usuario {
    // VIOLACIÓN (encapsulamiento): la cuota y la suscripción son públicas.
    // Cualquiera puede escribir "u.usadas = 0" y saltarse la regla de cuota.
    public String nombre;
    public boolean suscrito = true;
    public int cuotaMensual;
    public int usadas;

    public Usuario(String nombre, int cuotaMensual) {
        this.nombre = nombre;
        this.cuotaMensual = cuotaMensual;
    }
}
