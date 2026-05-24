<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.lms.model.*, java.util.*" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core"     prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt"      prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>LMS – My Dashboard</title>
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<%@ include file="/views/common/navbar.jsp" %>

<div class="container py-4">

    <%-- Flash messages --%>
    <c:if test="${not empty param.msg}">
        <div class="alert alert-success alert-dismissible fade show">
            ${param.msg} <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>
    <c:if test="${not empty param.err}">
        <div class="alert alert-danger alert-dismissible fade show">
            ${param.err} <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h5 class="fw-bold mb-0">My Leave Requests</h5>
        <a href="${pageContext.request.contextPath}/leave/apply"
           class="btn btn-primary btn-sm">+ Apply for Leave</a>
    </div>

    <div class="card shadow-sm">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                    <tr>
                        <th>#</th>
                        <th>Type</th>
                        <th>From</th>
                        <th>To</th>
                        <th>Days</th>
                        <th>Applied On</th>
                        <th>Status</th>
                        <th>Remarks</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty myRequests}">
                        <tr>
                            <td colspan="9" class="text-center text-muted py-4">
                                No leave requests yet.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="r" items="${myRequests}" varStatus="i">
                        <tr>
                            <td>${i.count}</td>
                            <td>${r.leaveTypeName}</td>
                            <td>${r.startDate}</td>
                            <td>${r.endDate}</td>
                            <td>${r.numDays}</td>
                            <td>${r.appliedOn}</td>
                            <td>
                                <span class="badge
                                    <c:choose>
                                        <c:when test="${r.status == 'APPROVED'}">bg-success</c:when>
                                        <c:when test="${r.status == 'REJECTED'}">bg-danger</c:when>
                                        <c:when test="${r.status == 'CANCELLED'}">bg-secondary</c:when>
                                        <c:otherwise>bg-warning text-dark</c:otherwise>
                                    </c:choose>">
                                    ${r.status}
                                </span>
                            </td>
                            <td>${r.remarks != null ? r.remarks : '—'}</td>
                            <td>
                                <c:if test="${r.status == 'PENDING'}">
                                    <form method="post"
                                          action="${pageContext.request.contextPath}/leave/action"
                                          onsubmit="return confirm('Cancel this request?')">
                                        <input type="hidden" name="action"    value="CANCELLED">
                                        <input type="hidden" name="requestId" value="${r.requestId}">
                                        <button type="submit"
                                                class="btn btn-sm btn-outline-secondary">
                                            Cancel
                                        </button>
                                    </form>
                                </c:if>
                            </td>
                        </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
