package academy.digitallab.onlinestore.product.infrastructure.adapter.in.web;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint lento para comparar hilos de plataforma y virtual threads. Simula una espera de red.
 * Solo existe con el perfil {@code demo}.
 */
@RestController
@RequestMapping("/demo")
@Profile("demo")
public class SlowDemoController {

    public record SlowResponse(boolean virtual, String thread) {
    }

    @GetMapping("/slow")
    public SlowResponse slow(@RequestParam(defaultValue = "1000") long ms) throws InterruptedException {
        Thread.sleep(ms);
        Thread current = Thread.currentThread();
        return new SlowResponse(current.isVirtual(), current.toString());
    }
}
