package guesthouse.staffrecruitment.domain.model;

import jakarta.persistence.Embeddable;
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
public class Contact {

    private String instagramId;
    private String phoneNumber;
    private String webSite;

    public Contact(String instagramId, String phoneNumber, String webSite) {
        this.instagramId = instagramId;
        this.phoneNumber = phoneNumber;
        this.webSite = webSite;
    }
}
