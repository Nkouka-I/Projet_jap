.bail on
PRAGMA foreign_keys = ON;

-- table temporaire pour l'importation des données et suppression auto si erreur
DROP TABLE IF EXISTS temp.import_kana;
CREATE TEMP TABLE import_kana (
    caractere TEXT,
    type_kana TEXT,
    accent TEXT,
    est_combinaison INTEGER,
    romaji TEXT,
    est_principal INTEGER
);

.import --csv --skip 1 sql/insertion_kana.csv import_kana

BEGIN TRANSACTION;

    INSERT INTO kana (caractere, type_kana, accent, est_combinaison)
    SELECT DISTINCT i.caractere, i.type_kana, i.accent, i.est_combinaison
    FROM import_kana i;

    INSERT INTO romaji (transcription)
    SELECT DISTINCT i.romaji
    FROM import_kana i;

    INSERT INTO kana_romaji (id_kana, id_romaji, est_principal)
    SELECT k.id_kana, r.id_romaji, i.est_principal
    FROM import_kana i
    JOIN kana k ON k.caractere = i.caractere
    JOIN romaji r ON r.transcription = i.romaji;

COMMIT;

DROP TABLE import_kana;