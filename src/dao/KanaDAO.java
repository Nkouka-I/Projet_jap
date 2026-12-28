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
 * La classe <code>KanaDAO</code> est utilisée pour accéder aux kana dans la base de
 * données : elle regroupe les requêtes SQL sur les tables <code>Kana</code> et
 * <code>Contact_etiquette</code> (opérations CRUD).
 */
public class KanaDAO {
    /**
     * Connexion à la base de données utilisée pour toutes les requêtes.
     */
    private final Connection cx;

    /**
     * Constructeur d'un accès aux kana.
     *
     * @param cx la connexion ouverte vers la base de données
     */
    public KanaDAO(Connection cx){
        this.cx = cx;
    }

    /**
    * Enregistre un nouveau kana. L'opération est faite dans une transaction : 
    * si une requête échoue, rien n'est enregistré.
    * 
    * @param  
    */
    public List<Kana> trouverKana(TypeKana alphabet, ListAccent accent, 
                                Boolean combinaison)throws ModeleException{
        String sql ="SELECT k.id_kana, k.caractere, k.type_kana, k.accent, k.est_combinaison, " +
                    "r.transcription AS romaji_principal " +
                    "FROM kana k " +
                    "JOIN kana_romaji kr ON kr.id_kana = k.id_kana " +
                    "JOIN romaji r ON r.id_romaji = kr.id_romaji " +
                    "WHERE kr.est_principal = 1 " +
                    "AND k.type_kana = ? AND k.accent = ? AND k.est_combinaison = ? " +
                    "ORDER BY k.id_kana";
        
        List<Kana> resultat = new ArrayList<>();

        try (PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, alphabet.name());
            ps.setString(2, accent.name());
            ps.setBoolean(3, combinaison);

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
