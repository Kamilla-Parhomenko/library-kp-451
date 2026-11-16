package com.example.demo.library.service;


import com.example.demo.library.model.dto.auth.RegisterRequest;
import com.example.demo.library.model.entity.User;
import com.example.demo.library.model.enums.Role;
import com.example.demo.library.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public void register(PasswordEncoder passwordEncoder, RegisterRequest request) {
        String hashPass = passwordEncoder.encode(request.getPassword());

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(hashPass);
        user.setEmail(request.getEmail());
        user.setRole(Role.USER);

        userRepository.save(user);
    }
}
