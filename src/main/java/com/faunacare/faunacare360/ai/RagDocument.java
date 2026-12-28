package com.faunacare.faunacare360.ai;

/**
 * Represents a chunk in the Zoo Veterinary Knowledge Base for RAG.
 */
public class RagDocument {
    private final String id;
    private final String species;
    private final String title;
    private final String category; // e.g. DOSAGE, CONTRAINDICATIONS, TRIAGE, DIET
    private final String content;
    private double[] embedding;

    public RagDocument(String id, String species, String title, String category, String content) {
        this.id = id;
        this.species = species;
        this.title = title;
        this.category = category;
        this.content = content;
    }

    public String getId() { return id; }
    public String getSpecies() { return species; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getContent() { return content; }
    public double[] getEmbedding() { return embedding; }
    public void setEmbedding(double[] embedding) { this.embedding = embedding; }

    @Override
    public String toString() {
        return "[" + species + " | " + category + "] " + title + ":\n" + content;
    }
}
