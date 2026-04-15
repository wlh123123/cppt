INSERT INTO assessment_scope_version (assessment_id, version, is_current)
SELECT assessment_id, MAX(scope_version) AS version, 0 AS is_current
FROM assessment_scope_rule
GROUP BY assessment_id
ON DUPLICATE KEY UPDATE version = GREATEST(version, VALUES(version));

UPDATE assessment_scope_version SET is_current = 0;

UPDATE assessment_scope_version v
JOIN (
  SELECT assessment_id, MAX(version) AS mv
  FROM assessment_scope_version
  GROUP BY assessment_id
) t ON t.assessment_id = v.assessment_id AND t.mv = v.version
SET v.is_current = 1;

