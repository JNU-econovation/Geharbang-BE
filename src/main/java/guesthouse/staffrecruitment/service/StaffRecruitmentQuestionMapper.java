package guesthouse.staffrecruitment.service;

import guesthouse.staffrecruitment.domain.model.StaffRecruitmentQuestion;
import guesthouse.staffrecruitment.dto.request.StaffRecruitmentCreateRequest;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * 공고 질문 데이터를 다른 계층의 입력·응답 형태로 변환한다.
 */
public final class StaffRecruitmentQuestionMapper {

    private StaffRecruitmentQuestionMapper() {

    }

    public static List<StaffRecruitmentQuestion> from(StaffRecruitmentCreateRequest request, Long staffRecruitmentId) {
        return Optional.ofNullable(request.questions())
                .orElseGet(Collections::emptyList)
                .stream()
                .map(question -> createQuestion(staffRecruitmentId, question))
                .toList();
    }

    private static StaffRecruitmentQuestion createQuestion(Long staffRecruitmentId, String question) {
        return StaffRecruitmentQuestion.builder()
                .staffRecruitmentId(staffRecruitmentId)
                .content(question)
                .build();
    }
}
