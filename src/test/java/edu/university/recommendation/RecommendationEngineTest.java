package edu.university.recommendation;

import edu.university.recommendation.model.*;
import java.util.List;

/**
 * Simple tests for RecommendationEngine without external dependencies.
 */
public class RecommendationEngineTest {
    
    public static void main(String[] args) {
        RecommendationEngineTest test = new RecommendationEngineTest();
        test.runAllTests();
    }
    
    public void runAllTests() {
        System.out.println("Running RecommendationEngine tests...");
        
        testRecommendWithNullStudent();
        testRecommendWithNegativeLimit();
        testRecommendWithNoData();
        testRecommendWithZeroLimit();
        
        System.out.println("All tests passed!");
    }
    
    public void testRecommendWithNullStudent() {
        RecommendationEngine engine = new RecommendationEngine();
        try {
            engine.recommend(null, 5);
            throw new RuntimeException("Should have thrown exception for null student");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Null student test passed");
        }
    }
    
    public void testRecommendWithNegativeLimit() {
        RecommendationEngine engine = new RecommendationEngine();
        Student student = new Student("test");
        try {
            engine.recommend(student, -1);
            throw new RuntimeException("Should have thrown exception for negative limit");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Negative limit test passed");
        }
    }
    
    public void testRecommendWithNoData() {
        RecommendationEngine engine = new RecommendationEngine();
        Student student = new Student("test");
        List<Opportunity> recommendations = engine.recommend(student, 5);
        if (recommendations.isEmpty()) {
            System.out.println("✓ No data test passed");
        } else {
            throw new RuntimeException("Should return empty list with no data");
        }
    }
    
    public void testRecommendWithZeroLimit() {
        RecommendationEngine engine = new RecommendationEngine();
        Student student = new Student("test");
        List<Opportunity> recommendations = engine.recommend(student, 0);
        if (recommendations.isEmpty()) {
            System.out.println("✓ Zero limit test passed");
        } else {
            throw new RuntimeException("Should return empty list with zero limit");
        }
    }
}
