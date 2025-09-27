package edu.university.recommendation.model;

/**
 * Simple tests for Student model without external dependencies.
 */
public class StudentTest {
    
    public static void main(String[] args) {
        StudentTest test = new StudentTest();
        test.runAllTests();
    }
    
    public void runAllTests() {
        System.out.println("Running Student tests...");
        
        testStudentCreation();
        testAddSkill();
        testAddInterest();
        testEqualsAndHashCode();
        
        System.out.println("All Student tests passed!");
    }
    
    public void testStudentCreation() {
        Student student = new Student("test-student");
        if (!"test-student".equals(student.getId())) {
            throw new RuntimeException("Student ID not set correctly");
        }
        if (!student.getSkills().isEmpty() || !student.getInterests().isEmpty()) {
            throw new RuntimeException("Student should start with empty collections");
        }
        System.out.println("✓ Student creation test passed");
    }
    
    public void testAddSkill() {
        Student student = new Student("test-student");
        Skill skill = new Skill("java");
        student.addSkill(skill, 3.5);
        
        if (student.getSkills().size() != 1) {
            throw new RuntimeException("Should have 1 skill");
        }
        if (!student.getSkills().containsKey(skill)) {
            throw new RuntimeException("Should contain the added skill");
        }
        if (student.getSkills().get(skill) != 3.5) {
            throw new RuntimeException("Skill level should be 3.5");
        }
        System.out.println("✓ Add skill test passed");
    }
    
    public void testAddInterest() {
        Student student = new Student("test-student");
        Topic topic = new Topic("programming");
        student.addInterest(topic, 4.0);
        
        if (student.getInterests().size() != 1) {
            throw new RuntimeException("Should have 1 interest");
        }
        if (!student.getInterests().containsKey(topic)) {
            throw new RuntimeException("Should contain the added interest");
        }
        if (student.getInterests().get(topic) != 4.0) {
            throw new RuntimeException("Interest level should be 4.0");
        }
        System.out.println("✓ Add interest test passed");
    }
    
    public void testEqualsAndHashCode() {
        Student student1 = new Student("same-id");
        Student student2 = new Student("same-id");
        Student student3 = new Student("different-id");
        
        if (!student1.equals(student2)) {
            throw new RuntimeException("Students with same ID should be equal");
        }
        if (student1.equals(student3)) {
            throw new RuntimeException("Students with different IDs should not be equal");
        }
        if (student1.hashCode() != student2.hashCode()) {
            throw new RuntimeException("Equal students should have same hash code");
        }
        System.out.println("✓ Equals and hashCode test passed");
    }
}
