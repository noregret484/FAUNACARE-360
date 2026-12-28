// src/main/java/com/faunacare/faunacare360/model/Role.java
package com.faunacare.faunacare360.model;

public enum Role {
    ADMINISTRATOR("Administrator"),
    VETERINARY("Veterinary"),
    CARETAKER("Animal Caretaker / Zookeeper");

    private final String label;
    Role(String label) { this.label = label; }
    public String getLabel() { return label; }
}