<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Complaint Details - E-Grievance System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
</head>
<body>
    <%@ include file="../includes/header.jsp" %>

    <div class="container mt-4">
        <!-- Display Messages -->
        <c:if test="${not empty successMessage}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                ${successMessage}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        
        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                ${errorMessage}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>

        <div class="row justify-content-center">
            <div class="col-md-10">
                <div class="card">
                    <div class="card-header d-flex justify-content-between align-items-center">
                        <h4 class="card-title mb-0">Complaint Details #<c:out value="${complaint.id}"/></h4>
                        <a href="javascript:history.back()" class="btn btn-secondary btn-sm">Back</a>
                    </div>
                    <div class="card-body">
                        <!-- Complaint Information -->
                        <div class="row mb-4">
                            <div class="col-md-6">
                                <table class="table table-bordered">
                                    <tr>
                                        <th width="40%">Complaint ID:</th>
                                        <td>#<c:out value="${complaint.id}"/></td>
                                    </tr>
                                    <tr>
                                        <th>Category:</th>
                                        <td><c:out value="${complaint.category}"/></td>
                                    </tr>
                                    <tr>
                                        <th>Status:</th>
                                        <td>
                                            <c:choose>
                                                <c:when test="${complaint.status == 'Pending'}">
                                                    <span class="badge bg-warning">Pending</span>
                                                </c:when>
                                                <c:when test="${complaint.status == 'In Progress'}">
                                                    <span class="badge bg-info">In Progress</span>
                                                </c:when>
                                                <c:when test="${complaint.status == 'Resolved'}">
                                                    <span class="badge bg-success">Resolved</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-secondary"><c:out value="${complaint.status}"/></span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                    <tr>
                                        <th>Priority:</th>
                                        <td>
                                            <c:choose>
                                                <c:when test="${complaint.priority == 'High'}">
                                                    <span class="badge bg-danger">High</span>
                                                </c:when>
                                                <c:when test="${complaint.priority == 'Medium'}">
                                                    <span class="badge bg-warning">Medium</span>
                                                </c:when>
                                                <c:when test="${complaint.priority == 'Low'}">
                                                    <span class="badge bg-success">Low</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-secondary"><c:out value="${complaint.priority}"/></span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <div class="col-md-6">
                                <table class="table table-bordered">
                                    <tr>
                                        <th width="40%">Filed By:</th>
                                        <td><c:out value="${complaint.userName}"/></td>
                                    </tr>
                                    <tr>
                                        <th>Date Filed:</th>
                                        <td>
                                            <fmt:formatDate value="${complaint.dateFiled}" pattern="dd/MM/yyyy HH:mm:ss"/>
                                        </td>
                                    </tr>
                                    <c:if test="${not empty complaint.assignedOfficerName}">
                                        <tr>
                                            <th>Assigned Officer:</th>
                                            <td><c:out value="${complaint.assignedOfficerName}"/></td>
                                        </tr>
                                    </c:if>
                                    <c:if test="${not empty complaint.adminRemarks}">
                                        <tr>
                                            <th>Admin Remarks:</th>
                                            <td><c:out value="${complaint.adminRemarks}"/></td>
                                        </tr>
                                    </c:if>
                                </table>
                            </div>
                        </div>

                        <!-- Complaint Title & Description -->
                        <div class="mb-4">
                            <h5>Title</h5>
                            <div class="border p-3 bg-light rounded mb-3">
                                <strong><c:out value="${complaint.title}"/></strong>
                            </div>
                            
                            <h5>Complaint Description</h5>
                            <div class="border p-3 bg-light rounded">
                                <c:out value="${complaint.description}"/>
                            </div>
                        </div>

                        <!-- Admin Actions Section -->
                        <c:if test="${sessionScope.user.role == 'admin'}">
                            <div class="mb-4">
                                <h5>Admin Actions</h5>
                                <div class="border p-3 rounded">
                                    <c:if test="${complaint.status == 'Pending'}">
                                        <form action="${pageContext.request.contextPath}/complaint" method="post" class="d-inline">
                                            <input type="hidden" name="action" value="update">
                                            <input type="hidden" name="id" value="${complaint.id}">
                                            <input type="hidden" name="status" value="In Progress">
                                            <button type="submit" class="btn btn-primary me-2">Start Processing</button>
                                        </form>
                                    </c:if>
                                    
                                    <c:if test="${complaint.status == 'In Progress'}">
                                        <button type="button" class="btn btn-success me-2" data-bs-toggle="modal" data-bs-target="#resolveModal">
                                            Mark as Resolved
                                        </button>
                                    </c:if>
                                    
                                    <c:if test="${complaint.status != 'Resolved'}">
                                        <button type="button" class="btn btn-warning" data-bs-toggle="modal" data-bs-target="#remarksModal">
                                            Add Remarks
                                        </button>
                                    </c:if>
                                </div>
                            </div>
                        </c:if>

                        <!-- Navigation -->
                        <div class="text-center mt-4">
                            <c:choose>
                                <c:when test="${sessionScope.user.role == 'user'}">
                                    <a href="${pageContext.request.contextPath}/user/dashboard.jsp" class="btn btn-primary">Back to Dashboard</a>
                                </c:when>
                                <c:when test="${sessionScope.user.role == 'admin'}">
                                    <a href="${pageContext.request.contextPath}/admin/dashboard.jsp" class="btn btn-primary">Back to Dashboard</a>
                                </c:when>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Resolve Modal -->
    <c:if test="${sessionScope.user.role == 'admin' && complaint.status == 'In Progress'}">
        <div class="modal fade" id="resolveModal" tabindex="-1">
            <div class="modal-dialog">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title">Resolve Complaint #${complaint.id}</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <form action="${pageContext.request.contextPath}/complaint" method="post">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="id" value="${complaint.id}">
                        <input type="hidden" name="status" value="Resolved">
                        <div class="modal-body">
                            <div class="mb-3">
                                <label for="adminRemarks" class="form-label">Resolution Details</label>
                                <textarea class="form-control" id="adminRemarks" name="adminRemarks" rows="4" 
                                          placeholder="Enter the resolution details and final remarks..." required></textarea>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                            <button type="submit" class="btn btn-success">Mark as Resolved</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </c:if>

    <!-- Add Remarks Modal -->
    <c:if test="${sessionScope.user.role == 'admin' && complaint.status != 'Resolved'}">
        <div class="modal fade" id="remarksModal" tabindex="-1">
            <div class="modal-dialog">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title">Add Remarks for Complaint #${complaint.id}</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <form action="${pageContext.request.contextPath}/complaint" method="post">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="id" value="${complaint.id}">
                        <div class="modal-body">
                            <div class="mb-3">
                                <label for="adminRemarks" class="form-label">Remarks</label>
                                <textarea class="form-control" id="adminRemarks" name="adminRemarks" rows="4" 
                                          placeholder="Enter your remarks or updates..." required></textarea>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                            <button type="submit" class="btn btn-primary">Save Remarks</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </c:if>

    <%@ include file="../includes/footer.jsp" %>
    
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Auto-dismiss alerts after 5 seconds
        setTimeout(function() {
            var alerts = document.querySelectorAll('.alert');
            alerts.forEach(function(alert) {
                var bsAlert = new bootstrap.Alert(alert);
                bsAlert.close();
            });
        }, 5000);
        
        // Initialize modals if they exist
        var resolveModal = document.getElementById('resolveModal');
        var remarksModal = document.getElementById('remarksModal');
        
        if (resolveModal) {
            new bootstrap.Modal(resolveModal);
        }
        if (remarksModal) {
            new bootstrap.Modal(remarksModal);
        }
    </script>
</body>
</html>