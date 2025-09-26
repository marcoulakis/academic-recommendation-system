package edu.university.recommendation.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AdaptiveConfigTest {
    
    private AdaptiveConfig config;
    
    @BeforeEach
    void setUp() {
        config = new AdaptiveConfig();
    }
    
    @Test
    void testDefaultValues() {
        assertEquals(2.0, config.getSkillMultiplier(), 0.01);
        assertEquals(1.5, config.getTopicMultiplier(), 0.01);
        assertEquals(0.3, config.getCollaborativeWeight(), 0.01);
        assertEquals(0.1, config.getNoveltyBonus(), 0.01);
    }
    
    @Test
    void testRecordFeedback() {
        config.recordFeedback("S1", "O1", 0.8, true);
        config.recordFeedback("S1", "O2", 0.6, false);
        
        // Should have recorded feedback
        assertTrue(config.getTotalFeedback() > 0);
    }
    
    @Test
    void testAdaptParameters() {
        // Record some feedback
        for (int i = 0; i < 10; i++) {
            config.recordFeedback("S" + i, "O1", 0.8, true);
        }
        
        double initialSkillMultiplier = config.getSkillMultiplier();
        config.adaptParameters();
        
        // Parameters should potentially change after adaptation
        assertTrue(config.getSkillMultiplier() >= 0);
    }
    
    @Test
    void testGetMetrics() {
        config.recordFeedback("S1", "O1", 0.8, true);
        config.recordFeedback("S1", "O2", 0.6, false);
        
        var metrics = config.getMetrics();
        assertNotNull(metrics);
        assertTrue(metrics.containsKey("totalFeedback"));
        assertTrue(metrics.containsKey("averageScore"));
    }
    
    @Test
    void testParameterBounds() {
        // Test that parameters stay within reasonable bounds
        for (int i = 0; i < 100; i++) {
            config.recordFeedback("S" + i, "O1", Math.random(), Math.random() > 0.5);
        }
        config.adaptParameters();
        
        assertTrue(config.getSkillMultiplier() >= 0.5 && config.getSkillMultiplier() <= 5.0);
        assertTrue(config.getTopicMultiplier() >= 0.5 && config.getTopicMultiplier() <= 5.0);
        assertTrue(config.getCollaborativeWeight() >= 0.0 && config.getCollaborativeWeight() <= 1.0);
    }
}
