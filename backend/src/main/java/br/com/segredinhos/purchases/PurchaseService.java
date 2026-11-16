package br.com.segredinhos.purchases;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import static br.com.segredinhos.purchases.PurchaseController.*;

@Service
public class PurchaseService {
    private final PurchaseRepository repo;
    private final Clock clock;
    private final ZoneId zone;
    public PurchaseService(PurchaseRepository repo,Clock clock,@Value("${app.business-zone}") String zone) {
        this.repo=repo; this.clock=clock; this.zone=ZoneId.of(zone);
    }
    private Timestamp now() { return Timestamp.from(clock.instant()); }
    private void date(LocalDate date) { if(date.isAfter(LocalDate.ofInstant(clock.instant(),zone))) throw invalid("A data da compra não pode ser futura."); }
    private Map<String,Object> market(UUID id) {
        var row=repo.one("SELECT * FROM markets WHERE id=? FOR SHARE",id);
        if(!Boolean.TRUE.equals(row.get("active"))) throw invalid("Escolha um mercado ativo.");
        return row;
    }
    private Map<String,Object> editable(UUID id,long revision) {
        var p=repo.lock(id);
        if(!p.get("status").equals("DRAFT")) throw conflict("Somente rascunhos podem ser editados.");
        revision(p,revision); return p;
    }
    private void revision(Map<String,Object> p,long revision) {
        if(((Number)p.get("revision")).longValue()!=revision) throw conflict("A compra mudou em outro acesso. Atualize os dados antes de continuar.");
    }
    private void bump(UUID id) { repo.jdbc().update("UPDATE purchases SET revision=revision+1 WHERE id=?",id); }
    // A chave persistida na mesma transação também serializa reenvios concorrentes.
    private UUID operation(UUID key,UUID purchase,String action,Object body,Supplier<UUID> work) {
        String fingerprint;
        try { fingerprint=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest((purchase+"|"+action+"|"+body).getBytes(java.nio.charset.StandardCharsets.UTF_8))); }
        catch(java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
        int inserted=repo.jdbc().update("INSERT INTO purchase_operations(id,fingerprint,purchase_id) VALUES (?,?,?) ON CONFLICT(id) DO NOTHING",key,fingerprint,purchase);
        if(inserted==0) {
            var old=repo.one("SELECT * FROM purchase_operations WHERE id=?",key);
            if(!old.get("fingerprint").equals(fingerprint)) throw conflict("Esta identificação já foi usada para outra operação.");
            return (UUID)old.get("purchase_id");
        }
        return work.get();
    }
    @Transactional
    public UUID create(UUID key,Draft b) {
        return operation(key,b.id(),"create",b,()->{
            date(b.date()); var m=market(b.marketId());
            repo.jdbc().update("INSERT INTO purchases(id,market_id,market_name,market_branch,purchase_date,created_at) VALUES (?,?,?,?,?,?)",b.id(),b.marketId(),m.get("name"),m.get("branch"),Date.valueOf(b.date()),now());
            return b.id();
        });
    }
    @Transactional
    public UUID update(UUID key,UUID id,Header b) {
        return operation(key,id,"header",b,()->{
            editable(id,b.revision()); date(b.date()); var m=market(b.marketId());
            if(repo.jdbc().queryForObject("SELECT count(*) FROM purchase_items WHERE purchase_id=? AND NOT removed AND expiry_date<?",Integer.class,id,Date.valueOf(b.date()))>0) throw invalid("A data da compra não pode ser posterior à validade dos itens.");
            repo.jdbc().update("UPDATE purchases SET market_id=?,market_name=?,market_branch=?,purchase_date=?,revision=revision+1 WHERE id=?",b.marketId(),m.get("name"),m.get("branch"),Date.valueOf(b.date()),id); return id;
        });
    }
    @Transactional
    public UUID item(UUID key,UUID id,UUID itemId,Item b) {
        return operation(key,id,"item:"+itemId,b,()->{
            var p=editable(id,b.revision());
            if(b.expiryDate().isBefore(((Date)p.get("purchase_date")).toLocalDate())) throw invalid("A validade não pode ser anterior à compra.");
            var ingredient=repo.one("SELECT * FROM ingredients WHERE id=? FOR SHARE",b.ingredientId());
            var pack=repo.one("SELECT * FROM ingredient_packages WHERE id=? AND ingredient_id=? FOR SHARE",b.packageId(),b.ingredientId());
            if(!Boolean.TRUE.equals(ingredient.get("active"))||!Boolean.TRUE.equals(pack.get("active"))) throw invalid("Escolha ingrediente e apresentação ativos.");
            var unit=pack.get("unit").toString();
            BigDecimal content=(BigDecimal)pack.get("content");
            BigDecimal base=content.multiply(unit.equals("kg")||unit.equals("L")?new BigDecimal("1000"):BigDecimal.ONE);
            var existing=repo.jdbc().queryForList("SELECT purchase_id,removed FROM purchase_items WHERE id=?",itemId);
            if(!existing.isEmpty()&&(!existing.getFirst().get("purchase_id").equals(id)||Boolean.TRUE.equals(existing.getFirst().get("removed")))) throw conflict("Item inválido ou já removido.");
            if(existing.isEmpty()) repo.jdbc().update("INSERT INTO purchase_items(id,purchase_id,ingredient_id,package_id,ingredient_name,brand,package_description,package_content,package_unit,base_unit,base_content,packages,package_price,expiry_date) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)",itemId,id,b.ingredientId(),b.packageId(),ingredient.get("name"),ingredient.get("brand"),pack.get("description"),content,unit,ingredient.get("base_unit"),base,b.packages().intValueExact(),b.packagePrice(),Date.valueOf(b.expiryDate()));
            else repo.jdbc().update("UPDATE purchase_items SET ingredient_id=?,package_id=?,ingredient_name=?,brand=?,package_description=?,package_content=?,package_unit=?,base_unit=?,base_content=?,packages=?,package_price=?,expiry_date=? WHERE id=?",b.ingredientId(),b.packageId(),ingredient.get("name"),ingredient.get("brand"),pack.get("description"),content,unit,ingredient.get("base_unit"),base,b.packages().intValueExact(),b.packagePrice(),Date.valueOf(b.expiryDate()),itemId);
            bump(id); return id;
        });
    }
    @Transactional
    public UUID remove(UUID key,UUID id,UUID itemId,Revision b) {
        return operation(key,id,"remove:"+itemId,b,()->{
            editable(id,b.revision());
            if(repo.jdbc().update("UPDATE purchase_items SET removed=TRUE WHERE id=? AND purchase_id=? AND NOT removed",itemId,id)==0) throw conflict("Item não encontrado ou já removido.");
            bump(id);return id;
        });
    }
    @Transactional
    public UUID confirm(UUID key,UUID id,Revision b) {
        return operation(key,id,"confirm",b,()->{
            var p=repo.lock(id);
            if(p.get("status").equals("CONFIRMED")) return id;
            if(!p.get("status").equals("DRAFT")) throw conflict("Compra estornada não pode ser confirmada.");
            revision(p,b.revision()); market((UUID)p.get("market_id")); date(((Date)p.get("purchase_date")).toLocalDate());
            var rows=repo.items(id); if(rows.isEmpty()) throw invalid("Adicione pelo menos um item antes de confirmar.");
            for(var item:rows) {
                var i=repo.one("SELECT active FROM ingredients WHERE id=? FOR SHARE",item.get("ingredientId"));
                var pack=repo.one("SELECT active FROM ingredient_packages WHERE id=? FOR SHARE",item.get("packageId"));
                if(!Boolean.TRUE.equals(i.get("active"))||!Boolean.TRUE.equals(pack.get("active"))) throw invalid("Há ingrediente ou apresentação inativa. Corrija o rascunho antes de confirmar.");
                UUID lot=UUID.randomUUID(); BigDecimal quantity=new BigDecimal(item.get("quantity").toString());
                repo.jdbc().update("INSERT INTO stock_lots(id,purchase_item_id,ingredient_id,original_quantity) VALUES (?,?,?,?)",lot,item.get("id"),item.get("ingredientId"),quantity);
                repo.jdbc().update("INSERT INTO stock_movements(id,lot_id,type,quantity,occurred_at) VALUES (?,?,'ENTRY',?,?)",UUID.randomUUID(),lot,quantity,now());
            }
            repo.jdbc().update("UPDATE purchases SET status='CONFIRMED',confirmed_at=?,revision=revision+1 WHERE id=?",now(),id);return id;
        });
    }
    @Transactional
    public UUID reverse(UUID key,UUID id,Revision b) {
        return operation(key,id,"reverse",b,()->{
            var p=repo.lock(id);
            if(p.get("status").equals("REVERSED")) return id;
            if(!p.get("status").equals("CONFIRMED")) throw conflict("Somente compras confirmadas podem ser estornadas.");
            revision(p,b.revision());
            var lots=repo.jdbc().queryForList("SELECT l.* FROM stock_lots l JOIN purchase_items i ON i.id=l.purchase_item_id WHERE i.purchase_id=? ORDER BY l.id FOR UPDATE OF l",id);
            for(var lot:lots) {
                UUID lotId=(UUID)lot.get("id");
                if(repo.jdbc().queryForObject("SELECT count(*) FROM stock_movements WHERE lot_id=? AND type='CONSUMPTION'",Integer.class,lotId)>0) throw conflict("Lote já consumido. O estorno está bloqueado até definição de regra específica.");
                var entry=repo.one("SELECT id,quantity FROM stock_movements WHERE lot_id=? AND type='ENTRY'",lotId);
                BigDecimal quantity=(BigDecimal)entry.get("quantity");
                BigDecimal balance=repo.jdbc().queryForObject("SELECT coalesce(sum(quantity),0) FROM stock_movements WHERE lot_id=?",BigDecimal.class,lotId);
                if(balance.compareTo(quantity)<0) throw conflict("O estorno geraria saldo negativo.");
                repo.jdbc().update("INSERT INTO stock_movements(id,lot_id,type,quantity,occurred_at,reversal_of) VALUES (?,?,'REVERSAL',?,?,?)",UUID.randomUUID(),lotId,quantity.negate(),now(),entry.get("id"));
            }
            repo.jdbc().update("UPDATE purchases SET status='REVERSED',reversed_at=?,revision=revision+1 WHERE id=?",now(),id);return id;
        });
    }
    static ResponseStatusException invalid(String text) { return new ResponseStatusException(HttpStatus.BAD_REQUEST,text); }
    static ResponseStatusException conflict(String text) { return new ResponseStatusException(HttpStatus.CONFLICT,text); }
}
