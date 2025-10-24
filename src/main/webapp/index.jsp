<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>E-Grievance System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
</head>
<body>
    <%@ include file="includes/header.jsp" %>

    <!-- Display Success/Error Messages -->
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

    <div class="jumbotron bg-light p-5 rounded">
        <div class="container">
            <h1 class="display-4">Welcome to E-Grievance System</h1>
            <p class="lead">A comprehensive platform for students and employees to submit and track complaints efficiently.</p>
            <hr class="my-4">
            <p>Get your issues resolved quickly with our streamlined grievance redressal process.</p>
            
            <c:choose>
                <c:when test="${empty sessionScope.user}">
                    <div class="mt-4">
                        <a class="btn btn-primary btn-lg me-3" href="${pageContext.request.contextPath}/auth/login.jsp">Login</a>
                        <a class="btn btn-outline-primary btn-lg" href="${pageContext.request.contextPath}/auth/register.jsp">Register</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="mt-4">
                        <c:choose>
                            <c:when test="${sessionScope.user.role == 'admin'}">
                                <a class="btn btn-primary btn-lg me-3" href="${pageContext.request.contextPath}/admin/dashboard.jsp">Go to Admin Dashboard</a>
                                <a class="btn btn-outline-primary btn-lg" href="${pageContext.request.contextPath}/complaint?action=list">Manage Complaints</a>
                            </c:when>
                            <c:when test="${sessionScope.user.role == 'user'}">
                                <a class="btn btn-primary btn-lg me-3" href="${pageContext.request.contextPath}/user/dashboard.jsp">Go to Dashboard</a>
                                <a class="btn btn-outline-primary btn-lg" href="${pageContext.request.contextPath}/user/new-complaint.jsp">Submit New Complaint</a>
                            </c:when>
                        </c:choose>
                        <a class="btn btn-secondary btn-lg ms-2" href="${pageContext.request.contextPath}/auth?action=logout">Logout</a>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="container mt-5">
        <div class="row">
            <div class="col-md-4 mb-4">
                <div class="card text-center h-100">
                    <div class="card-body">
                        <div class="feature-icon mb-3">
                            <i class="fas fa-edit fa-3x text-primary"></i>
                        </div>
                        <h5 class="card-title">Easy Complaint Submission</h5>
                        <p class="card-text">Submit your grievances quickly with our user-friendly interface.</p>
                    </div>
                </div>
            </div>
            <div class="col-md-4 mb-4">
                <div class="card text-center h-100">
                    <div class="card-body">
                        <div class="feature-icon mb-3">
                            <i class="fas fa-chart-line fa-3x text-success"></i>
                        </div>
                        <h5 class="card-title">Real-time Tracking</h5>
                        <p class="card-text">Track the status of your complaints in real-time with detailed updates.</p>
                    </div>
                </div>
            </div>
            <div class="col-md-4 mb-4">
                <div class="card text-center h-100">
                    <div class="card-body">
                        <div class="feature-icon mb-3">
                            <i class="fas fa-clock fa-3x text-warning"></i>
                        </div>
                        <h5 class="card-title">Quick Resolution</h5>
                        <p class="card-text">Get your issues resolved efficiently by dedicated officers.</p>
                    </div>
                </div>
            </div>
        </div>

        <!-- Statistics Section (for logged-in users) -->
        <c:if test="${not empty sessionScope.user}">
            <div class="row mt-5">
                <div class="col-12">
                    <h3 class="text-center mb-4">Quick Stats</h3>
                </div>
                <c:if test="${sessionScope.user.role == 'user'}">
                    <div class="col-md-3 mb-3">
                        <div class="card bg-primary text-white text-center">
                            <div class="card-body">
                                <h4>${pendingComplaints}</h4>
                                <p>Pending Complaints</p>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-3 mb-3">
                        <div class="card bg-success text-white text-center">
                            <div class="card-body">
                                <h4>${resolvedComplaints}</h4>
                                <p>Resolved Complaints</p>
                            </div>
                        </div>
                    </div>
                </c:if>
                <c:if test="${sessionScope.user.role == 'admin'}">
                    <div class="col-md-3 mb-3">
                        <div class="card bg-info text-white text-center">
                            <div class="card-body">
                                <h4>${totalComplaints}</h4>
                                <p>Total Complaints</p>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-3 mb-3">
                        <div class="card bg-warning text-white text-center">
                            <div class="card-body">
                                <h4>${pendingReview}</h4>
                                <p>Pending Review</p>
                            </div>
                        </div>
                    </div>
                </c:if>
            </div>
        </c:if>
    </div>

    <%@ include file="includes/footer.jsp" %>
    
    <!-- Bootstrap & Font Awesome -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://kit.fontawesome.com/your-fontawesome-kit.js"></script>
    <script>
        // Auto-dismiss alerts after 5 seconds
        setTimeout(function() {
            var alerts = document.querySelectorAll('.alert');
            alerts.forEach(function(alert) {
                var bsAlert = new bootstrap.Alert(alert);
                bsAlert.close();
            });
        }, 5000);
    </script>
</body>
</html>