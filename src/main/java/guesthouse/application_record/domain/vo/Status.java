package guesthouse.application_record.domain.vo;

/**
 * 지원 내역에서 사용하는 값과 허용 상태를 정의한다.
 */
public enum Status {
    합격,
    대기중;

    public Boolean isAccepted () {
        return this == 합격;
    }
}
