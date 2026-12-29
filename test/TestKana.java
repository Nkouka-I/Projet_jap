import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

import java.util.ArrayList;
import java.util.Arrays;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import model.Kana;
import model.ListAccent;
import model.TypeKana;

@DisplayName("Kana")
class TestKana {

    @Test
    @DisplayName("un kana valide conserve toutes ses données")
    void kanaValide() {
        Kana k = kana(liste("shi", "si"), "shi");
        assertEquals(7, k.getIdKana());
        assertEquals("し", k.getCaractere());
        assertEquals(TypeKana.hiragana, k.getAlphabet());
        assertEquals(liste("shi", "si"), k.getListRomaji());
        assertEquals(ListAccent.aucun, k.getAccent());
        assertFalse(k.getCombinaison());
        assertEquals("shi", k.getRomajiPrincipal());
    }

    @Test
    @DisplayName("modifier la liste d'origine ou la liste renvoyée ne change pas le kana")
    void listeCopiee() {
        ArrayList<String> origine = liste("shi", "si");
        Kana k = kana(origine, "shi");
        origine.clear();
        assertEquals(liste("shi", "si"), k.getListRomaji());
        k.getListRomaji().clear();
        assertEquals(liste("shi", "si"), k.getListRomaji());
    }

    @Test
    @DisplayName("refusé : romaji principal absent de la liste, ou liste vide")
    void principalAbsent() {
        assertThrowsExactly(IllegalArgumentException.class, () -> kana(liste("si"), "shi"));
        assertThrowsExactly(IllegalArgumentException.class, () -> kana(liste(), "shi"));
    }

    @Test
    @DisplayName("refusé : liste, romaji principal ou élément de la liste null")
    void valeursNull() {
        assertThrowsExactly(NullPointerException.class, () -> kana(null, "shi"));
        assertThrowsExactly(NullPointerException.class, () -> kana(liste("shi"), null));
        assertThrowsExactly(NullPointerException.class, () -> kana(liste("shi", null), "shi"));
    }

    private static Kana kana(ArrayList<String> romaji, String principal) {
        return new Kana(7, "し", TypeKana.hiragana, romaji, ListAccent.aucun, false, principal);
    }

    private static ArrayList<String> liste(String... valeurs) {
        return new ArrayList<>(Arrays.asList(valeurs));
    }
}
