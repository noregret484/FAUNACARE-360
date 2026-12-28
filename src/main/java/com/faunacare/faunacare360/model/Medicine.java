// src/main/java/com/faunacare/faunacare360/model/Medicine.java
package com.faunacare.faunacare360.model;

import java.math.BigDecimal;

public class Medicine {
    public static final BigDecimal MAX_STOCK = new BigDecimal("200.00");

    private int medicineId;
    private String name;
    private String category;
    private String unit;
    private BigDecimal currentStock;
    private BigDecimal reorderThreshold;
    private String storageConditions;
    private BigDecimal unitCost;

    public Medicine() {}

    public int getMedicineId() { return medicineId; }
    public void setMedicineId(int medicineId) { this.medicineId = medicineId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public BigDecimal getCurrentStock() { return currentStock; }
    public void setCurrentStock(BigDecimal currentStock) {
        if (currentStock != null && currentStock.compareTo(MAX_STOCK) > 0) {
            throw new IllegalArgumentException("Medicine stock cannot exceed the maximum limit of " + MAX_STOCK + " units.");
        }
        this.currentStock = currentStock;
    }
    public BigDecimal getReorderThreshold() { return reorderThreshold; }
    public void setReorderThreshold(BigDecimal reorderThreshold) { this.reorderThreshold = reorderThreshold; }
    public String getStorageConditions() { return storageConditions; }
    public void setStorageConditions(String storageConditions) { this.storageConditions = storageConditions; }
    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }
}
