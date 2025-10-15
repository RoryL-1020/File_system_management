# Sprint 1 Planning

## Sprint Duration
- **Start**: Week 9 Tutorial
- **End**: Week 10 Tutorial
- **Sprint Review**: Week 10 Tutorial with tutor

## Sprint Goal
Implement core user management functionality including registration, login, and guest access with basic UI framework.

## Sprint Backlog

### US-001: User Registration (5 points)
**Assigned to**: Developer 1
**Tasks**:
- [ ] Create registration form UI
- [ ] Implement UserService.register() method
- [ ] Add input validation (email, phone, username uniqueness)
- [ ] Implement password encryption using PasswordUtils
- [ ] Create UserRepository for data persistence
- [ ] Write unit tests (>75% coverage)
- [ ] Integration testing

**Definition of Done**:
- User can successfully register with all required fields
- Passwords are encrypted before storage
- Duplicate usernames are rejected
- Success/error messages displayed appropriately

### US-002: User Login (3 points)
**Assigned to**: Developer 2
**Tasks**:
- [ ] Create login form UI
- [ ] Implement UserService.login() method
- [ ] Add session management
- [ ] Implement password verification
- [ ] Handle failed login attempts
- [ ] Write unit tests (>75% coverage)
- [ ] Integration testing

**Definition of Done**:
- User can login with correct credentials
- Failed login shows appropriate error
- Session is created on successful login
- User is redirected to main page after login

### US-003: Guest Access (2 points)
**Assigned to**: Scrum Master (also develops)
**Tasks**:
- [ ] Implement guest user functionality
- [ ] Create guest view restrictions
- [ ] Add "Browse as Guest" option
- [ ] Display "Guest" status in UI
- [ ] Write unit tests (>75% coverage)

**Definition of Done**:
- Users can browse without login
- Guest users cannot upload/download
- UI clearly shows guest status

### Basic UI Framework
**Assigned to**: Product Owner (also develops)
**Tasks**:
- [ ] Create main application window
- [ ] Implement navigation menu
- [ ] Create base view classes
- [ ] Add user type display
- [ ] Implement view switching logic
- [ ] Style consistency

## Technical Tasks (Shared)

### Database Setup
- [ ] Design user table schema
- [ ] Implement database connection
- [ ] Create database initialization script
- [ ] Add connection pooling

### CI/CD Verification
- [ ] Ensure Jenkins builds on commit
- [ ] Verify test coverage reports
- [ ] Fix any pipeline issues
- [ ] Document build process

## Daily Standup Schedule
- **Tuesday**: 3:00 PM (In-person/Zoom)
- **Thursday**: 3:00 PM (In-person/Zoom)
- **Format**: What I did, What I'll do, Any blockers

## Branch Strategy for Sprint 1
```
main
  └── development
       ├── feature/US-001-user-registration
       ├── feature/US-002-user-login
       ├── feature/US-003-guest-access
       └── feature/ui-framework
```

## Acceptance Criteria Summary
By end of Sprint 1, we should have:
1. Working registration system with encrypted passwords
2. Functional login system with session management
3. Guest browsing capability
4. Basic UI that supports all three user types
5. All code with >75% test coverage
6. CI/CD pipeline running successfully

## Risk Mitigation
- **Risk**: Team members unfamiliar with Java Swing/JavaFX
  - **Mitigation**: Share tutorials, pair programming for UI tasks
  
- **Risk**: Database integration delays
  - **Mitigation**: Start with file-based storage, migrate later

- **Risk**: CI/CD setup issues
  - **Mitigation**: Developer 2 to prioritize Jenkins fixes if needed

## Notes for Team
- Commit code daily with meaningful messages
- Create Pull Requests early for feedback
- Update Jira/Trello board regularly
- Ask for help in standup if blocked
- Remember to write tests as you code, not after

## Sprint 1 Demo Preparation
For Week 10 tutorial, prepare to demonstrate:
1. Live user registration process
2. Login with registered user
3. Guest browsing functionality
4. Show test coverage report
5. Show CI/CD pipeline status
