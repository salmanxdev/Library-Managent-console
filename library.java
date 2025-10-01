import java.io.*; 
import java.util.*;

class Book { String title; String author; int bookId; String category; boolean isAvailable = true; int issuedToStudentId = -1; int issuedDays = 0;

public Book(String title, String author, int bookId, String category, boolean isAvailable) {
    this.title = title;
    this.author = author;
    this.bookId = bookId;
    this.category = category;
    this.isAvailable = isAvailable;
}

public void displayBookInfo() {
    System.out.println("\n📚 Title: " + title);
    System.out.println("✍️ Author: " + author);
    System.out.println("🔢 Book ID: " + bookId);
    System.out.println("📂 Category: " + category);
    System.out.println("📌 Status: " + (isAvailable ? "Available" : "Issued"));
}

}

class Student { int studentId; String name; String branch; int year; List<Integer> borrowedBooks = new ArrayList<>();

public Student(int studentId, String name, String branch, int year) {
    this.studentId = studentId;
    this.name = name;
    this.branch = branch;
    this.year = year;
}

public void displayStudentInfo() {
    System.out.println("\n👤 Name: " + name);
    System.out.println("🆔 ID: " + studentId);
    System.out.println("📚 Branch: " + branch);
    System.out.println("🎓 Year: " + year);
}

public void borrowBook(int bookId) {
    borrowedBooks.add(bookId);
    System.out.println("✅ Book ID " + bookId + " borrowed by Student ID: " + studentId);
}

public void returnBook(int bookId) {
    if (borrowedBooks.remove(Integer.valueOf(bookId))) {
        System.out.println("✅ Book ID " + bookId + " removed from student's borrowed list.");
    } else {
        System.out.println("❌ Book ID not found in student's borrowed list.");
    }
}

}

class LibraryManager { List<Book> books = new ArrayList<>(); List<Student> students = new ArrayList<>();

public void loadBooks(String filePath) {
    try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
        String line;
        while ((line = br.readLine()) != null) {
            String[] data = line.split("\\|");
            books.add(new Book(data[0], data[1], Integer.parseInt(data[2]), data[3], Boolean.parseBoolean(data[4])));
        }
    } catch (IOException e) {
        System.out.println("Error loading books: " + e.getMessage());
    }
}

public void loadStudents(String filePath) {
    try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
        String line;
        while ((line = br.readLine()) != null) {
            String[] data = line.split("\\|");
            students.add(new Student(Integer.parseInt(data[0]), data[1], data[2], Integer.parseInt(data[3])));
        }
    } catch (IOException e) {
        System.out.println("Error loading students: " + e.getMessage());
    }
}

public Book findBookById(int bookId) {
    for (Book b : books) {
        if (b.bookId == bookId) return b;
    }
    return null;
}

public Student findStudentById(int studentId) {
    for (Student s : students) {
        if (s.studentId == studentId) return s;
    }
    return null;
}

public void issueBook(int bookId, int studentId, int days) {
    Book book = findBookById(bookId);
    Student student = findStudentById(studentId);

    if (book == null || student == null) {
        System.out.println("❌ Book or Student not found.");
        return;
    }

    if (!book.isAvailable) {
        System.out.println("❌ Book is already issued.");
        return;
    }

    book.isAvailable = false;
    book.issuedToStudentId = studentId;
    book.issuedDays = days;
    student.borrowBook(bookId);
    System.out.println("✅ Book issued successfully.");
}

public void returnBook(int bookId, int studentId) {
    Book book = findBookById(bookId);
    Student student = findStudentById(studentId);

    if (book == null || student == null || book.isAvailable || book.issuedToStudentId != studentId) {
        System.out.println("❌ Invalid return attempt.");
        return;
    }

    book.isAvailable = true;
    book.issuedToStudentId = -1;
    book.issuedDays = 0;
    student.returnBook(bookId);
    System.out.println("✅ Book returned successfully.");
}

public void listAllBooks() {
    for (Book b : books) b.displayBookInfo();
}

public void listAllStudents() {
    for (Student s : students) s.displayStudentInfo();
}

}

public class Main { public static void main(String[] args) { Scanner scanner = new Scanner(System.in); LibraryManager lib = new LibraryManager();

lib.loadBooks("/storage/emulated/0/books.txt");
    lib.loadStudents("/storage/emulated/0/students.txt");

    while (true) {
        System.out.println("\n📚 STUDENT LIBRARY MENU:");
        System.out.println("1. List All Books");
        System.out.println("2. List All Students");
        System.out.println("3. Issue Book");
        System.out.println("4. Return Book");
        System.out.println("5. Exit");
        System.out.print("Choose option: ");

        int option = scanner.nextInt();

        switch (option) {
            case 1:
                lib.listAllBooks();
                break;
            case 2:
                lib.listAllStudents();
                break;
            case 3:
                System.out.print("Enter Book ID to issue: ");
                int bid = scanner.nextInt();
                System.out.print("Enter Student ID: ");
                int sid = scanner.nextInt();
                System.out.print("Enter days: ");
                int days = scanner.nextInt();
                lib.issueBook(bid, sid, days);
                break;
            case 4:
                System.out.print("Enter Book ID to return: ");
                int bookId = scanner.nextInt();
                System.out.print("Enter Student ID: ");
                int studentId = scanner.nextInt();
                lib.returnBook(bookId, studentId);
                break;
            case 5:
                System.out.println("Exiting...");
                return;
            default:
                System.out.println("❌ Invalid option");
        }
    }
}

}

