package guesthouse.certificate.dto.request;

/**
 * 사장님 인증 요청에 전달할 값을 묶는다.
 */
public record CertificateDecisionRequest (
        Boolean approved
) {
}
