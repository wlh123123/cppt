ALTER TABLE paper
  ADD COLUMN group_id BIGINT NOT NULL DEFAULT 999999,
  ADD COLUMN folder_id VARCHAR(80) NULL;

ALTER TABLE paper
  ADD KEY idx_paper_group (group_id),
  ADD KEY idx_paper_folder (group_id, folder_id);

