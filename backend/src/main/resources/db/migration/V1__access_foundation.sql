CREATE TABLE access_state (
    id SMALLINT PRIMARY KEY CHECK (id = 1),
    pin_hash VARCHAR(255),
    credential_version BIGINT NOT NULL DEFAULT 0,
    failures INTEGER NOT NULL DEFAULT 0 CHECK (failures >= 0),
    window_started_at TIMESTAMPTZ,
    blocked_until TIMESTAMPTZ
);
-- Estado sem credencial: nenhuma pessoa consegue autenticar antes da inicialização local.
INSERT INTO access_state (id) VALUES (1);

CREATE TABLE spring_session (
    primary_id CHAR(36) NOT NULL PRIMARY KEY,
    session_id CHAR(36) NOT NULL UNIQUE,
    creation_time BIGINT NOT NULL,
    last_access_time BIGINT NOT NULL,
    max_inactive_interval INTEGER NOT NULL,
    expiry_time BIGINT NOT NULL,
    principal_name VARCHAR(100)
);
CREATE INDEX spring_session_expiry_idx ON spring_session(expiry_time);
CREATE INDEX spring_session_principal_idx ON spring_session(principal_name);
CREATE TABLE spring_session_attributes (
    session_primary_id CHAR(36) NOT NULL REFERENCES spring_session(primary_id) ON DELETE CASCADE,
    attribute_name VARCHAR(200) NOT NULL,
    attribute_bytes BYTEA NOT NULL,
    PRIMARY KEY (session_primary_id, attribute_name)
);

-- Papel de runtime provisionado pelo responsável do banco; não é proprietário nem migrador.
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'segredinhos_app') THEN
        GRANT SELECT, INSERT, UPDATE, DELETE ON access_state, spring_session, spring_session_attributes TO segredinhos_app;
    END IF;
END $$;
