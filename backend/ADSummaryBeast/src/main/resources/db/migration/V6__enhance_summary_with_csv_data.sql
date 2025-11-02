-- Add new columns to summary table for storing real CSV data and metrics
ALTER TABLE summary ADD COLUMN IF NOT EXISTS csv_metrics JSONB;
ALTER TABLE summary ADD COLUMN IF NOT EXISTS campaign_data JSONB;
ALTER TABLE summary ADD COLUMN IF NOT EXISTS insights JSONB;
ALTER TABLE summary ADD COLUMN IF NOT EXISTS upload_id BIGINT;

-- Add foreign key constraint for upload_id
ALTER TABLE summary ADD CONSTRAINT fk_summary_upload 
    FOREIGN KEY (upload_id) REFERENCES report_upload(upload_id) ON DELETE SET NULL;

-- Add indexes for the new JSONB columns for better performance
CREATE INDEX IF NOT EXISTS idx_summary_csv_metrics_gin ON summary USING GIN (csv_metrics);
CREATE INDEX IF NOT EXISTS idx_summary_campaign_data_gin ON summary USING GIN (campaign_data);
CREATE INDEX IF NOT EXISTS idx_summary_insights_gin ON summary USING GIN (insights);
CREATE INDEX IF NOT EXISTS idx_summary_upload_id ON summary(upload_id);
