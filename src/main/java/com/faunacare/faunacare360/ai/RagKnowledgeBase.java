package com.faunacare.faunacare360.ai;

import java.util.*;

/**
 * Zoo Veterinary RAG (Retrieval-Augmented Generation) Knowledge Base.
 * Implements in-memory vector embeddings and cosine similarity search over
 * specialized exotic veterinary medicine, species nutrition, and emergency triage protocols.
 */
public class RagKnowledgeBase {

    public static class SearchResult {
        private final RagDocument document;
        private final double score;

        public SearchResult(RagDocument document, double score) {
            this.document = document;
            this.score = score;
        }

        public RagDocument getDocument() { return document; }
        public double getScore() { return score; }
    }

    private final List<RagDocument> documents = new ArrayList<>();
    private final Map<String, Integer> vocabulary = new HashMap<>();
    private final Map<String, Double> idfWeights = new HashMap<>();

    public RagKnowledgeBase() {
        seedKnowledgeCorpus();
        buildVectorIndex();
    }

    private void seedKnowledgeCorpus() {
        // 1. Bengal Tiger (Panthera tigris)
        addDoc("TIG-MED-01", "Bengal Tiger", "Meloxicam Analgesia & NSAID Protocol", "DOSAGE",
                "Meloxicam 15mg/ml for Bengal Tigers (Panthera tigris): Safe dosage is 0.1 to 0.2 mg/kg PO or SC once daily for 3-5 days for joint inflammation or post-trauma swelling. " +
                "WARNING: Never administer Acetaminophen/Paracetamol (causes fatal methemoglobinemia in felids). Ensure adequate hydration before NSAID administration.");

        addDoc("TIG-MED-02", "Bengal Tiger", "Antibiotic Therapy & Wound Care", "CLINICAL_TREATMENT",
                "Amoxicillin Trihydrate 500mg: Indicated for lacerations, bite wounds, and respiratory infections. Dosage 10-15 mg/kg PO twice daily for 7-10 days. " +
                "For severe soft-tissue infection, Enrofloxacin 100mg/ml may be used at 5 mg/kg SC once daily. Inspect paw pads and claws daily for bacterial pododermatitis.");

        addDoc("TIG-VIT-01", "Bengal Tiger", "Normal Vital Signs & Triage Baselines", "TRIAGE",
                "Normal adult Bengal Tiger vitals: Body Temperature: 37.5 - 38.8 C (99.5 - 101.8 F). Heart Rate: 55 - 75 bpm. Respiration Rate: 10 - 20 bpm. " +
                "Emergency symptoms: Complete anorexia > 48 hours, bloody emesis, deep limp with non-weight-bearing paw, severe lethargy, or rectal temp > 39.5 C.");

        // 2. Asian Elephant (Elephas maximus)
        addDoc("ELE-MED-01", "Asian Elephant", "Joint Inflammation & Anti-Inflammatory Protocol", "DOSAGE",
                "Asian Elephant (Elephas maximus) weight-based joint inflammation: Meloxicam dosage is 0.1 mg/kg PO or IV once daily for acute arthritis and foot pad inflammation. " +
                "For a 3,500 kg adult bull, typical target dose is 350 mg total. Restrict excessive walking, apply topical cooling gels to foot pads, and inspect sole fissures twice daily.");

        addDoc("ELE-MED-02", "Asian Elephant", "Antiparasitic & Deworming Protocol", "DOSAGE",
                "Ivermectin 1% Injectable: Broad-spectrum treatment for nematode and gastrointestinal parasites in Asian Elephants. " +
                "Dosage: 0.2 mg/kg SC. Administer behind the ear or in neck folds. Recheck fecal egg count after 14 days.");

        addDoc("ELE-VIT-01", "Asian Elephant", "Normal Vital Signs & Baseline Health", "TRIAGE",
                "Asian Elephant adult vitals: Rectal temperature: 35.9 - 37.0 C (96.6 - 98.6 F). Heart Rate: 25 - 35 bpm (standing). Respiration: 4 - 10 breaths per minute. " +
                "High-risk alert: Trunk drooping without sensory response, refusal of water, failure to defecate for 12 hours (indicates acute colic/impaction).");

        // 3. Red Panda (Ailurus fulgens)
        addDoc("PAN-NUT-01", "Red Panda", "Dietary & Nutritional Standards", "DIET",
                "Red Panda (Ailurus fulgens) nutrition: Daily diet requires 85-90% fresh bamboo leaves (Phyllostachys species) plus commercial high-fiber leaf-eater biscuit. " +
                "Supplement daily with Multivitamin Oral Paste (2-3 ml) and small diced apple/pear enrichment. Water bowls must be scrubbed daily.");

        addDoc("PAN-MED-01", "Red Panda", "Respiratory Infections & Antibiotic Precautions", "CLINICAL_TREATMENT",
                "Red Pandas are highly susceptible to upper respiratory tract infections and Bordetella. Symptoms include nasal discharge, wheezing, and ocular crusting. " +
                "First-line treatment: Amoxicillin-Clavulanic acid or Enrofloxacin oral suspension (5 mg/kg PO q24h for 7 days). Keep ambient temperature between 15-22 C.");

        // 4. Marsh Crocodile (Crocodylus palustris)
        addDoc("CROC-MED-01", "Marsh Crocodile", "Bacterial Dermatitis & Scale Rot Protocol", "CLINICAL_TREATMENT",
                "Marsh Crocodile (Crocodylus palustris) tail rot and dermatitis: Caused by aquatic bacterial proliferation (Pseudomonas / Aeromonas). " +
                "Treatment: Debride necrotic scales, apply Betadine (Povidone-iodine) antiseptic solution daily. Inject Enrofloxacin 100mg/ml at 5 mg/kg IM into front limbs " +
                "every 48 hours for 5 doses. Maintain water temperature at 28-32 C to optimize reptilian metabolic drug uptake.");

        addDoc("CROC-VIT-01", "Marsh Crocodile", "Reptilian Metabolism & Anesthesia Precautions", "CONTRAINDICATIONS",
                "Crocodilian metabolic precautions: Drug absorption is temperature-dependent. Never administer cold injections. " +
                "Always inject in the cranial half of the body (forelimbs) to avoid the renal portal system clearing drugs before systemic distribution.");

        // 5. Indian Peafowl (Pavo cristatus)
        addDoc("PEA-MED-01", "Indian Peafowl", "Parasitic & Respiratory Protocol", "CLINICAL_TREATMENT",
                "Indian Peafowl (Pavo cristatus): Susceptible to gapeworm (Syngamus trachea) causing gaping respiration and tail bobbing. " +
                "Administer Ivermectin 1% at 0.2 mg/kg PO or Fenbendazole 20 mg/kg PO for 3 consecutive days. Provide electrolyte drinking solution during recovery.");

        // 6. Zoo Pharmacy & Biosecurity Protocols
        addDoc("BIO-SEC-01", "General", "Medicine Stock & Storage Guidelines", "INVENTORY",
                "Zoo Pharmacy Storage Regulations: Maximum stock limit per pharmaceutical item is capped at 200 units to avoid batch expiration and storage overload. " +
                "Refrigerated items (e.g. Meloxicam 15mg/ml) must remain between 2-8 C. Narcotics and controlled sedatives must be double-locked and logged in the digital ledger.");
    }

