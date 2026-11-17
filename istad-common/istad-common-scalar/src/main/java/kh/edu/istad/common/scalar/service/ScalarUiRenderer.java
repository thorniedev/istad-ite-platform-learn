package kh.edu.istad.common.scalar.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import kh.edu.istad.common.scalar.config.ScalarProperties;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class ScalarUiRenderer {

    private final String template;
    private final ObjectMapper objectMapper;

    public ScalarUiRenderer() {
        this(new ObjectMapper());
    }
    public ScalarUiRenderer(ObjectMapper objectMapper) {
        this.objectMapper = (objectMapper != null) ? objectMapper : new ObjectMapper();
        this.template = loadTemplate();
    }

    private String loadTemplate() {
        try {
            ClassPathResource resource = new ClassPathResource("scalar/index.html");
            return new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            // Minimal fallback if resource file is not found
            return "<!doctype html><html><head><title>{{TITLE}}</title></head><body>"
                    + "<script id=\"api-reference\" type=\"application/json\" data-configuration='{{CONFIG_JSON}}'></script>"
                    + "<script src=\"https://cdn.jsdelivr.net/npm/@scalar/api-reference\"></script>"
                    + "</body></html>";
        }
    }

    public String renderHtml(ScalarProperties properties) {
        Map<String, Object> config = new HashMap<>();
        config.put("theme", properties.getTheme());
        config.put("layout", properties.getLayout());
        // Scalar expects 'sources' or 'url' directly at the root of config
        if (properties.getSources() != null && !properties.getSources().isEmpty()) {
            config.put("sources", properties.getSources());
        } else {
            config.put("url", properties.getUrl());
        }
        String jsonConfig = "{}";
        try {
            jsonConfig = objectMapper.writeValueAsString(config);
        } catch (JsonProcessingException ignored) {
        }
        return template
                .replace("{{TITLE}}", properties.getTitle())
                .replace("{{CONFIG_JSON}}", jsonConfig);
    }
}