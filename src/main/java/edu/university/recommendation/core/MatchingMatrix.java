package edu.university.recommendation.core;

import edu.university.recommendation.model.*;
import java.io.*;
import java.util.*;
import java.util.logging.Logger;

public class MatchingMatrix {
    private static final Logger LOGGER = Logger.getLogger(MatchingMatrix.class.getName());
    
    private final Map<String, Student> students = new HashMap<>();
    private final Map<String, Opportunity> opportunities = new HashMap<>();
    private final Map<String, Skill> skills = new HashMap<>();
    private final Map<String, Topic> topics = new HashMap<>();
    
    public void loadFromFile(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line = reader.readLine(); // Skip first line (entity count)
            
            // Read entities and their types
            Map<String, String> entityTypes = new HashMap<>();
            while ((line = reader.readLine()) != null && !line.trim().isEmpty() && !line.trim().matches("\\d+")) {
                String[] parts = line.trim().split("\\s+");
                if (parts.length >= 2) {
                    entityTypes.put(parts[0], parts[1]);
                }
            }
            
            // Skip relationship count line if we haven't already
            if (line != null && line.trim().matches("\\d+")) {
                line = reader.readLine();
            }
            
            // Read relationships
            while (line != null) {
                processRelationship(line.trim(), entityTypes);
                line = reader.readLine();
            }
            
            LOGGER.info(String.format("Loaded %d students, %d opportunities", 
                       students.size(), opportunities.size()));
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to load data: " + e.getMessage());
        }
    }
    
    private void processRelationship(String line, Map<String, String> entityTypes) {
        String[] parts = line.split("\\s+");
        if (parts.length < 3) return;
        
        String source = parts[0];
        String relation = parts[1];
        String target = parts[2];
        double weight = parts.length > 3 ? Double.parseDouble(parts[3]) : 1.0;
        
        // Create entities based on their types
        createEntityIfNeeded(source, entityTypes.get(source));
        createEntityIfNeeded(target, entityTypes.get(target));
        
        switch (relation) {
            case "HAS_SKILL" -> linkStudentSkill(source, target, weight);
            case "INTERESTED_IN" -> linkStudentTopic(source, target, weight);
            case "REQUIRES_SKILL" -> linkOpportunitySkill(source, target, weight);
            case "RELATED_TO" -> linkOpportunityTopic(source, target, weight);
        }
    }
    
    private void createEntityIfNeeded(String id, String type) {
        if (type == null) return;
        
        switch (type) {
            case "STUDENT" -> students.computeIfAbsent(id, Student::new);
            case "OPPORTUNITY" -> opportunities.computeIfAbsent(id, Opportunity::new);
            case "SKILL" -> skills.computeIfAbsent(id, Skill::new);
            case "TOPIC" -> topics.computeIfAbsent(id, Topic::new);
        }
    }
    
    private void linkStudentSkill(String studentId, String skillId, double weight) {
        Student student = students.get(studentId);
        Skill skill = skills.get(skillId);
        if (student != null && skill != null) {
            student.addSkill(skill, weight);
        }
    }
    
    private void linkStudentTopic(String studentId, String topicId, double weight) {
        Student student = students.get(studentId);
        Topic topic = topics.get(topicId);
        if (student != null && topic != null) {
            student.addInterest(topic, weight);
        }
    }
    
    private void linkOpportunitySkill(String oppId, String skillId, double weight) {
        Opportunity opp = opportunities.get(oppId);
        Skill skill = skills.get(skillId);
        if (opp != null && skill != null) {
            opp.addRequiredSkill(skill, weight);
        }
    }
    
    private void linkOpportunityTopic(String oppId, String topicId, double weight) {
        Opportunity opp = opportunities.get(oppId);
        Topic topic = topics.get(topicId);
        if (opp != null && topic != null) {
            opp.addRelatedTopic(topic, weight);
        }
    }
    
    public Collection<Student> getAllStudents() { return students.values(); }
    public Collection<Opportunity> getAllOpportunities() { return opportunities.values(); }
    public Student getStudent(String id) { return students.get(id); }
    public Opportunity getOpportunity(String id) { return opportunities.get(id); }
}
