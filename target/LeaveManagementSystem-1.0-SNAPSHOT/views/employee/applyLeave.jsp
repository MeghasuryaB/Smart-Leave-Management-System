<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>LMS – Apply for Leave</title>
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<%@ include file="/views/common/navbar.jsp" %>

<div class="container py-4" style="max-width:580px;">
    <h5 class="fw-bold mb-4">Apply for Leave</h5>

    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <div class="card shadow-sm p-4">
        <form method="post" action="${pageContext.request.contextPath}/leave/apply">

            <div class="mb-3">
                <label class="form-label fw-semibold">Leave Type</label>
                <select name="leaveTypeId" class="form-select" required>
                    <option value="">-- Select --</option>
                    <c:forEach var="leaveType" items="${leaveTypes}">
    <option value="${leaveType.leaveTypeId}">${leaveType.typeName}</option>
</c:forEach>
                </select>
            </div>

            <div class="row">
                <div class="col-md-6 mb-3">
                    <label class="form-label fw-semibold">Start Date</label>
                    <input type="date" name="startDate" class="form-control"
                           min="${java.time.LocalDate.now()}" required
                           id="startDate" onchange="updateMin()">
                </div>
                <div class="col-md-6 mb-3">
                    <label class="form-label fw-semibold">End Date</label>
                    <input type="date" name="endDate" class="form-control"
                           id="endDate" required>
                </div>
            </div>

            <div class="mb-3">
                <label class="form-label fw-semibold">Reason <span class="text-muted fw-normal">(optional)</span></label>
                <textarea name="reason" class="form-control" rows="3"
                          placeholder="Brief reason for leave…"></textarea>
            </div>

            <div class="d-flex gap-2">
                <button type="submit" class="btn btn-primary">Submit Request</button>
                <a href="${pageContext.request.contextPath}/dashboard"
                   class="btn btn-outline-secondary">Cancel</a>
            </div>
        </form>
    </div>
</div>

<script>
    // Set today as min date for start date
    const today = new Date().toISOString().split('T')[0];
    document.getElementById('startDate').min = today;
    document.getElementById('endDate').min   = today;

    function updateMin() {
        const start = document.getElementById('startDate').value;
        document.getElementById('endDate').min = start;
        if (document.getElementById('endDate').value < start) {
            document.getElementById('endDate').value = start;
        }
    }
</script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
