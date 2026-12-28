// src/main/java/com/faunacare/faunacare360/model/FeedingRecord.java
package com.faunacare.faunacare360.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class FeedingRecord {
    private int recordId;
    private int animalId;
    private int caretakerId;
    private OffsetDateTime feedingTime;
    private String foodItem;
    private BigDecimal quantity;
    private String unit;
    private String appetiteStatus;
    private String notes;

    public FeedingRecord() {}

    public int getRecordId() { return recordId; }
    public void setRecordId(int recordId) { this.recordId = recordId; }
    public int getAnimalId() { return animalId; }
    public void setAnimalId(int animalId) { this.animalId = animalId; }
    public int getCaretakerId() { return caretakerId; }
    public void setCaretakerId(int caretakerId) { this.caretakerId = caretakerId; }
    public OffsetDateTime getFeedingTime() { return feedingTime; }
    public void setFeedingTime(OffsetDateTime feedingTime) { this.feedingTime = feedingTime; }
    public String getFoodItem() { return foodItem; }
    public void setFoodItem(String foodItem) { this.foodItem = foodItem; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getAppetiteStatus() { return appetiteStatus; }
    public void setAppetiteStatus(String appetiteStatus) { this.appetiteStatus = appetiteStatus; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}