package com.faunacare.faunacare360.ui;

import com.faunacare.faunacare360.model.*;
import com.faunacare.faunacare360.exception.InputAbortedException;
import com.faunacare.faunacare360.security.SessionManager;
import com.faunacare.faunacare360.service.VeterinaryService;
import com.faunacare.faunacare360.util.ConsoleIO;
import com.faunacare.faunacare360.util.TablePrinter;
import com.faunacare.faunacare360.util.UITheme;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VeterinaryUI {
    private final VeterinaryService vetService = new VeterinaryService();

    public void displayDashboard() {
        while (true) {
            System.out.println("\n--------------------------------------------------------------------");
            System.out.println("-                       VETERINARY DASHBOARD                       -");
            System.out.println("--------------------------------------------------------------------");
            System.out.println("-  [1] View Animals               [7] View Prescriptions           -");
            System.out.println("-  [2] Search Animal              [8] Schedule Follow-Up           -");
            System.out.println("-  [3] Record Medical Exam        [9] View Upcoming Checkups       -");
            System.out.println("-  [4] View Medical History      [10] Review Caretaker Observ.     -");
            System.out.println("-  [5] Record Diagnosis          [11] View Medical Reports         -");
            System.out.println("-  [6] Create Prescription       [12] Change My Password           -");
            System.out.println("-  [13] AI Clinical Assistant    [0] Logout                        -");
            System.out.println("--------------------------------------------------------------------");

            try {
                int choice = ConsoleIO.readInt("Enter your choice", 0, 13);
                switch (choice) {
                    case 1, 2 -> searchAnimal();
                    case 3, 5 -> recordExam();
                    case 4 -> viewMedicalHistory();
                    case 6 -> createPrescription();
                    case 7 -> viewPrescriptions();
                    case 8 -> scheduleFollowUp();
                    case 9 -> viewAppointments();
                    case 10 -> reviewObservations();
                    case 11 -> viewReports();
                    case 12 -> changeOwnPassword();
                    case 13 -> new AiAssistantUI().displayMenu();
                    case 0 -> {
                        SessionManager.clearSession();
                        System.out.println(">> Logged out.");
                        return;
                    }
                }
            } catch (InputAbortedException e) {
                System.out.println("\n>> Operation cancelled. Returning to Veterinary Dashboard.");
            }
        }
    }

    private void searchAnimal() {
        String code = ConsoleIO.readString("Enter Animal Identifier", true);
        Animal a = vetService.findAnimal(code);
        if (a == null) {
            System.out.println("(!) Animal record not found.");
        } else {
            System.out.println("\n>> Record: " + a.getIdentifierCode() + " | " + a.getName() + " (" + a.getSpeciesName() + ")");
            System.out.println("   Health Status: " + a.getHealthStatus());
            System.out.println("   Enclosure: " + a.getEnclosureCode());
        }
        ConsoleIO.pause();
    }

    private void recordExam() {
        String code = ConsoleIO.readString("Animal Identifier", true);
        Animal a = vetService.findAnimal(code);
        if (a == null) {
            System.out.println("(!) Animal not found.");
            ConsoleIO.pause();
            return;
        }

        String symptoms = ConsoleIO.readString("Presented Symptoms", true);
        String obs = ConsoleIO.readString("Clinical Observations", true);
        String diagnosis = ConsoleIO.readString("Diagnosis", true);
        String treatment = ConsoleIO.readString("Treatment Recommendations", true);

        System.out.println("Select Status: [1] HEALTHY [2] MONITORING [3] UNDER_TREATMENT [4] CRITICAL [5] QUARANTINE");
        int st = ConsoleIO.readInt("Choice", 1, 5);
        HealthStatus status = HealthStatus.values()[st - 1];

        MedicalExamination me = new MedicalExamination();
        me.setAnimalId(a.getAnimalId());
        me.setSymptoms(symptoms);
        me.setClinicalObservations(obs);
        me.setDiagnosis(diagnosis);
        me.setTreatmentPlan(treatment);
        me.setAssignedHealthStatus(status.name());

        vetService.recordExamination(me);
        System.out.println(">> Examination and health status recorded.");
        ConsoleIO.pause();
    }

    private void viewMedicalHistory() {
        String code = ConsoleIO.readString("Animal Identifier", true);
        Animal a = vetService.findAnimal(code);
        if (a == null) {
            System.out.println("(!) Animal not found.");
            ConsoleIO.pause();
            return;
        }

        List<MedicalExamination> history = vetService.getAnimalHistory(a.getAnimalId());
        String[] headers = {"Exam ID", "Diagnosis", "Symptoms", "Status Assigned", "Treatment Plan"};
        List<String[]> rows = new ArrayList<>();
        for (MedicalExamination e : history) {
            rows.add(new String[]{String.valueOf(e.getExamId()), e.getDiagnosis(), e.getSymptoms(), e.getAssignedHealthStatus(), e.getTreatmentPlan()});
        }
        System.out.println("\n--- [CLINICAL HISTORY FOR " + a.getName() + "] ---");
        TablePrinter.print(headers, rows);
        ConsoleIO.pause();
    }

    private void createPrescription() {
        String code = ConsoleIO.readString("Animal Identifier", true);
        Animal a = vetService.findAnimal(code);
        if (a == null) {
            System.out.println("(!) Animal not found.");
            ConsoleIO.pause();
            return;
        }

        int medId = ConsoleIO.readInt("Medicine ID", 1, 99999);
        BigDecimal qty = ConsoleIO.readBigDecimal("Total Prescribed Quantity", new BigDecimal("0.01"));

        String dosage = ConsoleIO.readString("Dosage (e.g. 50mg)", true);
        String route = ConsoleIO.readString("Route (e.g. ORAL, INJECTION)", true);
        String freq = ConsoleIO.readString("Frequency (e.g. Twice Daily)", true);
        int days = ConsoleIO.readInt("Duration (Days)", 1, 365);
        String inst = ConsoleIO.readString("Instructions for Caretaker", true);

        Prescription p = new Prescription();
        p.setAnimalId(a.getAnimalId());
        p.setMedicineId(medId);
        p.setDosage(dosage);
        p.setRoute(route);
        p.setFrequency(freq);
        p.setDurationDays(days);
        p.setQuantityPrescribed(qty);
        p.setInstructions(inst);

        try {
            vetService.prescribeMedicine(p);
            System.out.println(">> Prescription recorded and stock dispensed.");
        } catch (Exception e) {
            System.out.println("(!) Prescription was not recorded: " + e.getMessage());
        }
        ConsoleIO.pause();
    }

    private void viewPrescriptions() {
        String code = ConsoleIO.readString("Animal Identifier", true);
        Animal a = vetService.findAnimal(code);
        if (a == null) {
            System.out.println("(!) Animal not found.");
            ConsoleIO.pause();
            return;
        }

        List<Prescription> list = vetService.getAnimalPrescriptions(a.getAnimalId());
        String[] headers = {"ID", "Medicine", "Dosage", "Route", "Frequency", "Prescribed Qty", "Status"};
        List<String[]> rows = new ArrayList<>();
        for (Prescription p : list) {
            rows.add(new String[]{String.valueOf(p.getPrescriptionId()), p.getMedicineName(), p.getDosage(), p.getRoute(), p.getFrequency(), p.getQuantityPrescribed().toString(), p.getStatus()});
        }
        TablePrinter.print(headers, rows);
        ConsoleIO.pause();
    }

    private void scheduleFollowUp() {
        String code = ConsoleIO.readString("Animal Identifier", true);
        Animal a = vetService.findAnimal(code);
        if (a == null) {
            System.out.println("(!) Animal not found.");
            ConsoleIO.pause();
            return;
        }

        LocalDate date = ConsoleIO.readDate("Scheduled Follow-up Date", false);
        String reason = ConsoleIO.readString("Clinical Reason", true);

        Appointment app = new Appointment();
        app.setAnimalId(a.getAnimalId());
        app.setScheduledDate(date);
        app.setReason(reason);

        vetService.scheduleFollowUp(app);
        System.out.println(">> Follow-up examination scheduled.");
        ConsoleIO.pause();
    }

    private void viewAppointments() {
        List<Appointment> apps = vetService.getUpcomingCheckups();
        String[] headers = {"Appt ID", "Animal ID", "Scheduled Date", "Reason", "Status"};
        List<String[]> rows = new ArrayList<>();
        for (Appointment a : apps) {
            rows.add(new String[]{String.valueOf(a.getAppointmentId()), String.valueOf(a.getAnimalId()), a.getScheduledDate().toString(), a.getReason(), a.getStatus()});
        }
        TablePrinter.print(headers, rows);
        ConsoleIO.pause();
    }

    private void reviewObservations() {
        List<Observation> obs = vetService.getObservations(false);
        String[] headers = {"Obs ID", "Animal", "Category", "Urgent", "Description"};
        List<String[]> rows = new ArrayList<>();
        for (Observation o : obs) {
            rows.add(new String[]{String.valueOf(o.getObservationId()), o.getAnimalIdent(), o.getCategory(), o.isUrgent() ? "YES" : "NO", o.getDescription()});
        }
        System.out.println("\n--- [CARETAKER OBSERVATIONS FEED] ---");
        TablePrinter.print(headers, rows);
        ConsoleIO.pause();
    }

    private void viewReports() {
        System.out.println("\n>> All medical examinations and prescriptions are persistently synchronized in PostgreSQL.");
        ConsoleIO.pause();
    }

    private void changeOwnPassword() {
        System.out.println("\n--- [Change My Password] ---");
        String newPass = ConsoleIO.readPassword("Enter New Password");
        try {
            vetService.changeOwnPassword(newPass);
            System.out.println(">> Password changed successfully.");
        } catch (Exception e) {
            System.out.println("(!) Error: " + e.getMessage());
        }
        ConsoleIO.pause();
    }
}
