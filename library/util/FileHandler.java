package library.util;

import java.io.*;
import java.util.*;
import library.model.Book;

public class FileHandler {
    
    // LỖI #3: Biến không sử dụng - SonarLint sẽ cảnh báo "Remove this unused field"
    private static String unusedDefaultPath = "/default/path";        // Biến không dùng
    private static int unusedBufferSize = 8192;                       // Biến không dùng
    private static boolean unusedCompressionEnabled = false;          // Biến không dùng
    
    // LỖI #10: Boxing/Unboxing không cần thiết - SonarLint sẽ cảnh báo "Remove unnecessary boxing"
    // CÁCH FIX: Dùng primitive type thay vì wrapper class khi có thể
    public static void demonstrateBoxingIssues() {
        // Boxing không cần thiết - lãng phí bộ nhớ
        // FIX: int count = 5; thay vì Integer.valueOf(5)
        Integer count = Integer.valueOf(5);                           // SAI: Nên là int count = 5;
        Integer maxBooks = Integer.valueOf(1000);                     // SAI: Nên là int maxBooks = 1000;
        Boolean isEnabled = Boolean.valueOf(true);                    // SAI: Nên là boolean isEnabled = true;
        Double averageRating = Double.valueOf(4.5);                   // SAI: Nên là double averageRating = 4.5;
        Long timestamp = Long.valueOf(System.currentTimeMillis());    // SAI: Nên là long timestamp;
        
        // Unboxing không cần thiết
        // FIX: int primitiveCount = count; thay vì count.intValue()
        int primitiveCount = count.intValue();                        // SAI: Nên là int primitiveCount = count;
        boolean primitiveFlag = isEnabled.booleanValue();             // SAI: Nên là boolean primitiveFlag = isEnabled;
        double primitiveRating = averageRating.doubleValue();         // SAI: Nên là double primitiveRating = averageRating;
        
        // Boxing trong collections
        // FIX: numbers.add(1); thay vì Integer.valueOf(1)
        List<Integer> numbers = new ArrayList<>();
        numbers.add(Integer.valueOf(1));  // SAI: Nên là numbers.add(1);
        numbers.add(Integer.valueOf(2));  // SAI: Nên là numbers.add(2);
        numbers.add(Integer.valueOf(3));  // SAI: Nên là numbers.add(3);
        
        // Thêm các ví dụ boxing khác
        Short version = Short.valueOf((short) 1);    // SAI: Nên là short version = 1;
        Byte flags = Byte.valueOf((byte) 0xFF);      // SAI: Nên là byte flags = (byte) 0xFF;
        Float precision = Float.valueOf(2.5f);       // SAI: Nên là float precision = 2.5f;
    }
    
    // LỖI #10: Boxing trong method calls
    public static Integer calculateTotal(Integer base, Integer multiplier) {
        return Integer.valueOf(base.intValue() * multiplier.intValue());  // Nhiều lỗi boxing/unboxing!
    }
    
    // LỖI #10: Boxing trong collections
    public static void processNumbers() {
        Map<Integer, String> bookCounts = new HashMap<>();
        bookCounts.put(Integer.valueOf(1), "One book");   // SAI: Nên là bookCounts.put(1, "One book");
        bookCounts.put(Integer.valueOf(2), "Two books");  // SAI: Nên là bookCounts.put(2, "Two books");
        
        Integer key = Integer.valueOf(1);  // SAI: Nên là int key = 1;
        String value = bookCounts.get(key);
        System.out.println(value);
    }
    
    // LỖI #9: KHỐI CODE LẶP LẠI (DUPLICATE CODE BLOCKS)
    // CÁCH FIX: Refactor thành method chung với tham số
    // FIX: Tạo method writeBookToFile(Book book, String filename, String prefix, String logFile)
    // Rồi gọi: writeBookToFile(book, filename, "[SAVE]", "save_errors.log")
    // Ba method này có cấu trúc code rất giống nhau - cần refactor thành method chung
    
    public static void saveBookToFile(Book book, String filename) {
        // LỖI #8: Biến có thể là final
        String logPrefix = "[SAVE] ";             // Nên là: final String logPrefix
        String timestamp = new Date().toString();  // Nên là: final String timestamp
        
        System.out.println(logPrefix + timestamp + ": Saving book to " + filename);
        try {
            FileWriter writer = new FileWriter(filename, true);
            writer.write("BOOK_DATA: " + book.toString() + "\n");
            writer.write("SAVED_AT: " + new Date() + "\n");
            writer.write("STATUS: SUCCESS\n");
            writer.write("---\n");
            writer.close();
            System.out.println(logPrefix + "Book saved successfully");
        } catch (IOException e) {
            System.err.println(logPrefix + "Error saving book: " + e.getMessage());
            try {
                FileWriter errorLog = new FileWriter("save_errors.log", true);
                errorLog.write("SAVE_ERROR: " + e.getMessage() + " at " + new Date() + "\n");
                errorLog.close();
            } catch (IOException ex) {
                // LỖI #6: Khối catch trống
            }
        } catch (Exception e) {  // LỖI #5: Bắt Exception quá chung chung
            System.err.println("Unexpected error during save");
        }
    }
    
