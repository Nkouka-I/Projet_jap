import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Crée la petite base en mémoire utilisée par les tests. Son schéma est déduit des requêtes de
 * {@link dao.KanaDAO}.
 */
public class BaseMemoire {

    public static Connection ouvrir() throws SQLException {
        Connection cx = DriverManager.getConnection("jdbc:sqlite::memory:");
        executer(cx, "PRAGMA foreign_keys = ON");
        executer(cx, "CREATE TABLE kana (id_kana INTEGER PRIMARY KEY, caractere TEXT NOT NULL, "
                + "type_kana TEXT NOT NULL, accent TEXT NOT NULL, est_combinaison INTEGER NOT NULL)");
        executer(cx, "CREATE TABLE romaji (id_romaji INTEGER PRIMARY KEY, transcription TEXT NOT NULL UNIQUE)");
        executer(cx, "CREATE TABLE kana_romaji (id_kana INTEGER NOT NULL REFERENCES kana(id_kana), "
                + "id_romaji INTEGER NOT NULL REFERENCES romaji(id_romaji), "
                + "est_principal INTEGER NOT NULL, PRIMARY KEY (id_kana, id_romaji))");
        // Insérés dans le désordre pour que le test du tri ait un sens.
        executer(cx, "INSERT INTO kana VALUES "
                + "(8, 'シャ', 'katakana', 'aucun', 1), (3, 'が', 'hiragana', 'dakuten', 0), "
                + "(1, 'あ', 'hiragana', 'aucun', 0), (6, 'パ', 'katakana', 'handakuten', 0), "
                + "(4, 'じゃ', 'hiragana', 'dakuten', 1), (2, 'し', 'hiragana', 'aucun', 0), "
                + "(7, 'ガ', 'katakana', 'dakuten', 0), (5, 'ア', 'katakana', 'aucun', 0)");
        // « si » a un identifiant plus petit que « shi », qui est pourtant le principal.
        executer(cx, "INSERT INTO romaji VALUES (1, 'a'), (2, 'si'), (3, 'shi'), (4, 'ga'), "
                + "(5, 'ja'), (6, 'pa'), (7, 'sha')");
        executer(cx, "INSERT INTO kana_romaji VALUES (1, 1, 1), (2, 2, 0), (2, 3, 1), (3, 4, 1), "
                + "(4, 5, 1), (5, 1, 1), (6, 6, 1), (7, 4, 1), (8, 7, 1)");
        return cx;
    }

    public static void executer(Connection cx, String sql) throws SQLException {
        try (Statement st = cx.createStatement()) {
            st.execute(sql);
        }
    }
}
