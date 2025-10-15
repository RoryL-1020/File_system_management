# Virtual Scroll Access System (VSAS)

## SOFT2412/COMP9412 Assignment 2 - Team T29-07

### Team Members & Roles

| Name | UniKey | Role | GitHub |
|------|--------|------|--------|
| [Student 1] | zfan0830 | Product Owner | @zfan0830 |
| [Student 2] | [UniKey] | Scrum Master | @[username] |
| [Student 3] | [UniKey] | Developer | @[username] |

### Project Description
Virtual Scroll Access System (VSAS) is a digital repository system that allows users to access, upload, and download digital scrolls (binary files). The system includes user management, scroll management, and search capabilities.

### Development Methodology
- **Framework**: Scrum
- **Sprint Duration**: 1 week
- **Total Sprints**: 3 (+ Sprint 0 for setup)

### Technology Stack
- **Language**: Java 11+
- **Build Tool**: Gradle
- **CI/CD**: Jenkins
- **Testing**: JUnit
- **Version Control**: Git

### Project Structure
```
VSAS/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── vsas/
│   │               ├── controller/
│   │               ├── model/
│   │               ├── view/
│   │               └── utils/
│   └── test/
│       └── java/
├── docs/
│   ├── sprints/
│   ├── user-stories/
│   └── meetings/
├── gradle/
├── .gitignore
├── build.gradle
├── Jenkinsfile
└── README.md
```

### Getting Started
**Prerequisites**: Java 11 or higher

1. Clone the repository
2. Build the project:
   - Linux/Mac: `./gradlew build`
   - Windows PowerShell: `.\gradlew.bat build`
3. Run tests:
   - Linux/Mac: `./gradlew test`
   - Windows PowerShell: `.\gradlew.bat test`
4. Start the application:
   - Linux/Mac: `./gradlew run`
   - Windows PowerShell: `.\gradlew.bat run`

### Sprint Schedule
- **Sprint 0**: Week 9 - Project Setup
- **Sprint 1**: Week 9-10 - Core User Management
- **Sprint 2**: Week 10-11 - Scroll Management
- **Sprint 3**: Week 11-12 - Search & Polish

### CI/CD Pipeline
Our Jenkins pipeline automatically:
- Builds the project on every commit
- Runs all unit tests
- Generates code coverage reports (target: >75%)
- Deploys to staging environment
