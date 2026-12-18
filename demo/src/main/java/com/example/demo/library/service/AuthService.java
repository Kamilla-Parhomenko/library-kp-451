package com.example.demo.library.service;


import com.example.demo.library.exceptions.BadRequestException;
import com.example.demo.library.model.dto.auth.*;
import com.example.demo.library.model.entity.RefreshToken;
import com.example.demo.library.model.entity.User;
import com.example.demo.library.model.enums.Role;
import com.example.demo.library.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityContextRepository securityContextRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username Already Exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email Already Exists");
        }

        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);

        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username or email already exists",
                    ex
            );
        }

        return new AuthResponse(
                "Registration is done!",
                user.getUsername(),
                user.getRole().name()
        );
    }



    @Transactional
    public LoginResponse login(
            LoginRequest request
    ) {

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }

        String token = jwtService.generateToken(
                user.getUsername(),
                user.getRole().name()
        );

        String refreshToken = refreshTokenService.createRefreshToken(user);
        return new LoginResponse(token, "Bearer", refreshToken);
    }

    @Transactional
    public LoginResponse refresh(RefreshTokenRequest request){
        User user = refreshTokenService.validateRefreshToken(request.refreshtoken());

        String newAccessToken = jwtService.generateToken(user.getUsername(), user.getRole().name());

        return new LoginResponse(newAccessToken, "Bearer", request.refreshtoken());
    }

    public void logout(RefreshTokenRequest request){
        refreshTokenService.deleteRefreshToken(request.refreshtoken());
    }
}
