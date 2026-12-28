package com.faunacare.faunacare360.dao;

import com.faunacare.faunacare360.config.DatabaseConfig;
import com.faunacare.faunacare360.exception.DatabaseOperationException;
import com.faunacare.faunacare360.model.CareTask;
import com.faunacare.faunacare360.model.FeedingRecord;
import com.faunacare.faunacare360.model.Observation;
import com.faunacare.faunacare360.model.TaskStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CaretakerDao {

    public List<CareTask> findTasksByCaretaker(int caretakerId) {
        List<CareTask> list = new ArrayList<>();
        String sql = "SELECT t.task_id, t.animal_id, a.identifier_code, t.assigned_caretaker_id, t.task_type, " +
                     "t.priority, t.scheduled_for, t.instructions, t.status, t.completion_notes " +
                     "FROM care_tasks t JOIN animals a ON t.animal_id = a.animal_id " +
                     "WHERE (t.assigned_caretaker_id = ? OR t.assigned_caretaker_id IS NULL) " +
                     "ORDER BY t.scheduled_for ASC, t.priority DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, caretakerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CareTask ct = new CareTask();
                    ct.setTaskId(rs.getInt("task_id"));
                    ct.setAnimalId(rs.getInt("animal_id"));
                    ct.setAnimalIdent(rs.getString("identifier_code"));
                    int ctId = rs.getInt("assigned_caretaker_id");
                    if (!rs.wasNull()) ct.setAssignedCaretakerId(ctId);
                    ct.setTaskType(rs.getString("task_type"));
                    ct.setPriority(rs.getString("priority"));
                    ct.setScheduledFor(rs.getDate("scheduled_for").toLocalDate());
                    ct.setInstructions(rs.getString("instructions"));
                    ct.setStatus(TaskStatus.valueOf(rs.getString("status")));
                    ct.setCompletionNotes(rs.getString("completion_notes"));
                    list.add(ct);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to query caretaker tasks", e);
        }
        return list;
    }

    public boolean completeTask(int taskId, int caretakerId, String notes) {
        String sql = "UPDATE care_tasks SET status = 'COMPLETED', completion_notes = ?, completed_at = CURRENT_TIMESTAMP " +
                     "WHERE task_id = ? AND status = 'PENDING' AND (assigned_caretaker_id = ? OR assigned_caretaker_id IS NULL)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, notes);
            ps.setInt(2, taskId);
            ps.setInt(3, caretakerId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to mark task completed", e);
        }
    }

    public void createCareTask(CareTask task) {
        String sql = "INSERT INTO care_tasks (animal_id, assigned_caretaker_id, task_type, priority, scheduled_for, instructions, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, task.getAnimalId());
            if (task.getAssignedCaretakerId() != null) {
                ps.setInt(2, task.getAssignedCaretakerId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, task.getTaskType());
            ps.setString(4, task.getPriority());
            ps.setDate(5, Date.valueOf(task.getScheduledFor()));
            ps.setString(6, task.getInstructions());
            ps.setString(7, task.getStatus() != null ? task.getStatus().name() : "PENDING");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    task.setTaskId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to create care task: " + e.getMessage(), e);
        }
    }

    public boolean taskExists(int animalId, String taskType, java.time.LocalDate date) {
        String sql = "SELECT 1 FROM care_tasks WHERE animal_id = ? AND task_type = ? AND scheduled_for = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, animalId);
            ps.setString(2, taskType);
            ps.setDate(3, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to check existing tasks", e);
        }
    }

    public void recordFeeding(FeedingRecord fr) {
        String sql = "INSERT INTO feeding_records (animal_id, caretaker_id, food_item, quantity, unit, appetite_status, notes) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fr.getAnimalId());
            ps.setInt(2, fr.getCaretakerId());
            ps.setString(3, fr.getFoodItem());
            ps.setBigDecimal(4, fr.getQuantity());
            ps.setString(5, fr.getUnit());
            ps.setString(6, fr.getAppetiteStatus());
            ps.setString(7, fr.getNotes());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to record feeding activity", e);
        }
    }

    public void recordObservation(Observation obs) {
        String sql = "INSERT INTO animal_observations (animal_id, caretaker_id, category, description, is_urgent) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, obs.getAnimalId());
            ps.setInt(2, obs.getCaretakerId());
            ps.setString(3, obs.getCategory());
            ps.setString(4, obs.getDescription());
            ps.setBoolean(5, obs.isUrgent());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to log observation", e);
        }
    }

    public List<Observation> findObservations(boolean onlyUrgent) {
        List<Observation> list = new ArrayList<>();
        String sql = "SELECT o.observation_id, o.animal_id, a.identifier_code, o.caretaker_id, o.category, o.description, o.is_urgent " +
                     "FROM animal_observations o JOIN animals a ON o.animal_id = a.animal_id " +
                     (onlyUrgent ? "WHERE o.is_urgent = TRUE " : "") +
                     "ORDER BY o.observation_time DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Observation o = new Observation();
                o.setObservationId(rs.getInt("observation_id"));
                o.setAnimalId(rs.getInt("animal_id"));
                o.setAnimalIdent(rs.getString("identifier_code"));
                o.setCaretakerId(rs.getInt("caretaker_id"));
                o.setCategory(rs.getString("category"));
                o.setDescription(rs.getString("description"));
                o.setUrgent(rs.getBoolean("is_urgent"));
                list.add(o);
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to fetch observations", e);
        }
        return list;
    }
}
