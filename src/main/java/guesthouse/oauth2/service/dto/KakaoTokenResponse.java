package guesthouse.oauth2.service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 카카오 응답으로 내려줄 값을 묶는다.
 */
public record KakaoTokenResponse(
        @JsonProperty("token_type")
        String tokenType,
        @JsonProperty("access_token")
        String accessToken,
        @JsonProperty("expires_in")
        Integer expiresIn,
        @JsonProperty("refresh_token")
        String refreshToken,
        @JsonProperty("refresh_token_expires_in")
        Integer refreshTokenExpiresIn
) {
}
