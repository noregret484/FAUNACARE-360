// src/main/java/com/faunacare/faunacare360/model/Enclosure.java
package com.faunacare.faunacare360.model;

public class Enclosure {
    private int enclosureId;
    private String enclosureCode;
    private String name;
    private String enclosureType;
    private int capacity;
    private boolean active;
    private String locationZone;

    public Enclosure() {}
    public Enclosure(int enclosureId, String enclosureCode, String name, String enclosureType, int capacity, boolean active, String locationZone) {
        this.enclosureId = enclosureId;
        this.enclosureCode = enclosureCode;
        this.name = name;
        this.enclosureType = enclosureType;
        this.capacity = capacity;
        this.active = active;
        this.locationZone = locationZone;
    }

    public int getEnclosureId() { return enclosureId; }
    public void setEnclosureId(int enclosureId) { this.enclosureId = enclosureId; }
    public String getEnclosureCode() { return enclosureCode; }
    public void setEnclosureCode(String enclosureCode) { this.enclosureCode = enclosureCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEnclosureType() { return enclosureType; }
    public void setEnclosureType(String enclosureType) { this.enclosureType = enclosureType; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getLocationZone() { return locationZone; }
    public void setLocationZone(String locationZone) { this.locationZone = locationZone; }
}