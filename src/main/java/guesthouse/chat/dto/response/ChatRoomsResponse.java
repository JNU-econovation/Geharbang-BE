package guesthouse.chat.dto.response;

import java.util.List;

/**
 * 채팅방 응답으로 내려줄 값을 묶는다.
 */
public record ChatRoomsResponse(
        List<ChatRoomDto> chatRooms
) {
}
