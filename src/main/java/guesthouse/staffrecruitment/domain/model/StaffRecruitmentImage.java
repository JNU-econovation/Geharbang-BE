package guesthouse.staffrecruitment.domain.model;

import guesthouse.common.domain.TimeEntity;
import guesthouse.staffrecruitment.domain.vo.StaffRecruitmentImageType;
import jakarta.persistence.*;
import lombok.*;

/**
 * 스텝 공고 데이터를 저장하는 엔티티. 식별자와 저장 컬럼은 아래 매핑에 정의되어 있다.
 */
@Builder
@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class StaffRecruitmentImage extends TimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long staffRecruitmentId;

    @Enumerated(EnumType.STRING)
    private StaffRecruitmentImageType type;

    private String imageUrl;

    @Column(name = "image_index")
    private int index;
}
