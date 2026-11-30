package guesthouse.chat.dto.response;

import guesthouse.chat.domain.model.ChatRoom;

import java.time.LocalDateTime;

/**
 * 채팅방 조회·전달에 필요한 값을 묶는다.
 */
public record ChatRoomDto(
        Long id,
        Long applicationRecordId,
        Long staffRecruitmentId,
        Long guestHousePostId,
        String staffRecruitmentTitle,
        Long opponentId,
        String opponentName,
        String opponentImageUrl,
        String lastMessage,
        LocalDateTime lastMessageAt,
        Long unreadCount
) {
    public static ChatRoomDto of(
            ChatRoom room,
            Long userId,
            String opponentName,
            String opponentImageUrl,
            Long unreadCount
    ) {
        return new ChatRoomDto(
                room.getId(),
                room.getApplicationRecordId(),
                room.getStaffRecruitmentId(),
                room.getGuestHousePostId(),
                room.getStaffRecruitmentTitle(),
                room.getOpponentId(userId),
                opponentName,
                opponentImageUrl,
                room.getLastMessage(),
                room.getLastMessageAt(),
                unreadCount
        );
    }
}
