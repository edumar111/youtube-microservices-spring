package academy.digitallab.onlinestore.payment;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/** Proveedor de prueba por HTTP real: cobra y, si se le pide, responde después del timeout. */
class FakeProvider {

    /** Identificador de cada cobro hecho, en orden. */
    final List<String> charges = new CopyOnWriteArrayList<>();
    final List<String> keysReceived = new CopyOnWriteArrayList<>();
    final AtomicInteger loseNext = new AtomicInteger();
    private final Map<String, String> byKey = new ConcurrentHashMap<>();
    private final HttpServer server;

    FakeProvider() {
        try {
            server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/charges", this::handle);
        server.start();
    }

    String url() {
        return "http://localhost:" + server.getAddress().getPort();
    }

    void reset() {
        charges.clear();
        keysReceived.clear();
        byKey.clear();
        loseNext.set(0);
    }

    private void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.startsWith("/charges/by-key/")) {
            String id = byKey.get(path.substring("/charges/by-key/".length()));
            respond(exchange, id == null ? 404 : 200, id);
            return;
        }
        exchange.getRequestBody().readAllBytes();
        String key = exchange.getRequestHeaders().getFirst("Idempotency-Key");
        keysReceived.add(String.valueOf(key));
        String id = key == null ? newCharge() : byKey.computeIfAbsent(key, k -> newCharge());
        if (loseNext.getAndUpdate(n -> Math.max(0, n - 1)) > 0) {
            try {
                Thread.sleep(1500);   // el cliente espera 500 ms
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        respond(exchange, 200, id);
    }

    private synchronized String newCharge() {
        String id = "ch_" + (charges.size() + 1);
        charges.add(id);
        return id;
    }

    private static void respond(HttpExchange exchange, int status, String id) throws IOException {
        byte[] body = ("{\"id\":\"" + id + "\"}").getBytes(StandardCharsets.UTF_8);
        try (exchange) {
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, body.length);
            exchange.getResponseBody().write(body);
        }
    }
}
