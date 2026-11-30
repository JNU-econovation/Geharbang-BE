package guesthouse.guestHousePost.service;

import guesthouse.ai.AiIndexDomain;
import guesthouse.ai.AiIndexSyncAction;
import guesthouse.ai.AiIndexSyncEvent;
import guesthouse.common.exception.GuestHouseException;
import guesthouse.guestHousePost.domain.model.*;
import guesthouse.guestHousePost.domain.vo.GuestHouseFilter;
import guesthouse.guestHousePost.domain.vo.Status;
import guesthouse.guestHousePost.dto.*;
import guesthouse.guestHousePost.dto.request.GuestHouseCreateRequest;
import guesthouse.guestHousePost.dto.response.GuestHouseMapPostDto;
import guesthouse.guestHousePost.dto.response.GuestHouseAiDataResponse;
import guesthouse.guestHousePost.dto.response.GuestHousePostDetailsResponse;
import guesthouse.guestHousePost.dto.response.OwnerGuestHousePostDto;
import guesthouse.guestHousePost.dto.response.OwnerGuestHousePostsResponse;
import guesthouse.guestHousePost.exception.GuestHousePostErrorCode;
import guesthouse.guestHousePost.exception.GuestHousePostException;
import guesthouse.guestHousePost.repository.*;
import guesthouse.review.dto.response.ReviewSummaryResponse;
import guesthouse.review.service.ReviewService;
import guesthouse.staffrecruitment.domain.model.StaffRecruitment;
import guesthouse.staffrecruitment.domain.vo.Region;
import guesthouse.staffrecruitment.exception.StaffRecruitmentErrorCode;
import guesthouse.staffrecruitment.exception.StaffRecruitmentException;
import guesthouse.user.service.UserService;
import guesthouse.wish.service.WishService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * 숙소 게시글의 조회·변경을 처리하고 필요한 저장소와 외부 기능을 호출한다.
 */
@Service
@RequiredArgsConstructor
public class GuestHousePostService {


    private final GuestHousePostRepository guestHousePostRepository;
    private final GuestHousePostImageRepository guestHousePostImageRepository;
    private final AmenityRepository amenityRepository;
    private final PartyRepository partyRepository;
    private final PartyImageRepository partyImageRepository;
    private final RoomRepository roomRepository;
    private final RoomImageRepository roomImageRepository;
    private final WishService wishService;
    private final UserService userService;
    private final ReviewService reviewService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public GuestHousePostsResponse getGuestHousePosts(Long userId, int pageNumber, GuestHouseFilter filter) {
        Pageable pageable = PageRequest.of(pageNumber, 10);

        List<GuestHousePost> guestHousePosts = guestHousePostRepository.searchByFilter(pageable, filter);

        List<GuestHousePostDto> dtos = guestHousePosts.stream()
                .map(guestHousePost -> createDto(guestHousePost, userId))
                .toList();

        return new GuestHousePostsResponse(dtos);
    }

    private GuestHousePostDto createDto(GuestHousePost guestHousePost, Long userId) {
        GuestHousePostImage image = guestHousePostImageRepository.getFirstImageByGuestHousePostId(guestHousePost.getId());
        return GuestHousePostDto.of(
                guestHousePost,
                isWished(guestHousePost.getId(), userId),
                image == null ? "" : image.getImageUrl()
        );
    }

    private Boolean isWished(Long guestHousePostId, Long userId) {
        if (isGuest(userId))
            return false;

        return wishService.isWishedGuestHousePost(userId, guestHousePostId);
    }

    private boolean isGuest(Long userId) {
        return userId == null;
    }

