package guesthouse.chat.domain.model;

import guesthouse.common.domain.TimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 대화 참여자 두 명과 연결된 숙소·공고·지원 내역을 저장한다. 최근 메시지와 읽음 처리는 메시지 전체 이력과 별도로 관리한다.
 */
@Getter
@Entity
@Table(name = "chat_room")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ChatRoom extends TimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private Long applicationRecordId;

    private Long staffRecruitmentId;

    private Long guestHousePostId;

    @Column(nullable = false)
    private String staffRecruitmentTitle;

    @Column(nullable = false)
    private Long ownerId;

    @Column(nullable = false)
    private Long applicantId;

    private String lastMessage;

    private LocalDateTime lastMessageAt;

    public ChatRoom(
            Long applicationRecordId,
            Long staffRecruitmentId,
            Long guestHousePostId,
            String staffRecruitmentTitle,
            Long ownerId,
            Long applicantId
    ) {
        this.applicationRecordId = applicationRecordId;
        this.staffRecruitmentId = staffRecruitmentId;
        this.guestHousePostId = guestHousePostId;
        this.staffRecruitmentTitle = staffRecruitmentTitle;
        this.ownerId = ownerId;
        this.applicantId = applicantId;
    }

    public boolean isParticipant(Long userId) {
        return ownerId.equals(userId) || applicantId.equals(userId);
    }

    public Long getOpponentId(Long userId) {
        if (ownerId.equals(userId)) {
            return applicantId;
        }
        return ownerId;
    }

    public List<Long> getParticipantIds() {
        return List.of(ownerId, applicantId);
    }

    public void updateLastMessage(String lastMessage, LocalDateTime lastMessageAt) {
        this.lastMessage = lastMessage;
        this.lastMessageAt = lastMessageAt;
    }
}
