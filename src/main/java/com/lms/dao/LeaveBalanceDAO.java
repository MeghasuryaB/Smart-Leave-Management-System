package com.lms.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.lms.model.LeaveBalance;
import com.lms.util.DBUtil;

public class LeaveBalanceDAO {

    public List<LeaveBalance> findByUser(int userId, int year) throws SQLException {
        String sql = """
                SELECT lb.balance_id, lb.user_id, lb.leave_type_id,
                       lt.type_name AS leave_type_name,
                       lb.year, lb.total_days, lb.used_days
                FROM   leave_balance lb
                JOIN   leave_types lt ON lb.leave_type_id = lt.leave_type_id
                WHERE  lb.user_id = ? AND lb.year = ?
                ORDER BY lt.type_name
                """;

        List<LeaveBalance> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LeaveBalance b = new LeaveBalance();
                    b.setBalanceId(rs.getInt("balance_id"));
                    b.setUserId(rs.getInt("user_id"));
                    b.setLeaveTypeId(rs.getInt("leave_type_id"));
                    b.setLeaveTypeName(rs.getString("leave_type_name"));
                    b.setYear(rs.getInt("year"));
                    b.setTotalDays(rs.getInt("total_days"));
                    b.setUsedDays(rs.getInt("used_days"));
                    list.add(b);
                }
            }
        }
        return list;
    }

    public int getRemainingDays(int userId, int leaveTypeId, int year) throws SQLException {
        String sql = """
                SELECT (total_days - used_days) AS remaining
                FROM   leave_balance
                WHERE  user_id = ? AND leave_type_id = ? AND year = ?
                """;
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, leaveTypeId);
            ps.setInt(3, year);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("remaining") : 0;
            }
        }
    }
}