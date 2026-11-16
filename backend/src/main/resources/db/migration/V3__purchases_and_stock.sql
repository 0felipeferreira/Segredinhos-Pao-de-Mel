CREATE TABLE purchases (
    id UUID PRIMARY KEY,
    market_id UUID NOT NULL REFERENCES markets(id) ON DELETE RESTRICT,
    market_name VARCHAR(120) NOT NULL,
    market_branch VARCHAR(120) NOT NULL,
    purchase_date DATE NOT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT','CONFIRMED','REVERSED')),
    revision BIGINT NOT NULL DEFAULT 0 CHECK (revision >= 0),
    created_at TIMESTAMPTZ NOT NULL,
    confirmed_at TIMESTAMPTZ,
    reversed_at TIMESTAMPTZ,
    CHECK ((status='DRAFT' AND confirmed_at IS NULL AND reversed_at IS NULL)
        OR (status='CONFIRMED' AND confirmed_at IS NOT NULL AND reversed_at IS NULL)
        OR (status='REVERSED' AND confirmed_at IS NOT NULL AND reversed_at IS NOT NULL))
);
CREATE INDEX purchases_date_idx ON purchases(purchase_date DESC, created_at DESC);
CREATE TABLE purchase_items (
    id UUID PRIMARY KEY,
    purchase_id UUID NOT NULL REFERENCES purchases(id) ON DELETE RESTRICT,
    ingredient_id UUID NOT NULL REFERENCES ingredients(id) ON DELETE RESTRICT,
    package_id UUID NOT NULL REFERENCES ingredient_packages(id) ON DELETE RESTRICT,
    ingredient_name VARCHAR(120) NOT NULL,
    brand VARCHAR(120) NOT NULL,
    package_description VARCHAR(160) NOT NULL,
    package_content NUMERIC(18,6) NOT NULL CHECK (package_content > 0),
    package_unit VARCHAR(2) NOT NULL CHECK (package_unit IN ('g','kg','ml','L','un')),
    base_unit VARCHAR(2) NOT NULL CHECK (base_unit IN ('g','ml','un')),
    base_content NUMERIC(21,6) NOT NULL CHECK (base_content > 0),
    packages INTEGER NOT NULL CHECK (packages > 0),
    package_price NUMERIC(14,2) NOT NULL CHECK (package_price > 0),
    expiry_date DATE NOT NULL,
    removed BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE(id, ingredient_id)
);
CREATE INDEX purchase_items_purchase_idx ON purchase_items(purchase_id);
CREATE TABLE stock_lots (
    id UUID PRIMARY KEY,
    purchase_item_id UUID NOT NULL UNIQUE REFERENCES purchase_items(id) ON DELETE RESTRICT,
    ingredient_id UUID NOT NULL REFERENCES ingredients(id) ON DELETE RESTRICT,
    original_quantity NUMERIC(31,6) NOT NULL CHECK (original_quantity > 0),
    FOREIGN KEY (purchase_item_id,ingredient_id) REFERENCES purchase_items(id,ingredient_id)
);
CREATE INDEX stock_lots_ingredient_idx ON stock_lots(ingredient_id);
CREATE TABLE stock_movements (
    id UUID PRIMARY KEY,
    lot_id UUID NOT NULL REFERENCES stock_lots(id) ON DELETE RESTRICT,
    type VARCHAR(12) NOT NULL CHECK (type IN ('ENTRY','REVERSAL','CONSUMPTION')),
    quantity NUMERIC(31,6) NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    reversal_of UUID UNIQUE REFERENCES stock_movements(id) ON DELETE RESTRICT,
    CHECK ((type='ENTRY' AND quantity>0 AND reversal_of IS NULL)
        OR (type='REVERSAL' AND quantity<0 AND reversal_of IS NOT NULL)
        OR (type='CONSUMPTION' AND quantity<0 AND reversal_of IS NULL))
);
CREATE INDEX stock_movements_lot_idx ON stock_movements(lot_id);
CREATE UNIQUE INDEX stock_entry_unique ON stock_movements(lot_id) WHERE type='ENTRY';
CREATE UNIQUE INDEX stock_reversal_unique ON stock_movements(lot_id) WHERE type='REVERSAL';
-- Uma única fonte de saldo: soma dos movimentos. A trava serializa movimentos por lote.
CREATE FUNCTION guard_stock_movement() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE original NUMERIC; balance NUMERIC; entry stock_movements%ROWTYPE;
BEGIN
    SELECT original_quantity INTO original FROM stock_lots WHERE id=NEW.lot_id FOR UPDATE;
    SELECT coalesce(sum(quantity),0) INTO balance FROM stock_movements WHERE lot_id=NEW.lot_id;
    IF balance+NEW.quantity<0 THEN RAISE EXCEPTION 'Saldo negativo não permitido' USING ERRCODE='23514'; END IF;
    IF NEW.type='ENTRY' AND NEW.quantity<>original THEN RAISE EXCEPTION 'Entrada incompatível' USING ERRCODE='23514'; END IF;
    IF NEW.type='REVERSAL' THEN
        SELECT * INTO entry FROM stock_movements WHERE id=NEW.reversal_of;
        IF entry.id IS NULL OR entry.lot_id<>NEW.lot_id OR entry.type<>'ENTRY' OR NEW.quantity<>-entry.quantity
            OR EXISTS(SELECT 1 FROM stock_movements WHERE lot_id=NEW.lot_id AND type='CONSUMPTION') THEN
            RAISE EXCEPTION 'Estorno incompatível ou lote consumido' USING ERRCODE='23514';
        END IF;
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER stock_movement_guard BEFORE INSERT ON stock_movements FOR EACH ROW EXECUTE FUNCTION guard_stock_movement();
CREATE TABLE purchase_operations (
    id UUID PRIMARY KEY,
    fingerprint CHAR(64) NOT NULL,
    purchase_id UUID NOT NULL REFERENCES purchases(id) DEFERRABLE INITIALLY DEFERRED
);
DO $$ BEGIN
    IF EXISTS(SELECT 1 FROM pg_roles WHERE rolname='segredinhos_app') THEN
        GRANT SELECT,INSERT,UPDATE ON purchases,purchase_items TO segredinhos_app;
        GRANT SELECT,INSERT ON stock_lots,stock_movements,purchase_operations TO segredinhos_app;
        -- PostgreSQL exige UPDATE em ao menos uma coluna para SELECT ... FOR UPDATE.
        -- Apenas a chave recebe o privilégio; quantidade/origem continuam sem UPDATE.
        GRANT UPDATE(id) ON stock_lots TO segredinhos_app;
    END IF;
END $$;
