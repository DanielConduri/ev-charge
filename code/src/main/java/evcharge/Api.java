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

    private final ChargingService service = new ChargingService();
    private final HttpServer server;

    public Api(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", this::handle);
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(0);
    }

    // ---------------------------------------------------------------- enrutador

    private synchronized void handle(HttpExchange ex) throws IOException {
        int status;
        Object body;
        try {
            String method = ex.getRequestMethod();
            String[] p = ex.getRequestURI().getPath().replaceAll("^/|/$", "").split("/");
            Map<String, Object> in = Json.parseObject(
                    new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));

            Object[] result = route(method, p, in);
            status = (int) result[0];
            body = result[1];
        } catch (BusinessException e) {
            status = e.httpStatus;
            body = error(e.getMessage(), e.rule);
        } catch (UnsupportedOperationException e) {
            status = 500;
            body = error(e.getMessage(), "EXP-03");
        } catch (IllegalArgumentException | ClassCastException | NullPointerException
                 | IndexOutOfBoundsException e) {
            status = 400;
            body = error("Solicitud inválida: revisa los campos del cuerpo JSON", "-");
        }
        byte[] bytes = Json.write(body).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }

    private Object[] route(String method, String[] p, Map<String, Object> in) {
        String a = p[0];
        int n = p.length;

        if (method.equals("POST") && a.equals("reset") && n == 1) {
            service.reset();
            return ok(200, Map.of("message", "Estado reiniciado"));
        }
        // RF-01
        if (method.equals("POST") && a.equals("vehicles") && n == 1) {
            return ok(201, vehicleJson(service.registerVehicle(readVehicle(in))));
        }
        if (method.equals("GET") && a.equals("vehicles") && n == 2) {
            return ok(200, vehicleJson(service.vehicle(p[1])));
        }
        // EXP-02: escritura directa de la batería
        if (method.equals("PUT") && a.equals("vehicles") && n == 3 && p[2].equals("battery")) {
            Vehicle v = service.vehicle(p[1]);
            if (in.containsKey("capacityKWh")) v.battery.capacityKWh = num(in, "capacityKWh");
            if (in.containsKey("currentEnergyKWh")) v.battery.currentEnergyKWh = num(in, "currentEnergyKWh");
            return ok(200, vehicleJson(v));
        }
        // RF-02
        if (method.equals("POST") && a.equals("chargers") && n == 1) {
            Object c = service.registerCharger(str(in, "type"), str(in, "id"),
                    ConnectorType.valueOf(str(in, "connector")), num(in, "maxPowerKw"),
                    OperationalStatus.valueOf(str(in, "status")));
            return ok(201, chargerJson(c));
        }
        if (method.equals("GET") && a.equals("chargers") && n == 2) {
            return ok(200, chargerJson(service.charger(p[1])));
        }
        // RF-03
        if (method.equals("GET") && a.equals("chargers") && n == 4 && p[2].equals("compatibility")) {
            boolean ok = service.isCompatible(service.charger(p[1]), service.vehicle(p[3]));
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("chargerId", p[1]);
            m.put("vehicleId", p[3]);
            m.put("compatible", ok);
            return ok(200, m);
        }
        // EXP-03A: operación heredada
        if (method.equals("POST") && a.equals("chargers") && n == 3 && p[2].equals("charge-using-ac")) {
            service.chargeUsingAc(p[1]);
            return ok(200, Map.of("message", "Carga AC realizada"));
        }
        // RF-04
        if (method.equals("POST") && a.equals("sessions") && n == 1) {
            return ok(201, sessionJson(service.startSession(
                    str(in, "vehicleId"), str(in, "chargerId"), str(in, "tariff"))));
        }
        if (method.equals("GET") && a.equals("sessions") && n == 2) {
            return ok(200, sessionJson(service.session(p[1])));
        }
        // RF-05, RF-06
        if (method.equals("POST") && a.equals("sessions") && n == 3 && p[2].equals("finish")) {
            return ok(200, sessionJson(service.finishSession(p[1], num(in, "minutes").intValueExact())));
        }
        // EXP-02: escritura directa del estado de la sesión
        if (method.equals("PUT") && a.equals("sessions") && n == 2) {
            ChargingSession s = service.session(p[1]);
            if (in.containsKey("status")) s.status = SessionStatus.valueOf(str(in, "status"));
            if (in.containsKey("energyDeliveredKWh")) s.energyDeliveredKWh = num(in, "energyDeliveredKWh");
            return ok(200, sessionJson(s));
        }
        throw new BusinessException(404, "-", "Ruta no encontrada: " + method + " /" + String.join("/", p));
    }

    // ---------------------------------------------------------------- lectura y escritura de objetos

    private Vehicle readVehicle(Map<String, Object> in) {
        List<ConnectorType> connectors = new ArrayList<>();
        for (Object o : (List<?>) in.get("connectors")) connectors.add(ConnectorType.valueOf((String) o));
        return new Vehicle(str(in, "id"), str(in, "brand"), str(in, "model"),
                new Battery(num(in, "capacityKWh"), num(in, "currentEnergyKWh")),
                connectors, num(in, "maxChargingPowerKw"));
    }

    private Map<String, Object> vehicleJson(Vehicle v) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", v.id);
        m.put("brand", v.brand);
        m.put("model", v.model);
        m.put("capacityKWh", v.battery.capacityKWh);
        m.put("currentEnergyKWh", v.battery.currentEnergyKWh);
        m.put("connectors", v.connectors);
        m.put("maxChargingPowerKw", v.maxChargingPowerKw);
        return m;
    }

    private Map<String, Object> chargerJson(Object c) {
        Map<String, Object> m = new LinkedHashMap<>();
        if (c instanceof ACCharger ac) {
            m.put("id", ac.id);
            m.put("type", ac instanceof DCCharger ? "DC" : "AC");
            m.put("connector", ac.connector);
            m.put("maxPowerKw", ac.maxPowerKw);
            m.put("status", ac.status);
            m.put("occupied", ac.occupied);
        } else if (c instanceof WirelessCharger w) {
            m.put("id", w.id);
            m.put("type", "WIRELESS");
            m.put("connector", w.connector);
            m.put("maxPowerKw", w.maxPowerKw);
            m.put("status", w.status);
            m.put("occupied", w.occupied);
        }
        return m;
    }

    private Map<String, Object> sessionJson(ChargingSession s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.id);
        m.put("vehicleId", s.vehicleId);
        m.put("chargerId", s.chargerId);
        m.put("tariff", s.tariff);
        m.put("status", s.status);
        m.put("energyDeliveredKWh", s.energyDeliveredKWh);
        m.put("cost", s.cost);
        return m;
    }

    private static Object[] ok(int status, Object body) {
        return new Object[]{status, body};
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
