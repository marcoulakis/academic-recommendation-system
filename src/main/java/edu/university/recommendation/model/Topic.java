package edu.university.recommendation.model;

import java.util.Objects;

public class Topic {
    private final String id;
    
    public Topic(String id) {
        this.id = id;
    }
    
    public String getId() { return id; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Topic topic)) return false;
        return Objects.equals(id, topic.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Topic{id='" + id + "'}";
    }
}
