package evcharge;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** API HTTP mínima sobre el servidor del JDK. Se prueba con Postman. */
public class Api {

    private final ServicioDeCarga servicio = new ServicioDeCarga();
    private final HttpServer server;

    public Api(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", this::atender);
    }

    public void iniciar() {
        server.start();
    }

    public void detener() {
        server.stop(0);
    }

    // ---------------------------------------------------------------- enrutador

    private synchronized void atender(HttpExchange ex) throws IOException {
        int estado;
        Object body;
        try {
            String method = ex.getRequestMethod();
            String[] p = ex.getRequestURI().getPath().replaceAll("^/|/$", "").split("/");
            Map<String, Object> in = Json.parseObject(
                    new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));

            Object[] result = enrutar(method, p, in);
            estado = (int) result[0];
            body = result[1];
        } catch (ErrorDeNegocio e) {
            estado = e.httpStatus;
            body = error(e.getMessage(), e.rule);
        } catch (UnsupportedOperationException e) {
            estado = 500;
            body = error(e.getMessage(), "EXP-03");
        } catch (IllegalArgumentException | ClassCastException | NullPointerException
                 | IndexOutOfBoundsException e) {
            estado = 400;
            body = error("Solicitud inválida: revisa los campos del cuerpo JSON", "-");
        }
        byte[] bytes = Json.write(body).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(estado, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }

    private Object[] enrutar(String method, String[] p, Map<String, Object> in) {
        String a = p[0];
        int n = p.length;

        // RF-01
        if (method.equals("POST") && a.equals("vehicles") && n == 1) {
            return ok(201, vehiculoAJson(servicio.registrarVehiculo(leerVehiculo(in))));
        }
        // EXP-02: escritura directa de la batería
        if (method.equals("PUT") && a.equals("vehicles") && n == 3 && p[2].equals("battery")) {
            Vehiculo vehiculo = servicio.vehiculo(p[1]);
            if (in.containsKey("capacityKWh")) vehiculo.bateria.capacidadKWh = num(in, "capacityKWh");
            if (in.containsKey("currentEnergyKWh")) vehiculo.bateria.energiaActualKWh = num(in, "currentEnergyKWh");
            return ok(200, vehiculoAJson(vehiculo));
        }
        // RF-02
        if (method.equals("POST") && a.equals("chargers") && n == 1) {
            Object cargador = servicio.registrarCargador(str(in, "type"), str(in, "id"),
                    TipoConector.valueOf(str(in, "connector")), num(in, "maxPowerKw"),
                    EstadoOperativo.valueOf(str(in, "status")));
            return ok(201, cargadorAJson(cargador));
        }
        // RF-03
        if (method.equals("GET") && a.equals("chargers") && n == 4 && p[2].equals("compatibility")) {
            boolean ok = servicio.esCompatible(servicio.cargador(p[1]), servicio.vehiculo(p[3]));
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("chargerId", p[1]);
            m.put("vehicleId", p[3]);
            m.put("compatible", ok);
            return ok(200, m);
        }
        // EXP-03A: operación heredada
        if (method.equals("POST") && a.equals("chargers") && n == 3 && p[2].equals("charge-using-ac")) {
            servicio.cargarConCorrienteAlterna(p[1]);
            return ok(200, Map.of("message", "Carga AC realizada"));
        }
        // RF-04
        if (method.equals("POST") && a.equals("sessions") && n == 1) {
            return ok(201, sesionAJson(servicio.iniciarSesion(
                    str(in, "vehicleId"), str(in, "chargerId"), str(in, "tariff"))));
        }
        // RF-05, RF-06
        if (method.equals("POST") && a.equals("sessions") && n == 3 && p[2].equals("finish")) {
            return ok(200, sesionAJson(servicio.finalizarSesion(p[1], num(in, "minutes").intValueExact())));
        }
        throw new ErrorDeNegocio(404, "-", "Ruta no encontrada: " + method + " /" + String.join("/", p));
    }

    // ---------------------------------------------------------------- lectura y escritura de objetos

    private Vehiculo leerVehiculo(Map<String, Object> in) {
        List<TipoConector> conectores = new ArrayList<>();
        for (Object o : (List<?>) in.get("connectors")) conectores.add(TipoConector.valueOf((String) o));
        return new Vehiculo(str(in, "id"),
                new Bateria(num(in, "capacityKWh"), num(in, "currentEnergyKWh")),
                conectores, num(in, "maxChargingPowerKw"));
    }

    private Map<String, Object> vehiculoAJson(Vehiculo vehiculo) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", vehiculo.id);
        m.put("capacityKWh", vehiculo.bateria.capacidadKWh);
        m.put("currentEnergyKWh", vehiculo.bateria.energiaActualKWh);
        m.put("connectors", vehiculo.conectores);
        m.put("maxChargingPowerKw", vehiculo.potenciaMaximaVehiculoKw);
        return m;
    }

    private Map<String, Object> cargadorAJson(Object cargador) {
        Map<String, Object> m = new LinkedHashMap<>();
        if (cargador instanceof CargadorLento cargadorLento) {
            m.put("id", cargadorLento.id);
            m.put("type", cargadorLento instanceof CargadorRapido ? "DC" : "AC");
            m.put("connector", cargadorLento.conector);
            m.put("maxPowerKw", cargadorLento.potenciaMaximaKw);
            m.put("status", cargadorLento.estado);
            m.put("occupied", cargadorLento.ocupado);
        } else if (cargador instanceof CargadorInalambrico inalambrico) {
            m.put("id", inalambrico.id);
            m.put("type", "WIRELESS");
            m.put("connector", inalambrico.conector);
            m.put("maxPowerKw", inalambrico.potenciaMaximaKw);
            m.put("status", inalambrico.estado);
            m.put("occupied", inalambrico.ocupado);
        }
        return m;
    }

    private Map<String, Object> sesionAJson(SesionDeCarga sesion) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", sesion.id);
        m.put("vehicleId", sesion.idVehiculo);
        m.put("chargerId", sesion.idCargador);
        m.put("tariff", sesion.tarifa);
        m.put("status", sesion.estado);
        m.put("energyDeliveredKWh", sesion.energiaEntregadaKWh);
        m.put("cost", sesion.costo);
        return m;
    }

    private static Object[] ok(int estado, Object body) {
        return new Object[]{estado, body};
    }

    private static Map<String, Object> error(String message, String rule) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("error", message);
        m.put("rule", rule);
        return m;
    }

    private static String str(Map<String, Object> in, String key) {
        return (String) java.util.Objects.requireNonNull(in.get(key));
    }

    private static BigDecimal num(Map<String, Object> in, String key) {
        return (BigDecimal) java.util.Objects.requireNonNull(in.get(key));
    }
}
