package kh.edu.istad.common.scalar.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "istad.scalar")
public class ScalarProperties {

    private boolean enabled = true;
    private String path = "/scalar";
    private String title = "ISTAD Microservices API Reference";
    private String theme = "purple";
    private String layout = "modern";
    private String url = "/v3/api-docs";
    private List<ScalarSource> sources = new ArrayList<>();

    public static class ScalarSource {
        private String title;
        private String url;
        private String slug;
        private boolean isDefault;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
        public String getSlug() { return slug; }
        public void setSlug(String slug) { this.slug = slug; }
        public boolean isDefault() { return isDefault; }
        public void setDefault(boolean isDefault) { this.isDefault = isDefault; }
    }

    // Getters and Setters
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
    public List<ScalarSource> getSources() { return sources; }
    public void setSources(List<ScalarSource> sources) { this.sources = sources; }
}