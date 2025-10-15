# VSAS Project Setup Instructions

## Prerequisites
- Java JDK 11 or higher
- Git
- IDE (IntelliJ IDEA recommended, Eclipse also works)

## Initial Setup Steps

### 1. Clone the Repository
```bash
git clone https://github.sydney.edu.au/zfan0830/A2-T29-07.git
cd A2-T29-07
```

### 2. Download Gradle Wrapper
Since gradle-wrapper.jar is not included in the repository (as per .gitignore), you need to generate it:

**Option A: If you have Gradle installed**
```bash
gradle wrapper --gradle-version=8.4
```

**Option B: Manual download**
1. Download gradle-wrapper.jar from: https://github.com/gradle/gradle/blob/master/gradle/wrapper/gradle-wrapper.jar
2. Place it in `gradle/wrapper/` directory

### 3. Verify Setup
**On Windows:**
```bash
gradlew.bat build
```

**On Mac/Linux:**
```bash
chmod +x gradlew
./gradlew build
```

### 4. Run Tests
```bash
gradlew test
```

### 5. Generate Coverage Report
```bash
gradlew jacocoTestReport
```
Report will be available at: `build/reports/jacoco/test/html/index.html`

### 6. Import to IDE

#### IntelliJ IDEA
1. Open IntelliJ IDEA
2. Click "Open" and select the project directory
3. IntelliJ will automatically detect Gradle project
4. Wait for indexing to complete

#### Eclipse
1. Install Buildship Gradle Integration plugin
2. File -> Import -> Gradle -> Existing Gradle Project
3. Select the project directory
4. Finish

## Project Structure
```
vsas/
├── src/
│   ├── main/java/       # Source code
│   └── test/java/       # Test code
├── docs/                # Documentation
├── gradle/              # Gradle wrapper
├── build.gradle         # Build configuration
├── Jenkinsfile         # CI/CD pipeline
└── README.md           # Project overview
```

## Common Commands

### Build without tests
```bash
gradlew build -x test
```

### Run specific test class
```bash
gradlew test --tests UserTest
```

### Clean build
```bash
gradlew clean build
```

### Create executable JAR
```bash
gradlew jar
```

## Troubleshooting

### "JAVA_HOME is not set"
Set JAVA_HOME environment variable to your JDK installation path.

### "Permission denied" on Mac/Linux
```bash
chmod +x gradlew
```

### Build fails with coverage error
Ensure your tests achieve >75% code coverage or temporarily disable verification:
```bash
gradlew build -x jacocoTestCoverageVerification
```

## Development Workflow

1. Create feature branch from development
2. Write code and tests together
3. Ensure >75% code coverage
4. Commit with meaningful messages
5. Push to GitHub
6. Create Pull Request
7. Wait for CI/CD to pass
8. Get code review
9. Merge to development

## Need Help?
- Check #dev-help in team Discord/Slack
- Ask in daily standup
- Contact Scrum Master for blockers
