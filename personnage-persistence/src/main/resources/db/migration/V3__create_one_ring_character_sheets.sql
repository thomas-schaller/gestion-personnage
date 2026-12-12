CREATE TABLE one_ring_character_sheets (
    id UUID PRIMARY KEY REFERENCES character_creations(id),
    details TEXT NOT NULL
);
