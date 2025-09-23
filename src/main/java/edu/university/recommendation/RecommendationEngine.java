package edu.university.recommendation;

import edu.university.recommendation.core.MatchingMatrix;
import edu.university.recommendation.core.ScoreCalculator;
import edu.university.recommendation.core.EnhancedScoreCalculator;
import edu.university.recommendation.core.RecommendationCache;
import edu.university.recommendation.model.Student;
import edu.university.recommendation.model.Opportunity;
import edu.university.recommendation.config.RecommendationConfig;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ForkJoinPool;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.stream.Collectors;

/**
 * Enhanced recommendation engine with parallel processing, intelligent caching,
 * and advanced scoring algorithms for superior performance and accuracy.
 * 
 * @author Enhanced University Recommendation System
 * @version 2.1
 */
public class RecommendationEngine {
    private static final Logger LOGGER = Logger.getLogger(RecommendationEngine.class.getName());
    
    private final MatchingMatrix matrix;
    private final ScoreCalculator basicCalculator;
    private final EnhancedScoreCalculator enhancedCalculator;
    private final RecommendationCache cache;
    private final RecommendationConfig config;
    private final ForkJoinPool parallelPool;
    
    // Performance settings
    private boolean useEnhancedScoring = true;
    private boolean useCaching = true;
    private boolean useParallelProcessing = true;
    private int parallelThreshold = 10; // Use parallel processing for 10+ opportunities
    
    /**
     * Constructs a new enhanced RecommendationEngine.
     */
    public RecommendationEngine() {
        this.matrix = new MatchingMatrix();
        this.basicCalculator = new ScoreCalculator();
        this.enhancedCalculator = new EnhancedScoreCalculator();
        this.cache = new RecommendationCache();
        this.config = new RecommendationConfig();
        this.parallelPool = new ForkJoinPool(Runtime.getRuntime().availableProcessors());
        
        LOGGER.info("Enhanced RecommendationEngine initialized with parallel processing and caching");
    }
    
    /**
     * Generates personalized opportunity recommendations with enhanced algorithms.
     * 
     * @param student The student to generate recommendations for
     * @param limit Maximum number of recommendations to return
     * @return List of recommended opportunities, sorted by compatibility score
     * @throws IllegalArgumentException if student is null or limit is negative
     */
    public List<Opportunity> recommend(Student student, int limit) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        if (limit < 0) {
            throw new IllegalArgumentException("Limit cannot be negative");
        }
        
        LOGGER.info(String.format("Generating %d recommendations for student: %s", limit, student.getId()));
        
        // Check cache first
        if (useCaching) {
            Optional<List<Opportunity>> cached = cache.get(student.getId(), limit);
            if (cached.isPresent()) {
                LOGGER.fine("Returning cached recommendations for student: " + student.getId());
                return cached.get();
            }
        }
        
        long startTime = System.currentTimeMillis();
        
        // Generate recommendations
        List<Opportunity> recommendations = generateRecommendations(student, limit);
        
        // Cache the results
        if (useCaching && !recommendations.isEmpty()) {
            cache.put(student.getId(), limit, recommendations);
        }
        
        // Record recommendations for novelty tracking
        if (useEnhancedScoring) {
            recommendations.forEach(opp -> enhancedCalculator.recordRecommendation(student, opp));
        }
        
        long duration = System.currentTimeMillis() - startTime;
        LOGGER.info(String.format("Generated %d recommendations for student %s in %dms", 
                   recommendations.size(), student.getId(), duration));
        
