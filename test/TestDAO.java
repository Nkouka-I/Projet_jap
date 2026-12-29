import java.sql.Connection;
import java.util.List;

import dao.Connexion;
import dao.KanaDAO;
import model.Kana;
import model.KanaFiltre;
import model.ListAccent;

/** Affiche les kana dans la console : 1 = kana simples sans accent, 2 = tous. */
public class TestDAO {
    public static void main(String[] args) {
        String mode = args.length == 0 ? "" : args[0];
        KanaFiltre filtre;
        if (mode.equals("1")) {
            filtre = KanaFiltre.builder().tousAlphabets()
                    .ajouterAccent(ListAccent.aucun).ajouterCombinaison(false).build();
        } else if (mode.equals("2")) {
            filtre = KanaFiltre.toutCocher();
        } else {
            System.out.println("Utilisation : TestDAO <1 ou 2>");
            return;
        }

        try (Connection cx = Connexion.ouvrirConnexion()) {
            List<Kana> liste = new KanaDAO(cx).trouverKana(filtre);
            System.out.println("Nombre de kana trouvés : " + liste.size());
            for (int i = 0; i < liste.size(); i++) {
                // Un retour à la ligne tous les 10 kana.
                System.out.print(liste.get(i).getCaractere() + (i % 10 == 9 ? "\n" : " "));
            }
            System.out.println();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
