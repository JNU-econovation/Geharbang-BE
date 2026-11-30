package guesthouse.staffrecruitment.dto;

import guesthouse.staffrecruitment.domain.model.StaffRecruitmentJob;
import guesthouse.staffrecruitment.domain.vo.WorkScheduleType;
import guesthouse.staffrecruitment.domain.vo.WorkType;
import lombok.Builder;

import java.time.LocalTime;

/**
 * 공고 업무 조회·전달에 필요한 값을 묶는다.
 */
@Builder
public record StaffRecruitmentJobDTO(
        Long id,
        String name,
        LocalTime startTIme,
        LocalTime endTime,
        String job,
        Integer workDays,
        Integer restDays,
        WorkType workType,
        WorkScheduleType weeklyWorkingDays
) {
    public static StaffRecruitmentJobDTO from(StaffRecruitmentJob job) {
        return StaffRecruitmentJobDTO.builder()
                .id(job.getId())
                .name(job.getName())
                .startTIme(job.getStartTime())
                .endTime(job.getEndTime())
                .job(job.getJob())
                .workDays(job.getWorkDays())
                .restDays(job.getRestDays())
                .workType(job.getStandard())
                .weeklyWorkingDays(job.getWorkScheduleType())
                .build();
    }
}
