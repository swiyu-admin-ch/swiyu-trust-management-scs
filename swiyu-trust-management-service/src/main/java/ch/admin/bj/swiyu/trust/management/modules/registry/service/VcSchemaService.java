package ch.admin.bj.swiyu.trust.management.modules.registry.service;

import static ch.admin.bj.swiyu.trust.management.modules.common.persistence.TransactionManagerNames.REGISTRY_TRANSACTION_MANAGER;

import ch.admin.bj.swiyu.trust.management.modules.common.exception.VcSchemaAlreadyExistsException;
import ch.admin.bj.swiyu.trust.management.modules.common.exception.VcSchemaPublicationFailedException;
import ch.admin.bj.swiyu.trust.management.modules.common.exception.VcSchemaUrlValidationFailedException;
import ch.admin.bj.swiyu.trust.management.modules.common.registry.VcSchemaUrlValidator;
import ch.admin.bj.swiyu.trust.management.modules.registry.api.VcSchemaDto;
import ch.admin.bj.swiyu.trust.management.modules.registry.api.VcSchemaStatusDto;
import ch.admin.bj.swiyu.trust.management.modules.registry.domain.VcSchema;
import ch.admin.bj.swiyu.trust.management.modules.registry.domain.VcSchemaRepository;
import java.util.Optional;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Service
@AllArgsConstructor
public class VcSchemaService {

    private final VcSchemaRepository vcSchemaRepository;
    private final VcSchemaUrlValidator vcSchemaUrlValidator;
    private final ObjectMapper objectMapper;

    private static VcSchemaDto toDto(VcSchema vcSchema) {
        return new VcSchemaDto(
            vcSchema.getId(),
            vcSchema.getFile(),
            vcSchema.getPath(),
            VcSchemaStatusDto.valueOf(vcSchema.getStatus().name())
        );
    }

    @Transactional(transactionManager = REGISTRY_TRANSACTION_MANAGER)
    public VcSchemaDto publishVcSchema(String file)
        throws VcSchemaUrlValidationFailedException, VcSchemaAlreadyExistsException {
        String uniquePathSegment = getVctResourcePath(file);
        var vcSchema = vcSchemaRepository.findByPath(uniquePathSegment);
        if (vcSchema.isPresent()) {
            log.info("VC Schema with path {} already exists", uniquePathSegment);
            throw new VcSchemaAlreadyExistsException("VC Schema with path " + uniquePathSegment + " already exists");
        }
        log.info("Creating new VC Schema with path {}", uniquePathSegment);
        var newSchema = vcSchemaRepository.save(new VcSchema(uniquePathSegment, file));
        return toDto(newSchema);
    }

    @Transactional(readOnly = true, transactionManager = REGISTRY_TRANSACTION_MANAGER)
    public Optional<VcSchemaDto> findVcSchema(UUID id) {
        return vcSchemaRepository.findById(id).map(VcSchemaService::toDto);
    }

    /**
     * Deletes a published VC schema of a hard-deleted business partner. Idempotent: an already deleted schema is not
     * an error, so a retried deletion can finish a partial run.
     */
    @Transactional(transactionManager = REGISTRY_TRANSACTION_MANAGER)
    public void hardDeleteVcSchema(UUID id) {
        vcSchemaRepository.deleteById(id);
    }

    /*
     * Extracts the user provided last path segment of the vct URL which served as unique identifier
     */
    private String getVctResourcePath(String file)
        throws VcSchemaPublicationFailedException, VcSchemaUrlValidationFailedException {
        JsonNode vcSchema;
        try {
            vcSchema = objectMapper.readTree(file);
        } catch (JacksonException _) {
            throw new VcSchemaPublicationFailedException("File of vc schema submission is invalid json");
        }
        String vct;
        try {
            vct = vcSchema.get("vct").asString();
        } catch (NullPointerException _) {
            throw new VcSchemaPublicationFailedException("File of vc schema submission doesn't contain vct property");
        }
        return vcSchemaUrlValidator.getVctResourcePath(vct); // This will throw an exception if the URL is invalid
    }
}
