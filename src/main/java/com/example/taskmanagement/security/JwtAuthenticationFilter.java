package com.example.taskmanagement.security;

import com.example.taskmanagement.utility.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.entity.Role;
import com.example.taskmanagement.entity.Permission;
import java.util.HashSet;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Override
    protected void doFilterInternal(
            @org.springframework.lang.NonNull HttpServletRequest request,
            @org.springframework.lang.NonNull HttpServletResponse response,
            @org.springframework.lang.NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        String jwt = parseJwt(request);
        if (jwt != null && jwtUtil.validateToken(jwt)) {
            String userId = jwtUtil.getUserIdFromToken(jwt);
            String username = jwtUtil.getSubject(jwt);
            // Fetch user from DB and collect all roles and permissions as authorities
            User user = userRepository.findById(java.util.UUID.fromString(userId)).orElse(null);
            java.util.Set<GrantedAuthority> authorities = new HashSet<>();
            if (user != null) {
                for (Role role : user.getRoles()) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName()));
                    if (role.getPermissions() != null) {
                        for (Permission perm : role.getPermissions()) {
                            authorities.add(new SimpleGrantedAuthority(perm.getName()));
                        }
                    }
                }
                // If user has direct permissions, add here (if supported)
                // for (Permission perm : user.getPermissions()) { ... }
            }
            UserPrincipal principal = new UserPrincipal(userId, username, authorities);
            UsernamePasswordAuthenticationToken authentication = 
                    new UsernamePasswordAuthenticationToken(principal, null, authorities);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
        filterChain.doFilter(request, response);
    }

    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");
        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7);
        }
        return null;
    }
}
