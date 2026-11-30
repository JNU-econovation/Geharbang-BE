package guesthouse.review.domain.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 리뷰 데이터를 저장하는 엔티티. 식별자와 저장 컬럼은 아래 매핑에 정의되어 있다.
 */
@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReviewImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long reviewId;

    @Column(nullable = false)
    private String imageUrl;

    @Column(name = "image_index")
    private int index;

    public ReviewImage(Long reviewId, String imageUrl, int index) {
        this.reviewId = reviewId;
        this.imageUrl = imageUrl;
        this.index = index;
    }
}
