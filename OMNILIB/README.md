# 1. Project Title : # OmniLib: An Object-Oriented Book Circulation and Admin System 

**OOP 101 – Object-Oriented Programming** | Team **OmniDevs** | Section **IT-2111**
College of Informatics and Computing Sciences, Batangas State University – The National Engineering University, Alangilan Campus

---

## 2. Project Description

**OmniLib** is a Java system that handles book circulation inside a library. **Users** (students) can register, browse and search the catalog, check whether a book is available, borrow books, and view their own borrowing status and fines. **Admins** (librarians) can view all books together with their availability and borrowed statistics, manage book records, monitor user accounts, process book returns, and apply overdue and damage fines.

The system comes in two versions that share the same classes: a **console version** and a **Swing GUI version**. It is built around the four main OOP principles (encapsulation, inheritance, abstraction, and polymorphism) to show how a real-world library can be modeled in code.

---

## 3. Problem Being Addressed

Libraries are important institutions that provide students with access to books and other learning resources. Many libraries still use manual methods for recording borrowed and returned books. These methods lead to problems such as:

- inaccurate records and misplaced information,
- difficulty in tracking borrowed books and due dates,
- fines that are computed by hand and can be wrong,
- a heavy workload for librarians and inconvenience for students.

OmniLib addresses these problems by automating borrowing, returning, and fine computation, and by keeping all book, user, and transaction records in one system.

---

## 4. Project Objectives

**General Objective**

To develop a Java-based system that will help lend and organize books inside a library.

**Specific Objectives**

1. To create a collection of books with title, author, genre, publication year, and availability status.
2. To allow members to register, search the catalog, and borrow books.
3. To automate borrowing and returning, including due date tracking and automatic fine computation for overdue and damaged items.
4. To provide librarians with tools for managing inventory, member records, and transactions.
5. To give librarians an overview of the library's borrowing activity through book availability and borrowed statistics, and to let users see their own borrowing history.
6. To improve data security and accuracy through login-based access and input validation.

---

## 5. Target Users

| Target User | How They Will Use the System |
|-------------|------------------------------|
| **Students (Users)** | Browse books by genre, title, author, year, or book ID, check if a book is available, borrow books, and check their own status and fines. |
| **Librarians (Admins)** | Oversee user information, handle book records, view borrowed statistics, process returns, and apply fines. |

---

## 6. Main Features

| Feature | Description |
|---------|-------------|
| **Login and Registration** | Separate Admin and User accounts. User IDs must be unique and cannot be the same as an admin ID or an existing user ID. |
| **Availability Check** | Users see whether each book is available. Only admins can see the borrowed numbers. |
| **Catalog Search** | Search by title, author, genre, **year**, or book ID. |
| **Borrowing** | Shows the book details and due date, asks for confirmation, then shows a receipt before returning to the menu. Maximum of **5 borrowed books** per user, and users with unpaid fines cannot borrow. |
| **Book Overview (Admin)** | All books with total, available, and borrowed copies. |
| **Manage Book Records (Admin)** | Add a new book or edit an existing one. The publication year must be 4 digits (yyyy), such as `0987` or `2005`. |
| **Return Processing and Fines** | The admin always enters the return date. The system computes the overdue fine ($2.00/day) and damage fine ($15.00). Once the book is marked as returned, the fine is collected and cleared automatically. |
| **Current Date Setup** | The current date is asked once at startup (outside every menu). The embedded sample users receive fines based on this date. |
| **Date Simulation** | Shows what the fines would be on any chosen date without changing the current date. Admins see all users, users see their own. |
| **My Status (User)** | Shows the user's borrowed books, due dates, and unpaid fines. |
| **Input Validation** | Menu choices, years, dates, IDs, titles, authors, passwords, and y/n answers are all checked and re-asked until valid. |
| **Swing GUI** | Tabbed interface for both Admin and User, with the same features as the console version. |

---

## 7. Technologies Used

