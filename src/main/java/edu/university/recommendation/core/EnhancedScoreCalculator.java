package edu.university.recommendation.core;

import edu.university.recommendation.model.*;
import edu.university.recommendation.config.RecommendationConfig;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * Enhanced score calculator with dynamic weighting and collaborative filtering.
 * Implements advanced algorithms for more accurate compatibility scoring.
 * 
 * @author Enhanced Recommendation System
 * @version 2.1
 */
public class EnhancedScoreCalculator {
    private static final Logger LOGGER = Logger.getLogger(EnhancedScoreCalculator.class.getName());
    
    private final double skillMultiplier;
    private final double topicMultiplier;
    private final double collaborativeWeight;
    private final Map<String, Double> scoreCache;
    private final Map<Student, Set<Opportunity>> studentOpportunityHistory;
    
    /**
     * Creates an EnhancedScoreCalculator with advanced features.
     */
    public EnhancedScoreCalculator() {
        RecommendationConfig config = new RecommendationConfig();
        this.skillMultiplier = config.getSkillMultiplier();
        this.topicMultiplier = config.getTopicMultiplier();
        this.collaborativeWeight = 0.3; // 30% weight for collaborative filtering
        this.scoreCache = new ConcurrentHashMap<>();
        this.studentOpportunityHistory = new ConcurrentHashMap<>();
        
        LOGGER.info("EnhancedScoreCalculator initialized with collaborative filtering");
    }
    
    /**
     * Calculates enhanced compatibility score with collaborative filtering.
     */
    public double calculateEnhancedCompatibility(Student student, Opportunity opportunity, 
                                               Collection<Student> allStudents) {
        if (student == null || opportunity == null) {
            return 0.0;
        }
        
        String cacheKey = student.getId() + ":" + opportunity.getId();
        if (scoreCache.containsKey(cacheKey)) {
            return scoreCache.get(cacheKey);
        }
        
        // Base compatibility score
        double baseScore = calculateBaseCompatibility(student, opportunity);
        
        // Collaborative filtering score
        double collaborativeScore = calculateCollaborativeScore(student, opportunity, allStudents);
        
        // Dynamic weight adjustment based on student profile completeness
        double profileCompleteness = calculateProfileCompleteness(student);
        double adjustedCollaborativeWeight = collaborativeWeight * profileCompleteness;
        
        double finalScore = (baseScore * (1 - adjustedCollaborativeWeight)) + 
                           (collaborativeScore * adjustedCollaborativeWeight);
        
        // Apply novelty bonus for diverse recommendations
        finalScore += calculateNoveltyBonus(student, opportunity);
        
        scoreCache.put(cacheKey, finalScore);
        
        LOGGER.fine(String.format("Enhanced score for %s -> %s: %.3f (base: %.3f, collaborative: %.3f)", 
                   student.getId(), opportunity.getId(), finalScore, baseScore, collaborativeScore));
        
        return finalScore;
    }
    
    /**
     * Calculates base compatibility using improved skill and topic matching.
     */
    private double calculateBaseCompatibility(Student student, Opportunity opportunity) {
        double skillScore = calculateAdvancedSkillMatch(student, opportunity);
        double topicScore = calculateAdvancedTopicMatch(student, opportunity);
        
        return (skillScore * skillMultiplier) + (topicScore * topicMultiplier);
    }
    
    /**
     * Advanced skill matching with exponential decay for skill gaps.
     */
    private double calculateAdvancedSkillMatch(Student student, Opportunity opportunity) {
        double totalScore = 0.0;
        int totalSkills = opportunity.getRequiredSkills().size();
        
        if (totalSkills == 0) return 0.0;
        
        for (var skillEntry : opportunity.getRequiredSkills().entrySet()) {
            Skill skill = skillEntry.getKey();
            double requiredLevel = skillEntry.getValue();
            
            if (student.getSkills().containsKey(skill)) {
                double studentLevel = student.getSkills().get(skill);
                
                if (studentLevel >= requiredLevel) {
                    // Bonus for exceeding requirements
                    totalScore += 1.0 + (0.1 * (studentLevel - requiredLevel));
                } else {
                    // Exponential decay for skill gaps
                    double gap = requiredLevel - studentLevel;
                    totalScore += Math.exp(-gap * 0.5);
                }
            } else {
                // Penalty for missing skills, but not zero
                totalScore += 0.1;
            }
        }
        
        return totalScore / totalSkills;
    }
    
    /**
     * Advanced topic matching with interest intensity consideration.
     */
    private double calculateAdvancedTopicMatch(Student student, Opportunity opportunity) {
        double totalScore = 0.0;
        int totalTopics = opportunity.getRelatedTopics().size();
        
        if (totalTopics == 0) return 0.0;
        
        for (var topicEntry : opportunity.getRelatedTopics().entrySet()) {
            Topic topic = topicEntry.getKey();
            double relevance = topicEntry.getValue();
            
            if (student.getInterests().containsKey(topic)) {
                double interestLevel = student.getInterests().get(topic);
                // Non-linear scoring for high interest levels
                totalScore += Math.pow(interestLevel * relevance, 1.2);
            } else {
                // Small base score for topic exposure
                totalScore += 0.05 * relevance;
            }
        }
        
        return totalScore / totalTopics;
    }
    
