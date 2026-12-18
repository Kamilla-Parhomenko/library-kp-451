package com.example.demo.library.service;

import com.example.demo.library.model.entity.RefreshToken;
import com.example.demo.library.model.entity.User;
import com.example.demo.library.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh-expiration}")
    private long refreshExp;

    private final SecureRandom random = new SecureRandom();

    private String generateRandomToken() {
        byte[] bytes = new byte[32];

        random.nextBytes(bytes);

        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }


    private String hashToken(String token){
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }


    @Transactional
    public String createRefreshToken(User user){
        String rawToken = generateRandomToken();
        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setUser(user);
        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setExpDate(Instant.now().plusMillis(refreshExp));
        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }


    @Transactional
    public User validateRefreshToken(String rawToken){
        RefreshToken refreshtoken = refreshTokenRepository.findByTokenHash(hashToken(rawToken))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid refresh token"));

        if (!refreshtoken.getExpDate().isAfter(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "refresh token expired");
        }

        return refreshtoken.getUser();
    }


    @Transactional
    public void deleteRefreshToken(String rawToken){
        refreshTokenRepository.deleteByTokenHash(hashToken(rawToken));
    }
}
