# How to Run the System

## Quick Start

1. **Compile the system:**
   ```bash
   ./test.sh
   ```

2. **Run the application:**
   ```bash
   java -cp target/classes edu.university.recommendation.Application
   ```

## Manual Compilation

If you prefer to compile manually:

```bash
# Clean and create directories
rm -rf target
mkdir -p target/classes

# Compile
javac -d target/classes -sourcepath src/main/java src/main/java/edu/university/recommendation/Application.java

# Run
java -cp target/classes edu.university.recommendation.Application
```

## System Features

- **Menu Option 1**: Get recommendations for a student (try "aluno1", "aluno2", etc.)
- **Menu Option 2**: List all students
- **Menu Option 3**: List all opportunities  
- **Menu Option 4**: Show student details
- **Menu Option 5**: Show opportunity details
- **Menu Option 6**: System statistics
- **Menu Option 7**: Performance metrics
- **Menu Option 8**: Data validation

## No External Dependencies

The system now runs with pure Java - no Maven, JUnit, or other external libraries required!
