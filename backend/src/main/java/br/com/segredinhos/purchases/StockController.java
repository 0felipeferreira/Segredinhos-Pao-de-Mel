package br.com.segredinhos.purchases;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock")
public class StockController {
    private final StockService service;
    public StockController(StockService service) { this.service=service; }
    @GetMapping public Map<String,Object> stock() { return service.stock(); }
    @GetMapping("/{ingredientId}") public Map<String,Object> lots(@PathVariable UUID ingredientId) { return service.lots(ingredientId); }
    @GetMapping("/alerts") public List<Map<String,Object>> alerts() { return service.alerts(); }
}
