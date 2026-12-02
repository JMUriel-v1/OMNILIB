package Service;

import Accounts.Account;
import Accounts.Admin;
import Accounts.User;
import Shelf.Books;
import Shelf.BorrowEntry;
import Utility.InputHelper;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class LibraryService {

    // ---------- Rules ----------
    public static final int BORROW_DAYS = 7;
    public static final double DAILY_OVERDUE_FINE = 2.00;
    public static final double DAMAGE_FINE = 15.00;
    public static final int MAX_BORROWED = 5;   // max books a user can hold at the same time

    // The embedded sample borrowers were created on these dates, so the date
    // entered at startup must not be earlier than the latest one.
    private static final LocalDate MIN_DATE = LocalDate.of(2026, 11, 18);

    // "Current date" of the system. It is asked ONCE at startup (not inside any menu loop).
    private static LocalDate systemDate = LocalDate.of(2026, 11, 20);

    // ---------- Encapsulated collections ----------
    private static final List<Books> booklist = new ArrayList<>();
    private static final List<User> userlist = new ArrayList<>();
    private static final List<Admin> adminlist = new ArrayList<>();
    private static final List<BorrowEntry> borrowRecord = new ArrayList<>();

    static {
        // OBJECT CREATION: Admin object
        adminlist.add(new Admin("admin", "admin123"));

        // Fantasy
        booklist.add(new Books("B001", Books.Genre.FANTASY, "J.K. Rowling", 1998, "Harry Potter and the Chamber of Secrets", 5));
        booklist.add(new Books("B002", Books.Genre.FANTASY, "J.R.R. Tolkien", 1937, "The Hobbit", 4));
        booklist.add(new Books("B003", Books.Genre.FANTASY, "Patrick Rothfuss", 2007, "The Name of the Wind", 3));
        booklist.add(new Books("B004", Books.Genre.FANTASY, "George R.R. Martin", 1996, "A Game of Thrones", 4));
        booklist.add(new Books("B005", Books.Genre.FANTASY, "Brandon Sanderson", 2010, "The Way of Kings", 3));
        // Sci-Fi
        booklist.add(new Books("B006", Books.Genre.SCI_FI, "Frank Herbert", 1965, "Dune", 5));
        booklist.add(new Books("B007", Books.Genre.SCI_FI, "Orson Scott Card", 1985, "Ender's Game", 3));
        booklist.add(new Books("B008", Books.Genre.SCI_FI, "Andy Weir", 2011, "The Martian", 4));
        booklist.add(new Books("B009", Books.Genre.SCI_FI, "Andy Weir", 2021, "Project Hail Mary", 4));
        booklist.add(new Books("B010", Books.Genre.SCI_FI, "Isaac Asimov", 1951, "Foundation", 3));
        // Mystery
        booklist.add(new Books("B011", Books.Genre.MYSTERY, "Gillian Flynn", 2012, "Gone Girl", 3));
        booklist.add(new Books("B012", Books.Genre.MYSTERY, "Stieg Larsson", 2005, "The Girl with the Dragon Tattoo", 2));
        booklist.add(new Books("B013", Books.Genre.MYSTERY, "Agatha Christie", 1939, "And Then There Were None", 4));
        booklist.add(new Books("B014", Books.Genre.MYSTERY, "Dan Brown", 2003, "The Da Vinci Code", 5));
        booklist.add(new Books("B015", Books.Genre.MYSTERY, "Alex Michaelides", 2019, "The Silent Patient", 3));
        // Romance
        booklist.add(new Books("B016", Books.Genre.ROMANCE, "Jane Austen", 1813, "Pride and Prejudice", 4));
        booklist.add(new Books("B017", Books.Genre.ROMANCE, "Nicholas Sparks", 1996, "The Notebook", 3));
        booklist.add(new Books("B018", Books.Genre.ROMANCE, "Jojo Moyes", 2012, "Me Before You", 2));
        booklist.add(new Books("B019", Books.Genre.ROMANCE, "Emily Henry", 2020, "Beach Read", 3));
        booklist.add(new Books("B020", Books.Genre.ROMANCE, "Ali Hazelwood", 2021, "The Love Hypothesis", 3));
        // Horror
        booklist.add(new Books("B021", Books.Genre.HORROR, "Stephen King", 1977, "The Shining", 4));
        booklist.add(new Books("B022", Books.Genre.HORROR, "Stephen King", 1986, "It", 3));
        booklist.add(new Books("B023", Books.Genre.HORROR, "Bram Stoker", 1897, "Dracula", 4));
        booklist.add(new Books("B024", Books.Genre.HORROR, "Mary Shelley", 1818, "Frankenstein", 4));
        booklist.add(new Books("B025", Books.Genre.HORROR, "William Peter Blatty", 1971, "The Exorcist", 2));

        // Embedded sample users (these get fines depending on the date entered at startup)
        userlist.add(new User("U001", "user123"));
        userlist.add(new User("U002", "user123"));
        userlist.add(new User("U003", "user123"));

        seedBorrow("U001", "B001", LocalDate.of(2026, 11, 1));   // due 11-08
        seedBorrow("U002", "B006", LocalDate.of(2026, 11, 10));  // due 11-17
        seedBorrow("U002", "B013", LocalDate.of(2026, 11, 12));  // due 11-19
        seedBorrow("U003", "B016", LocalDate.of(2026, 11, 18));  // due 11-25
    }

    private static void seedBorrow(String userId, String bookId, LocalDate borrowDate) {
        Books b = findBookById(bookId);
        b.markAsBorrowed();
        borrowRecord.add(new BorrowEntry(userId, b.getBookId(), b.getTitle(),
                borrowDate, borrowDate.plusDays(BORROW_DAYS)));
    }

    // ---------- System date ----------
    public static LocalDate getSystemDate() { return systemDate; }
    public static LocalDate getMinimumDate() { return MIN_DATE; }

    public static boolean setSystemDate(LocalDate date) {
        if (date == null || date.isBefore(MIN_DATE)) return false;
        systemDate = date;
        return true;
    }

    // ---------- Accessors ----------
    public static List<Books> getBookList() { return Collections.unmodifiableList(booklist); }
    public static List<User> getUserList() { return Collections.unmodifiableList(userlist); }
    public static List<BorrowEntry> getBorrowRecord() { return Collections.unmodifiableList(borrowRecord); }

    public static List<BorrowEntry> getActiveBorrowRecords() {
        List<BorrowEntry> active = new ArrayList<>();
        for (BorrowEntry e : borrowRecord) {
            if (!e.isReturned()) active.add(e);
        }
        return active;
    }

    public static void addBook(Books book) {
        if (book != null) booklist.add(book);
    }

    public static void addUser(User newUser) {
        if (newUser != null) userlist.add(newUser);
    }

    public static Books findBookById(String bookId) {
        for (Books b : booklist) {
            if (b.getBookId().equalsIgnoreCase(bookId)) return b;
        }
        return null;
    }

    public static User findUserById(String userId) {
        for (User u : userlist) {
            if (u.getUserId().equalsIgnoreCase(userId)) return u;
        }
        return null;
    }

    public static boolean isAdminId(String id) {
        for (Admin a : adminlist) {
            if (a.getAdminId().equalsIgnoreCase(id)) return true;
        }
        return false;
    }

    // ---------- Registration / login ----------
    // Returns an error message, or null when the ID is allowed.
    public static String validateNewUserId(String id) {
        if (id == null || id.trim().isEmpty()) return "User ID cannot be empty.";
        id = id.trim();
        if (!InputHelper.isValidId(id)) return "User ID may only contain letters, numbers, - and _ (max 20, no spaces).";
        if (isAdminId(id)) return "That ID belongs to an admin account and cannot be used.";
        if (findUserById(id) != null) return "That User ID already exists. Choose a different one.";
        return null;
    }

    // Returns an error message, or null when registration succeeded.
    public static String registerUser(String id, String password) {
        String err = validateNewUserId(id);
        if (err != null) return err;
        if (!InputHelper.isValidPassword(password)) return "Password must be 4-30 characters with no spaces.";
        addUser(new User(id.trim(), password));   // OBJECT CREATION: User object
        return null;
    }

    // Returns the matching Admin or User (as an Account reference), or null.
    public static Account authenticate(String id, String password) {
        if (id == null || password == null) return null;
        id = id.trim();
        for (Admin a : adminlist) {
            if (a.getAdminId().equalsIgnoreCase(id) && a.checkPassword(password)) return a;
        }
        for (User u : userlist) {
            if (u.getUserId().equalsIgnoreCase(id) && u.checkPassword(password)) return u;
        }
        return null;
    }

    // Console login. RUNTIME POLYMORPHISM: the Account reference holds an Admin or a User,
    // and showMenu() runs the version belonging to the real object.
    public static void loginUser(Scanner scanner) {
        System.out.println("\n=== LOGIN (Date: " + systemDate + ") ===");
        System.out.print("Enter User ID or Admin ID: ");
        String inputId = scanner.nextLine().trim();
        System.out.print("Enter Password: ");
        String inputPass = scanner.nextLine().trim();

        Account loggedInAccount = authenticate(inputId, inputPass);   // reference type = Account

        if (loggedInAccount != null) {
            System.out.println("Login successful! Role: " + loggedInAccount.getRole());
            loggedInAccount.showMenu(scanner);
        } else {
            System.out.println("Invalid ID or password.");
        }
    }

    // ---------- Fines ----------
    public static long getDaysOverdue(LocalDate dueDate, LocalDate checkDate) {
        if (checkDate != null && dueDate != null && checkDate.isAfter(dueDate)) {
            return ChronoUnit.DAYS.between(dueDate, checkDate);
        }
        return 0;
    }

    public static double calculateOverdueFine(LocalDate dueDate, LocalDate checkDate) {
        return getDaysOverdue(dueDate, checkDate) * DAILY_OVERDUE_FINE;
    }

    public static double calculateTotalFine(LocalDate dueDate, LocalDate checkDate, boolean damaged) {
        return calculateOverdueFine(dueDate, checkDate) + (damaged ? DAMAGE_FINE : 0.0);
    }

    // Fine currently owed on one record, based on the system date.
    // Returned books owe nothing: the fine disappears once the return is processed.
    public static double getCurrentFine(BorrowEntry entry) {
        if (entry.isReturned()) return 0.0;
        return calculateOverdueFine(entry.getDueDate(), systemDate);
    }

    public static double getUnpaidFines(String userId) {
        double total = 0.0;
        for (BorrowEntry e : borrowRecord) {
            if (e.getUserId().equalsIgnoreCase(userId)) total += getCurrentFine(e);
        }
        return total;
    }

    public static int getBorrowedCount(String userId) {
        int count = 0;
        for (BorrowEntry e : borrowRecord) {
            if (e.getUserId().equalsIgnoreCase(userId) && !e.isReturned()) count++;
        }
        return count;
    }


    // ---------- Fine simulation (does NOT change the system date) ----------
    // Fine a record WOULD have on a chosen date, assuming the book is still unreturned.
    public static double getFineOn(BorrowEntry entry, LocalDate date) {
        if (entry.isReturned() || date == null || date.isBefore(entry.getBorrowDate())) return 0.0;
        return calculateOverdueFine(entry.getDueDate(), date);
    }

    public static double getUnpaidFinesOn(String userId, LocalDate date) {
        double total = 0.0;
        for (BorrowEntry e : borrowRecord) {
            if (e.getUserId().equalsIgnoreCase(userId)) total += getFineOn(e, date);
        }
        return total;
    }

    // Returns an error message, or null when the simulation date is allowed.
    public static String validateSimulationDate(LocalDate date) {
        if (date == null) return "Invalid date. Use YYYY-MM-DD.";
        if (date.isBefore(MIN_DATE)) return "Simulation date must be " + MIN_DATE + " or later.";
        return null;
    }

    // userId = null shows every user (admin); otherwise only that user's records.
    public static void displayFineSimulation(LocalDate date, String userId) {
        System.out.println("\n=== FINE SIMULATION FOR " + date + " (today is still " + systemDate + ") ===");
        System.out.println("Assumes every borrowed book is still unreturned on that date.");
        boolean any = false;
        double grandTotal = 0.0;
        for (BorrowEntry e : borrowRecord) {
            if (e.isReturned()) continue;
            if (userId != null && !e.getUserId().equalsIgnoreCase(userId)) continue;
            if (e.getBorrowDate().isAfter(date)) continue;
            any = true;
            long late = getDaysOverdue(e.getDueDate(), date);
            double fine = getFineOn(e, date);
            grandTotal += fine;
            System.out.printf("User: %s | %s (%s) | Due: %s | %s | Fine: $%.2f%n",
                    e.getUserId(), e.getBookTitle(), e.getBookId(), e.getDueDate(),
                    late > 0 ? "OVERDUE " + late + " day(s)" : "ON TIME", fine);
        }
        if (!any) {
            System.out.println("No borrowed books on that date.");
            return;
        }
        System.out.printf("TOTAL FINES ON %s: $%.2f%n", date, grandTotal);
        if (userId == null) {
            System.out.println("--- Per user ---");
            for (User u : userlist) {
                double f = getUnpaidFinesOn(u.getUserId(), date);
                if (f > 0) System.out.printf("%s : $%.2f%n", u.getUserId(), f);
            }
        }
    }

    // ---------- Borrowing ----------
    // Returns an error message, or null when the user may borrow this book.
    public static String validateBorrow(String userId, String bookId) {
        double fines = getUnpaidFines(userId);
        if (fines > 0) {
            return String.format("You cannot borrow while you have unpaid fines ($%.2f). Please settle them with an Admin.", fines);
        }
        if (getBorrowedCount(userId) >= MAX_BORROWED) {
            return "Borrow limit reached: you can only borrow up to " + MAX_BORROWED
                    + " books at a time. Return a book first.";
        }
        Books book = findBookById(bookId == null ? "" : bookId.trim());
        if (book == null) return "Book ID not found.";
        for (BorrowEntry e : borrowRecord) {
            if (e.getUserId().equalsIgnoreCase(userId) && !e.isReturned()
                    && e.getBookId().equalsIgnoreCase(book.getBookId())) {
                return "You are already borrowing \"" + book.getTitle() + "\".";
            }
        }
        if (!book.checkAvailability()) {
            return "Sorry, all copies of \"" + book.getTitle() + "\" are currently borrowed.";
        }
        return null;
    }

    // Returns the new record, or null if the borrow is not allowed.
    public static BorrowEntry borrow(String userId, String bookId) {
        if (validateBorrow(userId, bookId) != null) return null;
        Books book = findBookById(bookId.trim());
        book.markAsBorrowed();
        BorrowEntry entry = new BorrowEntry(userId, book.getBookId(), book.getTitle(),
                systemDate, systemDate.plusDays(BORROW_DAYS));
        borrowRecord.add(entry);
        return entry;
    }

    // ---------- Returning ----------
    // Returns an error message, or null when the return date is acceptable.
    public static String validateReturn(BorrowEntry entry, LocalDate returnDate) {
        if (entry.isReturned()) return "This record is already marked as RETURNED.";
        if (returnDate == null) return "Invalid date. Use YYYY-MM-DD.";
        if (returnDate.isBefore(entry.getBorrowDate()))
            return "Return date cannot be earlier than the borrow date (" + entry.getBorrowDate() + ").";
        if (returnDate.isAfter(systemDate))
            return "Return date cannot be later than the current date (" + systemDate + ").";
        return null;
    }

    // Marks the record RETURNED. The fine (overdue up to returnDate + damage) is
    // collected and cleared automatically; it no longer counts as unpaid.
    // Returns the amount collected.
    public static double processReturn(BorrowEntry entry, LocalDate returnDate, boolean damaged) {
        double fine = calculateTotalFine(entry.getDueDate(), returnDate, damaged);
        entry.setStatus("RETURNED");
        entry.setReturnDate(returnDate);
        entry.setCondition(damaged ? "DAMAGED" : "GOOD");
        entry.setFineCharged(fine);

        Books book = findBookById(entry.getBookId());
        if (book != null) book.markAsReturned();
        return fine;
    }

    // ---------- Display (console) ----------
    public static String describeEntry(BorrowEntry e) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("[%s] User: %s | %s (%s) | Borrowed: %s | Due: %s",
                e.getStatus(), e.getUserId(), e.getBookTitle(), e.getBookId(), e.getBorrowDate(), e.getDueDate()));
        if (e.isReturned()) {
            sb.append(String.format(" | Returned: %s | Condition: %s | Fine collected: $%.2f",
                    e.getReturnDate(), e.getCondition(), e.getFineCharged()));
        } else {
            long late = getDaysOverdue(e.getDueDate(), systemDate);
            if (late > 0) {
                sb.append(String.format(" | OVERDUE %d day(s) | Fine: $%.2f", late, getCurrentFine(e)));
            }
        }
        return sb.toString();
    }

    // Public view (users and guests): availability only
    public static void displayBooks() {
        for (Books.Genre g : Books.Genre.values()) {
            System.out.println("\n=== " + g + " ===");
            for (Books b : booklist) {
                if (b.getGenre() == g) {
                    System.out.print("  ");
                    b.displayBookInfo();
                }
            }
        }
    }

    // Admin-only: all books + availability + borrowed statistics
    public static void displayAdminBookOverview() {
        int totalCopies = 0, totalAvailable = 0, totalBorrowed = 0;
        for (Books b : booklist) {
            totalCopies += b.getTotalCopies();
            totalAvailable += b.getAvailableCopies();
            totalBorrowed += b.getBorrowedCopies();
        }
        System.out.println("\n=== BOOK OVERVIEW: ALL BOOKS, AVAILABILITY & BORROWED STATS (Date: " + systemDate + ") ===");
        System.out.println("Total Titles: " + booklist.size() + " | Total Copies: " + totalCopies
                + " | Available: " + totalAvailable + " | Borrowed: " + totalBorrowed);
        System.out.println("-------------------------------------------------------------------------------------------------");
        for (Books.Genre g : Books.Genre.values()) {
            System.out.println("--- " + g + " ---");
            for (Books b : booklist) {
                if (b.getGenre() == g) b.displayAdminBookInfo();
            }
        }
    }

    // ---------- Search ----------
    public static List<Books> findBooks(String keyword) {
        String q = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Books> results = new ArrayList<>();
        for (Books b : booklist) {
            if (q.isEmpty()
                    || b.getTitle().toLowerCase().contains(q)
                    || b.getAuthor().toLowerCase().contains(q)
                    || b.getBookId().toLowerCase().contains(q)
                    || b.getFormattedYear().contains(q)
                    || String.valueOf(b.getPublicationYear()).equals(q)
                    || b.getGenre().name().toLowerCase().contains(q)) {
                results.add(b);
            }
        }
        return results;
    }

    // COMPILE-TIME POLYMORPHISM: overloaded searchBook methods
    public static void searchBook(Scanner scanner) {
        System.out.print("Enter keyword (Title, Author, Genre, Year, or Book ID): ");
        searchBook(scanner.nextLine().trim());
    }

    public static void searchBook(String keyword) {
        System.out.println("\n=== SEARCH RESULTS FOR \"" + keyword + "\" ===");
        List<Books> results = findBooks(keyword);
        if (results.isEmpty()) {
            System.out.println("No books matched \"" + keyword + "\".");
            return;
        }
        for (Books b : results) b.displayBookInfo();
    }

    public static void searchBook(Books.Genre genre) {
        System.out.println("\n=== BOOKS IN " + genre + " ===");
        for (Books b : booklist) {
            if (b.getGenre() == genre) b.displayBookInfo();
        }
    }
}