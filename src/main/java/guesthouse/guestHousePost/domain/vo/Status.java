package guesthouse.guestHousePost.domain.vo;

/**
 * 숙소에서 사용하는 값과 허용 상태를 정의한다.
 */
public enum Status {
    ACTIVE,
    INACTIVE
    ;

    public boolean isClosed(){
        return this == INACTIVE;
    }
}

