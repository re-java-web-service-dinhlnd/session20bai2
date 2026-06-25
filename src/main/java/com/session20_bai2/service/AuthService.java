package com.session20_bai2.service;

import com.session20_bai2.dto.AuthResponse;
import com.session20_bai2.dto.LoginRequest;
import com.session20_bai2.dto.RefreshTokenRequest;
import com.session20_bai2.entity.Account;
import com.session20_bai2.entity.TokenSession;
import com.session20_bai2.repository.AccountRepository;
import com.session20_bai2.repository.TokenSessionRepository;
import com.session20_bai2.security.CustomUserDetailsService;
import com.session20_bai2.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    private final TokenSessionRepository tokenSessionRepository;
    private final AccountRepository accountRepository;

    public AuthService(AuthenticationManager authenticationManager, CustomUserDetailsService userDetailsService,
                       JwtUtil jwtUtil, TokenSessionRepository tokenSessionRepository,
                       AccountRepository accountRepository) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
        this.tokenSessionRepository = tokenSessionRepository;
        this.accountRepository = accountRepository;
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        String accessToken = jwtUtil.generateAccessToken(userDetails);
        String refreshToken = jwtUtil.generateRefreshToken(userDetails);

        Account account = accountRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        TokenSession tokenSession = new TokenSession();
        tokenSession.setRefreshTokenValue(refreshToken);
        tokenSession.setIsRevoked(false);
        tokenSession.setIsExpired(false);
        tokenSession.setAccount(account);
        tokenSessionRepository.save(tokenSession);

        return new AuthResponse(accessToken, refreshToken);
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        TokenSession tokenSession = tokenSessionRepository.findByRefreshTokenValue(request.getRefreshToken())
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if (tokenSession.getIsRevoked() || tokenSession.getIsExpired()) {
            throw new RuntimeException("Refresh token is revoked or expired");
        }

        String username = jwtUtil.extractUsername(request.getRefreshToken());

        if (jwtUtil.isTokenExpired(request.getRefreshToken())) {
            tokenSession.setIsExpired(true);
            tokenSessionRepository.save(tokenSession);
            throw new RuntimeException("Refresh token has expired");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        String newAccessToken = jwtUtil.generateAccessToken(userDetails);

        return new AuthResponse(newAccessToken, request.getRefreshToken());
    }

    public void logout(String username) {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        List<TokenSession> sessions = tokenSessionRepository.findByAccountId(account.getId());

        sessions.stream()
                .filter(session -> !session.getIsRevoked())
                .forEach(session -> {
                    session.setIsRevoked(true);
                    tokenSessionRepository.save(session);
                });
    }
}
