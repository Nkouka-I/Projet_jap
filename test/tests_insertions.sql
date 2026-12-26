PRAGMA foreign_keys = ON;

/*
Inserer les données de la table d'abord

sqlite3 test.db < sql/tables_kana.sql
sqlite3 test.db < sql/insertion_kana.sql 
sqlite3 test.db < test/tests_insertions.sql 
*/

-- Test 1 : Doit afficher 208
Select count(*) from kana;

-- Test 2 : Doit afficher 122
Select count(*) from romaji;

-- Test 3 : Doit afficher 250
Select count(*) from kana_romaji;

-- Test 4 : Ne renvoie rien et verifie si chaque kana a un romaji
SELECT k.id_kana, k.caractere
FROM kana k
LEFT JOIN kana_romaji kr ON kr.id_kana = k.id_kana
WHERE kr.id_kana IS NULL;

-- Test 5 : Ne renvoie rien et verifie si chaque kana a un romaji principal
SELECT k.id_kana, k.caractere
FROM kana k
LEFT JOIN kana_romaji kr
       ON kr.id_kana = k.id_kana
      AND kr.est_principal = 1
WHERE kr.id_kana IS NULL;

-- Test 6 : verifie que tout les kana sont des kana
SELECT caractere 
FROM kana 
WHERE caractere NOT GLOB '[ぁ-ゖァ-ヶー]'
AND caractere NOT GLOB '[きしちにひみりぎじぢびぴキシチニヒミリギジヂビピ][ゃゅょャュョ]';