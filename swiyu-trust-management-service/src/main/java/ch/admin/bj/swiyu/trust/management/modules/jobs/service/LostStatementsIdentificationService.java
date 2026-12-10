package ch.admin.bj.swiyu.trust.management.modules.jobs.service;

import ch.admin.bj.swiyu.trust.management.modules.management.domain.TrustStatementPartnerLinkRepository;
import ch.admin.bj.swiyu.trust.management.modules.registry.domain.Statement;
import ch.admin.bj.swiyu.trust.management.modules.registry.domain.StatementRepository;
import java.util.ArrayList;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class LostStatementsIdentificationService {

    private final TrustStatementPartnerLinkRepository trustStatementPartnerLinkRepository;
    private final StatementRepository statementRepository;

    @Transactional
    public int resolveV2Statements() {
        var registryStatements = statementRepository.findAllByIsActiveInStatuslistAndIsSoftDeleted(true, false);
        var modifiedRegistryStatements = new ArrayList<Statement>();
        registryStatements.forEach(registryStatement -> {
            if (!trustStatementPartnerLinkRepository.existsById(registryStatement.getId())) {
                log.warn(
                    "LostStatementsIdentification: Statement {} exists in registry DB but not management DB. Type: {}. Marking as soft deleted.",
                    registryStatement.getId(),
                    registryStatement.getType()
                );
                registryStatement.markAsSoftDeleted();
                modifiedRegistryStatements.add(registryStatement);
            }
        });
        statementRepository.saveAll(modifiedRegistryStatements);
        return modifiedRegistryStatements.size();
    }
}
