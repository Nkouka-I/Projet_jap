package model;

/**
 * L'énumération <code>ListAccent</code> donne les accents possibles d'un kana, c'est-à-dire les
 * signes qui modifient sa prononciation.
 * <p>
 * Les noms des constantes doivent être identiques aux valeurs de la colonne
 * <code>accent</code> de la table <code>kana</code>, car ils servent à la conversion.
 */
public enum ListAccent{
    
    aucun,
    dakuten,
    handakuten
}