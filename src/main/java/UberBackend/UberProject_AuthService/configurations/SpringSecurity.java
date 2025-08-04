package UberBackend.UberProject_AuthService.configurations;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import UberBackend.UberProject_AuthService.filter.JwtAuthFilter;
import UberBackend.UberProject_AuthService.services.UserDetailsServiceImpl;

@Configuration
@EnableWebSecurity
public class SpringSecurity implements WebMvcConfigurer {

	@Autowired
	private JwtAuthFilter jwtAuthFilter;
	@Bean
	public UserDetailsService  userDetailsService() {
		return new UserDetailsServiceImpl();
	}
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
	    return http
	    		 .csrf(AbstractHttpConfigurer::disable)
	             .cors(Customizer.withDefaults()) // Let Spring use your WebMvcConfigurer CORS config
	            .authorizeHttpRequests(auth -> auth
	                    .requestMatchers("/api/v1/auth/signup/*").permitAll()
	                    .requestMatchers("/api/v1/auth/signin/*").permitAll()
	                    .requestMatchers("/api/v1/auth/validate").authenticated()
	                    .requestMatchers(HttpMethod.OPTIONS).permitAll()
	                    .anyRequest().authenticated()// ⛔ All other requests require authentication
	            )
	            .authenticationProvider(authenticationProvider())
	            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
	            .build();
	}

	 
	  @Bean
	  public AuthenticationProvider authenticationProvider() {
	      DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
	      authenticationProvider.setUserDetailsService(userDetailsService());
	      authenticationProvider.setPasswordEncoder(bCryptPasswordEncoder());
	      return authenticationProvider;
	  }

	  @Override
	    public void addCorsMappings(CorsRegistry registry) {
	        registry.addMapping("/api/**")
	                .allowedOrigins("http://localhost:3000") // Or "http://localhost:3000"
	                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
	                .allowedHeaders("*")
	                .allowCredentials(true); //This allows cookies to be included in cross-origin requests.
	        //Without this, even if the browser has cookies, it will not send them to localhost:1001.
	    }
	  
	  @Bean
	  public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
	      return authenticationConfiguration.getAuthenticationManager();
	  }

     
	@Bean
	public BCryptPasswordEncoder bCryptPasswordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
