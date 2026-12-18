package kh.edu.istad.common.scalar.controller;

import kh.edu.istad.common.scalar.config.ScalarProperties;
import kh.edu.istad.common.scalar.service.ScalarUiRenderer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(prefix = "istad.scalar", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ScalarMvcController {

    private final ScalarProperties properties;
    private final ScalarUiRenderer uiRenderer;

    public ScalarMvcController(ScalarProperties properties, ScalarUiRenderer uiRenderer) {
        this.properties = properties;
        this.uiRenderer = uiRenderer;
    }

    @GetMapping(value = "${istad.scalar.path:/scalar}", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> getScalarUi() {
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(uiRenderer.renderHtml(properties));
    }
}