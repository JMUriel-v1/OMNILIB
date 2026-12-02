package Accounts;

import Service.LibraryService;
import Utility.Displayable;
import Utility.InputHelper;
import java.util.Scanner;

// ABSTRACTION: an abstract class cannot be instantiated (no "new Account(...)").
// It implements the Displayable interface but leaves displayFeatures() abstract,
// so every subclass (Admin, User) must supply its own version.
public abstract class Account implements Displayable {

    // ENCAPSULATION: private attribute
    private String password;

    // CONSTRUCTOR (protected: only subclasses can call it through super(...))
    protected Account(String password) {
        this.password = password;
    }

    public boolean checkPassword(String inputPassword) {
        String stored = getPassword();
        return stored != null && stored.equals(inputPassword);
    }

    // PROTECTED getter: visible to subclasses and the package, hidden from everyone else
    protected String getPassword() {
        return password;
    }

    // SETTER with validation
    public void setPassword(String newPassword) {
        if (InputHelper.isValidPassword(newPassword)) {
            this.password = newPassword;
        }
    }

    // PROTECTED helper shared by Admin and User menus
    protected String buildMenuHeader() {
        return "\n=== " + getRole() + " MENU (" + getAccountId()
                + " | Date: " + LibraryService.getSystemDate() + ") ===";
    }

    // ABSTRACT methods: no body here, each subclass overrides them
    public abstract String getAccountId();
    public abstract String getRole();

    @Override
    public abstract void displayFeatures();

    public abstract void showMenu(Scanner scanner);
}
