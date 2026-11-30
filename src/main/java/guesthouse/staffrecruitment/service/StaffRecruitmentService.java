package guesthouse.staffrecruitment.service;

import guesthouse.ai.AiIndexDomain;
import guesthouse.ai.AiIndexSyncAction;
import guesthouse.ai.AiIndexSyncEvent;
import guesthouse.staffrecruitment.domain.model.StaffRecruitment;
import guesthouse.staffrecruitment.domain.model.StaffRecruitmentImage;
import guesthouse.staffrecruitment.domain.model.StaffRecruitmentJob;
import guesthouse.staffrecruitment.domain.model.StaffRecruitmentQuestion;
import guesthouse.staffrecruitment.domain.vo.Region;
import guesthouse.staffrecruitment.domain.vo.StaffRecruitmentFilter;
import guesthouse.staffrecruitment.domain.vo.StaffRecruitmentImageType;
import guesthouse.staffrecruitment.domain.vo.Status;
import guesthouse.staffrecruitment.dto.StaffRecruitmentDetailsDTO;
import guesthouse.staffrecruitment.dto.request.StaffRecruitmentCreateRequest;
import guesthouse.staffrecruitment.dto.response.*;
import guesthouse.staffrecruitment.exception.StaffRecruitmentErrorCode;
import guesthouse.staffrecruitment.exception.StaffRecruitmentException;
import guesthouse.staffrecruitment.random.RandomStaffRecruitmentPostDto;
import guesthouse.staffrecruitment.random.RandomStaffRecruitmentPostsResponse;
import guesthouse.staffrecruitment.repository.StaffRecruitmentImageRepository;
import guesthouse.staffrecruitment.repository.StaffRecruitmentJobRepository;
import guesthouse.staffrecruitment.repository.StaffRecruitmentQuestionsRepository;
import guesthouse.staffrecruitment.repository.StaffRecruitmentRepository;
import guesthouse.review.service.ReviewService;
import guesthouse.review.dto.response.ReviewSummaryResponse;
import guesthouse.user.domain.model.User;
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
 * 스텝 공고의 조회·변경을 처리하고 필요한 저장소와 외부 기능을 호출한다.
 */
@Service
@RequiredArgsConstructor
public class StaffRecruitmentService {

    private final WishService wishService;
    private final StaffRecruitmentRepository staffRecruitmentRepository;
    private final StaffRecruitmentJobRepository staffRecruitmentJobRepository;
    private final StaffRecruitmentImageRepository staffRecruitmentImageRepository;
    private final StaffRecruitmentQuestionsRepository staffRecruitmentQuestionsRepository;
    private final UserService userService;
    private final ReviewService reviewService;
    private final ApplicationEventPublisher eventPublisher;


    @Transactional
    public StaffRecruitmentDetailsDTO getDetails(Long id, Long userId) {
        StaffRecruitment recruitment = getStaffRecruitmentById(id);
        List<StaffRecruitmentJob> jobs = getJobsByRecruitmentId(id);
        List<String> representativeImages = getRepresentativeImageUrls(id);
        List<String> contentImages = getContentImageUrls(id);
        Boolean isWished = isWished(id, userId);

        recruitment.plusViewCount();
        boolean isMine = userId != null && recruitment.getOwnerId().equals(userId);
        return StaffRecruitmentDetailsDTO.from(
                recruitment, jobs, representativeImages, contentImages, isWished, isMine
        );
    }

    @Transactional(readOnly = true)
    public StaffRecruitmentAiDataResponse getActiveRecruitmentsForAi() {
        List<StaffRecruitment> activeRecruitments = staffRecruitmentRepository
                .findByStatusOrderByIdDesc(Status.ACTIVE);
        Map<Long, ReviewSummaryResponse> reviewSummaries = reviewService.createStaffRecruitmentSummaries(
                activeRecruitments.stream().map(StaffRecruitment::getId).toList()
        );
        List<StaffRecruitmentAiDataResponse.Item> items = activeRecruitments
                .stream()
                .map(recruitment -> {
                    ReviewSummaryResponse summary = reviewSummaries.getOrDefault(
                            recruitment.getId(),
                            new ReviewSummaryResponse(0.0, 0L, false, false)
                    );
                    return new StaffRecruitmentAiDataResponse.Item(
                            recruitment.getId(),
                            StaffRecruitmentDetailsResponse.from(buildDetails(recruitment, false)),
                            summary.averageRating(),
                            summary.reviewCount()
                    );
                })
                .toList();

        return new StaffRecruitmentAiDataResponse(items);
    }

