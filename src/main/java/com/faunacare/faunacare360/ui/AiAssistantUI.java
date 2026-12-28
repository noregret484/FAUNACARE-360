package com.faunacare.faunacare360.ui;

import com.faunacare.faunacare360.ai.AgenticAiEngine;
import com.faunacare.faunacare360.ai.RagDocument;
import com.faunacare.faunacare360.util.ConsoleIO;
import com.faunacare.faunacare360.util.UITheme;

import java.util.List;

/**
 * Interactive Console Interface for the FaunaCare 360 Agentic AI & RAG Assistant.
 */
public class AiAssistantUI {
    private final AgenticAiEngine aiEngine = new AgenticAiEngine();

    public void displayMenu() {
        while (true) {
            int width = UITheme.DEFAULT_WIDTH;
            System.out.println();
            UITheme.printTop(width);
            UITheme.printEmpty(width);
            UITheme.printCenter(width, UITheme.BOLD_CYAN + "AGENTIC AI & RAG CLINICAL ASSISTANT" + UITheme.RESET);
            UITheme.printCenter(width, UITheme.GRAY + "FaunaCare 360 Intelligent Care Co-Pilot" + UITheme.RESET);
            UITheme.printEmpty(width);
            UITheme.printMid(width);
            UITheme.printEmpty(width);
            UITheme.printRow(width, UITheme.BOLD_YELLOW + "[1]" + UITheme.RESET + UITheme.WHITE + " Custom Prompt" + UITheme.RESET, UITheme.GRAY + "Type symptom or instruction" + UITheme.RESET);
            UITheme.printRow(width, UITheme.BOLD_YELLOW + "[2]" + UITheme.RESET + UITheme.WHITE + " Demo 1: Tiger Triage" + UITheme.RESET, UITheme.GRAY + "Autonomous RAG diagnosis" + UITheme.RESET);
            UITheme.printRow(width, UITheme.BOLD_YELLOW + "[3]" + UITheme.RESET + UITheme.WHITE + " Demo 2: Elephant Dosage" + UITheme.RESET, UITheme.GRAY + "Meloxicam joint protocol" + UITheme.RESET);
            UITheme.printRow(width, UITheme.BOLD_YELLOW + "[4]" + UITheme.RESET + UITheme.WHITE + " Demo 3: Stock Verification" + UITheme.RESET, UITheme.GRAY + "Inventory <= 200 unit cap check" + UITheme.RESET);
            UITheme.printRow(width, UITheme.BOLD_YELLOW + "[5]" + UITheme.RESET + UITheme.WHITE + " Demo 4: Crocodile Wound" + UITheme.RESET, UITheme.GRAY + "Tail scale rot protocol & task" + UITheme.RESET);
            UITheme.printRow(width, UITheme.BOLD_YELLOW + "[6]" + UITheme.RESET + UITheme.WHITE + " Browse Knowledge Base" + UITheme.RESET, UITheme.GRAY + "Veterinary RAG corpus" + UITheme.RESET);
            UITheme.printEmpty(width);
            UITheme.printRow(width, UITheme.BOLD_YELLOW + "[0]" + UITheme.RESET + UITheme.WHITE + " Return to Main Menu" + UITheme.RESET, UITheme.GRAY + "Back to previous screen" + UITheme.RESET);
            UITheme.printEmpty(width);
            UITheme.printBottom(width);
            System.out.println();

            int choice = ConsoleIO.readInt("Select an option", 0, 6);
            switch (choice) {
                case 1 -> runCustomPrompt();
                case 2 -> runPreset("Tiger Shera (TIG-001) has a swollen left paw and is limping. Triage and schedule care.");
                case 3 -> runPreset("What is the safe Meloxicam dosage and joint care protocol for Asian Elephant Gajendra (ELE-001)?");
                case 4 -> runPreset("Check medicine inventory for Amoxicillin and verify that stock satisfies the 200 unit maximum limit.");
                case 5 -> runPreset("Marsh Crocodile Sobek (CROC-001) has tail scale rot infection. Retrieve protocol and schedule care task.");
                case 6 -> browseRagCorpus();
                case 0 -> { return; }
            }
        }
    }

    private void runCustomPrompt() {
        System.out.println("\n--- [Custom AI Prompt Input] ---");
        System.out.println("Examples:");
        System.out.println(" - 'Tiger Shera is lethargic and vomiting. Please triage.'");
        System.out.println(" - 'What is the safe antibiotic dosage for Red Panda Mochi?'");
        System.out.println(" - 'Check inventory for Meloxicam.'");
        String prompt = ConsoleIO.readString("Enter your prompt for the AI Agent", false);
        if (prompt.isBlank()) return;
        runPreset(prompt);
    }

    private void runPreset(String prompt) {
        System.out.println("\n--------------------------------------------------------------------");
        System.out.println(">> USER PROMPT: \"" + prompt + "\"");
        System.out.println(">> AGENT STATUS: Autonomous Agentic ReAct Loop Initiated...");
        System.out.println("--------------------------------------------------------------------");

        AgenticAiEngine.AgentResponse response = aiEngine.executeAgentLoop(prompt);

        int stepNum = 1;
        for (AgenticAiEngine.AgentStep step : response.getExecutionSteps()) {
            System.out.println("\n[STEP " + stepNum + ": REASONING & TOOL CALL]");
            System.out.println(" Thought: " + step.getThought());
            System.out.println(" Action:  " + step.getToolName() + "(" + step.getToolInput() + ")");
            System.out.println(" Result:\n" + indent(step.getObservation(), "   "));
            stepNum++;
        }

        System.out.println("\n" + response.getFinalResolution());
        ConsoleIO.pause();
    }

    private void browseRagCorpus() {
        System.out.println("\n--- [ZOO VETERINARY RAG KNOWLEDGE CORPUS] ---");
        List<RagDocument> docs = aiEngine.getToolKit().getRagKnowledgeBase().getAllDocuments();
        for (RagDocument d : docs) {
            System.out.println("\n[" + d.getId() + "] " + d.getSpecies() + " | " + d.getTitle() + " (" + d.getCategory() + ")");
            System.out.println("   " + d.getContent());
        }
        ConsoleIO.pause();
    }

    private String indent(String text, String prefix) {
        if (text == null) return prefix + "null";
        return prefix + text.replace("\n", "\n" + prefix);
    }
}
