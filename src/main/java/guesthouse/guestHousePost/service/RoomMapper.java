package guesthouse.guestHousePost.service;

import guesthouse.guestHousePost.domain.model.Room;
import guesthouse.guestHousePost.dto.request.GuestHouseCreateRequest;
import lombok.experimental.UtilityClass;

/**
 * 객실 데이터를 다른 계층의 입력·응답 형태로 변환한다.
 */
@UtilityClass
public class RoomMapper {

    public static Room toRoom(GuestHouseCreateRequest.Room room, Long guestHousePostId) {
        return Room.builder()
                .guestHousePostId(guestHousePostId)
                .name(room.name())
                .type(room.type())
                .headCount(room.headCount())
                .checkInTime(room.checkInTime())
                .checkOutTime(room.checkOutTime())
                .pricePerNight(room.pricePerNight())
                .build();
    }
}
