import java.util.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// ==========================================
// 1. CORE DATA MODELS (The "Objects")
// ==========================================

// Abstract parent class for all items
abstract class LibraryItem {
    private String id;
    private String title;
    private boolean isCheckedOut;
    private LocalDate dueDate;

    public LibraryItem(String id, String title) {
        this.id = id;
        this.title = title;
        this.isCheckedOut = false;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public boolean isCheckedOut() { return isCheckedOut; }
    public LocalDate getDueDate() { return dueDate; }

    // Logic to check out an item
    public void checkOut() {
        this.isCheckedOut = true;
        this.dueDate = LocalDate.now().plusDays(14); // 2 week loan
    }

    // Logic to return an item
    public void returnBack() {
        this.isCheckedOut = false;
        this.dueDate = null;
    }

    // Abstract: Children must define how to calculate their specific fines
    public abstract double calculateFine();

    @Override
    public String toString() {
        String statusStr = isCheckedOut ? "[Checked Out]" : "[Available]";
        return String.format("%-5s | %-25s | %s", id, title, statusStr);
    }
}

// Concrete Class: Book
class Book extends LibraryItem {
    private String author;

    public Book(String id, String title, String author) {
        super(id, title);
        this.author = author;
    }

    @Override
    public double calculateFine() {
        if (getDueDate() == null || LocalDate.now().isBefore(getDueDate())) return 0;
        long days = ChronoUnit.DAYS.between(getDueDate(), LocalDate.now());
        return days * 0.50; // 50 cents per day fine
    }
}

// Class: Member (The User)
class Member {
    private String id;
    private String name;

    public Member(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
}

// ==========================================
// 2. LOGIC CONTROLLER (The "Brain")
// ==========================================

class LibraryManager {
    private List<LibraryItem> items = new ArrayList<>();
    private List<Member> members = new ArrayList<>();
    // A map to track who borrowed what: ItemID -> MemberID
    private Map<String, String> loanRecords = new HashMap<>();

    // --- Add Data ---
    public void addBook(String id, String title, String author) {
        items.add(new Book(id, title, author));
        System.out.println(" >> [SUCCESS] Book '" + title + "' added to library.");
    }

    public void addMember(String id, String name) {
        members.add(new Member(id, name));
        System.out.println(" >> [SUCCESS] Member '" + name + "' registered.");
    }

    // --- Find Helpers ---
    private LibraryItem findItem(String id) {
        return items.stream().filter(i -> i.getId().equals(id)).findFirst().orElse(null);
    }

    private Member findMember(String id) {
        return members.stream().filter(m -> m.getId().equals(id)).findFirst().orElse(null);
    }

    // --- Actions ---
    public void borrowItem(String itemId, String memberId) {
        LibraryItem item = findItem(itemId);
        Member member = findMember(memberId);

        if (item == null) {
            System.out.println(" >> [ERROR] Item ID not found.");
            return;
        }
        if (member == null) {
            System.out.println(" >> [ERROR] Member ID not found.");
            return;
        }
        if (item.isCheckedOut()) {
            System.out.println(" >> [ERROR] Item is already currently borrowed.");
            return;
        }

        item.checkOut();
        loanRecords.put(itemId, memberId);
        System.out.println(" >> [SUCCESS] " + member.getName() + " successfully borrowed '" + item.getTitle() + "'");
    }

    public void returnItem(String itemId) {
        LibraryItem item = findItem(itemId);

        if (item == null) {
            System.out.println(" >> [ERROR] Item ID not found.");
            return;
        }
        if (!item.isCheckedOut()) {
            System.out.println(" >> [ERROR] This item is not checked out.");
            return;
        }

        double fine = item.calculateFine();
        if (fine > 0) {
            System.out.println(" >> [ALERT] Item is overdue! Please collect fine: $" + fine);
        }

        item.returnBack();
        loanRecords.remove(itemId);
        System.out.println(" >> [SUCCESS] Item returned successfully.");
    }

    public void showInventory() {
        System.out.println("\n----------------- LIBRARY INVENTORY -----------------");
        System.out.println(String.format("%-5s | %-25s | %s", "ID", "TITLE", "STATUS"));
        System.out.println("-----------------------------------------------------");
        if (items.isEmpty()) {
            System.out.println(" (Library is empty)");
        } else {
            for (LibraryItem item : items) {
                System.out.println(item);
            }
        }
        System.out.println("-----------------------------------------------------");
    }
}

// ==========================================
// 3. USER INTERFACE (The "Menu")
// ==========================================

public class LibraryManagementSystem {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        LibraryManager lib = new LibraryManager();

        // Pre-load some data so the user can test immediately
        lib.addBook("101", "Java Programming", "J. Gosling");
        lib.addBook("102", "Clean Code", "R. Martin");
        lib.addMember("M1", "Alice");

        while (true) {
            System.out.println("\n=================================");
            System.out.println("    LIBRARY MANAGEMENT SYSTEM    ");
            System.out.println("=================================");
            System.out.println(" 1. View All Books");
            System.out.println(" 2. Borrow a Book");
            System.out.println(" 3. Return a Book");
            System.out.println(" 4. Add New Book");
            System.out.println(" 5. Register Member");
            System.out.println(" 6. Exit");
            System.out.print("\nSelect Option (1-6): ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    lib.showInventory();
                    break;

                case "2":
                    System.out.print("Enter Item ID to borrow: ");
                    String bItemId = scanner.nextLine();
                    System.out.print("Enter Member ID: ");
                    String bMemId = scanner.nextLine();
                    lib.borrowItem(bItemId, bMemId);
                    break;

                case "3":
                    System.out.print("Enter Item ID to return: ");
                    String rItemId = scanner.nextLine();
                    lib.returnItem(rItemId);
                    break;

                case "4":
                    System.out.print("Enter New Book ID: ");
                    String newId = scanner.nextLine();
                    System.out.print("Enter Title: ");
                    String newTitle = scanner.nextLine();
                    System.out.print("Enter Author: ");
                    String newAuthor = scanner.nextLine();
                    lib.addBook(newId, newTitle, newAuthor);
                    break;

                case "5":
                    System.out.print("Enter New Member ID: ");
                    String mId = scanner.nextLine();
                    System.out.print("Enter Name: ");
                    String mName = scanner.nextLine();
                    lib.addMember(mId, mName);
                    break;

                case "6":
                    System.out.println("Exiting System. Goodbye!");
                    scanner.close();
                    return;

                default:
                    System.out.println(" >> [Invalid Option] Please try again.");
            }

            // Small pause simply for user experience
            System.out.println("(Press Enter to continue...)");
            scanner.nextLine();
        }
    }
}