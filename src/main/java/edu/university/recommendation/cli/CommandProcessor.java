package edu.university.recommendation.cli;

import edu.university.recommendation.RecommendationEngine;
import edu.university.recommendation.model.*;
import edu.university.recommendation.util.Analytics;
import edu.university.recommendation.metrics.PerformanceMetrics;
import edu.university.recommendation.config.RecommendationConfig;
import java.util.*;
import java.util.logging.Logger;

/**
 * Command-line interface processor for the recommendation system.
 * Provides interactive menu for all system operations.
 */
public class CommandProcessor {
    private static final Logger LOGGER = Logger.getLogger(CommandProcessor.class.getName());
    
    private final RecommendationEngine engine;
    private final Scanner scanner;
    private final Analytics analytics;
    private final PerformanceMetrics metrics;
    private final RecommendationConfig config;
    
    public CommandProcessor() {
        this.engine = new RecommendationEngine();
        this.scanner = new Scanner(System.in);
        this.metrics = PerformanceMetrics.getInstance();
        this.config = new RecommendationConfig();
        this.analytics = null; // Will be initialized after data loading
        
        LOGGER.info("CommandProcessor initialized");
    }
    
    /**
     * Starts the interactive command processor.
     */
    public void start() {
        System.out.println("Iniciando Sistema de Recomendação Universitária...");
        
        long startTime = System.currentTimeMillis();
        engine.loadData(config.getDefaultDataFile());
        metrics.recordTiming("data_load_time", System.currentTimeMillis() - startTime);
        
        Analytics analytics = new Analytics(engine.getMatrix());
        
        showWelcomeMessage();
        showMenu();
        
        while (true) {
            System.out.print("\nEscolha uma opção: ");
            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline
                
                if (choice == 0) break;
                
                executeCommand(choice, analytics);
                metrics.incrementCounter("commands_executed");
                
            } catch (InputMismatchException e) {
                System.out.println("Entrada inválida! Digite um número.");
                scanner.nextLine(); // Clear invalid input
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
                LOGGER.warning("Command execution error: " + e.getMessage());
            }
        }
        
