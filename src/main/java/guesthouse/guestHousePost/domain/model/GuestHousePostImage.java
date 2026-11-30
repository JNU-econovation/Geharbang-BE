package guesthouse.guestHousePost.domain.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * 숙소 게시글 데이터를 저장하는 엔티티. 식별자와 저장 컬럼은 아래 매핑에 정의되어 있다.
 */
@Builder
@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class GuestHousePostImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long guestHousePostId;

    @Column(nullable = false)
    private String imageUrl;

    @Column(name = "image_index")
    private int index;
}
