package com.faunacare.faunacare360.dao;

import com.faunacare.faunacare360.config.DatabaseConfig;
import com.faunacare.faunacare360.exception.DatabaseOperationException;
import com.faunacare.faunacare360.model.Enclosure;
import com.faunacare.faunacare360.model.Species;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminDao {

    public void createSpecies(Species sp) {
        String sql = "INSERT INTO species (common_name, scientific_name, conservation_status, dietary_class) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sp.getCommonName());
            ps.setString(2, sp.getScientificName());
            ps.setString(3, sp.getConservationStatus());
            ps.setString(4, sp.getDietaryClass());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to add species: " + e.getMessage(), e);
        }
    }

    public List<Species> findAllSpecies() {
        List<Species> list = new ArrayList<>();
        String sql = "SELECT species_id, common_name, scientific_name, conservation_status, dietary_class, is_active FROM species ORDER BY common_name ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Species(
                        rs.getInt("species_id"),
                        rs.getString("common_name"),
                        rs.getString("scientific_name"),
                        rs.getString("conservation_status"),
                        rs.getString("dietary_class"),
                        rs.getBoolean("is_active")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to retrieve species list", e);
        }
        return list;
    }

    public void createEnclosure(Enclosure enc) {
        String sql = "INSERT INTO enclosures (enclosure_code, name, enclosure_type, capacity, location_zone) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, enc.getEnclosureCode());
            ps.setString(2, enc.getName());
            ps.setString(3, enc.getEnclosureType());
            ps.setInt(4, enc.getCapacity());
            ps.setString(5, enc.getLocationZone());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to add enclosure: " + e.getMessage(), e);
        }
    }

    public List<Enclosure> findAllEnclosures() {
        List<Enclosure> list = new ArrayList<>();
        String sql = "SELECT enclosure_id, enclosure_code, name, enclosure_type, capacity, is_active, location_zone FROM enclosures ORDER BY enclosure_code ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Enclosure(
                        rs.getInt("enclosure_id"),
                        rs.getString("enclosure_code"),
                        rs.getString("name"),
                        rs.getString("enclosure_type"),
                        rs.getInt("capacity"),
                        rs.getBoolean("is_active"),
                        rs.getString("location_zone")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to retrieve enclosures", e);
        }
        return list;
    }

    public void logAudit(int userId, String action, String entityName, String entityId, String description) {
        String sql = "INSERT INTO audit_logs (user_id, action_type, entity_name, entity_id, description) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, action);
            ps.setString(3, entityName);
            ps.setString(4, entityId);
            ps.setString(5, description);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to write audit log", e);
        }
    }

    public List<String[]> getAuditLogs(int limit) {
        List<String[]> logs = new ArrayList<>();
        String sql = "SELECT a.log_id, u.username, a.action_type, a.entity_name, a.entity_id, a.timestamp, a.description " +
                     "FROM audit_logs a LEFT JOIN users u ON a.user_id = u.user_id ORDER BY a.timestamp DESC LIMIT ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    logs.add(new String[]{
                            String.valueOf(rs.getInt("log_id")),
                            rs.getString("username") != null ? rs.getString("username") : "SYSTEM",
                            rs.getString("action_type"),
                            rs.getString("entity_name") + " [" + rs.getString("entity_id") + "]",
                            rs.getString("timestamp"),
                            rs.getString("description")
                    });
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to query audit logs", e);
        }
        return logs;
    }
}
