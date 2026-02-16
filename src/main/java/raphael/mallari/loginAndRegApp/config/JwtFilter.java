package raphael.mallari.loginAndRegApp.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import raphael.mallari.loginAndRegApp.service.CustomUserDetailService;
import raphael.mallari.loginAndRegApp.service.JwtService;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private CustomUserDetailService customUserDetailService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String path = request.getServletPath();
        if (path.equals("/login") || path.equals("/register")) {
            filterChain.doFilter(request, response);
            return; // Skip JWT processing for these endpoints
        }

        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;

        //Validate Token
        if (authHeader != null && authHeader.startsWith("Bearer ")){
            token = authHeader.substring(7); // Remove "Bearer " prefix
            username = jwtService.extractUsername(token); // Extract subject/username from JWT
        }

        //Check if user is already authenticated else Generate Authenntication Object
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null){ //If it’s null, it means this request hasn’t been authenticated yet, so we need to validate the JWT

            //get userDetails from database
            UserDetails userDetails = customUserDetailService.loadUserByUsername(username); //load the user from the database.


            /**
             Calls JwtService.validateToken(), which checks:
             - The username in the token matches the one in the database.
             - The token has not expired.
             Only if both are true, we trust the JWT.
             */
            if (jwtService.validateToken(token, userDetails.getUsername())){

                /**
                 * Creates a Spring Security authentication object using the UserDetails.
                 * null is used for credentials because we already trust the JWT.
                 * Adds request details (IP, session info).
                 * Stores it in the SecurityContext, so the rest of the application now knows:
                    - This request is authenticated.
                    - Who the user is.

                 * What roles/authorities they have.
                 */

                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }

        }

        // This is critical: it passes the request to the next filter or eventually to your controller.
        // Without this line, the request would stop at your filter.
        filterChain.doFilter(request, response);
    }
}
