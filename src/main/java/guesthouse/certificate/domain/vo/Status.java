package guesthouse.certificate.domain.vo;

/**
 * 사장님 인증에서 사용하는 값과 허용 상태를 정의한다.
 */
public enum Status {
    검토_대기,
    승인_완료,
    거부됨
    ;

    public Boolean isInReview() {
        return this == 검토_대기;
    }
}
