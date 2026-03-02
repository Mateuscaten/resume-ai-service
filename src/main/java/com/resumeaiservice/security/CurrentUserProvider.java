package com.resumeaiservice.security;

import com.resumeaiservice.common.ResourceNotFoundException;
import com.resumeaiservice.domain.AppUser;
import com.resumeaiservice.repository.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserProvider {

    private static final String AUTHENTICATED_USER_NOT_FOUND_MESSAGE = "Usuário autenticado não encontrado.";

    private final AppUserRepository appUserRepository;

    public CurrentUserProvider(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    public AppUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new ResourceNotFoundException(AUTHENTICATED_USER_NOT_FOUND_MESSAGE);
        }

        return appUserRepository.findByUsernameIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(AUTHENTICATED_USER_NOT_FOUND_MESSAGE));
    }
}
