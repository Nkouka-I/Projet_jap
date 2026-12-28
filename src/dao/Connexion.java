package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * La classe <code>Connexion</code> est utilisée pour ouvrir une connexion à la base de données
 * SQLite du projet, qui contient les kana et leurs transcriptions en romaji.
 */
public class Connexion{

    /**
     * Adresse JDBC de la base de données. Le chemin du fichier <code>japonais.db</code> est relatif
     * au répertoire depuis lequel l'application est lancée.
     */
    private static final String URL = "jdbc:sqlite:japonais.db";

    /**
     * Ouvre et renvoie une connexion à la base de données, avec la vérification des clés
     * étrangères activée (SQLite la désactive par défaut).
     * <p>
     * Une nouvelle connexion est créée à chaque appel. Il est conseillé d'appeler cette
     * méthode une seule fois et de transmettre la même connexion aux classes d'accès aux données,
     * comme {@link KanaDAO}. L'appelant est responsable de la fermeture de la connexion.
     *
     * @return une nouvelle connexion ouverte vers la base de données
     * @throws ModeleException si l'ouverture de la connexion ou l'activation des clés étrangères
     *         échoue
     */
    public static Connection ouvrirConnexion() throws ModeleException {
        try{
            Connection conn = DriverManager.getConnection(URL);

            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON;");
            }
            return conn;
        } catch (SQLException e){
            throw ModeleException.depuisSqlite("Connexion", e);
        }
    }
}