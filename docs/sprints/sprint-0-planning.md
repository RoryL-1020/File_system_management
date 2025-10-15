# Sprint 0 Planning Document

## Sprint Goal
Set up the development environment, establish team roles, and prepare the foundation for VSAS development.

## Team Roles Assignment

| Role | Responsibilities | Assigned To |
|------|-----------------|-------------|
| **Product Owner** | - Manage product backlog<br>- Define user stories<br>- Prioritize features<br>- Communicate with stakeholders | zfan0830 |
| **Scrum Master** | - Facilitate Scrum events<br>- Remove impediments<br>- Ensure team follows Scrum<br>- Organize daily standups | [To be assigned] |
| **Developer 1** | - Implement features<br>- Write unit tests<br>- Code reviews<br>- Documentation | [To be assigned] |
| **Developer 2** | - Implement features<br>- Write unit tests<br>- Code reviews<br>- CI/CD maintenance | [To be assigned] |

## Sprint 0 Tasks Distribution

### Product Owner (zfan0830) - Completed Tasks:
- [x] Create initial product backlog with user stories
- [x] Set up project repository structure
- [x] Define acceptance criteria for user stories
- [x] Create README documentation
- [x] Prepare Sprint 1 planning materials

### Scrum Master - Tasks:
- [ ] Set up project management tool (Jira/Trello)
- [ ] Create Sprint boards
- [ ] Schedule daily standup meetings
- [ ] Set up communication channels (Discord/Slack)
- [ ] Document Scrum processes for the team
- [ ] Create meeting templates

### Developer 1 - Tasks:
- [ ] Set up local development environment
- [ ] Create initial Java project structure
- [ ] Implement basic Model classes (User, Scroll)
- [ ] Set up database schema design
- [ ] Write initial unit tests for models

### Developer 2 - Tasks:
- [ ] Configure Jenkins on local/cloud server
- [ ] Test CI/CD pipeline with sample builds
- [ ] Create gradle wrapper
- [ ] Set up code quality tools (Checkstyle, SpotBugs)
- [ ] Document build and deployment process

## Definition of Done (DoD)
A task is considered done when:
1. Code is written and committed to Git
2. Unit tests are written and passing
3. Code coverage is >75%
4. Code is peer-reviewed
5. Documentation is updated
6. CI/CD pipeline passes
7. Feature is integrated into main branch

## Communication Plan
- **Daily Standups**: 2x per week (minimum)
- **Sprint Planning**: Start of each sprint
- **Sprint Review**: End of each sprint with tutor
- **Sprint Retrospective**: After each sprint review
- **Communication Channel**: [To be decided by team]

## Git Workflow
1. **Main Branch**: Protected, requires PR approval
2. **Development Branch**: Integration branch
3. **Feature Branches**: Named as `feature/US-XXX-description`
4. **Pull Request Process**:
   - Create PR from feature to development
   - At least 1 reviewer required
   - All tests must pass
   - Merge after approval

## Next Steps for Team Members

### For Scrum Master:
1. Accept the Scrum Master role in the team
2. Set up Jira/Trello board with the user stories from product backlog
3. Create Discord/Slack workspace and invite team members
4. Schedule first daily standup meeting
5. Review and understand the product backlog

### For Developers:
1. Clone the repository from GitHub
2. Set up Java development environment (JDK 11+)
3. Install required tools: Git, Gradle, IDE (IntelliJ/Eclipse)
4. Run `./gradlew build` to verify setup
5. Review the product backlog and Sprint 1 user stories
6. Start familiarizing with the codebase structure

## Important Reminders
- All code must be pushed to GitHub regularly
- Use meaningful commit messages in English
- Follow the defined branching strategy
- Attend all scheduled meetings
- Update task status in project management tool daily
- Ask questions early if blocked

## Sprint 0 Deliverables Checklist
- [ ] Team roles assigned and accepted
- [ ] Development environment set up for all members
- [ ] CI/CD pipeline configured and tested
- [ ] Project management tool set up
- [ ] Communication channels established
- [ ] Initial codebase structure created
- [ ] Product backlog reviewed by all members
- [ ] Sprint 1 planning completed
