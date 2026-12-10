package ch.admin.bj.swiyu.trust.management.modules.management.domain.task;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProtectedVerificationRequestTaskRepository
    extends JpaRepository<ProtectedVerificationRequestTask, UUID>
{
    void deleteAllByPartnerId(UUID partnerId);
}
