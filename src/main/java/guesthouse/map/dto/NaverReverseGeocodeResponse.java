package guesthouse.map.dto;

/**
 * 지도 응답으로 내려줄 값을 묶는다.
 */
public record NaverReverseGeocodeResponse(
        String roadAddress,
        String jibunAddress
) {
}
