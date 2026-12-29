import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.File;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dao.Connexion;
import dao.KanaDAO;
import model.KanaFiltre;
import model.Kana;
import model.ListAccent;
import model.TypeKana;

/**
 * Contrôle <code>japonais.db</code>, en lecture seule. Si ce fichier est absent du dossier de
 * lancement, les tests sont ignorés (« aborted » ou « skipped »), pas en échec.
 */
@DisplayName("Connexion et japonais.db")
class TestConnexion {

    private Connection cx;

    @BeforeEach
    void ouvrir() throws Exception {
        // Sans ce contrôle, SQLite créerait un fichier japonais.db vide.
        assumeTrue(new File("japonais.db").length() > 0, "japonais.db absente ou vide");
        cx = Connexion.ouvrirConnexion();
    }

    @AfterEach
    void fermer() throws SQLException {
        if (cx != null) {
            cx.close();
        }
    }

    @Test
    @DisplayName("la connexion active les clés étrangères")
    void clesEtrangeres() throws SQLException {
        assertEquals(1, lireEntier("PRAGMA foreign_keys"));
    }

    @Test
    @DisplayName("toutCocher renvoie une seule fois chaque kana ayant un romaji principal")
    void chaqueKanaUneFois() throws Exception {
        int attendu = lireEntier("SELECT COUNT(DISTINCT id_kana) FROM kana_romaji WHERE est_principal = 1");
        assertTrue(attendu > 0, "aucun kana avec un romaji principal dans la base");
        assertEquals(attendu, new KanaDAO(cx).trouverKana(KanaFiltre.toutCocher()).size());
    }

    @Test
    @DisplayName("chaque filtre simple ne renvoie que des kana conformes")
    void kanaConformes() throws Exception {
        KanaDAO dao = new KanaDAO(cx);
        int total = 0;
        for (TypeKana t : TypeKana.values()) {
            for (ListAccent a : ListAccent.values()) {
                for (boolean c : new boolean[] {false, true}) {
                    KanaFiltre f = KanaFiltre.builder().ajouterAlphabet(t).ajouterAccent(a)
                            .ajouterCombinaison(c).build();
                    for (Kana k : dao.trouverKana(f)) {
                        String kana = "kana id=" + k.getIdKana();
                        assertEquals(t, k.getAlphabet(), kana);
                        assertEquals(a, k.getAccent(), kana);
                        assertEquals(c, k.getCombinaison(), kana);
                        total++;
                    }
                }
            }
        }
        assertEquals(dao.trouverKana(KanaFiltre.toutCocher()).size(), total);
    }

    private int lireEntier(String sql) throws SQLException {
        try (Statement st = cx.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
