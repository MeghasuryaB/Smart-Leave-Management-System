<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>LMS – Login</title>
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="bg-light d-flex align-items-center justify-content-center min-vh-100">

<div class="card shadow-sm p-4" style="width:380px;">
    <h4 class="text-center mb-4 fw-bold text-primary">
        🏢 Leave Management System
    </h4>

    <%-- Show success / error flash messages --%>
    <% String msg = request.getParameter("msg"); %>
    <% if (msg != null) { %>
        <div class="alert alert-success py-2"><%= msg %></div>
    <% } %>

    <% String error = (String) request.getAttribute("error"); %>
    <% if (error != null) { %>
        <div class="alert alert-danger py-2"><%= error %></div>
    <% } %>

    <form method="post" action="${pageContext.request.contextPath}/login">
        <div class="mb-3">
            <label class="form-label fw-semibold">Email</label>
            <input type="email" name="email" class="form-control"
                   placeholder="you@company.com" required autofocus>
        </div>
        <div class="mb-3">
            <label class="form-label fw-semibold">Password</label>
            <input type="password" name="password" class="form-control"
                   placeholder="••••••••" required>
        </div>
        <button type="submit" class="btn btn-primary w-100">Sign In</button>
    </form>

    <hr class="my-3">
    <p class="text-muted text-center small mb-0">
        Demo accounts (password: <code>password123</code>)<br>
        <code>admin@lms.com</code> &nbsp;|&nbsp;
        <code>manager@lms.com</code><br>
        <code>ankit@lms.com</code> &nbsp;|&nbsp;
        <code>hr@lms.com</code>
    </p>
</div>

</body>
</html>
