package Shelf;

public class Books {

    public enum Genre {
        FANTASY,
        SCI_FI,
        MYSTERY,
        ROMANCE,
        HORROR
    }

    // ENCAPSULATION: private attributes, accessed only through getters/setters
    private String bookId;
    private Genre genre;
    private String author;
    private int publicationYear;
    private String title;
    private int totalCopies;
    private int availableCopies;

    // CONSTRUCTOR
    public Books(String bookId, Genre genre, String author, int publicationYear, String title, int totalCopies) {
        this.bookId = bookId;
        this.genre = genre;
        this.author = author;
        this.publicationYear = publicationYear;
        this.title = title;
        this.totalCopies = Math.max(0, totalCopies);
        this.availableCopies = this.totalCopies;
    }

    // Years are always shown as 4 digits (yyyy): 1 -> 0001
    public static String formatYear(int year) {
        return String.format("%04d", year);
    }

    public String getFormattedYear() {
        return formatYear(publicationYear);
    }

    public boolean checkAvailability() {
        return availableCopies > 0;
    }

    // Public view (users + guests): shows availability only, NOT borrowed numbers
    public void displayBookInfo() {
        String status = checkAvailability() ? "Available (" + availableCopies + " copies)" : "Out of Stock";
        System.out.printf("[%s] \"%s\" by %s (%04d) | Genre: %s | %s%n",
                bookId, title, author, publicationYear, genre, status);
    }

    // Admin-only view: also shows total and borrowed numbers
    public void displayAdminBookInfo() {
        System.out.printf("[%s] %-40s | %-20s | %04d | %-8s | Total: %d | Available: %d | Borrowed: %d%n",
                bookId, title, author, publicationYear, genre,
                totalCopies, availableCopies, getBorrowedCopies());
    }

    public void markAsBorrowed() {
        if (availableCopies > 0) availableCopies--;
    }

    public void markAsReturned() {
        if (availableCopies < totalCopies) availableCopies++;
    }

    // GETTERS
    public String getBookId() { return bookId; }
    public Genre getGenre() { return genre; }
    public String getAuthor() { return author; }
    public int getPublicationYear() { return publicationYear; }
    public String getTitle() { return title; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public int getBorrowedCopies() { return totalCopies - availableCopies; }

    // SETTERS (with validation)
    public void setGenre(Genre genre) {
        if (genre != null) this.genre = genre;
    }

    public void setAuthor(String author) {
        if (author != null && !author.trim().isEmpty()) this.author = author.trim();
    }

    public void setPublicationYear(int publicationYear) {
        if (publicationYear > 0) this.publicationYear = publicationYear;
    }

    public void setTitle(String title) {
        if (title != null && !title.trim().isEmpty()) this.title = title.trim();
    }

    // Returns false if the new total is lower than the copies currently borrowed
    public boolean setTotalCopies(int newTotalCopies) {
        int borrowed = getBorrowedCopies();
        if (newTotalCopies < borrowed) return false;
        this.totalCopies = newTotalCopies;
        this.availableCopies = newTotalCopies - borrowed;
        return true;
    }
}