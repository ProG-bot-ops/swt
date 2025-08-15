package library.model;

import java.util.Date;

// Class mô tả thông tin sách
public class Book {
    private String isbn;
    private String title;
    private String author;
    private String category;
    private Date publishDate;
    private boolean available;
    private double price;
    
    // LỖI #3: Biến không sử dụng - SonarLint sẽ cảnh báo "Remove this unused field"
    private String unusedField = "Biến này không bao giờ được sử dụng";
    private int unusedCounter = 0;        // Biến không dùng
    private boolean unusedFlag = true;    // Biến không dùng
    
    public Book(String isbn, String title, String author, String category, double price) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.category = category;
        this.price = price;
        this.publishDate = new Date();
        this.available = true;
    }
    
    // LỖI #8: Biến có thể là final - SonarLint sẽ gợi ý "Add the 'final' modifier"
    public String getDisplayInfo() {
        String prefix = "BOOK: ";         // Nên là: final String prefix
        String separator = " - ";         // Nên là: final String separator  
        String suffix = " (Available)";   // Nên là: final String suffix
        
        return prefix + title + separator + author + (available ? suffix : " (Borrowed)");
    }
    
    // LỖI #2: So sánh String bằng == - SonarLint sẽ cảnh báo "Use equals() to compare strings"
    public boolean isInCategory(String categoryName) {
        if (category == categoryName) {  // SAI: Nên dùng category.equals(categoryName)
            return true;
        }
        return category == "Fiction" || category == "Science";  // SAI: Nên dùng equals()
    }
    
    // LỖI #7: Kiểm tra null trước equals - SonarLint sẽ gợi ý "Use literal.equals(variable)"
    public boolean hasAuthor(String authorName) {
        if (authorName != null && authorName.equals(this.author)) {  // Nên dùng: this.author.equals(authorName)
            return true;
        }
        return false;
    }
    
    // LỖI #4: Nguy cơ NullPointerException - SonarLint sẽ cảnh báo "Possible null pointer dereference"
    public void updateTitle(String newTitle) {
        this.title = newTitle.trim();  // NGUY HIỂM: newTitle có thể null!
        System.out.println("Updated title length: " + newTitle.length());  // NGUY HIỂM NPE!
    }
    
    // LỖI #3: Method không được sử dụng
    private void neverUsedMethod() {
        System.out.println("Method này không bao giờ được gọi");
    }
    
    // LỖI #3: Method có tham số không sử dụng
    public void processBook(String data, int unusedParam, boolean unusedFlag) {
        System.out.println("Processing: " + data);
        // unusedParam và unusedFlag không bao giờ được sử dụng
    }
    
    // LỖI #6: Khối catch trống - SonarLint sẽ cảnh báo "Either log or rethrow this exception"
    // CÁCH FIX: Thêm logging hoặc xử lý exception
    // FIX 1: System.err.println("Invalid ISBN: " + e.getMessage());
    // FIX 2: throw new RuntimeException("ISBN validation failed", e);
    // FIX 3: Logger.error("ISBN validation error", e);
    public void validateISBN() {
        try {
            if (isbn == null || isbn.length() < 10) {
                throw new IllegalArgumentException("Invalid ISBN");
            }
        } catch (IllegalArgumentException e) {
            // LỖI: Khối catch trống - bỏ qua lỗi mà không xử lý hoặc log
        }
    }
    
    // LỖI #5: Bắt Exception quá chung chung - SonarLint sẽ cảnh báo "Catch specific exceptions"
    // CÁCH FIX: Bắt các exception cụ thể thay vì Exception chung
    // FIX: catch (InterruptedException e) { ... }
    //      catch (IOException e) { ... }
    //      catch (SQLException e) { ... }
    public void backup() {
        try {
            // Mô phỏng thao tác backup
            Thread.sleep(1000);
            System.out.println("Book backed up: " + title);
        } catch (Exception e) {  // SAI: Quá chung chung, nên bắt InterruptedException
            e.printStackTrace();
        }
    }
    
    // Getters and setters
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public Date getPublishDate() { return publishDate; }
    public boolean isAvailable() { return available; }
    public double getPrice() { return price; }
    
    public void setAvailable(boolean available) { this.available = available; }
    public void setPrice(double price) { this.price = price; }
    
    @Override
    public String toString() {
        return String.format("Book{isbn='%s', title='%s', author='%s', category='%s', price=%.2f, available=%s}", 
                           isbn, title, author, category, price, available);
    }
}
