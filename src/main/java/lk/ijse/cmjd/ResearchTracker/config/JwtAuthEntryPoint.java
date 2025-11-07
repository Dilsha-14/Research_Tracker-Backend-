package lk.ijse.cmjd.ResearchTracker.config; // Assuming it's in the 'config' package

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Custom Authentication Entry Point.
 * This class is triggered whenever an unauthenticated user tries to access a 
 * secured HTTP resource. It overrides the default Spring Security behavior
 * (which is to redirect to a login page) and instead returns a 401 Unauthorized error.
 */
@Component // Marks this class as a Spring bean, so it can be @Autowired
public class JwtAuthEntryPoint implements AuthenticationEntryPoint {

    // Optional: Add a logger to see errors in your console
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthEntryPoint.class);

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {
        
        // Log the error for debugging purposes
        logger.error("Unauthorized error: {}", authException.getMessage());

        // Send the 401 Unauthorized error response
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Error: Unauthorized");
    }
}