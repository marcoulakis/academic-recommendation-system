package edu.university.recommendation.metrics;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Logger;

/**
 * Tracks performance metrics for the recommendation system.
 */
public class PerformanceMetrics {
    private static final Logger LOGGER = Logger.getLogger(PerformanceMetrics.class.getName());
    
    private final ConcurrentHashMap<String, AtomicLong> counters = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicLong> timings = new ConcurrentHashMap<>();
    
    private static final PerformanceMetrics INSTANCE = new PerformanceMetrics();
    
    private PerformanceMetrics() {}
    
    public static PerformanceMetrics getInstance() {
        return INSTANCE;
    }
    
    /**
     * Increments a counter metric.
     */
    public void incrementCounter(String name) {
        counters.computeIfAbsent(name, k -> new AtomicLong(0)).incrementAndGet();
    }
    
    /**
     * Records a timing metric in milliseconds.
     */
    public void recordTiming(String name, long milliseconds) {
        timings.computeIfAbsent(name, k -> new AtomicLong(0)).addAndGet(milliseconds);
    }
    
    /**
     * Gets the value of a counter metric.
     */
    public long getCounter(String name) {
        return counters.getOrDefault(name, new AtomicLong(0)).get();
    }
    
    /**
     * Gets the total time for a timing metric.
     */
    public long getTiming(String name) {
        return timings.getOrDefault(name, new AtomicLong(0)).get();
    }
    
    /**
     * Gets all counters as a map.
     */
    public java.util.Map<String, Long> getAllCounters() {
        java.util.Map<String, Long> result = new java.util.HashMap<>();
        counters.forEach((key, value) -> result.put(key, value.get()));
        return result;
    }
    
    /**
     * Prints all metrics to the log.
     */
    public void printMetrics() {
        LOGGER.info("=== Performance Metrics ===");
        
        counters.forEach((name, value) -> 
            LOGGER.info(String.format("Counter %s: %d", name, value.get())));
            
        timings.forEach((name, value) -> 
            LOGGER.info(String.format("Timing %s: %d ms", name, value.get())));
    }
    
    /**
     * Resets all metrics.
     */
    public void reset() {
        counters.clear();
        timings.clear();
        LOGGER.info("Performance metrics reset");
    }
}
