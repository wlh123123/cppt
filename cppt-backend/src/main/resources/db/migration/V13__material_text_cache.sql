CREATE TABLE IF NOT EXISTS material_asset (
  ref_id VARCHAR(128) NOT NULL PRIMARY KEY,
  name VARCHAR(300) NULL,
  mime VARCHAR(128) NULL,
  size_bytes BIGINT NULL,
  source_system VARCHAR(64) NULL,
  updated_at DATETIME NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_material_asset_updated (updated_at)
);

CREATE TABLE IF NOT EXISTS material_text_cache (
  ref_id VARCHAR(128) NOT NULL PRIMARY KEY,
  status VARCHAR(16) NOT NULL DEFAULT 'pending',
  hash VARCHAR(128) NULL,
  summary_text MEDIUMTEXT NULL,
  excerpts_json MEDIUMTEXT NULL,
  extracted_at DATETIME NULL,
  error_msg VARCHAR(500) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_material_text_status (status),
  KEY idx_material_text_extracted (extracted_at)
);

