package UberBackend.UberProject_AuthService.services;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;


@Service
public class JwtService {

	@Value("${jwt.expiry}")
	private int expiry;
	
	@Value("${jwt.secret}")
	private String SECRET;
	
	//this method create a brand new token for us based on payload
	 public String createToken(Map<String,Object> payload,String email) {
		Date now = new Date();
		Date expiryDate = new Date(now.getTime() + expiry*1000L);
		return Jwts.builder()
				.setClaims(payload)  // add your custom data
				.setIssuedAt(new Date(System.currentTimeMillis())) // token issue time
				.setExpiration(expiryDate)   // token expiry time
				.setSubject(email)  // who this token is for
				.signWith(getSiginKey())     // sign it with your secret key
				.compact();         // turn it into a String
	}
	
	 //in a case you dont want other properties other than email
	 public String createToken(String email) {
	    return createToken(new HashMap<>(),email);
	 }
	 
	 public Claims extractAllPayloads(String token) {
	    SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
	   return Jwts
	        .parserBuilder()
	        .setSigningKey(getSiginKey())
	        .build()
	        .parseClaimsJws(token)
	        .getBody();
	   
	}
	
//	 public Key getSiginKey() {
//		return Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
//	}
	 public Key getSiginKey() {
		    byte[] keyBytes = Decoders.BASE64.decode(SECRET);
		    return Keys.hmacShaKeyFor(keyBytes);
		}

	 public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
	       final Claims claims = extractAllPayloads(token);
	        return claimsResolver.apply(claims);
	}
	
	public Date extractExpiration(String token) {
		return extractClaim(token, Claims::getExpiration);
	}
	
	public String extractEmail(String token) {
		return extractClaim(token, Claims::getSubject);
	}
	//this method check if the token expiry was before the current time stamp or not
	//true if token is expired else false
	public Boolean isTokenExpired(String token) {
		return extractExpiration(token).before(new Date());
	}
	
	public Boolean validateToken(String token,String email) {
	    String userEmailFetchedFromToken = extractEmail(token);
	    return (userEmailFetchedFromToken.equals(email))&&!isTokenExpired(token);
	}
	
	public Object extractPayload(String token,String payloadKey) {
		    Claims claim = extractAllPayloads(token);
		   
		    return (Object)claim.get(payloadKey);
	}
//	@Override
//	public void run(String... args) throws Exception {
//		Map<String,Object> mp = new HashMap<>();
//		mp.put("email", "ab@gmail.com");
//		mp.put("phoneNumber", "9999999999");
//		 String result = createToken(mp,"Adarsh");
//		 System.out.println("Generated token is :- "+result);
//		 System.out.println(extractPayload(result,"email").toString());
//		
//	}
	
	
}
