package model;
 
import java.util.ArrayList;
import java.util.List;
 
 
/**
 * La classe <code>Kana</code> représente un kana, c'est-à-dire un caractère (ou une combinaison de
 * caractères) d'un des deux syllabaires japonais, avec ses transcriptions en romaji. Un kana n'est
 * pas modifiable après sa création.
 *
 * @see TypeKana
 * @see ListAccent
 */
public class Kana {
 
    private int idKana;

    private String caractere;

    private TypeKana alphabet;

    private ArrayList<String> listRomaji = new ArrayList<>();

    private ListAccent accent;

    private Boolean combinaison;

    private String romajiPrincipal;
 
    /**
     * Constructeur d'un kana à partir de toutes ses données. La liste des romaji est copiée : la
     * modifier ensuite ne change pas le kana.
     *
     * @param idKana l'identifiant du kana dans la base de données
     * @param caractere l'écriture japonaise du kana
     * @param alphabet l'alphabet du kana
     * @param listRomaji toutes les transcriptions en romaji du kana, y compris la principale
     * @param accent l'accent du kana
     * @param combinaison <code>true</code> si le kana est une combinaison
     * @param romajiPrincipal la transcription principale, qui doit être présente dans
     *        <code>listRomaji</code>
     * @throws IllegalArgumentException si <code>romajiPrincipal</code> est absent de
     *         <code>listRomaji</code>
     * @throws NullPointerException si <code>listRomaji</code> ou <code>romajiPrincipal</code> vaut
     *         <code>null</code>, ou si la liste contient un élément <code>null</code>
     */
    public Kana(int idKana, String caractere, TypeKana alphabet, 
                ArrayList<String> listRomaji, ListAccent accent, 
                Boolean combinaison, String romajiPrincipal){
        
        List<String> copieRomaji = List.copyOf(listRomaji);
        if (!copieRomaji.contains(romajiPrincipal)) {
            throw new IllegalArgumentException(
                "romajiPrincipal (" + romajiPrincipal + ") doit être présent dans listRomaji"
            );
        }
        this.idKana = idKana;
        this.caractere = caractere;
        this.alphabet = alphabet;
        this.listRomaji = new ArrayList<>(listRomaji);
        this.accent = accent;
        this.combinaison = combinaison;
        this.romajiPrincipal = romajiPrincipal;
    }
 
    /**
     *
     * @return l'identifiant du kana dans la base de données
     */
    public int getIdKana(){
        return this.idKana;
    }
 
    /**
     * @return le ou les caractères japonais du kana
     */
    public String getCaractere(){
        return this.caractere;
    }
 
    /**
     *
     * @return hiragana ou katakana
     */
    public TypeKana getAlphabet(){
        return this.alphabet;
    }
 
    /**
     *     
     * @return une copie de la liste des romaji : la modifier ne change pas le kana
     */
    public ArrayList<String> getListRomaji(){
        ArrayList<String> copy = new ArrayList<>();
        for (String s : this.listRomaji ){
            copy.add(s);
        }
        return copy;
    }
 
    /**
     *
     * @return aucun, dakuten ou handakuten
     */
    public ListAccent getAccent(){
        return this.accent;
    }
 
    /**
     *
     * @return <code>true</code> si le kana est une combinaison, <code>false</code> sinon
     */
    public Boolean getCombinaison(){
        return this.combinaison;
    }
 
    /**
     *
     * @return le romaji principal
     */
    public String getRomajiPrincipal(){
        return this.romajiPrincipal;
    }
 
}
 