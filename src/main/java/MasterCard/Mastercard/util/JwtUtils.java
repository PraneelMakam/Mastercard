package MasterCard.Mastercard.util;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class JwtUtils {
    
    public String getUsername(Jwt jwt) {
        return jwt.getClaimAsString("preferred_username");
    }
    
    public String getEmail(Jwt jwt) {
        return jwt.getClaimAsString("email");
    }
    
    @SuppressWarnings("unchecked")
    public List<String> getRoles(Jwt jwt) {
        Object roles = jwt.getClaim("roles");
        if (roles instanceof List) {
            return (List<String>) roles;
        }
        return List.of();
    }
    
    public String getSubject(Jwt jwt) {
        return jwt.getSubject();
    }
}

