package ch.admin.bj.swiyu.trust.management.modules.management.service;

import ch.admin.bj.swiyu.trust.client.core.business.internal.api.TrustOnboardingSubmissionApi;
import ch.admin.bj.swiyu.trust.client.core.business.internal.model.PagedModelTrustOnboardingSubmissionDocumentListItemDto;
import ch.admin.bj.swiyu.trust.management.modules.common.exception.ExternalSystemProxyException;
import ch.admin.bj.swiyu.trust.management.modules.common.exception.ResourceNotFoundException;
import ch.admin.bj.swiyu.trust.management.modules.management.api.TrustOnboardingSubmissionDocumentListItemDto;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.task.TrustOnboardingTask;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.task.TrustOnboardingTaskRepository;
import jakarta.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Service
@Slf4j
@AllArgsConstructor
public class TrustOnboardingSubmissionDocumentService {

    private final TrustOnboardingSubmissionApi trustOnboardingSubmissionApi;
    private final TrustOnboardingTaskRepository trustOnboardingTaskRepository;
    private final RestClient documentClient;

    @Transactional(readOnly = true)
    public PagedModel<TrustOnboardingSubmissionDocumentListItemDto> getTrustOnboardingSubmissionDocuments(
        Pageable pageable,
        UUID taskId
    ) {
        var task = getTrustOnboardingTask(taskId);

        var sortParams = pageable
            .getSort()
            .stream()
            .map(order -> order.getProperty() + "," + order.getDirection().name().toLowerCase())
            .toList();
        PagedModelTrustOnboardingSubmissionDocumentListItemDto documents;
        try {
            documents = this.trustOnboardingSubmissionApi.listAllDocumentsForTrustOnboarding(
                task.getTrustOnboardingSubmissionId(),
                pageable.getPageNumber(),
                pageable.getPageSize(),
                sortParams
            );
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().is4xxClientError()) {
                throw new ExternalSystemProxyException(e);
            } else {
                throw e;
            }
        }
        return new PagedModel<>(
            new PageImpl<>(
                documents
                    .getContent()
                    .stream()
                    .map(TrustOnboardingSubmissionDocumentMapper::toTrustOnboardingSubmissionDocumentListItemDto)
                    .toList(),
                PageRequest.of(
                    Math.toIntExact(documents.getPage().getNumber()),
                    Math.toIntExact(documents.getPage().getSize())
                ),
                documents.getPage().getTotalElements()
            )
        );
    }

    @Transactional(readOnly = true)
    public void getTrustOnboardingSubmissionDocument(UUID taskId, UUID documentId, HttpServletResponse response) {
        var task = getTrustOnboardingTask(taskId);

        var document = this.trustOnboardingSubmissionApi.getDocumentForTrustOnboarding(
            task.getTrustOnboardingSubmissionId(),
            documentId
        );
        if (document != null) {
            response.setHeader(
                HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"%s\"".formatted(document.getName())
            );

            documentClient
                .get()
                .uri(document.getDownloadUrl())
                .exchange((_, clientResponse) -> {
                    try (InputStream in = clientResponse.getBody()) {
                        in.transferTo(response.getOutputStream());
                    }
                    return null;
                });
        }
    }

    private TrustOnboardingTask getTrustOnboardingTask(UUID taskId) {
        return trustOnboardingTaskRepository
            .findById(taskId)
            .orElseThrow(() -> new ResourceNotFoundException("Task with id " + taskId + " not found"));
    }
}
