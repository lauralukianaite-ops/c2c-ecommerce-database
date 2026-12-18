import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class Marketplace {

  private static void printMenu() {
    System.out.println("=================MENU=================");
    System.out.println("1. Browse items available to buy in a category.");
    System.out.println("2. List new item for sale.");
    System.out.println("3. Change price on an unsold item.");
    System.out.println("4. Buy an item (create an order).");
    System.out.println("5. Cancel order and return its items to sale.");
    System.out.println("0. Exit.");
  }

  public static void main(String[] args) {
    Database.loadDriver();
    Connection connection = Database.getConnection();
    if (connection == null) {
      return;
    }

    Scanner scanner = new Scanner(System.in);
    boolean running = true;

    while (running) {
      printMenu();
      System.out.print("Choose: ");
      String choice = scanner.nextLine().trim();

      switch (choice) {
        case "0":
          running = false;
          break;
        case "1":
          ItemService.searchItemsByCategory(connection, scanner);
          break;
        case "2":
          ItemService.uploadNewItemForSale(connection, scanner);
          break;
        case "3":
          ItemService.updateItemPrice(connection, scanner);
          break;
        case "4":
          OrderService.buyItem(connection, scanner);
          break;
        case "5":
          OrderService.cancelOrder(connection, scanner);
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