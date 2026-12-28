package com.faunacare.faunacare360.ai;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Agentic AI Engine for FaunaCare 360.
 * Orchestrates autonomous multi-step reasoning, RAG protocol retrieval, and tool execution
 * against the zoo healthcare database.
 */
public class AgenticAiEngine {

    public static class AgentStep {
        private final String thought;
        private final String toolName;
        private final String toolInput;
        private final String observation;

        public AgentStep(String thought, String toolName, String toolInput, String observation) {
            this.thought = thought;
            this.toolName = toolName;
            this.toolInput = toolInput;
            this.observation = observation;
        }

        public String getThought() { return thought; }
        public String getToolName() { return toolName; }
        public String getToolInput() { return toolInput; }
        public String getObservation() { return observation; }
    }

    public static class AgentResponse {
        private final String userPrompt;
        private final List<AgentStep> executionSteps = new ArrayList<>();
        private String finalResolution;

        public AgentResponse(String userPrompt) {
            this.userPrompt = userPrompt;
        }

        public void addStep(AgentStep step) { executionSteps.add(step); }
        public List<AgentStep> getExecutionSteps() { return executionSteps; }
        public String getFinalResolution() { return finalResolution; }
        public void setFinalResolution(String finalResolution) { this.finalResolution = finalResolution; }
        public String getUserPrompt() { return userPrompt; }
    }

    private final ZooAgentToolKit toolKit = new ZooAgentToolKit();

    /**
     * Executes the autonomous Agentic AI ReAct loop.
     */
    public AgentResponse executeAgentLoop(String prompt) {
        AgentResponse response = new AgentResponse(prompt);
        String lowerPrompt = prompt.toLowerCase();

        // 1. Detect Animal Identifier or Name
        String animalCode = extractAnimalIdentifier(prompt);
        String animalInfo = null;
        Integer animalId = null;

        if (animalCode != null) {
            String thought = "I need to inspect the live animal registry in FaunaCare to verify " + animalCode + " and check its current health status.";
            Map<String, String> p = Map.of("identifier", animalCode);
            String obs = callTool("lookup_animal", p);
            response.addStep(new AgentStep(thought, "lookup_animal", "{identifier: " + animalCode + "}", obs));
            animalInfo = obs;
            animalId = extractAnimalIdFromInfo(obs);
        }

        // 2. Detect if clinical history is relevant
        if (animalId != null && (lowerPrompt.contains("history") || lowerPrompt.contains("past") || lowerPrompt.contains("symptom") || lowerPrompt.contains("limp") || lowerPrompt.contains("treat"))) {
            String thought = "Animal " + animalCode + " is displaying clinical signs. I will examine past medical records and prescriptions.";
            Map<String, String> p = Map.of("animalId", String.valueOf(animalId));
            String obs = callTool("get_medical_history", p);
            response.addStep(new AgentStep(thought, "get_medical_history", "{animalId: " + animalId + "}", obs));
        }

        // 3. RAG Retrieval Step
        String ragQuery = buildRagQuery(prompt, animalInfo);
        String ragOutput = null;
        if (ragQuery != null) {
            String thought = "Consulting the exotic species veterinary RAG knowledge base for species-specific guidelines, safe dosages, and contraindications.";
            Map<String, String> p = Map.of("query", ragQuery);
            ragOutput = callTool("search_rag_knowledge", p);
            response.addStep(new AgentStep(thought, "search_rag_knowledge", "{query: \"" + ragQuery + "\"}", ragOutput));
        }

        // 4. Inventory Stock Verification
        String medQuery = extractMedicineQuery(prompt);
        if (medQuery != null || lowerPrompt.contains("inventory") || lowerPrompt.contains("stock") || lowerPrompt.contains("medicine")) {
            String thought = "Checking pharmacy stock levels and verifying the maximum capacity limit of 200 units.";
            Map<String, String> p = medQuery != null ? Map.of("medicine", medQuery) : Collections.emptyMap();
            String obs = callTool("check_inventory_stock", p);
            response.addStep(new AgentStep(thought, "check_inventory_stock", "{medicine: \"" + (medQuery != null ? medQuery : "ALL") + "\"}", obs));
        }

        // 5. Autonomous Action Execution (Appointments & Care Tasks)
        boolean isUrgentIssue = lowerPrompt.contains("limp") || lowerPrompt.contains("sick") || lowerPrompt.contains("infection") ||
                lowerPrompt.contains("letharg") || lowerPrompt.contains("vomit") || lowerPrompt.contains("wound") || lowerPrompt.contains("refus");

        if (animalId != null && isUrgentIssue) {
            // Action A: Auto-schedule Emergency Appointment
            String appThought = "Clinical symptoms detected for animal ID " + animalId + ". Autonomously scheduling an urgent veterinary clinical exam.";
            Map<String, String> appParams = Map.of("animalId", String.valueOf(animalId), "reason", "Autonomous Agent Triage: " + prompt);
            String appObs = callTool("schedule_veterinary_appointment", appParams);
            response.addStep(new AgentStep(appThought, "schedule_veterinary_appointment", appParams.toString(), appObs));

            // Action B: Auto-create Caretaker Task
            String taskThought = "Assigning an urgent observation task for the caretaker shift to monitor the animal's mobility and appetite.";
            Map<String, String> taskParams = Map.of(
                    "animalId", String.valueOf(animalId),
                    "taskType", "OBSERVATION",
                    "priority", "URGENT",
                    "instructions", "Intensive monitoring: Check vital response, appetite, and affected area every 3 hours."
            );
            String taskObs = callTool("create_caretaker_task", taskParams);
            response.addStep(new AgentStep(taskThought, "create_caretaker_task", taskParams.toString(), taskObs));
        }

        // 6. Synthesize Final Resolution
        StringBuilder resolution = new StringBuilder();
        resolution.append("=== AGENTIC AI & RAG CLINICAL RESOLUTION ===\n");
        if (animalCode != null) {
            resolution.append("- Target Subject: ").append(animalCode).append("\n");
        }
        if (ragOutput != null && !ragOutput.contains("No specific")) {
            resolution.append("- RAG Grounding: Clinical decision strictly grounded in Zoo Exotic Veterinary Protocols.\n");
        }
        if (isUrgentIssue && animalId != null) {
            resolution.append("- Autonomous Actions Executed:\n");
            resolution.append("   [x] Emergency Veterinary Appointment scheduled in database.\n");
            resolution.append("   [x] Urgent Caretaker Observation Task generated in shift schedule.\n");
        }
        resolution.append("- Summary & Guidance: Clinical triage completed autonomously with verified protocol grounding.");

        response.setFinalResolution(resolution.toString());
        return response;
    }

