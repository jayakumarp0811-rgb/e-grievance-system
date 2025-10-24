<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>User Dashboard - E-Grievance System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        :root {
            --primary-gradient: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            --secondary-gradient: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
            --success-gradient: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
            --warning-gradient: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
            --info-gradient: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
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
        
        .dashboard-header {
            background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(248, 249, 250, 0.95) 100%);
            border-radius: 20px;
            padding: 2rem;
            margin: 2rem 0;
            box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
            backdrop-filter: blur(10px);
        }
        
        .stats-card {
            background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
            border: none;
            border-radius: 15px;
            box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
            transition: all 0.3s ease;
            overflow: hidden;
            margin-bottom: 1.5rem;
        }
        
        .stats-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2);
        }
        
        .card-primary {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
        }
        
        .card-warning {
            background: linear-gradient(135deg, #fa709a 0%, #fee140 100%) !important;
        }
        
        .card-info {
            background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%) !important;
        }
        
        .card-success {
            background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%) !important;
        }
        
        .btn-primary-custom {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            border: none;
            border-radius: 25px;
            padding: 12px 30px;
            font-weight: 600;
            transition: all 0.3s ease;
            box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
        }
        
        .btn-primary-custom:hover {
            transform: translateY(-2px);
            box-shadow: 0 8px 25px rgba(102, 126, 234, 0.6);
            background: linear-gradient(135deg, #5a6fd8 0%, #6a4190 100%);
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
        
        .badge-custom {
            padding: 8px 12px;
            border-radius: 20px;
            font-weight: 600;
            font-size: 0.75em;
        }
        
        .badge-warning { background: linear-gradient(135deg, #fa709a 0%, #fee140 100%) !important; }
        .badge-info { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%) !important; }
        .badge-success { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%) !important; }
        
        .alert-custom {
            border: none;
            border-radius: 15px;
            box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
        }
        
        footer {
            background: linear-gradient(135deg, #2c3e50 0%, #3498db 100%) !important;
            color: white;
            margin-top: 3rem;
            border-top: 3px solid #ff6b6b;
        }
        
        @keyframes fadeInUp {
            from {
                opacity: 0;
                transform: translateY(30px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
        
        .stats-card, .table-container {
            animation: fadeInUp 0.6s ease-out;
        }
    </style>
</head>
<body>
    <%@ include file="../includes/header.jsp" %>

    <div class="container">
        <div class="dashboard-header">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <h2 class="mb-0">User Dashboard</h2>
                <a href="${pageContext.request.contextPath}/user/new-complaint.jsp" class="btn btn-primary-custom">New Complaint</a>
            </div>
            
            <c:if test="${not empty sessionScope.success}">
                <div class="alert alert-success alert-custom alert-dismissible fade show" role="alert">
                    ${sessionScope.success}
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
                <c:remove var="success" scope="session"/>
            </c:if>
            
            <c:if test="${not empty sessionScope.error}">
                <div class="alert alert-danger alert-custom alert-dismissible fade show" role="alert">
                    ${sessionScope.error}
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
                <c:remove var="error" scope="session"/>
            </c:if>
        </div>

        <!-- Statistics Cards -->
        <div class="row mb-4">
            <div class="col-md-3">
                <div class="stats-card card-primary text-white">
                    <div class="card-body text-center">
                        <h5 class="card-title">Total Complaints</h5>
                        <h3 class="card-text">
                            <c:choose>
                                <c:when test="${not empty complaints}">${complaints.size()}</c:when>
                                <c:otherwise>0</c:otherwise>
                            </c:choose>
                        </h3>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="stats-card card-warning text-white">
                    <div class="card-body text-center">
                        <h5 class="card-title">Pending</h5>
                        <h3 class="card-text">
                            <c:set var="pendingCount" value="0"/>
                            <c:if test="${not empty complaints}">
                                <c:forEach var="complaint" items="${complaints}">
                                    <c:if test="${complaint.status == 'PENDING'}">
                                        <c:set var="pendingCount" value="${pendingCount + 1}"/>
                                    </c:if>
                                </c:forEach>
                            </c:if>
                            ${pendingCount}
                        </h3>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="stats-card card-info text-white">
                    <div class="card-body text-center">
                        <h5 class="card-title">In Progress</h5>
                        <h3 class="card-text">
                            <c:set var="progressCount" value="0"/>
                            <c:if test="${not empty complaints}">
                                <c:forEach var="complaint" items="${complaints}">
                                    <c:if test="${complaint.status == 'IN_PROGRESS'}">
                                        <c:set var="progressCount" value="${progressCount + 1}"/>
                                    </c:if>
                                </c:forEach>
                            </c:if>
                            ${progressCount}
                        </h3>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="stats-card card-success text-white">
                    <div class="card-body text-center">
                        <h5 class="card-title">Resolved</h5>
                        <h3 class="card-text">
                            <c:set var="resolvedCount" value="0"/>
                            <c:if test="${not empty complaints}">
                                <c:forEach var="complaint" items="${complaints}">
                                    <c:if test="${complaint.status == 'RESOLVED'}">
                                        <c:set var="resolvedCount" value="${resolvedCount + 1}"/>
                                    </c:if>
                                </c:forEach>
                            </c:if>
                            ${resolvedCount}
                        </h3>
                    </div>
                </div>
            </div>
        </div>

        <!-- Recent Complaints -->
        <div class="table-container">
            <h4 class="mb-4">Recent Complaints</h4>
            
            <c:if test="${empty complaints}">
                <div class="text-center py-4">
                    <p class="text-muted">No complaints submitted yet.</p>
                    <a href="user/new-complaint.jsp" class="btn btn-primary-custom">Submit Your First Complaint</a>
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
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="complaint" items="${complaints}" end="4">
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
                                        <a href="../complaint?action=view&id=${complaint.complaintId}" 
                                           class="btn btn-sm btn-outline-primary">View Details</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
                <div class="text-center mt-3">
                    <a href="user/complaints.jsp" class="btn btn-primary-custom">View All Complaints</a>
                </div>
            </c:if>
        </div>
    </div>

    <%@ include file="../includes/footer.jsp" %>
    
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>