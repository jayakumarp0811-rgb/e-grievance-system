<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard - E-Grievance System</title>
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
        
        .panel-card {
            background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(248, 249, 250, 0.95) 100%);
            border-radius: 20px;
            padding: 1.5rem;
            box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
            backdrop-filter: blur(10px);
            height: 100%;
        }
        
        .list-group-item-custom {
            border: none;
            border-bottom: 1px solid #e9ecef;
            padding: 1rem 1.25rem;
            transition: all 0.3s ease;
            border-radius: 10px;
            margin-bottom: 0.5rem;
        }
        
        .list-group-item-custom:hover {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            transform: translateX(5px);
        }
        
        .btn-assign {
            background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
            border: none;
            border-radius: 20px;
            padding: 6px 15px;
            font-size: 0.875rem;
            font-weight: 600;
            transition: all 0.3s ease;
        }
        
        .btn-assign:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 15px rgba(67, 233, 123, 0.4);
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
        
        .stats-card, .panel-card {
            animation: fadeInUp 0.6s ease-out;
        }
    </style>
</head>
<body>
    <%@ include file="../includes/header.jsp" %>

    <div class="container">
        <div class="dashboard-header">
            <h2 class="mb-0">Officer Dashboard</h2>
            
            <c:if test="${not empty sessionScope.success}">
                <div class="alert alert-success alert-custom alert-dismissible fade show mt-3" role="alert">
                    ${sessionScope.success}
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
                <c:remove var="success" scope="session"/>
            </c:if>
            
            <c:if test="${not empty sessionScope.error}">
                <div class="alert alert-danger alert-custom alert-dismissible fade show mt-3" role="alert">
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
                                <c:when test="${not empty allComplaints}">${allComplaints.size()}</c:when>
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
                            <c:choose>
                                <c:when test="${not empty pendingComplaints}">${pendingComplaints.size()}</c:when>
                                <c:otherwise>0</c:otherwise>
                            </c:choose>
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
                            <c:if test="${not empty allComplaints}">
                                <c:forEach var="complaint" items="${allComplaints}">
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
                            <c:if test="${not empty allComplaints}">
                                <c:forEach var="complaint" items="${allComplaints}">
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

        <!-- Dashboard Panels -->
        <div class="row">
            <div class="col-md-6">
                <div class="panel-card">
                    <h5 class="card-title mb-3">Pending Complaints</h5>
                    
                    <c:if test="${empty pendingComplaints}">
                        <p class="text-muted">No pending complaints.</p>
                    </c:if>
                    
                    <c:if test="${not empty pendingComplaints}">
                        <div class="list-group">
                            <c:forEach var="complaint" items="${pendingComplaints}" end="4">
                                <div class="list-group-item-custom">
                                    <div class="d-flex w-100 justify-content-between">
                                        <h6 class="mb-1">${complaint.category}</h6>
                                        <small>#${complaint.complaintId}</small>
                                    </div>
                                    <p class="mb-1">
                                        <c:choose>
                                            <c:when test="${complaint.description.length() > 100}">
                                                ${complaint.description.substring(0, 100)}...
                                            </c:when>
                                            <c:otherwise>
                                                ${complaint.description}
                                            </c:otherwise>
                                        </c:choose>
                                    </p>
                                    <small>Filed by: ${complaint.userName}</small>
                                    <div class="mt-2">
                                        <form action="../complaint" method="post" class="d-inline">
                                            <input type="hidden" name="action" value="assign">
                                            <input type="hidden" name="complaint_id" value="${complaint.complaintId}">
                                            <button type="submit" class="btn btn-assign">Assign to Me</button>
                                        </form>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                        <div class="text-center mt-3">
                            <a href="admin/manage-complaints.jsp" class="btn btn-outline-primary">View All Complaints</a>
                        </div>
                    </c:if>
                </div>
            </div>
            
            <div class="col-md-6">
                <div class="panel-card">
                    <h5 class="card-title mb-3">Recent Activity</h5>
                    
                    <c:if test="${empty allComplaints}">
                        <p class="text-muted">No recent activity.</p>
                    </c:if>
                    
                    <c:if test="${not empty allComplaints}">
                        <div class="list-group">
                            <c:forEach var="complaint" items="${allComplaints}" end="4">
                                <div class="list-group-item-custom">
                                    <div class="d-flex w-100 justify-content-between">
                                        <h6 class="mb-1">${complaint.category}</h6>
                                        <span class="badge badge-custom 
                                            <c:choose>
                                                <c:when test="${complaint.status == 'PENDING'}">badge-warning</c:when>
                                                <c:when test="${complaint.status == 'IN_PROGRESS'}">badge-info</c:when>
                                                <c:when test="${complaint.status == 'RESOLVED'}">badge-success</c:when>
                                            </c:choose>">
                                            ${complaint.status}
                                        </span>
                                    </div>
                                    <p class="mb-1 small">
                                        <c:choose>
                                            <c:when test="${complaint.description.length() > 80}">
                                                ${complaint.description.substring(0, 80)}...
                                            </c:when>
                                            <c:otherwise>
                                                ${complaint.description}
                                            </c:otherwise>
                                        </c:choose>
                                    </p>
                                    <small class="text-muted">
                                        Filed by: ${complaint.userName}
                                        <c:if test="${not empty complaint.assignedOfficerName}">
                                            | Assigned to: ${complaint.assignedOfficerName}
                                        </c:if>
                                    </small>
                                </div>
                            </c:forEach>
                        </div>
                    </c:if>
                </div>
            </div>
        </div>
    </div>

    <%@ include file="../includes/footer.jsp" %>
    
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>