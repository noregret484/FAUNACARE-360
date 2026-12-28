package com.faunacare.faunacare360.service;

import com.faunacare.faunacare360.dao.*;
import com.faunacare.faunacare360.model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Intelligent Task Automation Engine for FaunaCare 360.
 * Automatically schedules daily care routines, translates clinical prescriptions into
 * caretaker administration tasks, triages urgent observations into emergency vet appointments,
 * and monitors critical inventory thresholds.
 */
public class TaskAutomationService {
    private final AnimalDao animalDao = new AnimalDao();
    private final CaretakerDao caretakerDao = new CaretakerDao();
    private final VeterinaryDao vetDao = new VeterinaryDao();
    private final InventoryDao inventoryDao = new InventoryDao();
    private final UserDao userDao = new UserDao();
    private final AdminDao adminDao = new AdminDao();

    public static class AutomationSummary {
        private int feedingTasksCreated = 0;
        private int cleaningTasksCreated = 0;
        private int monitoringTasksCreated = 0;
        private int medicationTasksCreated = 0;
        private int appointmentsAutoScheduled = 0;
        private List<String> lowStockAlerts = new ArrayList<>();

        public int getFeedingTasksCreated() { return feedingTasksCreated; }
        public int getCleaningTasksCreated() { return cleaningTasksCreated; }
        public int getMonitoringTasksCreated() { return monitoringTasksCreated; }
        public int getMedicationTasksCreated() { return medicationTasksCreated; }
        public int getAppointmentsAutoScheduled() { return appointmentsAutoScheduled; }
        public List<String> getLowStockAlerts() { return lowStockAlerts; }

        public int getTotalTasksGenerated() {
            return feedingTasksCreated + cleaningTasksCreated + monitoringTasksCreated + medicationTasksCreated;
        }
    }

    /**
     * Executes the daily automated operations batch:
     * 1. Auto-assigns daily feeding tasks for every active animal.
     * 2. Auto-assigns enclosure cleaning tasks.
     * 3. Auto-schedules high-priority monitoring checks for animals under medical care.
     * 4. Scans inventory for low stock alerts.
     */
    public AutomationSummary runDailyTaskAutomation(int triggeringUserId) {
        AutomationSummary summary = new AutomationSummary();
        LocalDate today = LocalDate.now();

        List<Animal> animals = animalDao.findAll(false);
        List<User> caretakers = userDao.findAll().stream()
                .filter(u -> u.getRole() == Role.CARETAKER && u.isActive())
                .toList();

        int caretakerIndex = 0;

        for (Animal a : animals) {
            Integer assignedCaretaker = caretakers.isEmpty() ? null : caretakers.get(caretakerIndex % caretakers.size()).getUserId();

            // 1. Automated Feeding Task
            if (!caretakerDao.taskExists(a.getAnimalId(), "FEEDING", today)) {
                CareTask feeding = new CareTask();
                feeding.setAnimalId(a.getAnimalId());
                feeding.setAssignedCaretakerId(assignedCaretaker);
                feeding.setTaskType("FEEDING");
                feeding.setPriority("MEDIUM");
                feeding.setScheduledFor(today);
                feeding.setInstructions("Routine daily feeding and fresh water replenishment for " + a.getName() + " (" + a.getSpeciesName() + ")");
                feeding.setStatus(TaskStatus.PENDING);
                caretakerDao.createCareTask(feeding);
                summary.feedingTasksCreated++;
            }

            // 2. Automated Habitat Sanitation & Enclosure Cleaning
            if (a.getEnclosureId() != null && !caretakerDao.taskExists(a.getAnimalId(), "ENCLOSURE_CLEANING", today)) {
                CareTask cleaning = new CareTask();
                cleaning.setAnimalId(a.getAnimalId());
                cleaning.setAssignedCaretakerId(assignedCaretaker);
                cleaning.setTaskType("ENCLOSURE_CLEANING");
                cleaning.setPriority("MEDIUM");
                cleaning.setScheduledFor(today);
                cleaning.setInstructions("Sanitize habitat, inspect perimeter integrity, and clean water pools for enclosure " + a.getEnclosureCode());
                cleaning.setStatus(TaskStatus.PENDING);
                caretakerDao.createCareTask(cleaning);
                summary.cleaningTasksCreated++;
            }

            // 3. Automated Monitoring Task for Critical / Under-Treatment Animals
            if (a.getHealthStatus() == HealthStatus.UNDER_TREATMENT || a.getHealthStatus() == HealthStatus.CRITICAL || a.getHealthStatus() == HealthStatus.MONITORING) {
                if (!caretakerDao.taskExists(a.getAnimalId(), "OBSERVATION", today)) {
                    CareTask monitor = new CareTask();
                    monitor.setAnimalId(a.getAnimalId());
                    monitor.setAssignedCaretakerId(assignedCaretaker);
                    monitor.setTaskType("OBSERVATION");
                    monitor.setPriority(a.getHealthStatus() == HealthStatus.CRITICAL ? "URGENT" : "HIGH");
                    monitor.setScheduledFor(today);
                    monitor.setInstructions("Intensive clinical monitoring: Log mobility, feed intake, and physical signs for " + a.getName() + " [Status: " + a.getHealthStatus() + "]");
                    monitor.setStatus(TaskStatus.PENDING);
                    caretakerDao.createCareTask(monitor);
                    summary.monitoringTasksCreated++;
                }
            }

            caretakerIndex++;
        }

        // 4. Scan Inventory for Low Stock Warnings
        List<Medicine> lowStock = inventoryDao.findLowStockMedicines();
        for (Medicine m : lowStock) {
            summary.lowStockAlerts.add(String.format("MED-%d: %s | Current: %s %s (Threshold: %s)",
                    m.getMedicineId(), m.getName(), m.getCurrentStock(), m.getUnit(), m.getReorderThreshold()));
        }

        adminDao.logAudit(triggeringUserId, "AUTOMATION", "CARE_TASKS", "BATCH_JOB",
                "Daily automation run completed: " + summary.getTotalTasksGenerated() + " tasks scheduled, " + summary.getLowStockAlerts().size() + " stock alerts.");

        return summary;
    }

