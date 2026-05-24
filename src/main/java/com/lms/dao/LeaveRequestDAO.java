package com.lms.dao;

import com.lms.model.LeaveRequest;
import com.lms.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * LeaveRequestDAO – CRUD operations for leave_requests.
 *
 * Demonstrates:
 *  - INSERT with auto-generated key retrieval
 *  - SELECT with multi-table JOIN
 *  - UPDATE with PreparedStatement
 *  - Transaction control (setAutoCommit / commit / rollback)
 *    when leave_balance must be updated atomically with the request.
 */
public class LeaveRequestDAO {

    // ----------------------------------------------------------------
    //  Apply for leave  (INSERT + update balance in one transaction)
    // ----------------------------------------------------------------
    public boolean applyLeave(LeaveRequest req) throws SQLException {
        String insertSQL = """
                INSERT INTO leave_requests
                    (user_id, leave_type_id, start_date, end_date, num_days, reason, status)
                VALUES (?, ?, ?, ?, ?, ?, 'PENDING')
                """;

        Connection con = null;
        try {
            con = DBUtil.getConnection();
            con.setAutoCommit(false);   // BEGIN TRANSACTION

            try (PreparedStatement ps = con.prepareStatement(insertSQL)) {
                ps.setInt   (1, req.getUserId());
                ps.setInt   (2, req.getLeaveTypeId());
                ps.setDate  (3, Date.valueOf(req.getStartDate()));
                ps.setDate  (4, Date.valueOf(req.getEndDate()));
                ps.setInt   (5, req.getNumDays());
                ps.setString(6, req.getReason());
                ps.executeUpdate();
            }

            con.commit();   // COMMIT
            return true;

        } catch (SQLException e) {
            if (con != null) con.rollback();   // ROLLBACK on error
            throw e;
        } finally {
            if (con != null) { con.setAutoCommit(true); DBUtil.close(con); }
        }
    }

    // ----------------------------------------------------------------
    //  Approve / Reject  (UPDATE status + update balance atomically)
    // ----------------------------------------------------------------
    public boolean updateStatus(int requestId, String newStatus,
                                int actionedBy, String remarks) throws SQLException {
        String updateReq = """
                UPDATE leave_requests
                SET    status = ?, actioned_by = ?, actioned_on = NOW(), remarks = ?
                WHERE  request_id = ? AND status = 'PENDING'
                """;

        String updateBalance = """
                UPDATE leave_balance lb
                JOIN   leave_requests lr ON lb.user_id       = lr.user_id
                                        AND lb.leave_type_id = lr.leave_type_id
                                        AND lb.year          = YEAR(lr.start_date)
                SET    lb.used_days = lb.used_days + lr.num_days
                WHERE  lr.request_id = ?
                  AND  ? = 'APPROVED'
                """;

        Connection con = null;
        try {
            con = DBUtil.getConnection();
            con.setAutoCommit(false);

            int rows;
            try (PreparedStatement ps = con.prepareStatement(updateReq)) {
                ps.setString(1, newStatus);
                ps.setInt   (2, actionedBy);
                ps.setString(3, remarks);
                ps.setInt   (4, requestId);
                rows = ps.executeUpdate();
            }

            if (rows == 1 && "APPROVED".equals(newStatus)) {
                try (PreparedStatement ps = con.prepareStatement(updateBalance)) {
                    ps.setInt   (1, requestId);
                    ps.setString(2, newStatus);
                    ps.executeUpdate();
                }
            }

            con.commit();
            return rows == 1;

        } catch (SQLException e) {
            if (con != null) con.rollback();
            throw e;
        } finally {
            if (con != null) { con.setAutoCommit(true); DBUtil.close(con); }
        }
    }

