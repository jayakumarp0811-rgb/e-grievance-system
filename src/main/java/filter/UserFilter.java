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
@WebFilter("/user/*")
public class UserFilter implements Filter {
    private static final Logger logger = Logger.getLogger(UserFilter.class.getName());
    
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
        
        // Allow all authenticated users to access user area
        if (user != null) {
            logger.fine("User access granted for: " + user.getEmail());
            chain.doFilter(request, response);
        } else {
            logger.warning("Unexpected error - User object is null in session");
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/auth/login.jsp");
        }
    }
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("UserFilter initialized successfully");
    }
    
    @Override
    public void destroy() {
        logger.info("UserFilter destroyed");
    }
}