    @Transactional(readOnly = true)
    public StaffRecruitmentAiDataResponse.Item getActiveRecruitmentForAi(Long id) {
        StaffRecruitment recruitment = getStaffRecruitmentById(id);
        if (recruitment.getStatus() != Status.ACTIVE) {
            throw new StaffRecruitmentException(StaffRecruitmentErrorCode.NOT_FOUND);
        }
        ReviewSummaryResponse summary = reviewService.createStaffRecruitmentSummary(id, null);
        return new StaffRecruitmentAiDataResponse.Item(
                recruitment.getId(),
                StaffRecruitmentDetailsResponse.from(buildDetails(recruitment, false)),
                summary.averageRating(),
                summary.reviewCount()
        );
    }

    private StaffRecruitmentDetailsDTO buildDetails(StaffRecruitment recruitment, boolean isWished) {
        Long id = recruitment.getId();
        return StaffRecruitmentDetailsDTO.from(
                recruitment,
                getJobsByRecruitmentId(id),
                getRepresentativeImageUrls(id),
                getContentImageUrls(id),
                isWished,
                false
        );
    }

    private Boolean isWished(Long staffRecruitmentId, Long userId) {
        if (isGuest(userId))
            return false;

        return wishService.isWished(userId, staffRecruitmentId);
    }

    private boolean isGuest(Long userId) {
        return userId == null;
    }

