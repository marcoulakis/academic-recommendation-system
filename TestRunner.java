import edu.university.recommendation.RecommendationEngine;
import edu.university.recommendation.model.*;

public class TestRunner {
    public static void main(String[] args) {
        System.out.println("Testing new recommendation system...");
        
        try {
            RecommendationEngine engine = new RecommendationEngine();
            engine.loadData("grafo.txt");
            
            System.out.println("System loaded successfully!");
            System.out.println("Students: " + engine.getMatrix().getAllStudents().size());
            System.out.println("Opportunities: " + engine.getMatrix().getAllOpportunities().size());
            
            // Test recommendation for first student
            if (!engine.getMatrix().getAllStudents().isEmpty()) {
                Student firstStudent = engine.getMatrix().getAllStudents().iterator().next();
                var recommendations = engine.recommend(firstStudent, 3);
                
                System.out.println("\nRecommendations for " + firstStudent.getId() + ":");
                recommendations.forEach(opp -> System.out.println("- " + opp.getId()));
            }
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
