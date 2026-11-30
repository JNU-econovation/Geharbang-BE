package guesthouse.guestHousePost.domain.model;

import guesthouse.guestHousePost.domain.vo.DayOfWeek;
import guesthouse.guestHousePost.domain.vo.PartyType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

/**
 * 파티 데이터를 저장하는 엔티티. 식별자와 저장 컬럼은 아래 매핑에 정의되어 있다.
 */
@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Party {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long guestHousePostId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PartyType partyType;

    private String otherPartyType;

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;

    @ElementCollection
    @JoinTable(
            name = "weekly_day",
            joinColumns = @JoinColumn(name="party_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "value")
    private Set<DayOfWeek> weeklyDays = new HashSet<>();

    @Column(nullable = false)
    private String place;

    @Column(nullable = false)
    private String moods;

    @Column(nullable = false)
    private Boolean isExternalGuestAllowed;

    @Column(nullable = false)
    private Long guestFee;

    private Long externalGuestFee;

    @Column(columnDefinition = "TEXT")
    private String information;
}