| Technology | Purpose |
|------------|---------|
| **Java (JDK 17 or later)** | Main programming language |
| **Java Swing (`javax.swing`)** | Graphical user interface |
| **`java.time` (`LocalDate`)** | Borrow dates, due dates, and fine computation |
| **`java.util` (`ArrayList`, `Scanner`)** | Data handling and console input |
| **VS Code / any Java IDE** | Development |
| **Git and GitHub** | Version control and repository hosting |

---

## 8. Team Members and Roles

**Team Name:** OmniDevs  |  **Section:** IT-2111

| Member | Assigned Tasks |
|--------|----------------|
| Aguilon, Prince Vinzel M. | Programming, communicating with the instructor, integrating Java features with error handling |
| Andales, Maria Micaella V. | Programming, managing the documentation, handling screenshots for proof |
| Bugal, Leih Gabrielle B. | Programming, giving and dissecting tasks to members, monitoring the progress of the program |
| Castillo, J.Mark Uriel M. | Programming, developing the structures of the program, overseeing overall program design |

---

## 9. OOP Concepts Demonstrated

### Encapsulation

```java
private String bookId;
private Genre genre;
private String author;
private int publicationYear;
private String title;
private int totalCopies;
private int availableCopies;

public String getTitle() { return title; }

public void setTitle(String title) {
    if (title != null && !title.trim().isEmpty()) this.title = title.trim();
}

public boolean setTotalCopies(int newTotalCopies) {
    int borrowed = getBorrowedCopies();
    if (newTotalCopies < borrowed) return false;
    this.totalCopies = newTotalCopies;
    this.availableCopies = newTotalCopies - borrowed;
    return true;
}
```
In `Books.java`, all attributes are private and can only be reached through getters and setters. The setters validate the data first (for example, total copies can never be set lower than the number of copies currently borrowed), which keeps the records safe and consistent.

```java
private final String userId;
private final String bookId;
private final LocalDate borrowDate;
private final LocalDate dueDate;
private LocalDate returnDate;
private String status;
```
`BorrowEntry.java` keeps each borrow record private. The user, book, borrow date, and due date are `final`, so they cannot be changed after the record is created. Only the return information can be updated through setters.

```java
private String password;

protected String getPassword() { return password; }

public void setPassword(String newPassword) {
    if (InputHelper.isValidPassword(newPassword)) {
        this.password = newPassword;
    }
}
```
In `Account.java`, the password is private. It is checked through `checkPassword()`, and only subclasses can read it through the `protected` getter. Constructors in every class (`Books`, `BorrowEntry`, `Admin`, `User`) initialize the private attributes.

### Inheritance

```java
public abstract class Account implements Displayable { ... }

public class Admin extends Account implements Reportable { ... }

public class User extends Account implements Reportable { ... }
```
`Admin` and `User` both **extend** the abstract `Account` class. They automatically receive the shared password logic (`checkPassword()`, `setPassword()`) and the `protected` helper `buildMenuHeader()` without rewriting them. Each subclass calls the parent constructor with `super(password)` and then adds its own attribute (`adminId` or `userId`).

### Abstraction

```java
public abstract class Account implements Displayable {
    public abstract String getAccountId();
    public abstract String getRole();

    @Override
    public abstract void displayFeatures();

    public abstract void showMenu(Scanner scanner);
}
```
`Account` is an **abstract class**, so it cannot be created directly. It only declares *what* every account must be able to do and leaves *how* to the subclasses.

```java
public interface Displayable { void displayFeatures(); }

public interface Reportable { void generateReport(); }
```
`Displayable` and `Reportable` are **interfaces** that act as contracts. `Account` implements `Displayable`, while `Admin` and `User` implement `Reportable`, so both must provide `displayFeatures()` and `generateReport()`.

```java
Account loggedInAccount = authenticate(inputId, inputPass);   // reference type = Account
loggedInAccount.showMenu(scanner);                            // reference variable
```
The **reference type** is the abstract `Account`, and `loggedInAccount` is the **reference variable** that can point to either an `Admin` or a `User` object. Objects are created with `new`, for example `new Admin("admin", "admin123")`, `new User(id, pass)`, and `new Books(...)`.

### Polymorphism

