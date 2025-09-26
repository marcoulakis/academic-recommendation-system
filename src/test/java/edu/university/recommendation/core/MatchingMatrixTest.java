package edu.university.recommendation.core;

import edu.university.recommendation.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MatchingMatrixTest {
    
    private MatchingMatrix matrix;
    private Student student;
    private Opportunity opportunity;
    
    @BeforeEach
    void setUp() {
        matrix = new MatchingMatrix();
        student = new Student("S1", "Test Student");
        opportunity = new Opportunity("O1", "Test Opportunity");
    }
    
    @Test
    void testAddAndGetStudent() {
        matrix.addStudent(student);
        assertEquals(student, matrix.getStudent("S1"));
        assertNull(matrix.getStudent("nonexistent"));
    }
    
    @Test
    void testAddAndGetOpportunity() {
        matrix.addOpportunity(opportunity);
        assertEquals(opportunity, matrix.getOpportunity("O1"));
        assertNull(matrix.getOpportunity("nonexistent"));
    }
    
    @Test
    void testGetAllStudents() {
        matrix.addStudent(student);
        matrix.addStudent(new Student("S2", "Student 2"));
        
        var students = matrix.getAllStudents();
        assertEquals(2, students.size());
    }
    
    @Test
    void testGetAllOpportunities() {
        matrix.addOpportunity(opportunity);
        matrix.addOpportunity(new Opportunity("O2", "Opportunity 2"));
        
        var opportunities = matrix.getAllOpportunities();
        assertEquals(2, opportunities.size());
    }
}
