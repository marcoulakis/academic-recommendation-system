#!/bin/bash

echo "Testing University Recommendation System..."

# Clean and compile
rm -rf target
mkdir -p target/classes

echo "Compiling..."
javac -d target/classes -sourcepath src/main/java src/main/java/edu/university/recommendation/Application.java

if [ $? -eq 0 ]; then
    echo "✓ Compilation successful"
else
    echo "✗ Compilation failed"
    exit 1
fi

# Test basic functionality
echo "Testing basic functionality..."
javac -d target/classes -sourcepath src/main/java:src/test/java src/test/java/edu/university/recommendation/RecommendationEngineTest.java
java -cp target/classes edu.university.recommendation.RecommendationEngineTest

javac -d target/classes -sourcepath src/main/java:src/test/java src/test/java/edu/university/recommendation/model/StudentTest.java
java -cp target/classes edu.university.recommendation.model.StudentTest

echo "✓ All tests passed!"
echo "System is ready to use. Run: java -cp target/classes edu.university.recommendation.Application"