    @Transactional(readOnly = true)
    public List<GuestHouseMapPostDto> getGuestHouseMapPosts(Long userId) {
        return guestHousePostRepository.findByStatusOrderByIdDesc(Status.ACTIVE)
                .stream()
                .map(post -> GuestHouseMapPostDto.of(
                        post,
                        getGuestHousePostImageUrlsByPostId(post.getId()),
                        isWished(post.getId(), userId)
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public GuestHouseAiDataResponse getActiveGuestHousesForAi() {
        List<GuestHousePost> activePosts = guestHousePostRepository.findByStatusOrderByIdDesc(Status.ACTIVE);
        Map<Long, ReviewSummaryResponse> reviewSummaries = reviewService.createSummaries(
                activePosts.stream().map(GuestHousePost::getId).toList()
        );
        List<GuestHouseAiDataResponse.Item> items = activePosts
                .stream()
                .map(post -> new GuestHouseAiDataResponse.Item(
                        post.getId(),
                        GuestHousePostDetailsResponse.from(buildDetailsForAi(
                                post,
                                reviewSummaries.getOrDefault(
                                        post.getId(),
                                        new ReviewSummaryResponse(0.0, 0L, false, false)
                                )
                        ))
                ))
                .toList();
        return new GuestHouseAiDataResponse(items);
    }

    @Transactional(readOnly = true)
    public GuestHouseAiDataResponse.Item getActiveGuestHouseForAi(Long id) {
        GuestHousePost post = getGuestHousePostById(id);
        if (post.getStatus() != Status.ACTIVE) {
            throw new GuestHousePostException(GuestHousePostErrorCode.NOT_FOUND);
        }
        return new GuestHouseAiDataResponse.Item(
                post.getId(),
                GuestHousePostDetailsResponse.from(buildDetailsForAi(
                        post,
                        reviewService.createSummary(id, null)
                ))
        );
    }

    private GuestHousePostDetailsDTO buildDetailsForAi(
            GuestHousePost post,
            ReviewSummaryResponse reviewSummary
    ) {
        Long id = post.getId();
        return GuestHousePostDetailsDTO.from(
                post,
                getGuestHousePostImageUrlsByPostId(id),
                getAmenitiesByPostId(id),
                getPartiesWithImageUrlByPostId(id),
                getRoomsWithImageUrlByPostId(id),
                false,
                false,
                reviewSummary
        );
    }

    public RandomGuestHousePostsResponse getRandomGuestHousePosts(Region region) {
        List<GuestHousePost> guestHousePosts = guestHousePostRepository.findRandom(10, region);
        List<RandomGuestHousePostDto> dtos = guestHousePosts.stream()
                .map(this::createRandomDto)
                .toList();
        return new RandomGuestHousePostsResponse(dtos);
    }

    private RandomGuestHousePostDto createRandomDto(GuestHousePost guestHousePost) {
        GuestHousePostImage image = guestHousePostImageRepository.getFirstImageByGuestHousePostId(guestHousePost.getId());
        return RandomGuestHousePostDto.of(guestHousePost, image == null ? "" : image.getImageUrl());
    }

    @Transactional
    public Long create(GuestHouseCreateRequest request, Long userId) {
        userService.validateOwnerStatus(userId);
        GuestHousePost post = GuestHouseMapper.toPost(request, userId);
        guestHousePostRepository.save(post);
        Long postId = post.getId();

        List<GuestHousePostImage> postImages = ImageMapper.toGuestHousePostImages(request.imageUrls(), postId);
        guestHousePostImageRepository.saveAll(postImages);

        List<Amenity> amenities = AmenityMapper.toAmenities(request.amenities(), postId);
        amenityRepository.saveAll(amenities);

        saveParties(request.parties(), postId);
        saveRooms(request.rooms(), postId);
        publishIndexEvent(postId, AiIndexSyncAction.UPSERT);

        return postId;
    }

    private void saveParties(List<GuestHouseCreateRequest.Party> parties, Long postId) {
        parties
                .forEach(party -> {
                    Party partyEntity = PartyMapper.toParty(party, postId);
                    partyRepository.save(partyEntity);
                    List<PartyImage> partyImages = ImageMapper.toPartyImage(party.imageUrls(), partyEntity.getId());
                    partyImageRepository.saveAll(partyImages);
                });
    }

    private void saveRooms(List<GuestHouseCreateRequest.Room> rooms, Long postId) {
        rooms
                .forEach(room -> {
                    Room roomEntity = RoomMapper.toRoom(room, postId);
                    roomRepository.save(roomEntity);
                    List<RoomImage> roomImages = ImageMapper.toRoomImage(room.imageUrls(), roomEntity.getId());
                    roomImageRepository.saveAll(roomImages);
                });
    }

    @Transactional
    public void updateGuestHousePost(Long userId, Long guestHousePostId, GuestHouseCreateRequest request) {
        userService.validateOwnerStatus(userId);

        if (!existsByOwnerIdAndId(userId, guestHousePostId))
            throw new GuestHousePostException(GuestHousePostErrorCode.NOT_FOUND);

        GuestHousePost guestHousePost = getGuestHousePostById(guestHousePostId);
        GuestHouseCreateRequest.Location location = request.location();

        guestHousePost.update(
                request.guestHouseName(),
                request.region(),
                location.lotNumberAddress(),
                location.roadNameAddress(),
                GuestHouseMapper.createPoint(location.coordinates()),
                request.introduction(),
                request.moods(),
                GuestHouseMapper.createContact(request.contact()),
                request.ownerMessage()
        );

        deleteParties(guestHousePostId);
        deleteRooms(guestHousePostId);
        amenityRepository.deleteByGuestHousePostId(guestHousePostId);
        guestHousePostImageRepository.deleteByGuestHousePostId(guestHousePostId);

        guestHousePostImageRepository.saveAll(ImageMapper.toGuestHousePostImages(request.imageUrls(), guestHousePostId));
        amenityRepository.saveAll(AmenityMapper.toAmenities(request.amenities(), guestHousePostId));
        saveParties(request.parties(), guestHousePostId);
        saveRooms(request.rooms(), guestHousePostId);
        publishIndexEvent(guestHousePostId, AiIndexSyncAction.UPSERT);
    }

    @Transactional(readOnly = true)
    public GuestHousePostDetailsDTO getDetails(Long guestHousePostId, Long userId) {
        GuestHousePost guestHousePost = getGuestHousePostById(guestHousePostId);
        List<String> imageUrls = getGuestHousePostImageUrlsByPostId(guestHousePostId);
        List<Amenity> amenities = getAmenitiesByPostId(guestHousePostId);
        List<PartyWithImageUrlDTO> parties = getPartiesWithImageUrlByPostId(guestHousePostId);
        List<RoomWithImageUrlDTO> rooms = getRoomsWithImageUrlByPostId(guestHousePostId);
        ReviewSummaryResponse reviewSummary = reviewService.createSummary(guestHousePostId, userId);

        return GuestHousePostDetailsDTO.from(
                guestHousePost,
                imageUrls,
                amenities,
                parties,
                rooms,
                isWished(guestHousePostId, userId),
                userId != null && guestHousePost.getOwnerId().equals(userId),
                reviewSummary
        );
    }

    @Transactional(readOnly = true)
    public GuestHousePost getGuestHousePostById(Long guestHousePostId) {
        return guestHousePostRepository.findById(guestHousePostId)
                .orElseThrow(() -> new GuestHousePostException(GuestHousePostErrorCode.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<String> getGuestHousePostImageUrlsByPostId(Long guestHousePostId) {
        return guestHousePostImageRepository.findByGuestHousePostId(guestHousePostId)
                .stream()
                .sorted(Comparator.comparing(GuestHousePostImage::getIndex))
                .map(GuestHousePostImage::getImageUrl)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Amenity> getAmenitiesByPostId(Long guestHousePostId) {
        return amenityRepository.findByGuestHousePostId(guestHousePostId);
    }

    @Transactional(readOnly = true)
    public List<PartyWithImageUrlDTO> getPartiesWithImageUrlByPostId(Long guestHousePostId) {
        List<Party> parties = partyRepository.findByGuestHousePostId(guestHousePostId);

        return parties
                .stream()
                .map(party -> {
                    List<String> imageUrls = getPartyImageUrlsByPartyId(party.getId());
                    return PartyWithImageUrlDTO.from(party, imageUrls);
                })
                .toList();
    }

    private List<String> getPartyImageUrlsByPartyId(Long partyId) {
        return partyImageRepository.findByPartyId(partyId)
                .stream()
                .sorted(Comparator.comparing(PartyImage::getIndex))
                .map(PartyImage::getImageUrl)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RoomWithImageUrlDTO> getRoomsWithImageUrlByPostId(Long guestHousePostId) {
        List<Room> rooms = roomRepository.findByGuestHousePostId(guestHousePostId);

        return rooms
                .stream()
                .map(room -> {
                    List<String> imageUrls = getRoomImageUrlsByPartyId(room.getId());
                    return RoomWithImageUrlDTO.from(room, imageUrls);
                })
                .toList();
    }

    private List<String> getRoomImageUrlsByPartyId(Long roomId) {
        return roomImageRepository.findByRoomId(roomId)
                .stream()
                .sorted(Comparator.comparing(RoomImage::getIndex))
                .map(RoomImage::getImageUrl)
                .toList();
    }

    public OwnerGuestHousePostsResponse getOwnGuestHousePosts(Long userId) {
        List<GuestHousePost> guestHousePosts = guestHousePostRepository.findByOwnerId(userId);
        List<String> imageUrls = guestHousePosts.stream()
                .map(p -> guestHousePostImageRepository.getFirstImageByGuestHousePostId(p.getId()))
                .map(i -> i == null ? "" : i.getImageUrl())
                .toList();
        List<OwnerGuestHousePostDto> dtos = OwnerGuestHousePostDto.of(guestHousePosts, imageUrls);
        return new OwnerGuestHousePostsResponse(dtos);
    }

    @Transactional
    public void changeStatus(Status status, Long userId, Long guestHousePostId) {
        GuestHousePost guestHousePost = getGuestHousePostById(guestHousePostId);

        if (!existsByOwnerIdAndId(userId, guestHousePostId))
            throw new GuestHousePostException(GuestHousePostErrorCode.NOT_FOUND);

        guestHousePost.changeStatus(status);
        publishIndexEvent(
                guestHousePostId,
                status == Status.ACTIVE ? AiIndexSyncAction.UPSERT : AiIndexSyncAction.DELETE
        );
    }

    public boolean existsByOwnerIdAndId(Long userId, Long guestHousePostId) {
        return guestHousePostRepository.existsByOwnerIdAndId(userId, guestHousePostId);
    }

    @Transactional
    public void deleteGuestHousePost(Long userId, Long guestHousePostId) {
        if (!existsByOwnerIdAndId(userId, guestHousePostId))
            throw new GuestHousePostException(GuestHousePostErrorCode.NOT_FOUND);

        deleteParties(guestHousePostId);
        deleteRooms(guestHousePostId);
        amenityRepository.deleteByGuestHousePostId(guestHousePostId);
        guestHousePostImageRepository.deleteByGuestHousePostId(guestHousePostId);
        reviewService.deleteAllByGuestHousePostId(guestHousePostId);
        guestHousePostRepository.deleteById(guestHousePostId);
        publishIndexEvent(guestHousePostId, AiIndexSyncAction.DELETE);
    }

    private void publishIndexEvent(Long id, AiIndexSyncAction action) {
        eventPublisher.publishEvent(new AiIndexSyncEvent(AiIndexDomain.GUESTHOUSE, id, action));
    }

    private void deleteParties(Long guestHousePostId) {
        List<Party> parties = partyRepository.findByGuestHousePostId(guestHousePostId);
        for (Party party : parties) {
            partyImageRepository.deleteByPartyId(party.getId());
        }
        partyRepository.deleteByGuestHousePostId(guestHousePostId);
    }

    private void deleteRooms(Long guestHousePostId) {
        List<Room> rooms = roomRepository.findByGuestHousePostId(guestHousePostId);
        for (Room room : rooms) {
            roomImageRepository.deleteByRoomId(room.getId());
        }
        roomRepository.deleteByGuestHousePostId(guestHousePostId);
    }

}
