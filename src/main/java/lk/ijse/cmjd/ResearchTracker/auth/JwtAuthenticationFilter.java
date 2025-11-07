package lk.ijse.cmjd.ResearchTracker.auth;

import lk.ijse.cmjd.ResearchTracker.user.User;
import lk.ijse.cmjd.ResearchTracker.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Custom JWT filter that intercepts every request once.
 * It validates the JWT token from the Authorization header and sets the
 * user authentication in Spring's SecurityContext.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private UserRepository userRepository; // Used to load user details

    /**
     * The main filter logic.
     */
    @Override
    protected void doFilterInternal(
            @SuppressWarnings("null") HttpServletRequest request,
            @SuppressWarnings("null") HttpServletResponse response,
            @SuppressWarnings("null") FilterChain filterChain)
            throws ServletException, IOException {

        try {
            // 1. Get the JWT token from the request header
            String jwt = getJwtFromRequest(request);

            // 2. Validate the token
            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                
                // 3. Get the user ID from the token
                String userId = tokenProvider.getUserIdFromJWT(jwt);

                // 4. Load the user from the database
                // We use orElse(null) to handle the Optional
                @SuppressWarnings("null")
                User user = userRepository.findById(userId).orElse(null);

                // 5. If user exists, create an authentication token and set it in the SecurityContext
                if (user != null) {
                    // Create UserPrincipal (your class that implements UserDetails)
                    UserPrincipal principal = new UserPrincipal(user);

                    // Create the authentication token
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            principal, 
                            null, 
                            principal.getAuthorities()
                    );
                    
                    // Set additional details
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // 6. Set the authentication in the SecurityContext
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (Exception ex) {
            // Log the error
            logger.error("Could not set user authentication in security context", ex);
        }

        // 7. Continue the filter chain
        filterChain.doFilter(request, response);
    }

    /**
     * Helper method to extract the JWT from the "Authorization: Bearer <token>" header.
     *
     * @param request The incoming HTTP request
     * @return The JWT string or null if not found
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        // Get the Authorization header
        String bearerToken = request.getHeader("Authorization");

        // Check if the header is present and starts with "Bearer "
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            // Return the token part (substring after "Bearer ")
            return bearerToken.substring(7);
        }

        // No valid token found
        return null;
    }
}