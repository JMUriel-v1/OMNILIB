package Accounts;

import Service.LibraryService;
import Shelf.Books;
import Shelf.BorrowEntry;
import Utility.InputHelper;
import Utility.Reportable;
import java.time.LocalDate;
import java.util.Scanner;

// INHERITANCE: User extends Account. IMPLEMENTS: User implements the Reportable interface.
public class User extends Account implements Reportable {

    // ENCAPSULATION
    private String userId;

    // CONSTRUCTOR: calls the parent constructor with super(...)
    public User(String userId, String password) {
        super(password);
        this.userId = userId;
    }

    // ---------- OVERRIDES ----------
    @Override
    public String getAccountId() {
        return userId;
    }

    @Override
    public String getRole() {
        return "USER";
    }

    @Override
    public void displayFeatures() {
        System.out.println("1. Display all books (availability)");
        System.out.println("2. Search book");
        System.out.println("3. Borrow book");
        System.out.println("4. View my status (borrowed books & fines)");
        System.out.println("5. Simulate a date (see my fines on that date)");
        System.out.println("6. Logout");
    }

    // OVERRIDE of Reportable.generateReport(): the user's own status, including fines
    @Override
    public void generateReport() {
        System.out.println("\n=== MY STATUS (Date: " + LibraryService.getSystemDate() + ") ===");
        System.out.println("User ID        : " + userId);
        System.out.println("Borrowed Count : " + getBorrowedCount());
        System.out.printf("Unpaid Fines   : $%.2f%n", getUnpaidFines());
        System.out.println("Borrow Limit   : " + getBorrowedCount() + "/" + LibraryService.MAX_BORROWED);
        System.out.println("Borrow History :");

        boolean hasHistory = false;
        for (BorrowEntry entry : LibraryService.getBorrowRecord()) {
            if (entry.getUserId().equalsIgnoreCase(userId)) {
                System.out.println("  - " + LibraryService.describeEntry(entry));
                hasHistory = true;
            }
        }
        if (!hasHistory) {
            System.out.println("  (No borrow records yet)");
        }
    }

    @Override
    public void showMenu(Scanner scanner) {
        while (true) {
            System.out.println(buildMenuHeader());   // protected method inherited from Account
            displayFeatures();
            int choice = InputHelper.readIntInRange(scanner, "Choose an option: ", 1, 6);

            switch (choice) {
                case 1:
                    LibraryService.displayBooks();
                    break;
                case 2:
                    searchBook(scanner);
                    break;
                case 3:
                    borrowBook(scanner);
                    break;
                case 4:
                    generateReport();
                    break;
                case 5:
                    simulateFines(scanner);
                    break;
                case 6:
                    System.out.println("Logging out...");
                    return;
            }
        }
    }

    // ---------- Core methods ----------
    public void searchBook(Scanner scanner) {
        LibraryService.searchBook(scanner);
    }

    // Read-only simulation of this user's fines on a chosen date (current date is unchanged)
    public void simulateFines(Scanner scanner) {
        System.out.println("\n=== DATE SIMULATION (current date stays " + LibraryService.getSystemDate() + ") ===");
        LocalDate simDate;
        while (true) {
            simDate = InputHelper.readDate(scanner, "Enter date to simulate (YYYY-MM-DD, blank to cancel): ", true);
            if (simDate == null) {
                System.out.println("Cancelled.");
                return;
            }
            String err = LibraryService.validateSimulationDate(simDate);
            if (err == null) break;
            System.out.println(err);
        }
        LibraryService.displayFineSimulation(simDate, userId);
    }

    public static User registerUser(Scanner scanner) {
        System.out.println("\n=== REGISTER NEW USER ===");

        String id;
        while (true) {
            System.out.print("Enter User ID (e.g., U004, blank to cancel): ");
            id = scanner.nextLine().trim();
            if (id.isEmpty()) {
                System.out.println("Registration cancelled.");
                return null;
            }
            String err = LibraryService.validateNewUserId(id);
            if (err == null) break;
            System.out.println(err);
        }

        String pass;
        while (true) {
            System.out.print("Create Password (4-30 characters, no spaces): ");
            pass = scanner.nextLine().trim();
            if (InputHelper.isValidPassword(pass)) break;
            System.out.println("Invalid password. Use 4-30 characters with no spaces.");
        }

        User newUser = new User(id, pass);   // OBJECT CREATION
        LibraryService.addUser(newUser);
        System.out.println("Registration successful! You can now log in with User ID: " + id);
        return newUser;
    }

    public void borrowBook(Scanner scanner) {
        System.out.print("Enter Book ID to borrow (e.g., B001, blank to cancel): ");
        String targetId = scanner.nextLine().trim();
        if (targetId.isEmpty()) {
            System.out.println("Cancelled.");
            return;
        }

        String err = LibraryService.validateBorrow(userId, targetId);
        if (err != null) {
            System.out.println(err);
            return;
        }

        Books book = LibraryService.findBookById(targetId);
        System.out.println("\nYou are about to borrow:");
        book.displayBookInfo();
        System.out.println("Borrow Date : " + LibraryService.getSystemDate());
        System.out.println("Due Date    : " + LibraryService.getSystemDate().plusDays(LibraryService.BORROW_DAYS));
        System.out.printf("Late fine: $%.2f/day | Damage fine: $%.2f%n",
                LibraryService.DAILY_OVERDUE_FINE, LibraryService.DAMAGE_FINE);

        if (!InputHelper.readYesNo(scanner, "Confirm borrow? (y/n): ")) {
            System.out.println("Borrow cancelled.");
            return;
        }

        BorrowEntry entry = LibraryService.borrow(userId, targetId);
        if (entry == null) {
            System.out.println("Borrow failed. Please try again.");
            return;
        }

        System.out.println("\n*** BORROW CONFIRMED ***");
        System.out.println("Book     : " + entry.getBookTitle() + " (" + entry.getBookId() + ")");
        System.out.println("Borrowed : " + entry.getBorrowDate());
        System.out.println("Due Date : " + entry.getDueDate());
        System.out.println("Note: Please return the book to an Admin for return processing.");
        System.out.print("\nPress ENTER to go back to the User Menu...");
        scanner.nextLine();
    }

    // ---------- GETTERS (values are computed from the records, so they are always up to date) ----------
    public String getUserId() { return userId; }

    public int getBorrowedCount() {
        return LibraryService.getBorrowedCount(userId);
    }

    public double getUnpaidFines() {
        return LibraryService.getUnpaidFines(userId);
    }
}