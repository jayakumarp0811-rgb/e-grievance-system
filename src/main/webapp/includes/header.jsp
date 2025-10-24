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
    <nav class="navbar navbar-expand-lg navbar-dark bg-primary">
        <div class="container">
            <a class="navbar-brand" href="${pageContext.request.contextPath}/index.jsp">E-Grievance System</a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="navbarNav">
                <ul class="navbar-nav me-auto">
                    <c:if test="${not empty sessionScope.user}">
                        <c:if test="${sessionScope.user.role == 'USER'}">
                            <li class="nav-item">
                                <a class="nav-link" href="${pageContext.request.contextPath}/user/dashboard.jsp">Dashboard</a>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link" href="${pageContext.request.contextPath}/user/complaints.jsp">My Complaints</a>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link" href="${pageContext.request.contextPath}/user/new-complaint.jsp">New Complaint</a>
                            </li>
                        </c:if>
                        <c:if test="${sessionScope.user.role == 'OFFICER'}">
                            <li class="nav-item">
                                <a class="nav-link" href="${pageContext.request.contextPath}/admin/dashboard.jsp">Dashboard</a>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link" href="${pageContext.request.contextPath}/admin/manage-complaints.jsp">Manage Complaints</a>
                            </li>
                        </c:if>
                    </c:if>
                </ul>
                <ul class="navbar-nav">
                    <c:if test="${not empty sessionScope.user}">
                        <li class="nav-item">
                            <span class="navbar-text me-3">Welcome, ${sessionScope.user.name}</span>
                        </li>
                        <li class="nav-item">
                            <form action="${pageContext.request.contextPath}/auth" method="post" class="d-inline">
                                <input type="hidden" name="action" value="logout">
                                <button type="submit" class="btn btn-outline-light btn-sm">Logout</button>
                            </form>
                        </li>
                    </c:if>
                    <c:if test="${empty sessionScope.user}">
                        <li class="nav-item">
                            <a class="nav-link" href="${pageContext.request.contextPath}/auth/login.jsp">Login</a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link" href="${pageContext.request.contextPath}/auth/register.jsp">Register</a>
                        </li>
                    </c:if>
                </ul>
            </div>
        </div>
    </nav>
<!-- In your includes/header.jsp file, add URL rewriting to navigation links -->
<nav class="navbar navbar-expand-lg navbar-dark">
    <div class="container">
        <a class="navbar-brand" href="<%= response.encodeURL(request.getContextPath() + "/user/dashboard.jsp") %>">
            E-Grievance System
        </a>
        
        <div class="navbar-nav ms-auto">
            <a class="nav-link" href="<%= response.encodeURL(request.getContextPath() + "/user/dashboard.jsp") %>">
                Dashboard
            </a>
            <a class="nav-link active" href="<%= response.encodeURL(request.getContextPath() + "/user/my-complaints.jsp") %>">
                My Complaints
            </a>
            <a class="nav-link" href="<%= response.encodeURL(request.getContextPath() + "/user/new-complaint.jsp") %>">
                New Complaint
            </a>
            <a class="nav-link" href="<%= response.encodeURL(request.getContextPath() + "/user/profile.jsp") %>">
                Profile
            </a>
            <a class="nav-link" href="<%= response.encodeURL(request.getContextPath() + "/LogoutServlet") %>">
                Logout
            </a>
        </div>
    </div>
</nav>
    <div class="container mt-4">
        <c:if test="${not empty sessionScope.success}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                ${sessionScope.success}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
            <c:remove var="success" scope="session"/>
        </c:if>
        
        <c:if test="${not empty sessionScope.error}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                ${sessionScope.error}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
            <c:remove var="error" scope="session"/>
        </c:if>