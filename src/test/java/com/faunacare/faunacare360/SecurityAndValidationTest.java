package com.faunacare.faunacare360;

import com.faunacare.faunacare360.model.Role;
import com.faunacare.faunacare360.model.User;
import com.faunacare.faunacare360.security.PasswordHasher;
import com.faunacare.faunacare360.security.SessionManager;
import com.faunacare.faunacare360.service.AdminService;
import com.faunacare.faunacare360.exception.UnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SecurityAndValidationTest {

    @BeforeEach
    void setUp() {
        SessionManager.clearSession();
    }

    @Test
    void testBcryptHashingAndVerification() {
        String plain = "ZooAdminSecure#2026";
        String hashed = PasswordHasher.hash(plain);

        assertNotNull(hashed);
        assertTrue(hashed.startsWith("$2a$"));
        assertTrue(PasswordHasher.verify(plain, hashed));
        assertFalse(PasswordHasher.verify("WrongPass123", hashed));
    }

    @Test
    void testPasswordEnforcesMinimumLength() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash("123"));
    }

    @Test
    void testRoleBasedAccessControlAssertion() {
        User vet = new User(10, "vet_user", "hash", "Dr. Jane", "vet@zoo.org", Role.VETERINARY, true);
        SessionManager.setCurrentUser(vet);

        assertDoesNotThrow(() -> SessionManager.assertRole(Role.VETERINARY));
        assertThrows(UnauthorizedException.class, () -> SessionManager.assertRole(Role.ADMINISTRATOR));
    }

    @Test
    void testUnauthenticatedSessionRejection() {
        SessionManager.clearSession();
        assertThrows(UnauthorizedException.class, () -> SessionManager.assertRole(Role.CARETAKER));
    }

    @Test
    void testNameRejectsNumbersAndDots() {
        // Names like .123, Simba.123, Rajeev123 must be rejected
        assertThrows(IllegalArgumentException.class, () -> AdminService.validateName(".123", "Animal name"));
        assertThrows(IllegalArgumentException.class, () -> AdminService.validateName("Simba.123", "Animal name"));
        assertThrows(IllegalArgumentException.class, () -> AdminService.validateName("Rajeev123", "Staff full name"));
        assertThrows(IllegalArgumentException.class, () -> AdminService.validateName("12345", "Enclosure name"));
    }

    @Test
    void testNameRejectsSpecialCharacters() {
        // Special characters like @, #, $, %, ! must be rejected
        assertThrows(IllegalArgumentException.class, () -> AdminService.validateName("Simba@Zoo", "Animal name"));
        assertThrows(IllegalArgumentException.class, () -> AdminService.validateName("John_Doe", "Staff name"));
        assertThrows(IllegalArgumentException.class, () -> AdminService.validateName("Leo!", "Animal name"));
        assertThrows(IllegalArgumentException.class, () -> AdminService.validateName("$$$", "Species name"));
    }

    @Test
    void testNameAcceptsValidLettersOnly() {
        assertDoesNotThrow(() -> AdminService.validateName("Simba", "Animal name"));
        assertDoesNotThrow(() -> AdminService.validateName("Bengal Tiger", "Species common name"));
        assertDoesNotThrow(() -> AdminService.validateName("Mary-Jane", "Staff full name"));
        assertDoesNotThrow(() -> AdminService.validateName("O'Connor", "Staff full name"));
    }

    @Test
    void testUsernameRejectsNumbers() {
        assertThrows(IllegalArgumentException.class, () -> AdminService.validateUsername("rajeev123"));
        assertThrows(IllegalArgumentException.class, () -> AdminService.validateUsername("user.123"));
        assertThrows(IllegalArgumentException.class, () -> AdminService.validateUsername("0"));
    }

    @Test
    void testUsernameRejectsSoleSpecialCharacters() {
        assertThrows(IllegalArgumentException.class, () -> AdminService.validateUsername("..."));
        assertThrows(IllegalArgumentException.class, () -> AdminService.validateUsername("___"));
        assertThrows(IllegalArgumentException.class, () -> AdminService.validateUsername("-admin-"));
    }

    @Test
    void testUsernameAcceptsValidLetters() {
        assertDoesNotThrow(() -> AdminService.validateUsername("admin"));
        assertDoesNotThrow(() -> AdminService.validateUsername("vet_john"));
        assertDoesNotThrow(() -> AdminService.validateUsername("care-keeper"));
    }

    @Test
    void testMedicineMaxStockConstraintRejectsAbove200() {
        com.faunacare.faunacare360.model.Medicine med = new com.faunacare.faunacare360.model.Medicine();
        assertThrows(IllegalArgumentException.class, () -> med.setCurrentStock(new java.math.BigDecimal("200.01")));
        assertThrows(IllegalArgumentException.class, () -> med.setCurrentStock(new java.math.BigDecimal("250.00")));
        assertThrows(IllegalArgumentException.class, () -> med.setCurrentStock(new java.math.BigDecimal("500.00")));
    }

    @Test
    void testMedicineMaxStockConstraintAcceptsUpTo200() {
        com.faunacare.faunacare360.model.Medicine med = new com.faunacare.faunacare360.model.Medicine();
        assertDoesNotThrow(() -> med.setCurrentStock(new java.math.BigDecimal("0.00")));
        assertDoesNotThrow(() -> med.setCurrentStock(new java.math.BigDecimal("100.50")));
        assertDoesNotThrow(() -> med.setCurrentStock(new java.math.BigDecimal("200.00")));
        assertEquals(new java.math.BigDecimal("200.00"), med.getCurrentStock());
    }

    @Test
    void testRagVectorSearchRetrievesProtocols() {
        com.faunacare.faunacare360.ai.RagKnowledgeBase rag = new com.faunacare.faunacare360.ai.RagKnowledgeBase();
        java.util.List<com.faunacare.faunacare360.ai.RagKnowledgeBase.SearchResult> results = 
                rag.search("Bengal Tiger Meloxicam analgesia", 2);
        assertFalse(results.isEmpty(), "RAG search should return relevant protocols");
        assertTrue(results.get(0).getDocument().getContent().contains("Meloxicam"), "Top result should mention Meloxicam");
        assertTrue(results.get(0).getDocument().getSpecies().contains("Tiger"), "Top result should be for Tiger");
        assertTrue(results.get(0).getScore() > 0.1, "Cosine similarity score should be positive");
    }

    @Test
    void testAgenticAiEngineExecutesReActLoop() {
        com.faunacare.faunacare360.ai.AgenticAiEngine engine = new com.faunacare.faunacare360.ai.AgenticAiEngine();
        com.faunacare.faunacare360.ai.AgenticAiEngine.AgentResponse response = 
                engine.executeAgentLoop("What is safe Meloxicam dosage for Asian Elephant Gajendra?");
        assertNotNull(response);
        assertFalse(response.getExecutionSteps().isEmpty(), "Agent should have planned and executed steps");
        assertNotNull(response.getFinalResolution());
        assertTrue(response.getFinalResolution().contains("AGENTIC AI & RAG CLINICAL RESOLUTION"));
    }
}