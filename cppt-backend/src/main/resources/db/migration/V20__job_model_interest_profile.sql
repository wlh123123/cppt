SET @__cppt_has_col := (
  SELECT COUNT(1)
  FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'job_model_version'
    AND COLUMN_NAME = 'interest_profile_json'
);

SET @__cppt_sql := IF(
  @__cppt_has_col = 0,
  'ALTER TABLE job_model_version ADD COLUMN interest_profile_json TEXT',
  'SELECT 1'
);

PREPARE __cppt_stmt FROM @__cppt_sql;
EXECUTE __cppt_stmt;
DEALLOCATE PREPARE __cppt_stmt;
