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
@WebFilter("/officer/*")
public class OfficeFilter implements Filter {
    private static final Logger logger = Logger.getLogger(OfficeFilter.class.getName());
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, 
                        FilterChain chain) throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);
        
        if (session == null || session.getAttribute("user") == null) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/auth/login.jsp");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        
        // Check if user has officer or admin role
        if (user != null && isOfficerUser(user)) {
            logger.fine("Officer access granted for user: " + user.getEmail());
            chain.doFilter(request, response);
        } else {
            logger.warning("Access denied - User " + user.getEmail() + " attempted to access officer area");
            session.setAttribute("error", "Access Denied: Officer privileges required.");
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/user/dashboard.jsp");
        }
    }
    
    /**
     * Check if user has officer privileges
     */
    private boolean isOfficerUser(User user) {
        if (user == null || user.getRole() == null) {
            return false;
        }
        
        String role = user.getRole().toUpperCase();
        return "OFFICER".equals(role) || "ADMIN".equals(role);
    }
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("OfficerFilter initialized successfully");
    }
    
    @Override
    public void destroy() {
        logger.info("OfficerFilter destroyed");
    }
}