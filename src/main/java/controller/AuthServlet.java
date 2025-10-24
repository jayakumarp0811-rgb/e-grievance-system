package controller;

import dao.UserDAO;
import model.User;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.util.logging.Logger;
import java.util.logging.Level;

@SuppressWarnings("serial")
@WebServlet("/auth") // Added WebServlet annotation for URL mapping
public class AuthServlet extends HttpServlet {
    private static final Logger logger = Logger.getLogger(AuthServlet.class.getName());
    private UserDAO userDAO;
    
    @Override
    public void init() throws ServletException {
        try {
            userDAO = new UserDAO();
            logger.info("AuthServlet initialized successfully");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to initialize AuthServlet", e);
            throw new ServletException("Failed to initialize AuthServlet", e);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        
        try {
            if ("login".equals(action)) {
                login(request, response);
            } else if ("register".equals(action)) {
                register(request, response);
            } else if ("logout".equals(action)) {
                logout(request, response);
            } else {
                // Handle unknown action
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unknown action: " + action);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error processing action: " + action, e);
            request.setAttribute("error", "An unexpected error occurred. Please try again.");
            request.getRequestDispatcher("/error.jsp").forward(request, response);
        }
    }
    
    // Added doGet method to handle logout via GET requests
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("logout".equals(action)) {
            logout(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "GET method not supported for this action");
        }
    }
    
    private void login(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String remember = request.getParameter("remember");
        
        // Input validation
        if (email == null || email.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            
            request.setAttribute("error", "Email and password are required!");
            request.getRequestDispatcher("/auth/login.jsp").forward(request, response);
            return;
        }
        
        email = email.trim();
        password = password.trim();
        
        try {
            User user = userDAO.authenticate(email, password);
            
            if (user != null) {
                HttpSession session = request.getSession();
                session.setAttribute("user", user);
                session.setAttribute("username", user.getName());
                session.setAttribute("userRole", user.getRole()); // Store role in session
                
                // Set secure cookie if remember me is checked
                if ("on".equals(remember)) {
                    Cookie userCookie = new Cookie("userEmail", email);
                    userCookie.setMaxAge(30 * 24 * 60 * 60); // 30 days
                    userCookie.setHttpOnly(true); // Prevent XSS
                    userCookie.setSecure(request.isSecure()); // HTTPS only in production
                    userCookie.setPath(request.getContextPath() + "/");
                    response.addCookie(userCookie);
                }
                
                logger.info("User logged in successfully: " + email);
                
                // Redirect based on role with safer approach
                String redirectPath;
                if ("OFFICER".equalsIgnoreCase(user.getRole())) {
                    redirectPath = request.getContextPath() + "/admin/dashboard.jsp";
                } else {
                    redirectPath = request.getContextPath() + "/user/dashboard.jsp";
                }
                response.sendRedirect(redirectPath);
                
            } else {
                logger.warning("Failed login attempt for email: " + email);
                request.setAttribute("error", "Invalid email or password");
                request.getRequestDispatcher("/auth/login.jsp").forward(request, response);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Login error for email: " + email, e);
            request.setAttribute("error", "System error during login. Please try again.");
            request.getRequestDispatcher("/auth/login.jsp").forward(request, response);
        }
    }
    
    private void register(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String role = request.getParameter("role");
        
        // Enhanced input validation
        if (name == null || name.trim().isEmpty() || 
            email == null || email.trim().isEmpty() || 
            password == null || password.trim().isEmpty() ||
            role == null || role.trim().isEmpty()) {
            
            request.setAttribute("error", "All fields are required!");
            request.getRequestDispatcher("/auth/register.jsp").forward(request, response);
            return;
        }
        
        // Trim all inputs
        name = name.trim();
        email = email.trim().toLowerCase(); // Normalize email
        password = password.trim();
        role = role.trim().toUpperCase();
        
        // Email format validation
        if (!isValidEmail(email)) {
            request.setAttribute("error", "Please enter a valid email address.");
            request.getRequestDispatcher("/auth/register.jsp").forward(request, response);
            return;
        }
        
        // Password strength validation
        if (password.length() < 6) {
            request.setAttribute("error", "Password must be at least 6 characters long.");
            request.getRequestDispatcher("/auth/register.jsp").forward(request, response);
            return;
        }
        
        // Role validation
        if (!isValidRole(role)) {
            request.setAttribute("error", "Invalid role selected.");
            request.getRequestDispatcher("/auth/register.jsp").forward(request, response);
            return;
        }
        
        try {
            // Check if email already exists
            if (userDAO.checkEmailExists(email)) {
                request.setAttribute("error", "Email already registered. Please use a different email.");
                request.getRequestDispatcher("/auth/register.jsp").forward(request, response);
                return;
            }
            
            User user = new User();
            user.setName(name);
            user.setEmail(email);
            user.setPassword(password); // Consider hashing in DAO
            user.setRole(role);
            
            if (userDAO.register(user)) {
                logger.info("User registered successfully: " + email);
                request.setAttribute("success", "Registration successful! Please login.");
                request.getRequestDispatcher("/auth/login.jsp").forward(request, response);
            } else {
                request.setAttribute("error", "Registration failed. Please try again.");
                request.getRequestDispatcher("/auth/register.jsp").forward(request, response);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Registration error for email: " + email, e);
            request.setAttribute("error", "System error during registration. Please try again.");
            request.getRequestDispatcher("/auth/register.jsp").forward(request, response);
        }
    }
    
    private void logout(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        
        HttpSession session = request.getSession(false);
        if (session != null) {
            String username = (String) session.getAttribute("username");
            session.invalidate();
            logger.info("User logged out: " + username);
        }
        
        // Clear cookies more securely
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("userEmail".equals(cookie.getName())) {
                    cookie.setMaxAge(0);
                    cookie.setPath(request.getContextPath() + "/");
                    response.addCookie(cookie);
                }
            }
        }
        
        response.sendRedirect(request.getContextPath() + "/index.jsp");
    }
    
    // Helper methods for validation
    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email != null && email.matches(emailRegex);
    }
    
    private boolean isValidRole(String role) {
        return "OFFICER".equalsIgnoreCase(role) || "USER".equalsIgnoreCase(role) 
            || "ADMIN".equalsIgnoreCase(role); // Add other valid roles as needed
    }
}