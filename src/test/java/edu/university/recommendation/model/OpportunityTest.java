package edu.university.recommendation.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class OpportunityTest {
    
    private Opportunity opportunity;
    
    @BeforeEach
    void setUp() {
        opportunity = new Opportunity("O1", "Test Opportunity");
    }
    
    @Test
    void testConstructor() {
        assertEquals("O1", opportunity.getId());
        assertEquals("Test Opportunity", opportunity.getName());
    }
    
    @Test
    void testAddRequiredSkill() {
        Skill skill = new Skill("Java", "Programming");
        opportunity.addRequiredSkill(skill);
        
        assertTrue(opportunity.getRequiredSkills().contains(skill));
    }
    
    @Test
    void testAddRelatedTopic() {
        Topic topic = new Topic("AI", "Artificial Intelligence");
        opportunity.addRelatedTopic(topic);
        
        assertTrue(opportunity.getRelatedTopics().contains(topic));
    }
    
    @Test
    void testToString() {
        String result = opportunity.toString();
        assertTrue(result.contains("O1"));
        assertTrue(result.contains("Test Opportunity"));
    }
}
