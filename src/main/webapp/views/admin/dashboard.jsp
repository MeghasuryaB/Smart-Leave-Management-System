<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>LMS – Admin Dashboard</title>
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<%@ include file="/views/common/navbar.jsp" %>

<div class="container py-4">

    <c:if test="${not empty param.msg}">
        <div class="alert alert-success alert-dismissible fade show">
            ${param.msg} <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h5 class="fw-bold mb-0">All Leave Requests</h5>
        <!-- Filter by status -->
        <div class="btn-group btn-group-sm" role="group">
            <button type="button" class="btn btn-outline-secondary active"
                    onclick="filterTable('ALL')">All</button>
            <button type="button" class="btn btn-outline-warning"
                    onclick="filterTable('PENDING')">Pending</button>
            <button type="button" class="btn btn-outline-success"
                    onclick="filterTable('APPROVED')">Approved</button>
            <button type="button" class="btn btn-outline-danger"
                    onclick="filterTable('REJECTED')">Rejected</button>
        </div>
    </div>

    <div class="card shadow-sm">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0" id="requestTable">
                <thead class="table-light">
                    <tr>
                        <th>#</th>
                        <th>Employee</th>
                        <th>Leave Type</th>
                        <th>From</th>
                        <th>To</th>
                        <th>Days</th>
                        <th>Status</th>
                        <th>Actioned By</th>
                        <th>Remarks</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty allRequests}">
                        <tr>
                            <td colspan="10" class="text-center text-muted py-4">
                                No requests found.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="r" items="${allRequests}" varStatus="i">
                        <tr data-status="${r.status}">
                            <td>${i.count}</td>
                            <td class="fw-semibold">${r.userName}</td>
                            <td>${r.leaveTypeName}</td>
                            <td>${r.startDate}</td>
                            <td>${r.endDate}</td>
                            <td>${r.numDays}</td>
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
                            <td>${r.actionedByName != null ? r.actionedByName : '—'}</td>
                            <td class="small text-muted">${r.remarks != null ? r.remarks : '—'}</td>
                            <td>
                                <c:if test="${r.status == 'PENDING'}">
                                    <div class="d-flex gap-1">
                                        <form method="post"
                                              action="${pageContext.request.contextPath}/leave/action">
                                            <input type="hidden" name="action" value="APPROVED">
                                            <input type="hidden" name="requestId" value="${r.requestId}">
                                            <button class="btn btn-xs btn-success btn-sm"
                                                    onclick="return confirm('Approve?')">✓</button>
                                        </form>
                                        <button class="btn btn-xs btn-danger btn-sm"
                                                data-bs-toggle="modal"
                                                data-bs-target="#rejectModal"
                                                data-id="${r.requestId}">✗</button>
                                    </div>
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

<!-- Reject Modal -->
<div class="modal fade" id="rejectModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <form method="post" action="${pageContext.request.contextPath}/leave/action">
                <input type="hidden" name="action"    value="REJECTED">
                <input type="hidden" name="requestId" id="rejectRequestId">
                <div class="modal-header">
                    <h5 class="modal-title">Reject Leave Request</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <textarea name="remarks" class="form-control" rows="3"
                              placeholder="Reason for rejection…" required></textarea>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-danger">Reject</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
<script>
    const rejectModal = document.getElementById('rejectModal');
    rejectModal.addEventListener('show.bs.modal', e => {
        document.getElementById('rejectRequestId').value = e.relatedTarget.dataset.id;
    });

    function filterTable(status) {
        document.querySelectorAll('#requestTable tbody tr[data-status]').forEach(row => {
            row.style.display = (status === 'ALL' || row.dataset.status === status)
                ? '' : 'none';
        });
    }
</script>
</body>
</html>
