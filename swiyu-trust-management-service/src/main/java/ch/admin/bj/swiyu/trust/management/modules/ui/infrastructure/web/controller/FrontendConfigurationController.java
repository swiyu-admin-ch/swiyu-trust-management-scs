package ch.admin.bj.swiyu.trust.management.modules.ui.infrastructure.web.controller;

import ch.admin.bj.swiyu.trust.management.modules.common.config.OffboardingProperties;
import ch.admin.bj.swiyu.trust.management.modules.common.features.FeaturesProperties;
import ch.admin.bj.swiyu.trust.management.modules.ui.api.AppConfigDto;
import ch.admin.bj.swiyu.trust.management.modules.ui.api.AuthConfigDto;
import ch.admin.bj.swiyu.trust.management.modules.ui.api.FeatureTogglesDto;
import ch.admin.bj.swiyu.trust.management.modules.ui.infrastructure.web.config.FrontendProperties;
import io.swagger.v3.oas.annotations.ExternalDocumentation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.info.BuildProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(
    name = "FrontendConfiguration",
    description = "Serves configuration information for the frontend as specified by Quadrel-Services/QdAuth.",
    externalDocs = @ExternalDocumentation(
        url = "https://confluence.bit.admin.ch/display/DAZUIC/Integration+der+Qd-Auth+Library"
    )
)
@RestController
@RequestMapping("/ui-api/configuration")
@RequiredArgsConstructor
@Slf4j
public class FrontendConfigurationController {

    private final BuildProperties buildProperties;

    private final FrontendProperties frontendProperties;

    private final FeaturesProperties featuresProperties;

    private final OffboardingProperties offboardingProperties;

    @GetMapping("/")
    public @NonNull AppConfigDto getConfiguration() {
        var authProperties = frontendProperties.auth();

        return new AppConfigDto(
            frontendProperties.environment(),
            new AuthConfigDto(
                authProperties.issuer(),
                authProperties.useSilentRefresh(),
                authProperties.clientId(),
                authProperties.scope(),
                authProperties.responseType(),
                authProperties.requireHttps()
            ),
            buildProperties.getVersion(),
            new FeatureTogglesDto(featuresProperties.getEidartfe1571CompleteBpOffboarding()),
            offboardingProperties.hardDeleteDelay().toSeconds()
        );
    }
}
