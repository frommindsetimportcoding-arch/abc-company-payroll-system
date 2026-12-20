# ABC Company Payroll System - Project Plan

## Project Overview and Scope

The ABC Company Payroll System is a JavaFX application capable of handling employee demographics, compensation configurations, time-card tracking, and pre-tax algorithms for calculating paychecks. The program supports two user roles: **System Administrators (`HR0001`)** and **Employees**.

---

## 8-Week Development Schedule

- **Weeks 1–2 (Foundation and Requirements):** Establish GitHub repository structure, configure OpenJDK 25 & JavaFX environment in VS Code, and familiarize myself with the requirements of the payroll application.
- **Week 3 (Design and Architecture):** Finalize SQLite database schema, create draw.io use-case and ER diagrams, compile 12 mock employee profiles in excel, and draft user guide and testing log.
- **Week 4 (Authentication and UI Wireframing):** Build decoupled JavaFX screens (`Login`, `Admin Dashboard`, `Employee Portal`) and implement login credential search and SHA-256 password hashing.
- **Week 5 (Administrative Screens and Validation):** Develop `Employee Demographics` and `Salary & Benefits` screens with strict input validation (Age check, status tracking, etc).
- **Week 6 (Employee Time Tracking and Overtime Logic):** Build the `Time Entry` screen supporting 7-day hour logs, PTO tracking, and automated 1.5x overtime calculations (>8.0 hours/day and all Saturday hours).
- **Week 7 (SQLite Integration, Payroll Core and File I/O):** Connect JavaFX controllers to SQLite, implement the pre-tax deduction algorithm (Medical/Dependent stipends >> State/Federal/FICA taxes), add time-card locking, and export HR sign-off reports.
- **Week 8 (Testing and Final Deployment):** Populate SQLite with the 12 test profiles, execute all test log scenarios with screenshots, finalize user documentation, and submit project.

---

## Database Tool Selection: SQLite

- **Choice:** Embedded **SQLite** database via standard (`java.sql`).
- **Justification:** SQLite stores the entire relational database as a single portable `.db` file within the repository.

---

## Algorithmic Efficiency / Design Patterns

### Runtime Characterizations

- **User Authentication Lookup:** Active credentials are cached upon startup. Locating a user account via **Linear Search** operates at O(n) worst-case time complexity, with an optional **Binary Search** optimization at O(logn) when records are sorted by user ID/Email.
- **Batch Payroll Processing:** Iterating through active employee records to compute gross pay, pre-tax deductions, and tax withholdings operates at O(n) linear time complexity.

### Software Design Patterns

- **Model-View-Controller (MVC):** Decouples JavaFX visual layouts (View) from data structures (Model) and business/validation logic (Controller).
- **Strategy Pattern:** Encapsulates compensation rules into interchangeable strategies, allowing payroll calculations to adapt based on an employee's pay type.
- **Singleton Pattern:** Restricts the active `SessionManager` and `DatabaseConnection` instances to a single global object, preventing duplicate sessions.
