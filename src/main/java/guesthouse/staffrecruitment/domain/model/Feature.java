package guesthouse.staffrecruitment.domain.model;

import guesthouse.staffrecruitment.domain.vo.Gender;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 스텝 공고 데이터를 저장하는 엔티티. 식별자와 저장 컬럼은 아래 매핑에 정의되어 있다.
 */
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Getter
public class Feature {

    @Enumerated(EnumType.STRING)
    private Gender gender;
    private String advantages;
    private String employeeBenefits;

    public Feature(Gender gender, String advantages, String employeeBenefits) {
        this.gender = gender;
        this.advantages = advantages;
        this.employeeBenefits = employeeBenefits;
    }
}
