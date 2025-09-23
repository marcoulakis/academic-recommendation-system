package edu.university.recommendation.config;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * Adaptive configuration system that learns from user behavior and system performance
 * to automatically optimize recommendation parameters.
 * 
 * @author Enhanced Recommendation System
 * @version 2.1
 */
public class AdaptiveConfig {
    private static final Logger LOGGER = Logger.getLogger(AdaptiveConfig.class.getName());
    
    private final Map<String, Double> adaptiveWeights;
    private final Map<String, List<Double>> performanceHistory;
    private final Map<String, Integer> userPreferences;
    
    // Learning parameters
    private static final double LEARNING_RATE = 0.1;
    private static final int HISTORY_WINDOW = 100;
    private static final double MIN_WEIGHT = 0.1;
    private static final double MAX_WEIGHT = 5.0;
    
    /**
     * Creates an adaptive configuration system.
     */
    public AdaptiveConfig() {
        this.adaptiveWeights = new ConcurrentHashMap<>();
        this.performanceHistory = new ConcurrentHashMap<>();
        this.userPreferences = new ConcurrentHashMap<>();
        
        initializeDefaultWeights();
        LOGGER.info("AdaptiveConfig initialized with learning capabilities");
    }
    
    /**
     * Initializes default adaptive weights.
     */
    private void initializeDefaultWeights() {
        adaptiveWeights.put("skill_multiplier", 2.0);
        adaptiveWeights.put("topic_multiplier", 1.5);
        adaptiveWeights.put("collaborative_weight", 0.3);
        adaptiveWeights.put("novelty_bonus", 0.1);
        adaptiveWeights.put("diversity_factor", 0.2);
    }
    
    /**
     * Records user feedback to adapt weights.
     */
    public void recordUserFeedback(String studentId, String opportunityId, double satisfaction) {
        if (satisfaction < 0 || satisfaction > 1) {
            throw new IllegalArgumentException("Satisfaction must be between 0 and 1");
        }
        
        // Update user preference tracking
        String key = studentId + ":" + opportunityId;
        userPreferences.put(key, (int) (satisfaction * 10));
        
        // Adapt weights based on satisfaction
        adaptWeightsFromFeedback(satisfaction);
        
        LOGGER.fine(String.format("Recorded feedback: student=%s, opportunity=%s, satisfaction=%.2f", 
                   studentId, opportunityId, satisfaction));
    }
    
    /**
     * Records system performance metrics for adaptive learning.
     */
    public void recordPerformanceMetric(String metricName, double value) {
        performanceHistory.computeIfAbsent(metricName, k -> new ArrayList<>()).add(value);
        
        // Keep only recent history
        List<Double> history = performanceHistory.get(metricName);
        if (history.size() > HISTORY_WINDOW) {
            history.remove(0);
        }
        
        // Adapt based on performance trends
        adaptWeightsFromPerformance(metricName, history);
    }
    
    /**
     * Gets an adaptive weight with learning applied.
     */
    public double getAdaptiveWeight(String weightName) {
        return adaptiveWeights.getOrDefault(weightName, 1.0);
    }
    
    /**
     * Gets the current skill multiplier with adaptive learning.
     */
    public double getAdaptiveSkillMultiplier() {
        return getAdaptiveWeight("skill_multiplier");
    }
    
    /**
     * Gets the current topic multiplier with adaptive learning.
     */
    public double getAdaptiveTopicMultiplier() {
        return getAdaptiveWeight("topic_multiplier");
    }
    
    /**
     * Gets the current collaborative filtering weight.
     */
    public double getAdaptiveCollaborativeWeight() {
        return getAdaptiveWeight("collaborative_weight");
    }
    
    /**
     * Adapts weights based on user satisfaction feedback.
     */
    private void adaptWeightsFromFeedback(double satisfaction) {
        double adjustment = (satisfaction - 0.5) * LEARNING_RATE;
        
        // Adjust skill multiplier based on satisfaction
        if (satisfaction > 0.7) {
            // High satisfaction - slightly increase skill importance
            adjustWeight("skill_multiplier", adjustment * 0.5);
        } else if (satisfaction < 0.3) {
            // Low satisfaction - try increasing topic importance
            adjustWeight("topic_multiplier", adjustment * 0.8);
            adjustWeight("collaborative_weight", Math.abs(adjustment) * 0.3);
        }
    }
    