        showExitMessage();
    }
    
    private void showWelcomeMessage() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("    SISTEMA DE RECOMENDAÇÃO UNIVERSITÁRIA v2.0");
        System.out.println("    Baseado em Matriz de Compatibilidade");
        System.out.println("=".repeat(60));
        System.out.printf("Estudantes carregados: %d\n", engine.getMatrix().getAllStudents().size());
        System.out.printf("Oportunidades disponíveis: %d\n", engine.getMatrix().getAllOpportunities().size());
    }
    
    private void showMenu() {
        System.out.println("\n=== MENU PRINCIPAL ===");
        System.out.println("1. Obter recomendações para estudante");
        System.out.println("2. Listar todos os estudantes");
        System.out.println("3. Listar todas as oportunidades");
        System.out.println("4. Mostrar detalhes do estudante");
        System.out.println("5. Mostrar detalhes da oportunidade");
        System.out.println("6. Mostrar estatísticas do sistema");
        System.out.println("7. Mostrar métricas de performance");
        System.out.println("8. Validar integridade dos dados");
        System.out.println("0. Sair");
    }
    
    private void executeCommand(int choice, Analytics analytics) {
        long startTime = System.currentTimeMillis();
        
        switch (choice) {
            case 1 -> handleRecommendation();
            case 2 -> listStudents();
            case 3 -> listOpportunities();
            case 4 -> showStudentDetails();
            case 5 -> showOpportunityDetails();
            case 6 -> showSystemStats(analytics);
            case 7 -> showPerformanceMetrics();
            case 8 -> validateDataIntegrity();
            default -> System.out.println("Opção inválida!");
        }
        
        metrics.recordTiming("command_execution_time", System.currentTimeMillis() - startTime);
    }
    
    private void handleRecommendation() {
        System.out.print("ID do estudante: ");
        String studentId = scanner.nextLine().trim();
        
        if (studentId.isEmpty()) {
            System.out.println("ID do estudante não pode estar vazio!");
            return;
        }
        
        Student student = engine.getMatrix().getStudent(studentId);
        if (student == null) {
            System.out.println("Estudante não encontrado!");
            metrics.incrementCounter("student_not_found");
            return;
        }
        
        System.out.printf("Número de recomendações (padrão %d): ", config.getDefaultRecommendationLimit());
        String input = scanner.nextLine().trim();
        int limit = input.isEmpty() ? config.getDefaultRecommendationLimit() : Integer.parseInt(input);
        
        long startTime = System.currentTimeMillis();
        List<Opportunity> recommendations = engine.recommend(student, limit);
        metrics.recordTiming("recommendation_time", System.currentTimeMillis() - startTime);
        metrics.incrementCounter("recommendations_generated");
        
        System.out.println("\n" + "=".repeat(50));
        System.out.printf("RECOMENDAÇÕES PARA %s\n", studentId.toUpperCase());
        System.out.println("=".repeat(50));
        
        if (recommendations.isEmpty()) {
            System.out.println("Nenhuma recomendação encontrada para este estudante.");
        } else {
            for (int i = 0; i < recommendations.size(); i++) {
                System.out.printf("%d. %s\n", i + 1, recommendations.get(i).getId());
            }
        }
    }
    
    private void listStudents() {
        Collection<Student> students = engine.getMatrix().getAllStudents();
        System.out.println("\n=== ESTUDANTES CADASTRADOS ===");
        System.out.printf("Total: %d estudantes\n", students.size());
        
        students.stream()
            .map(Student::getId)
            .sorted()
            .forEach(id -> System.out.println("• " + id));
    }
    
    private void listOpportunities() {
        Collection<Opportunity> opportunities = engine.getMatrix().getAllOpportunities();
        System.out.println("\n=== OPORTUNIDADES DISPONÍVEIS ===");
        System.out.printf("Total: %d oportunidades\n", opportunities.size());
        
        opportunities.stream()
            .map(Opportunity::getId)
            .sorted()
            .forEach(id -> System.out.println("• " + id));
    }
    
    private void showStudentDetails() {
        System.out.print("ID do estudante: ");
        String id = scanner.nextLine().trim();
        Student student = engine.getMatrix().getStudent(id);
        
        if (student == null) {
            System.out.println("Estudante não encontrado!");
            return;
        }
        
        System.out.println("\n" + "=".repeat(40));
        System.out.printf("DETALHES DO ESTUDANTE: %s\n", id.toUpperCase());
        System.out.println("=".repeat(40));
        
        System.out.println("Habilidades:");
        student.getSkills().forEach((skill, level) -> 
            System.out.printf("  • %s (nível %.1f)\n", skill.getId(), level));
            
        System.out.println("\nInteresses:");
        student.getInterests().forEach((topic, level) -> 
            System.out.printf("  • %s (nível %.1f)\n", topic.getId(), level));
    }
    
    private void showOpportunityDetails() {
        System.out.print("ID da oportunidade: ");
        String id = scanner.nextLine().trim();
        Opportunity opp = engine.getMatrix().getOpportunity(id);
        
        if (opp == null) {
            System.out.println("Oportunidade não encontrada!");
            return;
        }
        
        System.out.println("\n" + "=".repeat(40));
        System.out.printf("DETALHES DA OPORTUNIDADE: %s\n", id.toUpperCase());
        System.out.println("=".repeat(40));
        
        System.out.println("Habilidades requeridas:");
        opp.getRequiredSkills().forEach((skill, level) -> 
            System.out.printf("  • %s (nível %.1f)\n", skill.getId(), level));
            
        System.out.println("\nTemas relacionados:");
        opp.getRelatedTopics().forEach((topic, relevance) -> 
            System.out.printf("  • %s (relevância %.1f)\n", topic.getId(), relevance));
    }
    
    private void showSystemStats(Analytics analytics) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("ESTATÍSTICAS DO SISTEMA");
        System.out.println("=".repeat(50));
        
        analytics.printSystemStats();
        System.out.printf("\nCobertura do sistema: %.2f%%\n", analytics.calculateSystemCoverage() * 100);
    }
    
    private void showPerformanceMetrics() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("MÉTRICAS DE PERFORMANCE");
        System.out.println("=".repeat(50));
        
        metrics.printMetrics();
    }
    
    private void validateDataIntegrity() {
        System.out.println("\n=== VALIDAÇÃO DE INTEGRIDADE DOS DADOS ===");
        
        int studentCount = engine.getMatrix().getAllStudents().size();
        int opportunityCount = engine.getMatrix().getAllOpportunities().size();
        
        System.out.printf("✓ Estudantes carregados: %d\n", studentCount);
        System.out.printf("✓ Oportunidades carregadas: %d\n", opportunityCount);
        
        if (studentCount == 0) {
            System.out.println("⚠ Aviso: Nenhum estudante encontrado!");
        }
        
        if (opportunityCount == 0) {
            System.out.println("⚠ Aviso: Nenhuma oportunidade encontrada!");
        }
        
        System.out.println("✓ Validação concluída");
    }
    
    private void showExitMessage() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("Obrigado por usar o Sistema de Recomendação!");
        System.out.println("Sistema encerrado com sucesso.");
        System.out.println("=".repeat(50));
        
        metrics.printMetrics();
    }
}
