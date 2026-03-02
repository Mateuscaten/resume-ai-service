package com.resumeaiservice.auth;

import com.resumeaiservice.auth.dto.LoginRequest;
import com.resumeaiservice.auth.dto.LoginResponse;
import com.resumeaiservice.common.BadRequestException;
import com.resumeaiservice.domain.AppUser;
import com.resumeaiservice.repository.AppUserRepository;
import com.resumeaiservice.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;

@Service
public class AuthService {

    private static final String INVALID_CREDENTIALS_MESSAGE = "Credenciais inválidas.";

    private final JwtService jwtService;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            JwtService jwtService,
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.jwtService = jwtService;
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse login(LoginRequest request) {
        String normalizedUsername = normalizeUsername(request.username());

        AppUser user = appUserRepository.findByUsernameIgnoreCase(normalizedUsername)
                .orElseThrow(() -> new BadRequestException(INVALID_CREDENTIALS_MESSAGE));

        if (!user.isActive() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadRequestException(INVALID_CREDENTIALS_MESSAGE);
        }

        String token = jwtService.generateToken(user.getUsername(), List.of(user.getRole().name()));
        return new LoginResponse(token, "Bearer", jwtService.getExpirationSeconds());
    }

    private String normalizeUsername(String username) {
        if (!StringUtils.hasText(username)) {
            return username;
        }
        return username.trim().toLowerCase(Locale.ROOT);
    }
}
