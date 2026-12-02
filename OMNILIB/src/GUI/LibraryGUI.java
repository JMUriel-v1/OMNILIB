package GUI;

import Accounts.Account;
import Accounts.Admin;
import Accounts.User;
import Service.LibraryService;
import Shelf.Books;
import Shelf.BorrowEntry;
import Utility.InputHelper;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

// GUI for OMNILIB. It reuses the same classes as the console version
// (Account / Admin / User / LibraryService / Books / BorrowEntry).
public class LibraryGUI extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    // REFERENCE TYPE = Account (abstract). The reference variable can hold an Admin or a User object.
    private Account currentAccount;

    // Each tab registers a refresh action here so the tables stay up to date
    private final List<Runnable> refreshers = new ArrayList<>();

    public LibraryGUI() {
        super("OMNILIB - Library Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 640);
        setLocationRelativeTo(null);
        add(root);
        showLogin();
    }

    // ================= Screens =================
    private void showLogin() {
        currentAccount = null;
        refreshers.clear();
        root.removeAll();
        root.add(buildLoginPanel(), "login");
        cards.show(root, "login");
        root.revalidate();
        root.repaint();
    }

    private void showMain(Account account) {
        currentAccount = account;
        refreshers.clear();
        root.removeAll();
        JPanel panel;
        if (account instanceof Admin) {
            panel = buildAdminPanel((Admin) account);
        } else {
            panel = buildUserPanel((User) account);
        }
        root.add(panel, "main");
        cards.show(root, "main");
        root.revalidate();
        root.repaint();
    }

    private void refreshAll() {
        for (Runnable r : refreshers) r.run();
    }

    // ================= Login / Register =================
    private JPanel buildLoginPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.gridx = 0;
        c.gridwidth = 2;

        JLabel title = new JLabel("OMNILIB Library System", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        c.gridy = 0;
        p.add(title, c);

        JLabel date = new JLabel("Current date: " + LibraryService.getSystemDate(), SwingConstants.CENTER);
        c.gridy = 1;
        p.add(date, c);

        JTextField idField = new JTextField(16);
        JPasswordField passField = new JPasswordField(16);

        c.gridwidth = 1;
        c.gridy = 2; c.gridx = 0; p.add(new JLabel("User ID / Admin ID:"), c);
        c.gridx = 1; p.add(idField, c);
        c.gridy = 3; c.gridx = 0; p.add(new JLabel("Password:"), c);
        c.gridx = 1; p.add(passField, c);

        JButton login = new JButton("Login");
        JButton register = new JButton("Register New User");
        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(login);
        buttons.add(register);
        c.gridy = 4; c.gridx = 0; c.gridwidth = 2;
        p.add(buttons, c);

        JLabel hint = new JLabel("Sample users: U001, U002, U003 (password: user123)", SwingConstants.CENTER);
        hint.setForeground(Color.GRAY);
        c.gridy = 5;
        p.add(hint, c);

        Runnable doLogin = () -> {
            Account account = LibraryService.authenticate(idField.getText(), new String(passField.getPassword()));
            if (account == null) {
                warn("Invalid ID or password.");
                return;
            }
            showMain(account);
        };
        login.addActionListener(e -> doLogin.run());
        passField.addActionListener(e -> doLogin.run());
        register.addActionListener(e -> showRegisterDialog());

        return p;
    }

    private void showRegisterDialog() {
        JTextField idField = new JTextField(14);
        JPasswordField passField = new JPasswordField(14);
        JPasswordField confirmField = new JPasswordField(14);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.gridx = 0; c.gridy = 0; form.add(new JLabel("New User ID:"), c);
        c.gridx = 1; form.add(idField, c);
        c.gridx = 0; c.gridy = 1; form.add(new JLabel("Password:"), c);
        c.gridx = 1; form.add(passField, c);
        c.gridx = 0; c.gridy = 2; form.add(new JLabel("Confirm Password:"), c);
        c.gridx = 1; form.add(confirmField, c);

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form, "Register New User",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;

            String pass = new String(passField.getPassword());
            if (!pass.equals(new String(confirmField.getPassword()))) {
                warn("Passwords do not match.");
                continue;
            }
            String err = LibraryService.registerUser(idField.getText().trim(), pass);
            if (err != null) {
                warn(err);
                continue;
            }
            info("Registration successful! You can now log in with User ID: " + idField.getText().trim());
            return;
        }
    }

    // ================= Shared helpers =================
    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JLabel l = new JLabel(currentAccount.getRole() + "  |  ID: " + currentAccount.getAccountId()
                + "  |  Date: " + LibraryService.getSystemDate());
        l.setFont(l.getFont().deriveFont(Font.BOLD, 15f));
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> showLogin());
        h.add(l, BorderLayout.WEST);
        h.add(logout, BorderLayout.EAST);
        return h;
    }

    private static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static JTable table(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setAutoCreateRowSorter(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(22);
        return t;
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.WARNING_MESSAGE);
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private static String money(double v) {
        return String.format("$%.2f", v);
    }

    // ================= ADMIN =================
    private JPanel buildAdminPanel(Admin admin) {
        JPanel p = new JPanel(new BorderLayout());
        p.add(buildHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Book Overview", adminOverviewTab());
        tabs.addTab("Users", adminUsersTab());
        tabs.addTab("Add / Edit Books", adminManageTab());
        tabs.addTab("Process Return", adminReturnTab());
        tabs.addTab("Date Simulation", simulationTab(null));
        tabs.addChangeListener(e -> refreshAll());
        p.add(tabs, BorderLayout.CENTER);

        refreshAll();
        return p;
    }

    // Admin only: all books, availability AND borrowed stats
    private JPanel adminOverviewTab() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JLabel stats = new JLabel(" ");
        stats.setFont(stats.getFont().deriveFont(Font.BOLD));
        DefaultTableModel m = model("ID", "Title", "Author", "Year", "Genre", "Total", "Available", "Borrowed");
        JTable t = table(m);

        refreshers.add(() -> {
            m.setRowCount(0);
            int total = 0, available = 0, borrowed = 0;
            for (Books b : LibraryService.getBookList()) {
                m.addRow(new Object[]{b.getBookId(), b.getTitle(), b.getAuthor(), b.getFormattedYear(),
                        b.getGenre(), b.getTotalCopies(), b.getAvailableCopies(), b.getBorrowedCopies()});
                total += b.getTotalCopies();
                available += b.getAvailableCopies();
                borrowed += b.getBorrowedCopies();
            }
            stats.setText("Titles: " + LibraryService.getBookList().size() + "   |   Total copies: " + total
                    + "   |   Available: " + available + "   |   Borrowed: " + borrowed);
        });

        p.add(stats, BorderLayout.NORTH);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        return p;
    }

    private JPanel adminUsersTab() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        DefaultTableModel m = model("User ID", "Books Borrowed", "Unpaid Fines");
        JTable t = table(m);

        refreshers.add(() -> {
            m.setRowCount(0);
            for (User u : LibraryService.getUserList()) {
                m.addRow(new Object[]{u.getUserId(), u.getBorrowedCount(), money(u.getUnpaidFines())});
            }
        });

        p.add(new JLabel("Fines are calculated as of the current date: " + LibraryService.getSystemDate()),
                BorderLayout.NORTH);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        return p;
    }

    private JPanel adminManageTab() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        DefaultTableModel m = model("ID", "Title", "Author", "Year", "Genre", "Total Copies");
        JTable t = table(m);

        JTextField idF = new JTextField(7);
        JTextField titleF = new JTextField(20);
        JTextField authorF = new JTextField(14);
        JTextField yearF = new JTextField(5);
        JTextField copiesF = new JTextField(4);
        JComboBox<Books.Genre> genreC = new JComboBox<>(Books.Genre.values());

        refreshers.add(() -> {
            m.setRowCount(0);
            for (Books b : LibraryService.getBookList()) {
                m.addRow(new Object[]{b.getBookId(), b.getTitle(), b.getAuthor(),
                        b.getFormattedYear(), b.getGenre(), b.getTotalCopies()});
            }
        });

        // Selecting a row fills the form so the admin can edit it
        t.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = t.getSelectedRow();
            if (row < 0) return;
            String id = String.valueOf(m.getValueAt(t.convertRowIndexToModel(row), 0));
            Books b = LibraryService.findBookById(id);
            if (b != null) {
                idF.setText(b.getBookId());
                titleF.setText(b.getTitle());
                authorF.setText(b.getAuthor());
                yearF.setText(b.getFormattedYear());
                copiesF.setText(String.valueOf(b.getTotalCopies()));
                genreC.setSelectedItem(b.getGenre());
            }
        });

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("ID:")); form.add(idF);
        form.add(new JLabel("Title:")); form.add(titleF);
        form.add(new JLabel("Author:")); form.add(authorF);
        form.add(new JLabel("Year (yyyy):")); form.add(yearF);
        form.add(new JLabel("Copies:")); form.add(copiesF);
        form.add(new JLabel("Genre:")); form.add(genreC);

        JButton add = new JButton("Add Book");
        JButton update = new JButton("Update Selected Book");
        JButton clear = new JButton("Clear");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(add);
        buttons.add(update);
        buttons.add(clear);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);

        final int maxYear = LibraryService.getSystemDate().getYear();

        add.addActionListener(e -> {
            String id = idF.getText().trim();
            if (!InputHelper.isValidId(id)) { warn("Book ID must be 1-20 letters/numbers (e.g., B026)."); return; }
            if (LibraryService.findBookById(id) != null) { warn("That Book ID already exists."); return; }
            String title = titleF.getText().trim();
            if (!InputHelper.isValidTitle(title)) { warn("Title is required (max 100 characters)."); return; }
            String author = authorF.getText().trim();
            if (!InputHelper.isValidAuthor(author)) { warn("Author must start with a letter and use only letters, spaces and . , ' -"); return; }
            int year = InputHelper.parseYear(yearF.getText(), maxYear);
            if (year < 1) { warn("Publication year must be exactly 4 digits (yyyy), from 0001 to " + Books.formatYear(maxYear) + ". Example: 0987 or 2005."); return; }
            int copies = InputHelper.parseDigits(copiesF.getText());
            if (copies < 1 || copies > 1000) { warn("Total copies must be digits only (1 to 1000)."); return; }

            // OBJECT CREATION
            LibraryService.addBook(new Books(id, (Books.Genre) genreC.getSelectedItem(), author, year, title, copies));
            info("Added: " + title + " (" + copies + " copies)");
            refreshAll();
        });

        update.addActionListener(e -> {
            Books b = LibraryService.findBookById(idF.getText().trim());
            if (b == null) { warn("Select an existing book (or type an existing Book ID) first."); return; }

            String title = titleF.getText().trim();
            if (!InputHelper.isValidTitle(title)) { warn("Title is required (max 100 characters)."); return; }
            String author = authorF.getText().trim();
            if (!InputHelper.isValidAuthor(author)) { warn("Author must start with a letter and use only letters, spaces and . , ' -"); return; }
            int year = InputHelper.parseYear(yearF.getText(), maxYear);
            if (year < 1) { warn("Publication year must be exactly 4 digits (yyyy), from 0001 to " + Books.formatYear(maxYear) + ". Example: 0987 or 2005."); return; }
            int copies = InputHelper.parseDigits(copiesF.getText());
            if (copies < 1 || copies > 1000) { warn("Total copies must be digits only (1 to 1000)."); return; }
            if (!b.setTotalCopies(copies)) {
                warn("Cannot set total copies below the currently borrowed count (" + b.getBorrowedCopies() + ").");
                return;
            }
            b.setTitle(title);
            b.setAuthor(author);
            b.setPublicationYear(year);
            b.setGenre((Books.Genre) genreC.getSelectedItem());
            info("Book record updated.");
            refreshAll();
        });

        clear.addActionListener(e -> {
            idF.setText(""); titleF.setText(""); authorF.setText("");
            yearF.setText(""); copiesF.setText("");
            t.clearSelection();
        });

        p.add(new JScrollPane(t), BorderLayout.CENTER);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    private JPanel adminReturnTab() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        DefaultTableModel m = model("User", "Book", "Borrowed", "Due", "Status", "Days Overdue", "Fine");
        JTable t = table(m);
        List<BorrowEntry> shown = new ArrayList<>();

        refreshers.add(() -> {
            m.setRowCount(0);
            shown.clear();
            for (BorrowEntry e : LibraryService.getBorrowRecord()) {
                shown.add(e);
                String overdue = e.isReturned() ? "-" : String.valueOf(LibraryService.getDaysOverdue(e.getDueDate(), LibraryService.getSystemDate()));
                String fine = e.isReturned() ? money(e.getFineCharged()) + " (collected)" : money(LibraryService.getCurrentFine(e));
                m.addRow(new Object[]{e.getUserId(), e.getBookTitle() + " (" + e.getBookId() + ")",
                        e.getBorrowDate(), e.getDueDate(), e.getStatus(), overdue, fine});
            }
        });

        JTextField dateF = new JTextField(LibraryService.getSystemDate().toString(), 9);
        JCheckBox damaged = new JCheckBox("Book is damaged");
        JButton mark = new JButton("Mark as Returned");

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Return date (YYYY-MM-DD):"));
        controls.add(dateF);
        controls.add(damaged);
        controls.add(mark);

        mark.addActionListener(e -> {
            int row = t.getSelectedRow();
            if (row < 0) { warn("Select a borrow record first."); return; }
            BorrowEntry entry = shown.get(t.convertRowIndexToModel(row));

            LocalDate returnDate = InputHelper.parseDate(dateF.getText());
            String err = LibraryService.validateReturn(entry, returnDate);
            if (err != null) { warn(err); return; }

            boolean isDamaged = damaged.isSelected();
            long daysOverdue = LibraryService.getDaysOverdue(entry.getDueDate(), returnDate);
            double overdueFine = LibraryService.calculateOverdueFine(entry.getDueDate(), returnDate);
            double damageFine = isDamaged ? LibraryService.DAMAGE_FINE : 0.0;

            int ok = JOptionPane.showConfirmDialog(this,
                    "Return \"" + entry.getBookTitle() + "\" from " + entry.getUserId() + "?\n"
                            + "Return date: " + returnDate + "\n"
                            + "Days overdue: " + daysOverdue + "\n"
                            + "Overdue fine: " + money(overdueFine) + "\n"
                            + "Damage fine: " + money(damageFine) + "\n"
                            + "Total to collect: " + money(overdueFine + damageFine),
                    "Confirm Return", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) return;

            double collected = LibraryService.processReturn(entry, returnDate, isDamaged);
            info("Book marked as RETURNED.\nFine collected and cleared: " + money(collected));
            damaged.setSelected(false);
            refreshAll();
        });

        p.add(new JScrollPane(t), BorderLayout.CENTER);
        p.add(controls, BorderLayout.SOUTH);
        return p;
    }

    // Read-only: shows what fines WOULD be on a chosen date. The current date is not changed.
    // userId == null -> all users (admin); otherwise only that user's records.
    private JPanel simulationTab(String userId) {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JTextField dateF = new JTextField(LibraryService.getSystemDate().toString(), 9);
        JButton run = new JButton("Simulate");
        JLabel total = new JLabel("Enter a date and press Simulate (current date " + LibraryService.getSystemDate()
                + " is not changed; assumes books stay unreturned).");
        DefaultTableModel m = model("User", "Book", "Due", "Status on that date", "Fine");
        JTable t = table(m);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Simulated date (YYYY-MM-DD):"));
        top.add(dateF);
        top.add(run);

        run.addActionListener(e -> {
            LocalDate d = InputHelper.parseDate(dateF.getText());
            String err = LibraryService.validateSimulationDate(d);
            if (err != null) { warn(err); return; }

            m.setRowCount(0);
            double sum = 0.0;
            for (BorrowEntry en : LibraryService.getBorrowRecord()) {
                if (en.isReturned()) continue;
                if (userId != null && !en.getUserId().equalsIgnoreCase(userId)) continue;
                if (en.getBorrowDate().isAfter(d)) continue;
                long late = LibraryService.getDaysOverdue(en.getDueDate(), d);
                double fine = LibraryService.getFineOn(en, d);
                sum += fine;
                m.addRow(new Object[]{en.getUserId(), en.getBookTitle() + " (" + en.getBookId() + ")",
                        en.getDueDate(), late > 0 ? "OVERDUE " + late + " day(s)" : "ON TIME", money(fine)});
            }
            total.setText("Simulated date: " + d + "   |   Total fines on that date: " + money(sum));
        });

        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        north.add(total, BorderLayout.SOUTH);
        p.add(north, BorderLayout.NORTH);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        return p;
    }

    // ================= USER =================
    private JPanel buildUserPanel(User user) {
        JPanel p = new JPanel(new BorderLayout());
        p.add(buildHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Books", userBooksTab(user));
        tabs.addTab("My Status", userStatusTab(user));
        tabs.addTab("Date Simulation", simulationTab(user.getUserId()));
        tabs.addChangeListener(e -> refreshAll());
        p.add(tabs, BorderLayout.CENTER);

        refreshAll();
        return p;
    }

    // Users see availability only (no borrowed counts)
    private JPanel userBooksTab(User user) {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        DefaultTableModel m = model("ID", "Title", "Author", "Year", "Genre", "Availability");
        JTable t = table(m);
        JTextField searchF = new JTextField(20);
        JButton search = new JButton("Search");
        JButton showAll = new JButton("Show All");
        JButton borrow = new JButton("Borrow Selected Book");

        refreshers.add(() -> {
            m.setRowCount(0);
            for (Books b : LibraryService.findBooks(searchF.getText())) {
                String availability = b.checkAvailability()
                        ? "Available (" + b.getAvailableCopies() + ")" : "Out of Stock";
                m.addRow(new Object[]{b.getBookId(), b.getTitle(), b.getAuthor(),
                        b.getFormattedYear(), b.getGenre(), availability});
            }
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search (title, author, genre, year, ID):"));
        top.add(searchF);
        top.add(search);
        top.add(showAll);

        search.addActionListener(e -> refreshAll());
        searchF.addActionListener(e -> refreshAll());
        showAll.addActionListener(e -> { searchF.setText(""); refreshAll(); });

        borrow.addActionListener(e -> {
            int row = t.getSelectedRow();
            if (row < 0) { warn("Select a book first."); return; }
            String bookId = String.valueOf(m.getValueAt(t.convertRowIndexToModel(row), 0));

            String err = LibraryService.validateBorrow(user.getUserId(), bookId);
            if (err != null) { warn(err); return; }

            Books b = LibraryService.findBookById(bookId);
            LocalDate due = LibraryService.getSystemDate().plusDays(LibraryService.BORROW_DAYS);
            int ok = JOptionPane.showConfirmDialog(this,
                    "Borrow \"" + b.getTitle() + "\" by " + b.getAuthor() + "?\n"
                            + "Borrow date: " + LibraryService.getSystemDate() + "\n"
                            + "Due date: " + due + "\n"
                            + "Late fine: " + money(LibraryService.DAILY_OVERDUE_FINE) + "/day | Damage fine: "
                            + money(LibraryService.DAMAGE_FINE),
                    "Confirm Borrow", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) return;

            BorrowEntry entry = LibraryService.borrow(user.getUserId(), bookId);
            if (entry == null) { warn("Borrow failed. Please try again."); return; }

            JOptionPane.showMessageDialog(this,
                    "BORROW CONFIRMED\n\nBook: " + entry.getBookTitle() + " (" + entry.getBookId() + ")\n"
                            + "Borrowed: " + entry.getBorrowDate() + "\n"
                            + "Due date: " + entry.getDueDate() + "\n\n"
                            + "Please return the book to an Admin for return processing.",
                    "Borrow Confirmation", JOptionPane.INFORMATION_MESSAGE);
            refreshAll();
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(borrow);

        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private JPanel userStatusTab(User user) {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel idL = new JLabel();
        JLabel countL = new JLabel();
        JLabel fineL = new JLabel();
        fineL.setFont(fineL.getFont().deriveFont(Font.BOLD, 14f));

        JPanel info = new JPanel(new java.awt.GridLayout(3, 1));
        info.add(idL);
        info.add(countL);
        info.add(fineL);

        DefaultTableModel m = model("Book", "Borrowed", "Due", "Returned", "Status", "Fine");
        JTable t = table(m);

        refreshers.add(() -> {
            idL.setText("User ID: " + user.getUserId() + "   (as of " + LibraryService.getSystemDate() + ")");
            countL.setText("Books currently borrowed: " + user.getBorrowedCount() + " / " + LibraryService.MAX_BORROWED + " (limit)");
            double fines = user.getUnpaidFines();
            fineL.setText("Unpaid fines: " + money(fines));
            fineL.setForeground(fines > 0 ? Color.RED : new Color(0, 130, 0));

            m.setRowCount(0);
            for (BorrowEntry e : LibraryService.getBorrowRecord()) {
                if (!e.getUserId().equalsIgnoreCase(user.getUserId())) continue;
                String fine = e.isReturned() ? money(e.getFineCharged()) + " (collected)"
                        : money(LibraryService.getCurrentFine(e));
                m.addRow(new Object[]{e.getBookTitle() + " (" + e.getBookId() + ")", e.getBorrowDate(),
                        e.getDueDate(), e.isReturned() ? e.getReturnDate() : "-", e.getStatus(), fine});
            }
        });

        p.add(info, BorderLayout.NORTH);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        return p;
    }

    // ================= Startup =================
    // The current date is asked once, before the window opens (not inside any menu).
    private static boolean askForDate() {
        String prompt = "Enter the current date (YYYY-MM-DD).\nIt must be " + LibraryService.getMinimumDate() + " or later.";
        String suggestion = LibraryService.getSystemDate().toString();
        while (true) {
            Object input = JOptionPane.showInputDialog(null, prompt, "Set Current Date",
                    JOptionPane.QUESTION_MESSAGE, null, null, suggestion);
            if (input == null) return false;

            LocalDate date = InputHelper.parseDate(input.toString());
            if (date == null) {
                JOptionPane.showMessageDialog(null, "Invalid date. Use the format YYYY-MM-DD.");
                continue;
            }
            if (!LibraryService.setSystemDate(date)) {
                JOptionPane.showMessageDialog(null, "Date must be " + LibraryService.getMinimumDate() + " or later.");
                continue;
            }
            return true;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            if (!askForDate()) {
                System.exit(0);
            }
            new LibraryGUI().setVisible(true);   // OBJECT CREATION
        });
    }
}