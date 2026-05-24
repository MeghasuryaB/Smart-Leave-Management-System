package com.lms.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * LeaveRequest – maps the `leave_requests` table.
 *
 * Additional display fields (names) are populated via SQL JOINs in the DAO
 * so that JSPs never need to make extra DB calls.
 */
public class LeaveRequest {

    // Status constants – avoids typos when comparing strings
    public static final String STATUS_PENDING   = "PENDING";
    public static final String STATUS_APPROVED  = "APPROVED";
    public static final String STATUS_REJECTED  = "REJECTED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private int    requestId;
    private int    userId;
    private String userName;          // joined
    private int    leaveTypeId;
    private String leaveTypeName;     // joined
    private LocalDate startDate;
    private LocalDate endDate;
    private int    numDays;
    private String reason;
    private String status;
    private LocalDateTime appliedOn;
    private int    actionedBy;
    private String actionedByName;    // joined
    private LocalDateTime actionedOn;
    private String remarks;

    // ----------------------------------------------------------------
    //  Constructors
    // ----------------------------------------------------------------
    public LeaveRequest() {}

    // ----------------------------------------------------------------
    //  Helper
    // ----------------------------------------------------------------
    public boolean isPending()   { return STATUS_PENDING.equals(status);   }
    public boolean isApproved()  { return STATUS_APPROVED.equals(status);  }
    public boolean isRejected()  { return STATUS_REJECTED.equals(status);  }
    public boolean isCancelled() { return STATUS_CANCELLED.equals(status); }

    // ----------------------------------------------------------------
    //  Getters & Setters
    // ----------------------------------------------------------------
    public int    getRequestId()           { return requestId; }
    public void   setRequestId(int v)      { this.requestId = v; }

    public int    getUserId()              { return userId; }
    public void   setUserId(int v)         { this.userId = v; }

    public String getUserName()            { return userName; }
    public void   setUserName(String v)    { this.userName = v; }

    public int    getLeaveTypeId()         { return leaveTypeId; }
    public void   setLeaveTypeId(int v)    { this.leaveTypeId = v; }

    public String getLeaveTypeName()       { return leaveTypeName; }
    public void   setLeaveTypeName(String v){ this.leaveTypeName = v; }

    public LocalDate getStartDate()        { return startDate; }
    public void   setStartDate(LocalDate v){ this.startDate = v; }

    public LocalDate getEndDate()          { return endDate; }
    public void   setEndDate(LocalDate v)  { this.endDate = v; }

    public int    getNumDays()             { return numDays; }
    public void   setNumDays(int v)        { this.numDays = v; }

    public String getReason()              { return reason; }
    public void   setReason(String v)      { this.reason = v; }

    public String getStatus()              { return status; }
    public void   setStatus(String v)      { this.status = v; }

    public LocalDateTime getAppliedOn()         { return appliedOn; }
    public void   setAppliedOn(LocalDateTime v)  { this.appliedOn = v; }

    public int    getActionedBy()          { return actionedBy; }
    public void   setActionedBy(int v)     { this.actionedBy = v; }

    public String getActionedByName()      { return actionedByName; }
    public void   setActionedByName(String v){ this.actionedByName = v; }

    public LocalDateTime getActionedOn()        { return actionedOn; }
    public void   setActionedOn(LocalDateTime v) { this.actionedOn = v; }

    public String getRemarks()             { return remarks; }
    public void   setRemarks(String v)     { this.remarks = v; }

    @Override
    public String toString() {
        return "LeaveRequest{id=" + requestId + ", user=" + userName
             + ", type=" + leaveTypeName + ", days=" + numDays
             + ", status=" + status + "}";
    }
}
