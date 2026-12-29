import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.sql.SQLException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dao.ModeleException;

@DisplayName("ModeleException.depuisSqlite")
class TestModeleException {

    @Test
    @DisplayName("code 19 : contrainte non respectée")
    void contraintes() {
        verifier(19, "UNIQUE constraint failed", "Test : cette valeur existe déjà.");
        verifier(19, "FOREIGN KEY constraint failed", "Test : élément lié introuvable ou encore utilisé.");
        verifier(19, "NOT NULL constraint failed", "Test : un champ obligatoire est manquant.");
        verifier(19, "CHECK constraint failed", "Test : contrainte de base de données non respectée.");
        verifier(19, null, "Test : contrainte de base de données non respectée.");
    }

    @Test
    @DisplayName("code 20 : type incompatible")
    void typeIncompatible() {
        verifier(20, "datatype mismatch", "Test : format de donnée invalide.");
    }

    @Test
    @DisplayName("code 14 : fichier impossible à ouvrir")
    void ouvertureImpossible() {
        verifier(14, "unable to open database file",
                "Impossible d'ouvrir le fichier de base de données SQLite.");
    }

    @Test
    @DisplayName("codes 5 et 6 : base occupée ou verrouillée")
    void baseOccupee() {
        verifier(5, "database is locked", "Test : la base de données est occupée, réessayez.");
        verifier(6, "table is locked", "Test : la base de données est occupée, réessayez.");
    }

    @Test
    @DisplayName("autre code : message d'origine inclus")
    void autreCode() {
        verifier(1, "no such table: kana", "Test : erreur SQLite (no such table: kana).");
    }

    private static void verifier(int code, String messageSql, String attendu) {
        SQLException origine = new SQLException(messageSql, null, code);
        ModeleException e = ModeleException.depuisSqlite("Test", origine);
        assertEquals(attendu, e.getMessage());
        assertSame(origine, e.getCause(), "l'exception d'origine doit être conservée comme cause");
    }
}
