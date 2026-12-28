// src/main/java/com/faunacare/faunacare360/model/Animal.java
package com.faunacare.faunacare360.model;

import java.time.LocalDate;

public class Animal {
    private int animalId;
    private String identifierCode;
    private String name;
    private int speciesId;
    private String speciesName;
    private String sex;
    private LocalDate dateOfBirth;
    private LocalDate arrivalDate;
    private String microchipNumber;
    private Integer enclosureId;
    private String enclosureCode;
    private HealthStatus healthStatus;
    private boolean archived;
    private String specialNotes;

    public Animal() {}

    public int getAnimalId() { return animalId; }
    public void setAnimalId(int animalId) { this.animalId = animalId; }
    public String getIdentifierCode() { return identifierCode; }
    public void setIdentifierCode(String identifierCode) { this.identifierCode = identifierCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getSpeciesId() { return speciesId; }
    public void setSpeciesId(int speciesId) { this.speciesId = speciesId; }
    public String getSpeciesName() { return speciesName; }
    public void setSpeciesName(String speciesName) { this.speciesName = speciesName; }
    public String getSex() { return sex; }
    public void setSex(String sex) { this.sex = sex; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public LocalDate getArrivalDate() { return arrivalDate; }
    public void setArrivalDate(LocalDate arrivalDate) { this.arrivalDate = arrivalDate; }
    public String getMicrochipNumber() { return microchipNumber; }
    public void setMicrochipNumber(String microchipNumber) { this.microchipNumber = microchipNumber; }
    public Integer getEnclosureId() { return enclosureId; }
    public void setEnclosureId(Integer enclosureId) { this.enclosureId = enclosureId; }
    public String getEnclosureCode() { return enclosureCode; }
    public void setEnclosureCode(String enclosureCode) { this.enclosureCode = enclosureCode; }
    public HealthStatus getHealthStatus() { return healthStatus; }
    public void setHealthStatus(HealthStatus healthStatus) { this.healthStatus = healthStatus; }
    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }
    public String getSpecialNotes() { return specialNotes; }
    public void setSpecialNotes(String specialNotes) { this.specialNotes = specialNotes; }
}