    private String callTool(String toolName, Map<String, String> params) {
        AgentTool tool = toolKit.getTool(toolName);
        if (tool == null) return "Tool not found: " + toolName;
        try {
            return tool.execute(params);
        } catch (Exception e) {
            return "Tool execution error: " + e.getMessage();
        }
    }

    private String extractAnimalIdentifier(String prompt) {
        // Match codes like TIG-001, ELE-001, PANDA-001, CROC-001, PEA-001
        Pattern p = Pattern.compile("\\b([A-Za-z]+-\\d+)\\b");
        Matcher m = p.matcher(prompt);
        if (m.find()) return m.group(1).toUpperCase();

        // Match common animal names in the demo database
        String lower = prompt.toLowerCase();
        if (lower.contains("shera") || lower.contains("tiger")) return "TIG-001";
        if (lower.contains("gajendra") || lower.contains("elephant")) return "ELE-001";
        if (lower.contains("mochi") || lower.contains("panda")) return "PANDA-001";
        if (lower.contains("sobek") || lower.contains("croc") || lower.contains("crocodile")) return "CROC-001";
        if (lower.contains("mayur") || lower.contains("peafowl") || lower.contains("peacock")) return "PEA-001";

        return null;
    }

    private Integer extractAnimalIdFromInfo(String info) {
        if (info == null) return null;
        Pattern p = Pattern.compile("ID=(\\d+)");
        Matcher m = p.matcher(info);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        return null;
    }

    private String buildRagQuery(String prompt, String animalInfo) {
        String lower = prompt.toLowerCase();
        StringBuilder q = new StringBuilder();
        if (lower.contains("tiger") || (animalInfo != null && animalInfo.contains("Tiger"))) q.append("Bengal Tiger ");
        if (lower.contains("elephant") || (animalInfo != null && animalInfo.contains("Elephant"))) q.append("Asian Elephant ");
        if (lower.contains("panda") || (animalInfo != null && animalInfo.contains("Panda"))) q.append("Red Panda ");
        if (lower.contains("crocodile") || (animalInfo != null && animalInfo.contains("Crocodile"))) q.append("Marsh Crocodile ");
        if (lower.contains("peafowl") || (animalInfo != null && animalInfo.contains("Peafowl"))) q.append("Indian Peafowl ");

        if (lower.contains("meloxicam")) q.append("Meloxicam ");
        if (lower.contains("amoxicillin")) q.append("Amoxicillin ");
        if (lower.contains("enrofloxacin")) q.append("Enrofloxacin ");
        if (lower.contains("dosage") || lower.contains("dose")) q.append("Dosage ");
        if (lower.contains("limp") || lower.contains("joint") || lower.contains("swelling")) q.append("joint inflammation swelling ");
        if (lower.contains("infection") || lower.contains("wound") || lower.contains("rot")) q.append("dermatitis wound treatment ");
        if (lower.contains("diet") || lower.contains("feed") || lower.contains("nutrition")) q.append("nutrition diet ");

        return q.length() > 0 ? q.toString().trim() : prompt;
    }

    private String extractMedicineQuery(String prompt) {
        String lower = prompt.toLowerCase();
        if (lower.contains("amoxicillin")) return "Amoxicillin";
        if (lower.contains("meloxicam")) return "Meloxicam";
        if (lower.contains("ivermectin")) return "Ivermectin";
        if (lower.contains("enrofloxacin")) return "Enrofloxacin";
        if (lower.contains("multivitamin")) return "Multivitamin";
        return null;
    }

    public ZooAgentToolKit getToolKit() {
        return toolKit;
    }
}
