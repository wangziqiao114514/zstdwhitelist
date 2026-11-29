-- player_info_view：玩家信息只读视图（原仓库未提供 DDL，此处按实体字段反推）
-- 字段对应 entity/view/PlayerInfoView.java
CREATE OR REPLACE VIEW player_info_view AS
SELECT
  p.id                       AS player_id,
  p.description              AS description,
  p.uuid                     AS uuid,
  p.status                   AS status,
  p.qq                       AS qq,
  p.create_time              AS create_time,
  p.region_code              AS region_code,
  p.operator_id              AS operator_id,
  p.player_name              AS player_name,
  r.full_name                AS region_full_name,
  o.username                 AS operator_username,
  o.nickname                 AS operator_nickname,
  COALESCE(a.total_score, 0) AS total_score,
  c.active                   AS email_active
FROM players p
LEFT JOIN region r             ON r.code = p.region_code
LEFT JOIN operators o          ON o.id = p.operator_id
LEFT JOIN confirmation_email c ON c.id = p.email
LEFT JOIN (
  SELECT player_id, SUM(score) AS total_score
  FROM player_answers
  GROUP BY player_id
) a ON a.player_id = p.id;
