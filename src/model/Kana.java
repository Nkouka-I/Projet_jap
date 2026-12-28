import java.util.ArrayList;
import java.util.List;

public enum ListAccent{
    AUNCUN,
    DAKUTEN,
    HANDAKUTEN
}

public enum TypeKana{
    HIRAGANA,
    KATAKANA

}

public class Kana {

    private int idKana;

    private String caractere;

    private TypeKana alphabet;

    private ArrayList<String> listRomaji = new ArrayList<>(); // avec le romaji principal

    private ListAccent accent;

    private Boolean combinaison;

    private String romajiPrincipal;

    /**
     * stock les données d'kana a partir de son identifiant
     * @param idKana l'identifiant du kana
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
        this.accent = accent;
        this.combinaison = combinaison;
        this.romajiPrincipal = romajiPrincipal;
    }

    /**
     * @return l'id du kana
     */
    public int getIdKana(){
        return this.idKana;
    }

    /**
     * @return le kana associé a cette id
     */
    public String getCaractere(){
        return this.caractere;
    }

    /**
     * @return hiragana ou katakana 
     */
    public TypeKana getAlphabet(){
        return this.alphabet;
    }

    /**
     * @return la list des romaji associé au kana recreer a l'identique
     */
    public ArrayList<String> getListRomaji(){
        ArrayList<String> copy = new ArrayList<>();
        for (String s : this.listRomaji ){
            copy.add(s);
        }
        return copy;
    }

    /**
     * @return aucun, dakuten ou handakuten
     */
    public ListAccent getAccent(){
        return this.accent;
    }

    /**
     * @return true si ce kana est un combianaison
     */
    public Boolean getCombinaison(){
        return this.combinaison;
    }

    /**
     * @return le romajiPrincipal
     */
    public String getRomajiPrincipal(){
        return this.romajiPrincipal;
    }

}
