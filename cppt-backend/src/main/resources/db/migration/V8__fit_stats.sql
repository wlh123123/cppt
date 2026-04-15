ALTER TABLE attempt
  ADD COLUMN job_fit_json MEDIUMTEXT NULL,
  ADD COLUMN fit_overall DECIMAL(6,2) NULL,
  ADD COLUMN coverage_pct DECIMAL(6,2) NULL;

CREATE INDEX idx_attempt_fit_overall ON attempt (fit_overall);

