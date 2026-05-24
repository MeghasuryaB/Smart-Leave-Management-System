<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html>
<head>
    <title>Error</title>
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
</head>
<body class="d-flex align-items-center justify-content-center min-vh-100 bg-light">
<div class="text-center">
    <h1 class="display-4 text-danger">Oops!</h1>
    <p class="lead">Something went wrong. Please try again.</p>
    <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary">
        Back to Dashboard
    </a>
</div>
</body>
</html>
