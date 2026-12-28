// src/main/java/com/faunacare/faunacare360/model/Observation.java
package com.faunacare.faunacare360.model;

import java.time.OffsetDateTime;

public class Observation {
    private int observationId;
    private int animalId;
    private String animalIdent;
    private int caretakerId;
    private OffsetDateTime observationTime;
    private String category;
    private String description;
    private boolean urgent;
    private Integer reviewedByVet;
    private String reviewNotes;

    public Observation() {}

    public int getObservationId() { return observationId; }
    public void setObservationId(int observationId) { this.observationId = observationId; }
    public int getAnimalId() { return animalId; }
    public void setAnimalId(int animalId) { this.animalId = animalId; }
    public String getAnimalIdent() { return animalIdent; }
    public void setAnimalIdent(String animalIdent) { this.animalIdent = animalIdent; }
    public int getCaretakerId() { return caretakerId; }
    public void setCaretakerId(int caretakerId) { this.caretakerId = caretakerId; }
    public OffsetDateTime getObservationTime() { return observationTime; }
    public void setObservationTime(OffsetDateTime observationTime) { this.observationTime = observationTime; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isUrgent() { return urgent; }
    public void setUrgent(boolean urgent) { this.urgent = urgent; }
    public Integer getReviewedByVet() { return reviewedByVet; }
    public void setReviewedByVet(Integer reviewedByVet) { this.reviewedByVet = reviewedByVet; }
    public String getReviewNotes() { return reviewNotes; }
    public void setReviewNotes(String reviewNotes) { this.reviewNotes = reviewNotes; }
}