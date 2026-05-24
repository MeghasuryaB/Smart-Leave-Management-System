<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.lms.model.User" %>
<%
    User navUser = (User) session.getAttribute("loggedInUser");
%>
<nav class="navbar navbar-expand-lg navbar-dark bg-primary">
    <div class="container-fluid">
        <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/dashboard">
            🏢 LMS
        </a>
        <div class="ms-auto d-flex align-items-center gap-3">
            <span class="text-white small">
                👤 <%= navUser != null ? navUser.getFullName() : "" %>
                &nbsp;<span class="badge bg-light text-primary">
                    <%= navUser != null ? navUser.getRoleName() : "" %>
                </span>
            </span>
            <a href="${pageContext.request.contextPath}/logout"
               class="btn btn-sm btn-outline-light">Logout</a>
        </div>
    </div>
</nav>
