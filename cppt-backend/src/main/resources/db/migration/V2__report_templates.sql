CREATE TABLE IF NOT EXISTS report_template (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  type VARCHAR(32) NOT NULL,
  dimension VARCHAR(32) NOT NULL,
  is_default TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_report_template_type_dimension (type, dimension),
  KEY idx_report_template_is_default (is_default)
);

CREATE TABLE IF NOT EXISTS report_template_component (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  template_id BIGINT NOT NULL,
  sort_no INT NOT NULL,
  def_id VARCHAR(64) NOT NULL,
  title VARCHAR(100) NULL,
  description VARCHAR(500) NULL,
  theme VARCHAR(32) NULL,
  chart VARCHAR(32) NULL,
  hidden TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_rtc_template_id (template_id),
  KEY idx_rtc_template_sort (template_id, sort_no)
);