    @Transactional(readOnly = true)
    public List<StaffRecruitmentMapPostDto> getStaffRecruitmentMapPosts(Long userId) {
        return staffRecruitmentRepository.findByStatusOrderByIdDesc(Status.ACTIVE)
                .stream()
                .map(recruitment -> StaffRecruitmentMapPostDto.of(
                        recruitment,
                        getRepresentativeImageUrls(recruitment.getId()),
                        isWished(recruitment.getId(), userId)
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public StaffRecruitment getStaffRecruitmentById(Long id) {
        return staffRecruitmentRepository.findById(id)
                .orElseThrow(() -> new StaffRecruitmentException(StaffRecruitmentErrorCode.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<StaffRecruitmentJob> getJobsByRecruitmentId(Long id) {
        return staffRecruitmentJobRepository.findJobsByStaffRecruitmentId(id);
    }

    @Transactional(readOnly = true)
    public List<String> getRepresentativeImageUrls(Long recruitmentId) {
        return staffRecruitmentImageRepository.findByStaffRecruitmentIdAndType(recruitmentId, StaffRecruitmentImageType.대표이미지)
                .stream()
                .sorted(Comparator.comparing(StaffRecruitmentImage::getIndex))
                .map(StaffRecruitmentImage::getImageUrl)
                .toList();
    }

    @Transactional(readOnly = true)
    public String getFirstRepresentativeImageUrls(Long recruitmentId) {
        StaffRecruitmentImage image = staffRecruitmentImageRepository.getRepresentativeImageByStaffRecruitmentId(recruitmentId);
        return image == null ? "" : image.getImageUrl();
    }

    @Transactional(readOnly = true)
    public List<String> getContentImageUrls(Long recruitmentId) {
        return staffRecruitmentImageRepository.findByStaffRecruitmentIdAndType(recruitmentId, StaffRecruitmentImageType.내용이미지)
                .stream()
                .sorted(Comparator.comparing(StaffRecruitmentImage::getIndex))
                .map(StaffRecruitmentImage::getImageUrl)
                .toList();
    }

    @Transactional(readOnly = true)
    public QuestionResponse getQuestions(Long userId, Long recruitmentId) {
        StaffRecruitment staffRecruitment = getStaffRecruitmentById(recruitmentId);
        List<StaffRecruitmentQuestion> questions = staffRecruitmentQuestionsRepository.findAllByStaffRecruitmentId(staffRecruitment.getId());
        StaffRecruitmentImage image = staffRecruitmentImageRepository.getRepresentativeImageByStaffRecruitmentId(staffRecruitment.getId());
        User user = userService.findById(userId);
        return QuestionResponse.of(
                staffRecruitment,
                image == null ? "" : image.getImageUrl(),
                user.getPersonalInfo().getName(),
                user.getProfileImageUrl(),
                questions
        );
    }


    @Transactional(readOnly = true)
    public StaffRecruitmentPostsResponse getStaffRecruitments(Long userId, int pageNumber, StaffRecruitmentFilter filter) {
        Pageable pageable = PageRequest.of(pageNumber, 10);
        List<StaffRecruitment> staffRecruitments = staffRecruitmentRepository.searchByFilter(pageable, filter);

        List<StaffRecruitmentPostDto> DTOs = staffRecruitments.stream()
                .map(staffRecruitment -> createDTO(staffRecruitment, userId))
                .toList();
        return new StaffRecruitmentPostsResponse(DTOs);

    }

    private StaffRecruitmentPostDto createDTO(StaffRecruitment staffRecruitment, Long userId) {
        StaffRecruitmentImage image = staffRecruitmentImageRepository.getRepresentativeImageByStaffRecruitmentId(staffRecruitment.getId());
        return StaffRecruitmentPostDto.of(
                staffRecruitment,
                isWished(staffRecruitment.getId(), userId),
                image == null ? "" : image.getImageUrl()
        );
    }

    public StaffRecruitmentQuestion getStaffRecruitmentQuestion(Long staffRecruitmentQuestionId, Long staffRecruitmentId) {
        return staffRecruitmentQuestionsRepository.findByIdAndStaffRecruitmentId(staffRecruitmentQuestionId, staffRecruitmentId)
                .orElseThrow(() -> new StaffRecruitmentException(StaffRecruitmentErrorCode.NOT_FOUND_QUESTION));
    }

    public Boolean hasQuestion(Long recruitmentId) {
        return staffRecruitmentQuestionsRepository.existsByStaffRecruitmentId(recruitmentId);
    }

    public RandomStaffRecruitmentPostsResponse getRandomStaffRecruitments(Region region) {
        List<StaffRecruitment> staffRecruitments = staffRecruitmentRepository.findRandom(10, region);
        List<RandomStaffRecruitmentPostDto> DTOs = staffRecruitments.stream()
                .map(this::createRandomDTO)
                .toList();
        return new RandomStaffRecruitmentPostsResponse(DTOs);
    }

    private RandomStaffRecruitmentPostDto createRandomDTO(StaffRecruitment staffRecruitment) {
        StaffRecruitmentImage image = staffRecruitmentImageRepository.getRepresentativeImageByStaffRecruitmentId(staffRecruitment.getId());
        return RandomStaffRecruitmentPostDto.of(staffRecruitment, image == null ? "" : image.getImageUrl());
    }

    @Transactional
    public Long createStaffRecruitment(Long userId, StaffRecruitmentCreateRequest request) {
        userService.validateOwnerStatus(userId);
        StaffRecruitment staffRecruitment = StaffRecruitmentMapper.from(request, userId);
        staffRecruitmentRepository.save(staffRecruitment);

        List<StaffRecruitmentJob> jobs = StaffRecruitmentJobMapper.from(request, staffRecruitment.getId());
        staffRecruitmentJobRepository.saveAll(jobs);

        List<StaffRecruitmentQuestion> questions = StaffRecruitmentQuestionMapper.from(request, staffRecruitment.getId());
        staffRecruitmentQuestionsRepository.saveAll(questions);

        List<StaffRecruitmentImage> images = StaffRecruitmentImageMapper.from(request, staffRecruitment.getId());
        staffRecruitmentImageRepository.saveAll(images);
        publishIndexEvent(staffRecruitment.getId(), AiIndexSyncAction.UPSERT);

        return staffRecruitment.getId();
    }

    @Transactional
    public void updateStaffRecruitment(Long userId, Long staffRecruitmentId, StaffRecruitmentCreateRequest request) {
        userService.validateOwnerStatus(userId);

        if (!existsByOwnerIdAndId(userId, staffRecruitmentId))
            throw new StaffRecruitmentException(StaffRecruitmentErrorCode.NOT_FOUND);

        StaffRecruitment staffRecruitment = getStaffRecruitmentById(staffRecruitmentId);

        StaffRecruitmentCreateRequest.Location location = request.location();
        StaffRecruitmentCreateRequest.WorkingInformation workingInformation = request.workingInformation();

        staffRecruitment.update(
                request.title(),
                request.guestHouseName(),
                request.region(),
                location.lotNumberAddress(),
                location.roadNameAddress(),
                StaffRecruitmentMapper.createPoint(location.coordinates()),
                workingInformation.startDate(),
                workingInformation.workingPeriod(),
                request.introduction().content(),
                StaffRecruitmentMapper.createFeature(request.feature()),
                StaffRecruitmentMapper.createContact(request.contact()),
                request.ownerMessage()
        );

        staffRecruitmentJobRepository.deleteByStaffRecruitmentId(staffRecruitmentId);
        staffRecruitmentImageRepository.deleteByStaffRecruitmentId(staffRecruitmentId);
        staffRecruitmentQuestionsRepository.deleteByStaffRecruitmentId(staffRecruitmentId);

        staffRecruitmentJobRepository.saveAll(StaffRecruitmentJobMapper.from(request, staffRecruitmentId));
        staffRecruitmentImageRepository.saveAll(StaffRecruitmentImageMapper.from(request, staffRecruitmentId));
        staffRecruitmentQuestionsRepository.saveAll(StaffRecruitmentQuestionMapper.from(request, staffRecruitmentId));
        publishIndexEvent(staffRecruitmentId, AiIndexSyncAction.UPSERT);
    }

    public OwnerStaffRecruitmentPostsResponse getOwnStaffRecruitmentPosts(Long userId) {
        List<StaffRecruitment> staffRecruitments = staffRecruitmentRepository.findByOwnerId(userId);
        List<String> imageUrls = staffRecruitments.stream()
                .map(s -> staffRecruitmentImageRepository.getRepresentativeImageByStaffRecruitmentId(s.getId()))
                .map(image -> image == null ? "" : image.getImageUrl())
                .toList();
        List<OwnerStaffRecruitmentPostDto> dtos = OwnerStaffRecruitmentPostDto.of(staffRecruitments, imageUrls);
        return new OwnerStaffRecruitmentPostsResponse(dtos);
    }


    @Transactional
    public void changeStatus(Status status, Long userId, Long staffRecruitmentId) {
        StaffRecruitment staffRecruitment = getStaffRecruitmentById(staffRecruitmentId);

        if (!existsByOwnerIdAndId(userId, staffRecruitmentId))
            throw new StaffRecruitmentException(StaffRecruitmentErrorCode.NOT_FOUND);

        staffRecruitment.changeStatus(status);
        publishIndexEvent(
                staffRecruitmentId,
                status == Status.ACTIVE ? AiIndexSyncAction.UPSERT : AiIndexSyncAction.DELETE
        );
    }

    public boolean existsByOwnerIdAndId(Long userId, Long staffRecruitmentId) {
        return staffRecruitmentRepository.existsByOwnerIdAndId(userId, staffRecruitmentId);
    }

    @Transactional
    public void deleteStaffRecruitment(Long userId, Long staffRecruitmentId) {
        if (!existsByOwnerIdAndId(userId, staffRecruitmentId))
            throw new StaffRecruitmentException(StaffRecruitmentErrorCode.NOT_FOUND);

        reviewService.deleteAllByStaffRecruitmentId(staffRecruitmentId);
        staffRecruitmentRepository.deleteById(staffRecruitmentId);
        staffRecruitmentQuestionsRepository.deleteByStaffRecruitmentId(staffRecruitmentId);
        staffRecruitmentImageRepository.deleteByStaffRecruitmentId(staffRecruitmentId);
        staffRecruitmentJobRepository.deleteByStaffRecruitmentId(staffRecruitmentId);
        publishIndexEvent(staffRecruitmentId, AiIndexSyncAction.DELETE);
    }

    private void publishIndexEvent(Long id, AiIndexSyncAction action) {
        eventPublisher.publishEvent(new AiIndexSyncEvent(AiIndexDomain.STAFF_RECRUITMENT, id, action));
    }
}
