# Sistema Inteligente de Recomendações Acadêmicas

## Instalação e Execução

### Pré-requisitos
- Java 21 ou superior

### Executar o Sistema
```bash
# Compilar e executar
./test.sh

# Executar aplicação
java -cp target/classes edu.university.recommendation.Application
```

### Compilação Manual
```bash
mkdir -p target/classes
javac -d target/classes -sourcepath src/main/java src/main/java/edu/university/recommendation/Application.java
java -cp target/classes edu.university.recommendation.Application
```

## Funcionalidades

1. **Recomendações**: Digite ID do estudante (ex: "aluno1", "aluno2")
2. **Listagens**: Visualize estudantes e oportunidades
3. **Detalhes**: Informações completas de perfis
4. **Estatísticas**: Análise do sistema
5. **Métricas**: Performance e contadores
6. **Validação**: Verificação de dados

## Dados

O sistema carrega dados do arquivo `grafo.txt` automaticamente.

## Configuração

Arquivo opcional: `src/main/resources/recommendation.properties`

```properties
skill.multiplier=2.0
topic.multiplier=1.5
cache.ttl.minutes=5
parallel.processing.enabled=true
```







