package guesthouse.user.dto;

/**
 * 회원 조회·전달에 필요한 값을 묶는다.
 */
public record ProfileDTO(
        String name,
        String imageUrl,
        Boolean isOwner,
        Boolean isReview,
        Boolean isAdmin,
        String certificateStatus
) {
}
