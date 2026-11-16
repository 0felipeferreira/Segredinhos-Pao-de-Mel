CREATE TABLE ingredients (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL CHECK (length(trim(name)) > 0),
    brand VARCHAR(120) NOT NULL CHECK (length(trim(brand)) > 0),
    base_unit VARCHAR(2) NOT NULL CHECK (base_unit IN ('g', 'ml', 'un')),
    active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE UNIQUE INDEX ingredients_identity ON ingredients(lower(trim(name)), lower(trim(brand)));

CREATE TABLE ingredient_packages (
    id UUID PRIMARY KEY,
    ingredient_id UUID NOT NULL REFERENCES ingredients(id) ON DELETE RESTRICT,
    description VARCHAR(160) NOT NULL CHECK (length(trim(description)) > 0),
    content NUMERIC(18,6) NOT NULL CHECK (content > 0),
    unit VARCHAR(2) NOT NULL CHECK (unit IN ('g', 'kg', 'ml', 'L', 'un')),
    active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE markets (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL CHECK (length(trim(name)) > 0),
    branch VARCHAR(120) NOT NULL DEFAULT '',
    active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE UNIQUE INDEX markets_identity ON markets(lower(trim(name)), lower(trim(branch)));
CREATE TABLE molds (
    id UUID PRIMARY KEY,
    code VARCHAR(60) NOT NULL CHECK (length(trim(code)) > 0),
    description VARCHAR(160) NOT NULL DEFAULT '',
    yield_units INTEGER NOT NULL CHECK (yield_units > 0),
    active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE UNIQUE INDEX molds_code ON molds(lower(trim(code)));

-- Sabores são um catálogo fechado na API: Chocolate e Doce de Leite.
-- Nenhum dado operacional é inserido por esta migração.
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'segredinhos_app') THEN
        GRANT SELECT, INSERT, UPDATE ON ingredients, ingredient_packages, markets, molds TO segredinhos_app;
    END IF;
END $$;
