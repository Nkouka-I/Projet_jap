package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * La classe <code>Connexion</code> est utilisée pour ouvrir la connexion à la base de données
 * du projet.
 */
public class Connexion{

    /**
     * Adresse JDBC de la base de données.
     */
    private static final String URL = "jdbc:sqlite:japonais.db";

    /**
     * Ouvre et renvoie une connexion à la base de données. Une nouvelle connexion est créée
     * à chaque appel : il est conseillé de l'appeler une seule fois et de transmettre la
     * même connexion aux classes d'accès aux données.
     *
     * @return la connexion à la base de données
     * @throws ModeleException si la connexion échoue
     */
    public static Connection Instance() throws ModeleException {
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