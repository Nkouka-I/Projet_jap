package dao;

import java.sql.SQLException;

/**
 * La classe <code>ModeleException</code> est utilisée pour signaler un problème d'accès à la base
 * de données SQLite ou une donnée refusée par celle-ci. Son message est en français et destiné à
 * être affiché à l'utilisateur ; l'erreur technique d'origine reste disponible avec
 * {@link #getCause()}.
 * @author Tiago Alves--Le Du (version d'origine, projet SAE 3.1)
 * @author <ton nom> (adaptation au projet Japonais)
 */
public class ModeleException extends Exception {

    /**
     * Numéro de version de la classe, utile car <code>Exception</code> est sérialisable.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Constructeur d'une erreur avec un message lisible, sans cause technique.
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
     * Traduit une <code>SQLException</code> venant de SQLite en <code>ModeleException</code> lisible,
     * selon son code d'erreur :
     * <ul>
     * <li>19 : contrainte non respectée (doublon, clé étrangère, champ obligatoire manquant) ;</li>
     * <li>20 : type de donnée incompatible ;</li>
     * <li>14 : fichier de base de données impossible à ouvrir ;</li>
     * <li>5 ou 6 : base de données occupée ou verrouillée ;</li>
     * <li>autre code : message générique contenant le message SQLite d'origine.</li>
     * </ul>
     * L'exception est renvoyée et non lancée : c'est à l'appelant d'utiliser <code>throw</code>.
     *
     * @param action l'action en cours, placée au début du message sauf pour le code 14 (par exemple
     *        « Recherche des kana »)
     * @param e l'exception SQL d'origine, conservée comme cause
     * @return l'erreur correspondante, prête à être lancée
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