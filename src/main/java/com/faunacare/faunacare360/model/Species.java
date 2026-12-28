// src/main/java/com/faunacare/faunacare360/model/Species.java
package com.faunacare.faunacare360.model;

public class Species {
    private int speciesId;
    private String commonName;
    private String scientificName;
    private String conservationStatus;
    private String dietaryClass;
    private boolean active;

    public Species() {}
    public Species(int speciesId, String commonName, String scientificName, String conservationStatus, String dietaryClass, boolean active) {
        this.speciesId = speciesId;
        this.commonName = commonName;
        this.scientificName = scientificName;
        this.conservationStatus = conservationStatus;
        this.dietaryClass = dietaryClass;
        this.active = active;
    }

    public int getSpeciesId() { return speciesId; }
    public void setSpeciesId(int speciesId) { this.speciesId = speciesId; }
    public String getCommonName() { return commonName; }
    public void setCommonName(String commonName) { this.commonName = commonName; }
    public String getScientificName() { return scientificName; }
    public void setScientificName(String scientificName) { this.scientificName = scientificName; }
    public String getConservationStatus() { return conservationStatus; }
    public void setConservationStatus(String conservationStatus) { this.conservationStatus = conservationStatus; }
    public String getDietaryClass() { return dietaryClass; }
    public void setDietaryClass(String dietaryClass) { this.dietaryClass = dietaryClass; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}