    /**
     * Collaborative filtering based on similar students' preferences.
     */
    private double calculateCollaborativeScore(Student student, Opportunity opportunity, 
                                             Collection<Student> allStudents) {
        List<Student> similarStudents = findSimilarStudents(student, allStudents, 5);
        
        if (similarStudents.isEmpty()) {
            return 0.5; // Neutral score when no similar students found
        }
        
        double totalScore = 0.0;
        int count = 0;
        
        for (Student similar : similarStudents) {
            double similarity = calculateStudentSimilarity(student, similar);
            double baseScore = calculateBaseCompatibility(similar, opportunity);
            totalScore += baseScore * similarity;
            count++;
        }
        
        return count > 0 ? totalScore / count : 0.5;
    }
    
    /**
     * Finds students with similar skill and interest profiles.
     */
    private List<Student> findSimilarStudents(Student target, Collection<Student> allStudents, int limit) {
        return allStudents.stream()
                .filter(s -> !s.getId().equals(target.getId()))
                .sorted((s1, s2) -> Double.compare(
                    calculateStudentSimilarity(target, s2),
                    calculateStudentSimilarity(target, s1)))
                .limit(limit)
                .toList();
    }
    
    /**
     * Calculates similarity between two students using cosine similarity.
     */
    private double calculateStudentSimilarity(Student s1, Student s2) {
        Set<Skill> allSkills = new HashSet<>(s1.getSkills().keySet());
        allSkills.addAll(s2.getSkills().keySet());
        
        Set<Topic> allTopics = new HashSet<>(s1.getInterests().keySet());
        allTopics.addAll(s2.getInterests().keySet());
        
        if (allSkills.isEmpty() && allTopics.isEmpty()) {
            return 0.0;
        }
        
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;
        
        // Skills similarity
        for (Skill skill : allSkills) {
            double level1 = s1.getSkills().getOrDefault(skill, 0.0);
            double level2 = s2.getSkills().getOrDefault(skill, 0.0);
            
            dotProduct += level1 * level2;
            norm1 += level1 * level1;
            norm2 += level2 * level2;
        }
        
        // Topics similarity
        for (Topic topic : allTopics) {
            double interest1 = s1.getInterests().getOrDefault(topic, 0.0);
            double interest2 = s2.getInterests().getOrDefault(topic, 0.0);
            
            dotProduct += interest1 * interest2;
            norm1 += interest1 * interest1;
            norm2 += interest2 * interest2;
        }
        
        if (norm1 == 0.0 || norm2 == 0.0) {
            return 0.0;
        }
        
        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
    
    /**
     * Calculates profile completeness for dynamic weight adjustment.
     */
    private double calculateProfileCompleteness(Student student) {
        int skillCount = student.getSkills().size();
        int topicCount = student.getInterests().size();
        
        // Normalize based on expected profile size
        double skillCompleteness = Math.min(1.0, skillCount / 5.0);
        double topicCompleteness = Math.min(1.0, topicCount / 3.0);
        
        return (skillCompleteness + topicCompleteness) / 2.0;
    }
    
    /**
     * Calculates novelty bonus to promote diverse recommendations.
     */
    private double calculateNoveltyBonus(Student student, Opportunity opportunity) {
        Set<Opportunity> history = studentOpportunityHistory.getOrDefault(student, new HashSet<>());
        
        if (history.isEmpty()) {
            return 0.0; // No bonus for first recommendations
        }
        
        // Calculate diversity based on topic and skill differences
        double diversityScore = 0.0;
        int comparisons = 0;
        
        for (Opportunity pastOpp : history) {
            diversityScore += calculateOpportunityDiversity(opportunity, pastOpp);
            comparisons++;
        }
        
        if (comparisons == 0) {
            return 0.0;
        }
        
        double avgDiversity = diversityScore / comparisons;
        return Math.min(0.2, avgDiversity * 0.1); // Max 20% bonus
    }
    
    /**
     * Calculates diversity between two opportunities.
     */
    private double calculateOpportunityDiversity(Opportunity opp1, Opportunity opp2) {
        Set<Skill> skills1 = opp1.getRequiredSkills().keySet();
        Set<Skill> skills2 = opp2.getRequiredSkills().keySet();
        
        Set<Topic> topics1 = opp1.getRelatedTopics().keySet();
        Set<Topic> topics2 = opp2.getRelatedTopics().keySet();
        
        Set<Skill> commonSkills = new HashSet<>(skills1);
        commonSkills.retainAll(skills2);
        
        Set<Topic> commonTopics = new HashSet<>(topics1);
        commonTopics.retainAll(topics2);
        
        Set<Skill> allSkills = new HashSet<>(skills1);
        allSkills.addAll(skills2);
        
        Set<Topic> allTopics = new HashSet<>(topics1);
        allTopics.addAll(topics2);
        
        double skillDiversity = allSkills.isEmpty() ? 0.0 : 
            1.0 - (double) commonSkills.size() / allSkills.size();
        double topicDiversity = allTopics.isEmpty() ? 0.0 : 
            1.0 - (double) commonTopics.size() / allTopics.size();
        
        return (skillDiversity + topicDiversity) / 2.0;
    }
    
    /**
     * Records a recommendation for future novelty calculations.
     */
    public void recordRecommendation(Student student, Opportunity opportunity) {
        studentOpportunityHistory.computeIfAbsent(student, k -> new HashSet<>()).add(opportunity);
    }
    
    /**
     * Clears the score cache to ensure fresh calculations.
     */
    public void clearCache() {
        scoreCache.clear();
        LOGGER.info("Score cache cleared");
    }
    
    /**
     * Gets cache statistics for monitoring.
     */
    public Map<String, Object> getCacheStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("cacheSize", scoreCache.size());
        stats.put("historySize", studentOpportunityHistory.size());
        return stats;
    }
}
