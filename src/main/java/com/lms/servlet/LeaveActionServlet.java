package com.lms.servlet;

import com.lms.dao.LeaveRequestDAO;
import com.lms.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/**
 * LeaveActionServlet – processes approve, reject, and cancel actions.
 *
 * URL pattern: POST /leave/action
 * Parameters : action (APPROVED | REJECTED | CANCELLED)
 *              requestId
 *              remarks  (optional, for manager remarks)
 *
 * Demonstrates:
 *  - Role-based access control inside a Servlet
 *  - Reusing a single Servlet for multiple actions via a hidden field
 */
@WebServlet("/leave/action")
public class LeaveActionServlet extends HttpServlet {

    private final LeaveRequestDAO leaveDAO = new LeaveRequestDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("loggedInUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        User   user      = (User) session.getAttribute("loggedInUser");
        String action    = req.getParameter("action");
        String idStr     = req.getParameter("requestId");
        String remarks   = req.getParameter("remarks");

        if (action == null || idStr == null) {
            resp.sendRedirect(req.getContextPath() + "/dashboard?err=Invalid+request");
            return;
        }

        int requestId = Integer.parseInt(idStr);

        try {
            switch (action.toUpperCase()) {
                case "APPROVED":
                case "REJECTED":
                    // Only Manager, Admin, HR can approve/reject
                    if (!user.isManager() && !user.isAdmin() && !user.isHR()) {
                        resp.sendRedirect(req.getContextPath()
                            + "/dashboard?err=Unauthorized");
                        return;
                    }
                    leaveDAO.updateStatus(requestId, action.toUpperCase(),
                                         user.getUserId(), remarks);
                    break;

                case "CANCELLED":
                    // Only the employee who applied can cancel
                    if (!user.isEmployee()) {
                        resp.sendRedirect(req.getContextPath()
                            + "/dashboard?err=Unauthorized");
                        return;
                    }
                    leaveDAO.cancelLeave(requestId, user.getUserId());
                    break;

                default:
                    resp.sendRedirect(req.getContextPath()
                        + "/dashboard?err=Unknown+action");
                    return;
            }

            resp.sendRedirect(req.getContextPath()
                + "/dashboard?msg=Action+" + action + "+completed");

        } catch (Exception e) {
            throw new ServletException("Leave action failed", e);
        }
    }
}
