package br.com.segredinhos.purchases;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Repository
public class PurchaseRepository {
    private final JdbcTemplate jdbc;
    public PurchaseRepository(JdbcTemplate jdbc) { this.jdbc=jdbc; }
    public JdbcTemplate jdbc() { return jdbc; }
    public Map<String,Object> one(String sql,Object... args) {
        var rows=jdbc.queryForList(sql,args);
        if(rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro não encontrado.");
        return rows.getFirst();
    }
    public Map<String,Object> lock(UUID id) { return one("SELECT * FROM purchases WHERE id=? FOR UPDATE",id); }
    public List<Map<String,Object>> items(UUID id) {
        return jdbc.queryForList("""
            SELECT id,ingredient_id AS "ingredientId",package_id AS "packageId",ingredient_name AS name,
                brand,package_description AS description,package_content::text AS "packageContent",
                package_unit AS "packageUnit",base_unit AS "baseUnit",base_content::text AS "baseContent",
                packages,package_price::text AS "packagePrice",expiry_date::text AS "expiryDate",
                (packages*package_price)::text AS total,(packages*base_content)::text AS quantity
            FROM purchase_items WHERE purchase_id=? AND NOT removed ORDER BY ingredient_name,id
            """,id);
    }
    public List<Map<String,Object>> list() {
        return jdbc.queryForList("""
            SELECT p.id,p.market_name AS "marketName",p.market_branch AS "marketBranch",p.purchase_date::text AS date,
                p.status,p.revision,coalesce((SELECT sum(packages*package_price) FROM purchase_items i
                    WHERE i.purchase_id=p.id AND NOT i.removed),0)::text AS total
            FROM purchases p ORDER BY p.purchase_date DESC,p.created_at DESC,p.id
            """);
    }
    @org.springframework.transaction.annotation.Transactional(readOnly=true,isolation=org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
    public Map<String,Object> detail(UUID id) {
        var row=one("""
            SELECT id,market_id AS "marketId",market_name AS "marketName",market_branch AS "marketBranch",
                purchase_date::text AS date,status,revision,created_at AS "createdAt",confirmed_at AS "confirmedAt",
                reversed_at AS "reversedAt" FROM purchases WHERE id=?
            """,id);
        var items=items(id);
        row.put("items",items);
        row.put("total",items.stream().map(i->new java.math.BigDecimal(i.get("total").toString())).reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add).toPlainString());
        return row;
    }
}
