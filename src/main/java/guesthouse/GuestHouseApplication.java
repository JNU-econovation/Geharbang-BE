package guesthouse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 백엔드 실행 진입점. JPA 생성·수정 시각 기록과 비동기 작업을 활성화한다.
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableAsync
public class GuestHouseApplication {

    public static void main(String[] args) {
        SpringApplication.run(GuestHouseApplication.class, args);
    }

}
