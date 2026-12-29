import java.io.File;
import java.io.FileWriter;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

class Item {
    protected int id;
    protected String title;

    public Item(int id, String title) {
        this.id = id;
        this.title = title;
    }
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }
}

class Book extends Item {
    private int availableCopies;

    public Book(int id, String title, int availableCopies) {
        super(id, title);
        this.availableCopies = availableCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void displayDetails() {
        System.out.println("ID: " + id + " | Title: " + title + " | Available Copies: " + availableCopies);
    }
}

class LogManager {
    private static final String LOG_FILE = "library_logs.txt";

    public static void writeLog(String message) {
        FileWriter writer = null;
        try {
            File file = new File(LOG_FILE);
            writer = new FileWriter(file, true);
            writer.write(java.time.LocalDateTime.now() + " - " + message + "\n");
        } catch (Exception e) {
            System.out.println("Log Error: " + e.getMessage());
        } finally {
            try {
                if (writer != null) {
                    writer.close();
                }
            } catch (Exception e) {
                System.out.println("File Close Error: " + e.getMessage());
            }
        }
    }
}

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
        public static void main(String[] args) {
        while (true) {
            System.out.println("\n        LIBRARY MANAGEMENT SYSTEM       ");
            System.out.println("1. Fetch Available Books ");
            System.out.println("2. Issue Book ");
            System.out.println("3. Check Member Dues ");
            System.out.println("4. Exit");
            System.out.print("Enter choice (1-4): ");

            int choice = scanner.nextInt();

            if (choice == 1) {
                fetchBooks();
            } else if (choice == 2) {
                issueBook();
            } else if (choice == 3) {
                checkDues();
            } else if (choice == 4) {
                LogManager.writeLog("Application terminated by user.");
                System.out.println("Terminating program...");
                break;
            } else {
                System.out.println("Invalid choice!");
            }
        }
    }
    private static void fetchBooks() {
        String query = "SELECT book_id, title, available_copies FROM books";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("\n Books in Database    ");
            while (rs.next()) {
                Book book = new Book(
                    rs.getInt("book_id"),
                    rs.getString("title"),
                    rs.getInt("available_copies")
                );
                book.displayDetails();
            }
            LogManager.writeLog("Fetched books list from database.");
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    private static void issueBook() {
        System.out.print("Enter Book ID: ");
        int bookId = scanner.nextInt();
        System.out.print("Enter Member ID: ");
        int memberId = scanner.nextInt();

        String query = "INSERT INTO borrowings (book_id, member_id, staff_id, borrow_date, due_date, status) " +
                       "VALUES (?, ?, 1, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 14 DAY), 'Issued')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, bookId);
            stmt.setInt(2, memberId);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                String logMessage = "Book ID " + bookId + " issued to Member ID " + memberId;
                System.out.println("Success: " + logMessage);
                LogManager.writeLog(logMessage);
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    private static void checkDues() {
        System.out.print("Enter Member ID: ");
        int memberId = scanner.nextInt();

        String callQuery = "{CALL GetMemberDues(?)}";

        try (Connection conn = DBConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(callQuery)) {

            stmt.setInt(1, memberId);
            ResultSet rs = stmt.executeQuery();

            System.out.println("\n    Stored Procedure Output ");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println("Member: " + rs.getString("full_name") +
                                   " | Book: " + rs.getString("book_title") +
                                   " | Due: " + rs.getDate("due_date") +
                          " | Fine: Rs. " + rs.getDouble("unpaid_fine"));
            }
            if (!found) {
                System.out.println("No records found.");
            }
            LogManager.writeLog("Checked dues for Member ID " + memberId);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
}