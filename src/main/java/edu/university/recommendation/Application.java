package edu.university.recommendation;

import edu.university.recommendation.cli.CommandProcessor;
import edu.university.recommendation.metrics.PerformanceMetrics;

/**
 * Sistema de Recomendação de Oportunidades Universitárias
 * University Opportunity Recommendation System
 * 
 * Este sistema implementa uma solução baseada em matriz de compatibilidade
 * para recomendar oportunidades acadêmicas aos estudantes universitários.
 * 
 * @author Sistema de Recomendação Universitária
 * @version 2.0.0
 * @since 2025
 */
public class Application {
    
    private static final String SYSTEM_NAME = "Sistema Inteligente de Recomendações Acadêmicas";
    private static final String VERSION = "2.0.0";
    private static final String AUTHOR = "Projeto TG - Universidade";
    
    /**
     * Ponto de entrada principal do sistema
     * Main entry point of the system
     * 
     * @param args argumentos da linha de comando (não utilizados)
     */
    public static void main(String[] args) {
        printHeader();
        
        try {
            // Inicializar métricas de performance
            PerformanceMetrics metrics = PerformanceMetrics.getInstance();
            long startTime = System.currentTimeMillis();
            
            // Inicializar processador de comandos
            CommandProcessor processor = new CommandProcessor();
            
            // Registrar tempo de inicialização
            long initTime = System.currentTimeMillis() - startTime;
            metrics.recordTiming("system_initialization", initTime);
            
            System.out.println("✓ Sistema inicializado com sucesso em " + initTime + "ms");
            System.out.println("✓ Métricas de performance ativadas");
            System.out.println("✓ Cache inteligente configurado");
            System.out.println("✓ Processamento paralelo disponível");
            System.out.println();
            
            // Iniciar interface de usuário
            processor.start();
            
        } catch (Exception e) {
            System.err.println("✗ Erro crítico na aplicação: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
        
        printFooter();
    }
    
    /**
     * Imprime o cabeçalho do sistema com informações autorais
     */
    private static void printHeader() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                              ║");
        System.out.println("║           " + SYSTEM_NAME + "           ║");
        System.out.println("║                                                              ║");
        System.out.println("║  Versão: " + VERSION + "                                            ║");
        System.out.println("║  Autor: " + AUTHOR + "                        ║");
        System.out.println("║                                                              ║");
        System.out.println("║  Sistema baseado em matriz de compatibilidade para          ║");
        System.out.println("║  recomendação de oportunidades acadêmicas                   ║");
        System.out.println("║                                                              ║");
        System.out.println("║  Contribui para ODS 4 (Educação de Qualidade) e            ║");
        System.out.println("║  ODS 8 (Trabalho Decente e Crescimento Econômico)          ║");
        System.out.println("║                                                              ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
    }
    
    /**
     * Imprime o rodapé do sistema
     */
    private static void printFooter() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║  Obrigado por usar o Sistema de Recomendação Universitária! ║");
        System.out.println("║                                                              ║");
        System.out.println("║  Para suporte técnico ou melhorias, consulte a             ║");
        System.out.println("║  documentação do projeto ou entre em contato.              ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }
}
