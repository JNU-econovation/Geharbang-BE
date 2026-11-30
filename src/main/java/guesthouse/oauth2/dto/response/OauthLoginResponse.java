package guesthouse.oauth2.dto.response;

import guesthouse.oauth2.service.dto.LoginInfo;

public record OauthLoginResponse(
        String accessToken,
        UserInfo user
) {
    public static OauthLoginResponse from(LoginInfo loginInfo) {
        return new OauthLoginResponse(
                loginInfo.accessToken(),
                new UserInfo(String.valueOf(loginInfo.userId()))
        );
    }

    public record UserInfo(String id) {
    }
}
