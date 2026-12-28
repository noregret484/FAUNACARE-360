// src/main/java/com/faunacare/faunacare360/model/Prescription.java
package com.faunacare.faunacare360.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class Prescription {
    private int prescriptionId;
    private int animalId;
    private int veterinarianId;
    private int medicineId;
    private String medicineName;
    private String dosage;
    private String route;
    private String frequency;
    private int durationDays;
    private BigDecimal quantityPrescribed;
    private BigDecimal quantityDispensed;
    private String instructions;
    private String status;
    private OffsetDateTime createdAt;

    public Prescription() {}

    public int getPrescriptionId() { return prescriptionId; }
    public void setPrescriptionId(int prescriptionId) { this.prescriptionId = prescriptionId; }
    public int getAnimalId() { return animalId; }
    public void setAnimalId(int animalId) { this.animalId = animalId; }
    public int getVeterinarianId() { return veterinarianId; }
    public void setVeterinarianId(int veterinarianId) { this.veterinarianId = veterinarianId; }
    public int getMedicineId() { return medicineId; }
    public void setMedicineId(int medicineId) { this.medicineId = medicineId; }
    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }
    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }
    public String getRoute() { return route; }
    public void setRoute(String route) { this.route = route; }
    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }
    public int getDurationDays() { return durationDays; }
    public void setDurationDays(int durationDays) { this.durationDays = durationDays; }
    public BigDecimal getQuantityPrescribed() { return quantityPrescribed; }
    public void setQuantityPrescribed(BigDecimal quantityPrescribed) { this.quantityPrescribed = quantityPrescribed; }
    public BigDecimal getQuantityDispensed() { return quantityDispensed; }
    public void setQuantityDispensed(BigDecimal quantityDispensed) { this.quantityDispensed = quantityDispensed; }
    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}