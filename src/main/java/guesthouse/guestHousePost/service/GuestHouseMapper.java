package guesthouse.guestHousePost.service;

import guesthouse.guestHousePost.domain.model.GuestHousePost;
import guesthouse.guestHousePost.domain.vo.Contact;
import guesthouse.guestHousePost.domain.vo.Status;
import guesthouse.guestHousePost.dto.request.GuestHouseCreateRequest;
import lombok.experimental.UtilityClass;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;

import java.util.List;
import java.util.Objects;

/**
 * 숙소 데이터를 다른 계층의 입력·응답 형태로 변환한다.
 */
@UtilityClass
public class GuestHouseMapper {

    public static GuestHousePost toPost(GuestHouseCreateRequest request, Long userId) {
        GuestHouseCreateRequest.Location location = request.location();
        GuestHouseCreateRequest.Contact contact = request.contact();

        return GuestHousePost.builder()
                .ownerId(userId)
                .guestHouseName(request.guestHouseName())
                .region(request.region())
                .lotNumberAddress(location.lotNumberAddress())
                .roadNameAddress(location.roadNameAddress())
                .coordinates(createPoint(location.coordinates()))
                .introduction(request.introduction())
                .moods(request.moods())
                .contact(createContact(contact))
                .ownerMessage(request.ownerMessage())
                .status(Status.ACTIVE)
                .build();
    }

    public static Point createPoint(List<Double> coordinates) {
        GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
        return geometryFactory.createPoint(new Coordinate(coordinates.getFirst(), coordinates.getLast()));
    }

    public static Contact createContact(GuestHouseCreateRequest.Contact contact) {
        if (contact == null) {
            return new Contact("", "", "", "");
        }

        return new Contact(
                Objects.requireNonNullElse(contact.instagramId(), ""),
                Objects.requireNonNullElse(contact.phoneNumber(), ""),
                Objects.requireNonNullElse(contact.webSite(), ""),
                Objects.requireNonNullElse(contact.reservationUrl(), "")
        );
    }
}
