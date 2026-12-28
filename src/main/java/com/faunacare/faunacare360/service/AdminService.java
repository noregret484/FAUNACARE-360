package com.faunacare.faunacare360.service;

import com.faunacare.faunacare360.dao.AdminDao;
import com.faunacare.faunacare360.dao.AnimalDao;
import com.faunacare.faunacare360.dao.InventoryDao;
import com.faunacare.faunacare360.dao.UserDao;
import com.faunacare.faunacare360.exception.InsufficientStockException;
import com.faunacare.faunacare360.model.*;
import com.faunacare.faunacare360.security.PasswordHasher;
import com.faunacare.faunacare360.security.SessionManager;

import java.math.BigDecimal;
import java.util.List;

public class AdminService {
    private final AnimalDao animalDao = new AnimalDao();
    private final AdminDao adminDao = new AdminDao();
    private final UserDao userDao = new UserDao();
    private final InventoryDao inventoryDao = new InventoryDao();
    private final TaskAutomationService automationService = new TaskAutomationService();

    public static void validateName(String name, String fieldName) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank.");
        }
        String trimmed = name.trim();
        if (trimmed.matches(".*\\d.*")) {
            throw new IllegalArgumentException(fieldName + " cannot contain numbers (e.g. '.123').");
        }
        if (!trimmed.matches("^[a-zA-Z]+([ '-][a-zA-Z]+)*$")) {
            throw new IllegalArgumentException(fieldName + " cannot contain special characters. Letters only.");
        }
        if (trimmed.length() < 2 || trimmed.length() > 60) {
            throw new IllegalArgumentException(fieldName + " length must be between 2 and 60 characters.");
        }
    }

    public static void validateUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be blank.");
        }
        String trimmed = username.trim();
        if (trimmed.matches(".*\\d.*")) {
            throw new IllegalArgumentException("Username cannot contain numbers.");
        }
        if (trimmed.length() < 3 || trimmed.length() > 30) {
            throw new IllegalArgumentException("Username length must be between 3 and 30 characters.");
        }
        if (!trimmed.matches("^[a-zA-Z][a-zA-Z._-]{1,28}[a-zA-Z]$")) {
            throw new IllegalArgumentException("Username must start and end with a letter, and contain only letters, dots, underscores, or hyphens.");
        }
    }

    public void registerAnimal(Animal a) {
        SessionManager.assertRole(Role.ADMINISTRATOR);
        validateName(a.getName(), "Animal name");
        animalDao.createAnimal(a);
        adminDao.logAudit(SessionManager.getCurrentUser().getUserId(), "CREATE", "ANIMAL", a.getIdentifierCode(), "Registered animal " + a.getName());
    }

    public List<Animal> getAllAnimals(boolean includeArchived) {
        return animalDao.findAll(includeArchived);
    }

    public Animal findAnimalByCode(String code) {
        return animalDao.findByIdentifier(code);
    }

    public void updateAnimal(Animal a) {
        SessionManager.assertRole(Role.ADMINISTRATOR);
        validateName(a.getName(), "Animal name");
        animalDao.updateAnimal(a);
        adminDao.logAudit(SessionManager.getCurrentUser().getUserId(), "UPDATE", "ANIMAL", a.getIdentifierCode(), "Updated animal details");
    }

    public void archiveAnimal(int animalId, String code) {
        SessionManager.assertRole(Role.ADMINISTRATOR);
        animalDao.archiveAnimal(animalId);
        adminDao.logAudit(SessionManager.getCurrentUser().getUserId(), "ARCHIVE", "ANIMAL", code, "Archived animal record");
    }

    public void addSpecies(Species s) {
        SessionManager.assertRole(Role.ADMINISTRATOR);
        validateName(s.getCommonName(), "Species common name");
        adminDao.createSpecies(s);
        adminDao.logAudit(SessionManager.getCurrentUser().getUserId(), "CREATE", "SPECIES", s.getCommonName(), "Registered new species");
    }

    public List<Species> getAllSpecies() {
        return adminDao.findAllSpecies();
    }

    public void addEnclosure(Enclosure e) {
        SessionManager.assertRole(Role.ADMINISTRATOR);
        validateName(e.getName(), "Enclosure name");
        adminDao.createEnclosure(e);
        adminDao.logAudit(SessionManager.getCurrentUser().getUserId(), "CREATE", "ENCLOSURE", e.getEnclosureCode(), "Created new enclosure");
    }

    public List<Enclosure> getAllEnclosures() {
        return adminDao.findAllEnclosures();
    }

    public void createStaff(User user, String rawPassword) {
        SessionManager.assertRole(Role.ADMINISTRATOR);
        validateUsername(user.getUsername());
        validateName(user.getFullName(), "Staff full name");
        user.setPasswordHash(PasswordHasher.hash(rawPassword));
        userDao.createUser(user);
        adminDao.logAudit(SessionManager.getCurrentUser().getUserId(), "CREATE", "USER", user.getUsername(), "Staff account provisioned");
    }

    public List<User> getAllStaff() {
        SessionManager.assertRole(Role.ADMINISTRATOR);
        return userDao.findAll();
    }

    public List<User> getPasswordResetStaff() {
        SessionManager.assertRole(Role.ADMINISTRATOR);
        return userDao.findAll().stream()
                .filter(user -> user.getRole() == Role.VETERINARY || user.getRole() == Role.CARETAKER)
                .toList();
    }

    public void toggleStaffStatus(int userId, boolean isActive) {
        SessionManager.assertRole(Role.ADMINISTRATOR);
        if (userId == SessionManager.getCurrentUser().getUserId() && !isActive) {
            throw new IllegalArgumentException("Cannot deactivate your own active session account.");
        }
        userDao.updateStatus(userId, isActive);
        adminDao.logAudit(SessionManager.getCurrentUser().getUserId(), "STATUS_CHANGE", "USER", String.valueOf(userId), "Status updated to " + isActive);
    }

    public void restockMedicine(int medicineId, BigDecimal quantity, String reason) throws InsufficientStockException {
        SessionManager.assertRole(Role.ADMINISTRATOR);
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Restock quantity must be positive.");
        }
        Medicine med = inventoryDao.findById(medicineId);
        if (med == null) {
            throw new IllegalArgumentException("Medicine record not found for ID: " + medicineId);
        }
        BigDecimal projected = med.getCurrentStock().add(quantity);
        if (projected.compareTo(Medicine.MAX_STOCK) > 0) {
            BigDecimal maxAddable = Medicine.MAX_STOCK.subtract(med.getCurrentStock());
            if (maxAddable.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Restock rejected: Medicine is already at the maximum capacity limit of " 
                        + Medicine.MAX_STOCK + " units.");
            }
            throw new IllegalArgumentException(String.format(
                    "Restock rejected: Adding %s would bring total stock to %s, which exceeds maximum limit of %s units (Current stock: %s, Max allowable addition: %s).",
                    quantity, projected, Medicine.MAX_STOCK, med.getCurrentStock(), maxAddable
            ));
        }
        inventoryDao.adjustStockWithLedger(medicineId, quantity, "RESTOCK", SessionManager.getCurrentUser().getUserId(), reason);
        adminDao.logAudit(SessionManager.getCurrentUser().getUserId(), "RESTOCK", "MEDICINE", String.valueOf(medicineId), "Restocked quantity " + quantity);
    }

    public List<Medicine> getLowStockMedicines() {
        return inventoryDao.findLowStockMedicines();
    }

    public List<Medicine> getAllMedicines() {
        return inventoryDao.findAllMedicines();
    }

    public void updateStaffPassword(int userId, String newRawPassword) {
        SessionManager.assertRole(Role.ADMINISTRATOR);
        User target = userDao.findById(userId);
        if (target == null || (target.getRole() != Role.VETERINARY && target.getRole() != Role.CARETAKER)) {
            throw new IllegalArgumentException("Select an existing veterinarian or caretaker account.");
        }
        String hash = PasswordHasher.hash(newRawPassword);
        if (!userDao.resetPassword(userId, hash)) {
            throw new IllegalArgumentException("Staff account was not found.");
        }
        adminDao.logAudit(SessionManager.getCurrentUser().getUserId(), "PASSWORD_RESET", "USER", String.valueOf(userId), "Admin reset password for " + target.getRole() + " account " + target.getUsername());
    }

    public void changeOwnPassword(String newRawPassword) {
        User current = SessionManager.getCurrentUser();
        String hash = PasswordHasher.hash(newRawPassword);
        userDao.resetPassword(current.getUserId(), hash);
        adminDao.logAudit(current.getUserId(), "PASSWORD_CHANGE", "USER", current.getUsername(), "User changed own password");
    }

    public List<String[]> getAuditHistory(int limit) {
        SessionManager.assertRole(Role.ADMINISTRATOR);
        return adminDao.getAuditLogs(limit);
    }

    public TaskAutomationService.AutomationSummary runDailyTaskAutomation() {
        SessionManager.assertRole(Role.ADMINISTRATOR);
        return automationService.runDailyTaskAutomation(SessionManager.getCurrentUser().getUserId());
    }
}
