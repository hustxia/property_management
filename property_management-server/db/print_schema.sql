-- =====================================================================
-- 打印中心（print_*）表结构 —— 智慧物业管理系统
SET NAMES utf8mb4;
USE property_management;
-- 规划见：智慧物业管理系统-打印功能规划.md §6
-- 说明：print_* 为打印中心自定义表，不参与代码生成器回写；可重复执行（IF NOT EXISTS / INSERT IGNORE）
-- =====================================================================

-- 6.1 打印模板
CREATE TABLE IF NOT EXISTS `print_template` (
  `id`            bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `template_code` varchar(64)  NOT NULL COMMENT '模板编码，如 FEE_BILL_A5',
  `template_name` varchar(128) NOT NULL COMMENT '模板名称',
  `biz_type`      varchar(64)  NOT NULL COMMENT '业务类型：FEE_BILL/PAYMENT/REPAIR/TICKET/ARREARS/NOTICE/LIST…',
  `paper_size`    varchar(32)  NOT NULL DEFAULT 'A4' COMMENT '纸张：A4/A5/A6/80MM/58MM/CUSTOM',
  `orientation`   varchar(16)  NOT NULL DEFAULT 'portrait' COMMENT 'portrait 纵向 / landscape 横向',
  `width_mm`      int          DEFAULT NULL COMMENT '自定义宽度(mm)',
  `height_mm`     int          DEFAULT NULL COMMENT '自定义高度(mm)',
  `margin_mm`     varchar(32)  NOT NULL DEFAULT '10,10,12,10' COMMENT '上,右,下,左 页边距(mm)',
  `engine`        varchar(16)  NOT NULL DEFAULT 'HTML' COMMENT '渲染引擎：HTML（一期唯一）',
  `html_content`  mediumtext   NOT NULL COMMENT 'Thymeleaf 模板内容（含 th:* 指令）',
  `css_content`   mediumtext   COMMENT '模板级 CSS（覆盖默认样式）',
  `copies`        tinyint      NOT NULL DEFAULT 1 COMMENT '默认联数（如两联单=2）',
  `copy_labels`   varchar(128) DEFAULT NULL COMMENT '联次名称，逗号分隔，如 客户联,记账联',
  `is_default`    tinyint      NOT NULL DEFAULT 0 COMMENT '同 biz_type 下默认模板',
  `version`       int          NOT NULL DEFAULT 1 COMMENT '模板版本号，保存即 +1',
  `status`        tinyint      NOT NULL DEFAULT 1 COMMENT '1 启用 0 停用',
  `remark`        varchar(512) DEFAULT NULL,
  `create_by` bigint DEFAULT NULL, `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` bigint DEFAULT NULL, `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`       tinyint      NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_print_template_code` (`template_code`, `deleted`),
  KEY `idx_print_template_biz` (`biz_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打印模板';

-- 6.2 打印参数（抬头单位、logo、页脚地址电话、水印开关、脱敏开关）
CREATE TABLE IF NOT EXISTS `print_setting` (
  `id`            bigint       NOT NULL AUTO_INCREMENT,
  `setting_key`   varchar(64)  NOT NULL COMMENT '配置键：org.name/org.logo/footer.contact/watermark.enabled/mask.enabled',
  `setting_value` varchar(1024) DEFAULT NULL,
  `remark`        varchar(255) DEFAULT NULL,
  `update_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_print_setting_key` (`setting_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打印全局参数';

-- 6.3 打印日志（打印、补打、下载、批量）
CREATE TABLE IF NOT EXISTS `print_log` (
  `id`            bigint       NOT NULL AUTO_INCREMENT,
  `template_code` varchar(64)  NOT NULL,
  `biz_type`      varchar(64)  NOT NULL,
  `biz_id`        bigint       DEFAULT NULL COMMENT '单张打印的业务主键；批量时为空',
  `biz_no`        varchar(64)  DEFAULT NULL COMMENT '业务单号快照：bill_no/serial_no/repair_no…',
  `action`        varchar(16)  NOT NULL DEFAULT 'PRINT' COMMENT 'PRINT 打印 / REPRINT 补打 / DOWNLOAD 下载 / BATCH 批量',
  `copies`        int          NOT NULL DEFAULT 1,
  `batch_id`      bigint       DEFAULT NULL COMMENT '批量批次ID',
  `operator`      varchar(64)  NOT NULL COMMENT '操作人用户名',
  `client_ip`     varchar(64)  DEFAULT NULL,
  `result`        tinyint      NOT NULL DEFAULT 1 COMMENT '1 成功 0 失败',
  `error_msg`     varchar(512) DEFAULT NULL,
  `cost_ms`       int          DEFAULT NULL,
  `create_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_print_log_biz` (`biz_type`, `biz_id`),
  KEY `idx_print_log_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打印日志';

-- 6.4 批量打印任务（异步）
CREATE TABLE IF NOT EXISTS `print_task` (
  `id`            bigint       NOT NULL AUTO_INCREMENT,
  `template_code` varchar(64)  NOT NULL,
  `params_json`   text         COMMENT '业务筛选参数/业务ID列表 JSON',
  `status`        tinyint      NOT NULL DEFAULT 0 COMMENT '0 排队 1 处理中 2 成功 3 失败 4 已下载',
  `total`         int          NOT NULL DEFAULT 0,
  `done`          int          NOT NULL DEFAULT 0,
  `file_path`     varchar(512) DEFAULT NULL COMMENT '生成文件相对路径（临时目录，24h 清理）',
  `error_msg`     varchar(512) DEFAULT NULL,
  `operator`      varchar(64)  NOT NULL,
  `create_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `finish_time`   datetime     DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_print_task_operator` (`operator`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='批量打印任务';

-- 全局参数初始值（已存在不覆盖）
INSERT IGNORE INTO `print_setting` (`setting_key`, `setting_value`, `remark`) VALUES
('org.name', 'XX 物业服务有限公司', '抬头单位（项目未关联物业公司时兜底）'),
('org.logo', '', '抬头 Logo 地址（https 或 /img/ 开头，留空不显示）'),
('org.phone', '400-880-1234', '客服电话'),
('org.address', '', '单位地址'),
('footer.note', '请妥善保管本单据，如有疑问请联系物业服务中心', '页脚提示语'),
('watermark.enabled', '1', '水印开关：1 开启 0 关闭'),
('mask.enabled', '1', '敏感信息脱敏开关：1 脱敏 0 明文（明文需 print:sensitive 权限）'),
('qr.verify-base', 'https://property.example.com/verify', '单据二维码验真地址前缀');
