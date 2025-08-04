package UberBackend.UberProject_AuthService.filter;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import UberBackend.UberProject_AuthService.services.JwtService;
import UberBackend.UberProject_AuthService.services.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter{

	@Autowired
	 private UserDetailsServiceImpl userDetailsService;
	 private final JwtService jwtService;
	
	 
	 
	public JwtAuthFilter(JwtService jwtService) {
		this.jwtService=jwtService;
	}
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		

	    // Skip filter for signin/signup and OPTIONS requests
//	    String path = request.getServletPath();
//	    if (path.startsWith("/api/v1/auth/signin") || 
//	        path.startsWith("/api/v1/auth/signup") ||
//	         "OPTIONS".equalsIgnoreCase(request.getMethod())) {
//	        filterChain.doFilter(request, response);
//	        return;
//	    }
	    
	 // Extract token from cookie
		String token=null;
		if(request.getCookies()!=null) {
			for(Cookie cookie:request.getCookies()) {
				if(cookie.getName().equals("JwtToken")) {
					token = cookie.getValue();
					break;
				}
			}
		}
		 // Reject if no token
		if(token==null) {
	//user has not provided any jwt token hence request should not go forward
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			return;
		}
		
		System.out.println("incoming token " +token);
		 // Validate token
		try {
			
	   String email = jwtService.extractEmail(token);
	   System.out.println("incoming token " +email);
	   
	    if(email!=null) {
		UserDetails userDetails = userDetailsService.loadUserByUsername(email);
		if(jwtService.validateToken(token, userDetails.getUsername())) {
			 // ✅ Create a fully authenticated token 
         UsernamePasswordAuthenticationToken  usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
         usernamePasswordAuthenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
         SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
         System.out.println("Security context set for: " + 
        		    SecurityContextHolder.getContext().getAuthentication().getName());
		}
		
	   }
		}catch (Exception e) {
	        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT token");
	        return;
	    }
		System.out.println("forwarding request");
		filterChain.doFilter(request, response);
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
	    String path = request.getServletPath();
	    return path.startsWith("/api/v1/auth/signin") || 
	           path.startsWith("/api/v1/auth/signup") ||
	           "OPTIONS".equalsIgnoreCase(request.getMethod());
	}
}
