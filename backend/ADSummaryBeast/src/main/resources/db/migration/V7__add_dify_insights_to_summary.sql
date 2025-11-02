-- Add dify_insights column to summary table
ALTER TABLE summary ADD COLUMN dify_insights JSONB;

-- Add comment for documentation
COMMENT ON COLUMN summary.dify_insights IS 'AI-generated insights and recommendations from Dify workflow';
