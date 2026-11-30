package guesthouse.oauth2.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AppleLoginRequest(
        @NotBlank String identityToken,
        @NotBlank String authorizationCode,
        @NotBlank String rawNonce,
        String givenName,
        String familyName
) {
}
