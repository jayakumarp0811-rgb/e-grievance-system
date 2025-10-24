<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Complaints - E-Grievance System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        /* Add the same CSS styles as dashboard.jsp */
        :root {
            --primary-gradient: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            --warning-gradient: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
            --info-gradient: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
            --success-gradient: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
        }
        
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            min-height: 100vh;
        }
        
        .navbar {
            background: linear-gradient(135deg, #2c3e50 0%, #3498db 100%) !important;
            box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
            border-bottom: 3px solid #ff6b6b;
        }
        
        .page-header {
            background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(248, 249, 250, 0.95) 100%);
            border-radius: 20px;
            padding: 2rem;
            margin: 2rem 0;
            box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
            backdrop-filter: blur(10px);
        }
        
        .table-container {
            background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(248, 249, 250, 0.95) 100%);
            border-radius: 20px;
            padding: 2rem;
            box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
            backdrop-filter: blur(10px);
        }
        
        .table-custom {
            background: white;
            border-radius: 15px;
            overflow: hidden;
            box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
        }
        
        .table-custom th {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border: none;
            font-weight: 600;
            padding: 1rem;
        }
        
        .btn-primary-custom {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            border: none;
            border-radius: 25px;
            padding: 12px 30px;
            font-weight: 600;
            transition: all 0.3s ease;
            box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
            color: white;
        }
        
        .btn-primary-custom:hover {
            transform: translateY(-2px);
            box-shadow: 0 8px 25px rgba(102, 126, 234, 0.6);
            background: linear-gradient(135deg, #5a6fd8 0%, #6a4190 100%);
            color: white;
        }
        
        .badge-custom {
            padding: 8px 12px;
            border-radius: 20px;
            font-weight: 600;
            font-size: 0.75em;
        }
        
        .badge-warning { background: linear-gradient(135deg, #fa709a 0%, #fee140 100%) !important; }
        .badge-info { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%) !important; }
        .badge-success { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%) !important; }
        
        footer {
            background: linear-gradient(135deg, #2c3e50 0%, #3498db 100%) !important;
            color: white;
            margin-top: 3rem;
            border-top: 3px solid #ff6b6b;
        }
    </style>
</head>
<body>
    <%@ include file="../includes/header.jsp" %>

    <div class="container">
        <div class="page-header">
            <div class="d-flex justify-content-between align-items-center">
                <h2 class="mb-0">My Complaints</h2>
                <a href="<%= response.encodeURL(request.getContextPath() + "/user/new-complaint.jsp") %>" 
                   class="btn btn-primary-custom">New Complaint</a>
            </div>
        </div>

        <div class="table-container">
            <c:if test="${empty complaints}">
                <div class="text-center py-5">
                    <h4 class="text-muted mb-3">No complaints submitted yet</h4>
                    <p class="text-muted mb-4">Start by submitting your first complaint</p>
                    <a href="<%= response.encodeURL(request.getContextPath() + "/user/new-complaint.jsp") %>" 
                       class="btn btn-primary-custom">Submit First Complaint</a>
                </div>
            </c:if>
            
            <c:if test="${not empty complaints}">
                <div class="table-responsive">
                    <table class="table table-custom table-striped">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Category</th>
                                <th>Description</th>
                                <th>Date Filed</th>
                                <th>Status</th>
                                <th>Assigned To</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="complaint" items="${complaints}">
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
                                    <td>${complaint.dateFiled}</td>
                                    <td>
                                        <span class="badge badge-custom 
                                            <c:choose>
                                                <c:when test="${complaint.status == 'PENDING'}">badge-warning</c:when>
                                                <c:when test="${complaint.status == 'IN_PROGRESS'}">badge-info</c:when>
                                                <c:when test="${complaint.status == 'RESOLVED'}">badge-success</c:when>
                                            </c:choose>">
                                            ${complaint.status}
                                        </span>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty complaint.assignedToName}">
                                                ${complaint.assignedToName}
                                            </c:when>
                                            <c:otherwise>
                                                <span class="text-muted">Not assigned</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <!-- URL Rewriting for View Details link -->
                                        <a href="<%= response.encodeURL("complaint?action=view&id=" + request.getAttribute("complaintId")) %>" 
                                           class="btn btn-sm btn-outline-primary">View Details</a>
                                        
                                        <!-- Alternative method using JSTL with URL rewriting -->
                                        <c:url var="viewComplaintUrl" value="/complaint">
                                            <c:param name="action" value="view" />
                                            <c:param name="id" value="${complaint.complaintId}" />
                                        </c:url>
                                        <a href="${viewComplaintUrl}" class="btn btn-sm btn-outline-primary">View Details</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
                
                <!-- URL Rewriting for navigation links if you have pagination -->
                <div class="d-flex justify-content-between align-items-center mt-4">
                    <div>
                        <c:if test="${currentPage > 1}">
                            <c:url var="prevPageUrl" value="/user/my-complaints.jsp">
                                <c:param name="page" value="${currentPage - 1}" />
                            </c:url>
                            <a href="${prevPageUrl}" class="btn btn-outline-primary">Previous</a>
                        </c:if>
                    </div>
                    
                    <span class="text-muted">Page ${currentPage} of ${totalPages}</span>
                    
                    <div>
                        <c:if test="${currentPage < totalPages}">
                            <c:url var="nextPageUrl" value="/user/my-complaints.jsp">
                                <c:param name="page" value="${currentPage + 1}" />
                            </c:url>
                            <a href="${nextPageUrl}" class="btn btn-outline-primary">Next</a>
                        </c:if>
                    </div>
                </div>
            </c:if>
        </div>
    </div>

    <%@ include file="../includes/footer.jsp" %>
    
    <!-- JavaScript with URL rewriting for dynamic actions -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Function to handle complaint actions with URL rewriting
        function viewComplaintDetails(complaintId) {
            <%
            String baseUrl = response.encodeURL(request.getContextPath() + "/complaint");
            %>
            var url = '<%= baseUrl %>?action=view&id=' + complaintId;
            window.location.href = url;
        }
        
        function deleteComplaint(complaintId) {
            if (confirm('Are you sure you want to delete this complaint?')) {
                <%
                String deleteUrl = response.encodeURL(request.getContextPath() + "/complaint");
                %>
                var url = '<%= deleteUrl %>?action=delete&id=' + complaintId;
                window.location.href = url;
            }
        }
        
        // Function to handle logout with URL rewriting
        function logoutUser() {
            <%
            String logoutUrl = response.encodeURL(request.getContextPath() + "/LogoutServlet");
            %>
            window.location.href = '<%= logoutUrl %>';
        }
        
        // Function to navigate with URL rewriting
        function navigateTo(url) {
            <%
            String contextPath = request.getContextPath();
            %>
            var encodedUrl = '<%= response.encodeURL(contextPath) %>' + url;
            window.location.href = encodedUrl;
        }
    </script>
</body>
</html>