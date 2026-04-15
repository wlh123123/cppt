CREATE TABLE IF NOT EXISTS org_college (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(200) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_org_college_name (name)
);

CREATE TABLE IF NOT EXISTS org_major (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  college_id BIGINT NOT NULL,
  name VARCHAR(200) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_org_major_college_name (college_id, name),
  KEY idx_org_major_college (college_id)
);

CREATE TABLE IF NOT EXISTS org_class (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  major_id BIGINT NOT NULL,
  name VARCHAR(200) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_org_class_major_name (major_id, name),
  KEY idx_org_class_major (major_id)
);

CREATE TABLE IF NOT EXISTS user_org_profile (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(64) NOT NULL,
  name VARCHAR(200) NULL,
  code VARCHAR(64) NULL,
  class_id BIGINT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_org_profile_username (username),
  KEY idx_user_org_profile_class (class_id)
);

CREATE TABLE IF NOT EXISTS assessment_scope_rule (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  assessment_id VARCHAR(64) NOT NULL,
  rule_type VARCHAR(32) NOT NULL,
  ref_id BIGINT NULL,
  ref_key VARCHAR(64) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_assessment_scope_rule (assessment_id, rule_type, ref_id, ref_key),
  KEY idx_assessment_scope_rule_aid (assessment_id),
  KEY idx_assessment_scope_rule_type (rule_type)
);

