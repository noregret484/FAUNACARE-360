package com.faunacare.faunacare360.ui;

import com.faunacare.faunacare360.model.*;
import com.faunacare.faunacare360.exception.InputAbortedException;
import com.faunacare.faunacare360.security.SessionManager;
import com.faunacare.faunacare360.service.AdminService;
import com.faunacare.faunacare360.service.TaskAutomationService;
import com.faunacare.faunacare360.util.ConsoleIO;
import com.faunacare.faunacare360.util.TablePrinter;
import com.faunacare.faunacare360.util.UITheme;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AdminUI {
    private final AdminService adminService = new AdminService();

    public void displayDashboard() {
        while (true) {
            System.out.println("\n--------------------------------------------------------------------");
            System.out.println("-                     ADMINISTRATOR DASHBOARD                      -");
            System.out.println("--------------------------------------------------------------------");
            System.out.println("-  [1] Register New Animal       [7] Manage Enclosures             -");
            System.out.println("-  [2] View All Animals          [8] Manage Staff Accounts         -");
            System.out.println("-  [3] Search Animal             [9] Medicine Inventory Management -");
            System.out.println("-  [4] Update Animal Details    [10] View Low-Stock Medicines      -");
            System.out.println("-  [5] Archive Animal Record    [11] View System Reports           -");
            System.out.println("-  [6] Manage Species           [12] View Audit History            -");
            System.out.println("-  [13] Change My Password      [14] Run Task Automation Engine    -");
            System.out.println("-  [0] Logout                                                      -");
            System.out.println("--------------------------------------------------------------------");

            try {
                int choice = ConsoleIO.readInt("Enter your choice", 0, 15);
                switch (choice) {
                    case 1 -> registerAnimal();
                    case 2 -> viewAllAnimals();
                    case 3 -> searchAnimal();
                    case 4 -> updateAnimal();
                    case 5 -> archiveAnimal();
                    case 6 -> manageSpecies();
                    case 7 -> manageEnclosures();
                    case 8 -> manageStaff();
                    case 9 -> restockMedicine();
                    case 10 -> viewLowStock();
                    case 11 -> viewReports();
                    case 12 -> viewAudit();
                    case 13 -> changeOwnPassword();
                    case 14 -> runTaskAutomation();
                    case 15 -> new AiAssistantUI().displayMenu();
                    case 0 -> {
                        SessionManager.clearSession();
                        System.out.println(">> Logged out successfully.");
                        return;
                    }
                }
            } catch (InputAbortedException e) {
                System.out.println("\n>> Operation cancelled. Returning to Administrator Dashboard.");
            }
        }
    }

    private void registerAnimal() {
        System.out.println("\n--- [Register Animal Record] ---");
        String code = ConsoleIO.readString("Animal Identifier (e.g. TIG-002)", true);
        String name = ConsoleIO.readName("Name / Label", true);
        
        List<Species> speciesList = adminService.getAllSpecies();
        if (speciesList.isEmpty()) {
            System.out.println("(!) No active species found. Please add a species first.");
            ConsoleIO.pause();
            return;
        }
        for (Species s : speciesList) {
            System.out.println("[" + s.getSpeciesId() + "] " + s.getCommonName() + " (" + s.getScientificName() + ")");
        }
        int speciesId = ConsoleIO.readInt("Select Species ID", 1, 99999);

        System.out.println("Sex: [1] MALE [2] FEMALE [3] UNKNOWN");
        int sexChoice = ConsoleIO.readInt("Select", 1, 3);
        String sex = switch (sexChoice) {
            case 1 -> "MALE";
            case 2 -> "FEMALE";
            default -> "UNKNOWN";
        };
        LocalDate dob = ConsoleIO.readDate("Date of Birth", true);
        String microchip = ConsoleIO.readString("Microchip Number (Optional)", false);
        
        Animal a = new Animal();
        a.setIdentifierCode(code);
        a.setName(name);
        a.setSpeciesId(speciesId);
        a.setSex(sex);
        a.setDateOfBirth(dob);
        a.setArrivalDate(LocalDate.now());
        a.setMicrochipNumber(microchip.isEmpty() ? null : microchip);
        a.setHealthStatus(HealthStatus.HEALTHY);

        try {
            adminService.registerAnimal(a);
            System.out.println(">> Animal registered successfully!");
        } catch (Exception e) {
            System.out.println("(!) Error: " + e.getMessage());
        }
        ConsoleIO.pause();
    }

    private void viewAllAnimals() {
        List<Animal> list = adminService.getAllAnimals(false);
        String[] headers = {"ID", "Code", "Name", "Species", "Sex", "Enclosure", "Health Status"};
        List<String[]> rows = new ArrayList<>();
        for (Animal a : list) {
            rows.add(new String[]{
                    String.valueOf(a.getAnimalId()), a.getIdentifierCode(), a.getName(),
                    a.getSpeciesName(), a.getSex(), a.getEnclosureCode() != null ? a.getEnclosureCode() : "UNASSIGNED",
                    a.getHealthStatus().name()
            });
        }
        TablePrinter.print(headers, rows);
        ConsoleIO.pause();
    }

    private void searchAnimal() {
        String code = ConsoleIO.readString("Enter Animal Identifier", true);
        Animal a = adminService.findAnimalByCode(code);
        if (a == null) {
            System.out.println("(!) Animal record not found.");
        } else {
            System.out.println("\n>> ID: " + a.getAnimalId() + " | " + a.getIdentifierCode() + " - " + a.getName());
            System.out.println("   Species: " + a.getSpeciesName() + " | Status: " + a.getHealthStatus());
            System.out.println("   Enclosure: " + (a.getEnclosureCode() != null ? a.getEnclosureCode() : "None"));
            System.out.println("   Microchip: " + a.getMicrochipNumber());
        }
        ConsoleIO.pause();
    }

    private void updateAnimal() {
        String code = ConsoleIO.readString("Enter Animal Identifier to update", true);
        Animal a = adminService.findAnimalByCode(code);
        if (a == null) {
            System.out.println("(!) Animal record not found.");
            ConsoleIO.pause();
            return;
        }
        String newName = ConsoleIO.readName("New Name (Leave blank to keep '" + a.getName() + "')", false);
        if (!newName.isBlank()) a.setName(newName);

        String notes = ConsoleIO.readString("Special Notes", false);
        a.setSpecialNotes(notes);

        adminService.updateAnimal(a);
        System.out.println(">> Animal record updated.");
        ConsoleIO.pause();
    }

    private void archiveAnimal() {
        String code = ConsoleIO.readString("Enter Animal Identifier to Archive", true);
        Animal a = adminService.findAnimalByCode(code);
        if (a == null) {
            System.out.println("(!) Animal not found.");
            ConsoleIO.pause();
            return;
        }
        if (ConsoleIO.readConfirmation("Confirm archiving record for " + a.getName() + "?")) {
            adminService.archiveAnimal(a.getAnimalId(), a.getIdentifierCode());
            System.out.println(">> Animal record safely archived.");
        }
        ConsoleIO.pause();
    }

    private void manageSpecies() {
        System.out.println("\n[1] View Species  [2] Add New Species");
        int op = ConsoleIO.readInt("Choice", 1, 2);
        if (op == 1) {
            List<Species> list = adminService.getAllSpecies();
            String[] headers = {"ID", "Common Name", "Scientific Name", "Conservation", "Diet"};
            List<String[]> rows = new ArrayList<>();
            for (Species s : list) {
                rows.add(new String[]{String.valueOf(s.getSpeciesId()), s.getCommonName(), s.getScientificName(), s.getConservationStatus(), s.getDietaryClass()});
            }
            TablePrinter.print(headers, rows);
        } else {
            String cName = ConsoleIO.readName("Common Name", true);
            String sName = ConsoleIO.readName("Scientific Name", true);
            String status = ConsoleIO.readString("Conservation Status", true);
            String diet = ConsoleIO.readString("Dietary Class (Carnivore/Herbivore/Omnivore/etc.)", true);
            Species s = new Species(0, cName, sName, status, diet, true);
            try {
                adminService.addSpecies(s);
                System.out.println(">> Species saved.");
            } catch (Exception e) {
                System.out.println("(!) Could not save species: " + e.getMessage());
            }
        }
        ConsoleIO.pause();
    }

    private void manageEnclosures() {
        System.out.println("\n[1] View Enclosures  [2] Add Enclosure");
        int op = ConsoleIO.readInt("Choice", 1, 2);
        if (op == 1) {
            List<Enclosure> list = adminService.getAllEnclosures();
            String[] headers = {"ID", "Code", "Name", "Type", "Capacity", "Zone"};
            List<String[]> rows = new ArrayList<>();
            for (Enclosure e : list) {
                rows.add(new String[]{String.valueOf(e.getEnclosureId()), e.getEnclosureCode(), e.getName(), e.getEnclosureType(), String.valueOf(e.getCapacity()), e.getLocationZone()});
            }
            TablePrinter.print(headers, rows);
        } else {
            String code = ConsoleIO.readString("Enclosure Code (e.g. ENC-05)", true);
            String name = ConsoleIO.readName("Enclosure Name", true);
            String type = ConsoleIO.readString("Enclosure Type", true);
            int cap = ConsoleIO.readInt("Capacity", 1, 100);
            String zone = ConsoleIO.readString("Location Zone", true);
            try {
                adminService.addEnclosure(new Enclosure(0, code, name, type, cap, true, zone));
                System.out.println(">> Enclosure registered.");
            } catch (Exception e) {
                System.out.println("(!) Could not save enclosure: " + e.getMessage());
            }
        }
        ConsoleIO.pause();
    }

    private void manageStaff() {
        while (true) {
            System.out.println("\n--- [Manage Staff Accounts] ---");
            System.out.println("[1] List Staff  [2] Create Staff Account  [3] Reset Staff Password  [4] Toggle Active Status  [0] Back");
            try {
                int op = ConsoleIO.readInt("Choice", 0, 4);
                if (op == 0) return;

                if (op == 1) {
                    List<User> list = adminService.getAllStaff();
                    String[] headers = {"ID", "Username", "Full Name", "Email", "Role", "Active"};
                    List<String[]> rows = new ArrayList<>();
                    for (User u : list) {
                        rows.add(new String[]{String.valueOf(u.getUserId()), u.getUsername(), u.getFullName(), u.getEmail(), u.getRole().name(), String.valueOf(u.isActive())});
                    }
                    TablePrinter.print(headers, rows);
                } else if (op == 2) {
                    String username = ConsoleIO.readUsername("Username");
                    String pass = ConsoleIO.readPassword("Password");
                    String fullName = ConsoleIO.readName("Full Name", true);
                    String email = ConsoleIO.readEmail("Email");
                    System.out.println("Assign Role: [1] ADMINISTRATOR  [2] VETERINARY  [3] CARETAKER");
                    int rChoice = ConsoleIO.readInt("Role", 1, 3);
                    Role role = rChoice == 1 ? Role.ADMINISTRATOR : (rChoice == 2 ? Role.VETERINARY : Role.CARETAKER);
                    User u = new User(0, username, null, fullName, email, role, true);
                    try {
                        adminService.createStaff(u, pass);
                        System.out.println(">> Staff account provisioned.");
                    } catch (Exception e) {
                        System.out.println("(!) Could not create staff account: " + e.getMessage());
                    }
                } else if (op == 3) {
                    List<User> resettableStaff = adminService.getPasswordResetStaff();
                    if (resettableStaff.isEmpty()) {
                        System.out.println("(!) No veterinarian or caretaker accounts found.");
                        ConsoleIO.pause();
                        continue;
                    }
                    String[] headers = {"ID", "Username", "Full Name", "Role", "Active"};
                    List<String[]> rows = new ArrayList<>();
                    for (User user : resettableStaff) {
                        rows.add(new String[]{String.valueOf(user.getUserId()), user.getUsername(), user.getFullName(), user.getRole().name(), String.valueOf(user.isActive())});
                    }
                    TablePrinter.print(headers, rows);
                    int uid = ConsoleIO.readInt("Enter veterinarian/caretaker User ID to reset", 1, 99999);
                    String newPass = ConsoleIO.readPassword("Enter New Password");
                    try {
                        adminService.updateStaffPassword(uid, newPass);
                        System.out.println(">> Staff password has been reset.");
                    } catch (Exception e) {
                        System.out.println("(!) Error: " + e.getMessage());
                    }
                } else {
                    int uid = ConsoleIO.readInt("User ID", 1, 99999);
                    boolean status = ConsoleIO.readConfirmation("Set status to ACTIVE?");
                    try {
                        adminService.toggleStaffStatus(uid, status);
                        System.out.println(">> Status modified.");
                    } catch (Exception e) {
                        System.out.println("(!) Error: " + e.getMessage());
                    }
                }
                ConsoleIO.pause();
            } catch (InputAbortedException e) {
                System.out.println("\n>> Operation cancelled. Returning to Staff Management menu.");
            }
        }
    }

    private void restockMedicine() {
        System.out.println("\n--- [Medicine Restock (Max Stock Limit: " + Medicine.MAX_STOCK + " units)] ---");
        List<Medicine> meds = adminService.getAllMedicines();
        for (Medicine m : meds) {
            System.out.println("[" + m.getMedicineId() + "] " + m.getName() + " | Stock: " + m.getCurrentStock() + " / " + Medicine.MAX_STOCK + " " + m.getUnit());
        }
        int id = ConsoleIO.readInt("Medicine ID", 1, 99999);
        BigDecimal qty = ConsoleIO.readBigDecimal("Restock Quantity", BigDecimal.ONE);
        String reason = ConsoleIO.readString("Delivery / Ledger Reason", true);
        try {
            adminService.restockMedicine(id, qty, reason);
            System.out.println(">> Stock balance updated and logged to inventory ledger.");
        } catch (Exception e) {
            System.out.println("(!) Stock update failed: " + e.getMessage());
        }
        ConsoleIO.pause();
    }

    private void viewLowStock() {
        List<Medicine> list = adminService.getLowStockMedicines();
        String[] headers = {"ID", "Medicine Name", "Category", "Current Stock", "Threshold", "Unit"};
        List<String[]> rows = new ArrayList<>();
        for (Medicine m : list) {
            rows.add(new String[]{String.valueOf(m.getMedicineId()), m.getName(), m.getCategory(), m.getCurrentStock().toString(), m.getReorderThreshold().toString(), m.getUnit()});
        }
        System.out.println("\n--- [LOW STOCK ALERT LEDGER] ---");
        TablePrinter.print(headers, rows);
        ConsoleIO.pause();
    }

    private void viewReports() {
        List<Animal> animals = adminService.getAllAnimals(false);
        System.out.println("\n================ [OPERATIONS REPORT] ================");
        System.out.println(" Total Registered Living Animals: " + animals.size());
        System.out.println(" Total Active Enclosures:         " + adminService.getAllEnclosures().size());
        System.out.println(" Total Active Species Categories: " + adminService.getAllSpecies().size());
        System.out.println(" Low Stock Medicine Alerts:       " + adminService.getLowStockMedicines().size());
        System.out.println("=====================================================");
        ConsoleIO.pause();
    }

    private void viewAudit() {
        List<String[]> logs = adminService.getAuditHistory(25);
        String[] headers = {"Log ID", "Actor", "Action", "Target", "Timestamp", "Description"};
        System.out.println("\n--- [SYSTEM AUDIT TRAIL (LAST 25 EVENTS)] ---");
        TablePrinter.print(headers, logs);
        ConsoleIO.pause();
    }

    private void changeOwnPassword() {
        System.out.println("\n--- [Change My Password] ---");
        String newPass = ConsoleIO.readPassword("Enter New Password");
        try {
            adminService.changeOwnPassword(newPass);
            System.out.println(">> Password changed successfully.");
        } catch (Exception e) {
            System.out.println("(!) Error changing password: " + e.getMessage());
        }
        ConsoleIO.pause();
    }
    private void runTaskAutomation() {
        System.out.println("\n--- [DAILY TASK AUTOMATION ENGINE] ---");
        System.out.println("Executing automated daily operations pipeline...");
        try {
            TaskAutomationService.AutomationSummary summary = adminService.runDailyTaskAutomation();
            System.out.println("\n>> Automation Completed Successfully!");
            System.out.println(" + Daily Feeding Tasks Created:       " + summary.getFeedingTasksCreated());
            System.out.println(" + Enclosure Cleaning Tasks Created: " + summary.getCleaningTasksCreated());
            System.out.println(" + Critical Monitoring Tasks Created: " + summary.getMonitoringTasksCreated());
            System.out.println(" = Total Care Tasks Generated:        " + summary.getTotalTasksGenerated());
            if (!summary.getLowStockAlerts().isEmpty()) {
                System.out.println("\n[!] Low-Stock Inventory Alerts Detected (" + summary.getLowStockAlerts().size() + "):");
                for (String alert : summary.getLowStockAlerts()) {
                    System.out.println("   - " + alert);
                }
            } else {
                System.out.println("\n[OK] All medicine stocks are within safe operational limits (<= 200 units).");
            }
        } catch (Exception e) {
            System.out.println("(!) Automation run encountered error: " + e.getMessage());
        }
        ConsoleIO.pause();
    }
}