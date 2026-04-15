CREATE TABLE IF NOT EXISTS assessment_scope_version (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  assessment_id VARCHAR(64) NOT NULL,
  version INT NOT NULL,
  is_current TINYINT NOT NULL DEFAULT 0,
  created_by VARCHAR(64) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_assessment_scope_version (assessment_id, version),
  KEY idx_assessment_scope_version_current (assessment_id, is_current)
);

ALTER TABLE assessment_scope_rule
  ADD COLUMN scope_version INT NOT NULL DEFAULT 1;

DROP INDEX uk_assessment_scope_rule ON assessment_scope_rule;

ALTER TABLE assessment_scope_rule
  ADD UNIQUE KEY uk_assessment_scope_rule (assessment_id, scope_version, rule_type, ref_id, ref_key),
  ADD KEY idx_assessment_scope_rule_version (assessment_id, scope_version);

ALTER TABLE assessment_participant
  ADD COLUMN scope_version INT NOT NULL DEFAULT 1,
  ADD KEY idx_assessment_participant_version (assessment_id, scope_version);

