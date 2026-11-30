package guesthouse.common.config;

import guesthouse.common.annotation.UserId;
import io.swagger.v3.oas.models.parameters.Parameter;
import org.springdoc.core.customizers.ParameterCustomizer;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;

/**
 * 서버가 JWT에서 계산하는 UserId 인자를 Swagger 입력에서 숨긴다. springdoc이 파라미터 모델을 만들지 않은 경우도 허용한다.
 */
@Component
public class UserIdParameterCustomizer implements ParameterCustomizer {

    @Override
    public Parameter customize(Parameter parameterModel, MethodParameter methodParameter) {
        if (parameterModel == null) return null;
        if (methodParameter.hasParameterAnnotation(UserId.class)) {
            parameterModel.setRequired(false);
            parameterModel.addExtension("x-hidden", true);
            return null;
        }
        return parameterModel;
    }
}