```java
// Admin.java
@Override
public void displayFeatures() {
    System.out.println("1. Book overview (all books, availability & borrowed stats)");
    System.out.println("2. View user info");
    ...
}

// User.java
@Override
public void displayFeatures() {
    System.out.println("1. Display all books (availability)");
    System.out.println("2. Search book");
    ...
}
```
**Runtime polymorphism (method overriding):** `Admin` and `User` each override `displayFeatures()`, `showMenu()`, `getRole()`, and `generateReport()`. When `loggedInAccount.showMenu(scanner)` is called, Java runs the version that belongs to the real object, so an Admin sees the admin dashboard and a User sees the user dashboard.

```java
public static void searchBook(Scanner scanner)
public static void searchBook(String keyword)
public static void searchBook(Books.Genre genre)
```
**Compile-time polymorphism (method overloading):** `LibraryService` has three `searchBook()` methods with the same name but different parameters, which allows searching by keyword or by genre.

### Exception Handling

```java
public static LocalDate parseDate(String s) {
    if (s == null) return null;
    try {
        return LocalDate.parse(s.trim());
    } catch (DateTimeParseException e) {
        return null;
    }
}
```
`InputHelper.java` uses a try-catch block and input checks so the program does not crash when a date is typed in the wrong format. The same helper class rejects letters where numbers are expected (`parseDigits()`, `parseYear()`, `readIntInRange()`) and keeps asking until the input is valid.

### Arrays / Data Handling

```java
private static final List<Books> booklist = new ArrayList<>();
private static final List<User> userlist = new ArrayList<>();
private static final List<Admin> adminlist = new ArrayList<>();
private static final List<BorrowEntry> borrowRecord = new ArrayList<>();
```
`ArrayList` collections store the books, users, admins, and borrow records while the program runs. The `Genre` enum (`FANTASY`, `SCI_FI`, `MYSTERY`, `ROMANCE`, `HORROR`) groups the books by category.

### Program Structure

**Main Class**

```
- Asks for the current date ONCE (outside every menu loop)
- Shows the main menu: Login, Register, Display Books, Search, Exit
- Calls LibraryService.loginUser(), which opens the Admin or User menu
```

**LibraryGUI Class (GUI package)**

```
ROLE: Swing version of the program.

- Asks for the current date in a dialog before the window opens
- Login / Register screen
- Admin tabs: Book Overview, Users, Add/Edit Books, Process Return, Date Simulation
- User tabs: Books (search + borrow), My Status, Date Simulation

RELATIONSHIPS:
- Uses Account (reference type) to hold the logged-in Admin or User
- Reuses LibraryService, Books, and BorrowEntry from the console version
```

**LibraryService Class** *(replaces the proposed `Library_System` class)*

```
ROLE: Core controller and data holder of the whole system.

DATA:
- lists of books, users, admins, and borrow records
- the current (system) date
- rules: 7 borrow days, $2.00 per overdue day, $15.00 damage fine, max 5 borrowed books

RESPONSIBILITIES:
• authenticate() / loginUser()
• validateNewUserId() / registerUser()
• validateBorrow() / borrow()
• validateReturn() / processReturn()
• getCurrentFine() / getUnpaidFines()
• displayFineSimulation()
• findBooks() and the overloaded searchBook() methods
• findBookById() / findUserById()
```

**Account Class (abstract)**

```
ROLE: Parent class of Admin and User.
DATA: private password
RESPONSIBILITIES: checkPassword(), setPassword(), buildMenuHeader() (protected)
                  and the abstract getAccountId(), getRole(), displayFeatures(), showMenu()
RELATIONSHIP: Implements Displayable; parent of Admin and User
```

**Admin Class**

```
ROLE: Library staff account.
DATA: adminId
RESPONSIBILITIES:
• Book overview (all books, availability, borrowed stats)
• viewUserInfo()
• updateBookRecord()   (add / edit a book)
• processBookReturn()  (asks the date, applies fines, clears them on return)
• simulateFines()
RELATIONSHIP: Extends Account, implements Reportable
```

**User Class**

