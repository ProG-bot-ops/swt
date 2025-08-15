package library.manager;

import java.io.*;
import java.util.*;
import library.model.Book;
import library.service.LibraryService;

public class BookManager {
    private LibraryService libraryService;
    private Scanner scanner;
    
    // LỖI #3: Biến không sử dụng - SonarLint sẽ cảnh báo "Remove this unused field"
    private String unusedSystemName = "LibrarySystem v1.0";    // Biến không dùng
    private int unusedMaxBooks = 10000;                      // Biến không dùng
    private boolean unusedVerboseMode = true;                // Biến không dùng
    private double unusedDefaultPrice = 29.99;               // Biến không dùng
    
    public BookManager() {
        this.libraryService = new LibraryService();
        this.scanner = new Scanner(System.in);  // LỖI #1: Scanner không được đóng - Rò rỉ tài nguyên
    }
    
    public void start() {
        // LỖI #8: Biến có thể là final
        String welcomeMessage = "=== HE THONG QUAN LY THU VIEN ===";  // Nên là: final String
        String menuOption1 = "1. Them sach moi";                   // Nên là: final String
        String menuOption2 = "2. Tim kiem sach";                   // Nên là: final String
        String menuOption3 = "3. Hien thi tat ca sach";            // Nên là: final String
        String menuOption4 = "4. Thoat";                           // Nên là: final String
        
        boolean running = true;
        
        while (running) {
            System.out.println("\n" + welcomeMessage);
            System.out.println(menuOption1);
            System.out.println(menuOption2);
            System.out.println(menuOption3);
            System.out.println(menuOption4);
            System.out.print("Chon chuc nang: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            
            switch (choice) {
                case 1:
                    addNewBook();
                    break;
                case 2:
                    searchBooks();
                    break;
                case 3:
                    displayAllBooks();
                    break;
                case 4:
                    System.out.println("Tam biet!");
                    running = false;
                    // THIẾU: scanner.close() - Rò rỉ tài nguyên!
                    break;
                default:
                    System.out.println("Lua chon khong hop le!");
            }
        }
    }
    
    // String comparison with == - SonarLint issue #2
    private void addNewBook() {
        System.out.print("Nhap ISBN: ");
        String isbn = scanner.nextLine();
        
        System.out.print("Nhap tieu de: ");
        String title = scanner.nextLine();
        
        System.out.print("Nhap tac gia: ");
        String author = scanner.nextLine();
        
        System.out.print("Nhap the loai: ");
        String category = scanner.nextLine();
        
        // LỖI #2: Vấn đề so sánh String
        if (category == "Fiction") {     // SAI: Nên dùng "Fiction".equals(category)
            System.out.println("Them sach tieu thuyet");
        } else if (category == "Science") {   // SAI: Nên dùng "Science".equals(category)
            System.out.println("Them sach khoa hoc");
        } else if (category == "History") {   // SAI: Nên dùng "History".equals(category)
            System.out.println("Them sach lich su");
        }
        
        System.out.print("Nhap gia: ");
        double price = scanner.nextDouble();
        scanner.nextLine(); // Consume newline
        
        // LỖI #4: Nguy cơ NullPointerException
        Book book = createBook(isbn, title, author, category, price);
        libraryService.addBook(book);  // NGUY HIỂM: book có thể null từ createBook
        
        // Thêm các vấn đề null pointer khác
        System.out.println("Da them sach: " + book.getTitle().toUpperCase());  // NGUY HIỂM: book có thể null
    }
    
    // LỖI #4 và #7: Nguy cơ NullPointerException và kiểm tra null trước equals
    private Book createBook(String isbn, String title, String author, String category, double price) {
        // LỖI #7: Kiểm tra null trước equals
        if (isbn != null && isbn.equals("")) {  // Nên dùng "".equals(isbn)
            return null;
        }
        
        if (title != null && title.equals("unknown")) {  // Nên dùng "unknown".equals(title)
            title = "Default Title";
        }
        
        // LỖI #4: Nguy cơ NullPointerException
        if (isbn.length() < 10) {  // NGUY HIỂM: isbn có thể null!
            System.out.println("ISBN qua ngan");
            return null;
        }
        
        if (title.trim().isEmpty()) {  // NGUY HIỂM: title có thể null!
            System.out.println("Tieu de khong hop le");
            return null;
        }
        
        return new Book(isbn, title, author, category, price);
    }
    
    // LỖI #1 và #5: Rò rỉ tài nguyên và bắt exception chung chung
    private void searchBooks() {
        System.out.print("Nhap tu khoa tim kiem: ");
        String keyword = scanner.nextLine();
        
        try {
            // LỖI #1: Rò rỉ tài nguyên - FileWriter không được đóng
            FileWriter logWriter = new FileWriter("search_log.txt", true);
            logWriter.write("Search: " + keyword + " at " + new Date() + "\n");
            // THIẾU: logWriter.close() - Rò rỉ tài nguyên!
            
            List<Book> results = searchByKeyword(keyword);
            displaySearchResults(results);
            
        } catch (Exception e) {  // LỖI #5: Bắt Exception quá chung chung
            handleSearchError(e);
        }
    }
    
    // String comparison and null issues
    private List<Book> searchByKeyword(String keyword) {
        List<Book> results = new ArrayList<>();
        
        for (Book book : libraryService.getBooks()) {
            // String comparison with == - SonarLint issue #2
            if (book.getCategory() == keyword) {  // Should use equals()
                results.add(book);
            }
            
            // Null comparison before equals - SonarLint issue #7
            String title = book.getTitle();
            if (title != null && title.contains(keyword)) {  // Could be optimized
                results.add(book);
            }
            
            String author = book.getAuthor();
            if (author != null && author.equals(keyword)) {  // Should use keyword.equals(author)
                results.add(book);
            }
        }
        
        return results;
    }
    
    // Empty catch block - SonarLint issue #6
    private void displaySearchResults(List<Book> results) {
        try {
            if (results.isEmpty()) {
                System.out.println("Khong tim thay sach nao!");
            } else {
                System.out.println("\n=== KET QUA TIM KIEM ===");
                for (int i = 0; i < results.size(); i++) {
                    System.out.println((i + 1) + ". " + results.get(i));
                }
            }
        } catch (Exception e) {
            // Empty catch block - SonarLint issue #6
        }
    }
    
    // Resource leak with InputStream - SonarLint issue #1
    private void displayAllBooks() {
        try {
            // Resource leak - InputStream not closed
            FileInputStream configFile = new FileInputStream("display_config.txt");
            Properties props = new Properties();
            props.load(configFile);
            // configFile not closed - Resource leak!
            
            List<Book> allBooks = libraryService.getBooks();
            
            if (allBooks.isEmpty()) {
                System.out.println("Thu vien chua co sach nao!");
            } else {
                System.out.println("\n=== TAT CA SACH TRONG THU VIEN ===");
                for (int i = 0; i < allBooks.size(); i++) {
                    Book book = allBooks.get(i);
                    System.out.println((i + 1) + ". " + book);
                    
                    // Null pointer dereference - SonarLint issue #4
                    if (book.getAuthor().startsWith("J")) {  // getAuthor() could return null
                        System.out.println("   -> Tac gia bat dau bang J");
                    }
                }
            }
        } catch (IOException e) {
            handleFileError(e);
        } catch (Exception e) {  // Generic exception - SonarLint issue #5
            // Empty catch - SonarLint issue #6
        }
    }
    
    // Unused methods - SonarLint issue #3
    private void neverUsedMethod1() {
        System.out.println("This method is never called");
    }
    
    private String neverUsedMethod2(String input) {
        return "Processed: " + input;
    }
    
    // Method with unused parameters - SonarLint issue #3
    private void processBookData(List<Book> books, String unusedFormat, boolean unusedSortFlag, int unusedLimit) {
        for (Book book : books) {
            System.out.println(book.getTitle());
        }
        // unusedFormat, unusedSortFlag, and unusedLimit are never used
    }
    
    // Generic exception handling - SonarLint issue #5
    private void handleSearchError(Exception e) {
        try {
            System.err.println("Search error occurred");
            // Log to file
            FileWriter errorLog = new FileWriter("error.log", true);
            errorLog.write("Error: " + e.getMessage() + "\n");
            errorLog.close();
        } catch (Exception ex) {  // Generic exception again
            // Nested generic exception handling
        }
    }
    
    private void handleFileError(IOException e) {
        System.err.println("File operation error: " + e.getMessage());
    }
}
