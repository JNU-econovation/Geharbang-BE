package guesthouse.certificate.controller;

/**
 * 사장님 인증 응답으로 내려줄 값을 묶는다.
 */
public record FileUploadedResponse(
        String fileUrl
) {
}
