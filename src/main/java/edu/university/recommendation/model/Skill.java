package edu.university.recommendation.model;

import java.util.Objects;

public class Skill {
    private final String id;
    
    public Skill(String id) {
        this.id = id;
    }
    
    public String getId() { return id; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Skill skill)) return false;
        return Objects.equals(id, skill.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Skill{id='" + id + "'}";
    }
}
