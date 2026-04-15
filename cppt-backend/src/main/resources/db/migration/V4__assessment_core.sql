CREATE TABLE IF NOT EXISTS paper (
  id VARCHAR(64) NOT NULL PRIMARY KEY,
  name VARCHAR(200) NOT NULL,
  type VARCHAR(32) NOT NULL,
  status VARCHAR(32) NOT NULL,
  content_json MEDIUMTEXT NOT NULL,
  marking_json MEDIUMTEXT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_paper_type (type),
  KEY idx_paper_status (status)
);

CREATE TABLE IF NOT EXISTS assessment (
  id VARCHAR(80) NOT NULL PRIMARY KEY,
  name VARCHAR(200) NOT NULL,
  type VARCHAR(32) NOT NULL,
  required TINYINT NOT NULL DEFAULT 0,
  scope VARCHAR(32) NOT NULL DEFAULT 'class',
  status VARCHAR(32) NOT NULL DEFAULT 'draft',
  test_type VARCHAR(32) NOT NULL,
  test_id VARCHAR(64) NOT NULL,
  test_name VARCHAR(200) NOT NULL,
  start_at DATETIME NULL,
  end_at DATETIME NULL,
  need_marking TINYINT NOT NULL DEFAULT 0,
  participants_json MEDIUMTEXT NULL,
  stats_json MEDIUMTEXT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_assessment_status (status),
  KEY idx_assessment_type (type),
  KEY idx_assessment_test_id (test_id)
);

CREATE TABLE IF NOT EXISTS attempt (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  assessment_id VARCHAR(80) NOT NULL,
  user_id VARCHAR(64) NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'submitted',
  started_at DATETIME NULL,
  submitted_at DATETIME NULL,
  objective_score DECIMAL(10,2) NOT NULL DEFAULT 0,
  subjective_score DECIMAL(10,2) NOT NULL DEFAULT 0,
  total_score DECIMAL(10,2) NOT NULL DEFAULT 0,
  answers_json MEDIUMTEXT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_attempt_assessment_user (assessment_id, user_id),
  KEY idx_attempt_assessment (assessment_id)
);

CREATE TABLE IF NOT EXISTS marking_task (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  assessment_id VARCHAR(80) NOT NULL,
  attempt_id BIGINT NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'pending',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_marking_task_assessment (assessment_id),
  KEY idx_marking_task_attempt (attempt_id),
  KEY idx_marking_task_status (status)
);
