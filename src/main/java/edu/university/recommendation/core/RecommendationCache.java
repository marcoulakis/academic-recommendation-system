package edu.university.recommendation.core;

import edu.university.recommendation.model.Opportunity;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.logging.Logger;

/**
 * Intelligent caching system for recommendations with TTL and LRU eviction.
 * Provides significant performance improvements for frequently accessed data.
 * 
 * @author Enhanced Recommendation System
 * @version 2.1
 */
public class RecommendationCache {
    private static final Logger LOGGER = Logger.getLogger(RecommendationCache.class.getName());
    
    private static final long DEFAULT_TTL_MS = 300_000; // 5 minutes
    private static final int DEFAULT_MAX_SIZE = 1000;
    
    private final Map<String, CacheEntry> cache;
    private final Queue<String> accessOrder;
    private final long ttlMs;
    private final int maxSize;
    
    // Performance metrics
    private long hits = 0;
    private long misses = 0;
    private long evictions = 0;
    
    /**
     * Cache entry with timestamp and access tracking.
     */
    private static class CacheEntry {
        final List<Opportunity> recommendations;
        final long timestamp;
        long lastAccessed;
        int accessCount;
        
        CacheEntry(List<Opportunity> recommendations) {
            this.recommendations = new ArrayList<>(recommendations);
            this.timestamp = System.currentTimeMillis();
            this.lastAccessed = timestamp;
            this.accessCount = 1;
        }
        
        boolean isExpired(long ttlMs) {
            return System.currentTimeMillis() - timestamp > ttlMs;
        }
        
        void recordAccess() {
            this.lastAccessed = System.currentTimeMillis();
            this.accessCount++;
        }
    }
    
    /**
     * Creates a cache with default settings.
     */
    public RecommendationCache() {
        this(DEFAULT_TTL_MS, DEFAULT_MAX_SIZE);
    }
    
    /**
     * Creates a cache with custom settings.
     */
    public RecommendationCache(long ttlMs, int maxSize) {
        this.cache = new ConcurrentHashMap<>();
        this.accessOrder = new ConcurrentLinkedQueue<>();
        this.ttlMs = ttlMs;
        this.maxSize = maxSize;
        
        LOGGER.info(String.format("RecommendationCache initialized: TTL=%dms, MaxSize=%d", ttlMs, maxSize));
    }
    
    /**
     * Gets cached recommendations for a student.
     */
    public Optional<List<Opportunity>> get(String studentId, int limit) {
        String key = generateKey(studentId, limit);
        CacheEntry entry = cache.get(key);
        
        if (entry == null) {
            misses++;
            return Optional.empty();
        }
        
        if (entry.isExpired(ttlMs)) {
            cache.remove(key);
            accessOrder.remove(key);
            misses++;
            return Optional.empty();
        }
        
        entry.recordAccess();
        hits++;
        
        // Update access order for LRU
        accessOrder.remove(key);
        accessOrder.offer(key);
        
        LOGGER.fine(String.format("Cache hit for student %s (limit %d)", studentId, limit));
        return Optional.of(new ArrayList<>(entry.recommendations));
    }
    
    /**
     * Caches recommendations for a student.
     */
    public void put(String studentId, int limit, List<Opportunity> recommendations) {
        if (recommendations == null || recommendations.isEmpty()) {
            return;
        }
        
        String key = generateKey(studentId, limit);
        
        // Ensure cache size limit
        while (cache.size() >= maxSize) {
            evictLeastRecentlyUsed();
        }
        
        CacheEntry entry = new CacheEntry(recommendations);
        cache.put(key, entry);
        accessOrder.offer(key);
        
        LOGGER.fine(String.format("Cached %d recommendations for student %s (limit %d)", 
                   recommendations.size(), studentId, limit));
    }
    
    /**
     * Invalidates cache entries for a specific student.
     */
    public void invalidateStudent(String studentId) {
        List<String> keysToRemove = cache.keySet().stream()
            .filter(key -> key.startsWith(studentId + ":"))
            .toList();
        
        for (String key : keysToRemove) {
            cache.remove(key);
            accessOrder.remove(key);
        }
        
        if (!keysToRemove.isEmpty()) {
            LOGGER.info(String.format("Invalidated %d cache entries for student %s", 
                       keysToRemove.size(), studentId));
        }
    }
    
