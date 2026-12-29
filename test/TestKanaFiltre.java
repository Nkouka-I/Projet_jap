import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

import java.util.EnumSet;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import model.KanaFiltre;
import model.ListAccent;
import model.TypeKana;

@DisplayName("KanaFiltre")
class TestKanaFiltre {

    @Test
    @DisplayName("le filtre contient exactement les critères choisis, sans doublon")
    void criteresChoisis() {
        // Chaque critère est ajouté deux fois : le second ajout doit être sans effet.
        verifierSimple(builderSimple().ajouterAlphabet(TypeKana.hiragana)
                .ajouterAccent(ListAccent.aucun).ajouterCombinaison(false).build());
    }

    @Test
    @DisplayName("toutCocher sélectionne toutes les valeurs existantes")
    void toutCocher() {
        KanaFiltre f = KanaFiltre.toutCocher();
        assertEquals(EnumSet.allOf(TypeKana.class), f.getAlphabets());
        assertEquals(EnumSet.allOf(ListAccent.class), f.getAccents());
        assertEquals(Set.of(true, false), f.getCombinaisons());
    }

    @Test
    @DisplayName("modifier le builder après build() ne change pas le filtre")
    void builderCopie() {
        KanaFiltre.Builder b = builderSimple();
        KanaFiltre f = b.build();
        b.tousAlphabets().tousAccents().toutesCombinaisons();
        verifierSimple(f);
    }

    @Test
    @DisplayName("refusé : critère manquant")
    void critereManquant() {
        assertThrowsExactly(IllegalArgumentException.class,
                () -> KanaFiltre.builder().build());
        assertThrowsExactly(IllegalArgumentException.class,
                () -> KanaFiltre.builder().tousAccents().toutesCombinaisons().build());
        assertThrowsExactly(IllegalArgumentException.class,
                () -> KanaFiltre.builder().tousAlphabets().toutesCombinaisons().build());
        assertThrowsExactly(IllegalArgumentException.class,
                () -> KanaFiltre.builder().tousAlphabets().tousAccents().build());
    }

    @Test
    @DisplayName("refusé : alphabet ou accent null")
    void critereNull() {
        assertThrowsExactly(IllegalArgumentException.class, () -> KanaFiltre.builder().ajouterAlphabet(null));
        assertThrowsExactly(IllegalArgumentException.class, () -> KanaFiltre.builder().ajouterAccent(null));
    }

    @Test
    @DisplayName("refusé : modifier un filtre construit")
    void filtreNonModifiable() {
        KanaFiltre f = builderSimple().build();
        assertThrowsExactly(UnsupportedOperationException.class, () -> f.getAlphabets().add(TypeKana.katakana));
        assertThrowsExactly(UnsupportedOperationException.class, () -> f.getAccents().add(ListAccent.dakuten));
        assertThrowsExactly(UnsupportedOperationException.class, () -> f.getCombinaisons().add(true));
    }

    /** Un builder valide : hiragana, sans accent, kana simples. */
    private static KanaFiltre.Builder builderSimple() {
        return KanaFiltre.builder().ajouterAlphabet(TypeKana.hiragana)
                .ajouterAccent(ListAccent.aucun).ajouterCombinaison(false);
    }

    /** Vérifie que le filtre contient seulement les critères de builderSimple(). */
    private static void verifierSimple(KanaFiltre f) {
        assertEquals(Set.of(TypeKana.hiragana), f.getAlphabets());
        assertEquals(Set.of(ListAccent.aucun), f.getAccents());
        assertEquals(Set.of(false), f.getCombinaisons());
    }
}
