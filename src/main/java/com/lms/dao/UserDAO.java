package com.lms.dao;

import com.lms.model.User;
import com.lms.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * UserDAO – all database operations for the `users` table.
 *
 * Every method:
 *  1. Opens a Connection via DBUtil.getConnection()
 *  2. Creates a PreparedStatement (parameterised – prevents SQL Injection)
 *  3. Executes the query
 *  4. Maps ResultSet rows to User POJOs
 *  5. Closes resources in finally / try-with-resources
 */
public class UserDAO {

    // ----------------------------------------------------------------
    //  Authenticate (Login)
    // ----------------------------------------------------------------
    /**
     * Returns the User if credentials match, null otherwise.
     * Password is hashed with SHA-256 before comparison.
     */
    public User authenticate(String email, String plainPassword) throws SQLException {
        String sql = """
                SELECT u.user_id, u.full_name, u.email, u.role_id, r.role_name,
                       u.dept_id, d.dept_name, u.manager_id, u.is_active
                FROM   users u
                JOIN   roles       r ON u.role_id = r.role_id
                LEFT JOIN departments d ON u.dept_id = d.dept_id
                WHERE  u.email    = ?
                  AND  u.password = SHA2(?, 256)
                  AND  u.is_active = 1
                """;

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, plainPassword);          // DB hashes via SHA2()

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    // ----------------------------------------------------------------
    //  Find by ID
    // ----------------------------------------------------------------
    public User findById(int userId) throws SQLException {
        String sql = """
                SELECT u.user_id, u.full_name, u.email, u.role_id, r.role_name,
                       u.dept_id, d.dept_name, u.manager_id, u.is_active
                FROM   users u
                JOIN   roles       r ON u.role_id = r.role_id
                LEFT JOIN departments d ON u.dept_id = d.dept_id
                WHERE  u.user_id = ?
                """;

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    // ----------------------------------------------------------------
    //  Get all employees under a manager
    // ----------------------------------------------------------------
    public List<User> findByManager(int managerId) throws SQLException {
        String sql = """
                SELECT u.user_id, u.full_name, u.email, u.role_id, r.role_name,
                       u.dept_id, d.dept_name, u.manager_id, u.is_active
                FROM   users u
                JOIN   roles       r ON u.role_id = r.role_id
                LEFT JOIN departments d ON u.dept_id = d.dept_id
                WHERE  u.manager_id = ?
                  AND  u.is_active  = 1
                ORDER BY u.full_name
                """;

        return queryList(sql, managerId);
    }

    // ----------------------------------------------------------------
    //  Get all employees (for Admin / HR views)
    // ----------------------------------------------------------------
    public List<User> findAllEmployees() throws SQLException {
        String sql = """
                SELECT u.user_id, u.full_name, u.email, u.role_id, r.role_name,
                       u.dept_id, d.dept_name, u.manager_id, u.is_active
                FROM   users u
                JOIN   roles       r ON u.role_id = r.role_id
                LEFT JOIN departments d ON u.dept_id = d.dept_id
                WHERE  u.is_active = 1
                ORDER BY r.role_name, u.full_name
                """;

        List<User> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ----------------------------------------------------------------
    //  Register new user (Admin / HR)
    // ----------------------------------------------------------------
    public boolean register(User user, String plainPassword) throws SQLException {
        String sql = """
                INSERT INTO users (full_name, email, password, role_id, dept_id, manager_id)
                VALUES (?, ?, SHA2(?,256), ?, ?, ?)
                """;

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, plainPassword);
            ps.setInt   (4, user.getRoleId());
            ps.setInt   (5, user.getDeptId());

            if (user.getManagerId() == 0)
                ps.setNull(6, Types.INTEGER);
            else
                ps.setInt(6, user.getManagerId());

            return ps.executeUpdate() == 1;
        }
    }

    // ----------------------------------------------------------------
    //  Private helpers
    // ----------------------------------------------------------------
    private List<User> queryList(String sql, int param) throws SQLException {
        List<User> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Maps a single ResultSet row → User object. */
    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId   (rs.getInt   ("user_id"));
        u.setFullName (rs.getString("full_name"));
        u.setEmail    (rs.getString("email"));
        u.setRoleId   (rs.getInt   ("role_id"));
        u.setRoleName (rs.getString("role_name"));
        u.setDeptId   (rs.getInt   ("dept_id"));
        u.setDeptName (rs.getString("dept_name"));
        u.setManagerId(rs.getInt   ("manager_id"));
        u.setActive   (rs.getBoolean("is_active"));
        return u;
    }
}
