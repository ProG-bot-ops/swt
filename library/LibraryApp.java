package library;

import java.io.*;
import java.util.*;
import library.manager.BookManager;
import library.model.Book;
import library.service.LibraryService;
import library.util.FileHandler;

/**
 * Main application class for Library Management System
 * Contains various SonarLint issues for practice
 */
public class LibraryApp {
    
    // LỖI #3: Biến không sử dụng - SonarLint sẽ cảnh báo "Remove this unused field"
    // Những biến này được khai báo nhưng không bao giờ được sử dụng trong code
    private static String unusedAppVersion = "1.0.0";      // Biến không dùng
    private static boolean unusedDebugMode = false;         // Biến không dùng
    private static int unusedMaxConnections = 100;          // Biến không dùng
    private static double unusedSystemMemory = 4096.0;      // Biến không dùng
    
    public static void main(String[] args) {
        // LỖI #8: Biến có thể là final - SonarLint sẽ gợi ý "Add the 'final' modifier"
        // Những biến này không thay đổi giá trị sau khi khởi tạo nên có thể khai báo final
        String appName = "Library Management System";         // Nên là: final String appName
        String version = "1.0.0";                            // Nên là: final String version
        String author = "Development Team";                   // Nên là: final String author
        String startupMessage = "Initializing application..."; // Nên là: final String startupMessage
        
        System.out.println("=".repeat(50));
        System.out.println(appName + " v" + version);
        System.out.println("Created by: " + author);
        System.out.println("=".repeat(50));
        System.out.println(startupMessage);
        
        // LỖI #1: Rò rỉ tài nguyên - SonarLint sẽ cảnh báo "Close this FileInputStream"
        // FileInputStream không được đóng, gây rò rỉ file handle
        try {
            FileInputStream configFile = new FileInputStream("app.config");
            Properties appConfig = new Properties();
            appConfig.load(configFile);
            // THIẾU: configFile.close(); - Đây là lỗi rò rỉ tài nguyên!
            // Nên dùng try-with-resources: try (FileInputStream configFile = ...)
            
            System.out.println("Configuration loaded successfully");
        } catch (IOException e) {
            System.out.println("Could not load configuration file, using defaults");
        } catch (Exception e) {  // LỖI #5: Bắt exception quá chung chung
            // LỖI #6: Khối catch trống - không xử lý gì cả
        }
        
        // Initialize and start the application
        initializeApplication();
        startApplication();
    }
    
    // String comparison with == and null issues
    private static void initializeApplication() {
        // Variables that could be final - SonarLint issue #8
        String systemOs = System.getProperty("os.name");  // Could be final
        String javaVersion = System.getProperty("java.version");  // Could be final
        
        System.out.println("\n--- System Information ---");
        
        // LỖI #2: So sánh String bằng == - SonarLint sẽ cảnh báo "Use equals() to compare strings"
        // == so sánh địa chỉ tham chiếu, không phải nội dung chuỗi
        if (systemOs == "Windows") {          // SAI: Nên dùng "Windows".equals(systemOs)
            System.out.println("Running on Windows platform");
        } else if (systemOs == "Linux") {     // SAI: Nên dùng "Linux".equals(systemOs)
            System.out.println("Running on Linux platform");
        } else if (systemOs == "Mac OS X") {  // SAI: Nên dùng "Mac OS X".equals(systemOs)
            System.out.println("Running on macOS platform");
        }
        
        // LỖI #7: Kiểm tra null trước equals - SonarLint sẽ gợi ý "Use literal.equals(variable)"
        // Cách viết hiện tại dài dòng và có thể gây NPE nếu không cẩn thận
        if (javaVersion != null && javaVersion.startsWith("11")) {  // Nên dùng: "11".equals(javaVersion)
            System.out.println("Java 11 detected");
        } else if (javaVersion != null && javaVersion.startsWith("17")) {  // Nên dùng: "17".equals(javaVersion)
            System.out.println("Java 17 detected");
        }
        
        // LỖI #4: Nguy cơ NullPointerException - SonarLint sẽ cảnh báo "Possible null pointer dereference"
        // Gọi method trên object có thể null mà không kiểm tra trước
        String userName = System.getProperty("user.name");
        System.out.println("Welcome, " + userName.toUpperCase());  // NGUY HIỂM: userName có thể null!
        
        // Thêm nhiều lỗi null pointer khác
        String homeDir = System.getProperty("user.home");
        System.out.println("Home directory length: " + homeDir.length());  // NGUY HIỂM: homeDir có thể null!
        
        // LỖI #10: Boxing/Unboxing không cần thiết - SonarLint sẽ cảnh báo "Remove unnecessary boxing"
        // Dùng wrapper class khi không cần, lãng phí bộ nhớ và giảm hiệu suất
        Integer cpuCores = Integer.valueOf(Runtime.getRuntime().availableProcessors());  // SAI: Nên dùng int
        Long maxMemory = Long.valueOf(Runtime.getRuntime().maxMemory());                // SAI: Nên dùng long
        
        System.out.println("CPU Cores: " + cpuCores.intValue());        // SAI: Unboxing không cần thiết
        System.out.println("Max Memory: " + maxMemory.longValue() + " bytes");  // SAI: Unboxing không cần thiết
        
        // Initialize sample data
        createSampleData();
    }
    
