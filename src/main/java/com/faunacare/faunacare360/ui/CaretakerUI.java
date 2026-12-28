package com.faunacare.faunacare360.ui;

import com.faunacare.faunacare360.model.*;
import com.faunacare.faunacare360.exception.InputAbortedException;
import com.faunacare.faunacare360.security.SessionManager;
import com.faunacare.faunacare360.service.CaretakerService;
import com.faunacare.faunacare360.util.ConsoleIO;
import com.faunacare.faunacare360.util.TablePrinter;
import com.faunacare.faunacare360.util.UITheme;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CaretakerUI {
    private final CaretakerService caretakerService = new CaretakerService();

    public void displayDashboard() {
        while (true) {
            System.out.println("\n--------------------------------------------------------------------");
            System.out.println("-             ANIMAL CARETAKER / ZOOKEEPER DASHBOARD               -");
            System.out.println("--------------------------------------------------------------------");
            System.out.println("-  [1] View Assigned Animals       [5] Record Animal Observation   -");
            System.out.println("-  [2] View Today's Care Schedule  [6] View Assigned Care Tasks    -");
            System.out.println("-  [3] View Animal Details         [7] Mark Care Task as Completed -");
            System.out.println("-  [4] Record Feeding Activity     [8] View Care Instructions      -");
            System.out.println("-                                 [9] Change My Password          -");
            System.out.println("-  [0] Logout                                                      -");
            System.out.println("--------------------------------------------------------------------");

            try {
                int choice = ConsoleIO.readInt("Enter your choice", 0, 9);
                switch (choice) {
                    case 1, 2, 6, 8 -> viewSchedule();
                    case 3 -> viewAnimal();
                    case 4 -> recordFeeding();
                    case 5 -> recordObservation();
                    case 7 -> completeTask();
                    case 9 -> changeOwnPassword();
                    case 0 -> {
                        SessionManager.clearSession();
                        System.out.println(">> Logged out.");
                        return;
                    }
                }
            } catch (InputAbortedException e) {
                System.out.println("\n>> Operation cancelled. Returning to Caretaker Dashboard.");
            }
        }
    }

    private void viewSchedule() {
        List<CareTask> tasks = caretakerService.getMySchedule();
        String[] headers = {"Task ID", "Animal", "Task Type", "Priority", "Date", "Status", "Instructions"};
        List<String[]> rows = new ArrayList<>();
        for (CareTask t : tasks) {
            rows.add(new String[]{
                    String.valueOf(t.getTaskId()), t.getAnimalIdent(), t.getTaskType(),
                    t.getPriority(), t.getScheduledFor().toString(), t.getStatus().name(), t.getInstructions()
            });
        }
        System.out.println("\n--- [CARE SCHEDULE] ---");
        TablePrinter.print(headers, rows);
        ConsoleIO.pause();
    }

    private void viewAnimal() {
        String code = ConsoleIO.readString("Animal Identifier", true);
        Animal a = caretakerService.getAnimalDetails(code);
        if (a == null) {
            System.out.println("(!) Animal not found.");
        } else {
            System.out.println("\n>> Animal: " + a.getIdentifierCode() + " | " + a.getName() + " (" + a.getSpeciesName() + ")");
            System.out.println("   Enclosure: " + a.getEnclosureCode() + " | Health: " + a.getHealthStatus());
            System.out.println("   Notes: " + (a.getSpecialNotes() != null ? a.getSpecialNotes() : "None"));
        }
        ConsoleIO.pause();
    }

    private void recordFeeding() {
        String code = ConsoleIO.readString("Animal Identifier", true);
        Animal a = caretakerService.getAnimalDetails(code);
        if (a == null) {
            System.out.println("(!) Animal not found.");
            ConsoleIO.pause();
            return;
        }

        String item = ConsoleIO.readString("Food Item", true);
        BigDecimal qty = ConsoleIO.readBigDecimal("Quantity Fed", new BigDecimal("0.01"));
        String unit = ConsoleIO.readString("Unit (kg, g, pieces)", true);

        System.out.println("Appetite: [1] NORMAL [2] INCREASED [3] REDUCED [4] REFUSED");
        int appChoice = ConsoleIO.readInt("Select", 1, 4);
        String appetite = switch (appChoice) {
            case 2 -> "INCREASED";
            case 3 -> "REDUCED";
            case 4 -> "REFUSED";
            default -> "NORMAL";
        };

        FeedingRecord fr = new FeedingRecord();
        fr.setAnimalId(a.getAnimalId());
        fr.setFoodItem(item);
        fr.setQuantity(qty);
        fr.setUnit(unit);
        fr.setAppetiteStatus(appetite);
        fr.setNotes(ConsoleIO.readString("Notes", false));

        caretakerService.recordFeeding(fr);
        System.out.println(">> Feeding record logged.");
        ConsoleIO.pause();
    }

    private void recordObservation() {
        String code = ConsoleIO.readString("Animal Identifier", true);
        Animal a = caretakerService.getAnimalDetails(code);
        if (a == null) {
            System.out.println("(!) Animal not found.");
            ConsoleIO.pause();
            return;
        }

        System.out.println("Category: [1] BEHAVIOR [2] APPETITE [3] MOBILITY [4] INJURY [5] STOOL_URINE [6] OTHER");
        int catChoice = ConsoleIO.readInt("Select", 1, 6);
        String cat = switch (catChoice) {
            case 1 -> "BEHAVIOR";
            case 2 -> "APPETITE";
            case 3 -> "MOBILITY";
            case 4 -> "INJURY";
            case 5 -> "STOOL_URINE";
            default -> "OTHER";
        };

        String desc = ConsoleIO.readString("Observation Details", true);
        boolean urgent = ConsoleIO.readConfirmation("Mark as URGENT for immediate Veterinary Review?");

        Observation o = new Observation();
        o.setAnimalId(a.getAnimalId());
        o.setCategory(cat);
        o.setDescription(desc);
        o.setUrgent(urgent);

        caretakerService.reportObservation(o);
        System.out.println(">> Health observation dispatched to veterinary review.");
        ConsoleIO.pause();
    }

    private void completeTask() {
        int taskId = ConsoleIO.readInt("Care Task ID to complete", 1, 99999);
        String notes = ConsoleIO.readString("Completion Summary Notes", true);
        if (caretakerService.markTaskDone(taskId, notes)) {
            System.out.println(">> Task marked as completed.");
        } else {
            System.out.println("(!) No pending task with that ID is assigned to you or available for claiming.");
        }
        ConsoleIO.pause();
    }

    private void changeOwnPassword() {
        System.out.println("\n--- [Change My Password] ---");
        String newPass = ConsoleIO.readPassword("Enter New Password");
        try {
            caretakerService.changeOwnPassword(newPass);
            System.out.println(">> Password changed successfully.");
        } catch (Exception e) {
            System.out.println("(!) Error: " + e.getMessage());
        }
        ConsoleIO.pause();
    }
}
