CREATE TABLE IF NOT EXISTS homework (
  id VARCHAR(80) NOT NULL PRIMARY KEY,
  name VARCHAR(200) NOT NULL,
  description MEDIUMTEXT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'draft',
  group_id BIGINT NOT NULL DEFAULT 0,
  folder_id VARCHAR(64) NULL,
  question_count INT NOT NULL DEFAULT 0,
  total_score DECIMAL(10,2) NOT NULL DEFAULT 0,
  ref_count INT NOT NULL DEFAULT 0,
  creator VARCHAR(64) NULL,
  grader_ids_json MEDIUMTEXT NULL,
  content_text MEDIUMTEXT NULL,
  content_json MEDIUMTEXT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_homework_status (status),
  KEY idx_homework_group_folder (group_id, folder_id)
);

CREATE TABLE IF NOT EXISTS wrong_item (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id VARCHAR(64) NOT NULL,
  assessment_id VARCHAR(80) NOT NULL,
  attempt_id BIGINT NOT NULL,
  question_id VARCHAR(64) NOT NULL,
  question_type VARCHAR(32) NULL,
  title VARCHAR(300) NULL,
  ability_id VARCHAR(64) NULL,
  dim VARCHAR(64) NULL,
  max_score DECIMAL(10,2) NOT NULL DEFAULT 0,
  earned_score DECIMAL(10,2) NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_wrong_item_user (user_id),
  KEY idx_wrong_item_assessment (assessment_id),
  KEY idx_wrong_item_attempt (attempt_id),
  KEY idx_wrong_item_q (assessment_id, question_id)
);

