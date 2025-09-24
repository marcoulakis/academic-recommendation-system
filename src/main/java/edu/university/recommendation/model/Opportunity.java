package edu.university.recommendation.model;

import java.util.*;

public class Opportunity {
    private final String id;
    private final Map<Skill, Double> requiredSkills = new HashMap<>();
    private final Map<Topic, Double> relatedTopics = new HashMap<>();
    
    public Opportunity(String id) {
        this.id = id;
    }
    
    public void addRequiredSkill(Skill skill, double level) {
        requiredSkills.put(skill, level);
    }
    
    public void addRelatedTopic(Topic topic, double relevance) {
        relatedTopics.put(topic, relevance);
    }
    
    public String getId() { return id; }
    public Map<Skill, Double> getRequiredSkills() { return Collections.unmodifiableMap(requiredSkills); }
    public Map<Topic, Double> getRelatedTopics() { return Collections.unmodifiableMap(relatedTopics); }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Opportunity that)) return false;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Opportunity{id='" + id + "'}";
    }
}
