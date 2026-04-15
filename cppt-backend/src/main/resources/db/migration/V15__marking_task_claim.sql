ALTER TABLE marking_task
  ADD COLUMN grader_id VARCHAR(64) NULL,
  ADD COLUMN claimed_at DATETIME NULL,
  ADD COLUMN completed_at DATETIME NULL;

CREATE INDEX idx_marking_task_grader ON marking_task (grader_id);

