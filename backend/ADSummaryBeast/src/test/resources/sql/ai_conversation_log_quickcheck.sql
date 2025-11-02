-- Quickcheck script to validate AI Conversation Log schema after migrations.

-- Inspect indexes applied to the audit table.
SELECT indexname, indexdef
FROM pg_indexes
WHERE tablename = 'ai_conversation_log'
ORDER BY indexname;

-- Verify check constraints controlling status and numeric boundaries.
SELECT conname, pg_get_constraintdef(oid)
FROM pg_constraint
WHERE conrelid = 'ai_conversation_log'::regclass
  AND contype = 'c'
ORDER BY conname;

-- Sanity test that an invalid status would be rejected (expect error when executed).
-- INSERT INTO ai_conversation_log (mode, tone, granularity, industry, start_date, end_date, ai_enhancement,
--   conversation_id, request_payload, status, duration_ms, total_tokens, total_price_usd, total_price_aud,
--   created_at, updated_at)
-- VALUES ('Default Summary', 'professional', 'detailed', 'Technology', '2024-01-01', '2024-01-31', true,
--   'quickcheck-invalid', '{}'::jsonb, 'invalid', 0, 0, 0, 0, now(), now());

