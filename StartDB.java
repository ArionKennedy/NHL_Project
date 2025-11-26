import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Logger;

public class StartDB {

    private static final Logger logger = Logger.getLogger(StartDB.class.getName());

    public static void main(String[] args){

        String username = "khanz2";
        String password = "7892527";

        String connectionUrl =
            "jdbc:sqlserver://uranium.cs.umanitoba.ca:1433;"
            + "database=cs3380;"
            + "user=" + username + ";"
            + "password=" + password + ";"
            + "encrypt=false;"
            + "trustServerCertificate=false;"
            + "loginTimeout=60;";

        try (Connection connection = DriverManager.getConnection(connectionUrl)) {

            Importer importer = new Importer(connection);
            importer.importData();

        } catch (SQLException e) {
            System.err.println("Database error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

