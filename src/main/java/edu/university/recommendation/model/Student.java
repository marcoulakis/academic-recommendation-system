package edu.university.recommendation.model;

import java.util.*;

public class Student {
    private final String id;
    private final Map<Skill, Double> skills = new HashMap<>();
    private final Map<Topic, Double> interests = new HashMap<>();
    
    public Student(String id) {
        this.id = id;
    }
    
    public void addSkill(Skill skill, double level) {
        skills.put(skill, level);
    }
    
    public void addInterest(Topic topic, double level) {
        interests.put(topic, level);
    }
    
    public String getId() { return id; }
    public Map<Skill, Double> getSkills() { return Collections.unmodifiableMap(skills); }
    public Map<Topic, Double> getInterests() { return Collections.unmodifiableMap(interests); }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student student)) return false;
        return Objects.equals(id, student.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Student{id='" + id + "'}";
    }
}
