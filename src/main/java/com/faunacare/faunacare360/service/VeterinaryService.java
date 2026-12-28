package com.faunacare.faunacare360.service;

import com.faunacare.faunacare360.dao.AdminDao;
import com.faunacare.faunacare360.dao.AnimalDao;
import com.faunacare.faunacare360.dao.CaretakerDao;
import com.faunacare.faunacare360.dao.InventoryDao;
import com.faunacare.faunacare360.dao.UserDao;
import com.faunacare.faunacare360.dao.VeterinaryDao;
import com.faunacare.faunacare360.exception.InsufficientStockException;
import com.faunacare.faunacare360.model.*;
import com.faunacare.faunacare360.security.SessionManager;

import java.util.List;

public class VeterinaryService {
    private final VeterinaryDao vetDao = new VeterinaryDao();
    private final AnimalDao animalDao = new AnimalDao();
    private final InventoryDao inventoryDao = new InventoryDao();
    private final CaretakerDao caretakerDao = new CaretakerDao();
    private final AdminDao adminDao = new AdminDao();
    private final TaskAutomationService automationService = new TaskAutomationService();

    public Animal findAnimal(String code) {
        return animalDao.findByIdentifier(code);
    }

    public void recordExamination(MedicalExamination exam) {
        SessionManager.assertRole(Role.VETERINARY);
        exam.setVeterinarianId(SessionManager.getCurrentUser().getUserId());
        vetDao.recordExamination(exam);
        adminDao.logAudit(SessionManager.getCurrentUser().getUserId(), "EXAMINATION", "ANIMAL", String.valueOf(exam.getAnimalId()), "Completed clinical examination");
    }

    public List<MedicalExamination> getAnimalHistory(int animalId) {
        return vetDao.findHistoryByAnimal(animalId);
    }

    public boolean checkMedicineAvailability(int medicineId, java.math.BigDecimal qty) {
        Medicine m = inventoryDao.findById(medicineId);
        return m != null && m.getCurrentStock().compareTo(qty) >= 0;
    }

    public void prescribeMedicine(Prescription p) throws InsufficientStockException {
        SessionManager.assertRole(Role.VETERINARY);
        p.setVeterinarianId(SessionManager.getCurrentUser().getUserId());
        vetDao.createPrescriptionAndDispense(p, "Dispensed for prescription " + p.getPrescriptionId());
        adminDao.logAudit(SessionManager.getCurrentUser().getUserId(), "PRESCRIPTION", "ANIMAL", String.valueOf(p.getAnimalId()), "Prescribed " + p.getQuantityPrescribed());

        // Automated Task Generation: Create daily MEDICATION_ADMIN care tasks for caretakers
        Medicine med = inventoryDao.findById(p.getMedicineId());
        String medName = med != null ? med.getName() : "Medication #" + p.getMedicineId();
        automationService.autoGeneratePrescriptionTasks(p, String.valueOf(p.getAnimalId()), medName);
    }

    public List<Prescription> getAnimalPrescriptions(int animalId) {
        return vetDao.findPrescriptionsByAnimal(animalId);
    }

    public void scheduleFollowUp(Appointment app) {
        SessionManager.assertRole(Role.VETERINARY);
        app.setVeterinarianId(SessionManager.getCurrentUser().getUserId());
        vetDao.scheduleAppointment(app);
    }

    public List<Appointment> getUpcomingCheckups() {
        return vetDao.findUpcomingAppointments();
    }

    public List<Observation> getObservations(boolean onlyUrgent) {
        return caretakerDao.findObservations(onlyUrgent);
    }

    public void changeOwnPassword(String newRawPassword) {
        SessionManager.assertRole(Role.VETERINARY);
        User current = SessionManager.getCurrentUser();
        String hash = com.faunacare.faunacare360.security.PasswordHasher.hash(newRawPassword);
        new UserDao().resetPassword(current.getUserId(), hash);
        adminDao.logAudit(current.getUserId(), "PASSWORD_CHANGE", "USER", current.getUsername(), "Veterinarian changed own password");
    }
}
