PRAGMA foreign_keys = ON;

-- Préparation
INSERT INTO kana (id_kana, caractere, type_kana, accent, est_combinaison)
VALUES (12, 'し', 'hiragana', 'aucun', 0);
INSERT INTO romaji (id_romaji, transcription) VALUES (30, 'shi');
INSERT INTO romaji (id_romaji, transcription) VALUES (31, 'si');

-- Test 1 : doit RÉUSSIR (un premier principal)
INSERT INTO kana_romaji (id_kana, id_romaji, est_principal) VALUES (12, 30, 1);

-- Test 2 : doit ÉCHOUER avec "UNIQUE constraint failed"
INSERT INTO kana_romaji (id_kana, id_romaji, est_principal) VALUES (12, 31, 1);

-- Test 3 : doit RÉUSSIR (un romaji secondaire est autorisé)
INSERT INTO kana_romaji (id_kana, id_romaji, est_principal) VALUES (12, 31, 0);