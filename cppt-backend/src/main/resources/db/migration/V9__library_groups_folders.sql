CREATE TABLE IF NOT EXISTS library_group (
  id BIGINT NOT NULL PRIMARY KEY,
  lib_type VARCHAR(32) NOT NULL,
  parent_id BIGINT NULL,
  name VARCHAR(200) NOT NULL,
  sort_no INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_library_group_type (lib_type),
  KEY idx_library_group_parent (lib_type, parent_id)
);

CREATE TABLE IF NOT EXISTS library_folder (
  id VARCHAR(64) NOT NULL PRIMARY KEY,
  lib_type VARCHAR(32) NOT NULL,
  group_id BIGINT NOT NULL,
  parent_id VARCHAR(64) NULL,
  name VARCHAR(200) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_library_folder_type_group (lib_type, group_id),
  KEY idx_library_folder_parent (lib_type, group_id, parent_id)
);

