package edu.university.recommendation.core;

import edu.university.recommendation.model.*;
import edu.university.recommendation.config.RecommendationConfig;
import java.util.logging.Logger;

/**
 * Calculates compatibility scores between students and opportunities.
 * Uses weighted scoring based on skill matching and topic interests.
 */
public class ScoreCalculator {
    private static final Logger LOGGER = Logger.getLogger(ScoreCalculator.class.getName());
    
    private final double skillMultiplier;
    private final double topicMultiplier;
    
    /**
     * Creates a ScoreCalculator with default configuration.
     */
    public ScoreCalculator() {
        RecommendationConfig config = new RecommendationConfig();
        this.skillMultiplier = config.getSkillMultiplier();
        this.topicMultiplier = config.getTopicMultiplier();
        
        LOGGER.info(String.format("ScoreCalculator initialized with skill multiplier: %.1f, topic multiplier: %.1f", 
                   skillMultiplier, topicMultiplier));
    }
    
    /**
     * Calculates compatibility score between a student and an opportunity.
     * 
     * @param student The student
     * @param opportunity The opportunity
     * @return Compatibility score (higher is better)
     */
    public double calculateCompatibility(Student student, Opportunity opportunity) {
        if (student == null || opportunity == null) {
            return 0.0;
        }
        
        double skillScore = calculateSkillMatch(student, opportunity);
        double topicScore = calculateTopicMatch(student, opportunity);
        
        double totalScore = (skillScore * skillMultiplier) + (topicScore * topicMultiplier);
        
        LOGGER.fine(String.format("Compatibility score for %s -> %s: %.2f (skills: %.2f, topics: %.2f)", 
                   student.getId(), opportunity.getId(), totalScore, skillScore, topicScore));
        
        return totalScore;
    }
    
    /**
     * Calculates skill matching score between student and opportunity.
     */
    private double calculateSkillMatch(Student student, Opportunity opportunity) {
        double totalMatch = 0.0;
        int matchCount = 0;
        
        for (var skillEntry : opportunity.getRequiredSkills().entrySet()) {
            Skill skill = skillEntry.getKey();
            double requiredLevel = skillEntry.getValue();
            
            if (student.getSkills().containsKey(skill)) {
                double studentLevel = student.getSkills().get(skill);
                totalMatch += Math.min(studentLevel, requiredLevel);
                matchCount++;
            }
        }
        
        return matchCount > 0 ? totalMatch / matchCount : 0.0;
    }
    
    /**
     * Calculates topic interest matching score between student and opportunity.
     */
    private double calculateTopicMatch(Student student, Opportunity opportunity) {
        double totalMatch = 0.0;
        int matchCount = 0;
        
        for (var topicEntry : opportunity.getRelatedTopics().entrySet()) {
            Topic topic = topicEntry.getKey();
            double relevance = topicEntry.getValue();
            
            if (student.getInterests().containsKey(topic)) {
                double interestLevel = student.getInterests().get(topic);
                totalMatch += interestLevel * relevance;
                matchCount++;
            }
        }
        
        return matchCount > 0 ? totalMatch / matchCount : 0.0;
    }
}
