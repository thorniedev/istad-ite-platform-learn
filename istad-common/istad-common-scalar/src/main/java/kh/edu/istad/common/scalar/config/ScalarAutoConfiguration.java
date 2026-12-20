package kh.edu.istad.common.scalar.config;

import kh.edu.istad.common.scalar.controller.ScalarMvcController;
import kh.edu.istad.common.scalar.controller.ScalarWebFluxController;
import kh.edu.istad.common.scalar.service.ScalarUiRenderer;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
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
    public ScalarUiRenderer scalarUiRenderer() {
        return new ScalarUiRenderer();
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnClass(name = "org.springframework.web.servlet.DispatcherServlet")
    static class ScalarMvcConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public ScalarMvcController scalarMvcController(ScalarProperties properties, ScalarUiRenderer uiRenderer) {
            return new ScalarMvcController(properties, uiRenderer);
        }
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.REACTIVE)
    @ConditionalOnClass(name = {
            "org.springframework.web.reactive.DispatcherHandler",
            "reactor.core.publisher.Mono"
    })
    static class ScalarWebFluxConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public ScalarWebFluxController scalarWebFluxController(ScalarProperties properties, ScalarUiRenderer uiRenderer) {
            return new ScalarWebFluxController(properties, uiRenderer);
        }
    }
}