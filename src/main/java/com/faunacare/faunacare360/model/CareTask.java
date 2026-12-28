// src/main/java/com/faunacare/faunacare360/model/CareTask.java
package com.faunacare.faunacare360.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public class CareTask {
    private int taskId;
    private int animalId;
    private String animalIdent;
    private Integer assignedCaretakerId;
    private String taskType;
    private String priority;
    private LocalDate scheduledFor;
    private String instructions;
    private TaskStatus status;
    private String completionNotes;
    private OffsetDateTime completedAt;

    public CareTask() {}

    public int getTaskId() { return taskId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }
    public int getAnimalId() { return animalId; }
    public void setAnimalId(int animalId) { this.animalId = animalId; }
    public String getAnimalIdent() { return animalIdent; }
    public void setAnimalIdent(String animalIdent) { this.animalIdent = animalIdent; }
    public Integer getAssignedCaretakerId() { return assignedCaretakerId; }
    public void setAssignedCaretakerId(Integer assignedCaretakerId) { this.assignedCaretakerId = assignedCaretakerId; }
    public String getTaskType() { return taskType; }
    public void setTaskType(String taskType) { this.taskType = taskType; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public LocalDate getScheduledFor() { return scheduledFor; }
    public void setScheduledFor(LocalDate scheduledFor) { this.scheduledFor = scheduledFor; }
    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
    public String getCompletionNotes() { return completionNotes; }
    public void setCompletionNotes(String completionNotes) { this.completionNotes = completionNotes; }
    public OffsetDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(OffsetDateTime completedAt) { this.completedAt = completedAt; }
}