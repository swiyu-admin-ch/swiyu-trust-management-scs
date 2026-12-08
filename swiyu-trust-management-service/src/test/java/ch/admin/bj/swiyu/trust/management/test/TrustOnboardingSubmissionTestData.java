package ch.admin.bj.swiyu.trust.management.test;

import ch.admin.bj.swiyu.trust.client.core.business.internal.model.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class TrustOnboardingSubmissionTestData {

    public static TrustOnboardingSubmissionDto trustOnboardingSubmission() {
        return trustOnboardingSubmission(entityName(), LanguageDto.DE);
    }

    /**
     * A submission without a contact person: the CBS contract declares {@code contactPerson} as optional.
     */
    public static TrustOnboardingSubmissionDto trustOnboardingSubmissionWithoutContactPerson() {
        var submission = trustOnboardingSubmission();
        submission.setContactPerson(null);
        return submission;
    }

    public static TrustOnboardingSubmissionDto trustOnboardingSubmission(
        Map<String, String> entityName,
        LanguageDto correspondingLanguage
    ) {
        var submission = new TrustOnboardingSubmissionDto();
        submission.setId(UUID.randomUUID());
        submission.setVersion(1L);
        submission.setAddress(address());
        submission.setName(entityName);
        submission.setBusinessPartnerType(BusinessPartnerTypeDto.GOVERNMENTAL_INSTITUTION);
        submission.setRegistryIds(Map.of("uid", "123456"));
        submission.setContactPerson(contact(correspondingLanguage));
        submission.setProofOfPossessions(proofOfPossessions());
        submission.setPartnerId(UUID.randomUUID());
        submission.setStatus(TrustOnboardingSubmissionStatusDto.UNSUBMITTED);
        submission.setEntityEmail("test@test.ch");
        submission.setSubmittedAt(LocalDateTime.of(2025, 8, 9, 10, 0, 0).toInstant(ZoneOffset.UTC));
        submission.setCreatedAt(LocalDateTime.of(2025, 8, 9, 10, 0, 0).toInstant(ZoneOffset.UTC));
        submission.setUpdatedAt(LocalDateTime.of(2025, 8, 9, 10, 0, 0).toInstant(ZoneOffset.UTC));
        return submission;
    }

    private static List<ProofOfPossessionDto> proofOfPossessions() {
        var pop = new ProofOfPossessionDto();
        pop.setDid("did:123");
        pop.setNonce("123");
        pop.setStatus(ProofOfPossessionStatusDto.VALID);
        pop.setVerifiedAt(Instant.now());
        return List.of(pop);
    }

    private static @NotNull Map<String, String> entityName() {
        return Map.of(
            "default",
            "EntityDE",
            "de-CH",
            "EntityDE",
            "fr-CH",
            "EntityFR",
            "it-CH",
            "EntityIT",
            "en-CH",
            "EntityEN",
            "rm-CH",
            "EntityRM"
        );
    }

    private static @NotNull ContactDto contact(LanguageDto correspondingLanguage) {
        var contact = new ContactDto();
        contact.setAddress(address());
        contact.setEmail("test@test.ch");
        contact.setFirstName("John");
        contact.setLastName("Doe");
        contact.setPhone("12345");
        contact.setCorrespondingLanguage(correspondingLanguage);
        return contact;
    }

    private static @NotNull AddressDto address() {
        var address = new AddressDto();
        address.setCity("Bern");
        address.setCountry("Switzerland");
        address.setPostalCode("12345");
        return address;
    }
}
