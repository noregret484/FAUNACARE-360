package com.faunacare.faunacare360.ui;

import com.faunacare.faunacare360.exception.AuthenticationException;
import com.faunacare.faunacare360.exception.InputAbortedException;
import com.faunacare.faunacare360.model.Role;
import com.faunacare.faunacare360.model.User;
import com.faunacare.faunacare360.security.AuthService;
import com.faunacare.faunacare360.util.ConsoleIO;
import com.faunacare.faunacare360.util.UITheme;

public class MainMenuUI {
    private final AuthService authService = new AuthService();
    private final AdminUI adminUI = new AdminUI();
    private final VeterinaryUI veterinaryUI = new VeterinaryUI();
    private final CaretakerUI caretakerUI = new CaretakerUI();

    public void run() {
        checkFirstRun();

        while (true) {
            UITheme.printMainMenu();

            int choice = ConsoleIO.readInt("Enter your choice", 0, 4);
            if (choice == 4) {
                new AiAssistantUI().displayMenu();
                continue;
            }
            if (choice == 0) {
                System.out.println();
                UITheme.printSuccess("Thank you for using FaunaCare 360. System shut down cleanly.");
                break;
            }

            Role targetRole = switch (choice) {
                case 1 -> Role.ADMINISTRATOR;
                case 2 -> Role.VETERINARY;
                case 3 -> Role.CARETAKER;
                default -> throw new IllegalStateException();
            };

            handleLogin(targetRole);
        }
    }

    private void handleLogin(Role role) {
        UITheme.printLoginCard(role.getLabel());

        try {
            String username = ConsoleIO.readUsername("Username");
            String password = ConsoleIO.readPassword("Password");

            User user = authService.authenticate(username, password, role);
            System.out.println();
            UITheme.printSuccess("Authentication Successful! Welcome, " + user.getFullName() + ".");
            switch (role) {
                case ADMINISTRATOR -> adminUI.displayDashboard();
                case VETERINARY -> veterinaryUI.displayDashboard();
                case CARETAKER -> caretakerUI.displayDashboard();
            }
        } catch (InputAbortedException e) {
            System.out.println();
            UITheme.printInfo("Login cancelled. Returning to role selection menu.");
        } catch (AuthenticationException e) {
            System.out.println();
            UITheme.printError("Access Denied: " + e.getMessage());
            ConsoleIO.pause();
        }
    }

    private void checkFirstRun() {
        if (!authService.hasAnyAdmin()) {
            int width = UITheme.DEFAULT_WIDTH;
            System.out.println();
            UITheme.printTop(width);
            UITheme.printEmpty(width);
            UITheme.printCenter(width, UITheme.BOLD_YELLOW + "FIRST RUN DETECTED" + UITheme.RESET);
            UITheme.printCenter(width, UITheme.GRAY + "No Administrator account found in database" + UITheme.RESET);
            UITheme.printCenter(width, UITheme.WHITE + "Initiating First-Run System Provisioning Wizard..." + UITheme.RESET);
            UITheme.printEmpty(width);
            UITheme.printBottom(width);
            System.out.println();

            try {
                String username = ConsoleIO.readUsername("Choose Administrator Username");
                String pass;
                do {
                    pass = ConsoleIO.readPassword("Choose Administrator Password (min 8 chars)");
                    if (pass.trim().length() < 8) {
                        UITheme.printWarning("Password must be at least 8 characters long.");
                    }
                } while (pass.trim().length() < 8);
                String fullName = ConsoleIO.readName("Enter Full Name", true);
                String email = ConsoleIO.readEmail("Enter Email Address");

                authService.registerInitialAdmin(username, pass, fullName, email);
                System.out.println();
                UITheme.printSuccess("Primary Administrator account initialized. Please log in.");
                ConsoleIO.pause();
            } catch (InputAbortedException e) {
                System.out.println();
                UITheme.printError("Setup aborted. The system cannot function without an administrator.");
                System.exit(1);
            }
        }
    }
}
