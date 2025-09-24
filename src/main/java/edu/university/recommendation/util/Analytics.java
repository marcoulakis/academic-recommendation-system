package edu.university.recommendation.util;

import edu.university.recommendation.core.MatchingMatrix;
import edu.university.recommendation.model.*;
import java.util.*;

public class Analytics {
    private final MatchingMatrix matrix;
    
    public Analytics(MatchingMatrix matrix) {
        this.matrix = matrix;
    }
    
    public void printSystemStats() {
        System.out.println("\n=== Estatísticas do Sistema ===");
        System.out.println("Total de estudantes: " + matrix.getAllStudents().size());
        System.out.println("Total de oportunidades: " + matrix.getAllOpportunities().size());
        
        Map<String, Integer> skillCount = new HashMap<>();
        Map<String, Integer> topicCount = new HashMap<>();
        
        for (Student student : matrix.getAllStudents()) {
            student.getSkills().keySet().forEach(skill -> 
                skillCount.merge(skill.getId(), 1, Integer::sum));
            student.getInterests().keySet().forEach(topic -> 
                topicCount.merge(topic.getId(), 1, Integer::sum));
        }
        
        System.out.println("Habilidades mais comuns:");
        skillCount.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(5)
            .forEach(entry -> System.out.println("  " + entry.getKey() + ": " + entry.getValue()));
            
        System.out.println("Temas mais populares:");
        topicCount.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(5)
            .forEach(entry -> System.out.println("  " + entry.getKey() + ": " + entry.getValue()));
    }
    
    public double calculateSystemCoverage() {
        int totalConnections = 0;
        int possibleConnections = matrix.getAllStudents().size() * matrix.getAllOpportunities().size();
        
        for (Student student : matrix.getAllStudents()) {
            for (Opportunity opp : matrix.getAllOpportunities()) {
                if (hasConnection(student, opp)) {
                    totalConnections++;
                }
            }
        }
        
        return possibleConnections > 0 ? (double) totalConnections / possibleConnections : 0.0;
    }
    
    private boolean hasConnection(Student student, Opportunity opp) {
        return student.getSkills().keySet().stream()
            .anyMatch(skill -> opp.getRequiredSkills().containsKey(skill)) ||
               student.getInterests().keySet().stream()
            .anyMatch(topic -> opp.getRelatedTopics().containsKey(topic));
    }
}
