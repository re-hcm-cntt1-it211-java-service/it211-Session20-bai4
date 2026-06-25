package com.example.bt4.security;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.bt4.repository.StudentTokenRepository;
import com.example.bt4.service.StudentDetailsService;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final StudentDetailsService studentDetailsService;
    private final StudentTokenRepository studentTokenRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        String jwt = header.substring(7);
        try {
            String username = jwtService.extractUsername(jwt);
            Long sessionId = jwtService.extractSessionId(jwt);
            UserDetails userDetails = studentDetailsService.loadUserByUsername(username);
            boolean sessionValid = studentTokenRepository.findById(sessionId)
                    .filter(token -> !token.isRevoked() && !token.isExpired())
                    .isPresent();
            if (jwtService.isTokenValid(jwt, userDetails) && sessionValid) {
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } else {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"message\":\"Phiên đăng nhập đã bị thu hồi hoặc token đã hết hạn\"}");
                return;
            }
        } catch (Exception ex) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"message\":\"Token không hợp lệ\"}");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
