package br.com.segredinhos.catalog;
import br.com.segredinhos.catalog.CatalogService.*;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/catalogs")
public class CatalogController {
    private final CatalogService service;
    public CatalogController(CatalogService service) { this.service = service; }

    @GetMapping("/ingredients")
    List<Map<String,Object>> ingredients() { return service.ingredients(); }
    @PostMapping("/ingredients") @ResponseStatus(HttpStatus.CREATED)
    Map<String,Object> createIngredient(@Valid @RequestBody Ingredient body) { return service.createIngredient(body); }
    @PutMapping("/ingredients/{id}")
    Map<String,Object> updateIngredient(@PathVariable UUID id, @Valid @RequestBody Ingredient body) { return service.updateIngredient(id,body); }

    @GetMapping("/markets")
    List<Map<String,Object>> markets() { return service.markets(); }
    @PostMapping("/markets") @ResponseStatus(HttpStatus.CREATED)
    Map<String,Object> createMarket(@Valid @RequestBody Market body) { return service.createMarket(body); }
    @PutMapping("/markets/{id}")
    Map<String,Object> updateMarket(@PathVariable UUID id, @Valid @RequestBody Market body) { return service.updateMarket(id,body); }

    @GetMapping("/molds")
    List<Map<String,Object>> molds() { return service.molds(); }
    @PostMapping("/molds") @ResponseStatus(HttpStatus.CREATED)
    Map<String,Object> createMold(@Valid @RequestBody Mold body) { return service.createMold(body); }
    @PutMapping("/molds/{id}")
    Map<String,Object> updateMold(@PathVariable UUID id, @Valid @RequestBody Mold body) { return service.updateMold(id,body); }

    @GetMapping("/flavors")
    List<String> flavors() { return service.flavors(); }
    @GetMapping("/ingredients/{ingredientId}/packages")
    List<Map<String,Object>> packages(@PathVariable UUID ingredientId) { return service.packages(ingredientId); }
    @PostMapping("/ingredients/{ingredientId}/packages") @ResponseStatus(HttpStatus.CREATED)
    Map<String,Object> createPackage(@PathVariable UUID ingredientId, @Valid @RequestBody PackageInput body) { return service.createPackage(ingredientId,body); }
    @PutMapping("/ingredients/{ingredientId}/packages/{id}")
    Map<String,Object> updatePackage(@PathVariable UUID ingredientId, @PathVariable UUID id, @Valid @RequestBody PackageInput body) { return service.updatePackage(ingredientId,id,body); }
}
