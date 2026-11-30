package guesthouse.staffrecruitment.controller;

import guesthouse.common.annotation.UserId;
import guesthouse.staffrecruitment.domain.vo.*;
import guesthouse.staffrecruitment.dto.StaffRecruitmentDetailsDTO;
import guesthouse.staffrecruitment.dto.request.ChangeStatusRequest;
import guesthouse.staffrecruitment.dto.request.StaffRecruitmentCreateRequest;
import guesthouse.staffrecruitment.dto.response.*;
import guesthouse.staffrecruitment.random.RandomStaffRecruitmentPostsResponse;
import guesthouse.staffrecruitment.service.StaffRecruitmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import java.util.List;

/**
 * 스텝 공고 API의 입력을 받고 처리 결과를 HTTP 응답으로 반환한다.
 */
@RestController
@RequestMapping("/api/v1/staff-recruitment")
@RequiredArgsConstructor
@Tag(name = "Staff Recruitment", description = "스텝 구인 공고 API")
public class StaffRecruitmentController {

    private final StaffRecruitmentService staffRecruitmentService;

    @Value("${ai.data-key:}")
    private String aiDataKey;

    @GetMapping("/internal/ai-data")
    @Operation(summary = "AI용 활성 스텝 공고 조회", description = "RAG 인덱싱을 위해 활성 공고 상세를 조회수 증가 없이 반환한다.")
    public ResponseEntity<StaffRecruitmentAiDataResponse> getAiData(
            @RequestHeader("X-AI-Data-Key") String requestKey
    ) {
        validateAiDataKey(requestKey);
        return ResponseEntity.ok(staffRecruitmentService.getActiveRecruitmentsForAi());
    }

    @GetMapping("/internal/ai-data/{id}")
    @io.swagger.v3.oas.annotations.Operation(summary = "AI 동기화용 단건 조회")
    public ResponseEntity<StaffRecruitmentAiDataResponse.Item> getAiDataItem(
            @PathVariable Long id,
            @RequestHeader("X-AI-Data-Key") String requestKey
    ) {
        validateAiDataKey(requestKey);
        return ResponseEntity.ok(staffRecruitmentService.getActiveRecruitmentForAi(id));
    }

    private void validateAiDataKey(String requestKey) {
        if (aiDataKey.isBlank() || !MessageDigest.isEqual(
                aiDataKey.getBytes(StandardCharsets.UTF_8),
                requestKey.getBytes(StandardCharsets.UTF_8)
        )) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid AI data key");
        }
    }

    @GetMapping("/{id}/details")
    @io.swagger.v3.oas.annotations.Operation(summary = "상세 정보 조회")
    public ResponseEntity<StaffRecruitmentDetailsResponse> getDetails(
            @PathVariable Long id,
            @UserId(required = false) Long userId
    ) {
        StaffRecruitmentDetailsDTO details = staffRecruitmentService.getDetails(id, userId);
        return ResponseEntity.ok(StaffRecruitmentDetailsResponse.from(details));
    }

    @GetMapping("/{id}/questions")
    @io.swagger.v3.oas.annotations.Operation(summary = "스텝 공고 질문 조회")
    public ResponseEntity<QuestionResponse> getQuestions(
            @UserId Long userId,
            @PathVariable Long id
    ) {
        QuestionResponse response = staffRecruitmentService.getQuestions(userId, id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @io.swagger.v3.oas.annotations.Operation(summary = "스텝 공고 목록 검색", description = "지역·근무 조건 등으로 검색합니다. pageNumber는 0부터 시작하며 페이지당 10개입니다.")
    public ResponseEntity<StaffRecruitmentPostsResponse> getRecruitments(
            @RequestParam(defaultValue = "최신순") SortType sort,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) List<Region> region,
            @RequestParam(required = false) WorkType workType,
            @RequestParam(required = false) Integer workDays,
            @RequestParam(required = false) Integer restDays,
            @RequestParam(required = false) List<WorkingPeriod> period,
            @RequestParam(required = false) List<WorkScheduleType> workScheduleType,
            @RequestParam(required = false) Gender gender,
            @RequestParam int pageNumber,
            @UserId(required = false) Long userId
    ) {
        StaffRecruitmentFilter filter = new StaffRecruitmentFilter(
                keyword, sort, region, workType, workDays, restDays, gender, period, workScheduleType
        );
        StaffRecruitmentPostsResponse response = staffRecruitmentService.getStaffRecruitments(userId, pageNumber, filter);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/recommendation")
    @io.swagger.v3.oas.annotations.Operation(summary = "지역별 추천 조회")
    public ResponseEntity<RandomStaffRecruitmentPostsResponse> random(@RequestParam Region region) {
        RandomStaffRecruitmentPostsResponse response = staffRecruitmentService.getRandomStaffRecruitments(region);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/map")
    @Operation(summary = "스텝 공고 지도 목록 조회", description = "지도 화면에 표시할 활성 스텝 구인 공고 목록을 조회한다.")
    public ResponseEntity<List<StaffRecruitmentMapPostDto>> getStaffRecruitmentMapPosts(
            @UserId(required = false) Long userId
    ) {
        List<StaffRecruitmentMapPostDto> response = staffRecruitmentService.getStaffRecruitmentMapPosts(userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @io.swagger.v3.oas.annotations.Operation(summary = "스텝 공고 등록")
    public ResponseEntity<StaffRecruitmentIdResponse> createStaffRecruitment(
            @UserId Long userId,
            @RequestBody @Valid StaffRecruitmentCreateRequest request
    ) {
        Long staffRecruitmentId = staffRecruitmentService.createStaffRecruitment(userId, request);
        return ResponseEntity.ok(new StaffRecruitmentIdResponse(staffRecruitmentId));
    }

    @GetMapping("/owner")
    @io.swagger.v3.oas.annotations.Operation(summary = "내 스텝 공고 목록 조회")
    public ResponseEntity<OwnerStaffRecruitmentPostsResponse> getOwnStaffRecruitmentPosts(@UserId Long userId) {
        OwnerStaffRecruitmentPostsResponse response = staffRecruitmentService.getOwnStaffRecruitmentPosts(userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "스텝 구인 공고 수정", description = "운영자가 본인이 등록한 스텝 구인 공고 내용을 수정한다.")
    public ResponseEntity<Void> updateStaffRecruitment(
            @UserId Long userId,
            @PathVariable Long id,
            @RequestBody @Valid StaffRecruitmentCreateRequest request
    ) {
        staffRecruitmentService.updateStaffRecruitment(userId, id, request);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}")
    @Operation(summary = "스텝 구인 공고 상태 변경", description = "운영자가 본인이 등록한 스텝 구인 공고 상태를 ACTIVE 또는 INACTIVE로 변경한다.")
    public ResponseEntity<Void> changeStatus(
            @RequestBody @Valid ChangeStatusRequest changeStatusRequest,
            @UserId Long userId,
            @PathVariable("id") Long staffRecruitmentId
    ) {
        staffRecruitmentService.changeStatus(changeStatusRequest.status(), userId, staffRecruitmentId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @io.swagger.v3.oas.annotations.Operation(summary = "내 스텝 공고 삭제")
    public ResponseEntity<Void> deleteStaffRecruitment(
            @UserId Long userId,
            @PathVariable("id") Long staffRecruitmentId
    ) {
        staffRecruitmentService.deleteStaffRecruitment(userId, staffRecruitmentId);
        return ResponseEntity.ok().build();
    }
}
