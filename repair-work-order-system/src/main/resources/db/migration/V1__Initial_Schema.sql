-- V1__Initial_Schema.sql
-- Create database tables for repair work order system

-- Users table
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `real_name` VARCHAR(100),
  `phone` VARCHAR(20),
  `email` VARCHAR(100),
  `department_id` BIGINT,
  `role_id` BIGINT,
  `status` TINYINT DEFAULT 1 COMMENT '1:active, 0:inactive',
  `wechat_openid` VARCHAR(100),
  `last_login_time` DATETIME,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX idx_username (username),
  INDEX idx_department_id (department_id),
  INDEX idx_role_id (role_id),
  INDEX idx_wechat_openid (wechat_openid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
-- Departments table
CREATE TABLE IF NOT EXISTS `department` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(100) NOT NULL,
  `parent_id` BIGINT,
  `description` TEXT,
  `sort_order` INT DEFAULT 0,
  `status` TINYINT DEFAULT 1,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX idx_parent_id (parent_id),
  INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Roles table
CREATE TABLE IF NOT EXISTS `role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(50) NOT NULL UNIQUE,
  `description` TEXT,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Permissions table
CREATE TABLE IF NOT EXISTS `permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(100) NOT NULL UNIQUE,
  `code` VARCHAR(100) NOT NULL UNIQUE,
  `description` TEXT,
  `resource` VARCHAR(255),
  `action` VARCHAR(50),
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX idx_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Role-Permission mapping table
CREATE TABLE IF NOT EXISTS `role_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `role_id` BIGINT NOT NULL,
  `permission_id` BIGINT NOT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_role_permission (role_id, permission_id),
  INDEX idx_role_id (role_id),
  INDEX idx_permission_id (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Maintenance Teams table
CREATE TABLE IF NOT EXISTS `maintenance_team` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(100) NOT NULL,
  `leader_id` BIGINT,
  `description` TEXT,
  `status` TINYINT DEFAULT 1,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX idx_leader_id (leader_id),
  INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Team Members table
CREATE TABLE IF NOT EXISTS `team_member` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `team_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_team_user (team_id, user_id),
  INDEX idx_team_id (team_id),
  INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Fault Categories table
CREATE TABLE IF NOT EXISTS `fault_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(100) NOT NULL,
  `parent_id` BIGINT,
  `description` TEXT,
  `sort_order` INT DEFAULT 0,
  `status` TINYINT DEFAULT 1,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX idx_parent_id (parent_id),
  INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Areas table (buildings, floors, rooms)
CREATE TABLE IF NOT EXISTS `area` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(100) NOT NULL,
  `type` VARCHAR(50) COMMENT 'building, floor, room, public_area',
  `parent_id` BIGINT,
  `address` VARCHAR(255),
  `contact_person` VARCHAR(100),
  `contact_phone` VARCHAR(20),
  `notes` TEXT,
  `sort_order` INT DEFAULT 0,
  `status` TINYINT DEFAULT 1,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX idx_parent_id (parent_id),
  INDEX idx_type (type),
  INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Work Orders table
CREATE TABLE IF NOT EXISTS `work_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `work_order_no` VARCHAR(50) NOT NULL UNIQUE,
  `reporter_id` BIGINT NOT NULL,
  `area_id` BIGINT NOT NULL,
  `fault_category_id` BIGINT NOT NULL,
  `description` TEXT,
  `status` VARCHAR(50) DEFAULT 'pending_dispatch' COMMENT 'pending_dispatch, dispatched, in_progress, pending_acceptance, completed, closed, rejected',
  `assigned_user_id` BIGINT,
  `assigned_team_id` BIGINT,
  `priority` TINYINT DEFAULT 1 COMMENT '1:low, 2:medium, 3:high',
  `start_time` DATETIME,
  `completion_time` DATETIME,
  `acceptance_time` DATETIME,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX idx_work_order_no (work_order_no),
  INDEX idx_reporter_id (reporter_id),
  INDEX idx_area_id (area_id),
  INDEX idx_fault_category_id (fault_category_id),
  INDEX idx_status (status),
  INDEX idx_assigned_user_id (assigned_user_id),
  INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Work Order Status History table
CREATE TABLE IF NOT EXISTS `work_order_status_history` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `work_order_id` BIGINT NOT NULL,
  `old_status` VARCHAR(50),
  `new_status` VARCHAR(50),
  `operator_id` BIGINT,
  `remark` TEXT,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_work_order_id (work_order_id),
  INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Work Order Attachments table
CREATE TABLE IF NOT EXISTS `work_order_attachment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `work_order_id` BIGINT NOT NULL,
  `file_name` VARCHAR(255),
  `file_path` VARCHAR(500),
  `file_size` BIGINT,
  `file_type` VARCHAR(50),
  `uploaded_by` BIGINT,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_work_order_id (work_order_id),
  INDEX idx_uploaded_by (uploaded_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dispatch Records table
CREATE TABLE IF NOT EXISTS `dispatch_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `work_order_id` BIGINT NOT NULL,
  `assigned_user_id` BIGINT,
  `assigned_team_id` BIGINT,
  `dispatch_type` VARCHAR(50) COMMENT 'manual, intelligent',
  `dispatch_notes` TEXT,
  `dispatcher_id` BIGINT,
  `dispatch_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_work_order_id (work_order_id),
  INDEX idx_assigned_user_id (assigned_user_id),
  INDEX idx_dispatch_time (dispatch_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Acceptance Records table
CREATE TABLE IF NOT EXISTS `acceptance_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `work_order_id` BIGINT NOT NULL UNIQUE,
  `acceptor_id` BIGINT,
  `acceptance_status` VARCHAR(50) COMMENT 'accepted, rejected',
  `rejection_reason` TEXT,
  `acceptance_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_work_order_id (work_order_id),
  INDEX idx_acceptor_id (acceptor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Evaluations table
CREATE TABLE IF NOT EXISTS `evaluation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `work_order_id` BIGINT NOT NULL UNIQUE,
  `evaluator_id` BIGINT,
  `rating` TINYINT COMMENT '1-5 stars',
  `timeliness_rating` TINYINT,
  `quality_rating` TINYINT,
  `attitude_rating` TINYINT,
  `comments` TEXT,
  `is_anonymous` TINYINT DEFAULT 0,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_work_order_id (work_order_id),
  INDEX idx_evaluator_id (evaluator_id),
  INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Notifications table
CREATE TABLE IF NOT EXISTS `notification` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `recipient_id` BIGINT NOT NULL,
  `title` VARCHAR(255),
  `content` TEXT,
  `type` VARCHAR(50) COMMENT 'new_order, dispatch, completion, timeout, evaluation',
  `related_id` BIGINT COMMENT 'work_order_id or other related entity id',
  `channel` VARCHAR(50) COMMENT 'wechat, in_app',
  `status` VARCHAR(50) DEFAULT 'unread' COMMENT 'unread, read',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `read_at` DATETIME,
  INDEX idx_recipient_id (recipient_id),
  INDEX idx_status (status),
  INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Login Logs table
CREATE TABLE IF NOT EXISTS `login_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `user_id` BIGINT,
  `username` VARCHAR(50),
  `ip_address` VARCHAR(50),
  `user_agent` VARCHAR(500),
  `login_status` VARCHAR(50) COMMENT 'success, failed',
  `failure_reason` VARCHAR(255),
  `login_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user_id (user_id),
  INDEX idx_login_time (login_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Operation Logs table
CREATE TABLE IF NOT EXISTS `operation_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `operator_id` BIGINT,
  `operator_name` VARCHAR(100),
  `operation_type` VARCHAR(50) COMMENT 'create, update, delete, export',
  `resource_type` VARCHAR(50),
  `resource_id` BIGINT,
  `old_value` LONGTEXT,
  `new_value` LONGTEXT,
  `ip_address` VARCHAR(50),
  `operation_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_operator_id (operator_id),
  INDEX idx_operation_time (operation_time),
  INDEX idx_resource_type (resource_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Backup Records table
CREATE TABLE IF NOT EXISTS `backup_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `backup_file` VARCHAR(255),
  `backup_size` BIGINT,
  `backup_type` VARCHAR(50) COMMENT 'manual, automatic',
  `backup_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `restore_status` VARCHAR(50),
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_backup_time (backup_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- System Configuration table
CREATE TABLE IF NOT EXISTS `system_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `config_key` VARCHAR(100) NOT NULL UNIQUE,
  `config_value` LONGTEXT,
  `description` TEXT,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
