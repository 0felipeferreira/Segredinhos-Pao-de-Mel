package br.com.segredinhos.catalog;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@org.springframework.stereotype.Service
public class CatalogService {
    public record Ingredient(@NotBlank @Size(max=120) String name,
        @NotBlank @Size(max=120) String brand, @NotNull @Pattern(regexp="g|ml|un") String baseUnit,
        @NotNull Boolean active) { }
    public record Market(@NotBlank @Size(max=120) String name, @Size(max=120) String branch,
        @NotNull Boolean active) { }
    public record Mold(@NotBlank @Size(max=60) String code, @Size(max=160) String description,
        @NotNull @Positive @Digits(integer=10,fraction=0) @DecimalMax("2147483647") BigDecimal yieldUnits, @NotNull Boolean active) { }
    public record PackageInput(@NotBlank @Size(max=160) String description,
        @NotNull @DecimalMin(value="0", inclusive=false) @Digits(integer=12, fraction=6) BigDecimal content,
        @NotNull @Pattern(regexp="g|kg|ml|L|un") String unit, @NotNull Boolean active) { }
    private final JdbcTemplate jdbc;
    public CatalogService(JdbcTemplate jdbc) { this.jdbc = jdbc; }


    List<String> flavors() { return List.of("Chocolate", "Doce de Leite"); }


    List<Map<String,Object>> ingredients() {
        return jdbc.queryForList("SELECT id, name, brand, base_unit AS \"baseUnit\", active FROM ingredients ORDER BY lower(name), lower(brand)");
    }

    Map<String,Object> createIngredient(Ingredient body) { return saveIngredient(UUID.randomUUID(), body, false); }
     @Transactional
    Map<String,Object> updateIngredient(UUID id, Ingredient body) { return saveIngredient(id, body, true); }
    private Map<String,Object> saveIngredient(UUID id, Ingredient b, boolean update) {
        if (update) {
            var existing = jdbc.queryForList("SELECT base_unit FROM ingredients WHERE id=? FOR UPDATE", id);
            if (existing.isEmpty()) throw missing();
            // Unidade é estrutural: mudar significaria reinterpretar apresentações e futuro histórico.
            if (!existing.getFirst().get("base_unit").equals(b.baseUnit())) throw invalid("A unidade-base não pode ser alterada. Inative o cadastro e crie outro quando necessário.");
            jdbc.update("UPDATE ingredients SET name=?, brand=?, active=? WHERE id=?", clean(b.name()), clean(b.brand()), b.active(), id);
        } else jdbc.update("INSERT INTO ingredients(id,name,brand,base_unit,active) VALUES (?,?,?,?,?)", id,clean(b.name()),clean(b.brand()),b.baseUnit(),b.active());
        return Map.of("id",id);
    }


    List<Map<String,Object>> markets() { return jdbc.queryForList("SELECT id,name,branch,active FROM markets ORDER BY lower(name),lower(branch)"); }

    Map<String,Object> createMarket(Market b) { return saveMarket(UUID.randomUUID(),b,false); }

    Map<String,Object> updateMarket(UUID id,Market b) { return saveMarket(id,b,true); }
    private Map<String,Object> saveMarket(UUID id, Market b, boolean update) {
        if (update) changed(jdbc.update("UPDATE markets SET name=?,branch=?,active=? WHERE id=?",clean(b.name()),clean(b.branch()),b.active(),id));
        else jdbc.update("INSERT INTO markets(id,name,branch,active) VALUES (?,?,?,?)",id,clean(b.name()),clean(b.branch()),b.active());
        return Map.of("id",id);
    }


    List<Map<String,Object>> molds() { return jdbc.queryForList("SELECT id,code,description,yield_units AS \"yieldUnits\",active FROM molds ORDER BY lower(code)"); }

    Map<String,Object> createMold(Mold b) { return saveMold(UUID.randomUUID(),b,false); }

    Map<String,Object> updateMold(UUID id,Mold b) { return saveMold(id,b,true); }
    private Map<String,Object> saveMold(UUID id,Mold b,boolean update) {
        if (update) changed(jdbc.update("UPDATE molds SET code=?,description=?,yield_units=?,active=? WHERE id=?",clean(b.code()),clean(b.description()),b.yieldUnits().intValueExact(),b.active(),id));
        else jdbc.update("INSERT INTO molds(id,code,description,yield_units,active) VALUES (?,?,?,?,?)",id,clean(b.code()),clean(b.description()),b.yieldUnits().intValueExact(),b.active());
        return Map.of("id",id);
    }


    List<Map<String,Object>> packages(UUID ingredientId) {
        ingredientUnit(ingredientId, false);
        return jdbc.queryForList("SELECT p.id,p.description,p.content::text AS content,p.unit,p.active, (CASE WHEN p.unit IN ('kg','L') THEN p.content*1000 ELSE p.content END)::text AS \"baseContent\",i.base_unit AS \"baseUnit\" FROM ingredient_packages p JOIN ingredients i ON i.id=p.ingredient_id WHERE ingredient_id=? ORDER BY lower(p.description),p.id",ingredientId);
    }
      @Transactional
    Map<String,Object> createPackage(UUID ingredientId,PackageInput b) {
        return savePackage(ingredientId,UUID.randomUUID(),b,false);
    }
     @Transactional
    Map<String,Object> updatePackage(UUID ingredientId,UUID id,PackageInput b) {
        return savePackage(ingredientId,id,b,true);
    }
    private Map<String,Object> savePackage(UUID ingredientId,UUID id,PackageInput b,boolean update) {
        String base = ingredientUnit(ingredientId, true);
        String converted = switch(b.unit()) { case "kg" -> "g"; case "L" -> "ml"; default -> b.unit(); };
        if (!base.equals(converted)) throw invalid("A unidade do pacote deve ser compatível com a unidade-base do ingrediente.");
        if (update) {
            var rows = jdbc.queryForList("SELECT content,unit FROM ingredient_packages WHERE id=? AND ingredient_id=? FOR UPDATE",id,ingredientId);
            if (rows.isEmpty()) throw missing();
            if (((BigDecimal)rows.getFirst().get("content")).compareTo(b.content())!=0 || !rows.getFirst().get("unit").equals(b.unit()))
                throw invalid("Conteúdo e unidade não podem ser alterados. Inative a apresentação e cadastre uma nova.");
            changed(jdbc.update("UPDATE ingredient_packages SET description=?,active=? WHERE id=? AND ingredient_id=?",clean(b.description()),b.active(),id,ingredientId));
        } else jdbc.update("INSERT INTO ingredient_packages(id,ingredient_id,description,content,unit,active) VALUES (?,?,?,?,?,?)",id,ingredientId,clean(b.description()),b.content(),b.unit(),b.active());
        return Map.of("id",id);
    }
    private String ingredientUnit(UUID id,boolean lock) {
        var rows=jdbc.queryForList("SELECT base_unit FROM ingredients WHERE id=?"+(lock ? " FOR UPDATE" : ""),id);
        if(rows.isEmpty()) throw missing();
        return (String)rows.getFirst().get("base_unit");
    }
    private static String clean(String value) { return value==null ? "" : value.strip().replaceAll("\\s+"," "); }
    private static void changed(int count) { if(count==0) throw missing(); }
    private static ResponseStatusException missing() { return new ResponseStatusException(HttpStatus.NOT_FOUND,"Cadastro não encontrado."); }
    private static ResponseStatusException invalid(String message) { return new ResponseStatusException(HttpStatus.BAD_REQUEST,message); }
}
