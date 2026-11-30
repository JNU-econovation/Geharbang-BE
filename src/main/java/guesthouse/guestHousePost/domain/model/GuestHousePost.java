package guesthouse.guestHousePost.domain.model;

import guesthouse.guestHousePost.domain.vo.Contact;
import guesthouse.guestHousePost.domain.vo.Mood;
import guesthouse.guestHousePost.domain.vo.Status;
import guesthouse.staffrecruitment.domain.vo.Region;
import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.Point;

import java.util.HashSet;
import java.util.Set;

/**
 * 사장님이 등록한 숙소의 기본 정보와 운영 상태를 저장한다. 객실·파티·이미지는 숙소 ID로 연결된 별도 레코드에서 관리한다.
 */
@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GuestHousePost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long ownerId;

    @Column(nullable = false)
    private String guestHouseName;

    @Enumerated(EnumType.STRING)
    private Region region;

    @Column(nullable = false)
    private String lotNumberAddress;

    @Column(nullable = false)
    private String roadNameAddress;

    @Column(columnDefinition = "POINT SRID 4326", nullable = false)
    private Point coordinates;

    @Column(columnDefinition = "TEXT")
    private String introduction;

    @ElementCollection
    @JoinTable(
            name = "mood",
            joinColumns = @JoinColumn(name="guest_house_post_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "value")
    private Set<Mood> moods = new HashSet<>();

    @Embedded
    private Contact contact;

    private String ownerMessage;

    @Enumerated(EnumType.STRING)
    private Status status;


    public void changeStatus(Status status) {
        this.status = status;
    }

    public void update(String guestHouseName,
                       Region region,
                       String lotNumberAddress,
                       String roadNameAddress,
                       Point coordinates,
                       String introduction,
                       Set<Mood> moods,
                       Contact contact,
                       String ownerMessage) {
        this.guestHouseName = guestHouseName;
        this.region = region;
        this.lotNumberAddress = lotNumberAddress;
        this.roadNameAddress = roadNameAddress;
        this.coordinates = coordinates;
        this.introduction = introduction;
        if (this.moods == null) {
            this.moods = new HashSet<>();
        }
        this.moods.clear();
        this.moods.addAll(moods);
        this.contact = contact;
        this.ownerMessage = ownerMessage;
    }
}
