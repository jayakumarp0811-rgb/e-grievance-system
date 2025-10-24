<%@ include file="../includes/header.jsp" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>

<h2 class="mb-4">Manage Complaints</h2>

<div class="card">
    <div class="card-header">
        <h5 class="card-title mb-0">All Complaints</h5>
    </div>
    <div class="card-body">
        <c:if test="${empty allComplaints}">
            <p class="text-muted">No complaints found.</p>
        </c:if>
        
        <c:if test="${not empty allComplaints}">
            <div class="table-responsive">
                <table class="table table-striped">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Category</th>
                            <th>Description</th>
                            <th>Filed By</th>
                            <th>Date Filed</th>
                            <th>Status</th>
                            <th>Assigned To</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="complaint" items="${allComplaints}">
                            <tr>
                                <td>${complaint.complaintId}</td>
                                <td>${complaint.category}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${complaint.description.length() > 50}">
                                            ${complaint.description.substring(0, 50)}...
                                        </c:when>
                                        <c:otherwise>
                                            ${complaint.description}
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>${complaint.userName}</td>
                                <td><fmt:formatDate value="${complaint.dateFiled}" pattern="dd/MM/yyyy"/></td>
                                <td>
                                    <span class="badge 
                                        <c:choose>
                                            <c:when test="${complaint.status == 'PENDING'}">bg-warning</c:when>
                                            <c:when test="${complaint.status == 'IN_PROGRESS'}">bg-info</c:when>
                                            <c:when test="${complaint.status == 'RESOLVED'}">bg-success</c:when>
                                            <c:otherwise>bg-secondary</c:otherwise>
                                        </c:choose>">
                                        ${complaint.status}
                                    </span>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty complaint.assignedOfficerName}">
                                            ${complaint.assignedOfficerName}
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-muted">Not assigned</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <div class="btn-group btn-group-sm">
                                        <a href="../complaint?action=view&id=${complaint.complaintId}" 
                                           class="btn btn-outline-primary">View</a>
                                        
                                        <c:if test="${complaint.status == 'PENDING'}">
                                            <form action="../complaint" method="post" class="d-inline">
                                                <input type="hidden" name="action" value="assign">
                                                <input type="hidden" name="complaint_id" value="${complaint.complaintId}">
                                                <button type="submit" class="btn btn-outline-success">Assign</button>
                                            </form>
                                        </c:if>
                                        
                                        <c:if test="${complaint.status == 'IN_PROGRESS' && complaint.assignedToId == sessionScope.user.userId}">
                                            <button type="button" class="btn btn-outline-info" data-bs-toggle="modal" 
                                                    data-bs-target="#resolveModal${complaint.complaintId}">
                                                Resolve
                                            </button>
                                        </c:if>
                                    </div>
                                    
                                    <!-- Resolve Modal -->
                                    <c:if test="${complaint.status == 'IN_PROGRESS' && complaint.assignedToId == sessionScope.user.userId}">
                                        <div class="modal fade" id="resolveModal${complaint.complaintId}" tabindex="-1">
                                            <div class="modal-dialog">
                                                <div class="modal-content">
                                                    <div class="modal-header">
                                                        <h5 class="modal-title">Resolve Complaint #${complaint.complaintId}</h5>
                                                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                                                    </div>
                                                    <form action="../complaint" method="post">
                                                        <input type="hidden" name="action" value="resolve">
                                                        <input type="hidden" name="complaint_id" value="${complaint.complaintId}">
                                                        <div class="modal-body">
                                                            <div class="mb-3">
                                                                <label for="remarks" class="form-label">Remarks/Solution</label>
                                                                <textarea class="form-control" id="remarks" name="remarks" rows="4" 
                                                                          placeholder="Enter the resolution details..." required></textarea>
                                                            </div>
                                                        </div>
                                                        <div class="modal-footer">
                                                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                                                            <button type="submit" class="btn btn-primary">Mark as Resolved</button>
                                                        </div>
                                                    </form>
                                                </div>
                                            </div>
                                        </div>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:if>
    </div>
</div>

<%@ include file="../includes/footer.jsp" %>