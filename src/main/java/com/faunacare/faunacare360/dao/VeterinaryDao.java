package com.faunacare.faunacare360.dao;

import com.faunacare.faunacare360.config.DatabaseConfig;
import com.faunacare.faunacare360.exception.DatabaseOperationException;
import com.faunacare.faunacare360.exception.InsufficientStockException;
import com.faunacare.faunacare360.model.Appointment;
import com.faunacare.faunacare360.model.MedicalExamination;
import com.faunacare.faunacare360.model.Prescription;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class VeterinaryDao {

    public void recordExamination(MedicalExamination exam) {
        String examSql = "INSERT INTO medical_examinations (animal_id, veterinarian_id, symptoms, clinical_observations, diagnosis, treatment_plan, assigned_health_status) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String updateAnimalSql = "UPDATE animals SET health_status = ? WHERE animal_id = ?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(examSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, exam.getAnimalId());
                    ps.setInt(2, exam.getVeterinarianId());
                    ps.setString(3, exam.getSymptoms());
                    ps.setString(4, exam.getClinicalObservations());
                    ps.setString(5, exam.getDiagnosis());
                    ps.setString(6, exam.getTreatmentPlan());
                    ps.setString(7, exam.getAssignedHealthStatus());
                    ps.executeUpdate();
                }

                try (PreparedStatement psUpdate = conn.prepareStatement(updateAnimalSql)) {
                    psUpdate.setString(1, exam.getAssignedHealthStatus());
                    psUpdate.setInt(2, exam.getAnimalId());
                    psUpdate.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new DatabaseOperationException("Failed to commit medical exam: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Database connection failure during examination recording", e);
        }
    }

    public List<MedicalExamination> findHistoryByAnimal(int animalId) {
        List<MedicalExamination> list = new ArrayList<>();
        String sql = "SELECT exam_id, animal_id, veterinarian_id, exam_timestamp, symptoms, clinical_observations, diagnosis, treatment_plan, assigned_health_status " +
                     "FROM medical_examinations WHERE animal_id = ? ORDER BY exam_timestamp DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, animalId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MedicalExamination me = new MedicalExamination();
                    me.setExamId(rs.getInt("exam_id"));
                    me.setAnimalId(rs.getInt("animal_id"));
                    me.setVeterinarianId(rs.getInt("veterinarian_id"));
                    me.setSymptoms(rs.getString("symptoms"));
                    me.setClinicalObservations(rs.getString("clinical_observations"));
                    me.setDiagnosis(rs.getString("diagnosis"));
                    me.setTreatmentPlan(rs.getString("treatment_plan"));
                    me.setAssignedHealthStatus(rs.getString("assigned_health_status"));
                    list.add(me);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to retrieve medical history", e);
        }
        return list;
    }

    public void createPrescription(Prescription p) {
        String sql = "INSERT INTO prescriptions (animal_id, veterinarian_id, medicine_id, dosage, route, frequency, duration_days, quantity_prescribed, instructions) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getAnimalId());
            ps.setInt(2, p.getVeterinarianId());
            ps.setInt(3, p.getMedicineId());
            ps.setString(4, p.getDosage());
            ps.setString(5, p.getRoute());
            ps.setString(6, p.getFrequency());
            ps.setInt(7, p.getDurationDays());
            ps.setBigDecimal(8, p.getQuantityPrescribed());
            ps.setString(9, p.getInstructions());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to create prescription: " + e.getMessage(), e);
        }
    }

    public void createPrescriptionAndDispense(Prescription p, String reason) throws InsufficientStockException {
        String stockSql = "SELECT current_stock FROM medicines WHERE medicine_id = ? FOR UPDATE";
        String updateStockSql = "UPDATE medicines SET current_stock = ? WHERE medicine_id = ?";
        String prescriptionSql = "INSERT INTO prescriptions (animal_id, veterinarian_id, medicine_id, dosage, route, frequency, duration_days, quantity_prescribed, quantity_dispensed, instructions) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String ledgerSql = "INSERT INTO inventory_transactions (medicine_id, transaction_type, quantity_changed, resulting_balance, responsible_user_id, reason) VALUES (?, 'DISPENSED', ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal balance;
                try (PreparedStatement ps = conn.prepareStatement(stockSql)) {
                    ps.setInt(1, p.getMedicineId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Medicine record not found.");
                        balance = rs.getBigDecimal("current_stock");
                    }
                }
                BigDecimal quantity = p.getQuantityPrescribed();
                if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) throw new SQLException("Prescription quantity must be positive.");
                if (balance.compareTo(quantity) < 0) throw new InsufficientStockException("Insufficient stock. Available: " + balance);
                BigDecimal remaining = balance.subtract(quantity);

                try (PreparedStatement ps = conn.prepareStatement(prescriptionSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, p.getAnimalId());
                    ps.setInt(2, p.getVeterinarianId());
                    ps.setInt(3, p.getMedicineId());
                    ps.setString(4, p.getDosage());
                    ps.setString(5, p.getRoute());
                    ps.setString(6, p.getFrequency());
                    ps.setInt(7, p.getDurationDays());
                    ps.setBigDecimal(8, quantity);
                    ps.setBigDecimal(9, quantity);
                    ps.setString(10, p.getInstructions());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) p.setPrescriptionId(keys.getInt(1));
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(updateStockSql)) {
                    ps.setBigDecimal(1, remaining);
                    ps.setInt(2, p.getMedicineId());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(ledgerSql)) {
                    ps.setInt(1, p.getMedicineId());
                    ps.setBigDecimal(2, quantity.negate());
                    ps.setBigDecimal(3, remaining);
                    ps.setInt(4, p.getVeterinarianId());
                    ps.setString(5, reason + " (animal " + p.getAnimalId() + ")");
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof InsufficientStockException stockException) throw stockException;
                throw new DatabaseOperationException("Prescription and stock transaction aborted: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Database error while dispensing prescription", e);
        }
    }

    public List<Prescription> findPrescriptionsByAnimal(int animalId) {
        List<Prescription> list = new ArrayList<>();
        String sql = "SELECT p.prescription_id, p.animal_id, p.veterinarian_id, p.medicine_id, m.name as medicine_name, " +
                     "p.dosage, p.route, p.frequency, p.duration_days, p.quantity_prescribed, p.quantity_dispensed, p.instructions, p.status " +
                     "FROM prescriptions p JOIN medicines m ON p.medicine_id = m.medicine_id WHERE p.animal_id = ? ORDER BY p.created_at DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, animalId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Prescription p = new Prescription();
                    p.setPrescriptionId(rs.getInt("prescription_id"));
                    p.setAnimalId(rs.getInt("animal_id"));
                    p.setVeterinarianId(rs.getInt("veterinarian_id"));
                    p.setMedicineId(rs.getInt("medicine_id"));
                    p.setMedicineName(rs.getString("medicine_name"));
                    p.setDosage(rs.getString("dosage"));
                    p.setRoute(rs.getString("route"));
                    p.setFrequency(rs.getString("frequency"));
                    p.setDurationDays(rs.getInt("duration_days"));
                    p.setQuantityPrescribed(rs.getBigDecimal("quantity_prescribed"));
                    p.setQuantityDispensed(rs.getBigDecimal("quantity_dispensed"));
                    p.setInstructions(rs.getString("instructions"));
                    p.setStatus(rs.getString("status"));
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to retrieve prescriptions", e);
        }
        return list;
    }

    public void scheduleAppointment(Appointment app) {
        String sql = "INSERT INTO appointments (animal_id, veterinarian_id, scheduled_date, reason) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, app.getAnimalId());
            ps.setInt(2, app.getVeterinarianId());
            ps.setObject(3, app.getScheduledDate());
            ps.setString(4, app.getReason());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to schedule appointment", e);
        }
    }

    public List<Appointment> findUpcomingAppointments() {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT appointment_id, animal_id, veterinarian_id, scheduled_date, reason, status " +
                     "FROM appointments WHERE status = 'SCHEDULED' ORDER BY scheduled_date ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Appointment a = new Appointment();
                a.setAppointmentId(rs.getInt("appointment_id"));
                a.setAnimalId(rs.getInt("animal_id"));
                a.setVeterinarianId(rs.getInt("veterinarian_id"));
                a.setScheduledDate(rs.getDate("scheduled_date").toLocalDate());
                a.setReason(rs.getString("reason"));
                a.setStatus(rs.getString("status"));
                list.add(a);
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to query appointments", e);
        }
        return list;
    }
}
