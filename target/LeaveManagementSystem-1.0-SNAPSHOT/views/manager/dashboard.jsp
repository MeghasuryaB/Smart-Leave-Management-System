<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>LMS – Manager Dashboard</title>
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

    <h5 class="fw-bold mb-3">Pending Leave Requests – My Team</h5>

    <div class="card shadow-sm">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                    <tr>
                        <th>#</th>
                        <th>Employee</th>
                        <th>Leave Type</th>
                        <th>From</th>
                        <th>To</th>
                        <th>Days</th>
                        <th>Reason</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty pendingRequests}">
                        <tr>
                            <td colspan="8" class="text-center text-muted py-4">
                                No pending requests. 🎉
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="r" items="${pendingRequests}" varStatus="i">
                        <tr>
                            <td>${i.count}</td>
                            <td class="fw-semibold">${r.userName}</td>
                            <td>${r.leaveTypeName}</td>
                            <td>${r.startDate}</td>
                            <td>${r.endDate}</td>
                            <td>${r.numDays}</td>
                            <td class="text-muted small">${r.reason != null ? r.reason : '—'}</td>
                            <td>
                                <!-- Approve / Reject inline forms -->
                                <div class="d-flex gap-2">
                                    <form method="post"
                                          action="${pageContext.request.contextPath}/leave/action">
                                        <input type="hidden" name="action"    value="APPROVED">
                                        <input type="hidden" name="requestId" value="${r.requestId}">
                                        <button type="submit"
                                                class="btn btn-sm btn-success"
                                                onclick="return confirm('Approve this request?')">
                                            ✓ Approve
                                        </button>
                                    </form>

                                    <button class="btn btn-sm btn-danger"
                                            data-bs-toggle="modal"
                                            data-bs-target="#rejectModal"
                                            data-id="${r.requestId}">
                                        ✗ Reject
                                    </button>
                                </div>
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

<!-- Reject Modal – collects remarks before submitting -->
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
                    <label class="form-label fw-semibold">Reason for rejection</label>
                    <textarea name="remarks" class="form-control" rows="3"
                              placeholder="Please provide a reason…" required></textarea>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary"
                            data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-danger">Confirm Reject</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
<script>
    // Pass the request ID into the reject modal
    const rejectModal = document.getElementById('rejectModal');
    rejectModal.addEventListener('show.bs.modal', function (event) {
        const btn = event.relatedTarget;
        document.getElementById('rejectRequestId').value = btn.dataset.id;
    });
</script>
</body>
</html>
