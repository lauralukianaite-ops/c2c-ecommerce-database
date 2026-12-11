import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Scanner;

public class Marketplace {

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

    private static void printMenu(){
        System.out.println("=================MENU=================");
        System.out.println("1. Search for items by category.");
        System.out.println("2. Upload a new item for sale.");
        System.out.println("3. Change price on an upladed item.");
        System.out.println("4. Buy item.");
        System.out.println("5. Cancel order.");
        System.out.println("0. Exit.");
    }

    public static void main(String[] args)
    {
      loadDriver();
      Connection connection = getConnection();
      if(connection == null) {
        return;
      }
      
      Scanner scanner = new Scanner(System.in);
      boolean running = true;

      while(running){
        printMenu();
        System.out.print("Choose: ");
        String choice = scanner.nextLine().trim();
        
        switch(choice){
          case "0":
            running = false;
            break;
          case "1":
            System.out.println("Not implemented yet");
            break;
          case "2":
            System.out.println("Not implemented yet");
            break;
          case "3":
            System.out.println("Not implemented yet");
            break;
          case "4":
            System.out.println("Not implemented yet");
            break;
          case "5":
            System.out.println("Not implemented yet");
            break;
          default:
            System.out.println("Wrong selection");
        }
      }
      try {
        connection.close(); 
      } catch (SQLException ex) {
        System.out.println("Cannot close connection");
        ex.printStackTrace();
      }
    }
}