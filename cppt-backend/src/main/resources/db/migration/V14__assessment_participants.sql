CREATE TABLE IF NOT EXISTS assessment_participant (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  assessment_id VARCHAR(80) NOT NULL,
  user_id VARCHAR(64) NOT NULL,
  name VARCHAR(200) NULL,
  code VARCHAR(64) NULL,
  class_name VARCHAR(200) NULL,
  major_name VARCHAR(200) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_ap_assessment_user (assessment_id, user_id),
  KEY idx_ap_assessment (assessment_id),
  KEY idx_ap_user (user_id),
  KEY idx_ap_name (name),
  KEY idx_ap_code (code)
);
