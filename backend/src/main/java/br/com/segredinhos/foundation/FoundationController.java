package br.com.segredinhos.foundation;

import java.time.ZoneId;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FoundationController {
    private final ZoneId businessZone;
    public FoundationController(ZoneId businessZone) { this.businessZone = businessZone; }

    @GetMapping("/api/foundation")
    Map<String, String> foundation() {
        return Map.of("application", "Segredinhos Pão de Mel", "phase", "1", "locale", "pt-BR",
                "currency", "BRL", "zone", businessZone.getId());
    }
}
