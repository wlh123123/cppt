CREATE TABLE IF NOT EXISTS marking_record (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  task_id BIGINT NOT NULL,
  grader_id VARCHAR(64) NOT NULL,
  scores_json MEDIUMTEXT NOT NULL,
  total_score DECIMAL(10,2) NOT NULL DEFAULT 0,
  comment_text VARCHAR(2000) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_marking_record_task (task_id),
  KEY idx_marking_record_grader (grader_id)
);