        return recommendations;
    }
    
    /**
     * Generates recommendations using the configured algorithm.
     */
    private List<Opportunity> generateRecommendations(Student student, int limit) {
        Collection<Opportunity> opportunities = matrix.getAllOpportunities();
        
        if (opportunities.isEmpty()) {
            return new ArrayList<>();
        }
        
        // Choose processing strategy based on data size and configuration
        if (useParallelProcessing && opportunities.size() >= parallelThreshold) {
            return generateRecommendationsParallel(student, opportunities, limit);
        } else {
            return generateRecommendationsSequential(student, opportunities, limit);
        }
    }
    
    /**
     * Generates recommendations using parallel processing.
     */
    private List<Opportunity> generateRecommendationsParallel(Student student, 
                                                            Collection<Opportunity> opportunities, 
                                                            int limit) {
        LOGGER.fine("Using parallel processing for recommendation generation");
        
        Collection<Student> allStudents = useEnhancedScoring ? matrix.getAllStudents() : null;
        
        Map<Opportunity, Double> scores = opportunities.parallelStream()
            .collect(Collectors.toConcurrentMap(
                opp -> opp,
                opp -> calculateScore(student, opp, allStudents),
                (existing, replacement) -> existing
            ));
        
        return scores.entrySet().stream()
            .filter(entry -> entry.getValue() > 0)
            .sorted(Map.Entry.<Opportunity, Double>comparingByValue().reversed())
            .limit(limit)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }
    
    /**
     * Generates recommendations using sequential processing.
     */
    private List<Opportunity> generateRecommendationsSequential(Student student, 
                                                               Collection<Opportunity> opportunities, 
                                                               int limit) {
        LOGGER.fine("Using sequential processing for recommendation generation");
        
        Collection<Student> allStudents = useEnhancedScoring ? matrix.getAllStudents() : null;
        Map<Opportunity, Double> scores = new HashMap<>();
        
        for (Opportunity opp : opportunities) {
            double score = calculateScore(student, opp, allStudents);
            if (score > 0) {
                scores.put(opp, score);
            }
        }
        
        return scores.entrySet().stream()
            .sorted(Map.Entry.<Opportunity, Double>comparingByValue().reversed())
            .limit(limit)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }
    
    /**
     * Calculates compatibility score using the configured algorithm.
     */
    private double calculateScore(Student student, Opportunity opportunity, Collection<Student> allStudents) {
        if (useEnhancedScoring && allStudents != null) {
            return enhancedCalculator.calculateEnhancedCompatibility(student, opportunity, allStudents);
        } else {
            return basicCalculator.calculateCompatibility(student, opportunity);
        }
    }
    
    /**
     * Generates batch recommendations for multiple students efficiently.
     */
    public Map<String, List<Opportunity>> recommendBatch(Collection<String> studentIds, int limit) {
        LOGGER.info(String.format("Generating batch recommendations for %d students", studentIds.size()));
        
        long startTime = System.currentTimeMillis();
        
        Map<String, List<Opportunity>> results = new HashMap<>();
        
        if (useParallelProcessing && studentIds.size() >= 5) {
            // Parallel batch processing
            List<CompletableFuture<Map.Entry<String, List<Opportunity>>>> futures = studentIds.stream()
                .map(studentId -> CompletableFuture.supplyAsync(() -> {
                    Student student = matrix.getStudent(studentId);
                    if (student != null) {
                        List<Opportunity> recommendations = recommend(student, limit);
                        return (Map.Entry<String, List<Opportunity>>) Map.entry(studentId, recommendations);
                    }
                    List<Opportunity> emptyList = new ArrayList<>();
                    return (Map.Entry<String, List<Opportunity>>) Map.entry(studentId, emptyList);
                }, parallelPool))
                .collect(Collectors.toList());
            
            // Collect results
            for (CompletableFuture<Map.Entry<String, List<Opportunity>>> future : futures) {
                try {
                    Map.Entry<String, List<Opportunity>> result = future.get();
                    results.put(result.getKey(), result.getValue());
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "Failed to generate recommendations in batch", e);
                }
            }
        } else {
            // Sequential batch processing
            for (String studentId : studentIds) {
                Student student = matrix.getStudent(studentId);
                if (student != null) {
                    results.put(studentId, recommend(student, limit));
                } else {
                    results.put(studentId, new ArrayList<>());
                }
            }
        }
        
        long duration = System.currentTimeMillis() - startTime;
        LOGGER.info(String.format("Completed batch recommendations for %d students in %dms", 
                   studentIds.size(), duration));
        
        return results;
    }
    
    /**
     * Gets comprehensive system performance statistics.
     */
    public Map<String, Object> getPerformanceStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // Cache statistics
        if (useCaching) {
            stats.put("cache", cache.getStatistics());
        }
        
        // Enhanced calculator statistics
        if (useEnhancedScoring) {
            stats.put("enhancedCalculator", enhancedCalculator.getCacheStats());
        }
        
        // System configuration
        stats.put("useEnhancedScoring", useEnhancedScoring);
        stats.put("useCaching", useCaching);
        stats.put("useParallelProcessing", useParallelProcessing);
        stats.put("parallelThreshold", parallelThreshold);
        stats.put("availableProcessors", Runtime.getRuntime().availableProcessors());
        
        return stats;
    }
    
    /**
     * Loads data from the specified file into the matching matrix.
     * 
     * @param filename Path to the data file
     * @throws RuntimeException if file cannot be loaded
     */
    public void loadData(String filename) {
        LOGGER.info("Loading data from file: " + filename);
        try {
            matrix.loadFromFile(filename);
            
            // Clear caches after data reload
            if (useCaching) {
                cache.clear();
            }
            if (useEnhancedScoring) {
                enhancedCalculator.clearCache();
            }
            
            LOGGER.info("Data loaded successfully");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to load data from file: " + filename, e);
            throw e;
        }
    }
    
    /**
     * Gets the underlying matching matrix.
     * 
     * @return The matching matrix instance
     */
    public MatchingMatrix getMatrix() {
        return matrix;
    }
    
    /**
     * Configures the recommendation engine behavior.
     */
    public void configure(boolean useEnhancedScoring, boolean useCaching, boolean useParallelProcessing) {
        this.useEnhancedScoring = useEnhancedScoring;
        this.useCaching = useCaching;
        this.useParallelProcessing = useParallelProcessing;
        
        LOGGER.info(String.format("Engine configured: enhanced=%b, caching=%b, parallel=%b", 
                   useEnhancedScoring, useCaching, useParallelProcessing));
    }
    
    /**
     * Performs maintenance tasks like cache cleanup.
     */
    public void performMaintenance() {
        if (useCaching) {
            cache.cleanupExpired();
        }
        
        // Force garbage collection for better memory management
        System.gc();
        
        LOGGER.info("Maintenance tasks completed");
    }
    
    /**
     * Shuts down the recommendation engine and releases resources.
     */
    public void shutdown() {
        parallelPool.shutdown();
        LOGGER.info("RecommendationEngine shutdown completed");
    }
}