    /**
     * Automated Prescription Pipeline:
     * When a veterinarian writes a prescription, automatically creates daily MEDICATION_ADMIN
     * tasks for the duration of the prescription regimen.
     */
    public int autoGeneratePrescriptionTasks(Prescription p, String animalIdent, String medicineName) {
        int duration = p.getDurationDays();
        if (duration <= 0) duration = 1;

        LocalDate startDate = LocalDate.now();
        int tasksCreated = 0;

        for (int i = 0; i < duration; i++) {
            LocalDate taskDate = startDate.plusDays(i);
            CareTask medTask = new CareTask();
            medTask.setAnimalId(p.getAnimalId());
            medTask.setAssignedCaretakerId(null); // Unassigned; available for on-duty caretaker
            medTask.setTaskType("MEDICATION_ADMIN");
            medTask.setPriority("HIGH");
            medTask.setScheduledFor(taskDate);
            medTask.setInstructions(String.format("Day %d/%d: Administer %s (%s) via %s route. Frequency: %s. Notes: %s",
                    (i + 1), duration, medicineName, p.getDosage(), p.getRoute(), p.getFrequency(), p.getInstructions()));
            medTask.setStatus(TaskStatus.PENDING);
            caretakerDao.createCareTask(medTask);
            tasksCreated++;
        }

        adminDao.logAudit(p.getVeterinarianId(), "AUTOMATION", "CARE_TASKS", animalIdent,
                "Auto-generated " + tasksCreated + " daily medication administration care tasks for " + medicineName);

        return tasksCreated;
    }

    /**
     * Automated Triage Engine:
     * When an urgent observation is submitted, automatically:
     * 1. Escalates animal status from HEALTHY to MONITORING (or UNDER_TREATMENT).
     * 2. Auto-schedules an emergency veterinary checkup appointment.
     * 3. Creates an urgent follow-up observation care task.
     */
    public boolean autoTriageUrgentObservation(Observation obs, int triggeringUserId) {
        if (!obs.isUrgent()) {
            return false;
        }

        Animal animal = animalDao.findByIdentifier(obs.getAnimalIdent());
        if (animal == null) {
            return false;
        }

        // 1. Auto-escalate health status if healthy
        if (animal.getHealthStatus() == HealthStatus.HEALTHY) {
            animalDao.updateHealthStatus(animal.getAnimalId(), HealthStatus.MONITORING);
        }

        // 2. Find an active veterinarian to assign emergency checkup
        List<User> vets = userDao.findAll().stream()
                .filter(u -> u.getRole() == Role.VETERINARY && u.isActive())
                .toList();

        if (!vets.isEmpty()) {
            Appointment app = new Appointment();
            app.setAnimalId(animal.getAnimalId());
            app.setVeterinarianId(vets.get(0).getUserId());
            app.setScheduledDate(LocalDate.now().plusDays(1));
            app.setReason("[AUTO-TRIAGE URGENT ALERT] Caretaker reported urgent " + obs.getCategory() + ": " + obs.getDescription());
            vetDao.scheduleAppointment(app);
        }

        // 3. Create immediate high-priority observation task
        CareTask followUp = new CareTask();
        followUp.setAnimalId(animal.getAnimalId());
        followUp.setTaskType("OBSERVATION");
        followUp.setPriority("URGENT");
        followUp.setScheduledFor(LocalDate.now());
        followUp.setInstructions("[EMERGENCY OBSERVATION] Monitor symptoms closely: " + obs.getDescription());
        followUp.setStatus(TaskStatus.PENDING);
        caretakerDao.createCareTask(followUp);

        adminDao.logAudit(triggeringUserId, "AUTO_TRIAGE", "EMERGENCY", obs.getAnimalIdent(),
                "Urgent observation triggered automated status escalation, emergency vet appointment, and urgent care task.");

        return true;
    }
}
