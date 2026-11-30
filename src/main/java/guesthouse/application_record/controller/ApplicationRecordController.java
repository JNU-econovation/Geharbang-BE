package guesthouse.application_record.controller;

import guesthouse.application_record.dto.ApplicationRecordDTO;
import guesthouse.application_record.dto.response.ApplicationRecordQuestionsResponse;
import guesthouse.application_record.dto.response.ApplicationRecordResponse;
import guesthouse.application_record.dto.response.MyApplicationRecordsResponse;
import guesthouse.application_record.dto.response.SubmittedApplicationsResponse;
import guesthouse.application_record.service.ApplicationRecordService;
import guesthouse.common.annotation.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 공고 지원 내역 API의 입력을 받고 처리 결과를 HTTP 응답으로 반환한다.
 */
@RequestMapping("/api/v1/application-records")
@RestController
@RequiredArgsConstructor
public class ApplicationRecordController {

    private final ApplicationRecordService applicationRecordService;

    @GetMapping("/{id}/all")
    @io.swagger.v3.oas.annotations.Operation(summary = "공고 지원자 목록 조회")
    public ResponseEntity<SubmittedApplicationsResponse> getApplicationRecords(
            @UserId Long userId,
            @PathVariable("id") Long staffRecruitmentId
    ) {
        SubmittedApplicationsResponse response = applicationRecordService.getApplicationRecords(userId, staffRecruitmentId);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/{recordId}")
    @io.swagger.v3.oas.annotations.Operation(summary = "제출된 지원서 조회")
    public ResponseEntity<ApplicationRecordResponse> getApplicationRecord(
            @UserId Long userId,
            @PathVariable("recordId") Long applicationRecordId
    ) {
        ApplicationRecordResponse response = applicationRecordService.getApplicationRecord(userId, applicationRecordId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/questions/{recordId}")
    @io.swagger.v3.oas.annotations.Operation(summary = "공고 질문 답변 조회")
    public ResponseEntity<ApplicationRecordQuestionsResponse> getApplicationRecordQuestions(
            @UserId Long userId,
            @PathVariable("recordId") Long applicationRecordId
    ) {
        ApplicationRecordQuestionsResponse response = applicationRecordService.getApplicationRecordQuestions(userId, applicationRecordId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{recordId}")
    @io.swagger.v3.oas.annotations.Operation(summary = "지원자 승인")
    public ResponseEntity<Void> approveApplicationRecord(
            @UserId Long userId,
            @PathVariable("recordId") Long applicationRecordId
    ) {
        applicationRecordService.approveApplicationRecord(userId, applicationRecordId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/my")
    @io.swagger.v3.oas.annotations.Operation(summary = "내 공고 지원 내역 조회")
    public ResponseEntity<MyApplicationRecordsResponse> getMyApplicationRecords(
            @RequestParam Boolean onlyAccepted,
            @RequestParam int pageNumber,
            @UserId Long userId
    ) {
        List<ApplicationRecordDTO> myApplicationRecords = applicationRecordService.getMyApplicationRecords(onlyAccepted, pageNumber, userId);
        return ResponseEntity.ok(new MyApplicationRecordsResponse(myApplicationRecords));
    }

}
