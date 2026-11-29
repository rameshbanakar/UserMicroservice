package com.example.user.Service;

import com.example.user.Model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;


@Service
public class JWTService {
    private final String jwtSecret;
    private final int expirySeconds;
    private final SecretKey key;
    JWTService(@Value("${jwt.secret}") String jwtSecret, @Value("${jwt-expiry-seconds}") int expirySeconds){

        this.jwtSecret = jwtSecret;
        this.expirySeconds = expirySeconds;
        this.key=Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }


    public String generateToken(User user){
        Date now=new Date();

        return Jwts.builder()
                .subject(user.getEmail())
                .issuer("Authorization").issuedAt(now)
                .claim("role", user.getRole().name())
                .expiration(new Date(now.getTime() + (expirySeconds * 1000L))).signWith(key)
                .compact();

    }

    public Claims validateAndParse(String token){
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();

    }
}
