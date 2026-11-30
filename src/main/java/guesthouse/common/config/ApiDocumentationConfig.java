package guesthouse.common.config;

import guesthouse.common.annotation.UserId;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestHeader;
import java.util.*;

/** Spring MVC의 실제 인증 인자와 응답 스키마를 Swagger 설명·가상 예시에 연결한다. */
@Configuration
public class ApiDocumentationConfig {
    @Bean
    public OperationCustomizer authenticationDocumentation() {
        return (operation, handler) -> {
            UserId user = Arrays.stream(handler.getMethodParameters())
                    .map(p -> p.getParameterAnnotation(UserId.class)).filter(Objects::nonNull).findFirst().orElse(null);
            boolean internal = Arrays.stream(handler.getMethodParameters()).anyMatch(p -> {
                RequestHeader h = p.getParameterAnnotation(RequestHeader.class);
                return h != null && ("X-AI-Data-Key".equals(h.value()) || "X-AI-Data-Key".equals(h.name()));
            });
            operation.setSecurity(new ArrayList<>());
            String auth;
            if (internal) {
                auth = "내부 AI 동기화 전용. X-AI-Data-Key 헤더가 필요합니다. 앱에서 직접 호출하지 않습니다.";
            } else if (user != null) {
                operation.addSecurityItem(new SecurityRequirement().addList("jwtAuth"));
                if (!user.required()) operation.addSecurityItem(new SecurityRequirement());
                auth = user.required() ? "인증 필수: 로그인한 본인의 JWT를 사용합니다." : "인증 선택: 토큰 없이 호출할 수 있으며 로그인 시 사용자별 정보가 포함됩니다.";
                if (operation.getParameters() != null) operation.getParameters().removeIf(p -> "userId".equals(p.getName()));
                operation.getResponses().addApiResponse("401", error("인증 정보가 없거나 유효하지 않음", "INVALID_TOKEN", "유효하지 않는 토큰입니다."));
            } else auth = "공개 API: JWT가 필요하지 않습니다.";
            String description = operation.getDescription();
            operation.setDescription((description == null ? "" : description + "\n\n") + auth);
            if (operation.getSummary() == null) operation.setSummary(handler.getMethod().getName());
            if (operation.getTags() == null || operation.getTags().isEmpty()) operation.addTagsItem(handler.getBeanType().getSimpleName().replace("Controller", ""));
            operation.getResponses().putIfAbsent("400", error("요청 형식·필수값·타입 검증 실패. 도메인별 오류 코드는 소스의 ErrorCode를 참고하세요.", "BAD_REQUEST", "잘못된 요청입니다."));
            String method = handler.getMethod().getName();
            if ((handler.getBeanType().getSimpleName().equals("Oauth2Controller")) && (method.equals("login") || method.equals("loginWithGoogle"))) {
                operation.getResponses().remove("200");
                operation.getResponses().addApiResponse("302", new ApiResponse().description("Location 헤더의 geharbang 앱 딥링크로 이동"));
            }
            if (method.equals("withdraw") || (handler.getBeanType().getSimpleName().equals("AiChatController") && (method.equals("deleteConversation") || method.equals("reset")))) {
                operation.getResponses().remove("200");
                operation.getResponses().addApiResponse("204", new ApiResponse().description("처리 완료. 응답 본문 없음"));
            }
            if (method.equals("withdraw")) {
                operation.getResponses().addApiResponse("409", error("Apple 재로그인 필요", "APPLE_REAUTHENTICATION_REQUIRED", "Apple로 다시 로그인한 후 회원 탈퇴를 진행해 주세요."));
                operation.getResponses().addApiResponse("503", error("Apple 연결 해제 실패", "APPLE_TOKEN_REVOCATION_FAILED", "Apple 연결 해제에 실패했습니다. 잠시 후 다시 시도해 주세요."));
            }
            return operation;
        };
    }

