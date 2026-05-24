package com.lms.model;

/**
 * LeaveType – maps the `leave_types` table.
 */
public class LeaveType {

    private int    leaveTypeId;
    private String typeName;
    private int    maxDaysPerYear;

    public LeaveType() {}

    public LeaveType(int leaveTypeId, String typeName, int maxDaysPerYear) {
        this.leaveTypeId    = leaveTypeId;
        this.typeName       = typeName;
        this.maxDaysPerYear = maxDaysPerYear;
    }

    public int    getLeaveTypeId()              { return leaveTypeId; }
    public void   setLeaveTypeId(int v)         { this.leaveTypeId = v; }

    public String getTypeName()                 { return typeName; }
    public void   setTypeName(String v)         { this.typeName = v; }

    public int    getMaxDaysPerYear()            { return maxDaysPerYear; }
    public void   setMaxDaysPerYear(int v)       { this.maxDaysPerYear = v; }

    @Override public String toString() {
        return typeName + " (max " + maxDaysPerYear + " days/yr)";
    }
}
