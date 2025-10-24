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
@WebFilter({"/user/*", "/officer/*", "/admin/*", "/dashboard/*"}) // Protect all role-based areas
public class AuthFilter implements Filter {
    private static final Logger logger = Logger.getLogger(AuthFilter.class.getName());
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, 
                        FilterChain chain) throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);
        
        String requestURI = httpRequest.getRequestURI();
        
        // Allow access to public resources
        if (isPublicResource(requestURI)) {
            chain.doFilter(request, response);
            return;
        }
        
        // Check if user is authenticated
        if (session == null || session.getAttribute("user") == null) {
            logger.warning("Unauthenticated access attempt to: " + requestURI);
            
            // Store the original URL for redirect after login
            if (session != null) {
                session.setAttribute("redirectAfterLogin", requestURI);
            }
            
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/auth/login.jsp");
            return;
        }
        
        logger.fine("User authenticated, proceeding to: " + requestURI);
        chain.doFilter(request, response);
    }
    
    /**
     * Check if the requested resource is public
     */
    private boolean isPublicResource(String requestURI) {
        return requestURI.contains("/auth/") ||
               requestURI.contains("/public/") ||
               requestURI.contains("/css/") ||
               requestURI.contains("/js/") ||
               requestURI.contains("/images/") ||
               requestURI.endsWith(".css") ||
               requestURI.endsWith(".js") ||
               requestURI.endsWith(".png") ||
               requestURI.endsWith(".jpg") ||
               requestURI.endsWith("/index.jsp") ||
               requestURI.endsWith("/");
    }
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("AuthenticationFilter initialized successfully");
    }
    
    @Override
    public void destroy() {
        logger.info("AuthenticationFilter destroyed");
    }
}