import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.SQLException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dao.ModeleException;

@DisplayName("ModeleException.depuisSqlite")
class TestModeleException {

    @Test
    @DisplayName("code 19, doublon")
    void doublon() {
        verifierTraduction(19, "UNIQUE constraint failed",
                "Test : cette valeur existe déjà.");
    }

    @Test
    @DisplayName("code 19, clé étrangère")
    void cleEtrangere() {
        verifierTraduction(19, "FOREIGN KEY constraint failed",
                "Test : élément lié introuvable ou encore utilisé.");
    }

    @Test
    @DisplayName("code 19, champ obligatoire")
    void champObligatoire() {
        verifierTraduction(19, "NOT NULL constraint failed",
                "Test : un champ obligatoire est manquant.");
    }

    @Test
    @DisplayName("code 19, autre contrainte")
    void autreContrainte() {
        verifierTraduction(19, "CHECK constraint failed",
                "Test : contrainte de base de données non respectée.");
    }

    @Test
    @DisplayName("code 20, type incompatible")
    void typeIncompatible() {
        verifierTraduction(20, "datatype mismatch",
                "Test : format de donnée invalide.");
    }

    @Test
    @DisplayName("code 14, fichier impossible à ouvrir")
    void ouvertureImpossible() {
        verifierTraduction(14, "unable to open database file",
                "Impossible d'ouvrir le fichier de base de données SQLite.");
    }

    @Test
    @DisplayName("code 5, base occupée")
    void baseOccupee() {
        verifierTraduction(5, "database is locked",
                "Test : la base de données est occupée, réessayez.");
    }

    @Test
    @DisplayName("code 6, base verrouillée")
    void baseVerrouillee() {
        verifierTraduction(6, "table is locked",
                "Test : la base de données est occupée, réessayez.");
    }

    @Test
    @DisplayName("autre code, message d'origine inclus")
    void autreCode() {
        verifierTraduction(1, "no such table: kana",
                "Test : erreur SQLite (no such table: kana).");
    }

    @Test
    @DisplayName("message SQL null sans plantage")
    void messageNull() {
        verifierTraduction(19, null,
                "Test : contrainte de base de données non respectée.");
    }

    // Vraies erreurs provoquées dans SQLite, puis traduites.

    @Test
    @DisplayName("refusé par SQLite : doublon")
    void doublonReel() throws SQLException {
        verifierErreurReelle("INSERT INTO romaji VALUES (50, 'a')",
                "cette valeur existe déjà");
    }

    @Test
    @DisplayName("refusé par SQLite : clé étrangère inexistante")
    void cleEtrangereReelle() throws SQLException {
        verifierErreurReelle("INSERT INTO kana_romaji VALUES (999, 1, 1)",
                "élément lié introuvable");
    }

    @Test
    @DisplayName("refusé par SQLite : champ obligatoire manquant")
    void champObligatoireReel() throws SQLException {
        verifierErreurReelle("INSERT INTO romaji VALUES (50, NULL)",
                "champ obligatoire est manquant");
    }

    @Test
    @DisplayName("refusé par SQLite : type incompatible")
    void typeIncompatibleReel() throws SQLException {
        verifierErreurReelle("INSERT INTO romaji VALUES ('abc', 'zz')",
                "format de donnée invalide");
    }

    private static void verifierTraduction(int code, String messageSql, String attendu) {
        SQLException origine = new SQLException(messageSql, null, code);
        ModeleException e = ModeleException.depuisSqlite("Test", origine);
        assertEquals(attendu, e.getMessage());
        assertSame(origine, e.getCause(), "l'exception d'origine doit être conservée comme cause");
    }

    private static void verifierErreurReelle(String sql, String extraitAttendu) throws SQLException {
        try (Connection cx = BaseMemoire.ouvrir()) {
            // assertThrows accepte les sous-classes : SQLite lance une SQLiteException.
            SQLException erreur = assertThrows(SQLException.class, () -> BaseMemoire.executer(cx, sql));
            String message = ModeleException.depuisSqlite("Test", erreur).getMessage();
            assertTrue(message.contains(extraitAttendu), "message obtenu : " + message);
        }
    }
}
