import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.File;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dao.Connexion;
import dao.KanaDAO;
import dao.ModeleException;
import model.Kana;
import model.KanaFiltre;
import model.ListAccent;
import model.TypeKana;

/**
 * Teste la connexion et la recherche sur la vraie base <code>japonais.db</code>, en lecture seule.
 * Si le fichier est absent du dossier de lancement, les tests sont ignorés, pas en échec.
 */
@DisplayName("Connexion et KanaDAO")
class TestKanaDAO {

    private Connection cx;
    private KanaDAO dao;

    @BeforeEach
    void ouvrir() throws Exception {
        // Sans ce contrôle, SQLite créerait un fichier japonais.db vide.
        assumeTrue(new File("japonais.db").length() > 0, "japonais.db absente ou vide");
        cx = Connexion.ouvrirConnexion();
        dao = new KanaDAO(cx);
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
        assertEquals(List.of(1), lireEntiers("PRAGMA foreign_keys"));
    }

    @Test
    @DisplayName("toutCocher renvoie une fois chaque kana ayant un romaji principal, trié par identifiant")
    void toutCocher() throws Exception {
        List<Integer> attendu = lireEntiers(
                "SELECT DISTINCT id_kana FROM kana_romaji WHERE est_principal = 1 ORDER BY id_kana");
        assertFalse(attendu.isEmpty(), "aucun kana avec un romaji principal dans la base");
        assertEquals(attendu, ids(dao.trouverKana(KanaFiltre.toutCocher())));
    }

    @Test
    @DisplayName("filtre par alphabet")
    void parAlphabet() throws Exception {
        for (TypeKana t : TypeKana.values()) {
            verifierFiltre(KanaFiltre.builder().ajouterAlphabet(t).tousAccents().toutesCombinaisons().build());
        }
    }

    @Test
    @DisplayName("filtre par accent")
    void parAccent() throws Exception {
        for (ListAccent a : ListAccent.values()) {
            verifierFiltre(KanaFiltre.builder().tousAlphabets().ajouterAccent(a).toutesCombinaisons().build());
        }
    }

    @Test
    @DisplayName("filtre par combinaison")
    void parCombinaison() throws Exception {
        verifierFiltre(KanaFiltre.builder().tousAlphabets().tousAccents().ajouterCombinaison(true).build());
        verifierFiltre(KanaFiltre.builder().tousAlphabets().tousAccents().ajouterCombinaison(false).build());
    }

    @Test
    @DisplayName("les trois critères à la fois, avec plusieurs accents")
    void troisCriteres() throws Exception {
        verifierFiltre(KanaFiltre.builder().ajouterAlphabet(TypeKana.hiragana)
                .ajouterAccent(ListAccent.dakuten).ajouterAccent(ListAccent.handakuten)
                .ajouterCombinaison(true).build());
    }

    @Test
    @DisplayName("le romaji principal est le bon et il est en premier")
    void principalEnPremier() throws Exception {
        boolean shiTrouve = false;
        for (Kana k : dao.trouverKana(KanaFiltre.toutCocher())) {
            assertEquals(k.getRomajiPrincipal(), k.getListRomaji().get(0), "kana id=" + k.getIdKana());
            if ("し".equals(k.getCaractere())) {
                assertEquals("shi", k.getRomajiPrincipal());
                shiTrouve = true;
            }
        }
        assertTrue(shiTrouve, "し absent de la base");
    }

    @Test
    @DisplayName("la connexion reste ouverte après la recherche")
    void connexionResteOuverte() throws Exception {
        dao.trouverKana(KanaFiltre.toutCocher());
        assertFalse(cx.isClosed());
    }

    @Test
    @DisplayName("refusé : filtre null")
    void filtreNull() {
        assertThrowsExactly(IllegalArgumentException.class, () -> dao.trouverKana(null));
    }

    @Test
    @DisplayName("refusé : recherche avec une connexion fermée")
    void connexionFermee() throws SQLException {
        cx.close();
        assertThrowsExactly(ModeleException.class, () -> dao.trouverKana(KanaFiltre.toutCocher()));
    }

    /** Compare le résultat du DAO à un tri fait en Java sur la liste complète. */
    private void verifierFiltre(KanaFiltre f) throws ModeleException {
        List<Kana> attendu = new ArrayList<>();
        for (Kana k : dao.trouverKana(KanaFiltre.toutCocher())) {
            if (f.getAlphabets().contains(k.getAlphabet()) && f.getAccents().contains(k.getAccent())
                    && f.getCombinaisons().contains(k.getCombinaison())) {
                attendu.add(k);
            }
        }
        assertEquals(ids(attendu), ids(dao.trouverKana(f)));
    }

    private static List<Integer> ids(List<Kana> liste) {
        List<Integer> ids = new ArrayList<>();
        for (Kana k : liste) {
            ids.add(k.getIdKana());
        }
        return ids;
    }

    private List<Integer> lireEntiers(String sql) throws SQLException {
        List<Integer> valeurs = new ArrayList<>();
        try (Statement st = cx.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                valeurs.add(rs.getInt(1));
            }
        }
        return valeurs;
    }
}
