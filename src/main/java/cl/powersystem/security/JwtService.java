package cl.powersystem.security;
import io.jsonwebtoken.Jwts; import io.jsonwebtoken.security.Keys; import javax.crypto.SecretKey; import org.springframework.beans.factory.annotation.Value; import org.springframework.stereotype.Service; import java.nio.charset.StandardCharsets; import java.util.Date;
@Service public class JwtService {
 private final SecretKey key; private final long expiration;
 public JwtService(@Value("${app.jwt-secret}") String secret,@Value("${app.jwt-expiration-ms}") long expiration){key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));this.expiration=expiration;}
 public String create(Long id,String username,String role){return issue(id,username,role,"access",expiration);}
 public String createRefresh(Long id,String username,String role){return issue(id,username,role,"refresh",7L*24*60*60*1000);}
 private String issue(Long id,String username,String role,String type,long ttl){long now=System.currentTimeMillis();return Jwts.builder().id(java.util.UUID.randomUUID().toString()).subject(username).claim("uid",id).claim("role",role).claim("type",type).issuedAt(new Date(now)).expiration(new Date(now+ttl)).signWith(key).compact();}
 public io.jsonwebtoken.Claims parse(String token){return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();}
 public io.jsonwebtoken.Claims parseAccess(String token){var c=parse(token);if(!"access".equals(c.get("type",String.class)))throw new IllegalArgumentException("Access token required");return c;}
 public io.jsonwebtoken.Claims parseRefresh(String token){var c=parse(token);if(!"refresh".equals(c.get("type",String.class)))throw new IllegalArgumentException("Refresh token required");return c;}
}
