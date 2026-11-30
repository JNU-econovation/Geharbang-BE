package guesthouse.oauth2.service;

import guesthouse.oauth2.domain.model.Oauth2Account;
import guesthouse.oauth2.domain.vo.Provider;
import guesthouse.oauth2.repository.Oauth2AccountRepository;
import guesthouse.oauth2.service.dto.LoginInfo;
import guesthouse.user.domain.model.User;
import guesthouse.user.repository.UserRepository;
import guesthouse.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 소셜 계정을 조회하거나 새 회원을 만든 뒤 게하르방 JWT를 발급한다. Apple 로그인에서는 refresh token을 암호화해 같은 트랜잭션에 저장한다.
 */
@RequiredArgsConstructor
@Service
public class AuthService {

    private final TokenProcessor tokenProcessor;
    private final UserRepository userRepository;
    private final Oauth2AccountRepository oauth2AccountRepository;
    private final AppleTokenCipher appleTokenCipher;

    @Transactional
    public LoginInfo loginWithApple(String socialId, String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new guesthouse.oauth2.exception.AuthenticationException(
                    guesthouse.oauth2.exception.AuthErrorCode.APPLE_TOKEN_EXCHANGE_FAILED);
        }
        String encrypted = appleTokenCipher.encrypt(refreshToken);
        LoginInfo login = loginWithProvider(socialId, Provider.APPLE);
        oauth2AccountRepository.findBySocialId(socialId, Provider.APPLE).orElseThrow()
                .updateAppleRefreshToken(encrypted);
        return login;
    }

    @Transactional
    public LoginInfo loginWithProvider(String socialId, Provider provider) {
        Long userId = findUser(socialId, provider);
        String accessToken = tokenProcessor.generateAccessToken(userId);
        return new LoginInfo(userId, accessToken);
    }

    private Long findUser(String socialId, Provider provider) {
        return oauth2AccountRepository.findBySocialId(socialId, provider)
                .map(Oauth2Account::getUserId)
                .orElseGet(() -> createUser(socialId, provider));
    }

    private Long createUser(String socialId, Provider provider) {
        User user = new User();
        User savedUser = userRepository.save(user);
        Oauth2Account newOauth2Account = new Oauth2Account(savedUser.getId(), provider, socialId);
        oauth2AccountRepository.save(newOauth2Account);
        return savedUser.getId();
    }

}

