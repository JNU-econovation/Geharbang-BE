package guesthouse.application.domain.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 질문 답변 데이터를 저장하는 엔티티. 식별자와 저장 컬럼은 아래 매핑에 정의되어 있다.
 */
@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QuestionAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long applicationRecordId;

    @Column(nullable = false)
    private String question;

    @Column(nullable = false)
    private String content;

    public QuestionAnswer(Long applicationRecordId, String question, String content) {
        this.applicationRecordId = applicationRecordId;
        this.question = question;
        this.content = content;
    }
}
