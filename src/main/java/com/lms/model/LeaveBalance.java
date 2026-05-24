package com.lms.model;

/**
 * LeaveBalance – maps the `leave_balance` table.
 * remaining = total_days - used_days
 */
public class LeaveBalance {

    private int    balanceId;
    private int    userId;
    private int    leaveTypeId;
    private String leaveTypeName;   // joined
    private int    year;
    private int    totalDays;
    private int    usedDays;

    public LeaveBalance() {}

    // Derived field – never stored in DB
    public int getRemainingDays() {
        return totalDays - usedDays;
    }

    // ----------------------------------------------------------------
    //  Getters & Setters
    // ----------------------------------------------------------------
    public int    getBalanceId()              { return balanceId; }
    public void   setBalanceId(int v)         { this.balanceId = v; }

    public int    getUserId()                 { return userId; }
    public void   setUserId(int v)            { this.userId = v; }

    public int    getLeaveTypeId()            { return leaveTypeId; }
    public void   setLeaveTypeId(int v)       { this.leaveTypeId = v; }

    public String getLeaveTypeName()          { return leaveTypeName; }
    public void   setLeaveTypeName(String v)  { this.leaveTypeName = v; }

    public int    getYear()                   { return year; }
    public void   setYear(int v)              { this.year = v; }

    public int    getTotalDays()              { return totalDays; }
    public void   setTotalDays(int v)         { this.totalDays = v; }

    public int    getUsedDays()               { return usedDays; }
    public void   setUsedDays(int v)          { this.usedDays = v; }
}
