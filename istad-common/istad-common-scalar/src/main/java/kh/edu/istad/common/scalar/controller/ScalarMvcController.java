package kh.edu.istad.common.scalar.controller;

import kh.edu.istad.common.scalar.config.ScalarProperties;
import kh.edu.istad.common.scalar.service.ScalarUiRenderer;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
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