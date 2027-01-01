package ch.admin.bj.swiyu.trust.management.modules.management.domain.event;

import static org.assertj.core.api.Assertions.assertThat;

import ch.admin.bj.swiyu.trust.management.modules.management.domain.BusinessPartnerIdentityStatus;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class TiBusinessPartnerIdentityEventMapperTest {

    @ParameterizedTest
    @EnumSource(BusinessPartnerIdentityStatus.class)
    void toBusinessPartnerIdentityStatus_mapsEveryStatus(BusinessPartnerIdentityStatus status) {
        var eventStatus = TiBusinessPartnerIdentityEventMapper.toBusinessPartnerIdentityStatus(status);

        assertThat(eventStatus.name()).isEqualTo(status.name());
    }
}
