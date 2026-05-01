package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    private String url = "jdbc:mysql://localhost:3306/gestion_scolarite";
    private String username = "root";
    private String password = "";


    private DatabaseConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(url, username, password);
            System.out.println("Connexion à la base de données établie avec succès!");
        } catch (ClassNotFoundException ex) {
            System.out.println("Erreur: Driver MySQL non trouvé!");
            throw new SQLException(ex);
        }
    }


    public static DatabaseConnection getInstance() throws SQLException {
        if (instance == null) {
            instance = new DatabaseConnection();
        } else if (instance.getConnection().isClosed()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }


    public Connection getConnection() {
        return connection;
    }


    public static void closeConnection() {
        try {
            if (instance != null && instance.getConnection() != null) {
                instance.getConnection().close();
                System.out.println("Connexion à la base de données fermée!");
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la fermeture de la connexion: " + e.getMessage());
        }
    }
}