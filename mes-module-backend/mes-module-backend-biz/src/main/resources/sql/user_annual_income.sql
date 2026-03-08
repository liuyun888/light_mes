-- ----------------------------
-- 用户年度累计收入统计表 (backend_user_annual_income)
-- 用于优化个税计算性能，提前统计好每个人每年的累计易得收入
-- ----------------------------
CREATE TABLE IF NOT EXISTS `backend_user_annual_income` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '用户ID (关联 backend_user_info.id)',
  `year` int NOT NULL COMMENT '统计年份 (如: 2024)',
  `cumulative_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '累计应纳税所得额（累计税前佣金金额）',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id_year` (`user_id`, `year`, `deleted`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_year` (`year`)
) COMMENT='轻MES-用户年度累计收入统计表';
