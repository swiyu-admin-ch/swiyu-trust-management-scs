package ch.admin.bj.swiyu.trust.management.modules.management.domain.task;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface TrustOnboardingTaskRepository
    extends JpaRepository<TrustOnboardingTask, UUID>, QuerydslPredicateExecutor<TrustOnboardingTask>
{
    TrustOnboardingTask getTrustOnboardingTaskByTrustOnboardingSubmissionId(UUID id);

    void deleteAllByPartnerId(UUID partnerId);
}
