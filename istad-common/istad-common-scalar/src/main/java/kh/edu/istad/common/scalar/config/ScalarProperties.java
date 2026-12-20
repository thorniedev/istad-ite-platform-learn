package kh.edu.istad.common.scalar.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

@Validated
@ConfigurationProperties(prefix = "istad.scalar")
public class ScalarProperties {

    private static final String DEFAULT_CDN_URL =
            "https://cdn.jsdelivr.net/npm/@scalar/api-reference@1.88.0/dist/browser/standalone.min.js";

    private boolean enabled = true;

    @NotBlank(message = "scalar path must not be blank")
    @Pattern(regexp = "^/.*", message = "scalar path must start with '/'")
    private String path = "/scalar";

    @NotBlank(message = "scalar title must not be blank")
    private String title = "ISTAD Microservices API Reference";

    private String theme = "purple";
    private String layout = "modern";
    private String url = "/v3/api-docs";

    @NotBlank(message = "scalar cdn-url must not be blank")
    @Pattern(regexp = "^(https?://|/).*", message = "scalar cdn-url must be an HTTP(S) URL or relative path")
    private String cdnUrl = DEFAULT_CDN_URL;

    @Valid
    private List<ScalarSource> sources = new ArrayList<>();

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }
    public String getLayout() { return layout; }
    public void setLayout(String layout) { this.layout = layout; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getCdnUrl() { return cdnUrl; }
    public void setCdnUrl(String cdnUrl) { this.cdnUrl = cdnUrl; }
    public List<ScalarSource> getSources() { return sources; }
    public void setSources(List<ScalarSource> sources) { this.sources = sources; }

    public static class ScalarSource {

        @NotBlank(message = "source title must not be blank")
        private String title;

        @NotBlank(message = "source url must not be blank")
        private String url;

        private String slug;
        private boolean defaultSource;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
        public String getSlug() { return slug; }
        public void setSlug(String slug) { this.slug = slug; }
        public boolean isDefault() { return defaultSource; }
        public void setDefault(boolean defaultSource) { this.defaultSource = defaultSource; }
    }
}