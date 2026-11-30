package guesthouse.application.domain.vo;

import com.fasterxml.jackson.annotation.JsonValue;
import guesthouse.application.exception.MbtiNotMatchedException;
import guesthouse.application.exception.StyleNotMatchedException;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 지원서에서 사용하는 값과 허용 상태를 정의한다.
 */
@AllArgsConstructor
@Getter
public enum Style {
    FRIENDLY("친근한"),
    ACTIVE("활발한"),
    CALM("차분한"),
    DILIGENT("성실한"),
    HUMOROUS("유머"),
    RESPONSIBLE("책임감");

    @JsonValue
    private String value;

    public static Style fromValue(String value) {
        for (Style style : values()) {
            if (style.getValue().equals(value)) {
                return style;
            }
        }

        throw new StyleNotMatchedException();
    }
}
