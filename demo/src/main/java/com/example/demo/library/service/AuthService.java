package com.example.demo.library.service;


import com.example.demo.library.exceptions.BadRequestException;
import com.example.demo.library.model.dto.auth.AuthResponse;
import com.example.demo.library.model.dto.auth.LoginRequest;
import com.example.demo.library.model.dto.auth.RegisterRequest;
import com.example.demo.library.model.entity.User;
import com.example.demo.library.model.enums.Role;
import com.example.demo.library.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.beans.Encoder;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final HttpServletRequest httpServletRequest;
    private final SecurityContextRepository securityContextRepository;
    private final HttpServletResponse httpServletResponse;

    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("username is already in use");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("email is already in use");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setRole(Role.USER);

        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException exc) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "username/email is already in use");
        }

        return new AuthResponse(
                "Registration sucsessful",
                user.getUsername(),
                user.getRole().name()

        );
    }

    public AuthResponse login(LoginRequest request, HttpServletRequest req, HttpServletResponse res) {

        Authentication auth;

        try {
            auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );
        } catch (BadRequestException ex){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }

        httpServletRequest.getSession(true);
        httpServletRequest.changeSessionId();

        SecurityContext context = SecurityContextHolder.createEmptyContext();

        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);

        securityContextRepository.saveContext(context, httpServletRequest, httpServletResponse);

        String role = auth.getAuthorities().iterator().next().getAuthority().replaceFirst("^ROLE_", "");

        return new AuthResponse("login successful", auth.getName(), role);
    }
}
