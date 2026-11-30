package guesthouse.chat.repository;

import guesthouse.chat.domain.model.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * 채팅방 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {

    Optional<ChatRoom> findByApplicationRecordId(Long applicationRecordId);

    Optional<ChatRoom> findByStaffRecruitmentIdAndApplicantId(Long staffRecruitmentId, Long applicantId);

    Optional<ChatRoom> findByGuestHousePostIdAndApplicantId(Long guestHousePostId, Long applicantId);

    List<ChatRoom> findByOwnerIdOrApplicantIdOrderByUpdatedAtDesc(Long ownerId, Long applicantId);
}
