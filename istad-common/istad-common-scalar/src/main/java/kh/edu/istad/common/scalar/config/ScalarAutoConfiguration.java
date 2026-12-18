package kh.edu.istad.common.scalar.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import kh.edu.istad.common.scalar.controller.ScalarMvcController;
import kh.edu.istad.common.scalar.controller.ScalarWebFluxController;
import kh.edu.istad.common.scalar.service.ScalarUiRenderer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@AutoConfiguration
@EnableConfigurationProperties(ScalarProperties.class)
@ConditionalOnProperty(prefix = "istad.scalar", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ScalarAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ScalarUiRenderer scalarUiRenderer(ObjectProvider<ObjectMapper> objectMapperProvider) {
        ObjectMapper mapper = objectMapperProvider.getIfAvailable(ObjectMapper::new);
        return new ScalarUiRenderer(mapper);
    }

    // ==========================================
    // 1. WebMVC (Servlet) - business-service, etc.
    // ==========================================
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    static class ScalarMvcConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public ScalarMvcController scalarMvcController(ScalarProperties properties, ScalarUiRenderer uiRenderer) {
            return new ScalarMvcController(properties, uiRenderer);
        }
    }

    // ==========================================
    // 2. WebFlux (Reactive) - gateway, order-service, etc.
    // ==========================================
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.REACTIVE)
    static class ScalarWebFluxConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public ScalarWebFluxController scalarWebFluxController(ScalarProperties properties, ScalarUiRenderer uiRenderer) {
            return new ScalarWebFluxController(properties, uiRenderer);
        }
    }

    // Default OpenAPI info bean
    @Bean
    @ConditionalOnMissingBean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ISTAD Microservices API")
                        .version("1.0.0")
                        .description("ISTAD Platform Microservices Endpoints")
                        .contact(new Contact().name("ISTAD Team").email("dev@istad.edu.kh"))
                        .license(new License().name("MIT License")));
    }
}