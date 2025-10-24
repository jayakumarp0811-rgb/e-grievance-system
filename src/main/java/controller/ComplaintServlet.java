package controller;

import dao.ComplaintDAO;
import model.Complaint;
import model.User;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.logging.Logger;
import java.util.logging.Level;

@SuppressWarnings("serial")
@WebServlet("/complaint") // Added WebServlet annotation for URL mapping
public class ComplaintServlet extends HttpServlet {
    private static final Logger logger = Logger.getLogger(ComplaintServlet.class.getName());
    private ComplaintDAO complaintDAO;
    
    @Override
    public void init() throws ServletException {
        try {
            complaintDAO = new ComplaintDAO();
            logger.info("ComplaintServlet initialized successfully");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to initialize ComplaintServlet", e);
            throw new ServletException("Failed to initialize ComplaintServlet", e);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        HttpSession session = request.getSession(false); // Use false to avoid creating new session
        
        // Check if user is authenticated
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login.jsp");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        
        try {
            if ("create".equals(action)) {
                createComplaint(request, response, user);
            } else if ("assign".equals(action)) {
                assignComplaint(request, response, user);
            } else if ("resolve".equals(action)) {
                resolveComplaint(request, response, user);
            } else {
                // Handle unknown action
                session.setAttribute("error", "Unknown action requested.");
                response.sendRedirect(request.getContextPath() + "/user");
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error processing complaint action: " + action, e);
            session.setAttribute("error", "An unexpected error occurred. Please try again.");
            response.sendRedirect(request.getContextPath() + "/user");
        }
    }
    
    // Added doGet method for potential GET requests
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login.jsp");
            return;
        }
        
        response.sendRedirect(request.getContextPath() + "/user");
    }
    
