package edu.university.recommendation.core;

import edu.university.recommendation.model.Opportunity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

public class RecommendationCacheTest {
    
    private RecommendationCache cache;
    private List<Opportunity> testRecommendations;
    
    @BeforeEach
    void setUp() {
        cache = new RecommendationCache(100, 60000); // 100 entries, 1 minute TTL
        testRecommendations = Arrays.asList(
            new Opportunity("O1", "Test Opportunity 1"),
            new Opportunity("O2", "Test Opportunity 2")
        );
    }
    
    @Test
    void testPutAndGet() {
        String key = "student1_5";
        cache.put(key, testRecommendations);
        
        List<Opportunity> cached = cache.get(key);
        assertNotNull(cached);
        assertEquals(2, cached.size());
        assertEquals("O1", cached.get(0).getId());
    }
    
    @Test
    void testCacheMiss() {
        List<Opportunity> result = cache.get("nonexistent");
        assertNull(result);
    }
    
    @Test
    void testCacheStats() {
        String key = "student1_5";
        cache.get(key); // miss
        cache.put(key, testRecommendations);
        cache.get(key); // hit
        
        assertTrue(cache.getHitRate() > 0);
        assertEquals(1, cache.getHitCount());
        assertEquals(2, cache.getRequestCount());
    }
    
    @Test
    void testInvalidate() {
        String key = "student1_5";
        cache.put(key, testRecommendations);
        cache.invalidate(key);
        
        assertNull(cache.get(key));
    }
    
    @Test
    void testClear() {
        cache.put("key1", testRecommendations);
        cache.put("key2", testRecommendations);
        cache.clear();
        
        assertNull(cache.get("key1"));
        assertNull(cache.get("key2"));
        assertEquals(0, cache.size());
    }
}
