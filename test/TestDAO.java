import java.sql.Connection;
import java.util.List;

import dao.Connexion;
import dao.KanaDAO;
import dao.ModeleException;
import model.Kana;
import model.ListAccent;
import model.TypeKana;

public class TestDAO {
    public static void main(String[] args) {
        try (Connection cx = Connexion.ouvrirConnexion()) {
            System.out.println("Connexion SQLite réussie !");

            KanaDAO kanaDao = new KanaDAO(cx);
            List<Kana> liste = kanaDao.trouverKana(TypeKana.hiragana, ListAccent.aucun, false, false);

            System.out.println("Nombre de kana trouvés : " + liste.size());
            for (Kana k : liste) {
                System.out.println(k.getCaractere());
            }

        } catch (ModeleException e) {
            System.err.println("Erreur modèle : " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}