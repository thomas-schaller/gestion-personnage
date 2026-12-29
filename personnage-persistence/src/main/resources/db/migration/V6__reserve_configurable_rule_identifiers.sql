-- Ne pas réutiliser un identifiant supprimé : une ancienne version 0 ne doit
-- jamais permettre de modifier une règle nouvellement créée sous le même id.
CREATE TABLE configurable_rule_identifiers (
    id VARCHAR(255) PRIMARY KEY
);

INSERT INTO configurable_rule_identifiers (id)
SELECT id FROM configurable_rules;

ALTER TABLE configurable_rules ADD CONSTRAINT fk_configurable_rule_identifier
    FOREIGN KEY (id) REFERENCES configurable_rule_identifiers(id);
