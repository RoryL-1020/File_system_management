# Sprint 1 Summary

## Sprint Information
- **Duration**: Week 9-10
- **Sprint Goal**: 实现核心用户管理功能，包括注册、登录和访客访问
- **Team**: Kaffa (PO), Rory (SM), Leon (Dev)

---

## Completed User Stories

### ✅ US-001: User Registration (5 points)
**Status**: Completed  
**Assigned to**: Scrum Master

**Implemented Features**:
- User registration with all required fields (username, password, email, phone, full name)
- Password strength validation (min 8 chars, uppercase, lowercase, digit, special char)
- Username uniqueness check
- User ID uniqueness check
- BCrypt password encryption
- Automatic UUID generation for user ID
- Input validation and error handling

**Files Created/Modified**:
- `src/main/java/com/vsas/service/UserService.java` - register() method
- `src/main/java/com/vsas/repository/InMemoryUserRepository.java`
- `src/test/java/com/vsas/service/UserServiceTest.java`
- `src/main/java/com/vsas/controller/MainController.java` - handleRegister()

---

### ✅ US-002: User Login (3 points)
**Status**: Completed  
**Assigned to**: Developer

**Implemented Features**:
- User login with username and password
- Password verification using BCrypt
- Session management
- Error handling for invalid credentials
- User not found handling

**Files Created/Modified**:
- `src/main/java/com/vsas/service/UserService.java` - login() method
- `src/main/java/com/vsas/controller/MainController.java` - handleLogin()
- Tests in `UserServiceTest.java`

---

### ✅ US-003: Guest Access (2 points)
**Status**: Completed  
**Assigned to**: Product Owner (also UI Framework)

**Implemented Features**:
- Guest browsing without login
- Guest user restrictions (no upload/download)
- UI clearly shows guest status
- "Browse as Guest" option in main menu

**Files Created/Modified**:
- `src/main/java/com/vsas/view/ConsoleView.java` - browseAsGuest()
- `src/main/java/com/vsas/controller/MainController.java` - handleGuest()

---

### ✅ Basic UI Framework
**Status**: Completed  
**Assigned to**: Product Owner

**Implemented Features**:
- Console-based user interface
- Main menu navigation
- Login/Register views
- User type display (Guest/Regular/Admin)
- View switching logic
- Comprehensive error and success messages

**Files Created**:
- `src/main/java/com/vsas/view/ConsoleView.java`
- `src/main/java/com/vsas/view/MainView.java` (interface)
- `src/test/java/com/vsas/view/ConsoleViewTest.java`
- Multiple ConsoleView test classes

---

## Technical Achievements

### Testing
- **Total Tests**: 92
- **Pass Rate**: 100%
- **Code Coverage**: 96% (exceeds 75% requirement)
- **Test Classes**: 10

**Coverage by Package**:
- com.vsas.model: 100% instruction, 100% branch
- com.vsas.service: 100% instruction, 100% branch
- com.vsas.repository: 100% instruction, 100% branch
- com.vsas.utils: 96% instruction, 90% branch
- com.vsas.view: 98% instruction, 88% branch
- com.vsas.controller: 86% instruction, 100% branch

### Build System
- ✅ Gradle build configuration complete
- ✅ All dependencies managed properly
- ✅ JaCoCo integration successful
- ✅ Test reports generated automatically
- ✅ Custom runInteractive task for better console input

### Code Quality
- ✅ Clean, well-organized code structure
- ✅ Appropriate comments (simplified English)
- ✅ Proper exception handling
- ✅ Logging implemented (SLF4J + Logback)
- ✅ Dependency injection pattern used

---

## Sprint Metrics

### Velocity
- **Planned Story Points**: 10 (US-001: 5, US-002: 3, US-003: 2)
- **Completed Story Points**: 10
- **Completion Rate**: 100%

### Quality Metrics
- **Test Coverage**: 96% (target: >75%) ✅
- **Build Success Rate**: 100% ✅
- **Code Review Completion**: 100% ✅

---

## Key Deliverables

### Source Code
- 9 main source files
- 10 test classes
- Complete user management system
- Functional console UI

