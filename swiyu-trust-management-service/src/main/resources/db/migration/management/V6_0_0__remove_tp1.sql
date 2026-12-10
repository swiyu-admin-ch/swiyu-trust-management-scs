DELETE FROM history_entry he
    USING trust_statement ts
WHERE he.trust_statement_id = ts.id
  AND ts.type IN (
    'TRUST_STATEMENT_IDENTITY_V1',
    'TRUST_STATEMENT_ISSUANCE_V1',
    'TRUST_STATEMENT_VERIFICATION_V1'
    );

DELETE
FROM trust_statement
WHERE type = 'TRUST_STATEMENT_IDENTITY_V1'
   OR type = 'TRUST_STATEMENT_ISSUANCE_V1'
   OR type = 'TRUST_STATEMENT_VERIFICATION_V1';

ALTER TABLE trust_statement
    DROP COLUMN trust_registry_entry_id,
    DROP COLUMN trust_issuer_credential_id;