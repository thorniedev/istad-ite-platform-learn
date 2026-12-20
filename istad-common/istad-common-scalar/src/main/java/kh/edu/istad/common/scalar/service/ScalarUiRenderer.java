package kh.edu.istad.common.scalar.service;

import kh.edu.istad.common.scalar.config.ScalarProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ScalarUiRenderer {

    private static final Logger log = LoggerFactory.getLogger(ScalarUiRenderer.class);

    private static final String TEMPLATE_PATH = "scalar/index.html";
    private static final String FALLBACK_TEMPLATE =
            "<!doctype html><html lang=\"en\"><head><meta charset=\"utf-8\" />"
                    + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\" />"
                    + "<title>{{TITLE}}</title><style>body{margin:0;padding:0;}</style></head>"
                    + "<body><div id=\"api-reference\"></div>"
                    + "<script src=\"{{CDN_URL}}\"></script>"
                    + "<script>Scalar.createApiReference('#api-reference', {{CONFIG_JSON}});</script>"
                    + "</body></html>";

    private final String template;

    public ScalarUiRenderer() {
        this.template = loadTemplate();
    }

    private String loadTemplate() {
        ClassPathResource resource = new ClassPathResource(TEMPLATE_PATH);
        try (InputStream inputStream = resource.getInputStream()) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            log.warn("Could not load classpath resource '{}'; using fallback Scalar HTML template",
                    TEMPLATE_PATH, ex);
            return FALLBACK_TEMPLATE;
        }
    }

    public String renderHtml(ScalarProperties properties) {
        String safeTitle = escapeHtml(properties.getTitle());
        String safeCdnUrl = escapeHtml(properties.getCdnUrl());
        String safeConfigJson = buildConfigJson(properties);

        return template
                .replace("{{CONFIG_JSON}}", safeConfigJson)
                .replace("{{CDN_URL}}", safeCdnUrl)
                .replace("{{TITLE}}", safeTitle);
    }

    private static String buildConfigJson(ScalarProperties properties) {
        StringBuilder json = new StringBuilder();
        json.append('{');

        boolean hasField = false;
        if (hasText(properties.getTheme())) {
            hasField = appendStringField(json, "theme", properties.getTheme().trim(), hasField);
        }
        if (hasText(properties.getLayout())) {
            hasField = appendStringField(json, "layout", properties.getLayout().trim(), hasField);
        }

        List<ScalarProperties.ScalarSource> sources = properties.getSources();
        if (sources != null && !sources.isEmpty()) {
            if (hasField) {
                json.append(',');
            }
            json.append("\"sources\":[");
            boolean firstSource = true;
            for (ScalarProperties.ScalarSource source : sources) {
                if (source == null || !hasText(source.getUrl())) {
                    continue;
                }
                if (!firstSource) {
                    json.append(',');
                }
                firstSource = false;
                appendSourceJson(json, source);
            }
            json.append(']');
        } else if (hasText(properties.getUrl())) {
            appendStringField(json, "url", properties.getUrl().trim(), hasField);
        }

        json.append('}');
        return json.toString();
    }

    private static void appendSourceJson(StringBuilder json, ScalarProperties.ScalarSource source) {
        json.append('{');
        boolean hasField = false;
        if (hasText(source.getTitle())) {
            hasField = appendStringField(json, "title", source.getTitle().trim(), hasField);
        }
        hasField = appendStringField(json, "url", source.getUrl().trim(), hasField);
        if (hasText(source.getSlug())) {
            hasField = appendStringField(json, "slug", source.getSlug().trim(), hasField);
        }
        if (source.isDefault()) {
            if (hasField) {
                json.append(',');
            }
            json.append("\"default\":true");
        }
        json.append('}');
    }

    private static boolean appendStringField(StringBuilder json, String key, String value, boolean hasPrevious) {
        if (hasPrevious) {
            json.append(',');
        }
        json.append('"').append(escapeJson(key)).append("\":\"").append(escapeJson(value)).append('"');
        return true;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String escapeJson(String value) {
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '"' -> sb.append("\\\"");
                case '/' -> sb.append("\\/");
                case '<' -> sb.append("\\u003c");
                case '>' -> sb.append("\\u003e");
                case '&' -> sb.append("\\u0026");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }
}