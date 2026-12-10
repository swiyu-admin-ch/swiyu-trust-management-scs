/*
 * SPDX-FileCopyrightText: 2025 Swiss Confederation
 *
 * SPDX-License-Identifier: MIT
 */

package ch.admin.bj.swiyu.trust.management.modules.registry.service;

import static ch.admin.bj.swiyu.trust.management.modules.common.persistence.TransactionManagerNames.REGISTRY_TRANSACTION_MANAGER;

import ch.admin.bj.swiyu.trust.management.modules.common.exception.ResourceNotFoundException;
import ch.admin.bj.swiyu.trust.management.modules.registry.api.StatementDto;
import ch.admin.bj.swiyu.trust.management.modules.registry.api.StatementTypeDto;
import ch.admin.bj.swiyu.trust.management.modules.registry.domain.Statement;
import ch.admin.bj.swiyu.trust.management.modules.registry.domain.StatementRepository;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@AllArgsConstructor
public class TrustRegistryService {

    private final StatementRepository statementRepository;
    private final JsonJwtDeserializer jsonJwtDeserializer;

    @Transactional(transactionManager = REGISTRY_TRANSACTION_MANAGER)
    public StatementDto createStatement(StatementTypeDto type, UUID id, String serialized) {
        var statement = statementRepository.save(
            new Statement(
                id,
                false,
                true,
                serialized,
                jsonJwtDeserializer.decodeJwt(serialized),
                TrustRegistryMapper.toStatementType(type)
            )
        );
        log.info("created new statement with id: {}", statement.getId());
        return TrustRegistryMapper.toStatementDto(statement);
    }

    @Transactional(readOnly = true, transactionManager = REGISTRY_TRANSACTION_MANAGER)
    public StatementDto getStatement(UUID id) {
        return TrustRegistryMapper.toStatementDto(geStatement(id));
    }

    @Transactional(transactionManager = REGISTRY_TRANSACTION_MANAGER)
    public void markAsNonActiveInStatuslist(UUID statementId) {
        var statement = geStatement(statementId);
        statement.markAsInactiveInStatuslist();
        statementRepository.save(statement);
    }

    @Transactional(readOnly = true, transactionManager = REGISTRY_TRANSACTION_MANAGER)
    public boolean statementExists(UUID statementId) {
        return statementRepository.existsById(statementId);
    }

    /**
     * Deletes the published statement of a hard-deleted business partner. Idempotent: a statement that is already gone
     * is not an error, so a retried deletion can finish a partial run.
     */
    @Transactional(transactionManager = REGISTRY_TRANSACTION_MANAGER)
    public void hardDeleteStatement(UUID statementId) {
        statementRepository.deleteById(statementId);
    }

    private Statement geStatement(UUID id) {
        return statementRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("The statement  with id " + id + " does not exist."));
    }
}
