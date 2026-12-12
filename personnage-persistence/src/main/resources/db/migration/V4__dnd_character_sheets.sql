CREATE TABLE dnd_character_sheets (
    id UUID PRIMARY KEY REFERENCES character_creations(id),
    details TEXT NOT NULL
);
