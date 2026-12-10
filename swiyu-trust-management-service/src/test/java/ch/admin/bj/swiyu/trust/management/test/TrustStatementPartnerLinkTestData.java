package ch.admin.bj.swiyu.trust.management.test;

import static ch.admin.bj.swiyu.trust.management.modules.management.domain.TrustStatementPartnerLink.createIdentityV2;

import ch.admin.bj.swiyu.trust.management.modules.management.domain.StatusListEntry;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.TrustStatementPartnerLink;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.TrustStatementPartnerLinkStatus;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.details.IdentityV2Details;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TrustStatementPartnerLinkTestData {

    public static TrustStatementPartnerLink generateIdTs(StatusListEntry statusListEntry) {
        return generateIdTs(statusListEntry, UUID.randomUUID(), "did:example:" + UUID.randomUUID());
    }

    public static TrustStatementPartnerLink generateIdTs(StatusListEntry statusListEntry, String did) {
        return generateIdTs(statusListEntry, UUID.randomUUID(), did);
    }

    public static TrustStatementPartnerLink generateIdTs(StatusListEntry statusListEntry, UUID partnerId, String did) {
        var statement = createIdentityV2(
            partnerId,
            did,
            Instant.parse("2025-01-01T00:00:00Z"),
            Instant.parse("2026-01-01T00:00:00Z"),
            Map.of("en", "Name EN"),
            List.of(new IdentityV2Details.RegistryId("registryType1", "registryValue1")),
            false,
            statusListEntry
        );
        // statements are created CONFIRMED and become active once they are published to the registry
        statement.persistReferencesAfterPublicationSucceeded(TrustStatementPartnerLinkStatus.ACTIVE);
        return statement;
    }
}
