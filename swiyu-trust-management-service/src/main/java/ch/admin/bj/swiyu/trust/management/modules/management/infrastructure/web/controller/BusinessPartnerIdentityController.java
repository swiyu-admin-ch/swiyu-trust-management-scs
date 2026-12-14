package ch.admin.bj.swiyu.trust.management.modules.management.infrastructure.web.controller;

import static ch.admin.bj.swiyu.trust.management.modules.common.auth.UserRole.Expressions.HAS_ROLE_EDITOR;
import static ch.admin.bj.swiyu.trust.management.modules.common.auth.UserRole.Expressions.HAS_ROLE_EDITOR_OR_READER;
import static ch.admin.bj.swiyu.trust.management.modules.common.security.SecurityContextSupport.getCurrentUserFullName;

import ch.admin.bj.swiyu.trust.management.modules.management.api.BusinessPartnerIdentityDto;
import ch.admin.bj.swiyu.trust.management.modules.management.api.BusinessPartnerIdentityFilterDto;
import ch.admin.bj.swiyu.trust.management.modules.management.api.UntrustIdentifierRequestDto;
import ch.admin.bj.swiyu.trust.management.modules.management.service.BusinessPartnerIdentityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springdoc.core.converters.models.PageableAsQueryParam;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.data.web.SortDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@AllArgsConstructor
@Tag(name = "BusinessPartnerIdentity")
@RestController
@RequestMapping("/ui-api/v1/business-partner-identity")
public class BusinessPartnerIdentityController {

    private final BusinessPartnerIdentityService businessPartnerIdentityService;

    @GetMapping("/")
    @PreAuthorize(HAS_ROLE_EDITOR_OR_READER)
    @Operation(summary = "Get a paginated list of business partner identity")
    @PageableAsQueryParam
    public PagedModel<BusinessPartnerIdentityDto> getBusinessPartnerIdentities(
        @ParameterObject BusinessPartnerIdentityFilterDto filters,
        @SortDefault(sort = "updatedAt", direction = Sort.Direction.DESC) @Parameter(
            hidden = true
        ) final Pageable pageable
    ) {
        return new PagedModel<>(this.businessPartnerIdentityService.getBusinessPartnerIdentities(filters, pageable));
    }

    @GetMapping("/{businessPartnerIdentityId}")
    @PreAuthorize(HAS_ROLE_EDITOR_OR_READER)
    @Operation(summary = "Get a business partner identity.")
    public BusinessPartnerIdentityDto getBusinessPartnerIdentity(
        @PathVariable @Valid @NotNull UUID businessPartnerIdentityId
    ) {
        return this.businessPartnerIdentityService.getBusinessPartnerIdentityDto(businessPartnerIdentityId);
    }

    @PostMapping("/{businessPartnerIdentityId}/activate")
    @PreAuthorize(HAS_ROLE_EDITOR)
    @Operation(summary = "Activate a business partner identity.")
    public void activateBusinessPartnerIdentity(@PathVariable @Valid @NotNull UUID businessPartnerIdentityId) {
        this.businessPartnerIdentityService.activate(businessPartnerIdentityId);
    }

    @PostMapping("/{businessPartnerIdentityId}/deactivate")
    @PreAuthorize(HAS_ROLE_EDITOR)
    @Operation(summary = "Deactivate a business partner identity.")
    public void deactivateBusinessPartnerIdentity(@PathVariable @Valid @NotNull UUID businessPartnerIdentityId) {
        this.businessPartnerIdentityService.deactivate(businessPartnerIdentityId);
    }

    @PostMapping("/{businessPartnerIdentityId}/untrust-identifier")
    @PreAuthorize(HAS_ROLE_EDITOR)
    @Operation(
        summary = "Remove the trust of one DID of a business partner identity.",
        description = "Revokes the trust statements of the DID in the Trust Registry and stops issuing them; the DID stays in the Base Registry. With its last trusted DID the business partner identity is deactivated."
    )
    public void untrustIdentifier(
        @PathVariable @Valid @NotNull UUID businessPartnerIdentityId,
        @RequestBody @Valid UntrustIdentifierRequestDto request
    ) {
        this.businessPartnerIdentityService.untrustIdentifier(
            businessPartnerIdentityId,
            request.identifier(),
            getCurrentUserFullName()
        );
    }

    @PostMapping("/{businessPartnerIdentityId}/untrust-all-identifiers")
    @PreAuthorize(HAS_ROLE_EDITOR)
    @Operation(
        summary = "Remove the trust of all DIDs of a business partner identity.",
        description = "Revokes all trust statements of the trusted DIDs in the Trust Registry and deactivates the business partner identity; the DIDs stay in the Base Registry, the protected verification and issuance authorizations stay stored."
    )
    public void untrustAllIdentifiers(@PathVariable @Valid @NotNull UUID businessPartnerIdentityId) {
        this.businessPartnerIdentityService.untrustAllIdentifiers(businessPartnerIdentityId, getCurrentUserFullName());
    }
}
