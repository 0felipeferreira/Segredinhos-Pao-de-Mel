package br.com.segredinhos.purchases;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.sql.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@org.springframework.stereotype.Service
public class StockService {
    private final PurchaseRepository repo;
    private final Clock clock;
    private final ZoneId zone;
    public StockService(PurchaseRepository repo,Clock clock,@Value("${app.business-zone}") String zone) { this.repo=repo;this.clock=clock;this.zone=ZoneId.of(zone); }
    private LocalDate today() { return LocalDate.ofInstant(clock.instant(),zone); }
    private static final String LOTS="""
        SELECT l.id,l.ingredient_id AS "ingredientId",l.original_quantity::text AS "originalQuantity",
          i.ingredient_name AS name,i.brand,i.package_description AS description,i.base_unit AS "baseUnit",
          i.package_price::text AS "packagePrice",i.packages,(i.packages*i.package_price)::text AS total,
          i.expiry_date::text AS "expiryDate",p.id AS "purchaseId",p.purchase_date::text AS "purchaseDate",
          p.market_name AS "marketName",p.market_branch AS "marketBranch",p.status AS "purchaseStatus",
          coalesce(sum(m.quantity),0)::text AS balance,
          CASE WHEN i.expiry_date<=? THEN 'EXPIRED' WHEN i.expiry_date<=? THEN 'NEAR' ELSE 'VALID' END AS "expiryStatus"
        FROM stock_lots l JOIN purchase_items i ON i.id=l.purchase_item_id JOIN purchases p ON p.id=i.purchase_id
        LEFT JOIN stock_movements m ON m.lot_id=l.id
        """;
    public Map<String,Object> stock() {
        var day=today();
        var rows=repo.jdbc().queryForList("""
          WITH balances AS (SELECT l.ingredient_id,i.expiry_date,coalesce(sum(m.quantity),0) AS balance
            FROM stock_lots l JOIN purchase_items i ON i.id=l.purchase_item_id LEFT JOIN stock_movements m ON m.lot_id=l.id
            GROUP BY l.id,l.ingredient_id,i.expiry_date)
          SELECT i.id,i.name,i.brand,i.base_unit AS "baseUnit",i.active,
            coalesce(sum(b.balance),0)::text AS registered,
            coalesce(sum(b.balance) FILTER(WHERE b.expiry_date>?),0)::text AS usable,
            coalesce(sum(b.balance) FILTER(WHERE b.expiry_date<=?),0)::text AS expired,
            coalesce(sum(b.balance) FILTER(WHERE b.expiry_date>? AND b.expiry_date<=?),0)::text AS "nearExpiry",
            (min(b.expiry_date) FILTER(WHERE b.balance>0))::text AS "nextExpiry"
          FROM ingredients i LEFT JOIN balances b ON b.ingredient_id=i.id GROUP BY i.id ORDER BY lower(i.name),lower(i.brand)
          """,Date.valueOf(day),Date.valueOf(day),Date.valueOf(day),Date.valueOf(day.plusDays(15)));
        return Map.of("date",day,"zone",zone.toString(),"expiryDayPolicy","BLOCK_FROM_START","ingredients",rows);
    }
    @org.springframework.transaction.annotation.Transactional(readOnly=true,isolation=org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
    public Map<String,Object> lots(UUID ingredientId) {
        var day=today();
        var i=repo.one("SELECT id,name,brand,base_unit AS \"baseUnit\" FROM ingredients WHERE id=?",ingredientId);
        i.put("lots",repo.jdbc().queryForList(LOTS+" WHERE l.ingredient_id=? GROUP BY l.id,i.id,p.id ORDER BY i.expiry_date,l.id",Date.valueOf(day),Date.valueOf(day.plusDays(15)),ingredientId));
        i.put("movements",repo.jdbc().queryForList("SELECT m.id,m.lot_id AS \"lotId\",m.type,m.quantity::text AS quantity,m.occurred_at AS \"occurredAt\",m.reversal_of AS \"reversalOf\" FROM stock_movements m JOIN stock_lots l ON l.id=m.lot_id WHERE l.ingredient_id=? ORDER BY m.occurred_at,m.id",ingredientId));
        return i;
    }
    public List<Map<String,Object>> alerts() {
        var day=today();
        return repo.jdbc().queryForList(LOTS+" WHERE i.expiry_date<=? GROUP BY l.id,i.id,p.id HAVING coalesce(sum(m.quantity),0)>0 ORDER BY i.expiry_date,l.id",Date.valueOf(day),Date.valueOf(day.plusDays(15)),Date.valueOf(day.plusDays(15)));
    }
}
