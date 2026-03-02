package com.resumeaiservice.service;

import com.resumeaiservice.auth.AuthService;
import com.resumeaiservice.auth.dto.LoginRequest;
import com.resumeaiservice.auth.dto.LoginResponse;
import com.resumeaiservice.common.BadRequestException;
import com.resumeaiservice.domain.UserRole;
import com.resumeaiservice.support.IntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthServiceTest extends IntegrationTestBase {

    @Autowired
    private AuthService authService;

    @Test
    void shouldLoginWithValidCredentials() {
        createUser("mateus", "teste122603@", UserRole.ADMIN);

        LoginResponse response = authService.login(new LoginRequest("Mateus", "teste122603@"));

        assertEquals("Bearer", response.tokenType());
    }

    @Test
    void shouldRejectInvalidCredentials() {
        createUser("mateus", "teste122603@", UserRole.ADMIN);

        assertThrows(BadRequestException.class, () -> authService.login(new LoginRequest("mateus", "errada")));
    }
}
