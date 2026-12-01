package com.apisouq.backend.security;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.service.Auth0TokenService;
import com.nimbusds.jwt.SignedJWT;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.text.ParseException;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final Auth0TokenService auth0TokenService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response,
            @NonNull final FilterChain filterChain) throws ServletException, IOException {

        String servletPath = request.getServletPath();
        if (servletPath.contains("/api/auth")
                || ("GET".equals(request.getMethod())
                && (servletPath.equals("/api/v1/projects")
                || servletPath.equals("/api/v1/projects/filters")
                || servletPath.equals("/api/bounties")))) {
            filterChain.doFilter(request, response);
            return;
        }

        final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || (!authHeader.startsWith("Bearer ") && !authHeader.startsWith("bearer "))) {
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7).trim();

        try {
            SignedJWT parsedJwt = SignedJWT.parse(jwt);
            String algorithm = parsedJwt.getHeader().getAlgorithm().getName();

            if ("RS256".equalsIgnoreCase(algorithm)) {
                UserEntity user = auth0TokenService.authenticateAndResolveUser(jwt);
                setAuthenticationIfAbsent(user, request);
            } else if ("HS256".equalsIgnoreCase(algorithm)) {
                String username = this.jwtService.extractUsername(jwt);
                if (username == null) {
                    rejectUnauthorized(response);
                    return;
                }

                final UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
                if (!this.jwtService.isTokenValid(jwt, userDetails)) {
                    rejectUnauthorized(response);
                    return;
                }

                setAuthenticationIfAbsent(userDetails, request);
            } else {
                rejectUnauthorized(response);
                return;
            }
        } catch (ParseException
                 | JwtException
                 | org.springframework.security.oauth2.jwt.JwtException
                 | IllegalArgumentException
                 | UsernameNotFoundException exception) {
            rejectUnauthorized(response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void setAuthenticationIfAbsent(UserDetails principal, HttpServletRequest request) {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    principal,
                    null,
                    principal.getAuthorities()
            );
            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authToken);
        }
    }

    private void rejectUnauthorized(HttpServletResponse response) throws IOException {
        SecurityContextHolder.clearContext();
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired JWT");
    }
}