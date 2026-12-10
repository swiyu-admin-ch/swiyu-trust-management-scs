package ch.admin.bj.swiyu.trust.management.modules.ui.infrastructure.web.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Tag(name = "FrontendSpaController", description = "Provides the SPA index entry file on all relevant ui paths.")
@Controller
@RequiredArgsConstructor
@Slf4j
public class FrontendSpaController {

    private static final ClassPathResource index = new ClassPathResource("/static/index.html");

    @GetMapping(path = { "", "/", "/ui", "/ui/**" })
    public ResponseEntity<Object> forwardAngularPaths() {
        return new ResponseEntity<>(index, HttpStatus.OK);
    }
}
