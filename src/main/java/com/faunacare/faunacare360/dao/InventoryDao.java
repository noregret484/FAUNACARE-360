package com.faunacare.faunacare360.dao;

import com.faunacare.faunacare360.config.DatabaseConfig;
import com.faunacare.faunacare360.exception.DatabaseOperationException;
import com.faunacare.faunacare360.exception.InsufficientStockException;
import com.faunacare.faunacare360.model.Medicine;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryDao {

    public List<Medicine> findAllMedicines() {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT medicine_id, name, category, unit, current_stock, reorder_threshold, storage_conditions, unit_cost FROM medicines ORDER BY name ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapMedicine(rs));
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to retrieve medicine list", e);
        }
        return list;
    }

    public List<Medicine> findLowStockMedicines() {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT medicine_id, name, category, unit, current_stock, reorder_threshold, storage_conditions, unit_cost " +
                     "FROM medicines WHERE current_stock <= reorder_threshold ORDER BY current_stock ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapMedicine(rs));
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to scan low stock items", e);
        }
        return list;
    }

    public Medicine findById(int id) {
        String sql = "SELECT medicine_id, name, category, unit, current_stock, reorder_threshold, storage_conditions, unit_cost FROM medicines WHERE medicine_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapMedicine(rs);
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to query medicine", e);
        }
        return null;
    }

    public void adjustStockWithLedger(int medicineId, BigDecimal change, String type, int userId, String reason) 
            throws InsufficientStockException {
        String lockSql = "SELECT current_stock FROM medicines WHERE medicine_id = ? FOR UPDATE";
        String updateSql = "UPDATE medicines SET current_stock = ? WHERE medicine_id = ?";
        String ledgerSql = "INSERT INTO inventory_transactions (medicine_id, transaction_type, quantity_changed, resulting_balance, responsible_user_id, reason) " +
                           "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal currentBalance;
                try (PreparedStatement lockPs = conn.prepareStatement(lockSql)) {
                    lockPs.setInt(1, medicineId);
                    try (ResultSet rs = lockPs.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Medicine record not found.");
                        currentBalance = rs.getBigDecimal("current_stock");
                    }
                }

                BigDecimal newBalance = currentBalance.add(change);
                if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
                    throw new InsufficientStockException("Operation rejected: Insufficient stock balance. Available: " + currentBalance);
                }
                if (newBalance.compareTo(Medicine.MAX_STOCK) > 0) {
                    throw new IllegalArgumentException("Operation rejected: Medicine stock cannot exceed maximum capacity limit of " 
                        + Medicine.MAX_STOCK + " units. Attempted balance: " + newBalance);
                }

                try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                    updatePs.setBigDecimal(1, newBalance);
                    updatePs.setInt(2, medicineId);
                    updatePs.executeUpdate();
                }

                try (PreparedStatement ledgerPs = conn.prepareStatement(ledgerSql)) {
                    ledgerPs.setInt(1, medicineId);
                    ledgerPs.setString(2, type);
                    ledgerPs.setBigDecimal(3, change);
                    ledgerPs.setBigDecimal(4, newBalance);
                    ledgerPs.setInt(5, userId);
                    ledgerPs.setString(6, reason);
                    ledgerPs.executeUpdate();
                }

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof InsufficientStockException) throw (InsufficientStockException) e;
                throw new DatabaseOperationException("Stock transaction aborted: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Database connection error during transaction", e);
        }
    }

    private Medicine mapMedicine(ResultSet rs) throws SQLException {
        Medicine m = new Medicine();
        m.setMedicineId(rs.getInt("medicine_id"));
        m.setName(rs.getString("name"));
        m.setCategory(rs.getString("category"));
        m.setUnit(rs.getString("unit"));
        m.setCurrentStock(rs.getBigDecimal("current_stock"));
        m.setReorderThreshold(rs.getBigDecimal("reorder_threshold"));
        m.setStorageConditions(rs.getString("storage_conditions"));
        m.setUnitCost(rs.getBigDecimal("unit_cost"));
        return m;
    }
}
