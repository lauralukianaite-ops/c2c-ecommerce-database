import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Marketplace {

  public static void loadDriver() {
    try {
      Class.forName("org.postgresql.Driver");
    } catch (ClassNotFoundException ex) {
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
    } catch (SQLException sqle) {
      System.out.println("Couldn't connect to database!");
      sqle.printStackTrace();
      return null;
    }
    System.out.println("Successfully connected to Postgres Database");
    return postGresConn;
  }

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
    loadDriver();
    Connection connection = getConnection();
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
          searchItemsByCategory(connection, scanner);
          break;
        case "2":
          uploadNewItemForSale(connection, scanner);
          break;
        case "3":
          updateItemPrice(connection, scanner);
          break;
        case "4":
          buyItem(connection, scanner);
          break;
        case "5":
          cancelOrder(connection, scanner);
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

  // ===========1===========
  private static void printCategories(Connection connection) {
    String sql = "SELECT category_id, name FROM categories ORDER BY category_id";

    try (PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet result = statement.executeQuery()) {
      boolean found = false;
      while (result.next()) {
        found = true;
        int id = result.getInt("category_id");
        String name = result.getString("name");
        System.out.println(id + " - " + name);
      }
      if (!found)
        System.out.println("Categories not found.");
    } catch (SQLException ex) {
      System.out.println("Error: " + ex.getMessage());
    }
  }

  public static void searchItemsByCategory(Connection connection, Scanner scanner) {
    printCategories(connection);
    System.out.print("Enter category id: ");
    String choice = scanner.nextLine().trim();
    int categoryId;
    try {
      categoryId = Integer.parseInt(choice);
    } catch (NumberFormatException ex) {
      System.out.println("Please enter a number");
      return;
    }

    String sql = "SELECT i.item_id, i.title, i.price, i.condition, u.username AS seller "
        + "FROM items i "
        + "JOIN users u ON i.seller_id = u.user_id "
        + "WHERE i.category_id = ? AND i.status = 'available' "
        + "ORDER BY i.price";

    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setInt(1, categoryId);
      try (ResultSet result = statement.executeQuery()) {
        boolean found = false;
        while (result.next()) {
          found = true;
          String id = result.getString("item_id");
          String title = result.getString("title");
          String price = result.getString("price");
          String condition = result.getString("condition");
          String seller = result.getString("seller");
          System.out.println(id + " | " + title + " | " + price + " | " + condition + " | seller: " + seller);
        }
        if (!found)
          System.out.println("No items in this category found.");
      } catch (SQLException ex) {
        System.out.println("Error: " + ex.getMessage());
      }
    } catch (SQLException ex) {
      System.out.println("Error: " + ex.getMessage());
    }
  }

  // ===========2===========
  private static void printUsers(Connection connection) {
    String sql = "SELECT user_id, username FROM users ORDER BY user_id";

    try (PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet result = statement.executeQuery()) {
      boolean found = false;
      while (result.next()) {
        found = true;
        int id = result.getInt("user_id");
        String name = result.getString("username");
        System.out.println(id + " - " + name);
      }
      if (!found)
        System.out.println("Users not found.");
    } catch (SQLException ex) {
      System.out.println("Error: " + ex.getMessage());
    }
  }

  public static void uploadNewItemForSale(Connection connection, Scanner scanner) {
    int sellerId;
    int categoryId;
    BigDecimal price;
    String title;
    String condition;

    try {
      printUsers(connection);
      System.out.print("Enter seller ID: ");
      sellerId = Integer.parseInt(scanner.nextLine().trim());

      printCategories(connection);
      System.out.print("Enter category ID: ");
      categoryId = Integer.parseInt(scanner.nextLine().trim());

      System.out.print("Title: ");
      title = scanner.nextLine().trim();

      System.out.print("Price: ");
      price = new BigDecimal(scanner.nextLine().trim());

      System.out.print("Condition (new, like-new, good, fair): ");
      condition = scanner.nextLine().trim();

    } catch (NumberFormatException ex) {
      System.out.println("Invalid number.");
      return;
    }

    String sql = "INSERT INTO items (seller_id, category_id, title, price, condition) VALUES (?, ?, ?, ?, ?) RETURNING item_id";

    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setInt(1, sellerId);
      statement.setInt(2, categoryId);
      statement.setString(3, title);
      statement.setBigDecimal(4, price);
      statement.setString(5, condition);

      try (ResultSet result = statement.executeQuery()) {
        result.next();
        int newId = result.getInt("item_id");
        System.out.println("Item uploaded. New item ID: " + newId);
      }
    } catch (SQLException ex) {
      System.out.println("Error: " + ex.getMessage());
    }
  }

  // ===========3===========
  private static void printItemsForSale(Connection connection) {
    String sql = "SELECT i.item_id, i.title, i.price, i.status, u.username AS seller "
        + "FROM items i "
        + "JOIN users u ON i.seller_id = u.user_id "
        + "WHERE i.status <> 'sold' "
        + "ORDER BY i.price";

    try (PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet result = statement.executeQuery()) {
      boolean found = false;
      while (result.next()) {
        found = true;
        int id = result.getInt("item_id");
        String title = result.getString("title");
        BigDecimal price = result.getBigDecimal("price");
        String seller = result.getString("seller");
        String status = result.getString("status");
        System.out.println(id + " | " + title + " | " + price + " | " + status + " | seller: " + seller);
      }
      if (!found)
        System.out.println("Items not found.");
    } catch (SQLException ex) {
      System.out.println("Error: " + ex.getMessage());
    }
  }

  public static void updateItemPrice(Connection connection, Scanner scanner) {
    int itemId;
    BigDecimal newPrice;

    try {
      printItemsForSale(connection);
      System.out.print("Enter item ID: ");
      itemId = Integer.parseInt(scanner.nextLine().trim());

      System.out.print("New price: ");
      newPrice = new BigDecimal(scanner.nextLine().trim());

    } catch (NumberFormatException ex) {
      System.out.println("Invalid number.");
      return;
    }

    String sql = "UPDATE items SET price = ? WHERE item_id = ? AND status <> 'sold'";

    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setBigDecimal(1, newPrice);
      statement.setInt(2, itemId);

      int rows = statement.executeUpdate();
      if (rows == 0) {
        System.out.println("Item not found or already sold.");
      } else {
        System.out.println("Price updated.");
      }
    } catch (SQLException ex) {
      System.out.println("Error: " + ex.getMessage());
    }
  }

  // ===========4===========
  private static void printShippingMethods(Connection connection) {
    String sql = "SELECT shipping_method_id, name, price FROM shipping_methods ORDER BY shipping_method_id";

    try (PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet result = statement.executeQuery()) {
      boolean found = false;
      while (result.next()) {
        found = true;
        int id = result.getInt("shipping_method_id");
        String name = result.getString("name");
        BigDecimal price = result.getBigDecimal("price");
        System.out.println(id + " | " + name + " | " + price);
      }
      if (!found)
        System.out.println("Shipping methods not found.");
    } catch (SQLException ex) {
      System.out.println("Error: " + ex.getMessage());
    }
  }

  public static void buyItem(Connection connection, Scanner scanner) {
    int buyerId;
    int itemId;
    int shippingId;

    try {
      printUsers(connection);
      System.out.print("Enter buyer ID: ");
      buyerId = Integer.parseInt(scanner.nextLine().trim());

      printItemsForSale(connection);
      System.out.print("Enter item ID: ");
      itemId = Integer.parseInt(scanner.nextLine().trim());

      printShippingMethods(connection);
      System.out.print("Shipping method ID: ");
      shippingId = Integer.parseInt(scanner.nextLine().trim());

    } catch (NumberFormatException ex) {
      System.out.println("Invalid number.");
      return;
    }

    try {
      connection.setAutoCommit(false);

      String insertOrder = "INSERT INTO orders (buyer_id, shipping_method_id) VALUES (?, ?) RETURNING order_id";
      // Create order and get its id
      int orderId;
      try (PreparedStatement statement = connection.prepareStatement(insertOrder)) {
        statement.setInt(1, buyerId);
        statement.setInt(2, shippingId);
        try (ResultSet result = statement.executeQuery()) {
          result.next();
          orderId = result.getInt("order_id");
        }
      }

      String insertItem = "INSERT INTO order_items (order_id, item_id, sold_price) " + 
          "SELECT " + orderId + ", item_id, price FROM items WHERE item_id = ?";
      // Insert item into the order
      try (PreparedStatement statement = connection.prepareStatement(insertItem)) {
        statement.setInt(1, itemId);
        int rows = statement.executeUpdate();
        if (rows == 0) {
          connection.rollback();
          System.out.println("Item not found.");
          return;
        }
      }

      String updateTotal = "UPDATE orders SET total_amount = "
        + "(SELECT SUM(sold_price) FROM order_items WHERE order_id = ?) "
        + "+ (SELECT price FROM shipping_methods s WHERE s.shipping_method_id = orders.shipping_method_id) "
        + "WHERE order_id = ?";
      // Recalculate total order price
      try (PreparedStatement statement = connection.prepareStatement(updateTotal)) {
        statement.setInt(1, orderId);
        statement.setInt(2, orderId);
        statement.executeUpdate();
      }

      connection.commit();
      System.out.println("Order created. Order ID: " + orderId);

    } catch (SQLException ex) {
      try {
        connection.rollback();
      } catch (SQLException rollbackEx) {
        System.out.println("Rollback failed: " + rollbackEx.getMessage());
      }
      System.out.println("Purchase failed: " + ex.getMessage());
    } finally {
      try {
        connection.setAutoCommit(true);
      } catch (SQLException ex) {
        System.out.println("Error: " + ex.getMessage());
      }
    }
  }

  // ===========5===========
  private static void printOrders(Connection connection) {
    String sql = "SELECT o.order_id, u.username AS buyer, o.created_at, o.total_amount "
        + "FROM orders o "
        + "JOIN users u ON o.buyer_id = u.user_id "
        + "ORDER BY o.order_id";

    try (PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet result = statement.executeQuery()) {
      boolean found = false;
      while (result.next()) {
        found = true;
        int id = result.getInt("order_id");
        String buyer = result.getString("buyer");
        String price = result.getString("created_at");
        BigDecimal total = result.getBigDecimal("total_amount");
        System.out.println(id + " | buyer: " + buyer + " | " + price + " | " + total);
      }
      if (!found)
        System.out.println("Orders not found.");
    } catch (SQLException ex) {
      System.out.println("Error: " + ex.getMessage());
    }
  }

  public static void cancelOrder(Connection connection, Scanner scanner) {
    int orderId;

    try {
      printOrders(connection);
      System.out.print("Enter order ID: ");
      orderId = Integer.parseInt(scanner.nextLine().trim());
    } catch (NumberFormatException ex) {
      System.out.println("Invalid number.");
      return;
    }

    String releaseItems = "UPDATE items SET status = 'available' WHERE item_id IN (SELECT item_id FROM order_items WHERE order_id = ?)";
    String deleteOrder = "DELETE FROM orders WHERE order_id = ?";

    try {
      connection.setAutoCommit(false);

      // Bring items back to 'available'
      try (PreparedStatement statement = connection.prepareStatement(releaseItems)) {
        statement.setInt(1, orderId);
        statement.executeUpdate();
      }

      // Delete order
      try (PreparedStatement statement = connection.prepareStatement(deleteOrder)) {
        statement.setInt(1, orderId);
        int rows = statement.executeUpdate();
        if (rows == 0) {
          connection.rollback();
          System.out.println("Order not found.");
          return;
        }
      }

      connection.commit();
      System.out.println("Order " + orderId + " cancelled. Items are available again.");

    } catch (SQLException ex) {
      try {
        connection.rollback();
      } catch (SQLException rollbackEx) {
        System.out.println("Rollback failed: " + rollbackEx.getMessage());
      }
      System.out.println("Cancel failed: " + ex.getMessage());
    } finally {
      try {
        connection.setAutoCommit(true);
      } catch (SQLException ex) {
        System.out.println("Error: " + ex.getMessage());
      }
    }
  }
}