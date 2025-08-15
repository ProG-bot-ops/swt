# 🔧 HƯỚNG DẪN FIX CÁC LỖI SONARLINT

## 📋 Tóm tắt 10 loại lỗi và cách fix

### 🔴 **LỖI #1: Rò rỉ tài nguyên (Resource Leak)**
**Vấn đề:** FileInputStream, Scanner, Connection... không được đóng
```java
// ❌ SAI:
FileInputStream fis = new FileInputStream("file.txt");
// ... sử dụng fis
// Thiếu: fis.close()

// ✅ FIX 1: Try-with-resources (KHUYẾN NGHỊ)
try (FileInputStream fis = new FileInputStream("file.txt")) {
    // ... sử dụng fis
} // Tự động đóng

// ✅ FIX 2: Finally block
FileInputStream fis = null;
try {
    fis = new FileInputStream("file.txt");
    // ... sử dụng fis
} finally {
    if (fis != null) fis.close();
}
```

### 🔴 **LỖI #2: So sánh String bằng ==**
**Vấn đề:** == so sánh địa chỉ, không phải nội dung
```java
// ❌ SAI:
if (name == "admin") { ... }

// ✅ FIX 1: Equals với null check
if (name != null && name.equals("admin")) { ... }

// ✅ FIX 2: Literal equals (KHUYẾN NGHỊ)
if ("admin".equals(name)) { ... }

// ✅ FIX 3: Objects.equals()
if (Objects.equals(name, "admin")) { ... }
```

### 🔴 **LỖI #3: Biến/Method không sử dụng**
**Vấn đề:** Code rối, khó bảo trì
```java
// ❌ SAI:
private int unusedVariable = 10;
private void neverCalledMethod() { ... }
public void method(String used, String unused) { ... }

// ✅ FIX 1: Xóa nếu không cần
// Xóa biến và method không dùng

// ✅ FIX 2: Sử dụng trong code
System.out.println(unusedVariable);
neverCalledMethod();
```

### 🔴 **LỖI #4: Null Pointer Exception**
**Vấn đề:** Gọi method trên object có thể null
```java
// ❌ SAI:
String result = getString().toUpperCase(); // getString() có thể null

// ✅ FIX 1: Null check
String str = getString();
if (str != null) {
    String result = str.toUpperCase();
}

// ✅ FIX 2: Objects.requireNonNull()
String result = Objects.requireNonNull(getString()).toUpperCase();

// ✅ FIX 3: Optional (Java 8+)
Optional.ofNullable(getString())
    .map(String::toUpperCase)
    .ifPresent(System.out::println);
```

### 🔴 **LỖI #5: Bắt Exception quá chung chung**
**Vấn đề:** Che giấu lỗi thật, khó debug
```java
// ❌ SAI:
try {
    // code có thể throw IOException, SQLException
} catch (Exception e) { ... }

// ✅ FIX: Bắt exception cụ thể
try {
    // code
} catch (IOException e) {
    // xử lý IO error
} catch (SQLException e) {
    // xử lý DB error
}
```

### 🔴 **LỖI #6: Khối catch trống**
**Vấn đề:** Bỏ qua lỗi, khó xác định nguyên nhân
```java
// ❌ SAI:
try {
    riskyOperation();
} catch (IOException e) {
    // trống
}

// ✅ FIX 1: Log error
catch (IOException e) {
    System.err.println("File error: " + e.getMessage());
}

// ✅ FIX 2: Rethrow
catch (IOException e) {
    throw new RuntimeException("Operation failed", e);
}

// ✅ FIX 3: Handle gracefully
catch (IOException e) {
    return getDefaultValue();
}
```

### 🔴 **LỖI #7: Null comparison trước equals**
**Vấn đề:** Code dài dòng, có thể tối ưu
```java
// ❌ SAI:
if (variable != null && variable.equals("test")) { ... }

// ✅ FIX 1: Đảo ngược (KHUYẾN NGHỊ)
if ("test".equals(variable)) { ... }

// ✅ FIX 2: Objects.equals()
if (Objects.equals(variable, "test")) { ... }
```

### 🔴 **LỖI #8: Biến có thể là final**
**Vấn đề:** Mất cơ hội tăng tính bất biến
```java
// ❌ SAI:
String message = "Hello";
int count = 10;
// ... không thay đổi giá trị

// ✅ FIX: Thêm final
final String message = "Hello";
final int count = 10;
```

### 🔴 **LỖI #9: Code lặp lại (Duplicate blocks)**
**Vấn đề:** Khó bảo trì, vi phạm DRY principle
```java
// ❌ SAI:
public void saveUser() {
    System.out.println("Saving...");
    // logic save
    System.out.println("Done");
}
public void updateUser() {
    System.out.println("Updating...");
    // logic update  
    System.out.println("Done");
}

// ✅ FIX: Extract method
private void performOperation(String action, Runnable operation) {
    System.out.println(action + "...");
    operation.run();
    System.out.println("Done");
}

public void saveUser() {
    performOperation("Saving", this::doSave);
}
```

### 🔴 **LỖI #10: Boxing/Unboxing không cần thiết**
**Vấn đề:** Lãng phí bộ nhớ, giảm hiệu suất
```java
// ❌ SAI:
Integer count = Integer.valueOf(5);
int primitive = count.intValue();
list.add(Integer.valueOf(10));

// ✅ FIX: Dùng primitive type
int count = 5;
int primitive = count;
list.add(10); // autoboxing tự động
```

## 🎯 **Tips chung để tránh lỗi SonarLint:**

1. **Luôn dùng try-with-resources** cho tài nguyên
2. **Không bao giờ dùng == với String**, luôn dùng equals()
3. **Xóa code không dùng** thường xuyên
4. **Kiểm tra null** trước khi sử dụng object
5. **Bắt exception cụ thể**, không dùng Exception chung
6. **Luôn xử lý exception**, không để catch trống
7. **Dùng final** cho biến không thay đổi
8. **Refactor code lặp** thành method chung
9. **Dùng primitive type** khi không cần wrapper class
10. **Sử dụng IDE warnings** và SonarLint để phát hiện sớm

## 🔍 **Cách tìm và fix trong project này:**

1. **Tìm theo số lỗi:** `LỖI #1`, `LỖI #2`, v.v.
2. **Đọc comment** để hiểu vấn đề
3. **Xem phần "CÁCH FIX"** để biết cách sửa
4. **Apply fix** và test lại
5. **Chạy SonarLint** để verify đã fix

---
*💡 Tip: Hãy fix từng loại một cách systematic để hiểu rõ từng pattern!*
