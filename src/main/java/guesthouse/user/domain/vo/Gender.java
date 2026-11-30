package guesthouse.user.domain.vo;

import guesthouse.user.exception.UserErrorCode;
import guesthouse.user.exception.UserException;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 회원에서 사용하는 값과 허용 상태를 정의한다.
 */
@AllArgsConstructor
@Getter
public enum Gender {
    MALE("남"),
    FEMALE("여");

    private String value;

    public static Gender fromValue(String value) {
        for (Gender gender : values()) {
            if (gender.getValue().equals(value)) {
                return gender;
            }
        }

        throw new UserException(UserErrorCode.INVALID_GENDER);
    }
}
