package guesthouse.oauth2.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Apple 요청에 전달할 값을 묶는다.
 */
public record AppleLoginRequest(
        @io.swagger.v3.oas.annotations.media.Schema(description = "Apple 네이티브 인증의 ID token. Apple 서명·issuer·audience·nonce 검증 대상", example = "실제_Apple_ID_TOKEN으로_교체")
        @NotBlank String identityToken,
        @io.swagger.v3.oas.annotations.media.Schema(description = "Apple의 일회용 authorization code. 이미 사용한 코드는 재사용 불가", example = "실제_일회용_AUTHORIZATION_CODE로_교체")
        @NotBlank String authorizationCode,
        @io.swagger.v3.oas.annotations.media.Schema(description = "iOS에 SHA-256으로 전달하기 전 원본 nonce. 로그인 시마다 새로 생성", example = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef")
        @NotBlank String rawNonce,
        String givenName,
        String familyName
) {
}
