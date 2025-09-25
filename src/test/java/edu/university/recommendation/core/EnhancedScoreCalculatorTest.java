package edu.university.recommendation.core;

import edu.university.recommendation.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

public class EnhancedScoreCalculatorTest {
    
    private EnhancedScoreCalculator calculator;
    private MatchingMatrix matrix;
    private Student student;
    private Opportunity opportunity;
    
    @BeforeEach
    void setUp() {
        calculator = new EnhancedScoreCalculator();
        matrix = new MatchingMatrix();
        
        student = new Student("S1", "Test Student");
        student.addSkill(new Skill("Java", "Programming"));
        student.addTopic(new Topic("AI", "Artificial Intelligence"));
        
        opportunity = new Opportunity("O1", "Test Opportunity");
        opportunity.addRequiredSkill(new Skill("Java", "Programming"));
        opportunity.addRelatedTopic(new Topic("AI", "Artificial Intelligence"));
        
        matrix.addStudent(student);
        matrix.addOpportunity(opportunity);
    }
    
    @Test
    void testCalculateScore() {
        double score = calculator.calculateScore(student, opportunity, matrix);
        assertTrue(score > 0, "Score should be positive for matching student-opportunity");
    }
    
    @Test
    void testCollaborativeFiltering() {
        Student similar = new Student("S2", "Similar Student");
        similar.addSkill(new Skill("Java", "Programming"));
        matrix.addStudent(similar);
        
        double score = calculator.calculateScore(student, opportunity, matrix);
        assertTrue(score > 0, "Collaborative filtering should enhance score");
    }
    
    @Test
    void testNoveltyBonus() {
        Opportunity novel = new Opportunity("O2", "Novel Opportunity");
        novel.addRequiredSkill(new Skill("Python", "Programming"));
        matrix.addOpportunity(novel);
        
        double score = calculator.calculateScore(student, novel, matrix);
        assertTrue(score >= 0, "Novelty bonus should not make score negative");
    }
}
