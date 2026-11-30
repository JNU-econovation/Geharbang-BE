package guesthouse.oauth2.service.dto;

/**
 * 소셜 인증 조회·전달에 필요한 값을 묶는다.
 */
public record LoginInfo(
        Long userId,
        String accessToken
) {

}