```
ROLE: Library member account.
DATA: userId
RESPONSIBILITIES:
• searchBook()
• borrowBook()       (confirmation, max 5 books, blocked by unpaid fines)
• generateReport()   (my status: borrowed books and fines)
• simulateFines()
• registerUser()     (static)
RELATIONSHIP: Extends Account, implements Reportable
```

**Books Class**

```
ROLE: Represents a single book.
DATA: bookId, title, author, publicationYear (yyyy), genre, totalCopies, availableCopies
RESPONSIBILITIES:
• checkAvailability()
• displayBookInfo()        (public view, no borrowed numbers)
• displayAdminBookInfo()   (admin view, with borrowed numbers)
• markAsBorrowed() / markAsReturned()
```

**BorrowEntry Class**

```
ROLE: Represents one borrow record.
DATA: userId, bookId, bookTitle, borrowDate, dueDate, returnDate,
      status (BORROWED / RETURNED), condition (GOOD / DAMAGED), fineCharged
```

**InputHelper Class**

```
ROLE: Input validation shared by the console and the GUI.
RESPONSIBILITIES:
• Keeps asking until the input is valid (digits only, yyyy years, YYYY-MM-DD dates, y/n)
• Validates IDs, titles, authors, and passwords
```

**Displayable / Reportable Interfaces**

```
ROLE: Contracts followed by Account, Admin, and User.
METHODS: displayFeatures(), generateReport()
```

---

## 10. Instructions for Running the Program

**PREREQUISITES**

1. Make sure the Java JDK 17 or later is installed. Open your terminal and check the installation:
   ```
   java -version
   javac -version
   ```
   - If you see an error like "java is not recognized", Java is not installed or not added to your system's PATH. Download the JDK from https://www.oracle.com/java/technologies/downloads/
2. Go to the GitHub repository.
3. Click the green **Code** button and **Download ZIP**.
4. Extract the ZIP file to a folder (e.g., `C:\Users\<YourName>\OmniLib`).

**COMPILE THE PROGRAM**

5. Open VS Code (or a terminal) inside the project folder. It should look like this:
   ```
   OMNILIB/
   ├── Main.java
   ├── Accounts/   (Account, Admin, User)
   ├── GUI/        (LibraryGUI)
   ├── Service/    (LibraryService)
   ├── Shelf/      (Books, BorrowEntry)
   └── Utility/    (InputHelper, Displayable, Reportable)
   ```
6. Compile everything:
   ```
   javac -d out Utility/*.java Shelf/*.java Accounts/*.java Service/*.java GUI/*.java Main.java
   ```
7. Run the version you want:
   - **Console version:** `java -cp out Main`
   - **GUI version:** `java -cp out GUI.LibraryGUI`

> The GUI uses Swing, so it must run on a computer with a display. Online compilers such as OneCompiler can only run the console version.

**DEFAULT ACCOUNTS**

| Role  | ID    | Password |
|-------|-------|----------|
| Admin | admin | admin123 |
| User  | U001  | user123  |
| User  | U002  | user123  |
| User  | U003  | user123  |

U001, U002, and U003 already have borrowed books, so they will receive fines depending on the date you enter at the start.

**TO NAVIGATE THE PROGRAM**

1. **Set the Current Date**
   - Asked once when the program starts, in the format `YYYY-MM-DD` (it must be `2026-11-18` or later).
   - Fines are computed based on this date.

2. **Main Menu**
   - Login, Register New User, Display All Books, Search Books, Exit.

