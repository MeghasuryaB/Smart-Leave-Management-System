package com.lms.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.lms.model.LeaveType;
import com.lms.util.DBUtil;

public class LeaveTypeDAO {

    public List<LeaveType> findAll() throws SQLException {
        String sql = "SELECT leave_type_id, type_name, max_days_per_year FROM leave_types ORDER BY type_name";
        List<LeaveType> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LeaveType lt = new LeaveType();
                lt.setLeaveTypeId(rs.getInt("leave_type_id"));
                lt.setTypeName(rs.getString("type_name"));
                lt.setMaxDaysPerYear(rs.getInt("max_days_per_year"));
                list.add(lt);
            }
        }
        return list;
    }

    public LeaveType findById(int id) throws SQLException {
        String sql = "SELECT leave_type_id, type_name, max_days_per_year FROM leave_types WHERE leave_type_id = ?";
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LeaveType lt = new LeaveType();
                    lt.setLeaveTypeId(rs.getInt("leave_type_id"));
                    lt.setTypeName(rs.getString("type_name"));
                    lt.setMaxDaysPerYear(rs.getInt("max_days_per_year"));
                    return lt;
                }
            }
        }
        return null;
    }
}