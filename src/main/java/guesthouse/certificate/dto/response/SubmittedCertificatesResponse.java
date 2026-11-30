package guesthouse.certificate.dto.response;


import guesthouse.certificate.dto.CertificateDTO;

import java.util.List;

/**
 * 사장님 인증 응답으로 내려줄 값을 묶는다.
 */
public record SubmittedCertificatesResponse(
        List<CertificateDTO> certificates
) {
}
