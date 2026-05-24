# Smart Leave Management System
### Java • Servlets • JSP • JDBC • MySQL • Bootstrap 5

A fully functional web application for managing employee leave requests across
four roles: **Employee**, **Manager**, **Admin**, and **HR**.

---

## Project Structure

```
LeaveManagementSystem/
├── pom.xml
├── sql/
│   └── schema.sql                  ← Run this first in MySQL
└── src/main/
    ├── java/com/lms/
    │   ├── dao/
    │   │   ├── UserDAO.java         ← CRUD for users table
    │   │   ├── LeaveRequestDAO.java ← CRUD + transactions for leave_requests
    │   │   └── LeaveBalanceDAO.java ← Leave balance queries
    │   ├── model/
    │   │   ├── User.java
    │   │   ├── LeaveRequest.java
    │   │   ├── LeaveType.java
    │   │   └── LeaveBalance.java
    │   ├── servlet/
    │   │   ├── LoginServlet.java    ← GET: show form  | POST: authenticate
    │   │   ├── DashboardServlet.java← Routes to role-specific dashboard
    │   │   ├── LeaveApplyServlet.java← Employee leave form
    │   │   └── LeaveActionServlet.java← Approve / Reject / Cancel
    │   └── util/
    │       ├── DBUtil.java          ← JDBC connection factory
    │       └── AuthFilter.java      ← Session guard (Filter)
    └── webapp/
        ├── index.jsp                ← Redirects to /login
        ├── css/style.css
        ├── WEB-INF/web.xml
        └── views/
            ├── common/
            │   ├── login.jsp
            │   ├── navbar.jsp
            │   └── error.jsp
            ├── employee/
            │   ├── dashboard.jsp    ← My leave requests + cancel
            │   └── applyLeave.jsp   ← Leave application form
            ├── manager/
            │   └── dashboard.jsp    ← Approve / Reject team requests
            └── admin/
                └── dashboard.jsp    ← All requests, filter by status
```

---

## Prerequisites

| Tool | Version |
|------|---------|
| JDK  | 17+     |
| Maven | 3.8+  |
| MySQL | 8.0+  |
| Tomcat | 10.1+ (Jakarta EE 10) |

---

## Setup Instructions

### 1. Database Setup
```sql
-- Run in MySQL Workbench or CLI
mysql -u root -p < sql/schema.sql
```

### 2. Configure DB Credentials
Edit `src/main/java/com/lms/util/DBUtil.java`:
```java
private static final String DB_URL      = "jdbc:mysql://localhost:3306/leave_management?...";
private static final String DB_USER     = "root";
private static final String DB_PASSWORD = "your_password";  // ← change this
```

### 3. Build the WAR
```bash
mvn clean package
```

### 4. Deploy to Tomcat
Copy `target/LeaveManagementSystem-1.0-SNAPSHOT.war` to Tomcat's `webapps/` folder,
then start Tomcat:
```bash
$CATALINA_HOME/bin/startup.sh   # Linux/macOS
$CATALINA_HOME\bin\startup.bat  # Windows
```

### 5. Open in Browser
```
http://localhost:8080/LeaveManagementSystem-1.0-SNAPSHOT/
```

---

## Demo Credentials (password: `password123`)

| Email | Role |
|-------|------|
| admin@lms.com | Admin |
| hr@lms.com | HR |
| manager@lms.com | Manager |
| ankit@lms.com | Employee |
| sneha@lms.com | Employee |

---

## Core Concepts Covered

### JDBC
- `DriverManager.getConnection()` in `DBUtil`
- `PreparedStatement` with `?` placeholders (prevents SQL Injection)
- `ResultSet` iteration and column mapping
- Manual resource management with `try-with-resources`

### Transactions
`LeaveRequestDAO.updateStatus()` uses:
```java
con.setAutoCommit(false);
// ... multiple SQL statements ...
con.commit();       // success path
con.rollback();     // in catch block
```

### MVC Architecture
| Layer | Files |
|-------|-------|
| **Model** | `com.lms.model.*` — plain POJOs |
| **View** | `webapp/views/**/*.jsp` — presentation only |
| **Controller** | `com.lms.servlet.*` — Servlets handle HTTP, call DAOs |

### Session Handling
- Login creates session: `session.setAttribute("loggedInUser", user)`
- `AuthFilter` checks every request for a valid session
- Logout invalidates session: `session.invalidate()`

### Role-Based Access
- `User.isEmployee()`, `isManager()`, `isAdmin()`, `isHR()` helpers
- `DashboardServlet` routes to different JSPs per role
- `LeaveActionServlet` enforces who can approve vs cancel

---

## What to Build Next
- [ ] Leave balance widget on employee dashboard
- [ ] Email notifications (JavaMail)
- [ ] User registration by Admin/HR
- [ ] Pagination for large request tables
- [ ] Holiday calendar integration
