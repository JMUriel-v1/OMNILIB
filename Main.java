import Accounts.User;
import Service.LibraryService;
import Utility.InputHelper;
import java.time.LocalDate;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Ask for the current date ONCE, outside every menu loop.
        // The sample users embedded in the code get fines depending on this date.
        System.out.println("=== SET CURRENT DATE ===");
        System.out.println("Sample borrowers: U001, U002, U003 (password: user123)");
        while (true) {
            LocalDate date = InputHelper.readDate(scanner,
                    "Enter current date (YYYY-MM-DD, not earlier than "
                            + LibraryService.getMinimumDate() + "): ", false);
            if (LibraryService.setSystemDate(date)) break;
            System.out.println("Date must be " + LibraryService.getMinimumDate() + " or later.");
        }
        System.out.println("Current date set to " + LibraryService.getSystemDate());

        while (true) {
            System.out.println("\n=== LIBRARY MANAGEMENT SYSTEM (Date: " + LibraryService.getSystemDate() + ") ===");
            System.out.println("1. Login (User / Admin)");
            System.out.println("2. Register New User");
            System.out.println("3. Display All Books");
            System.out.println("4. Search Books");
            System.out.println("5. Exit");

            int choice = InputHelper.readIntInRange(scanner, "Choose an option: ", 1, 5);

            switch (choice) {
                case 1:
                    LibraryService.loginUser(scanner);
                    break;
                case 2:
                    User.registerUser(scanner);
                    break;
                case 3:
                    LibraryService.displayBooks();
                    break;
                case 4:
                    LibraryService.searchBook(scanner);
                    break;
                case 5:
                    System.out.println("Exiting Library System...");
                    scanner.close();
                    return;
            }
        }
    }
}
