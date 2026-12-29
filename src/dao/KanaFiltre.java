package dao;

import java.util.LinkedHashSet;
import java.util.Set;

import model.ListAccent;
import model.TypeKana;

/**
 * La classe <code>KanaFiltre</code> regroupe les critères de recherche des kana : les alphabets, les
 * accents et les modes de combinaison acceptés. Chaque critère contient au moins une valeur.
 * <p>
 * Un filtre est immuable et se construit avec un {@link Builder}, par exemple :
 * <pre>
 * KanaFiltre filtre = KanaFiltre.builder()
 *         .ajouterAlphabet(TypeKana.hiragana)
 *         .tousAccents()
 *         .ajouterCombinaison(false)
 *         .build();
 * </pre>
 *
 * @see KanaDAO#trouverKana(KanaFiltre)
 */
public final class KanaFiltre{

    // On utilise Set car une List autorise les doublons, alors que l'ordre ne compte pas ici.
    private final Set<TypeKana> alphabets;

    private final Set<ListAccent> accents;

    private final Set<Boolean> combinaisons;

    /**
     * @return l'ensemble non modifiable des alphabets, jamais vide
     */
    public Set<TypeKana> getAlphabets() {
        return alphabets;
    }

    /**
     *
     * @return l'ensemble non modifiable des accents, jamais vide ({@link ListAccent#aucun} désigne les
     *         kana sans accent)
     */
    public Set<ListAccent> getAccents() {
        return accents;
    }

    /**
     *
     * @return l'ensemble non modifiable des modes, jamais vide : <code>true</code> pour les
     *         combinaisons, <code>false</code> pour les kana simples
     */
    public Set<Boolean> getCombinaisons() {
        return combinaisons;
    }

    /**
     * Constructeur d'un filtre à partir des valeurs du builder, qui sont copiées : modifier ensuite le
     * builder ne change pas le filtre.
     *
     * @param builder le builder contenant les critères sélectionnés
     * @throws IllegalArgumentException si aucun alphabet, aucun accent ou aucun mode de combinaison
     *         n'est sélectionné
     * @see Builder#build()
     */
    private KanaFiltre(Builder builder){
        if (builder.alphabets.isEmpty()) {
            throw new IllegalArgumentException("Au moins un alphabet doit être sélectionné");
        }
        if (builder.accents.isEmpty()) {
            throw new IllegalArgumentException("Au moins un accent doit être sélectionné");
        }
        if (builder.combinaisons.isEmpty()) {
            throw new IllegalArgumentException("Au moins un mode de combinaison doit être sélectionné");
        }
        this.alphabets = Set.copyOf(builder.alphabets);
        this.accents = Set.copyOf(builder.accents);
        this.combinaisons = Set.copyOf(builder.combinaisons);
    }

    /**
     * Crée un builder vide, sans aucun critère sélectionné.
     *
     * @return un nouveau builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Crée un filtre qui accepte tous les alphabets, tous les accents, les combinaisons et les kana
     * simples.
     *
     * @return un filtre avec tous les critères sélectionnés
     */
    public static KanaFiltre toutCocher() {
        return builder()
                .tousAlphabets()
                .tousAccents()
                .toutesCombinaisons()
                .build();
    }

    /**
     * La classe <code>Builder</code> permet de construire un {@link KanaFiltre} étape par étape. Les
     * appels peuvent être enchaînés, et ajouter plusieurs fois la même valeur est sans effet.
     *
     * @see KanaFiltre#builder()
     */
    public static final class Builder {

        private final Set<TypeKana> alphabets = new LinkedHashSet<>();

        private final Set<ListAccent> accents = new LinkedHashSet<>();
  
        private final Set<Boolean> combinaisons = new LinkedHashSet<>();

        /**
         * Ajoute un alphabet aux alphabets acceptés.
         *
         * @param alphabet l'alphabet à ajouter, non <code>null</code>
         * @return ce builder
         * @throws IllegalArgumentException si <code>alphabet</code> vaut <code>null</code>
         */
        public Builder ajouterAlphabet(TypeKana alphabet) {
        if (alphabet == null) {
            throw new IllegalArgumentException("alphabet ne peut pas être null");
        }            
            alphabets.add(alphabet);
            return this;
        }

        /**
         * Ajoute les hiragana et les katakana aux alphabets acceptés.
         *
         * @return ce builder
         */
        public Builder tousAlphabets() {
            alphabets.add(TypeKana.hiragana);
            alphabets.add(TypeKana.katakana);
            return this;
        }

        /**
         * Ajoute un accent aux accents acceptés.
         *
         * @param accent l'accent à ajouter ({@link ListAccent#aucun} pour les kana sans accent), non
         *        <code>null</code>
         * @return ce builder
         * @throws IllegalArgumentException si <code>accent</code> vaut <code>null</code>
         */
        public Builder ajouterAccent(ListAccent accent) {
        if (accent == null) {
            throw new IllegalArgumentException("accent ne peut pas être null");
        }                        
            accents.add(accent);
            return this;
        }

        /**
         * Ajoute les kana sans accent, avec dakuten et avec handakuten aux accents acceptés.
         *
         * @return ce builder
         */
        public Builder tousAccents() {
            accents.add(ListAccent.aucun);
            accents.add(ListAccent.dakuten);
            accents.add(ListAccent.handakuten);
            return this;
        }

        /**
         * Ajoute un mode de combinaison aux modes acceptés.
         *
         * @param valeur <code>true</code> pour accepter les combinaisons, <code>false</code> pour accepter
         *        les kana simples
         * @return ce builder
         */
        public Builder ajouterCombinaison(boolean valeur) {
            combinaisons.add(valeur);
            return this;
        }

        /**
         * Accepte à la fois les kana simples et les combinaisons.
         *
         * @return ce builder
         */
        public Builder toutesCombinaisons() {
            combinaisons.add(false);
            combinaisons.add(true);
            return this;
        }

        /**
         * Construit le filtre avec les critères sélectionnés.
         *
         * @return le filtre construit
         * @throws IllegalArgumentException si aucun alphabet, aucun accent ou aucun mode de combinaison
         *         n'est sélectionné
         */
        public KanaFiltre build() {
            return new KanaFiltre(this);
        }
    }
}