    public static void exportBookToFile(Book book, String filename) {
        // Variables that could be final - SonarLint issue #8
        String logPrefix = "[EXPORT] ";  // Could be final
        String timestamp = new Date().toString();  // Could be final
        
        System.out.println(logPrefix + timestamp + ": Exporting book to " + filename);
        try {
            FileWriter writer = new FileWriter(filename, true);
            writer.write("BOOK_DATA: " + book.toString() + "\n");
            writer.write("EXPORTED_AT: " + new Date() + "\n");
            writer.write("STATUS: SUCCESS\n");
            writer.write("---\n");
            writer.close();
            System.out.println(logPrefix + "Book exported successfully");
        } catch (IOException e) {
            System.err.println(logPrefix + "Error exporting book: " + e.getMessage());
            try {
                FileWriter errorLog = new FileWriter("export_errors.log", true);
                errorLog.write("EXPORT_ERROR: " + e.getMessage() + " at " + new Date() + "\n");
                errorLog.close();
            } catch (IOException ex) {
                // Empty catch - SonarLint issue #6
            }
        } catch (Exception e) {  // Generic exception - SonarLint issue #5
            System.err.println("Unexpected error during export");
        }
    }
    
    public static void backupBookToFile(Book book, String filename) {
        // Variables that could be final - SonarLint issue #8
        String logPrefix = "[BACKUP] ";  // Could be final
        String timestamp = new Date().toString();  // Could be final
        
        System.out.println(logPrefix + timestamp + ": Backing up book to " + filename);
        try {
            FileWriter writer = new FileWriter(filename, true);
            writer.write("BOOK_DATA: " + book.toString() + "\n");
            writer.write("BACKED_UP_AT: " + new Date() + "\n");
            writer.write("STATUS: SUCCESS\n");
            writer.write("---\n");
            writer.close();
            System.out.println(logPrefix + "Book backed up successfully");
        } catch (IOException e) {
            System.err.println(logPrefix + "Error backing up book: " + e.getMessage());
            try {
                FileWriter errorLog = new FileWriter("backup_errors.log", true);
                errorLog.write("BACKUP_ERROR: " + e.getMessage() + " at " + new Date() + "\n");
                errorLog.close();
            } catch (IOException ex) {
                // Empty catch - SonarLint issue #6
            }
        } catch (Exception e) {  // Generic exception - SonarLint issue #5
            System.err.println("Unexpected error during backup");
        }
    }
    
    // LỖI #1: Ví dụ rò rỉ tài nguyên
    public static String readFileContent(String filename) {
        StringBuilder content = new StringBuilder();
        try {
            BufferedReader reader = new BufferedReader(new FileReader(filename));
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            // THIẾU: reader.close() - Rò rỉ tài nguyên!
        } catch (IOException e) {
            // LỖI #6: Khối catch trống
        }
        return content.toString();
    }
    
    // LỖI #1: Thêm nhiều rò rỉ tài nguyên
    public static void copyFile(String source, String destination) {
        try {
            FileInputStream fis = new FileInputStream(source);
            FileOutputStream fos = new FileOutputStream(destination);
            
            byte[] buffer = new byte[1024];
            int length;
            while ((length = fis.read(buffer)) > 0) {
                fos.write(buffer, 0, length);
            }
            // THIẾU: fis.close() và fos.close() - Rò rỉ tài nguyên!
        } catch (Exception e) {  // LỖI #5: Bắt Exception quá chung chung
            e.printStackTrace();
        }
    }
    
    // LỖI #2: So sánh String bằng ==
    public static boolean isValidFileType(String extension) {
        return extension == ".txt" || extension == ".csv" || extension == ".json";  // SAI: Nên dùng equals()
    }
    
    // LỖI #7: Kiểm tra null trước equals
    public static boolean hasValidExtension(String filename, String expectedExtension) {
        if (filename != null && filename.endsWith(expectedExtension)) {  // Có thể tối ưu hóa
            return true;
        }
        
        String extension = getFileExtension(filename);
        if (extension != null && extension.equals(expectedExtension)) {  // Nên dùng expectedExtension.equals(extension)
            return true;
        }
        
        return false;
    }
    
    // LỖI #4: Nguy cơ NullPointerException
    public static String getFileExtension(String filename) {
        if (filename.contains(".")) {  // NGUY HIỂM: filename có thể null!
            return filename.substring(filename.lastIndexOf("."));  // NGUY HIỂM NPE!
        }
        return "";
    }
    
    // LỖI #3: Các method không được sử dụng
    // CÁCH FIX: Xóa method hoặc gọi nó ở đâu đó
    // FIX 1: Xóa hẳn nếu không cần
    // FIX 2: Sử dụng method trong code khác
    private static void neverUsedUtility() {
        System.out.println("Method utility này không bao giờ được gọi");
    }
    
    private static String formatFileSize(long size) {
        return size + " bytes";  // Method này không được sử dụng
    }
    
    // LỖI #3: Method có tham số không sử dụng
    // CÁCH FIX: Xóa tham số hoặc sử dụng chúng
    // FIX: public static void processFileData(String filename) { ... }
    public static void processFileData(String filename, String unusedEncoding, boolean unusedValidateFlag, int unusedMaxSize) {
        System.out.println("Processing file: " + filename);
        // unusedEncoding, unusedValidateFlag, và unusedMaxSize không được sử dụng
    }
}
