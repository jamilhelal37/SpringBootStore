package com.codewithmosh.store.Services;
import com.codewithmosh.store.Config.JwtConfig;
import com.codewithmosh.store.entities.Role;
import com.codewithmosh.store.entities.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Date;
@AllArgsConstructor
@Service
public class JwtService {
 private JwtConfig jwtConfig;
    public Jwt generateAcssesToken(User user) {

        return generateToken(user, jwtConfig.getAccessTokenExpiration());

    }
    public Jwt generateRefreshToken(User user) {
        return generateToken(user,jwtConfig.getRefreshTokenExpiration());

    }

    private Jwt generateToken(User user, int tokenExpiration) {
     var clamis =   Jwts.claims()
                .setSubject(user.getId().toString())
                .add("email", user.getEmail())
                .add("name", user.getName())
                .add("role", user.getRole())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000 * tokenExpiration))
                .build();


        return new Jwt(clamis, jwtConfig.getSecretKey());
    }
    private Claims getClaims(String token) {
        return  Jwts.parser()
                .verifyWith(jwtConfig.getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getPayload();

    }

    public Jwt parseToken(String token){
        try {
            var claims = getClaims(token);
            return new Jwt(claims, jwtConfig.getSecretKey());
        }
        catch (JwtException e){
            return null;
        }
    }
    }

