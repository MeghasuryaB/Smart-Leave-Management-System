package com.lms.model;

import java.time.LocalDateTime;

/**
 * User – plain Java object (POJO) mapping the `users` table.
 *
 * No annotations needed (no Hibernate here!).
 * Fields map 1-to-1 with column names for clarity.
 */
public class User {

    private int    userId;
    private String fullName;
    private String email;
    private String password;      // hashed
    private int    roleId;
    private String roleName;      // joined from roles table
    private int    deptId;
    private String deptName;      // joined from departments table
    private int    managerId;
    private String managerName;   // joined from users self-join
    private boolean active;
    private LocalDateTime createdAt;

    // ----------------------------------------------------------------
    //  Constructors
    // ----------------------------------------------------------------
    public User() {}

    public User(int userId, String fullName, String email,
                int roleId, String roleName, int deptId, String deptName) {
        this.userId   = userId;
        this.fullName = fullName;
        this.email    = email;
        this.roleId   = roleId;
        this.roleName = roleName;
        this.deptId   = deptId;
        this.deptName = deptName;
    }

    // ----------------------------------------------------------------
    //  Role helper – avoids magic strings in JSP / Servlet logic
    // ----------------------------------------------------------------
    public boolean isEmployee() { return "EMPLOYEE".equalsIgnoreCase(roleName); }
    public boolean isManager()  { return "MANAGER".equalsIgnoreCase(roleName);  }
    public boolean isAdmin()    { return "ADMIN".equalsIgnoreCase(roleName);     }
    public boolean isHR()       { return "HR".equalsIgnoreCase(roleName);        }

    // ----------------------------------------------------------------
    //  Getters & Setters
    // ----------------------------------------------------------------
    public int     getUserId()       { return userId; }
    public void    setUserId(int v)  { this.userId = v; }

    public String  getFullName()          { return fullName; }
    public void    setFullName(String v)  { this.fullName = v; }

    public String  getEmail()          { return email; }
    public void    setEmail(String v)  { this.email = v; }

    public String  getPassword()          { return password; }
    public void    setPassword(String v)  { this.password = v; }

    public int     getRoleId()          { return roleId; }
    public void    setRoleId(int v)     { this.roleId = v; }

    public String  getRoleName()          { return roleName; }
    public void    setRoleName(String v)  { this.roleName = v; }

    public int     getDeptId()          { return deptId; }
    public void    setDeptId(int v)     { this.deptId = v; }

    public String  getDeptName()          { return deptName; }
    public void    setDeptName(String v)  { this.deptName = v; }

    public int     getManagerId()          { return managerId; }
    public void    setManagerId(int v)     { this.managerId = v; }

    public String  getManagerName()          { return managerName; }
    public void    setManagerName(String v)  { this.managerName = v; }

    public boolean isActive()           { return active; }
    public void    setActive(boolean v) { this.active = v; }

    public LocalDateTime getCreatedAt()           { return createdAt; }
    public void          setCreatedAt(LocalDateTime v) { this.createdAt = v; }

    @Override
    public String toString() {
        return "User{userId=" + userId + ", fullName='" + fullName
             + "', email='" + email + "', role='" + roleName + "'}";
    }
}
