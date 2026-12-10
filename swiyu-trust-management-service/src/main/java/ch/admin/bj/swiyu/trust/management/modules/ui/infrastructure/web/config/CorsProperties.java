package ch.admin.bj.swiyu.trust.management.modules.ui.infrastructure.web.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "cors")
public record CorsProperties(@Valid @NotNull @NotEmpty List<String> allowedOrigins) {}
