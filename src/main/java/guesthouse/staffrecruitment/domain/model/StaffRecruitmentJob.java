package guesthouse.staffrecruitment.domain.model;

import guesthouse.common.domain.TimeEntity;
import guesthouse.staffrecruitment.domain.vo.WorkScheduleType;
import guesthouse.staffrecruitment.domain.vo.WorkType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalTime;

/**
 * 공고 업무 데이터를 저장하는 엔티티. 식별자와 저장 컬럼은 아래 매핑에 정의되어 있다.
 */
@Builder
@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class StaffRecruitmentJob extends TimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long staffRecruitmentId;

    private String name;
    private LocalTime startTime;
    private LocalTime endTime;
    private String job;

    @Enumerated(EnumType.STRING)
    private WorkType standard;
    private Integer workDays;
    private Integer restDays;

    @Enumerated(EnumType.STRING)
    private WorkScheduleType workScheduleType;

}
