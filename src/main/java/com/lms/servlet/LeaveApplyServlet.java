package com.lms.servlet;

import com.lms.dao.LeaveRequestDAO;
import com.lms.dao.LeaveTypeDAO;
import com.lms.model.LeaveRequest;
import com.lms.model.LeaveType;
import com.lms.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * LeaveApplyServlet – lets EMPLOYEE role apply for leave.
 *
 * GET  → show the apply form with leave types
 * POST → validate input, persist via DAO, redirect to dashboard
 *
 * Demonstrates:
 *  - Input validation (server-side)
 *  - Date arithmetic with java.time
 *  - PRG (Post-Redirect-Get) pattern
 */
@WebServlet("/leave/apply")
public class LeaveApplyServlet extends HttpServlet {

    private final LeaveRequestDAO requestDAO = new LeaveRequestDAO();
    private final LeaveTypeDAO    typeDAO    = new LeaveTypeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = getUser(req, resp);
        if (user == null) return;

        if (!user.isEmployee()) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        try {
            List<LeaveType> types = typeDAO.findAll();
            req.setAttribute("leaveTypes", types);
            req.getRequestDispatcher("/views/employee/applyLeave.jsp")
               .forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Could not load leave types", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = getUser(req, resp);
        if (user == null) return;

        String leaveTypeIdStr = req.getParameter("leaveTypeId");
        String startDateStr   = req.getParameter("startDate");
        String endDateStr     = req.getParameter("endDate");
        String reason         = req.getParameter("reason");

        // ---- Validation ----
        String error = validate(leaveTypeIdStr, startDateStr, endDateStr);
        if (error != null) {
            req.setAttribute("error", error);
            doGet(req, resp);   // re-show form
            return;
        }

        LocalDate startDate = LocalDate.parse(startDateStr);
        LocalDate endDate   = LocalDate.parse(endDateStr);
        int numDays = (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;

        LeaveRequest req2 = new LeaveRequest();
        req2.setUserId      (user.getUserId());
        req2.setLeaveTypeId (Integer.parseInt(leaveTypeIdStr));
        req2.setStartDate   (startDate);
        req2.setEndDate     (endDate);
        req2.setNumDays     (numDays);
        req2.setReason      (reason);

        try {
            requestDAO.applyLeave(req2);

            // PRG: redirect after successful POST to prevent re-submission
            resp.sendRedirect(req.getContextPath()
                + "/dashboard?msg=Leave+applied+successfully");
        } catch (Exception e) {
            req.setAttribute("error", "Failed to apply leave: " + e.getMessage());
            doGet(req, resp);
        }
    }

    // ----------------------------------------------------------------
    //  Helpers
    // ----------------------------------------------------------------
    private String validate(String typeId, String start, String end) {
        if (typeId == null || typeId.isBlank()) return "Please select a leave type.";
        if (start  == null || start.isBlank())  return "Start date is required.";
        if (end    == null || end.isBlank())     return "End date is required.";

        LocalDate s = LocalDate.parse(start);
        LocalDate e = LocalDate.parse(end);

        if (s.isBefore(LocalDate.now())) return "Start date cannot be in the past.";
        if (e.isBefore(s))              return "End date cannot be before start date.";

        return null;
    }

    private User getUser(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("loggedInUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }
        return (User) session.getAttribute("loggedInUser");
    }
}
