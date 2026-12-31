-- Les créations historiques n'ont pas de publication configurable.
ALTER TABLE character_creations ADD COLUMN system_version BIGINT;
ALTER TABLE character_creations ADD CONSTRAINT fk_creation_configurable_publication
    FOREIGN KEY (rule_system, system_version) REFERENCES configurable_system_versions(system_id, version);