3. **Admin Menu**
   - 1. Book overview (all books, availability, and borrowed statistics)
   - 2. View user info (borrowed count and unpaid fines)
   - 3. Update book record (add or edit a book; the year must be 4 digits)
   - 4. Process book return (always asks for the return date, applies the fines, then clears them)
   - 5. Simulate a date (see everyone's fines on a chosen date)
   - 6. Logout

4. **User Menu**
   - 1. Display all books (availability only)
   - 2. Search book (title, author, genre, year, or book ID)
   - 3. Borrow book (confirmation, then a receipt before going back to the menu)
   - 4. View my status (borrowed books and unpaid fines)
   - 5. Simulate a date (see my fines on a chosen date)
   - 6. Logout

5. **Library Rules**
   - Borrowing period: 7 days
   - Overdue fine: $2.00 per day
   - Damage fine: $15.00
   - Maximum of 5 borrowed books per user
   - Users with unpaid fines cannot borrow until the book is returned and the fine is cleared by an Admin

---

## 11. Sample Screenshots

1. **Set Current Date**
   Date prompt shown once at the start.

   ![Set Current Date](screenshot/Set%20Current%20Date.png)

2. **Login Screen**
   Login and registration for Admin and Users.

   ![Login Screen](screenshot/Login%20Screen.png)

3. **Admin Book Overview**
   All books with total, available, and borrowed copies.

   ![Admin Book Overview](screenshot/Admin%20Book%20Overview.png)

4. **User Book List**
   Books with availability only (no borrowed numbers).

   ![User Book List](screenshot/User%20Book%20List.png)

5. **Borrow Confirmation**
   Confirmation prompt and receipt after borrowing.

   ![Borrow Confirmation](screenshot/Borrow%20Confirmation.png)

6. **Borrow Limit Reached**
   Message shown when a user already holds 5 books.

   ![Borrow Limit Reached](screenshot/Borrow%20Limit%20Reached.png)

7. **My Status with Fines**
   The user's borrowed books and unpaid fines.

   ![My Status with Fines](screenshot/My%20Status%20with%20Fines.png)

8. **Process Return**
   The admin enters the return date; fines are applied and then cleared.

   ![Process Return](screenshot/Process%20Return.png)

9. **Date Simulation**
   Fines shown for a chosen date without changing the current date.

   ![Date Simulation](screenshot/Date%20Simulation.png)

10. **Search by Year**
    Search results when a year such as `1998` is entered.

    ![Search by Year](screenshot/Search%20by%20Year.png)

---

## 12. Known Limitations

- **No saved data:** books, users, and borrow records are stored only in memory (`ArrayList`), so new data is lost when the program closes.
- **No SMS or email notifications:** overdue information is only visible inside the program.
- **No online payment:** the system computes fines, but payment is assumed to be collected at the desk by the admin.
- **Single location:** the system runs on one computer and has no network or multi-branch support.
- **No renewals or advanced reports:** book renewal, overdue lists, and most-borrowed-title reports are not included yet.
- **No due-date reminders before the deadline:** the due date and the overdue status are shown in the user's status, but no advance reminder is displayed.
- **Plain-text passwords:** passwords are not encrypted, since there is no database.
- **Date range:** the current date entered at startup cannot be earlier than 2026-11-18, the date of the embedded sample borrows.
- **Console and basic GUI only:** the interface is limited to the console menus and a simple Swing window.
- **One Book at a Time:** cannot select multiple books at a time.

---

## 13. Future Improvements

- Save and load records using files or a database so data is not lost when the program closes.
- Add book renewal and reports such as overdue lists and most-borrowed titles.
- Show due-date reminders before a book becomes overdue.
- Add password changing, account recovery, and password encryption.
- Add support for digital materials and book cover images.
- Add email or SMS notifications and online fine payment.
- Add a reservation queue for out-of-stock books.
- Expand the GUI with a dashboard and charts for admins.

---

## 14. Project Contributors

**Team OmniDevs – IT-2111, OOP 101 (1st Semester, AY 2026–2027)**

| No. | SR-Code | Name | GitHub Username |
|-----|---------|------|-----------------|
| 1 | 25-04721 | Aguilon, Prince Vinzel M. | [Vinzel721](https://github.com/Vinzel721) |
| 2 | 25-01473 | Andales, Maria Micaella V. | [ycaxria](https://github.com/ycaxria) |
| 3 | 25-08837 | Bugal, Leih Gabrielle B. | [Gabie19](https://github.com/Gabie19) |
| 4 | 25-03148 | Castillo, J.Mark Uriel M. | [JMUriel-v1](https://github.com/JMUriel-v1) |

**Repository Name:** OMNILIB

**Link to Repository:** https://github.com/JMUriel-v1/OMNILIB 

Special thanks to **Valdez, Dominic Miko** for guiding the team through the OOP concepts needed to complete this project.
