-- The DID a TRUSTED_IDENTIFIER_REMOVED event refers to: the identity no longer holds it, so the history entry is the
-- only place that still says which DID was untrusted.
ALTER TABLE domain_event_log
    ADD COLUMN IF NOT EXISTS trusted_identifier text;

-- Partial: only the TRUSTED_IDENTIFIER_REMOVED entries carry a DID.
CREATE INDEX IF NOT EXISTS idx_domain_event_log_trusted_identifier
    ON domain_event_log (trusted_identifier)
    WHERE trusted_identifier IS NOT NULL;
