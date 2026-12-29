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
    @DisplayName("le filtre contient exactement les critères choisis")
    void criteresChoisis() {
        KanaFiltre f = KanaFiltre.builder().ajouterAlphabet(TypeKana.hiragana)
                .ajouterAccent(ListAccent.dakuten).ajouterCombinaison(true).build();
        assertEquals(Set.of(TypeKana.hiragana), f.getAlphabets());
        assertEquals(Set.of(ListAccent.dakuten), f.getAccents());
        assertEquals(Set.of(true), f.getCombinaisons());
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
    @DisplayName("ajouter deux fois la même valeur est sans effet")
    void doublonsIgnores() {
        KanaFiltre f = builderSimple().ajouterAlphabet(TypeKana.hiragana)
                .ajouterAccent(ListAccent.aucun).ajouterCombinaison(false).build();
        assertEquals(1, f.getAlphabets().size());
        assertEquals(1, f.getAccents().size());
        assertEquals(1, f.getCombinaisons().size());
    }

    @Test
    @DisplayName("modifier le builder après build() ne change pas le filtre")
    void builderCopie() {
        KanaFiltre.Builder b = builderSimple();
        KanaFiltre f = b.build();
        b.tousAlphabets().tousAccents().toutesCombinaisons();
        assertEquals(Set.of(TypeKana.hiragana), f.getAlphabets());
        assertEquals(Set.of(ListAccent.aucun), f.getAccents());
        assertEquals(Set.of(false), f.getCombinaisons());
    }

    @Test
    @DisplayName("refusé : filtre sans aucun critère")
    void sansCritere() {
        assertThrowsExactly(IllegalArgumentException.class, () -> KanaFiltre.builder().build());
    }

    @Test
    @DisplayName("refusé : filtre sans alphabet")
    void sansAlphabet() {
        assertThrowsExactly(IllegalArgumentException.class,
                () -> KanaFiltre.builder().tousAccents().toutesCombinaisons().build());
    }

    @Test
    @DisplayName("refusé : filtre sans accent")
    void sansAccent() {
        assertThrowsExactly(IllegalArgumentException.class,
                () -> KanaFiltre.builder().tousAlphabets().toutesCombinaisons().build());
    }

    @Test
    @DisplayName("refusé : filtre sans mode de combinaison")
    void sansCombinaison() {
        assertThrowsExactly(IllegalArgumentException.class,
                () -> KanaFiltre.builder().tousAlphabets().tousAccents().build());
    }

    @Test
    @DisplayName("refusé : alphabet null")
    void alphabetNull() {
        assertThrowsExactly(IllegalArgumentException.class, () -> KanaFiltre.builder().ajouterAlphabet(null));
    }

    @Test
    @DisplayName("refusé : accent null")
    void accentNull() {
        assertThrowsExactly(IllegalArgumentException.class, () -> KanaFiltre.builder().ajouterAccent(null));
    }

    @Test
    @DisplayName("refusé : modifier les alphabets d'un filtre construit")
    void alphabetsNonModifiables() {
        KanaFiltre f = builderSimple().build();
        assertThrowsExactly(UnsupportedOperationException.class, () -> f.getAlphabets().add(TypeKana.katakana));
    }

    @Test
    @DisplayName("refusé : modifier les accents d'un filtre construit")
    void accentsNonModifiables() {
        KanaFiltre f = builderSimple().build();
        assertThrowsExactly(UnsupportedOperationException.class, () -> f.getAccents().add(ListAccent.dakuten));
    }

    @Test
    @DisplayName("refusé : modifier les combinaisons d'un filtre construit")
    void combinaisonsNonModifiables() {
        KanaFiltre f = builderSimple().build();
        assertThrowsExactly(UnsupportedOperationException.class, () -> f.getCombinaisons().add(true));
    }

    /** Un builder valide : hiragana, sans accent, kana simples. */
    private static KanaFiltre.Builder builderSimple() {
        return KanaFiltre.builder().ajouterAlphabet(TypeKana.hiragana)
                .ajouterAccent(ListAccent.aucun).ajouterCombinaison(false);
    }
}
