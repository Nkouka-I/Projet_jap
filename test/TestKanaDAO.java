import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dao.KanaDAO;
import model.KanaFiltre;
import dao.ModeleException;
import model.Kana;
import model.ListAccent;
import model.TypeKana;

@DisplayName("KanaDAO (base en mémoire)")
class TestKanaDAO {

    private Connection cx;
    private KanaDAO dao;

    /** Avant chaque test : une base neuve, pour que les tests soient indépendants. */
    @BeforeEach
    void ouvrirBase() throws SQLException {
        cx = BaseMemoire.ouvrir();
        dao = new KanaDAO(cx);
    }

    @AfterEach
    void fermerBase() throws SQLException {
        cx.close();
    }

    @Test
    @DisplayName("toutCocher renvoie tous les kana, triés par identifiant")
    void toutCocher() throws ModeleException {
        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7, 8), ids(KanaFiltre.toutCocher()));
    }

    @Test
    @DisplayName("filtre par alphabet")
    void parAlphabet() throws ModeleException {
        assertEquals(List.of(5, 6, 7, 8), ids(KanaFiltre.builder()
                .ajouterAlphabet(TypeKana.katakana).tousAccents().toutesCombinaisons().build()));
    }

    @Test
    @DisplayName("filtre par accent")
    void parAccent() throws ModeleException {
        assertEquals(List.of(3, 4, 7), ids(KanaFiltre.builder()
                .tousAlphabets().ajouterAccent(ListAccent.dakuten).toutesCombinaisons().build()));
    }

    @Test
    @DisplayName("filtre sur les combinaisons seulement")
    void combinaisonsSeulement() throws ModeleException {
        assertEquals(List.of(4, 8), ids(KanaFiltre.builder()
                .tousAlphabets().tousAccents().ajouterCombinaison(true).build()));
    }

    @Test
    @DisplayName("filtre sur les kana simples seulement")
    void simplesSeulement() throws ModeleException {
        assertEquals(List.of(1, 2, 3, 5, 6, 7), ids(KanaFiltre.builder()
                .tousAlphabets().tousAccents().ajouterCombinaison(false).build()));
    }

    @Test
    @DisplayName("plusieurs accents sélectionnés")
    void plusieursAccents() throws ModeleException {
        assertEquals(List.of(3, 4, 6, 7), ids(KanaFiltre.builder().tousAlphabets()
                .ajouterAccent(ListAccent.dakuten).ajouterAccent(ListAccent.handakuten)
                .toutesCombinaisons().build()));
    }

    @Test
    @DisplayName("les trois critères doivent être respectés à la fois")
    void troisCriteres() throws ModeleException {
        assertEquals(List.of(4), ids(filtre(ListAccent.dakuten)));
    }

    @Test
    @DisplayName("liste vide si aucun kana ne correspond")
    void aucunResultat() throws ModeleException {
        assertEquals(List.of(), ids(filtre(ListAccent.handakuten)));
    }

    @Test
    @DisplayName("les données du kana sont lues correctement")
    void donneesLues() throws ModeleException {
        Kana k = dao.trouverKana(filtre(ListAccent.dakuten)).get(0);
        assertEquals("じゃ", k.getCaractere());
        assertEquals(TypeKana.hiragana, k.getAlphabet());
        assertEquals(ListAccent.dakuten, k.getAccent());
        assertTrue(k.getCombinaison());
        assertEquals("ja", k.getRomajiPrincipal());
    }

    @Test
    @DisplayName("tous les romaji sont renvoyés, le principal en premier")
    void principalEnPremier() throws ModeleException {
        Kana k = dao.trouverKana(KanaFiltre.toutCocher()).get(1);
        assertEquals("shi", k.getRomajiPrincipal());
        assertEquals(List.of("shi", "si"), k.getListRomaji());
    }

    @Test
    @DisplayName("un kana sans romaji principal n'est pas renvoyé")
    void sansRomajiPrincipal() throws Exception {
        // 100 : aucun romaji ; 101 : un romaji, mais pas principal
        BaseMemoire.executer(cx, "INSERT INTO kana VALUES (100, 'x', 'hiragana', 'aucun', 0)");
        BaseMemoire.executer(cx, "INSERT INTO kana VALUES (101, 'y', 'hiragana', 'aucun', 0)");
        BaseMemoire.executer(cx, "INSERT INTO kana_romaji VALUES (101, 1, 0)");
        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7, 8), ids(KanaFiltre.toutCocher()));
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
    @DisplayName("refusé : recherche dans une base sans tables")
    void baseSansTables() throws SQLException {
        try (Connection vide = DriverManager.getConnection("jdbc:sqlite::memory:")) {
            KanaDAO daoVide = new KanaDAO(vide);
            assertThrowsExactly(ModeleException.class, () -> daoVide.trouverKana(KanaFiltre.toutCocher()));
        }
    }

    @Test
    @DisplayName("refusé : recherche avec une connexion fermée")
    void connexionFermee() throws SQLException {
        cx.close();
        assertThrowsExactly(ModeleException.class, () -> dao.trouverKana(KanaFiltre.toutCocher()));
    }

    private List<Integer> ids(KanaFiltre f) throws ModeleException {
        List<Integer> ids = new ArrayList<>();
        for (Kana k : dao.trouverKana(f)) {
            ids.add(k.getIdKana());
        }
        return ids;
    }

    /** Les combinaisons en hiragana qui ont cet accent. */
    private static KanaFiltre filtre(ListAccent accent) {
        return KanaFiltre.builder().ajouterAlphabet(TypeKana.hiragana)
                .ajouterAccent(accent).ajouterCombinaison(true).build();
    }
}
