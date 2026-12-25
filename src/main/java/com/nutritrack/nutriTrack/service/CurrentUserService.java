package com.nutritrack.nutriTrack.service;

import com.nutritrack.nutriTrack.auth.AuthenticatedUser;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    public AuthenticatedUser getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                !(authentication.getPrincipal() instanceof OAuth2User oauth2User)) {

            throw new IllegalStateException("Usuario no autenticado");
        }

        String googleId = oauth2User.getAttribute("sub");

        if (googleId == null || googleId.isBlank()) {
            throw new IllegalStateException("No se encontró el identificador de Google");
        }

        return new AuthenticatedUser(
                googleId,
                oauth2User.getAttribute("name"),
                oauth2User.getAttribute("email"),
                oauth2User.getAttribute("picture")
        );
    }
}