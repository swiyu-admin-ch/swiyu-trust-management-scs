package ch.admin.bj.swiyu.trust.management.modules.management.domain.task;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrustAddDidTaskRepository extends JpaRepository<TrustAddDidTask, UUID> {}
