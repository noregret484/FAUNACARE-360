package com.faunacare.faunacare360.ai;

import java.util.Map;

/**
 * Interface for tools that the Agentic AI can autonomously invoke.
 */
public interface AgentTool {
    String getName();
    String getDescription();
    String execute(Map<String, String> parameters) throws Exception;
}
