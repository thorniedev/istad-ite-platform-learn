package kh.edu.istad.common.openapi.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@AutoConfiguration
@ConditionalOnClass(OpenAPI.class)
@EnableConfigurationProperties(OpenApiProperties.class)
@ConditionalOnProperty(prefix = "istad.openapi", name = "enabled", havingValue = "true", matchIfMissing = true)
public class CommonOpenApiAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public OpenAPI istadOpenAPI(OpenApiProperties properties, Environment environment) {
        String title = resolveTitle(properties, environment);

        Info info = new Info()
                .title(title)
                .version(properties.getVersion())
                .description(properties.getDescription());

        Contact contact = buildContact(properties.getContact());
        if (contact != null) {
            info.contact(contact);
        }

        License license = buildLicense(properties.getLicense());
        if (license != null) {
            info.license(license);
        }

        OpenAPI openAPI = new OpenAPI().info(info);

        List<Server> servers = buildServers(properties.getServers());
        if (!servers.isEmpty()) {
            openAPI.servers(servers);
        }

        OpenApiProperties.SecurityProperties security = properties.getSecurity();
        if (security != null && security.isEnabled() && StringUtils.hasText(security.getSchemeName())) {
            String schemeName = security.getSchemeName().trim();
            SecurityScheme bearerScheme = new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description(security.getDescription());

            openAPI.addSecurityItem(new SecurityRequirement().addList(schemeName))
                    .components(new Components().addSecuritySchemes(schemeName, bearerScheme));
        }

        return openAPI;
    }

    private static String resolveTitle(OpenApiProperties properties, Environment environment) {
        if (StringUtils.hasText(properties.getTitle())) {
            return properties.getTitle().trim();
        }
        String appName = environment.getProperty("spring.application.name");
        return StringUtils.hasText(appName) ? appName.trim() + " API" : "ISTAD Microservice API";
    }

    private static Contact buildContact(OpenApiProperties.ContactProperties props) {
        if (props == null) {
            return null;
        }
        boolean hasAny = StringUtils.hasText(props.getName())
                || StringUtils.hasText(props.getEmail())
                || StringUtils.hasText(props.getUrl());
        if (!hasAny) {
            return null;
        }
        Contact contact = new Contact();
        if (StringUtils.hasText(props.getName())) {
            contact.name(props.getName().trim());
        }
        if (StringUtils.hasText(props.getEmail())) {
            contact.email(props.getEmail().trim());
        }
        if (StringUtils.hasText(props.getUrl())) {
            contact.url(props.getUrl().trim());
        }
        return contact;
    }

    private static License buildLicense(OpenApiProperties.LicenseProperties props) {
        if (props == null || !StringUtils.hasText(props.getName())) {
            return null;
        }
        License license = new License().name(props.getName().trim());
        if (StringUtils.hasText(props.getUrl())) {
            license.url(props.getUrl().trim());
        }
        return license;
    }

    private static List<Server> buildServers(List<OpenApiProperties.ServerProperties> serverProps) {
        List<Server> result = new ArrayList<>();
        if (serverProps == null) {
            return result;
        }
        for (OpenApiProperties.ServerProperties item : serverProps) {
            if (item == null || !StringUtils.hasText(item.getUrl())) {
                continue;
            }
            Server server = new Server().url(item.getUrl().trim());
            if (StringUtils.hasText(item.getDescription())) {
                server.description(item.getDescription().trim());
            }
            result.add(server);
        }
        return result;
    }
}