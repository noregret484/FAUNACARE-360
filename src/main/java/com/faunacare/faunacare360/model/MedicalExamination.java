// src/main/java/com/faunacare/faunacare360/model/MedicalExamination.java
package com.faunacare.faunacare360.model;

import java.time.OffsetDateTime;

public class MedicalExamination {
    private int examId;
    private int animalId;
    private int veterinarianId;
    private OffsetDateTime examTimestamp;
    private String symptoms;
    private String clinicalObservations;
    private String diagnosis;
    private String treatmentPlan;
    private String assignedHealthStatus;

    public MedicalExamination() {}

    public int getExamId() { return examId; }
    public void setExamId(int examId) { this.examId = examId; }
    public int getAnimalId() { return animalId; }
    public void setAnimalId(int animalId) { this.animalId = animalId; }
    public int getVeterinarianId() { return veterinarianId; }
    public void setVeterinarianId(int veterinarianId) { this.veterinarianId = veterinarianId; }
    public OffsetDateTime getExamTimestamp() { return examTimestamp; }
    public void setExamTimestamp(OffsetDateTime examTimestamp) { this.examTimestamp = examTimestamp; }
    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }
    public String getClinicalObservations() { return clinicalObservations; }
    public void setClinicalObservations(String clinicalObservations) { this.clinicalObservations = clinicalObservations; }
    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }
    public String getTreatmentPlan() { return treatmentPlan; }
    public void setTreatmentPlan(String treatmentPlan) { this.treatmentPlan = treatmentPlan; }
    public String getAssignedHealthStatus() { return assignedHealthStatus; }
    public void setAssignedHealthStatus(String assignedHealthStatus) { this.assignedHealthStatus = assignedHealthStatus; }
}