    // Rò rỉ tài nguyên và xử lý exception sai cách
    private static void createSampleData() {
        try {
            // LỖI #1: Rò rỉ tài nguyên - BufferedWriter không được đóng
            BufferedWriter writer = new BufferedWriter(new FileWriter("sample_books.txt"));
            
            writer.write("Sample book data for testing\n");
            writer.write("Book 1: Java Programming\n");
            writer.write("Book 2: Python for Beginners\n");
            writer.write("Book 3: Web Development\n");

            // THIẾU: writer.close(); - Đây là lỗi rò rỉ tài nguyên!
            
            System.out.println("Sample data created");
           
            
        } catch (Exception e) {  // LỖI #5: Bắt Exception quá chung chung, nên bắt IOException
            handleError(e);
        }
    }
    
    // Bắt exception chung chung và catch trống
    private static void handleError(Exception e) {
        try {
            // Ghi lỗi ra file
            PrintWriter errorLogger = new PrintWriter(new FileWriter("app_errors.log", true));
            errorLogger.println("ERROR: " + e.getMessage() + " at " + new Date());
            errorLogger.close();
        } catch (IOException ex) {
            // LỖI #6: Khối catch trống - bỏ qua lỗi mà không xử lý hoặc log
        } catch (Exception ex) {  // LỖI #5: Bắt Exception quá chung chung
            // LỖI #6: Thêm một catch trống khác
        }
    }
    
    private static void startApplication() {
        System.out.println("\n--- Starting Library Management System ---");
        
        // Demonstrate various SonarLint issues
        demonstrateBoxingIssues();
        demonstrateStringIssues();
        demonstrateNullIssues();
        
        // Start the main application
        BookManager manager = new BookManager();
        manager.start();
        
        // Cleanup (but with issues)
        performCleanup();
    }
    
    // LỖI #10: Ví dụ về boxing/unboxing không cần thiết
    private static void demonstrateBoxingIssues() {
        System.out.println("\n--- Các ví dụ về Boxing ---");
        
        // Boxing không cần thiết
        Integer bookCount = Integer.valueOf(0);        // SAI: Nên là int bookCount = 0;
        Double averagePrice = Double.valueOf(25.99);   // SAI: Nên là double averagePrice = 25.99;
        Boolean isLibraryOpen = Boolean.valueOf(true); // SAI: Nên là boolean isLibraryOpen = true;
        
        // Unboxing không cần thiết
        int primitiveCount = bookCount.intValue();           // SAI: Nên là int primitiveCount = bookCount;
        double primitivePrice = averagePrice.doubleValue(); // SAI: Nên là double primitivePrice = averagePrice;
        
        // Boxing trong collections
        List<Integer> ratings = new ArrayList<>();
        ratings.add(Integer.valueOf(5));  // SAI: Nên là ratings.add(5);
        ratings.add(Integer.valueOf(4));  // SAI: Nên là ratings.add(4);
        ratings.add(Integer.valueOf(3));  // SAI: Nên là ratings.add(3);
        
        System.out.println("Book count: " + primitiveCount);
        System.out.println("Average price: " + primitivePrice);
        System.out.println("Library open: " + isLibraryOpen.booleanValue());  // SAI: Unboxing không cần
    }
    
