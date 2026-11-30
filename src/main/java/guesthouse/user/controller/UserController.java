package guesthouse.user.controller;

import guesthouse.common.annotation.UserId;
import guesthouse.user.dto.ProfileDTO;
import guesthouse.user.dto.response.ProfileResponse;
import guesthouse.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 본인 프로필 조회와 회원 탈퇴를 제공한다. 탈퇴 대상 회원 ID는 요청 본문이 아니라 인증 토큰에서 가져온다.
 */
@RequestMapping("/api/v1/user")
@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final guesthouse.user.service.AccountWithdrawalService withdrawalService;

    @org.springframework.web.bind.annotation.DeleteMapping
    @io.swagger.v3.oas.annotations.Operation(summary = "회원 탈퇴", description = "복구할 수 없는 작업입니다. Apple 토큰 철회 성공 후 계정과 관련 DB 데이터를 삭제하고 파일은 커밋 이후 비동기로 정리합니다. 구형 Apple 계정의 재로그인이 필요하면 409, 철회 실패 시 503입니다. 성공 시 204이며 본문이 없습니다.")
    public ResponseEntity<Void> withdraw(@UserId Long userId) {
        withdrawalService.withdraw(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/profile")
    @io.swagger.v3.oas.annotations.Operation(summary = "내 프로필 조회")
    public ResponseEntity<ProfileResponse> getProfile(
            @UserId Long userId
    ) {
        ProfileDTO profile = userService.getProfile(userId);
        return ResponseEntity.ok(ProfileResponse.from(profile));
    }
}
