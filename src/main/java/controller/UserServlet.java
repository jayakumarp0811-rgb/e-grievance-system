package controller;

import dao.ComplaintDAO;
import dao.UserDAO;
import model.Complaint;
import model.User;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.util.logging.Logger;
import java.util.logging.Level;

@SuppressWarnings("serial")
@WebServlet("/user") // Added WebServlet annotation for URL mapping
public class UserServlet extends HttpServlet {
    private static final Logger logger = Logger.getLogger(UserServlet.class.getName());
    private ComplaintDAO complaintDAO;
    private UserDAO userDAO;
    
    @Override
    public void init() throws ServletException {
        try {
            complaintDAO = new ComplaintDAO();
            userDAO = new UserDAO();
            logger.info("UserServlet initialized successfully");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to initialize UserServlet", e);
            throw new ServletException("Failed to initialize UserServlet", e);
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false); // Use false to avoid creating new session
        
        // Check if user is authenticated
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login.jsp");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        String role = user.getRole();
        
        logger.info("Loading dashboard for user: " + user.getName() + " (ID: " + user.getUserId() + ", Role: " + role + ")");
        
        try {
            if ("USER".equalsIgnoreCase(role)) {
                showUserDashboard(request, response, user);
            } else if ("OFFICER".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role)) {
                showOfficerDashboard(request, response, user);
            } else {
                // Handle unknown role
                session.setAttribute("error", "Unknown user role. Please contact administrator.");
                response.sendRedirect(request.getContextPath() + "/auth/login.jsp");
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error loading dashboard for user: " + user.getUserId(), e);
            session.setAttribute("error", "An error occurred while loading the dashboard. Please try again.");
            response.sendRedirect(request.getContextPath() + "/error.jsp");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // For POST requests, redirect to GET to maintain consistent behavior
        // or handle specific POST actions if needed
        String action = request.getParameter("action");
        if (action != null) {
            // Handle specific POST actions here if needed
            handlePostAction(request, response);
        } else {
            doGet(request, response);
        }
    }
    
    private void handlePostAction(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // This method can handle specific POST actions if needed
        // For now, just redirect to GET
        doGet(request, response);
    }
    
    private void showUserDashboard(HttpServletRequest request, HttpServletResponse response, User user) 
            throws ServletException, IOException {
        
        try {
            // Load complaints from database
            List<Complaint> complaints = complaintDAO.getComplaintsByUser(user.getUserId());
            request.setAttribute("complaints", complaints);
            
            // Load user statistics
            long totalComplaints = complaints.size();
            long pendingComplaints = complaints.stream()
                    .filter(c -> "PENDING".equalsIgnoreCase(c.getStatus()))
                    .count();
            long resolvedComplaints = complaints.stream()
                    .filter(c -> "RESOLVED".equalsIgnoreCase(c.getStatus()))
                    .count();
            
            // Set statistics attributes
            request.setAttribute("totalComplaints", totalComplaints);
            request.setAttribute("pendingComplaints", pendingComplaints);
            request.setAttribute("resolvedComplaints", resolvedComplaints);
            
            logger.info("Displaying " + complaints.size() + " complaints for user " + user.getUserId());
            
            // Debug logging in development
            if (logger.isLoggable(Level.FINE)) {
                for (Complaint complaint : complaints) {
                    logger.fine("Complaint ID: " + complaint.getComplaintId() + 
                              ", Category: " + complaint.getCategory() + 
                              ", Status: " + complaint.getStatus());
                }
            }
            
            // Forward to user dashboard
            request.getRequestDispatcher("/user/dashboard.jsp").forward(request, response);
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error loading user dashboard for user: " + user.getUserId(), e);
            request.setAttribute("error", "Failed to load complaints. Please try again.");
            request.getRequestDispatcher("/user/dashboard.jsp").forward(request, response);
        }
    }
    
    private void showOfficerDashboard(HttpServletRequest request, HttpServletResponse response, User user) 
            throws ServletException, IOException {
        
        try {
            // Load different data based on user role
            List<Complaint> pendingComplaints = complaintDAO.getPendingComplaints();
            List<Complaint> assignedComplaints = complaintDAO.getComplaintsByOfficer(user.getUserId());
            List<Complaint> allComplaints = complaintDAO.getAllComplaints();
            List<User> officers = userDAO.getAllOfficers();
            
            // Set request attributes
            request.setAttribute("pendingComplaints", pendingComplaints);
            request.setAttribute("assignedComplaints", assignedComplaints);
            request.setAttribute("allComplaints", allComplaints);
            request.setAttribute("officers", officers);
            
            // Load statistics for officer dashboard
            long totalPending = pendingComplaints.size();
            long totalAssigned = assignedComplaints.size();
            long totalResolved = assignedComplaints.stream()
                    .filter(c -> "RESOLVED".equalsIgnoreCase(c.getStatus()))
                    .count();
            
            request.setAttribute("totalPending", totalPending);
            request.setAttribute("totalAssigned", totalAssigned);
            request.setAttribute("totalResolved", totalResolved);
            
            logger.info("Loading officer dashboard for: " + user.getName() + 
                       " - Pending: " + totalPending + 
                       ", Assigned: " + totalAssigned + 
                       ", Resolved: " + totalResolved);
            
            // Forward to appropriate dashboard based on role
            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
            } else {
                request.getRequestDispatcher("/officer/dashboard.jsp").forward(request, response);
            }
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error loading officer dashboard for user: " + user.getUserId(), e);
            request.setAttribute("error", "Failed to load dashboard data. Please try again.");
            
            // Try to forward to a fallback page
            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
            } else {
                request.getRequestDispatcher("/officer/dashboard.jsp").forward(request, response);
            }
        }
    }
    
    // Helper method to check if user has officer privileges
    @SuppressWarnings("unused")
	private boolean isOfficer(User user) {
        return user != null && 
               ("OFFICER".equalsIgnoreCase(user.getRole()) || 
                "ADMIN".equalsIgnoreCase(user.getRole()));
    }
    
    // Helper method to check if user has admin privileges
    @SuppressWarnings("unused")
	private boolean isAdmin(User user) {
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
    }
}