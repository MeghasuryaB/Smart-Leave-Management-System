package com.lms.servlet;

import com.lms.dao.UserDAO;
import com.lms.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/**
 * LoginServlet – handles GET (show form) and POST (process login).
 *
 * Key concepts:
 *  - @WebServlet annotation (no web.xml needed for Servlet 3+)
 *  - HttpSession for storing the logged-in user
 *  - Role-based redirect after login
 *  - PRG pattern (Post-Redirect-Get) to prevent duplicate form submissions
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    // ----------------------------------------------------------------
    //  GET  →  show login page
    // ----------------------------------------------------------------
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // If already logged in, redirect to dashboard
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("loggedInUser") != null) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        req.getRequestDispatcher("/views/common/login.jsp").forward(req, resp);
    }

    // ----------------------------------------------------------------
    //  POST  →  validate credentials, create session
    // ----------------------------------------------------------------
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String email    = req.getParameter("email");
        String password = req.getParameter("password");

        // Basic input validation
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            req.setAttribute("error", "Email and password are required.");
            req.getRequestDispatcher("/views/common/login.jsp").forward(req, resp);
            return;
        }

        try {
            User user = userDAO.authenticate(email.trim(), password);

            if (user == null) {
                req.setAttribute("error", "Invalid email or password.");
                req.getRequestDispatcher("/views/common/login.jsp").forward(req, resp);
                return;
            }

            // Create a NEW session (invalidate old one to prevent session fixation)
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) oldSession.invalidate();

            HttpSession session = req.getSession(true);
            session.setAttribute("loggedInUser", user);
            session.setMaxInactiveInterval(30 * 60); // 30 minutes

            // Redirect based on role
            resp.sendRedirect(req.getContextPath() + "/dashboard");

        } catch (Exception e) {
            req.setAttribute("error", "System error. Please try again.");
            req.getRequestDispatcher("/views/common/login.jsp").forward(req, resp);
        }
    }
}
