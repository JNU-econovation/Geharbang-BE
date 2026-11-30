package guesthouse.wish.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

/**
 * 회원이 찜한 숙소 또는 스텝 공고의 식별자를 저장한다. 대상 종류에 따라 해당 ID를 사용한다.
 */
@Builder
@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Wish {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long staffRecruitmentId;

    private Long guestHousePostId;

    private Long userId;

    public Wish(Long userId, Long staffRecruitmentId) {
        this.userId = userId;
        this.staffRecruitmentId = staffRecruitmentId;
    }

    public Wish(Long userId, Long guestHousePostId, boolean isGuestHousePost) {
        this.userId = userId;
        this.guestHousePostId = guestHousePostId;
    }
}
