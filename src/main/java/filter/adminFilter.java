package filter;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import model.User;
import java.util.logging.Logger;
import java.util.logging.Level;

@SuppressWarnings("unused")
@WebFilter("/admin/*") // Filter all admin pages
public class adminFilter implements Filter { // Fixed class name to follow Java conventions
    private static final Logger logger = Logger.getLogger(adminFilter.class.getName());
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, 
                        FilterChain chain) throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);
        
        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        
        logger.fine("AdminFilter processing request: " + requestURI);
        
        // Check if user is authenticated and has admin role
        if (session == null || session.getAttribute("user") == null) {
            logger.warning("Unauthorized access attempt - No session or user not logged in: " + requestURI);
            
            // Store the original URL for redirect after login
            session = httpRequest.getSession(true);
            session.setAttribute("redirectAfterLogin", requestURI);
            
            httpResponse.sendRedirect(contextPath + "/auth/login.jsp");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        
        // Check if user has admin role
        if (user != null && isAdminUser(user)) {
            logger.fine("Admin access granted for user: " + user.getEmail() + " to: " + requestURI);
            chain.doFilter(request, response);
        } else {
            logger.warning("Access denied - User " + user.getEmail() + " with role " + user.getRole() + 
                          " attempted to access admin area: " + requestURI);
            
            // Set error message and redirect to appropriate dashboard
            session.setAttribute("error", "Access Denied: You do not have permission to access the admin area.");
            
            // Redirect based on user role
            if (user != null && "OFFICER".equalsIgnoreCase(user.getRole())) {
                httpResponse.sendRedirect(contextPath + "/officer/dashboard.jsp");
            } else {
                httpResponse.sendRedirect(contextPath + "/user/dashboard.jsp");
            }
        }
    }
    
    /**
     * Check if user has admin privileges
     */
    private boolean isAdminUser(User user) {
        if (user == null || user.getRole() == null) {
            return false;
        }
        
        String role = user.getRole().toUpperCase();
        boolean isAdmin = "ADMIN".equals(role);
        
        logger.fine("Role check for user " + user.getEmail() + ": " + role + " -> Admin: " + isAdmin);
        return isAdmin;
    }
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("AdminFilter initialized successfully");
    }
    
    @Override
    public void destroy() {
        logger.info("AdminFilter destroyed");
    }
}