### Documentation
- `docs/sprint1-registration-test.md` - Registration testing guide
- `docs/sprint1-test-results-summary.md` - Comprehensive test results
- Updated README.md
- Updated team-tasks.md

### Reports
- Test HTML report: `build/reports/tests/test/index.html`
- JaCoCo coverage report: `build/reports/jacoco/test/html/index.html`
- Test XML results for CI/CD integration

---

## Sprint Retrospective

### What Went Well 👍
1. All planned user stories completed
2. Exceeded test coverage target (96% vs 75%)
3. Strong collaboration and communication
4. Clean code with good structure
5. Comprehensive testing suite

### What Could Be Improved 🔧
1. Earlier integration testing
2. More frequent code reviews
3. Better time estimation for complex tasks
4. Earlier documentation updates

### Action Items for Sprint 2 📝
1. Implement integration tests earlier in the sprint
2. Daily code reviews instead of end-of-sprint reviews
3. Update documentation as features are completed
4. Consider adding email format validation
5. Add phone number format validation

---

## Technical Debt
None identified. Code quality is high and maintainable.

### Potential Future Enhancements
- Email format validation (regex)
- Phone number format validation
- Username format restrictions
- Password confirmation field in UI
- Password masking during input

---

## Sprint Demo

### Demo Date
Week 10 Tutorial

### Demo Scenarios Presented
1. **User Registration**
   - Successful registration with strong password
   - Failed registration with weak password
   - Failed registration with duplicate username

2. **User Login**
   - Successful login with correct credentials
   - Failed login with incorrect password
   - Failed login with non-existent user

3. **Guest Access**
   - Browse as guest
   - View limited menu options
   - Attempt restricted actions

### Client Feedback
- ✅ All acceptance criteria met
- ✅ UI is clear and user-friendly
- ✅ Error messages are helpful
- ✅ Password security is strong

---

## Team Performance

### Individual Contributions

**Kaffa (Product Owner)**:
- Implemented UI framework and guest access
- Created ConsoleView with comprehensive menus
- Wrote multiple UI test classes
- Product management and acceptance criteria definition

**Rory (Scrum Master)**:
- Implemented user registration functionality
- Created InMemoryUserRepository
- Facilitated daily standups
- Removed team blockers

**Leon (Developer)**:
- Implemented user login functionality
- Set up and verified CI/CD pipeline
- Technical support for team
- Code quality reviews

---

## Definition of Done - Verification

For each completed user story:
- [x] Code written and reviewed
- [x] Unit tests written and passing
- [x] Code coverage >75%
- [x] Integrated into main branch
- [x] Functional demo prepared
- [x] Documentation updated

---

## Sprint Burndown

| Day | Remaining Story Points |
|-----|------------------------|
| 1 | 10 |
| 2 | 9 |
| 3 | 7 |
| 4 | 5 |
| 5 | 3 |
| 6 | 1 |
| 7 | 0 |

**Conclusion**: Steady progress throughout the sprint with successful completion.

---

## Lessons Learned

### Technical Lessons
1. BCrypt provides excellent password security
2. InMemory repository is sufficient for early development
3. Mockito is powerful for unit testing
4. Console-based UI can be elegant with good design

### Process Lessons
1. Daily standups improve communication
2. Clear acceptance criteria prevent rework
3. Test-driven development saves time
4. Feature branches keep code organized

---

## Preparation for Sprint 2

### Ready for Sprint 2
- ✅ Solid foundation in place
- ✅ Team working well together
- ✅ Clear understanding of requirements
- ✅ High code quality standards established

### Sprint 2 Focus
- Scroll upload functionality
- Scroll viewing functionality
- Scroll edit/delete functionality
- Maintain >75% test coverage

---

## Summary

Sprint 1 was **highly successful**. All planned user stories were completed, test coverage exceeded targets, and the team demonstrated strong collaboration. The foundation is solid for Sprint 2's scroll management features.

**Overall Sprint Rating**: ⭐⭐⭐⭐⭐ (5/5)

---

**Document Created**: 2025-10-22  
**Sprint End Date**: Week 10  
**Next Sprint**: Sprint 2 - Scroll Management