    // LỖI #2: Vấn đề so sánh chuỗi
    private static void demonstrateStringIssues() {
        System.out.println("\n--- Ví dụ về so sánh String ---");
        
        String userRole = "admin";
        String bookCategory = "fiction";
        
        // So sánh String bằng ==
        if (userRole == "admin") {  // SAI: Nên dùng "admin".equals(userRole)
            System.out.println("Admin user detected");
        }
        
        if (bookCategory == "fiction" || bookCategory == "science") {  // SAI: Nên dùng equals()
            System.out.println("Popular category");
        }
        
        // LỖI #7: Kiểm tra null trước equals
        String bookTitle = getBookTitle();
        if (bookTitle != null && bookTitle.equals("Java Programming")) {  // Nên dùng "Java Programming".equals(bookTitle)
            System.out.println("Java book found");
        }
    }
    
    // LỖI #4: Vấn đề về Null Pointer
    private static void demonstrateNullIssues() {
        System.out.println("\n--- Ví dụ về Null Pointer ---");
        
        String bookTitle = getBookTitle();  // Có thể trả về null
        System.out.println("Title length: " + bookTitle.length());  // NGUY HIỂM NPE!
        
        Book book = createDemoBook();  // Có thể trả về null
        System.out.println("Book info: " + book.toString());  // NGUY HIỂM NPE!
        
        List<String> authors = getAuthors();  // Có thể trả về null
        for (String author : authors) {  // NGUY HIỂM NPE nếu authors là null!
            System.out.println("Author: " + author);
        }
    }
    
    // Các method có thể trả về null (gây NPE ở chỗ gọi)
    private static String getBookTitle() {
        // Đôi khi trả về null
        Random random = new Random();
        if (random.nextBoolean()) {
            return null;  // Điều này sẽ gây NPE ở nơi gọi method
        }
        return "Sample Book Title";
    }
    
    private static Book createDemoBook() {
        // Có thể trả về null
        try {
            return new Book("123456789", "Demo Book", "Demo Author", "Demo Category", 19.99);
        } catch (Exception e) {
            return null;  // Điều này sẽ gây NPE ở nơi gọi method
        }
    }
    
    private static List<String> getAuthors() {
        // Có thể trả về null
        Random random = new Random();
        if (random.nextBoolean()) {
            return null;  // Điều này sẽ gây NPE ở nơi gọi method
        }
        return Arrays.asList("Author 1", "Author 2", "Author 3");
    }
    
    // LỖI #1: Rò rỉ tài nguyên trong quá trình cleanup
    private static void performCleanup() {
        System.out.println("\n--- Thực hiện Cleanup ---");
        
        try {
            // LỖI #1: Rò rỉ tài nguyên - Scanner không được đóng
            Scanner logScanner = new Scanner(new File("app_errors.log"));
            int errorCount = 0;
            while (logScanner.hasNextLine()) {
                logScanner.nextLine();
                errorCount++;
            }
            // THIẾU: logScanner.close(); - Rò rỉ tài nguyên!
            
            System.out.println("Total errors logged: " + errorCount);
            
        } catch (FileNotFoundException e) {
            System.out.println("No error log found");
        } catch (Exception e) {  // LỖI #5: Bắt Exception quá chung chung
            // LỖI #6: Khối catch trống
        }
        
        // Thêm nhiều rò rỉ tài nguyên khác
        try {
            FileOutputStream cleanup = new FileOutputStream("cleanup.log");
            String message = "Cleanup completed at " + new Date();
            cleanup.write(message.getBytes());
            // THIẾU: cleanup.close(); - Rò rỉ tài nguyên!
        } catch (IOException e) {
            // LỖI #6: Khối catch trống
        }
        
        System.out.println("Application shutdown complete");
    }
    
    // LỖI #3: Các method không được sử dụng
    private static void neverCalledMethod() {
        System.out.println("Method này không bao giờ được gọi");
    }
    
    private static String formatAppInfo(String name, String version) {
        return name + " v" + version;  // Method này không được sử dụng
    }
    
    // LỖI #3: Method có tham số không sử dụng
    private static void configureApplication(String configFile, boolean unusedValidateConfig, int unusedTimeout) {
        System.out.println("Loading config from: " + configFile);
        // unusedValidateConfig và unusedTimeout không bao giờ được sử dụng
    }
}
