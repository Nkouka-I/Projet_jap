package dao;

import java.sql.SQLException;

/**
 * La classe <code>ModeleException</code> est utilisée pour signaler une erreur du modèle :
 * donnée invalide ou problème d'accès à la base de données. Son message est destiné à être
 * affiché tel quel à l'utilisateur.
 *
 * @version 1.0
 * @author Tiago Alves--Le Du 
 */
public class ModeleException extends Exception {

    /**
     * Numéro de version de la classe, nécessaire car <code>Exception</code> est sérialisable.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Constructeur d'une erreur avec un message lisible.
     *
     * @param message le message destiné à l'utilisateur
     */
    public ModeleException(String message) {
        super(message);
    }

    /**
     * Constructeur d'une erreur avec un message lisible et sa cause technique.
     *
     * @param message le message destiné à l'utilisateur
     * @param cause l'exception d'origine
     */
    public ModeleException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Traduit une SQLException spécifique à SQLite en ModeleException lisible.
     *
     * @param action l'action en cours (par exemple « Création du contact »)
     * @param e l'exception SQL d'origine
     * @return l'erreur du modèle correspondante
     */
    public static ModeleException depuisSqlite(String action, SQLException e) {
        int code = e.getErrorCode();
        String msg = (e.getMessage() != null) ? e.getMessage().toLowerCase() : "";

        // Code 19 : SQLITE_CONSTRAINT (doublon, clé étrangère, champ vide)
        if (code == 19) {
            if (msg.contains("unique")) {
                return new ModeleException(
                    action + " : cette valeur existe déjà.", e);
            }
            if (msg.contains("foreign key")) {
                return new ModeleException(
                    action + " : élément lié introuvable ou encore utilisé.", e);
            }
            if (msg.contains("not null")) {
                return new ModeleException(
                    action + " : un champ obligatoire est manquant.", e);
            }
            return new ModeleException(
                action + " : contrainte de base de données non respectée.", e);
        }

        // Code 20 : SQLITE_MISMATCH (type de donnée incompatible)
        if (code == 20) {
            return new ModeleException(
                action + " : format de donnée invalide.", e);
        }

        // Code 14 : SQLITE_CANTOPEN (fichier .db introuvable ou dossier inexistant)
        if (code == 14) {
            return new ModeleException(
                "Impossible d'ouvrir le fichier de base de données SQLite.", e);
        }

        // Code 5 ou 6 : SQLITE_BUSY / SQLITE_LOCKED (base verrouillée)
        if (code == 5 || code == 6) {
            return new ModeleException(
                action + " : la base de données est occupée, réessayez.", e);
        }

        // Autres erreurs (syntaxe SQL, table inexistante, etc.)
        return new ModeleException(
            action + " : erreur SQLite (" + e.getMessage() + ").", e);
    }
}