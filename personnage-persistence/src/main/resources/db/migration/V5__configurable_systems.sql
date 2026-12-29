CREATE TABLE configurable_admin_lock (
    id INTEGER PRIMARY KEY
);
INSERT INTO configurable_admin_lock (id) VALUES (1);

CREATE TABLE configurable_rules (
    id VARCHAR(255) PRIMARY KEY,
    technical_version BIGINT NOT NULL CHECK (technical_version >= 0),
    definition TEXT NOT NULL
);

CREATE TABLE configurable_systems (
    id VARCHAR(32) PRIMARY KEY,
    technical_version BIGINT NOT NULL CHECK (technical_version >= 0),
    archived BOOLEAN NOT NULL,
    published_version BIGINT NOT NULL CHECK (published_version >= 0),
    configuration TEXT NOT NULL
);

CREATE TABLE configurable_system_versions (
    system_id VARCHAR(32) NOT NULL REFERENCES configurable_systems(id),
    version BIGINT NOT NULL CHECK (version > 0),
    snapshot TEXT NOT NULL,
    PRIMARY KEY (system_id, version)
);

CREATE TABLE configurable_system_rules (
    system_id VARCHAR(32) NOT NULL REFERENCES configurable_systems(id),
    rule_id VARCHAR(255) NOT NULL REFERENCES configurable_rules(id),
    PRIMARY KEY (system_id, rule_id)
);
