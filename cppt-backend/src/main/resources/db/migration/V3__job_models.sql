CREATE TABLE IF NOT EXISTS job_model (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  job_name VARCHAR(100) NULL,
  model_type VARCHAR(32) NOT NULL DEFAULT 'custom',
  enabled TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_job_model_enabled (enabled),
  KEY idx_job_model_type (model_type)
);

CREATE TABLE IF NOT EXISTS job_model_version (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  model_id BIGINT NOT NULL,
  version_no VARCHAR(32) NOT NULL,
  enabled TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_job_model_version_model_id (model_id),
  KEY idx_job_model_version_enabled (enabled)
);

CREATE TABLE IF NOT EXISTS job_model_ability (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  version_id BIGINT NOT NULL,
  sort_no INT NOT NULL,
  ability_code VARCHAR(64) NOT NULL,
  dim VARCHAR(64) NOT NULL,
  name VARCHAR(200) NOT NULL,
  importance INT NOT NULL DEFAULT 3,
  weight DECIMAL(6,2) NOT NULL DEFAULT 0,
  p_label VARCHAR(32) NULL,
  p DECIMAL(6,3) NULL,
  r_label VARCHAR(32) NULL,
  r DECIMAL(6,3) NULL,
  ai DECIMAL(6,2) NULL,
  manual DECIMAL(6,2) NULL,
  active TINYINT NOT NULL DEFAULT 1,
  user_added TINYINT NOT NULL DEFAULT 0,
  importance_locked TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_jma_version_id (version_id),
  KEY idx_jma_version_sort (version_id, sort_no),
  KEY idx_jma_ability_code (ability_code)
);
