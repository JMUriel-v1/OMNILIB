package Accounts;

import Service.LibraryService;
import Shelf.Books;
import Shelf.BorrowEntry;
import Utility.InputHelper;
import Utility.Reportable;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

// INHERITANCE: Admin extends Account. IMPLEMENTS: Admin implements the Reportable interface.
public class Admin extends Account implements Reportable {

    // ENCAPSULATION
    private String adminId;

    // CONSTRUCTOR: calls the parent constructor with super(...)
    public Admin(String adminId, String password) {
        super(password);
        this.adminId = adminId;
    }

    // ---------- OVERRIDES of the abstract methods in Account ----------
    @Override
    public String getAccountId() {
        return adminId;
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    @Override
    public void displayFeatures() {
        System.out.println("1. Book overview (all books, availability & borrowed stats)");
        System.out.println("2. View user info");
        System.out.println("3. Update book record (Add / Edit)");
        System.out.println("4. Process book return (asks date, applies fines)");
        System.out.println("5. Simulate a date (see everyone's fines on that date)");
        System.out.println("6. Logout");
    }

    // OVERRIDE of Reportable.generateReport()
    @Override
    public void generateReport() {
        LibraryService.displayAdminBookOverview();
    }

    @Override
    public void showMenu(Scanner scanner) {
        while (true) {
            System.out.println(buildMenuHeader());   // protected method inherited from Account
            displayFeatures();
            int choice = InputHelper.readIntInRange(scanner, "Choose an option: ", 1, 6);

            switch (choice) {
                case 1:
                    generateReport();
                    break;
                case 2:
                    viewUserInfo();
                    break;
                case 3:
                    updateBookRecord(scanner);
                    break;
                case 4:
                    processBookReturn(scanner);
                    break;
                case 5:
                    simulateFines(scanner);
                    break;
                case 6:
                    System.out.println("Logging out of Admin...");
                    return;
            }
        }
    }

    // ---------- Core methods ----------
    public void viewUserInfo() {
        System.out.println("\n=== REGISTERED USERS (Date: " + LibraryService.getSystemDate() + ") ===");
        List<User> users = LibraryService.getUserList();
        if (users.isEmpty()) {
            System.out.println("No registered users.");
            return;
        }
        for (User u : users) {
            System.out.printf("User ID: %s | Borrowed: %d | Unpaid Fines: $%.2f%n",
                    u.getUserId(), u.getBorrowedCount(), u.getUnpaidFines());
        }
    }

    public void updateBookRecord(Scanner scanner) {
        System.out.println("\n=== UPDATE BOOK RECORD ===");
        System.out.println("1. Add new book");
        System.out.println("2. Edit existing book");
        System.out.println("3. Cancel");
        int subChoice = InputHelper.readIntInRange(scanner, "Choose an option: ", 1, 3);

        int maxYear = LibraryService.getSystemDate().getYear();

        if (subChoice == 1) {
            String id;
            while (true) {
                System.out.print("Enter new Book ID (e.g., B026, blank to cancel): ");
                id = scanner.nextLine().trim();
                if (id.isEmpty()) {
                    System.out.println("Cancelled.");
                    return;
                }
                if (!InputHelper.isValidId(id)) {
                    System.out.println("Book ID may only contain letters, numbers, - and _ (max 20, no spaces).");
                } else if (LibraryService.findBookById(id) != null) {
                    System.out.println("That Book ID already exists.");
                } else {
                    break;
                }
            }

            String title = InputHelper.readTitle(scanner, "Enter Title: ", false);
            String author = InputHelper.readAuthor(scanner, "Enter Author: ", false);
            int year = InputHelper.readYear(scanner, "Enter Publication Year (yyyy, e.g. 0987 or 2005): ", maxYear, false);
            int copies = InputHelper.readIntInRange(scanner, "Enter Total Copies (1-1000): ", 1, 1000);
            Books.Genre genre = selectGenre(scanner);

            // OBJECT CREATION
            LibraryService.addBook(new Books(id, genre, author, year, title, copies));
            System.out.println("Added new book: " + title + " (" + copies + " copies)");

        } else if (subChoice == 2) {
            System.out.print("Enter Book ID to edit: ");
            Books book = LibraryService.findBookById(scanner.nextLine().trim());
            if (book == null) {
                System.out.println("Book ID not found.");
                return;
            }

            book.displayAdminBookInfo();
            String newTitle = InputHelper.readTitle(scanner, "New Title (blank to keep): ", true);
            if (!newTitle.isEmpty()) book.setTitle(newTitle);

            String newAuthor = InputHelper.readAuthor(scanner, "New Author (blank to keep): ", true);
            if (!newAuthor.isEmpty()) book.setAuthor(newAuthor);

            int newYear = InputHelper.readYear(scanner, "New Publication Year (yyyy, blank to keep): ", maxYear, true);
            if (newYear > 0) book.setPublicationYear(newYear);

            int newCopies = InputHelper.readIntInRange(scanner, "New Total Copies (0 to keep): ", 0, 1000);
            if (newCopies > 0 && !book.setTotalCopies(newCopies)) {
                System.out.println("Cannot set total copies below the currently borrowed count ("
                        + book.getBorrowedCopies() + ").");
            }

            if (InputHelper.readYesNo(scanner, "Change Genre? (y/n): ")) {
                book.setGenre(selectGenre(scanner));
            }

            System.out.println("Book record updated:");
            book.displayAdminBookInfo();
        }
    }

    // Always asks for the date, then applies overdue + damage fines based on that date.
    // Once marked RETURNED the fine is collected and removed automatically.
    public void processBookReturn(Scanner scanner) {
        System.out.println("\n=== PROCESS BOOK RETURN ===");
        List<BorrowEntry> active = LibraryService.getActiveBorrowRecords();
        if (active.isEmpty()) {
            System.out.println("No books are currently borrowed.");
            return;
        }

        for (int i = 0; i < active.size(); i++) {
            System.out.println((i + 1) + ". " + LibraryService.describeEntry(active.get(i)));
        }

        int pick = InputHelper.readIntInRange(scanner,
                "Select record number to mark as RETURNED (0 to cancel): ", 0, active.size());
        if (pick == 0) {
            System.out.println("Cancelled.");
            return;
        }
        BorrowEntry entry = active.get(pick - 1);

        LocalDate returnDate;
        while (true) {
            returnDate = InputHelper.readDate(scanner,
                    "Enter return date (YYYY-MM-DD, blank = " + LibraryService.getSystemDate() + "): ", true);
            if (returnDate == null) returnDate = LibraryService.getSystemDate();
            String err = LibraryService.validateReturn(entry, returnDate);
            if (err == null) break;
            System.out.println(err);
        }

        boolean damaged = InputHelper.readYesNo(scanner, "Is the book damaged? (y/n): ");

        long daysOverdue = LibraryService.getDaysOverdue(entry.getDueDate(), returnDate);
        double overdueFine = LibraryService.calculateOverdueFine(entry.getDueDate(), returnDate);
        double damageFine = damaged ? LibraryService.DAMAGE_FINE : 0.0;

        double collected = LibraryService.processReturn(entry, returnDate, damaged);

        System.out.println("\nBook marked as RETURNED (" + entry.getBookTitle() + " by " + entry.getUserId() + ").");
        System.out.println("Return Date  : " + returnDate);
        System.out.println("Overdue Days : " + daysOverdue);
        System.out.println("Condition    : " + entry.getCondition());
        System.out.printf("Overdue Fine : $%.2f | Damage Fine: $%.2f | Total collected: $%.2f%n",
                overdueFine, damageFine, collected);
        System.out.println("The fine has been cleared from the user's account.");
    }

    // Read-only simulation: shows fines on a chosen date WITHOUT changing the current date.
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
        LibraryService.displayFineSimulation(simDate, null);
    }

    private Books.Genre selectGenre(Scanner scanner) {
        Books.Genre[] genres = Books.Genre.values();
        System.out.println("Select Genre:");
        for (int i = 0; i < genres.length; i++) {
            System.out.println("  " + (i + 1) + ". " + genres[i]);
        }
        int choice = InputHelper.readIntInRange(scanner, "Enter genre number: ", 1, genres.length);
        return genres[choice - 1];
    }

    // GETTER
    public String getAdminId() {
        return adminId;
    }
}