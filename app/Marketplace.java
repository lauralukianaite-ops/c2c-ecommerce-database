import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Marketplace {

    /********************************************************/
    public static void loadDriver()
    {
       try {
          Class.forName("org.postgresql.Driver");
       }
       catch (ClassNotFoundException ex) {
          System.out.println("Couldn't find driver class!");
          ex.printStackTrace();
          System.exit(1);
       }
    }
    /********************************************************/
    public static Connection getConnection() {
       Connection postGresConn = null;
       try {
          String password = new String(System.console().readPassword("Password: "));
          postGresConn = DriverManager.getConnection("jdbc:postgresql://pgsql2.mif/studentu", "lalu2135", password);
       }
       catch (SQLException sqle) {
          System.out.println("Couldn't connect to database!");
          sqle.printStackTrace();
          return null ;
       }
       System.out.println("Successfully connected to Postgres Database");

       return postGresConn ;
    }
    /********************************************************/
    public static int countItems(Connection postGresConn)
    {
      int numberOfItems = -1 ;

      if(postGresConn == null) {
        System.out.println("We should never get here.");
        return numberOfItems ;
      }

      Statement statement = null ;
      ResultSet result = null ;

      try{
        statement = postGresConn.createStatement();
        result = statement.executeQuery("SELECT COUNT(*) FROM items");
        result.next();
        numberOfItems = result.getInt(1);
      }
      catch(SQLException ex) {
        System.out.println("SQL Error!");
        ex.printStackTrace();
      }

      finally {
        try {
          if(null != result)
            result.close() ;
          if(null != statement)
            statement.close() ;
        }
        catch (SQLException ex) {
          System.out.println("Unexpected SQL Error!");
          ex.printStackTrace();
        }
      }

      return numberOfItems ;
    }
    /********************************************************/
    public static void main(String[] args)
    {
      loadDriver();
      Connection connection = getConnection();
      if(null != connection) {
        int numberOfItems = countItems(connection);
        System.out.println("Number of items: " + numberOfItems);
      }
      if(connection != null) {
        try {
          connection.close();
        }
        catch (SQLException ex) {
          System.out.println("Cannot close connection!");
          ex.printStackTrace();
        }
      }
    }
    /********************************************************/
}