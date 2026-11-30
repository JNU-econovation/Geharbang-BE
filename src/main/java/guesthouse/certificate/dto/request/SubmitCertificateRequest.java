package guesthouse.certificate.dto.request;

import guesthouse.certificate.domain.vo.CertificateType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 사장님 인증 요청에 전달할 값을 묶는다.
 */
public record SubmitCertificateRequest(
        @NotNull
        CertificateType certificateType,
        @NotBlank
        String guestHouseName,
        @NotBlank
        String ownerName,
        @NotBlank
        String phoneNumber,
        @NotBlank
        String fileUrl
) {
}
