package guesthouse.oauth2.controller;

import guesthouse.oauth2.domain.vo.Provider;
import guesthouse.oauth2.dto.request.AppleLoginRequest;
import guesthouse.oauth2.dto.response.GoogleLoginUriResponse;
import guesthouse.oauth2.dto.response.KaKaoLoginUriResponse;
import guesthouse.oauth2.dto.response.OauthLoginResponse;
import guesthouse.oauth2.exception.AuthErrorCode;
import guesthouse.oauth2.exception.AuthenticationException;
import guesthouse.oauth2.service.AppleOAuth2Service;
import guesthouse.oauth2.service.AuthService;
import guesthouse.oauth2.service.GoogleOAuth2Service;
import guesthouse.oauth2.service.KaKaoOAuth2Service;
import guesthouse.oauth2.service.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Google·카카오의 브라우저 인증과 Apple 네이티브 인증을 받는다. 브라우저 인증은 앱으로 리다이렉트하고 Apple 인증은 JWT를 JSON으로 반환한다.
 */
@RestController
@RequiredArgsConstructor
public class Oauth2Controller {

    private final AuthService authService;
    private final KaKaoOAuth2Service kaKaoOAuth2Service;
    private final GoogleOAuth2Service googleOAuth2Service;
    private final AppleOAuth2Service appleOAuth2Service;

    @Value("${oauth2.base-redirect-uri}")
    private String redirectBaseUri;

    @GetMapping("/api/v1/oauth/kakao/login")
    @io.swagger.v3.oas.annotations.Operation(summary = "카카오 인증 주소 조회")
    public ResponseEntity<KaKaoLoginUriResponse> getKakaoLoginUri() {
        String loginUri = kaKaoOAuth2Service.getLoginUri();
        return ResponseEntity.ok(new KaKaoLoginUriResponse(loginUri));
    }

    @GetMapping("/api/v1/oauth/kakao/callback")
    @io.swagger.v3.oas.annotations.Operation(summary = "카카오 인증 콜백", description = "카카오의 일회용 code를 교환한 뒤 앱 딥링크로 302 이동합니다. code를 재사용하지 마세요.")
    public ResponseEntity<Void> login(@RequestParam("code") String code) {
        KakaoTokenResponse kakaoResponse = kaKaoOAuth2Service.getToken(code);
        KaKaoUserInfoResponse userInfo = kaKaoOAuth2Service.getUserInfo(kakaoResponse.accessToken());
        LoginInfo loginInfo = authService.loginWithProvider(String.valueOf(userInfo.id()), Provider.KAKAO);
        String redirectUri = redirectBaseUri + loginInfo.accessToken() + "&userId=" + loginInfo.userId();
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, redirectUri)
                .build();
    }

    @GetMapping("/api/v1/oauth/google/login")
    @io.swagger.v3.oas.annotations.Operation(summary = "Google 인증 주소 조회")
    public ResponseEntity<GoogleLoginUriResponse> getGoogleLoginUri() {
        String loginUri = googleOAuth2Service.getLoginUri();
        return ResponseEntity.ok(new GoogleLoginUriResponse(loginUri));
    }

    @GetMapping("/api/v1/oauth/google/callback")
    @io.swagger.v3.oas.annotations.Operation(summary = "Google 인증 콜백", description = "Google의 일회용 code를 교환한 뒤 앱 딥링크로 302 이동합니다.")
    public ResponseEntity<Void> loginWithGoogle(@RequestParam("code") String code) {
        GoogleTokenResponse response = googleOAuth2Service.getToken(code);
        GoogleUserInfo userInfo = googleOAuth2Service.getUserInfo(response.idToken());
        LoginInfo loginInfo = authService.loginWithProvider(userInfo.id(), Provider.GOOGLE);
        String redirectUri = redirectBaseUri + loginInfo.accessToken() + "&userId=" + loginInfo.userId();
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, redirectUri)
                .build();
    }

    @PostMapping("/api/v1/oauth/apple/login")
    @io.swagger.v3.oas.annotations.Operation(summary = "Apple 네이티브 로그인", description = "iOS의 identityToken·authorizationCode와 원본 rawNonce를 전달합니다. 서명·issuer·audience·nonce 및 코드 교환 subject를 검증합니다. 예시 토큰은 실제 인증에 사용할 수 없습니다.")
    public ResponseEntity<OauthLoginResponse> loginWithApple(
            @jakarta.validation.Valid @RequestBody AppleLoginRequest request
    ) {
        String subject = appleOAuth2Service.verifyAndGetSubject(
                request.identityToken(),
                request.rawNonce()
        );
        AppleTokenResponse tokenResponse = appleOAuth2Service.exchangeAuthorizationCode(
                request.authorizationCode()
        );
        String exchangedSubject = appleOAuth2Service.verifyAndGetSubject(tokenResponse.idToken());
        if (!subject.equals(exchangedSubject)) {
            throw new AuthenticationException(AuthErrorCode.APPLE_TOKEN_INVALID);
        }

        LoginInfo loginInfo = authService.loginWithApple(subject, tokenResponse.refreshToken());
        return ResponseEntity.ok(OauthLoginResponse.from(loginInfo));
    }

}
