package dao;
 
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
 
import model.Kana;
import model.ListAccent;
import model.TypeKana;
 
/**
 * La classe <code>KanaDAO</code> est utilisée pour lire les kana dans la base de données : elle
 * regroupe les requêtes SQL sur les tables <code>kana</code>, <code>romaji</code> et
 * <code>kana_romaji</code> (association entre un kana et ses transcriptions).
 *
 * @see Kana
 */
public class KanaDAO {
    /**
     * Connexion à la base de données utilisée pour toutes les requêtes.
     */
    private final Connection cx;
 
    /**
     * Constructeur d'un accès aux kana. La connexion n'est pas fermée par cette classe : cela reste
     * à la charge de l'appelant.
     *
     * @param cx la connexion ouverte vers la base de données
     * @see Connexion#ouvrirConnexion()
     */
    public KanaDAO(Connection cx){
        this.cx = cx;
    }
 
    /**
     * Recherche les kana correspondant aux critères donnés, triés par identifiant croissant. Chaque
     * kana est renvoyé avec tous ses romaji. Un kana sans romaji principal dans la base n'est pas
     * renvoyé.
     *
     * @param alphabet l'alphabet recherché, pris en compte seulement si <code>deuxChoix</code> vaut
     *        <code>false</code>
     * @param accent l'accent recherché ({@link ListAccent#aucun} pour les kana sans accent), non
     *        <code>null</code>
     * @param combinaison <code>true</code> pour obtenir uniquement les combinaisons,
     *        <code>false</code> pour obtenir uniquement les kana simples, non <code>null</code>
     * @param deuxChoix <code>true</code> pour chercher à la fois dans les hiragana et les katakana,
     *        <code>false</code> pour chercher uniquement dans <code>alphabet</code>
     * @return la liste des kana trouvés, vide si aucun ne correspond
     * @throws ModeleException si une requête sur la base de données échoue
     */
    public List<Kana> trouverKana(TypeKana alphabet, ListAccent accent, 
                                Boolean combinaison, boolean deuxChoix)throws ModeleException{
        String sql;
        if (deuxChoix){
            //Si hiragana et katakana selectionné
            sql ="SELECT k.id_kana, k.caractere, k.type_kana, k.accent, k.est_combinaison, " +
                        "r.transcription AS romaji_principal " +
                        "FROM kana k " +
                        "JOIN kana_romaji kr ON kr.id_kana = k.id_kana " +
                        "JOIN romaji r ON r.id_romaji = kr.id_romaji " +
                        "WHERE kr.est_principal = 1 " +
                        "AND k.accent = ? AND k.est_combinaison = ? " +
                        "ORDER BY k.id_kana";
        }else{
            //Si hiragana ou katakana selectionné
            sql ="SELECT k.id_kana, k.caractere, k.type_kana, k.accent, k.est_combinaison, " +
                        "r.transcription AS romaji_principal " +
                        "FROM kana k " +
                        "JOIN kana_romaji kr ON kr.id_kana = k.id_kana " +
                        "JOIN romaji r ON r.id_romaji = kr.id_romaji " +
                        "WHERE kr.est_principal = 1 " +
                        "AND k.type_kana = ? AND k.accent = ? AND k.est_combinaison = ? " +
                        "ORDER BY k.id_kana";
        }
        
        List<Kana> resultat = new ArrayList<>();
 
        try (PreparedStatement ps = cx.prepareStatement(sql)) {
            if (deuxChoix) {
                ps.setString(1, accent.name());
                ps.setBoolean(2, combinaison);
            } else {
                ps.setString(1, alphabet.name());
                ps.setString(2, accent.name());
                ps.setBoolean(3, combinaison);
            }
 
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id_kana");
                    String caractere = rs.getString("caractere");
                    TypeKana type = TypeKana.valueOf(rs.getString("type_kana"));
                    ListAccent acc = ListAccent.valueOf(rs.getString("accent"));
                    Boolean estCombinaison = rs.getBoolean("est_combinaison");
                    String romajiPrincipal = rs.getString("romaji_principal");
                    resultat.add(new Kana(id, caractere, type, trouverListRomaji(id), acc, 
                                        estCombinaison, romajiPrincipal));
                }
            }
            return resultat;
        } catch (SQLException e) {
            throw ModeleException.depuisSqlite("Recherche des kana", e);
        }
        
    }
 
    /**
     * Recherche toutes les transcriptions en romaji d'un kana, le romaji principal en premier.
     *
     * @param idKana l'identifiant du kana
     * @return la liste des romaji du kana, vide si aucun n'est associé
     * @throws SQLException si la requête échoue ; l'erreur est traduite en {@link ModeleException}
     *         par la méthode appelante
     */
    private ArrayList<String> trouverListRomaji(int idKana) throws SQLException {
        String sql = "SELECT r.transcription " +
                    "FROM romaji r " +
                    "JOIN kana_romaji kr ON kr.id_romaji = r.id_romaji " +
                    "WHERE kr.id_kana = ? " +
                    "ORDER BY kr.est_principal DESC"; // pour le principal en premier
 
        ArrayList<String> listRomaji = new ArrayList<>();
        try (PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setInt(1, idKana);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    listRomaji.add(rs.getString("transcription"));
                }
            }
        }
        return listRomaji;
    }
}
 