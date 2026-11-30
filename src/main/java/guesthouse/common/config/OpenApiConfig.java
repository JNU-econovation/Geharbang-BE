package guesthouse.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 서버 공통 처리에 사용하는 OpenApiConfig.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        String jwtSchemeName = "jwtAuth";

        Components components = new Components()
                .addSecuritySchemes(jwtSchemeName, new SecurityScheme()
                        .name(jwtSchemeName)
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT"));

        return new OpenAPI()
                .servers(java.util.List.of(new io.swagger.v3.oas.models.servers.Server()
                        .url("/").description("Swagger와 같은 도메인")))
                .info(new Info()
                        .title("Geharbang API 명세서")
                        .version("v1.0.0")
                        .description("제주 게스트하우스·스텝 매칭 API. Authorize에는 Bearer 접두사 없이 access token을 입력합니다. "
                                + "공개·선택 인증·필수 인증은 각 작업 설명을 확인하세요. 예시는 가상 데이터이며 실제 토큰·개인정보가 아닙니다. "
                                + "목록의 pageNumber는 0부터 시작하며 숙소·공고 목록은 페이지당 10개입니다."))
                .components(components);
    }
}
