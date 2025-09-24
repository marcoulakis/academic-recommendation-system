package edu.university.recommendation.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * Configuration management for the recommendation system.
 * Loads settings from properties file and provides default values.
 */
public class RecommendationConfig {
    private static final Logger LOGGER = Logger.getLogger(RecommendationConfig.class.getName());
    private static final String CONFIG_FILE = "recommendation.properties";
    
    private final Properties properties;
    
    // Default configuration values
    public static final double DEFAULT_SKILL_MULTIPLIER = 2.0;
    public static final double DEFAULT_TOPIC_MULTIPLIER = 1.5;
    public static final int DEFAULT_RECOMMENDATION_LIMIT = 5;
    public static final String DEFAULT_DATA_FILE = "grafo.txt";
    
    public RecommendationConfig() {
        this.properties = new Properties();
        loadConfiguration();
    }
    
    private void loadConfiguration() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input != null) {
                properties.load(input);
                LOGGER.info("Configuration loaded from " + CONFIG_FILE);
            } else {
                LOGGER.info("Configuration file not found, using defaults");
            }
        } catch (IOException e) {
            LOGGER.warning("Failed to load configuration: " + e.getMessage());
        }
    }
    
    public double getSkillMultiplier() {
        return Double.parseDouble(properties.getProperty("skill.multiplier", 
                                 String.valueOf(DEFAULT_SKILL_MULTIPLIER)));
    }
    
    public double getTopicMultiplier() {
        return Double.parseDouble(properties.getProperty("topic.multiplier", 
                                 String.valueOf(DEFAULT_TOPIC_MULTIPLIER)));
    }
    
    public int getDefaultRecommendationLimit() {
        return Integer.parseInt(properties.getProperty("recommendation.default.limit", 
                               String.valueOf(DEFAULT_RECOMMENDATION_LIMIT)));
    }
    
    public String getDefaultDataFile() {
        return properties.getProperty("data.file", DEFAULT_DATA_FILE);
    }
}
