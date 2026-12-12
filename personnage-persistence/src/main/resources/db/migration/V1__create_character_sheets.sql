CREATE TABLE character_sheets (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    rule_system VARCHAR(32) NOT NULL,
    version BIGINT NOT NULL CHECK (version >= 0),
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    details TEXT NOT NULL
);

CREATE INDEX idx_character_sheets_created ON character_sheets (created_at, id);
CREATE INDEX idx_character_sheets_system_created ON character_sheets (rule_system, created_at, id);
