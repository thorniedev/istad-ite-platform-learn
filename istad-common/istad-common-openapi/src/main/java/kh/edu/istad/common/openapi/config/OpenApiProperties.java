package kh.edu.istad.common.openapi.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

@Validated
@ConfigurationProperties(prefix = "istad.openapi")
public class OpenApiProperties {

    private boolean enabled = true;
    private String title;
    private String version = "1.0.0";
    private String description = "ISTAD Platform Microservice API Documentation";

    @Valid
    private ContactProperties contact = new ContactProperties();

    @Valid
    private LicenseProperties license = new LicenseProperties();

    @Valid
    private List<ServerProperties> servers = new ArrayList<>();

    @Valid
    private SecurityProperties security = new SecurityProperties();

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public ContactProperties getContact() { return contact; }
    public void setContact(ContactProperties contact) { this.contact = contact; }
    public LicenseProperties getLicense() { return license; }
    public void setLicense(LicenseProperties license) { this.license = license; }
    public List<ServerProperties> getServers() { return servers; }
    public void setServers(List<ServerProperties> servers) { this.servers = servers; }
    public SecurityProperties getSecurity() { return security; }
    public void setSecurity(SecurityProperties security) { this.security = security; }

    public static class ContactProperties {
        private String name = "ISTAD Team";
        private String email = "dev@istad.edu.kh";
        private String url;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
    }

    public static class LicenseProperties {
        private String name = "MIT License";
        private String url;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
    }

    public static class ServerProperties {
        @NotBlank(message = "server url must not be blank")
        private String url;
        private String description;

        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class SecurityProperties {
        private boolean enabled = true;
        private String schemeName = "bearerAuth";
        private String description = "JWT Bearer Token";

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getSchemeName() { return schemeName; }
        public void setSchemeName(String schemeName) { this.schemeName = schemeName; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }
}