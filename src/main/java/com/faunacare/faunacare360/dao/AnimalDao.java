package com.faunacare.faunacare360.dao;

import com.faunacare.faunacare360.config.DatabaseConfig;
import com.faunacare.faunacare360.exception.DatabaseOperationException;
import com.faunacare.faunacare360.model.Animal;
import com.faunacare.faunacare360.model.HealthStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnimalDao {

    public void createAnimal(Animal a) {
        String sql = "INSERT INTO animals (identifier_code, name, species_id, sex, date_of_birth, arrival_date, microchip_number, enclosure_id, health_status, special_notes) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getIdentifierCode());
            ps.setString(2, a.getName());
            ps.setInt(3, a.getSpeciesId());
            ps.setString(4, a.getSex());
            ps.setObject(5, a.getDateOfBirth());
            ps.setObject(6, a.getArrivalDate());
            ps.setString(7, a.getMicrochipNumber());
            if (a.getEnclosureId() != null) ps.setInt(8, a.getEnclosureId()); else ps.setNull(8, Types.INTEGER);
            ps.setString(9, a.getHealthStatus().name());
            ps.setString(10, a.getSpecialNotes());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) a.setAnimalId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to register animal record: " + e.getMessage(), e);
        }
    }

    public List<Animal> findAll(boolean includeArchived) {
        List<Animal> list = new ArrayList<>();
        String sql = "SELECT a.animal_id, a.identifier_code, a.name, a.species_id, s.common_name as species_name, a.sex, " +
                     "a.date_of_birth, a.arrival_date, a.microchip_number, a.enclosure_id, e.enclosure_code, a.health_status, a.is_archived, a.special_notes " +
                     "FROM animals a " +
                     "JOIN species s ON a.species_id = s.species_id " +
                     "LEFT JOIN enclosures e ON a.enclosure_id = e.enclosure_id " +
                     (includeArchived ? "" : "WHERE a.is_archived = FALSE ") +
                     "ORDER BY a.animal_id ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to fetch animal records", e);
        }
        return list;
    }

    public Animal findByIdentifier(String code) {
        String sql = "SELECT a.animal_id, a.identifier_code, a.name, a.species_id, s.common_name as species_name, a.sex, " +
                     "a.date_of_birth, a.arrival_date, a.microchip_number, a.enclosure_id, e.enclosure_code, a.health_status, a.is_archived, a.special_notes " +
                     "FROM animals a " +
                     "JOIN species s ON a.species_id = s.species_id " +
                     "LEFT JOIN enclosures e ON a.enclosure_id = e.enclosure_id " +
                     "WHERE a.identifier_code = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to query animal by code", e);
        }
        return null;
    }

    public void updateAnimal(Animal a) {
        String sql = "UPDATE animals SET name = ?, sex = ?, enclosure_id = ?, health_status = ?, special_notes = ? WHERE animal_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getName());
            ps.setString(2, a.getSex());
            if (a.getEnclosureId() != null) ps.setInt(3, a.getEnclosureId()); else ps.setNull(3, Types.INTEGER);
            ps.setString(4, a.getHealthStatus().name());
            ps.setString(5, a.getSpecialNotes());
            ps.setInt(6, a.getAnimalId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to update animal", e);
        }
    }

    public void archiveAnimal(int animalId) {
        String sql = "UPDATE animals SET is_archived = TRUE WHERE animal_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, animalId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to archive animal", e);
        }
    }

    public void updateHealthStatus(int animalId, HealthStatus status) {
        String sql = "UPDATE animals SET health_status = ? WHERE animal_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, animalId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to update animal health status", e);
        }
    }

    private Animal mapRow(ResultSet rs) throws SQLException {
        Animal a = new Animal();
        a.setAnimalId(rs.getInt("animal_id"));
        a.setIdentifierCode(rs.getString("identifier_code"));
        a.setName(rs.getString("name"));
        a.setSpeciesId(rs.getInt("species_id"));
        a.setSpeciesName(rs.getString("species_name"));
        a.setSex(rs.getString("sex"));
        Date dob = rs.getDate("date_of_birth");
        if (dob != null) a.setDateOfBirth(dob.toLocalDate());
        Date arr = rs.getDate("arrival_date");
        if (arr != null) a.setArrivalDate(arr.toLocalDate());
        a.setMicrochipNumber(rs.getString("microchip_number"));
        int enc = rs.getInt("enclosure_id");
        if (!rs.wasNull()) a.setEnclosureId(enc);
        a.setEnclosureCode(rs.getString("enclosure_code"));
        a.setHealthStatus(HealthStatus.valueOf(rs.getString("health_status")));
        a.setArchived(rs.getBoolean("is_archived"));
        a.setSpecialNotes(rs.getString("special_notes"));
        return a;
    }
}
