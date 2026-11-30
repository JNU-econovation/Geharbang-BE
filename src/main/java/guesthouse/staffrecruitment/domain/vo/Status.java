package guesthouse.staffrecruitment.domain.vo;

/**
 * 스텝 공고에서 사용하는 값과 허용 상태를 정의한다.
 */
public enum Status {
    ACTIVE,
    INACTIVE
    ;

    public boolean isClosed(){
        return this == INACTIVE;
    }
}
