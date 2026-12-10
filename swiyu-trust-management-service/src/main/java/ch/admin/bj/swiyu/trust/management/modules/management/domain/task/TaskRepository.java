package ch.admin.bj.swiyu.trust.management.modules.management.domain.task;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface TaskRepository extends JpaRepository<Task, UUID>, QuerydslPredicateExecutor<Task> {
    List<Task> findAllByPartnerId(UUID partnerId);
}
