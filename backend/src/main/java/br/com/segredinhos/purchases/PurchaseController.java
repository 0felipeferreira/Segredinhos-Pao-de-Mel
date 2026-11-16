package br.com.segredinhos.purchases;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {
    public record Draft(@NotNull UUID id,@NotNull UUID marketId,@NotNull LocalDate date) { }
    public record Header(@NotNull UUID marketId,@NotNull LocalDate date,@PositiveOrZero long revision) { }
    public record Revision(@PositiveOrZero long revision) { }
    public record Item(@NotNull UUID ingredientId,@NotNull UUID packageId,
        @NotNull @Positive @Digits(integer=10,fraction=0) @DecimalMax("2147483647") BigDecimal packages,
        @NotNull @Positive @Digits(integer=12,fraction=2) BigDecimal packagePrice,
        @NotNull LocalDate expiryDate,@PositiveOrZero long revision) { }
    private final PurchaseService service;
    private final PurchaseRepository repo;
    public PurchaseController(PurchaseService service,PurchaseRepository repo) { this.service=service;this.repo=repo; }
    @GetMapping public List<Map<String,Object>> list() { return repo.list(); }
    @GetMapping("/{id}") public Map<String,Object> detail(@PathVariable UUID id) { return repo.detail(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Map<String,UUID> create(@RequestHeader("Idempotency-Key") UUID key,@Valid @RequestBody Draft b) { return Map.of("id",service.create(key,b)); }
    @PutMapping("/{id}") public Map<String,UUID> update(@RequestHeader("Idempotency-Key") UUID key,@PathVariable UUID id,@Valid @RequestBody Header b) { return Map.of("id",service.update(key,id,b)); }
    @PutMapping("/{id}/items/{itemId}") public Map<String,UUID> item(@RequestHeader("Idempotency-Key") UUID key,@PathVariable UUID id,@PathVariable UUID itemId,@Valid @RequestBody Item b) { return Map.of("id",service.item(key,id,itemId,b)); }
    @PostMapping("/{id}/items/{itemId}/remove") public Map<String,UUID> remove(@RequestHeader("Idempotency-Key") UUID key,@PathVariable UUID id,@PathVariable UUID itemId,@Valid @RequestBody Revision b) { return Map.of("id",service.remove(key,id,itemId,b)); }
    @PostMapping("/{id}/confirm") public Map<String,UUID> confirm(@RequestHeader("Idempotency-Key") UUID key,@PathVariable UUID id,@Valid @RequestBody Revision b) { return Map.of("id",service.confirm(key,id,b)); }
    @PostMapping("/{id}/reverse") public Map<String,UUID> reverse(@RequestHeader("Idempotency-Key") UUID key,@PathVariable UUID id,@Valid @RequestBody Revision b) { return Map.of("id",service.reverse(key,id,b)); }
}
