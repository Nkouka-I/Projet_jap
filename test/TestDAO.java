import java.sql.Connection;
import java.util.List;

import dao.Connexion;
import dao.KanaDAO;
import model.KanaFiltre;
import dao.ModeleException;
import model.Kana;
import model.ListAccent;
import model.TypeKana;

public class TestDAO {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Utilisation : TestDAO <1 ou 2>");
            return;
        }
        try (Connection cx = Connexion.ouvrirConnexion()) {
            System.out.println("Connexion SQLite réussie !");

            KanaDAO kanaDao = new KanaDAO(cx);

            for (String s : args) {
                KanaFiltre filtre;

                if ("1".equals(s)) {
                    filtre = KanaFiltre.builder()
                            .ajouterAlphabet(TypeKana.katakana)
                            .ajouterAlphabet(TypeKana.hiragana)
                            .ajouterAccent(ListAccent.aucun)
                            .ajouterCombinaison(false)
                            .build();
                } else if ("2".equals(s)) {
                    filtre = KanaFiltre.toutCocher();
                } else {
                    System.out.println("Utilisation : TestDAO <1 ou 2>");
                    continue;
                }

                List<Kana> liste = kanaDao.trouverKana(filtre);

                System.out.println("Nombre de kana trouvés (mode " + s + ") : " + liste.size());
                int i = 1;
                for (Kana k : liste) {
                    System.out.print(k.getCaractere());
                    if (i % 10 == 0) { //esthétique
                        System.out.println();
                    }else{
                        System.out.print(" ");  //esthétique
                    }
                    i++;
                }
            }
            System.out.println();
        } catch (ModeleException e) {
            System.err.println("Erreur modèle : " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}