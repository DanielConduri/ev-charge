package evcharge;

/** Arranca la API. Uso: java -cp target/classes evcharge.Main [puerto] */
public class Main {
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        new Api(port).iniciar();
        System.out.println("EV Charge (versión rota) escuchando en http://localhost:" + port);
    }
}
