#!/bin/bash
# Career Navigator - Build & Run Script
# Requirements: Java 17+ (JDK)

echo "=== Career Navigator Build Script ==="

# Create output directory
mkdir -p out data

# Compile all Java files
echo "Compiling..."
javac -d out --release 17 \
  src/careernavigator/model/User.java \
  src/careernavigator/model/AssessmentResult.java \
  src/careernavigator/util/FileManager.java \
  src/careernavigator/auth/AuthenticationManager.java \
  src/careernavigator/model/ProfileManager.java \
  src/careernavigator/assessment/SkillAssessment.java \
  src/careernavigator/recommendation/CareerRecommendationEngine.java \
  src/careernavigator/recommendation/SkillGapAnalyzer.java \
  src/careernavigator/roadmap/RoadmapGenerator.java \
  src/careernavigator/recommendation/ProjectRecommendation.java \
  src/careernavigator/recommendation/CertificationRecommendation.java \
  src/careernavigator/tracker/ProgressTracker.java \
  src/careernavigator/tracker/PlacementReadinessAnalyzer.java \
  src/careernavigator/CareerNavigatorApp.java

if [ $? -eq 0 ]; then
  echo "Compilation successful!"
  echo "Running Career Navigator..."
  cd out && java careernavigator.CareerNavigatorApp
else
  echo "Compilation failed."
fi