    /**
     * Clears all cached entries.
     */
    public void clear() {
        int size = cache.size();
        cache.clear();
        accessOrder.clear();
        
        LOGGER.info(String.format("Cache cleared: removed %d entries", size));
    }
    
    /**
     * Removes expired entries from the cache.
     */
    public void cleanupExpired() {
        long currentTime = System.currentTimeMillis();
        List<String> expiredKeys = new ArrayList<>();
        
        for (Map.Entry<String, CacheEntry> entry : cache.entrySet()) {
            if (entry.getValue().isExpired(ttlMs)) {
                expiredKeys.add(entry.getKey());
            }
        }
        
        for (String key : expiredKeys) {
            cache.remove(key);
            accessOrder.remove(key);
        }
        
        if (!expiredKeys.isEmpty()) {
            LOGGER.fine(String.format("Cleaned up %d expired cache entries", expiredKeys.size()));
        }
    }
    
    /**
     * Gets comprehensive cache statistics.
     */
    public Map<String, Object> getStatistics() {
        cleanupExpired(); // Clean before reporting stats
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("size", cache.size());
        stats.put("maxSize", maxSize);
        stats.put("hits", hits);
        stats.put("misses", misses);
        stats.put("evictions", evictions);
        stats.put("hitRate", getHitRate());
        stats.put("ttlMs", ttlMs);
        
        // Calculate average access count
        double avgAccessCount = cache.values().stream()
            .mapToInt(entry -> entry.accessCount)
            .average()
            .orElse(0.0);
        stats.put("avgAccessCount", avgAccessCount);
        
        return stats;
    }
    
    /**
     * Gets the cache hit rate as a percentage.
     */
    public double getHitRate() {
        long total = hits + misses;
        return total == 0 ? 0.0 : (double) hits / total * 100.0;
    }
    
    /**
     * Gets the most frequently accessed cache entries.
     */
    public List<Map<String, Object>> getTopEntries(int limit) {
        return cache.entrySet().stream()
            .sorted((e1, e2) -> Integer.compare(e2.getValue().accessCount, e1.getValue().accessCount))
            .limit(limit)
            .map(entry -> {
                Map<String, Object> info = new HashMap<>();
                info.put("key", entry.getKey());
                info.put("accessCount", entry.getValue().accessCount);
                info.put("age", System.currentTimeMillis() - entry.getValue().timestamp);
                info.put("recommendationCount", entry.getValue().recommendations.size());
                return info;
            })
            .toList();
    }
    
    /**
     * Generates a cache key for student and limit combination.
     */
    private String generateKey(String studentId, int limit) {
        return studentId + ":" + limit;
    }
    
    /**
     * Evicts the least recently used entry.
     */
    private void evictLeastRecentlyUsed() {
        String oldestKey = accessOrder.poll();
        if (oldestKey != null) {
            cache.remove(oldestKey);
            evictions++;
            LOGGER.fine("Evicted LRU cache entry: " + oldestKey);
        }
    }
    
    /**
     * Preloads cache with recommendations for active students.
     */
    public void preload(Collection<String> studentIds, int defaultLimit, 
                       java.util.function.Function<String, List<Opportunity>> recommendationProvider) {
        LOGGER.info(String.format("Preloading cache for %d students", studentIds.size()));
        
        int preloaded = 0;
        for (String studentId : studentIds) {
            try {
                List<Opportunity> recommendations = recommendationProvider.apply(studentId);
                if (recommendations != null && !recommendations.isEmpty()) {
                    put(studentId, defaultLimit, recommendations);
                    preloaded++;
                }
            } catch (Exception e) {
                LOGGER.warning(String.format("Failed to preload recommendations for student %s: %s", 
                              studentId, e.getMessage()));
            }
        }
        
        LOGGER.info(String.format("Cache preloading completed: %d/%d students", preloaded, studentIds.size()));
    }
}