    private ApiResponse error(String description, String code, String message) {
        return new ApiResponse().description(description).content(new Content().addMediaType("application/json",
                new MediaType().schema(new Schema<>().type("object").addProperty("errorCode", new Schema<>().type("string"))
                        .addProperty("errorMessage", new Schema<>().type("string")))
                        .example(Map.of("errorCode", code, "errorMessage", message))));
    }

    @Bean
    public OpenApiCustomizer schemaExamples() {
        return api -> {
            Map<String, Schema> schemas = api.getComponents().getSchemas();
            if (schemas == null) return;
            api.getPaths().values().forEach(path -> path.readOperations().forEach(operation -> {
                if (operation.getParameters() != null) operation.getParameters().forEach(parameter -> {
                    if (parameter.getExample() == null && parameter.getSchema() != null)
                        parameter.setExample(example(parameter.getSchema(), parameter.getName(), schemas, new HashSet<>()));
                });
                if (operation.getRequestBody() != null) fill(operation.getRequestBody().getContent(), schemas);
                operation.getResponses().values().forEach(response -> fill(response.getContent(), schemas));
            }));
        };
    }

    private void fill(Content content, Map<String, Schema> schemas) {
        if (content == null) return;
        content.forEach((type, media) -> {
            if (type.contains("json") && media.getExample() == null && media.getExamples() == null && media.getSchema() != null)
                media.setExample(example(media.getSchema(), "", schemas, new HashSet<>()));
        });
    }

    private Object example(Schema schema, String name, Map<String, Schema> schemas, Set<String> seen) {
        if (schema.getExample() != null) return schema.getExample();
        if (schema.get$ref() != null) {
            String ref = schema.get$ref().substring(schema.get$ref().lastIndexOf('/') + 1);
            if (!seen.add(ref) || !schemas.containsKey(ref)) return null;
            return example(schemas.get(ref), name, schemas, seen);
        }
        if (schema.getEnum() != null && !schema.getEnum().isEmpty()) return schema.getEnum().get(0);
        if (schema.getDefault() != null) return schema.getDefault();
        if (schema.getProperties() != null) {
            Map<String, Object> values = new LinkedHashMap<>();
            ((Map<String, Schema>) schema.getProperties()).forEach((key, value) -> values.put(key, example(value, key, schemas, new HashSet<>(seen))));
            return values;
        }
        if (schema.getItems() != null) return Collections.singletonList(example(schema.getItems(), name, schemas, new HashSet<>(seen)));
        String type = schema.getType();
        if ("boolean".equals(type)) return true;
        if ("integer".equals(type) || "number".equals(type)) {
            if (schema.getMinimum() != null) return schema.getMinimum();
            if (name.equals("pageNumber")) return 0;
            if (name.toLowerCase().contains("price") || name.toLowerCase().contains("fee")) return 30000;
            if (name.equals("rating") || name.equals("averageRating")) return 4;
            return 1;
        }
        if ("date".equals(schema.getFormat())) return "2000-01-01";
        if ("date-time".equals(schema.getFormat())) return "2026-11-30T12:00:00+09:00";
        if ("uuid".equals(schema.getFormat())) return "11111111-1111-4111-8111-111111111111";
        if (name.toLowerCase().contains("token") || name.equals("authorizationCode")) return "실제_인증_과정에서_발급된_값으로_교체";
        if (name.toLowerCase().endsWith("url")) return "/images/application/example.png";
        return switch (name) {
            case "message" -> "애월에서 조용한 게스트하우스를 추천해줘";
            case "sessionId" -> "11111111-1111-4111-8111-111111111111";
            case "phoneNumber" -> "010-0000-0000";
            case "name", "ownerName" -> "홍길동";
            case "guestHouseName" -> "제주 예시 게스트하우스";
            case "content", "selfIntroduction" -> "제주에서 여행자들과 교류하며 일하고 싶습니다.";
            case "query", "keyword" -> "애월";
            case "rawNonce" -> "매_로그인마다_생성한_암호학적_난수";
            case "id", "userId" -> "1";
            default -> name.isEmpty() ? "예시" : name + " 예시";
        };
    }
}
