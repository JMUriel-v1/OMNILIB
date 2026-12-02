package Shelf;

import java.time.LocalDate;

public class BorrowEntry {

    // ENCAPSULATION
    private final String userId;
    private final String bookId;
    private final String bookTitle;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private String status;        // BORROWED or RETURNED
    private String condition;     // PENDING, GOOD or DAMAGED
    private double fineCharged;   // fine that was collected when the book was returned

    // CONSTRUCTOR
    public BorrowEntry(String userId, String bookId, String bookTitle, LocalDate borrowDate, LocalDate dueDate) {
        this.userId = userId;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = null;
        this.status = "BORROWED";
        this.condition = "PENDING";
        this.fineCharged = 0.0;
    }

    // GETTERS
    public String getUserId() { return userId; }
    public String getBookId() { return bookId; }
    public String getBookTitle() { return bookTitle; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public String getStatus() { return status; }
    public String getCondition() { return condition; }
    public double getFineCharged() { return fineCharged; }
    public boolean isReturned() { return "RETURNED".equals(status); }

    // SETTERS
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public void setStatus(String status) { this.status = status; }
    public void setCondition(String condition) { this.condition = condition; }
    public void setFineCharged(double fineCharged) { this.fineCharged = Math.max(0.0, fineCharged); }
}
