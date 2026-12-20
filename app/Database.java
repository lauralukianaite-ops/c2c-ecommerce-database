import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    public static void loadDriver() {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException ex) {
            System.out.println("Couldn't find driver class!");
            System.exit(1);
        }
    }

    public static Connection getConnection() {
        Connection postGresConn = null;
        try {
            String user = System.getProperty("user.name");
            String password = new String(System.console().readPassword("Password for " + user + ": "));
            postGresConn = DriverManager.getConnection("jdbc:postgresql://pgsql2.mif/studentu", user, password);
        } catch (SQLException sqle) {
            System.out.println("Couldn't connect to database!");
            return null;
        }
        System.out.println("Successfully connected to Postgres Database");
        return postGresConn;
    }
}