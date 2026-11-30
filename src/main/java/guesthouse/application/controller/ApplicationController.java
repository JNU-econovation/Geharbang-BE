package guesthouse.application.controller;

import guesthouse.application.dto.MyApplicationDTO;
import guesthouse.application.dto.QuestionAnswerDTO;
import guesthouse.application.dto.requset.ApplicationApplyRequest;
import guesthouse.application.dto.requset.ApplicationSaveRequest;
import guesthouse.application.dto.response.ApplicationExistenceResponse;
import guesthouse.application.dto.response.ApplicationSaveResponse;
import guesthouse.application.dto.response.MyApplicationResponse;
import guesthouse.application_record.service.ApplicationRecordService;
import guesthouse.application.service.ApplicationService;
import guesthouse.common.annotation.UserId;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 지원서 API의 입력을 받고 처리 결과를 HTTP 응답으로 반환한다.
 */
@RequestMapping("/api/v1/application")
@RestController
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;
    private final ApplicationRecordService applicationRecordService;

    @PostMapping
    @io.swagger.v3.oas.annotations.Operation(summary = "내 지원서 저장")
    public ResponseEntity<ApplicationSaveResponse> saveApplication(
            @RequestBody @Valid ApplicationSaveRequest applicationSaveRequest,
            @UserId Long userId
    ) {
        Long applicationId = applicationService.save(applicationSaveRequest, userId);
        return ResponseEntity.ok(new ApplicationSaveResponse(applicationId));
    }

    @PostMapping("/staff-recruitment/{recruitmentId}")
    @io.swagger.v3.oas.annotations.Operation(summary = "스텝 공고 지원")
    public ResponseEntity<Void> applyForStaffRecruitment(
            @RequestBody ApplicationApplyRequest applicationApplyRequest,
            @PathVariable Long recruitmentId,
            @UserId Long userId
    ) {
        List<QuestionAnswerDTO> answers = applicationApplyRequest.answers();
        applicationRecordService.apply(answers, recruitmentId, userId);
        return ResponseEntity.ok().build();
    }
  
    @GetMapping("/my/exist")
    @io.swagger.v3.oas.annotations.Operation(summary = "내 지원서 작성 여부 확인")
    public ResponseEntity<ApplicationExistenceResponse> hasApplication(
            @UserId Long userId
    ) {
        Boolean isExist = applicationService.hasApplication(userId);
        return ResponseEntity.ok(new ApplicationExistenceResponse(isExist));
    }

    @GetMapping("/my")
    @io.swagger.v3.oas.annotations.Operation(summary = "내 지원서 조회")
    public ResponseEntity<MyApplicationResponse> getMyApplication(
            @UserId Long userId
    ) {
        MyApplicationDTO myApplication = applicationService.getMyApplication(userId);
        return ResponseEntity.ok(MyApplicationResponse.from(myApplication));
    }
}