    private void createComplaint(HttpServletRequest request, HttpServletResponse response, User user) 
            throws ServletException, IOException {
        
        String category = request.getParameter("category");
        String description = request.getParameter("description");
        String priority = request.getParameter("priority"); // Added priority parameter
        
        HttpSession session = request.getSession();
        
        // Input validation
        if (category == null || category.trim().isEmpty() || 
            description == null || description.trim().isEmpty()) {
            
            session.setAttribute("error", "Category and description are required!");
            response.sendRedirect(request.getContextPath() + "/user/new-complaint.jsp");
            return;
        }
        
        category = category.trim();
        description = description.trim();
        
        // Validate category
        if (!isValidCategory(category)) {
            session.setAttribute("error", "Invalid category selected.");
            response.sendRedirect(request.getContextPath() + "/user/new-complaint.jsp");
            return;
        }
        
        // Validate description length
        if (description.length() < 10) {
            session.setAttribute("error", "Description must be at least 10 characters long.");
            response.sendRedirect(request.getContextPath() + "/user/new-complaint.jsp");
            return;
        }
        
        if (description.length() > 1000) {
            session.setAttribute("error", "Description must not exceed 1000 characters.");
            response.sendRedirect(request.getContextPath() + "/user/new-complaint.jsp");
            return;
        }
        
        logger.info("Creating complaint for user: " + user.getUserId() + ", Category: " + category);
        
        try {
            Complaint complaint = new Complaint();
            complaint.setUserId(user.getUserId());
            complaint.setCategory(category);
            complaint.setDescription(description);
            complaint.setPriority(priority != null ? priority : "MEDIUM"); // Default priority
            
            if (complaintDAO.createComplaint(complaint)) {
                session.setAttribute("success", "Complaint submitted successfully!");
                logger.info("Complaint created successfully for user: " + user.getUserId());
                
                // Redirect to user servlet
                response.sendRedirect(request.getContextPath() + "/user");
            } else {
                session.setAttribute("error", "Failed to submit complaint. Please try again.");
                logger.warning("Complaint creation failed for user: " + user.getUserId());
                response.sendRedirect(request.getContextPath() + "/user/new-complaint.jsp");
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error creating complaint for user: " + user.getUserId(), e);
            session.setAttribute("error", "System error while submitting complaint. Please try again.");
            response.sendRedirect(request.getContextPath() + "/user/new-complaint.jsp");
        }
    }
    
    private void assignComplaint(HttpServletRequest request, HttpServletResponse response, User user) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        
        // Check if user has permission to assign complaints (e.g., officer/admin)
        if (!hasAssignmentPermission(user)) {
            session.setAttribute("error", "You don't have permission to assign complaints.");
            response.sendRedirect(request.getContextPath() + "/user");
            return;
        }
        
        String complaintIdParam = request.getParameter("complaint_id");
        int complaintId;
        
        // Validate complaint ID
        try {
            complaintId = Integer.parseInt(complaintIdParam);
        } catch (NumberFormatException e) {
            session.setAttribute("error", "Invalid complaint ID.");
            response.sendRedirect(request.getContextPath() + "/user");
            return;
        }
        
        logger.info("Assigning complaint " + complaintId + " to officer: " + user.getUserId());
        
        try {
            if (complaintDAO.assignComplaint(complaintId, user.getUserId())) {
                session.setAttribute("success", "Complaint assigned successfully!");
                logger.info("Complaint " + complaintId + " assigned successfully to officer: " + user.getUserId());
            } else {
                session.setAttribute("error", "Failed to assign complaint. It may already be assigned or resolved.");
                logger.warning("Failed to assign complaint " + complaintId + " to officer: " + user.getUserId());
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error assigning complaint " + complaintId, e);
            session.setAttribute("error", "System error while assigning complaint.");
        }
        
        response.sendRedirect(request.getContextPath() + "/user");
    }
    
    private void resolveComplaint(HttpServletRequest request, HttpServletResponse response, User user) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        
        // Check if user has permission to resolve complaints
        if (!hasResolutionPermission(user)) {
            session.setAttribute("error", "You don't have permission to resolve complaints.");
            response.sendRedirect(request.getContextPath() + "/user");
            return;
        }
        
        String complaintIdParam = request.getParameter("complaint_id");
        String remarks = request.getParameter("remarks");
        
        int complaintId;
        
        // Validate complaint ID
        try {
            complaintId = Integer.parseInt(complaintIdParam);
        } catch (NumberFormatException e) {
            session.setAttribute("error", "Invalid complaint ID.");
            response.sendRedirect(request.getContextPath() + "/user");
            return;
        }
        
        // Validate remarks
        if (remarks == null || remarks.trim().isEmpty()) {
            session.setAttribute("error", "Remarks are required when resolving a complaint.");
            response.sendRedirect(request.getContextPath() + "/user");
            return;
        }
        
        remarks = remarks.trim();
        
        if (remarks.length() > 500) {
            session.setAttribute("error", "Remarks must not exceed 500 characters.");
            response.sendRedirect(request.getContextPath() + "/user");
            return;
        }
        
        logger.info("Resolving complaint " + complaintId + " by officer: " + user.getUserId());
        
        try {
            if (complaintDAO.resolveComplaint(complaintId, remarks)) {
                session.setAttribute("success", "Complaint resolved successfully!");
                logger.info("Complaint " + complaintId + " resolved successfully by officer: " + user.getUserId());
            } else {
                session.setAttribute("error", "Failed to resolve complaint. It may not be assigned to you or already resolved.");
                logger.warning("Failed to resolve complaint " + complaintId + " by officer: " + user.getUserId());
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error resolving complaint " + complaintId, e);
            session.setAttribute("error", "System error while resolving complaint.");
        }
        
        response.sendRedirect(request.getContextPath() + "/user");
    }
    
    // Helper methods for validation and authorization
    private boolean isValidCategory(String category) {
        // Define valid categories - you can expand this list
        String[] validCategories = {"ELECTRICAL", "PLUMBING", "CLEANING", "SECURITY", "INFRASTRUCTURE", "OTHER"};
        for (String validCat : validCategories) {
            if (validCat.equalsIgnoreCase(category)) {
                return true;
            }
        }
        return false;
    }
    
    private boolean hasAssignmentPermission(User user) {
        // Only officers and admins can assign complaints
        return user != null && ("OFFICER".equalsIgnoreCase(user.getRole()) || 
                               "ADMIN".equalsIgnoreCase(user.getRole()));
    }
    
    private boolean hasResolutionPermission(User user) {
        // Only officers and admins can resolve complaints
        return user != null && ("OFFICER".equalsIgnoreCase(user.getRole()) || 
                               "ADMIN".equalsIgnoreCase(user.getRole()));
    }
}