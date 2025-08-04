package UberBackend.UberProject_AuthService.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import UberBackend.UberProject_AuthService.dto.AuthRequestDto;
import UberBackend.UberProject_AuthService.dto.PassengerDto;
import UberBackend.UberProject_AuthService.dto.PassengerSignupRequestDto;
import UberBackend.UberProject_AuthService.services.AuthService;
import UberBackend.UberProject_AuthService.services.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthControllers {

	 @Value("${cookie.expiry}")
	 private int cookieExpiry;
	 private AuthService authService;
	 private JwtService jwtService;
	 private final AuthenticationManager authenticationManager;
	 public AuthControllers(AuthService authService,AuthenticationManager authenticationManager,
			 JwtService jwtService) {
		 this.authService=authService;
		 this.authenticationManager=authenticationManager;
		 this.jwtService=jwtService;
	 }
	 
	 @PostMapping("/signup/passenger")
	public ResponseEntity<PassengerDto> signUp(@RequestBody PassengerSignupRequestDto passengerSignupRequestDto){
	      System.out.println(passengerSignupRequestDto.getPhoneNumber());
		 PassengerDto response = authService.signupPassenger(passengerSignupRequestDto);
		return new  ResponseEntity<>(response,HttpStatus.CREATED);
	}
	 
	 @PostMapping("/signin/passenger")
		public ResponseEntity<?> signin(@RequestBody AuthRequestDto authRequestDto,
				HttpServletResponse response){
		 System.out.println("Attempting login for: " + authRequestDto.getEmail());

		    Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authRequestDto.getEmail(), authRequestDto.getPassword()));
		    if(authentication.isAuthenticated()) {
		    	String jwtToken = jwtService.createToken(authRequestDto.getEmail());
		    	ResponseCookie cookie = ResponseCookie.from("JwtToken", jwtToken)
		    		    .httpOnly(false)//false: You can access the cookie from JavaScript (document.cookie) — useful for testing and debugging.
		    		    .secure(false) // false: Allows cookie on HTTP, which is what you're using on localhost.
                                        //true: Sends cookie only on HTTPS connections.
		    		    .path("/api")
		    		    .sameSite("Lax") // or "None" if cross-origin AND secure=true
		    		    .maxAge(cookieExpiry)
		    		    .build();
		    	
		    	 response.setHeader(HttpHeaders.SET_COOKIE,cookie.toString());
		    	// Wrap the JWT token in a JSON object
		    	 Map<String, String> body = new HashMap<>();
		    	 body.put("token", jwtToken);
		    	 return new ResponseEntity<>(body, HttpStatus.OK);

		    }
		    else {
			 throw new UsernameNotFoundException("User Not Found");
		    }
		}
	 
	 @GetMapping("/validate")
	 public ResponseEntity<?> handleRequest(HttpServletRequest request) {
	    System.out.println("Inside the validate controller");
		 Cookie[] cookies = request.getCookies();

	     if (cookies != null) {
	         for (Cookie cookie : cookies) {
	        	 System.out.println(cookie.getName()+" "+cookie.getValue());
	             if ("JwtToken".equals(cookie.getName())) {
	                 String jwt = cookie.getValue();
	                 System.out.println("JWT from cookie: " + jwt);
	                 // ✅ Now validate the JWT or pass to service
	             }
	         }
	     }

	     return ResponseEntity.ok("OK");
	 }
}
