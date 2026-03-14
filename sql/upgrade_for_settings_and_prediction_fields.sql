-- Incremental upgrade for older databases.
-- Purpose:
-- 1. add tables needed by system settings
-- 2. keep prediction-related frontend/backend queries compatible
-- 3. avoid requiring the Python model service
--
-- Run this script on the existing application database.

SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `sys_config` (
  `config_id` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'config id',
  `config_key` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'config key',
  `config_value` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'config value',
  `config_desc` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'config description',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'created time',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'updated time',
  PRIMARY KEY (`config_id`),
  UNIQUE KEY `uk_sys_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='system config';

CREATE TABLE IF NOT EXISTS `sys_dict` (
  `dict_id` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'dict id',
  `dict_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'dict type',
  `dict_code` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'dict code',
  `dict_value` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'dict value',
  `sort_order` int DEFAULT '0' COMMENT 'sort order',
  `status` tinyint DEFAULT '1' COMMENT 'status: 0-disabled 1-enabled',
  `remark` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'remark',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'created time',
  PRIMARY KEY (`dict_id`),
  UNIQUE KEY `uk_dict_type_code` (`dict_type`, `dict_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='system dictionary';

CREATE TABLE IF NOT EXISTS `work_time_prediction` (
  `prediction_id` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'prediction id',
  `task_id` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'task id',
  `process_id` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'process id',
  `predicted_time` decimal(8,2) NOT NULL COMMENT 'predicted time in minutes',
  `prediction_model` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'prediction model',
  `confidence_score` decimal(5,2) DEFAULT NULL COMMENT 'confidence score',
  `features_used` text COLLATE utf8mb4_unicode_ci COMMENT 'features used as JSON',
  `actual_time` decimal(8,2) DEFAULT NULL COMMENT 'actual time for validation',
  `prediction_error` decimal(8,2) DEFAULT NULL COMMENT 'prediction error',
  `prediction_date` date DEFAULT NULL COMMENT 'prediction date',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'created time',
  PRIMARY KEY (`prediction_id`),
  KEY `idx_wtp_task_id` (`task_id`),
  KEY `idx_wtp_process_id` (`process_id`),
  KEY `idx_wtp_prediction_date` (`prediction_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='work time prediction';

SET @db_name = DATABASE();

SET @planned_time_exists = (
  SELECT COUNT(*)
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db_name
    AND TABLE_NAME = 'production_task'
    AND COLUMN_NAME = 'planned_time'
);

SET @planned_time_sql = IF(
  @planned_time_exists = 0,
  'ALTER TABLE `production_task` ADD COLUMN `planned_time` decimal(8,2) DEFAULT NULL COMMENT ''planned time in minutes'' AFTER `actual_end_time`',
  'SELECT 1'
);
PREPARE stmt FROM @planned_time_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

INSERT IGNORE INTO `sys_config` (`config_id`, `config_key`, `config_value`, `config_desc`)
VALUES
  (REPLACE(UUID(), '-', ''), 'SYSTEM_NAME', 'Car Assembly Management System', 'system name'),
  (REPLACE(UUID(), '-', ''), 'DEFAULT_PAGE_SIZE', '10', 'default page size'),
  (REPLACE(UUID(), '-', ''), 'SESSION_TIMEOUT', '30', 'session timeout in minutes'),
  (REPLACE(UUID(), '-', ''), 'PASSWORD_MIN_LENGTH', '6', 'minimum password length'),
  (REPLACE(UUID(), '-', ''), 'PRODUCTION_BEAT', '15', 'default production beat in minutes'),
  (REPLACE(UUID(), '-', ''), 'DAILY_TARGET', '20', 'default daily production target');

INSERT IGNORE INTO `sys_dict` (`dict_id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `status`, `remark`)
VALUES
  (REPLACE(UUID(), '-', ''), 'CAR_MODEL', 'SEDAN_A', 'Sedan A', 1, 1, 'default car model'),
  (REPLACE(UUID(), '-', ''), 'CAR_MODEL', 'SEDAN_B', 'Sedan B', 2, 1, 'default car model'),
  (REPLACE(UUID(), '-', ''), 'CAR_MODEL', 'SUV_COMPACT', 'SUV Compact', 3, 1, 'default car model'),
  (REPLACE(UUID(), '-', ''), 'CAR_MODEL', 'SUV_MID', 'SUV Mid', 4, 1, 'default car model'),
  (REPLACE(UUID(), '-', ''), 'CAR_MODEL', 'MPV_BUSINESS', 'MPV Business', 5, 1, 'default car model'),
  (REPLACE(UUID(), '-', ''), 'DEVICE_TYPE', 'LIFT', 'Lift', 1, 1, 'default device type'),
  (REPLACE(UUID(), '-', ''), 'DEVICE_TYPE', 'CRANE', 'Crane', 2, 1, 'default device type'),
  (REPLACE(UUID(), '-', ''), 'DEVICE_TYPE', 'FLUID_PUMP', 'Fluid Pump', 3, 1, 'default device type'),
  (REPLACE(UUID(), '-', ''), 'DEVICE_TYPE', 'DIAGNOSTIC', 'Diagnostic', 4, 1, 'default device type'),
  (REPLACE(UUID(), '-', ''), 'ORDER_STATUS', 'PENDING', 'Pending', 1, 1, 'order status'),
  (REPLACE(UUID(), '-', ''), 'ORDER_STATUS', 'IN_PROGRESS', 'In Progress', 2, 1, 'order status'),
  (REPLACE(UUID(), '-', ''), 'ORDER_STATUS', 'COMPLETED', 'Completed', 3, 1, 'order status'),
  (REPLACE(UUID(), '-', ''), 'ORDER_STATUS', 'CANCELLED', 'Cancelled', 4, 1, 'order status'),
  (REPLACE(UUID(), '-', ''), 'TASK_STATUS', 'PENDING', 'Pending', 1, 1, 'task status'),
  (REPLACE(UUID(), '-', ''), 'TASK_STATUS', 'READY', 'Ready', 2, 1, 'task status'),
  (REPLACE(UUID(), '-', ''), 'TASK_STATUS', 'PROCESSING', 'Processing', 3, 1, 'task status'),
  (REPLACE(UUID(), '-', ''), 'TASK_STATUS', 'COMPLETED', 'Completed', 4, 1, 'task status'),
  (REPLACE(UUID(), '-', ''), 'TASK_STATUS', 'EXCEPTION', 'Exception', 5, 1, 'task status'),
  (REPLACE(UUID(), '-', ''), 'RESOURCE_STATUS', 'IDLE', 'Idle', 1, 1, 'resource status'),
  (REPLACE(UUID(), '-', ''), 'RESOURCE_STATUS', 'BUSY', 'Busy', 2, 1, 'resource status'),
  (REPLACE(UUID(), '-', ''), 'RESOURCE_STATUS', 'MAINTENANCE', 'Maintenance', 3, 1, 'resource status'),
  (REPLACE(UUID(), '-', ''), 'RESOURCE_STATUS', 'FAULT', 'Fault', 4, 1, 'resource status');
