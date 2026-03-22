-- =============================================================================
-- MES「设备产量采集」— 菜单初始化（与《11 MES 设备产量采集模块》及后端 Controller 权限一致）
-- 父菜单：进阶功能 parent_id = 3316（与既有 MES 菜单导出一致）
-- 前端组件：light-mes-vue/src/views/mes/device/**（见各 component 列）
-- 权限：与 MesDevice*Controller、DeviceOutputDashboardController 中 @PreAuthorize 一致
--
-- 执行前：SELECT MAX(id) FROM system_menu;
--   - 若本机从未执行过旧版（3479~3485），可直接执行下方 INSERT。
--   - 若曾执行过仅含「设备档案+产量看板」的旧脚本，请先删除旧记录再插入全量：
--       DELETE FROM system_menu WHERE id BETWEEN 3479 AND 3502;
--   - 若 MAX(id) >= 3479，请整体平移本脚本中的 id 段，避免主键冲突。
-- 执行后：租户套餐 menu_ids、角色 system_role_menu 需包含新 id；清缓存或重新登录。
-- =============================================================================
SET NAMES utf8mb4;

DELETE FROM `system_menu` WHERE `id` BETWEEN 3479 AND 3502;

-- ========== 1. 设备档案 ==========
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(3479, '设备档案管理', '', 2, 8, 3316, 'device', 'ep:monitor', 'mes/device/index', 'MesDevice', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(3480, '设备档案查询', 'mes:device:query', 3, 1, 3479, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(3481, '设备档案创建', 'mes:device:create', 3, 2, 3479, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(3482, '设备档案更新', 'mes:device:update', 3, 3, 3479, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(3483, '设备档案删除', 'mes:device:delete', 3, 4, 3479, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- ========== 2. 采集点配置 ==========
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(3484, '设备采集点配置', '', 2, 9, 3316, 'device-point', 'ep:connection', 'mes/device/point/index', 'MesDevicePoint', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(3485, '采集点查询', 'mes:device:point:query', 3, 1, 3484, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(3486, '采集点创建', 'mes:device:point:create', 3, 2, 3484, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(3487, '采集点更新', 'mes:device:point:update', 3, 3, 3484, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(3488, '采集点删除', 'mes:device:point:delete', 3, 4, 3484, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- ========== 3. 班次工序绑定 ==========
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(3489, '设备班次工序', '', 2, 10, 3316, 'device-shift', 'ep:clock', 'mes/device/shift/index', 'MesDeviceShift', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(3490, '班次查询', 'mes:device:shift:query', 3, 1, 3489, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(3491, '开始班次', 'mes:device:shift:create', 3, 2, 3489, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(3492, '结束班次', 'mes:device:shift:update', 3, 3, 3489, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(3493, '重算日汇总', 'mes:device:shift:update', 3, 4, 3489, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- ========== 4. 采集日志（设计文档附录 B；后端仅实现分页，无 export）==========
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(3494, '设备采集日志', '', 2, 11, 3316, 'device-collect-log', 'ep:document', 'mes/device/collect-log/index', 'MesDeviceCollectLog', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(3495, '采集日志查询', 'mes:device:log:query', 3, 1, 3494, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- ========== 5. 告警记录 ==========
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(3496, '设备告警记录', '', 2, 12, 3316, 'device-alarm', 'ep:warning-filled', 'mes/device/alarm/index', 'MesDeviceAlarm', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(3497, '告警查询', 'mes:device:alarm:query', 3, 1, 3496, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(3498, '告警确认', 'mes:device:alarm:update', 3, 2, 3496, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- ========== 6. 手动采集（立即执行一轮）==========
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(3499, '设备采集执行', '', 2, 13, 3316, 'device-collect-run', 'ep:cpu', 'mes/device/collect/index', 'MesDeviceCollectRun', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(3500, '立即采集', 'mes:device:collect:run', 3, 1, 3499, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- ========== 7. 产量看板 / 大屏数据 ==========
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(3501, '设备产量看板', '', 2, 14, 3316, 'device-dashboard', 'ep:data-line', 'mes/device/dashboard', 'MesDeviceDashboard', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(3502, '产量看板查询', 'mes:device:dashboard:query', 3, 1, 3501, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 若需与表 AUTO_INCREMENT 对齐可执行（可选）：
-- ALTER TABLE `system_menu` AUTO_INCREMENT = 3503;

-- =============================================================================
-- 角色菜单授权（必须执行，否则前端侧边栏不会出现新菜单）
-- 原因：仅写入 system_menu 不会出现在「角色已分配菜单」中，登录用户看不到路由。
-- 以下默认授权给 role_id = 1（超级管理员）；其它角色请在「系统管理 → 角色管理」中勾选菜单，
-- 或把 @grant_role_id 改成你的角色 ID 后执行。
-- =============================================================================
SET @grant_role_id = 1;
SET @grant_tenant_id = 1;

INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `updater`, `tenant_id`, `deleted`)
SELECT @grant_role_id, `m`.`id`, '1', '1', @grant_tenant_id, b'0'
FROM `system_menu` `m`
WHERE `m`.`id` IN (
  3316,
  3479, 3480, 3481, 3482, 3483,
  3484, 3485, 3486, 3487, 3488,
  3489, 3490, 3491, 3492, 3493,
  3494, 3495,
  3496, 3497, 3498,
  3499, 3500,
  3501, 3502
)
AND NOT EXISTS (
  SELECT 1 FROM `system_role_menu` `r`
  WHERE `r`.`role_id` = @grant_role_id
    AND `r`.`menu_id` = `m`.`id`
    AND `r`.`tenant_id` = @grant_tenant_id
    AND `r`.`deleted` = b'0'
);

-- 多租户：若租户使用「租户套餐」限制菜单，还需把上述 menu_id 追加进 system_tenant_package.menu_ids（JSON 数组），
-- 否则接口会过滤掉未在套餐中的菜单。示例（请按实际套餐主键与 JSON 内容修改）：
-- UPDATE system_tenant_package SET menu_ids = JSON_ARRAY_APPEND(menu_ids, '$', 3316) WHERE id = ?;
-- 建议直接在后台「租户套餐」里勾选「进阶功能」及设备子菜单后保存。

-- 执行后请：重新登录，或清 Redis 中用户权限缓存（若已开启菜单缓存）。
