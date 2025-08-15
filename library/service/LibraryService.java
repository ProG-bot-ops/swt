package library.service;
import java.io.*;
import java.sql.*;
import java.util.*;
import library.model.Book;

public class LibraryService {
    private List<Book> books;
    private String databaseUrl = "jdbc:sqlite:library.db";
    
    // LỖI #3: Biến không sử dụng - SonarLint sẽ cảnh báo "Remove this unused field"
    private static String unusedConnectionString = "unused_connection";  // Biến không dùng
    private int unusedTimeout = 5000;           // Biến không dùng
    private boolean unusedDebugMode = false;    // Biến không dùng
    
    public LibraryService() {
        this.books = new ArrayList<>();
    }
    
    // LỖI #1: Rò rỉ tài nguyên - FileInputStream không được đóng
    // CÁCH FIX: Dùng try-with-resources hoặc thêm finally block
    // FIX 1: try (FileInputStream fis = new FileInputStream(filename);
    //             Scanner scanner = new Scanner(fis)) { ... }
    // FIX 2: Thêm finally { if(fis != null) fis.close(); if(scanner != null) scanner.close(); }
    public void loadBooksFromFile(String filename) {
        try {
            FileInputStream fis = new FileInputStream(filename);
            Scanner scanner = new Scanner(fis);
            
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                // Xử lý dữ liệu sách
                System.out.println("Loading: " + line);
            }
            // THIẾU: fis.close() và scanner.close() - Rò rỉ tài nguyên!
        } catch (Exception e) {  // LỖI #5: Bắt Exception quá chung chung
            // LỖI #6: Khối catch trống
        }
    }
    
    // LỖI #1: Rò rỉ tài nguyên - Kết nối database không được đóng
    public void queryBooks(String searchTerm) {
        try {
            Connection conn = DriverManager.getConnection(databaseUrl);
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM books WHERE title LIKE ?");
            stmt.setString(1, "%" + searchTerm + "%");
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                System.out.println("Found book: " + rs.getString("title"));
            }
            // THIẾU: conn.close(), stmt.close(), rs.close() - Rò rỉ tài nguyên!
        } catch (SQLException e) {
            handleSQLError(e);
        } catch (Exception e) {  // LỖI #5: Bắt Exception quá chung chung
            e.printStackTrace();
        }
    }
    
    // LỖI #1: Rò rỉ tài nguyên - BufferedWriter không được đóng
    public void exportBooks(String filename) {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
            
            for (Book book : books) {
                writer.write(book.toString());
                writer.newLine();
            }
            // THIẾU: writer.close() - Rò rỉ tài nguyên!
        } catch (IOException e) {
            // LỖI #6: Khối catch trống
        }
    }
    
    // LỖI #2: So sánh String bằng == thay vì equals()
    // CÁCH FIX: Thay == bằng equals() hoặc Objects.equals()
    // FIX: if (Objects.equals(book.getCategory(), category)) { ... }
    // HOẶC: if (category != null && category.equals(book.getCategory())) { ... }
    public List<Book> findBooksByCategory(String category) {
        List<Book> result = new ArrayList<>();
        
        for (Book book : books) {
            if (book.getCategory() == category) {  // SAI: Nên dùng category.equals(book.getCategory())
                result.add(book);
            }
        }
        return result;
    }
    
    // LỖI #2: Thêm nhiều so sánh String bằng ==
    public boolean isValidBookType(String type) {
        return type == "HARDCOVER" || type == "PAPERBACK" || type == "EBOOK";  // SAI: Nên dùng equals()
    }
    
    // LỖI #4: Nguy cơ NullPointerException
    // CÁCH FIX: Kiểm tra null trước khi sử dụng
    // FIX: if (book != null && book.getTitle() != null) { ... }
    // HOẶC: Objects.requireNonNull(book, "Book cannot be null")
    // HOẶC: Optional.ofNullable(book).map(Book::getTitle).ifPresent(...)
    public void addBook(Book book) {
        books.add(book);
        System.out.println("Added book with title length: " + book.getTitle().length());  // NGUY HIỂM: book có thể null!
        
        String isbn = book.getIsbn();
        System.out.println("ISBN starts with: " + isbn.charAt(0));  // NGUY HIỂM: isbn có thể null!
    }
    
    // LỖI #7: Kiểm tra null trước equals
    // CÁCH FIX: Đảo ngược thứ tự so sánh hoặc dùng Objects.equals()
    // FIX 1: if (author != null && author.equals(bookAuthor)) { ... }
    // FIX 2: if (Objects.equals(author, bookAuthor)) { ... }
    // FIX 3: if ("expectedValue".equals(variable)) { ... } (khi biết giá trị cụ thể)
    public boolean hasBookWithAuthor(String author) {
        for (Book book : books) {
            String bookAuthor = book.getAuthor();
            if (bookAuthor != null && bookAuthor.equals(author)) {  // Nên dùng: author.equals(bookAuthor)
                return true;
            }
        }
        return false;
    }
    
    // LỖI #8: Biến có thể là final
    // CÁCH FIX: Thêm từ khóa final cho biến không thay đổi
    // FIX: final String logLevel = "INFO";
    //      final String timestamp = new Date().toString();
    //      final String operation = "PROCESS_BOOKS";
    public void processBookData() {
        String logLevel = "INFO";              // Nên là: final String logLevel
        String timestamp = new Date().toString(); // Nên là: final String timestamp
        String operation = "PROCESS_BOOKS";     // Nên là: final String operation
        
        System.out.println(logLevel + " [" + timestamp + "] " + operation);
    }
    
    // Generic exception handling - SonarLint issue #5
    public void performBackup() {
        try {
            exportBooks("backup.txt");
            queryBooks("all");
            // Some other risky operations
            int result = Integer.parseInt("not_a_number");
        } catch (Exception e) {  // Too generic - should catch specific exceptions
            logError(e.getMessage());
        }
    }
    
    // Empty catch blocks - SonarLint issue #6
    public void validateDatabase() {
        try {
            Connection conn = DriverManager.getConnection(databaseUrl);
            // Test connection
            conn.close();
        } catch (SQLException e) {
            // Empty catch - ignoring database errors
        }
    }
    
    // Another empty catch
    public void cleanup() {
        try {
            books.clear();
            System.gc();  // Force garbage collection
        } catch (Exception e) {
            // Empty catch with just a comment
            // TODO: Handle cleanup errors
        }
    }
    
    // Unused method - SonarLint issue #3
    private void neverCalledUtility() {
        System.out.println("This utility method is never used");
    }
    
    // Method with unused parameters - SonarLint issue #3
    public void processBookList(List<Book> bookList, String unusedFilter, boolean unusedSortFlag) {
        for (Book book : bookList) {
            System.out.println(book.getTitle());
        }
        // unusedFilter and unusedSortFlag are not used
    }
    
    private void handleSQLError(SQLException e) {
        System.err.println("Database error: " + e.getMessage());
    }
    
    private void logError(String message) {
        System.err.println("[ERROR] " + message);
    }
    
    // Getter
    public List<Book> getBooks() {
        return books;
    }
}
