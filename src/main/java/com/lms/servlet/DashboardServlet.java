package com.lms.servlet;

import java.io.IOException;

import com.lms.dao.LeaveRequestDAO;
import com.lms.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    public DashboardServlet() {
        super();
    }

    private final LeaveRequestDAO leaveDAO = new LeaveRequestDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("loggedInUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            if (user.isEmployee()) {
                req.setAttribute("myRequests", leaveDAO.findByUser(user.getUserId()));
                req.getRequestDispatcher("/views/employee/dashboard.jsp").forward(req, resp);
            } else if (user.isManager()) {
                req.setAttribute("pendingRequests", leaveDAO.findPendingForManager(user.getUserId()));
                req.getRequestDispatcher("/views/manager/dashboard.jsp").forward(req, resp);
            } else if (user.isAdmin() || user.isHR()) {
                req.setAttribute("allRequests", leaveDAO.findAll());
                req.getRequestDispatcher("/views/admin/dashboard.jsp").forward(req, resp);
            }
        } catch (Exception e) {
            throw new ServletException("Dashboard load failed", e);
        }
    }
}