    /**
     * Adapts weights based on system performance metrics.
     */
    private void adaptWeightsFromPerformance(String metricName, List<Double> history) {
        if (history.size() < 10) {
            return; // Need sufficient data for trend analysis
        }
        
        double trend = calculateTrend(history);
        
        switch (metricName) {
            case "recommendation_time" -> {
                if (trend > 0.1) { // Response time increasing
                    adjustWeight("collaborative_weight", -LEARNING_RATE * 0.1);
                    LOGGER.fine("Reducing collaborative weight due to performance degradation");
                }
            }
            case "cache_hit_rate" -> {
                if (trend < -0.1) { // Hit rate decreasing
                    adjustWeight("novelty_bonus", -LEARNING_RATE * 0.05);
                    LOGGER.fine("Reducing novelty bonus to improve cache efficiency");
                }
            }
            case "user_satisfaction" -> {
                if (trend > 0.1) { // Satisfaction improving
                    // Reinforce current settings
                    double reinforcement = LEARNING_RATE * 0.02;
                    adjustWeight("diversity_factor", reinforcement);
                }
            }
        }
    }
    
    /**
     * Calculates trend in performance history using linear regression.
     */
    private double calculateTrend(List<Double> values) {
        if (values.size() < 2) {
            return 0.0;
        }
        
        int n = values.size();
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        
        for (int i = 0; i < n; i++) {
            double x = i;
            double y = values.get(i);
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumX2 += x * x;
        }
        
        double slope = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
        return slope / (sumY / n); // Normalize by average value
    }
    
    /**
     * Adjusts a weight within safe bounds.
     */
    private void adjustWeight(String weightName, double adjustment) {
        double currentWeight = adaptiveWeights.getOrDefault(weightName, 1.0);
        double newWeight = Math.max(MIN_WEIGHT, Math.min(MAX_WEIGHT, currentWeight + adjustment));
        
        if (Math.abs(newWeight - currentWeight) > 0.001) {
            adaptiveWeights.put(weightName, newWeight);
            LOGGER.fine(String.format("Adjusted %s: %.3f -> %.3f (Δ%.3f)", 
                       weightName, currentWeight, newWeight, adjustment));
        }
    }
    
    /**
     * Gets learning statistics for monitoring.
     */
    public Map<String, Object> getLearningStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // Current adaptive weights
        stats.put("adaptiveWeights", new HashMap<>(adaptiveWeights));
        
        // Performance history summary
        Map<String, Object> historyStats = new HashMap<>();
        for (Map.Entry<String, List<Double>> entry : performanceHistory.entrySet()) {
            List<Double> values = entry.getValue();
            if (!values.isEmpty()) {
                Map<String, Object> metricStats = new HashMap<>();
                metricStats.put("count", values.size());
                metricStats.put("average", values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0));
                metricStats.put("trend", calculateTrend(values));
                historyStats.put(entry.getKey(), metricStats);
            }
        }
        stats.put("performanceHistory", historyStats);
        
        // User preference summary
        stats.put("userFeedbackCount", userPreferences.size());
        if (!userPreferences.isEmpty()) {
            double avgSatisfaction = userPreferences.values().stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(5.0) / 10.0;
            stats.put("averageSatisfaction", avgSatisfaction);
        }
        
        return stats;
    }
    
    /**
     * Resets adaptive learning to default values.
     */
    public void resetLearning() {
        adaptiveWeights.clear();
        performanceHistory.clear();
        userPreferences.clear();
        initializeDefaultWeights();
        
        LOGGER.info("Adaptive learning reset to defaults");
    }
    
    /**
     * Exports current configuration for backup or analysis.
     */
    public Map<String, Object> exportConfiguration() {
        Map<String, Object> config = new HashMap<>();
        config.put("adaptiveWeights", new HashMap<>(adaptiveWeights));
        config.put("timestamp", System.currentTimeMillis());
        config.put("learningRate", LEARNING_RATE);
        config.put("historyWindow", HISTORY_WINDOW);
        
        return config;
    }
    
    /**
     * Imports configuration from backup.
     */
    public void importConfiguration(Map<String, Object> config) {
        if (config.containsKey("adaptiveWeights")) {
            @SuppressWarnings("unchecked")
            Map<String, Double> weights = (Map<String, Double>) config.get("adaptiveWeights");
            adaptiveWeights.putAll(weights);
            LOGGER.info("Imported adaptive configuration");
        }
    }
}
