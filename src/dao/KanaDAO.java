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
 * @see KanaFiltre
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
     * Construit la liste de paramètres <code>?</code> à insérer dans une clause SQL <code>IN</code>,
     * par exemple <code>"?, ?, ?"</code> pour <code>count</code> égal à 3.
     *
     * @param count le nombre de paramètres voulus
     * @return les <code>?</code> séparés par des virgules, ou une chaîne vide si <code>count</code>
     *         vaut 0
     */
    private String placeholders(int count) {
        // String etant immuable, StringBuilder est plus efficace et évite de recréer une String à chaque itération
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append("?");
        }
        return sb.toString();
    }
 
    /**
     * Recherche les kana correspondant au filtre donné, triés par identifiant croissant. Un kana est
     * retenu si son alphabet, son accent et son mode de combinaison figurent tous les trois parmi les
     * valeurs sélectionnées dans le filtre. Chaque kana est renvoyé avec tous ses romaji. Un kana sans
     * romaji principal dans la base n'est pas renvoyé.
     *
     * @param filtre les critères de recherche (alphabets, accents et modes de combinaison), non
     *        <code>null</code>
     * @return la liste des kana trouvés, vide si aucun ne correspond
     * @throws IllegalArgumentException si <code>filtre</code> vaut <code>null</code>
     * @throws ModeleException si une requête sur la base de données échoue, ou si le romaji principal
     *         d'un kana est absent de la liste de ses romaji
     * @see KanaFiltre
     */
    public List<Kana> trouverKana(KanaFiltre filtre) throws ModeleException{
        if (filtre == null) {
            throw new IllegalArgumentException("filtre ne peut pas être null");
        }
        
        List<String> alphabets = new ArrayList<>();
        for (TypeKana type : filtre.getAlphabets()) {
            alphabets.add(type.name());
        }

        List<String> accents = new ArrayList<>();
        for (ListAccent acc : filtre.getAccents()) {
            accents.add(acc.name());
        }

        List<Boolean> combinaisons = new ArrayList<>();
        for (Boolean comb : filtre.getCombinaisons()) {
            combinaisons.add(comb);
        }
        
        String sql = "SELECT DISTINCT k.id_kana, k.caractere, k.type_kana, k.accent, k.est_combinaison, " +
                "r.transcription AS romaji_principal " +
                "FROM kana k " +
                "JOIN kana_romaji kr ON kr.id_kana = k.id_kana " +
                "JOIN romaji r ON r.id_romaji = kr.id_romaji " +
                "WHERE kr.est_principal = 1 " +
                "AND k.type_kana IN (" + placeholders(alphabets.size()) + ") " +
                "AND k.accent IN (" + placeholders(accents.size()) + ") " +
                "AND k.est_combinaison IN (" + placeholders(combinaisons.size()) + ") " +
                "ORDER BY k.id_kana";

        List<Kana> resultat = new ArrayList<>();
 
        try (PreparedStatement ps = cx.prepareStatement(sql)) {
            int idx = 1;
            for (String alphabet : alphabets) {
                ps.setString(idx++, alphabet);
            }
            for (String accent : accents) {
                ps.setString(idx++, accent);
            }
            for (Boolean combinaison : combinaisons) {
                ps.setBoolean(idx++, combinaison);
            }
 
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id_kana");
                    String caractere = rs.getString("caractere");
                    TypeKana type = TypeKana.valueOf(rs.getString("type_kana"));
                    ListAccent acc = ListAccent.valueOf(rs.getString("accent"));
                    Boolean estCombinaison = rs.getBoolean("est_combinaison");
                    String romajiPrincipal = rs.getString("romaji_principal");

                    if (romajiPrincipal == null) {
                        continue;
                    }

                    ArrayList<String> listRomaji = trouverListRomaji(id);
                    if (!listRomaji.contains(romajiPrincipal)) {
                        throw new ModeleException(
                                "Romaji principal absent de la liste pour kana id=" + id
                        );
                    }

                    resultat.add(new Kana(id, caractere, type, listRomaji, acc, estCombinaison, 
                                        romajiPrincipal));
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