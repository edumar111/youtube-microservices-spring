import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

/**
 * Lanza N peticiones a la vez y mide cuánto tardan en terminar todas.
 *
 * <p>Uso: java scripts/carga/Carga.java [url] [peticiones]
 */
public class Carga {

    public static void main(String[] args) throws Exception {
        String url = args.length > 0 ? args[0] : "http://localhost:8091/demo/slow?ms=1000";
        int total = args.length > 1 ? Integer.parseInt(args[1]) : 1000;

        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(60)).build();
        // Abre las conexiones de 50 en 50 para no desbordar la cola de entrada del sistema operativo.
        Semaphore opening = new Semaphore(50);

        try (var client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
             var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            System.out.println(client.send(request, HttpResponse.BodyHandlers.ofString()).body());

            var tasks = new ArrayList<Callable<Boolean>>();
            for (int i = 0; i < total; i++) {
                tasks.add(() -> {
                    opening.acquire();
                    var response = client.sendAsync(request, HttpResponse.BodyHandlers.discarding());
                    Thread.sleep(5);
                    opening.release();
                    return response.get().statusCode() == 200;
                });
            }
            long start = System.nanoTime();
            int ok = 0;
            for (var result : executor.invokeAll(tasks)) {
                try {
                    ok += result.get() ? 1 : 0;
                } catch (Exception e) {
                    System.err.println("Fallo: " + e.getCause());
                }
            }
            System.out.printf("%d peticiones, %d correctas, %.1f s en total%n", total, ok, (System.nanoTime() - start) / 1e9);
        }
    }
}
