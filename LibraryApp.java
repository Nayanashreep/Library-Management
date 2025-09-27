import java.sql.*;  // JDBC classes
import java.util.Scanner;

public class LibraryApp {
    public static void main(String[] args) {
        DatabaseHelper.createTables(); // Make sure tables exist
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        System.out.println("=== Library Management System ===");

        while (running) {
            System.out.println("\n1. Add Book");
            System.out.println("2. Add User");
            System.out.println("3. List Books");
            System.out.println("4. Issue Book");
            System.out.println("5. Return Book");
            System.out.println("6. Exit");

            System.out.print("Choose option: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1 -> addBook(sc);
                case 2 -> addUser(sc);
                case 3 -> listBooks();
                case 4 -> issueBook(sc);
                case 5 -> returnBook(sc);
                case 6 -> {
                    System.out.println("Exiting the system. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid choice, please try again.");
            }
        }
        sc.close();
    }

    private static void addBook(Scanner sc) {
        sc.nextLine(); // consume leftover newline
        System.out.print("Enter title: ");
        String title = sc.nextLine();
        System.out.print("Enter author: ");
        String author = sc.nextLine();

        String sql = "INSERT INTO books(title, author, available) VALUES(?, ?, 1)";
        try (Connection conn = DatabaseHelper.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, title);
            pstmt.setString(2, author);
            pstmt.executeUpdate();
            System.out.println("Book added successfully!");
        } catch (SQLException e) {
            System.out.println("Error adding book: " + e.getMessage());
        }
    }

    private static void addUser(Scanner sc) {
        sc.nextLine(); // consume leftover newline
        System.out.print("Enter name: ");
        String name = sc.nextLine();
        System.out.print("Enter email: ");
        String email = sc.nextLine();

        String sql = "INSERT INTO users(name, email) VALUES(?, ?)";
        try (Connection conn = DatabaseHelper.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.executeUpdate();
            System.out.println("User added successfully!");
        } catch (SQLException e) {
            System.out.println("Error adding user: " + e.getMessage());
        }
    }

    private static void listBooks() {
        String sql = "SELECT * FROM books";
        try (Connection conn = DatabaseHelper.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n--- Books in Library ---");
            while (rs.next()) {
                System.out.println(
                        rs.getInt("id") + ". " +
                        rs.getString("title") + " by " +
                        rs.getString("author") +
                        " | Available: " + (rs.getInt("available") == 1));
            }
        } catch (SQLException e) {
            System.out.println("Error listing books: " + e.getMessage());
        }
    }

    private static void issueBook(Scanner sc) {
        System.out.print("Enter Book ID to issue: ");
        int bookId = sc.nextInt();
        System.out.print("Enter User ID: ");
        int userId = sc.nextInt();

        try (Connection conn = DatabaseHelper.connect()) {
            PreparedStatement ps = conn.prepareStatement("SELECT available FROM books WHERE id = ?");
            ps.setInt(1, bookId);
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getInt("available") == 1) {
                ps = conn.prepareStatement("UPDATE books SET available = 0 WHERE id = ?");
                ps.setInt(1, bookId);
                ps.executeUpdate();

                ps = conn.prepareStatement("INSERT INTO loans(user_id, book_id, issue_date) VALUES(?, ?, date('now'))");
                ps.setInt(1, userId);
                ps.setInt(2, bookId);
                ps.executeUpdate();

                System.out.println("Book issued successfully!");
            } else {
                System.out.println("Book is not available.");
            }
        } catch (SQLException e) {
            System.out.println("Error issuing book: " + e.getMessage());
        }
    }

    private static void returnBook(Scanner sc) {
        System.out.print("Enter Book ID to return: ");
        int bookId = sc.nextInt();

        try (Connection conn = DatabaseHelper.connect()) {
            PreparedStatement ps = conn.prepareStatement("UPDATE books SET available = 1 WHERE id = ?");
            ps.setInt(1, bookId);
            ps.executeUpdate();

            ps = conn.prepareStatement("UPDATE loans SET return_date = date('now') WHERE book_id = ? AND return_date IS NULL");
            ps.setInt(1, bookId);
            ps.executeUpdate();

            System.out.println("Book returned successfully!");
        } catch (SQLException e) {
            System.out.println("Error returning book: " + e.getMessage());
        }
    }
}
