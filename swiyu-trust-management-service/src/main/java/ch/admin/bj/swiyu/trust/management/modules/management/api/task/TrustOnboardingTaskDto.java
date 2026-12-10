package ch.admin.bj.swiyu.trust.management.modules.management.api.task;

import ch.admin.bj.swiyu.trust.management.modules.common.i18n.ValidLocalizedMap;
import ch.admin.bj.swiyu.trust.management.modules.management.api.BusinessPartnerTypeDto;
import ch.admin.bj.swiyu.trust.management.modules.management.api.task.taskaction.TaskActionDto;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

/**
 * @param uid      Unternehmens-Identifikationsnummer (UID)
 * @param taskType which of the re-verification flows the task belongs to - REGISTRATION for a first-time
 *                 onboarding, PROFILE_CHANGE for an update of an already onboarded partner, RENEWAL for an extension
 *                 that is approved automatically. The three behave differently on rejection, so the reviewer has to
 *                 see which one is in front of them (EIDARTFE-1301, story S7). Same representation as
 *                 {@link TaskListItemDto#taskType()}.
 */
@Schema(name = "TrustOnboardingTask", enumAsRef = true)
public record TrustOnboardingTaskDto(
    @NotNull UUID id,
    String assignee,
    @NotNull Instant submittedAt,
    @NotNull Instant dueAt,
    @NotNull TaskStatusDto state,
    @NotNull TrustOnboardingTaskTypeDto taskType,
    @NotNull BusinessPartnerTypeDto partnerType,
    String uid,
    Boolean isRegisteredInCommercialRegister,
    @NotNull @ValidLocalizedMap Map<String, @NotBlank String> entityName,
    String address,
    String zipCodeCity,
    String country,
    String email,
    @NotNull CorrespondenceLanguageDto correspondenceLanguage,
    @NotNull List<ContactDto> contacts,
    @NotNull List<DidDto> dids,
    @NotNull Set<TaskActionDto> allowedActions,
    int timesResubmitted
) {
    @RequiredArgsConstructor
    @Schema(name = "CorrespondenceLanguage", enumAsRef = true)
    public enum CorrespondenceLanguageDto {
        EN_CH("en-CH"),
        DE_CH("de-CH"),
        FR_CH("fr-CH"),
        IT_CH("it-CH"),
        RM_CH("rm-CH");

        private final String value;

        @JsonValue
        @Override
        public String toString() {
            return value;
        }
    }

    @Schema(name = "Contact", enumAsRef = true)
    public record ContactDto(
        @NotNull String name,
        @NotNull TrustOnboardingTaskContactTypeDto type,
        String phone,
        String email
    ) {}

    @Schema(name = "Document", enumAsRef = true)
    public record DocumentDto(@NotNull UUID id, @NotNull String name, @NotNull Instant submittedAt) {}

    @Schema(name = "Did", enumAsRef = true)
    public record DidDto(@NotNull String did, Instant proofOfPossessionDate) {}
}
