package com.example.user.Configuration;

import com.example.user.Service.JWTService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JWTService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader=request.getHeader("Authorization");
        System.out.println("user "+authHeader);
        if(authHeader!=null && authHeader.startsWith("Bearer ")){
           try {
               Claims claims=jwtService.validateAndParse(authHeader.substring("Bearer ".length()));
               String userEmail=claims.getSubject();
               List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_"+ claims.get("role", String.class)));
               Authentication authentication = new UsernamePasswordAuthenticationToken(userEmail, null, authorities);
               SecurityContextHolder.getContext().setAuthentication(authentication);
           }catch(JwtException e){
               SecurityContextHolder.clearContext();
           }
        }
        filterChain.doFilter(request,response);

    }
}