    private void addDoc(String id, String species, String title, String category, String content) {
        documents.add(new RagDocument(id, species, title, category, content));
    }

    private void buildVectorIndex() {
        int index = 0;
        Map<String, Integer> documentFrequency = new HashMap<>();

        for (RagDocument doc : documents) {
            String fullText = (doc.getSpecies() + " " + doc.getTitle() + " " + doc.getCategory() + " " + doc.getContent()).toLowerCase();
            Set<String> uniqueTermsInDoc = new HashSet<>(tokenize(fullText));
            for (String word : uniqueTermsInDoc) {
                if (!vocabulary.containsKey(word)) {
                    vocabulary.put(word, index++);
                }
                documentFrequency.merge(word, 1, Integer::sum);
            }
        }

        // Compute smoothed IDF weights: idf(t) = ln(N / df(t)) + 1.0
        int totalDocs = documents.size();
        for (Map.Entry<String, Integer> entry : documentFrequency.entrySet()) {
            double idf = Math.log((double) totalDocs / entry.getValue()) + 1.0;
            idfWeights.put(entry.getKey(), idf);
        }

        for (RagDocument doc : documents) {
            String fullText = (doc.getSpecies() + " " + doc.getTitle() + " " + doc.getCategory() + " " + doc.getContent()).toLowerCase();
            doc.setEmbedding(computeVector(fullText));
        }
    }

    private List<String> tokenize(String text) {
        return Arrays.stream(text.split("[^a-zA-Z0-9]+"))
                .map(String::trim)
                .filter(w -> w.length() > 2)
                .filter(w -> !STOP_WORDS.contains(w))
                .toList();
    }

    private double[] computeVector(String text) {
        double[] vec = new double[vocabulary.size()];
        List<String> tokens = tokenize(text);
        if (tokens.isEmpty()) {
            return vec;
        }
        Map<String, Integer> termCounts = new HashMap<>();
        for (String token : tokens) {
            if (vocabulary.containsKey(token)) {
                termCounts.merge(token, 1, Integer::sum);
            }
        }
        // TF-IDF weighting: (tf / totalTokens) * idf(t)
        for (Map.Entry<String, Integer> entry : termCounts.entrySet()) {
            int idx = vocabulary.get(entry.getKey());
            double tf = (double) entry.getValue() / tokens.size();
            double idf = idfWeights.getOrDefault(entry.getKey(), 1.0);
            vec[idx] = tf * idf;
        }
        // Normalize vector (L2 norm) for cosine similarity
        double norm = 0.0;
        for (double v : vec) norm += v * v;
        norm = Math.sqrt(norm);
        if (norm > 0) {
            for (int i = 0; i < vec.length; i++) vec[i] /= norm;
        }
        return vec;
    }

    /**
     * Performs cosine similarity vector retrieval against the veterinary knowledge base.
     */
    public List<SearchResult> search(String query, int topK) {
        double[] queryVec = computeVector(query.toLowerCase());
        List<SearchResult> results = new ArrayList<>();

        for (RagDocument doc : documents) {
            double dotProduct = 0.0;
            double[] docVec = doc.getEmbedding();
            for (int i = 0; i < queryVec.length; i++) {
                dotProduct += queryVec[i] * docVec[i];
            }
            if (dotProduct > 0.05) { // Minimum relevance threshold
                results.add(new SearchResult(doc, dotProduct));
            }
        }

        results.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
        if (results.size() > topK) {
            return results.subList(0, topK);
        }
        return results;
    }

    public List<RagDocument> getAllDocuments() {
        return Collections.unmodifiableList(documents);
    }

    private static final Set<String> STOP_WORDS = Set.of(
            "the", "and", "for", "with", "that", "this", "from", "are", "was", "were", "has", "have", "had",
            "but", "not", "what", "which", "will", "would", "can", "could", "should", "into", "over", "been",
            "than", "then", "must", "dose", "also", "per", "once", "twice", "daily", "days"
    );
}
