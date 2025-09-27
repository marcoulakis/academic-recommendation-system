package edu.university.recommendation.cli;

import edu.university.recommendation.RecommendationEngine;
import edu.university.recommendation.core.MatchingMatrix;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class CommandProcessorTest {
    
    private CommandProcessor processor;
    private ByteArrayOutputStream outputStream;
    
    @BeforeEach
    void setUp() {
        MatchingMatrix matrix = new MatchingMatrix();
        RecommendationEngine engine = new RecommendationEngine(matrix);
        processor = new CommandProcessor(engine);
        
        outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream));
    }
    
    @Test
    void testProcessCommand() {
        boolean result = processor.processCommand("help");
        assertTrue(result);
        
        String output = outputStream.toString();
        assertTrue(output.contains("Comandos disponíveis"));
    }
    
    @Test
    void testInvalidCommand() {
        boolean result = processor.processCommand("invalid");
        assertTrue(result); // Should continue running
        
        String output = outputStream.toString();
        assertTrue(output.contains("Comando não reconhecido"));
    }
    
    @Test
    void testExitCommand() {
        boolean result = processor.processCommand("sair");
        assertFalse(result); // Should stop running
    }
    
    @Test
    void testShowMenu() {
        processor.showMenu();
        
        String output = outputStream.toString();
        assertTrue(output.contains("Sistema de Recomendação"));
    }
}