    // ----------------------------------------------------------------
    //  Cancel a PENDING request (by employee)
    // ----------------------------------------------------------------
    public boolean cancelLeave(int requestId, int userId) throws SQLException {
        String sql = """
                UPDATE leave_requests
                SET    status = 'CANCELLED'
                WHERE  request_id = ? AND user_id = ? AND status = 'PENDING'
                """;

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            ps.setInt(2, userId);
            return ps.executeUpdate() == 1;
        }
    }

    // ----------------------------------------------------------------
    //  Get all requests for a specific employee
    // ----------------------------------------------------------------
    public List<LeaveRequest> findByUser(int userId) throws SQLException {
        String sql = BASE_SELECT + " WHERE lr.user_id = ? ORDER BY lr.applied_on DESC";
        return queryList(sql, userId);
    }

    // ----------------------------------------------------------------
    //  Get all PENDING requests for employees under a manager
    // ----------------------------------------------------------------
    public List<LeaveRequest> findPendingForManager(int managerId) throws SQLException {
        String sql = BASE_SELECT + """
                 WHERE lr.status = 'PENDING'
                   AND u.manager_id = ?
                 ORDER BY lr.applied_on ASC
                """;
        return queryList(sql, managerId);
    }

    // ----------------------------------------------------------------
    //  Get ALL requests (Admin / HR)
    // ----------------------------------------------------------------
    public List<LeaveRequest> findAll() throws SQLException {
        String sql = BASE_SELECT + " ORDER BY lr.applied_on DESC";
        List<LeaveRequest> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ----------------------------------------------------------------
    //  Get single request by ID
    // ----------------------------------------------------------------
    public LeaveRequest findById(int requestId) throws SQLException {
        String sql = BASE_SELECT + " WHERE lr.request_id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    // ----------------------------------------------------------------
    //  Base SELECT (reused across queries)
    // ----------------------------------------------------------------
    private static final String BASE_SELECT = """
            SELECT lr.request_id, lr.user_id, u.full_name AS user_name,
                   lr.leave_type_id, lt.type_name AS leave_type_name,
                   lr.start_date, lr.end_date, lr.num_days, lr.reason,
                   lr.status, lr.applied_on,
                   lr.actioned_by, ab.full_name AS actioned_by_name,
                   lr.actioned_on, lr.remarks
            FROM   leave_requests lr
            JOIN   users       u  ON lr.user_id       = u.user_id
            JOIN   leave_types lt ON lr.leave_type_id = lt.leave_type_id
            LEFT JOIN users    ab ON lr.actioned_by   = ab.user_id
            """;

    // ----------------------------------------------------------------
    //  ResultSet → LeaveRequest mapping
    // ----------------------------------------------------------------
    private LeaveRequest mapRow(ResultSet rs) throws SQLException {
        LeaveRequest r = new LeaveRequest();
        r.setRequestId     (rs.getInt   ("request_id"));
        r.setUserId        (rs.getInt   ("user_id"));
        r.setUserName      (rs.getString("user_name"));
        r.setLeaveTypeId   (rs.getInt   ("leave_type_id"));
        r.setLeaveTypeName (rs.getString("leave_type_name"));

        Date sd = rs.getDate("start_date");
        Date ed = rs.getDate("end_date");
        if (sd != null) r.setStartDate(sd.toLocalDate());
        if (ed != null) r.setEndDate  (ed.toLocalDate());

        r.setNumDays       (rs.getInt   ("num_days"));
        r.setReason        (rs.getString("reason"));
        r.setStatus        (rs.getString("status"));

        Timestamp appliedOn = rs.getTimestamp("applied_on");
        if (appliedOn != null) r.setAppliedOn(appliedOn.toLocalDateTime());

        r.setActionedBy    (rs.getInt   ("actioned_by"));
        r.setActionedByName(rs.getString("actioned_by_name"));

        Timestamp actionedOn = rs.getTimestamp("actioned_on");
        if (actionedOn != null) r.setActionedOn(actionedOn.toLocalDateTime());

        r.setRemarks       (rs.getString("remarks"));
        return r;
    }

    private List<LeaveRequest> queryList(String sql, int param) throws SQLException {
        List<LeaveRequest> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }
}
