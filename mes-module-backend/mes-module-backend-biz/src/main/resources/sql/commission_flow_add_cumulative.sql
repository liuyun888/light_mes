-- ----------------------------
-- backend_commission_flow 新增：累计应纳税所得额、累计应纳税额
-- 累计应纳税所得额 = 年度累计报酬*0.8 - 5000*月份
-- 累计应纳税额 = 累计应纳税所得额*税率
-- 本期个税扣除额 = 累计应纳税额 - 上一期累计应纳税额
-- ----------------------------
ALTER TABLE `backend_commission_flow`
  ADD COLUMN `cumulative_taxable_amount` decimal(12,2) DEFAULT NULL COMMENT '累计应纳税所得额 = 年度累计报酬*0.8-5000*月份' AFTER `tax_amount`,
  ADD COLUMN `cumulative_tax_amount` decimal(12,2) DEFAULT NULL COMMENT '累计应纳税额 = 累计应纳税所得额*税率' AFTER `cumulative_taxable_amount`;
