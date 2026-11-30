package guesthouse.oauth2.service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Apple 응답으로 내려줄 값을 묶는다.
 */
public record AppleTokenResponse(
        @JsonProperty("access_token") String accessToken,
        @JsonProperty("expires_in") Long expiresIn,
        @JsonProperty("id_token") String idToken,
        @JsonProperty("refresh_token") String refreshToken,
        @JsonProperty("token_type") String tokenType
) {
}
