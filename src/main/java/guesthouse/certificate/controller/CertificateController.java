package guesthouse.certificate.controller;

import guesthouse.certificate.dto.request.CertificateDecisionRequest;
import guesthouse.certificate.dto.CertificateDTO;
import guesthouse.certificate.dto.request.SubmitCertificateRequest;
import guesthouse.certificate.dto.response.SubmittedCertificatesResponse;
import guesthouse.certificate.dto.request.CertificateDetailsResponse;
import guesthouse.certificate.dto.request.SubmitCertificateRequest;
import guesthouse.certificate.dto.response.CertificateDetailsDTO;
import guesthouse.certificate.service.CertificateService;
import guesthouse.common.annotation.UserId;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 사장님 인증 API의 입력을 받고 처리 결과를 HTTP 응답으로 반환한다.
 */
@RequiredArgsConstructor
@RestController
public class CertificateController {

    private final CertificateService certificateService;

    @PostMapping("/api/v1/certificate/owner")
    @io.swagger.v3.oas.annotations.Operation(summary = "사장님 인증 신청")
    public ResponseEntity<Void> submitCertificate(@Valid @RequestBody SubmitCertificateRequest request, @UserId Long userId) {
        certificateService.submitCertificate(request, userId);
        return ResponseEntity.ok().build();
    }


    @PostMapping("/api/v1/certificate/file-upload")
    @io.swagger.v3.oas.annotations.Operation(summary = "인증 서류 업로드", description = "multipart의 file·fileType·fileName을 전송합니다. jpeg·jpg·pdf·png를 허용하며, 반환된 fileUrl로 인증 신청을 제출합니다.")
    public ResponseEntity<FileUploadedResponse> uploadFile(
            @RequestParam MultipartFile file,
            @RequestPart("fileType") String fileType,
            @RequestPart("fileName") String fileName,
            @UserId Long userId
    ) {
        String fileUrl = certificateService.uploadFile(file, fileType, fileName, userId);
        return ResponseEntity.ok().body(new FileUploadedResponse(fileUrl));
    }

    @PostMapping("/api/v1/certificate/{certificateId}")
    @io.swagger.v3.oas.annotations.Operation(summary = "사장님 인증 심사")
    public ResponseEntity<Void> decideCertificate(
            @UserId Long userId,
            @PathVariable Long certificateId,
            @RequestBody CertificateDecisionRequest request
    ) {
        certificateService.decide(userId, certificateId, request.approved());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/api/v1/certificate")
    @io.swagger.v3.oas.annotations.Operation(summary = "인증 신청 목록 조회")
    public ResponseEntity<SubmittedCertificatesResponse> getCertificateList(
            @UserId Long userId
    ) {
        List<CertificateDTO> certificates= certificateService.getSubmittedCertificates(userId);
        return ResponseEntity.ok(new SubmittedCertificatesResponse(certificates));
    }
      
    @GetMapping("/api/v1/certificate/{certificateId}")
    @io.swagger.v3.oas.annotations.Operation(summary = "상세 정보 조회")
    public ResponseEntity<CertificateDetailsResponse> getDetails(
            @UserId Long userId,
            @PathVariable Long certificateId
    ) {
        CertificateDetailsDTO details= certificateService.getDetails(userId, certificateId);
        return ResponseEntity.ok(CertificateDetailsResponse.from(details));
    }
}
