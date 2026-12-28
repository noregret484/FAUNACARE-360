package com.faunacare.faunacare360.service;

import com.faunacare.faunacare360.dao.AnimalDao;
import com.faunacare.faunacare360.dao.CaretakerDao;
import com.faunacare.faunacare360.model.Animal;
import com.faunacare.faunacare360.model.CareTask;
import com.faunacare.faunacare360.model.FeedingRecord;
import com.faunacare.faunacare360.model.Observation;
import com.faunacare.faunacare360.model.Role;
import com.faunacare.faunacare360.model.User;
import com.faunacare.faunacare360.security.SessionManager;

import java.util.List;

public class CaretakerService {
    private final CaretakerDao caretakerDao = new CaretakerDao();
    private final AnimalDao animalDao = new AnimalDao();
    private final TaskAutomationService automationService = new TaskAutomationService();

    public List<CareTask> getMySchedule() {
        SessionManager.assertRole(Role.CARETAKER);
        return caretakerDao.findTasksByCaretaker(SessionManager.getCurrentUser().getUserId());
    }

    public boolean markTaskDone(int taskId, String notes) {
        SessionManager.assertRole(Role.CARETAKER);
        return caretakerDao.completeTask(taskId, SessionManager.getCurrentUser().getUserId(), notes);
    }

    public void recordFeeding(FeedingRecord fr) {
        SessionManager.assertRole(Role.CARETAKER);
        fr.setCaretakerId(SessionManager.getCurrentUser().getUserId());
        caretakerDao.recordFeeding(fr);
    }

    public void reportObservation(Observation obs) {
        SessionManager.assertRole(Role.CARETAKER);
        obs.setCaretakerId(SessionManager.getCurrentUser().getUserId());
        caretakerDao.recordObservation(obs);

        // Automated Task Triage: If urgent, auto-escalate status and book emergency appointment
        if (obs.isUrgent()) {
            automationService.autoTriageUrgentObservation(obs, SessionManager.getCurrentUser().getUserId());
        }
    }

    public Animal getAnimalDetails(String identifier) {
        return animalDao.findByIdentifier(identifier);
    }

    public void changeOwnPassword(String newRawPassword) {
        SessionManager.assertRole(Role.CARETAKER);
        User current = SessionManager.getCurrentUser();
        String hash = com.faunacare.faunacare360.security.PasswordHasher.hash(newRawPassword);
        new com.faunacare.faunacare360.dao.UserDao().resetPassword(current.getUserId(), hash);
        new com.faunacare.faunacare360.dao.AdminDao().logAudit(current.getUserId(), "PASSWORD_CHANGE", "USER", current.getUsername(), "Caretaker changed own password");
    }
}
