package guesthouse.guestHousePost.domain.model;

import guesthouse.guestHousePost.domain.vo.RoomType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalTime;

/**
 * 객실 데이터를 저장하는 엔티티. 식별자와 저장 컬럼은 아래 매핑에 정의되어 있다.
 */
@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long guestHousePostId;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoomType type;

    @Column(nullable = false)
    private Integer headCount;

    @Column(nullable = false)
    private LocalTime checkInTime;

    @Column(nullable = false)
    private LocalTime checkOutTime;

    @Column(nullable = false)
    private Integer pricePerNight;
}
