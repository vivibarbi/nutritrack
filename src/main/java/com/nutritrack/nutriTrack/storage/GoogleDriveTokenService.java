package com.nutritrack.nutriTrack.storage;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.stereotype.Service;

@Service
public class GoogleDriveTokenService {

    private final OAuth2AuthorizedClientService authorizedClientService;

    public GoogleDriveTokenService(
            OAuth2AuthorizedClientService authorizedClientService) {
        this.authorizedClientService = authorizedClientService;
    }

    public String getAccessToken() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        OAuth2AuthorizedClient client =
                authorizedClientService.loadAuthorizedClient(
                        "google",
                        authentication.getName()
                );

        if (client == null || client.getAccessToken() == null) {
            throw new IllegalStateException(
                    "No se encontró el token de acceso de Google"
            );
        }

        return client.getAccessToken().getTokenValue();
    }
}
