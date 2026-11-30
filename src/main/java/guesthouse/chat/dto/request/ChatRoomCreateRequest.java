package guesthouse.chat.dto.request;

/**
 * 채팅방 요청에 전달할 값을 묶는다.
 */
public record ChatRoomCreateRequest(
        Long applicationRecordId,
        Long staffRecruitmentId,
        Long guestHousePostId
) {
}
