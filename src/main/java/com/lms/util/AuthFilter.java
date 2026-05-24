package com.lms.util;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Set;

/**
 * AuthFilter – protects every URL except login/logout/static resources.
 *
 * Demonstrates:
 *  - Jakarta Servlet Filter API
 *  - Centralised authentication check (single place to maintain)
 *  - @WebFilter annotation
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    // Pages that do NOT require authentication
    private static final Set<String> PUBLIC_PATHS = Set.of(
        "/login", "/logout", "/error"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  req  = (HttpServletRequest)  request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getServletPath();

        // Always allow public paths and static assets
        boolean isPublic = PUBLIC_PATHS.contains(path)
                        || path.startsWith("/css/")
                        || path.startsWith("/js/")
                        || path.startsWith("/images/");

        if (isPublic) {
            chain.doFilter(request, response);
            return;
        }

        // Check session
        HttpSession session = req.getSession(false);
        boolean loggedIn = session != null
                        && session.getAttribute("loggedInUser") != null;

        if (loggedIn) {
            chain.doFilter(request, response);   // proceed normally
        } else {
            resp.sendRedirect(req.getContextPath() + "/login");
        }
    }
}
