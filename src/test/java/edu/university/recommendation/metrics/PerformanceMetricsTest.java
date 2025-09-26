package edu.university.recommendation.metrics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PerformanceMetricsTest {
    
    private PerformanceMetrics metrics;
    
    @BeforeEach
    void setUp() {
        metrics = PerformanceMetrics.getInstance();
        metrics.reset();
    }
    
    @Test
    void testSingleton() {
        PerformanceMetrics instance1 = PerformanceMetrics.getInstance();
        PerformanceMetrics instance2 = PerformanceMetrics.getInstance();
        assertSame(instance1, instance2);
    }
    
    @Test
    void testIncrementCounter() {
        metrics.incrementCounter("test_counter");
        metrics.incrementCounter("test_counter");
        
        assertEquals(2, metrics.getCounter("test_counter"));
    }
    
    @Test
    void testRecordTiming() {
        metrics.recordTiming("test_operation", 100);
        metrics.recordTiming("test_operation", 200);
        
        assertEquals(300, metrics.getTiming("test_operation"));
    }
    
    @Test
    void testGetAllCounters() {
        metrics.incrementCounter("counter1");
        metrics.incrementCounter("counter2");
        
        var counters = metrics.getAllCounters();
        assertTrue(counters.containsKey("counter1"));
        assertTrue(counters.containsKey("counter2"));
    }
    
    @Test
    void testReset() {
        metrics.incrementCounter("test");
        metrics.recordTiming("test_op", 100);
        
        metrics.reset();
        
        assertEquals(0, metrics.getCounter("test"));
        assertEquals(0, metrics.getTiming("test_op"));
    }
}
