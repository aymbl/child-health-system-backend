SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP DATABASE IF EXISTS `child_health_management`;
CREATE DATABASE `child_health_management` CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `child_health_management`;

-- =====================================
-- 儿童健康管理系统初始化脚本（UTF-8 修复版）
-- 核心表：users、children、appointments、check_record、
-- growth_record、notice、vaccination_record、vaccine_reminder
-- 说明：
-- 1. 本文件为可直接执行的重建脚本
-- 2. users.password 已使用 BCrypt 哈希
-- 3. 测试账号原始密码仍为：123456
-- =====================================

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` char(60) NOT NULL COMMENT '密码哈希',
  `real_name` varchar(50) NOT NULL COMMENT '真实姓名',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `gender` enum('男','女','其他') DEFAULT '其他' COMMENT '性别',
  `role` enum('admin','doctor','parent') NOT NULL COMMENT '角色',
  `status` tinyint DEFAULT 1 COMMENT '状态：1启用 0禁用',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_users_username` (`username`),
  KEY `idx_users_role` (`role`),
  KEY `idx_users_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

INSERT INTO `users` VALUES
(1, 'admin011', '$2a$10$jvgurHxT7RWaZO/SG5RG/ubCxPUXEl2sI0Bc5jfo6A4qaOHr4xKPW', '超级管理员', '13800000001', 'admin@test.com', '男', 'admin', 1, '2026-03-25 14:30:32', '2026-03-28 09:58:59'),
(2, 'doctor011', '$2a$10$H.xheeqn9z5LuJBUTAeAqeGayj3slKnWCxwl1ajEVEwC9mltJeoV2', '张医生', '13800000002', 'doctor@test.com', '男', 'doctor', 1, '2026-03-25 14:30:32', '2026-03-28 09:55:45'),
(3, 'parent01', '$2a$10$1mghRkApc17azZMR8aOWheRxJ6iM9.D8nJx8BeEiER6IfbXL1KHSu', '李家长', '13800000003', 'parent@test.com', '女', 'parent', 1, '2026-03-25 14:30:32', '2026-03-25 14:30:32'),
(4, 'doctor012', '$2a$10$v/F1b8TBGkRAhiu5fAvYwuxWx/Id6iilNUBJcg1nM1TVRVj5Lwrsy', '王医生', '13800000004', 'doctor2@test.com', '女', 'doctor', 1, '2026-04-07 18:10:00', '2026-04-07 18:10:00'),
(5, 'parent02', '$2a$10$MhFu6bddyRqy9aXcomBrJ.yaW0zhUHcXQLIvDNj1crWMEEGoEjfie', '张家长', '13800000005', 'parent2@test.com', '男', 'parent', 1, '2026-04-07 18:11:00', '2026-04-07 18:11:00'),
(6, 'parent03', '$2a$10$QgzSyYPSnp1XlM3NHO1ZU.PfQ8i8ZiktPisdcYOopX8XkHoLRCqsC', '王家长', '13800000006', 'parent3@test.com', '女', 'parent', 1, '2026-04-07 18:12:00', '2026-04-07 18:12:00');

-- ----------------------------
-- Table structure for children
-- ----------------------------
DROP TABLE IF EXISTS `children`;
CREATE TABLE `children` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '儿童ID',
  `name` varchar(50) NOT NULL COMMENT '儿童姓名',
  `gender` enum('男','女') NOT NULL COMMENT '性别',
  `birth_date` date NOT NULL COMMENT '出生日期',
  `parent_id` int NOT NULL COMMENT '家长用户ID',
  `blood_type` varchar(10) DEFAULT NULL COMMENT '血型',
  `allergy_history` varchar(255) DEFAULT NULL COMMENT '过敏史',
  `birth_height` decimal(5,2) DEFAULT NULL COMMENT '出生身高(cm)',
  `birth_weight` decimal(5,2) DEFAULT NULL COMMENT '出生体重(kg)',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_children_parent` (`parent_id`),
  KEY `idx_children_name` (`name`),
  CONSTRAINT `fk_children_parent` FOREIGN KEY (`parent_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='儿童信息表';

INSERT INTO `children` VALUES
(1, '小红', '女', '2021-08-12', 3, 'B', '鸡蛋过敏', 49.00, 3.00, '测试数据1', '2026-03-25 14:30:32', '2026-03-25 14:30:32'),
(2, '小军', '男', '2022-03-15', 3, 'O', '无', 51.20, 3.40, '测试数据2', '2026-03-25 14:30:32', '2026-03-25 14:30:32'),
(4, '小刚', '男', '2023-01-01', 3, 'AB', '无', 55.00, 3.20, '前端新增和删除测试', '2026-03-26 14:10:47', '2026-03-26 14:16:00'),
(5, '小雨', '女', '2022-11-06', 5, 'A', '无', 50.50, 3.20, '新增测试儿童数据', '2026-04-07 18:20:00', '2026-04-07 18:20:00'),
(6, '小乐', '男', '2021-12-18', 5, 'B', '牛奶轻微过敏', 49.80, 3.10, '二胎测试数据', '2026-04-07 18:21:00', '2026-04-07 18:21:00'),
(7, '小安', '女', '2023-06-03', 6, 'O', '无', 48.90, 2.95, '家长端查看测试', '2026-04-07 18:22:00', '2026-04-07 18:22:00');

-- ----------------------------
-- Table structure for appointments
-- ----------------------------
DROP TABLE IF EXISTS `appointments`;
CREATE TABLE `appointments` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `parent_id` int NOT NULL COMMENT '家长ID',
  `child_id` int NOT NULL COMMENT '儿童ID',
  `doctor_id` int NOT NULL COMMENT '医生ID',
  `appointment_time` datetime NOT NULL COMMENT '预约时间',
  `status` varchar(20) DEFAULT '待确认' COMMENT '预约状态',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_appointments_parent` (`parent_id`),
  KEY `idx_appointments_child` (`child_id`),
  KEY `idx_appointments_doctor` (`doctor_id`),
  KEY `idx_appointments_time` (`appointment_time`),
  CONSTRAINT `fk_appointments_parent` FOREIGN KEY (`parent_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_appointments_child` FOREIGN KEY (`child_id`) REFERENCES `children` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_appointments_doctor` FOREIGN KEY (`doctor_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='预约挂号表';

INSERT INTO `appointments` VALUES
(1, 3, 1, 2, '2026-03-26 09:30:00', '待确认', '孩子最近有点咳嗽，想检查一下', '2026-03-25 14:30:32', '2026-03-25 14:30:32'),
(2, 3, 1, 2, '2026-03-27 14:00:00', '待就诊', '常规体检预约', '2026-03-25 14:30:32', '2026-04-05 10:23:51'),
(6, 3, 2, 2, '2026-04-08 09:00:00', '待确认', '小军近期食欲一般，预约检查', '2026-04-07 18:30:00', '2026-04-07 18:30:00'),
(7, 3, 4, 4, '2026-04-09 10:30:00', '已确认', '小刚常规复诊', '2026-04-07 18:31:00', '2026-04-07 18:31:00'),
(8, 5, 5, 2, '2026-04-10 14:00:00', '待就诊', '小雨体检复查', '2026-04-07 18:32:00', '2026-04-07 18:32:00'),
(9, 5, 6, 4, '2026-04-11 15:30:00', '已完成', '小乐过敏情况复查', '2026-04-07 18:33:00', '2026-04-07 18:33:00'),
(10, 6, 7, 2, '2026-04-12 08:45:00', '已取消', '家长临时有事取消预约', '2026-04-07 18:34:00', '2026-04-07 18:34:00'),
(11, 6, 7, 4, '2026-04-13 10:15:00', '已拒绝', '医生时间冲突，建议家长重新预约', '2026-04-07 18:35:00', '2026-04-07 18:35:00');

-- ----------------------------
-- Table structure for check_record
-- ----------------------------
DROP TABLE IF EXISTS `check_record`;
CREATE TABLE `check_record` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '体检记录ID',
  `child_id` int NOT NULL COMMENT '儿童ID',
  `doctor_id` int NOT NULL COMMENT '医生ID',
  `check_date` datetime NOT NULL COMMENT '体检时间',
  `height` decimal(5,2) DEFAULT NULL COMMENT '身高(cm)',
  `weight` decimal(5,2) DEFAULT NULL COMMENT '体重(kg)',
  `temperature` decimal(4,1) DEFAULT NULL COMMENT '体温(℃)',
  `heart_rate` int DEFAULT NULL COMMENT '心率',
  `blood_pressure` varchar(20) DEFAULT NULL COMMENT '血压',
  `result` varchar(255) DEFAULT NULL COMMENT '体检结果',
  `suggestion` varchar(255) DEFAULT NULL COMMENT '医生建议',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_check_record_child` (`child_id`),
  KEY `idx_check_record_doctor` (`doctor_id`),
  KEY `idx_check_record_date` (`check_date`),
  CONSTRAINT `fk_check_record_child` FOREIGN KEY (`child_id`) REFERENCES `children` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_check_record_doctor` FOREIGN KEY (`doctor_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='体检记录表';

INSERT INTO `check_record` VALUES
(1, 4, 2, '2026-03-20 10:00:00', 95.50, 14.20, 36.8, 98, '100/65', '整体正常', '保持均衡饮食，注意休息', '首次体检记录', '2026-03-25 14:30:32', '2026-03-27 00:52:18'),
(2, 2, 2, '2026-03-21 09:30:00', 98.00, 15.00, 36.7, 96, '102/66', '整体正常', '继续观察生长发育情况', '测试体检记录1', '2026-03-25 14:30:32', '2026-03-27 00:38:40'),
(3, 1, 2, '2026-03-25 10:00:00', 96.50, 14.80, 36.7, 95, '100/65', '整体正常', '注意饮食均衡，多运动', '复查记录', '2026-03-25 14:36:50', '2026-03-25 14:36:50'),
(6, 4, 2, '2026-04-01 09:20:00', 96.80, 15.00, 36.6, 97, '101/66', '整体正常', '继续保持规律作息', '阶段性复查', '2026-04-07 18:40:00', '2026-04-07 18:40:00'),
(7, 5, 2, '2026-04-02 10:00:00', 90.20, 13.60, 36.7, 98, '99/64', '发育正常', '注意补充营养', '新增儿童首次体检', '2026-04-07 18:41:00', '2026-04-07 18:41:00'),
(8, 6, 4, '2026-04-03 14:10:00', 94.50, 14.30, 36.8, 100, '102/65', '轻微过敏倾向', '减少高敏食物摄入', '过敏随访', '2026-04-07 18:42:00', '2026-04-07 18:42:00'),
(9, 7, 2, '2026-04-04 11:00:00', 82.40, 11.50, 36.5, 96, '98/62', '整体良好', '定期复查即可', '家长端查看测试', '2026-04-07 18:43:00', '2026-04-07 18:43:00');

-- ----------------------------
-- Table structure for growth_record
-- ----------------------------
DROP TABLE IF EXISTS `growth_record`;
CREATE TABLE `growth_record` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '成长记录ID',
  `child_id` int NOT NULL COMMENT '儿童ID',
  `doctor_id` int DEFAULT NULL COMMENT '记录医生ID',
  `record_date` date NOT NULL COMMENT '记录日期',
  `height` decimal(5,2) DEFAULT NULL COMMENT '身高(cm)',
  `weight` decimal(5,2) DEFAULT NULL COMMENT '体重(kg)',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_growth_child` (`child_id`),
  KEY `idx_growth_doctor` (`doctor_id`),
  KEY `idx_growth_record_date` (`record_date`),
  CONSTRAINT `fk_growth_child` FOREIGN KEY (`child_id`) REFERENCES `children` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_growth_doctor` FOREIGN KEY (`doctor_id`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='成长记录表';

INSERT INTO `growth_record` VALUES
(1, 2, 2, '2026-04-07', 98.50, 15.80, '成长情况正常', '2026-04-07 11:14:52', '2026-04-07 12:04:28'),
(3, 4, 2, '2026-04-07', 96.20, 14.80, '成长状态良好', '2026-04-07 12:05:04', '2026-04-07 14:33:50'),
(5, 2, 2, '2025-03-13', 78.00, 11.60, '健康', '2026-04-07 14:34:27', '2026-04-07 14:34:43'),
(6, 1, 2, '2025-09-12', 84.50, 11.90, '成长记录补充1', '2026-04-07 18:50:00', '2026-04-07 18:50:00'),
(7, 1, 2, '2026-01-12', 89.30, 13.20, '成长记录补充2', '2026-04-07 18:51:00', '2026-04-07 18:51:00'),
(8, 1, 2, '2026-04-05', 96.90, 14.90, '成长记录补充3', '2026-04-07 18:52:00', '2026-04-07 18:52:00'),
(9, 5, 2, '2026-04-05', 90.20, 13.60, '小雨成长记录', '2026-04-07 18:53:00', '2026-04-07 18:53:00'),
(10, 6, 4, '2026-04-05', 94.50, 14.30, '小乐成长记录', '2026-04-07 18:54:00', '2026-04-07 18:54:00'),
(11, 7, 2, '2026-04-05', 82.40, 11.50, '小安成长记录', '2026-04-07 18:55:00', '2026-04-07 18:55:00');

-- ----------------------------
-- Table structure for notice
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '通知ID',
  `title` varchar(100) NOT NULL COMMENT '通知标题',
  `content` text NOT NULL COMMENT '通知内容',
  `publisher_id` int NOT NULL COMMENT '发布人ID',
  `status` tinyint DEFAULT 1 COMMENT '状态：1发布 0下线',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `category` varchar(50) DEFAULT '系统通知' COMMENT '通知分类',
  `is_top` tinyint DEFAULT 0 COMMENT '是否置顶：0否 1是',
  PRIMARY KEY (`id`),
  KEY `idx_notice_publisher` (`publisher_id`),
  KEY `idx_notice_status` (`status`),
  KEY `idx_notice_top` (`is_top`),
  CONSTRAINT `fk_notice_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='系统通知表';

INSERT INTO `notice` VALUES
(1, '体检安排通知（已更新）', '请各位家长按时带儿童到院参加体检，并提前10分钟到场。', 1, 0, '2026-03-25 14:30:32', '2026-03-25 14:48:57', '系统通知', 0),
(2, '预约提醒', '请家长按照预约时间准时到院检查。', 1, 1, '2026-03-25 14:30:32', '2026-03-25 14:30:32', '系统通知', 0),
(3, '体检安排通知', '请各位家长按时带儿童到院参加体检。', 1, 1, '2026-03-25 14:46:59', '2026-03-25 14:46:59', '系统通知', 0),
(4, '测试新增通知', '测试数据3', 1, 1, '2026-03-26 14:39:50', '2026-03-26 23:27:08', '系统通知', 0),
(5, '春季体检时间调整通知', '因门诊安排调整，春季体检时间变更为本周五上午，请家长提前安排好时间。', 1, 1, '2026-04-07 19:00:00', '2026-04-07 19:00:00', '体检通知', 1),
(6, '疫苗接种温馨提醒', '近期将开展常规疫苗接种，请家长留意孩子的接种计划并按时到院。', 1, 1, '2026-04-07 19:01:00', '2026-04-07 19:01:00', '疫苗通知', 0),
(7, '系统维护通知', '系统将于本周日晚进行短时维护，届时部分功能可能暂时不可用。', 1, 1, '2026-04-07 19:02:00', '2026-04-07 19:02:00', '系统通知', 0),
(8, '家长问卷填写提醒', '请各位家长在本周内完成儿童健康随访问卷填写。', 1, 1, '2026-04-07 19:03:00', '2026-04-07 19:03:00', '问卷通知', 0);

-- ----------------------------
-- Table structure for vaccination_record
-- ----------------------------
DROP TABLE IF EXISTS `vaccination_record`;
CREATE TABLE `vaccination_record` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '接种记录ID',
  `child_id` int NOT NULL COMMENT '儿童ID',
  `vaccine_name` varchar(100) NOT NULL COMMENT '疫苗名称',
  `vaccination_date` date DEFAULT NULL COMMENT '接种日期',
  `next_due_date` date DEFAULT NULL COMMENT '下次接种日期',
  `status` varchar(20) DEFAULT '已接种' COMMENT '接种状态：接种记录表示已完成结果',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `doctor_id` int DEFAULT NULL COMMENT '登记医生ID',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_vaccination_child` (`child_id`),
  KEY `idx_vaccination_doctor` (`doctor_id`),
  KEY `idx_vaccination_status` (`status`),
  KEY `idx_vaccination_next_due_date` (`next_due_date`),
  CONSTRAINT `fk_vaccination_child` FOREIGN KEY (`child_id`) REFERENCES `children` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_vaccination_doctor` FOREIGN KEY (`doctor_id`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='疫苗接种记录表';

INSERT INTO `vaccination_record` VALUES
(1, 1, '乙肝疫苗第二针', '2026-01-15', '2026-04-10', '已接种', '接种后状态良好', 2, '2026-04-07 19:10:00', '2026-04-07 19:10:00'),
(2, 2, '脊灰疫苗', '2026-02-20', '2026-05-20', '已接种', '按计划完成接种', 2, '2026-04-07 19:11:00', '2026-04-07 19:11:00'),
(3, 4, '百白破疫苗', '2026-04-15', '2026-10-15', '已接种', '已完成加强针接种，未见异常反应', 4, '2026-04-07 19:12:00', '2026-04-15 10:30:00'),
(4, 5, '麻腮风疫苗', '2026-03-28', '2026-09-28', '已接种', '无异常反应', 2, '2026-04-07 19:13:00', '2026-04-07 19:13:00'),
(5, 6, '流感疫苗', '2026-04-18', '2026-10-18', '已接种', '季节性流感疫苗已完成接种', 4, '2026-04-07 19:14:00', '2026-04-18 10:20:00'),
(6, 7, '乙脑疫苗', '2026-04-20', '2027-04-20', '已接种', '首次乙脑疫苗接种完成', 2, '2026-04-07 19:15:00', '2026-04-20 09:40:00');

-- ----------------------------
-- Table structure for vaccine_reminder
-- ----------------------------
DROP TABLE IF EXISTS `vaccine_reminder`;
CREATE TABLE `vaccine_reminder` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '提醒ID',
  `child_id` int NOT NULL COMMENT '儿童ID',
  `doctor_id` int DEFAULT NULL COMMENT '负责医生ID',
  `vaccine_name` varchar(100) NOT NULL COMMENT '疫苗名称',
  `scheduled_date` date NOT NULL COMMENT '应接种日期',
  `reminder_date` date DEFAULT NULL COMMENT '提醒日期',
  `status` varchar(20) NOT NULL DEFAULT '待确认' COMMENT '状态：待确认/已确认/已拒绝/已接种/已过期',
  `vaccinated_date` date DEFAULT NULL COMMENT '实际接种日期',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_vaccine_child_id` (`child_id`),
  KEY `idx_vaccine_doctor_id` (`doctor_id`),
  KEY `idx_vaccine_status` (`status`),
  KEY `idx_vaccine_scheduled_date` (`scheduled_date`),
  CONSTRAINT `fk_vaccine_child` FOREIGN KEY (`child_id`) REFERENCES `children` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_vaccine_doctor` FOREIGN KEY (`doctor_id`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='疫苗申请与提醒表';

INSERT INTO `vaccine_reminder`
(`id`, `child_id`, `doctor_id`, `vaccine_name`, `scheduled_date`, `reminder_date`, `status`, `vaccinated_date`, `remark`, `created_at`, `updated_at`) VALUES
(1, 1, 2, '乙肝疫苗第三针', '2026-04-10', '2026-04-07', '已确认', NULL, '请按时到院接种', '2026-04-07 19:20:00', '2026-04-07 19:20:00'),
(2, 2, 2, '麻腮风疫苗', '2026-03-20', '2026-03-17', '已过期', NULL, '已超过建议接种时间，建议尽快补种', '2026-04-07 19:21:00', '2026-04-07 19:21:00'),
(3, 4, 2, '百白破加强针', '2026-04-15', '2026-04-12', '待确认', NULL, '接种前避免感冒发热', '2026-04-07 19:22:00', '2026-04-07 19:22:00'),
(4, 5, 4, '流感疫苗', '2026-04-18', '2026-04-15', '已确认', NULL, '季节性流感接种提醒', '2026-04-07 19:23:00', '2026-04-07 19:23:00'),
(5, 6, 4, '水痘疫苗', '2026-04-05', '2026-04-02', '已过期', NULL, '请尽快补种', '2026-04-07 19:24:00', '2026-04-07 19:24:00'),
(6, 7, 4, '乙脑疫苗', '2026-04-20', '2026-04-17', '待确认', NULL, '首次接种，请携带儿童接种本', '2026-04-07 19:25:00', '2026-04-07 19:25:00'),
(7, 1, 2, '脊灰疫苗加强针', '2026-02-18', '2026-02-15', '已接种', '2026-02-18', '已完成本次接种', '2026-04-07 19:26:00', '2026-04-07 19:26:00'),
(8, 5, 2, '轮状病毒疫苗', '2026-04-22', '2026-04-19', '已拒绝', NULL, '儿童近期身体不适，医生建议暂缓申请', '2026-04-07 19:27:00', '2026-04-07 19:27:00');

-- ----------------------------
-- Table structure for feedback
-- ----------------------------
DROP TABLE IF EXISTS `feedback`;
CREATE TABLE `feedback` (
  `id` int NOT NULL AUTO_INCREMENT,
  `type` varchar(20) NOT NULL COMMENT 'suggestion/system/doctor',
  `user_id` int NOT NULL,
  `target_doctor_id` int DEFAULT NULL,
  `title` varchar(100) NOT NULL,
  `content` text NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'pending',
  `reply_content` text DEFAULT NULL,
  `reply_admin_id` int DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_feedback_type` (`type`),
  KEY `idx_feedback_user_id` (`user_id`),
  KEY `idx_feedback_target_doctor_id` (`target_doctor_id`),
  KEY `idx_feedback_status` (`status`),
  CONSTRAINT `fk_feedback_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_feedback_target_doctor` FOREIGN KEY (`target_doctor_id`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `fk_feedback_reply_admin` FOREIGN KEY (`reply_admin_id`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户反馈表';

INSERT INTO `feedback` VALUES
(1, 'suggestion', 3, NULL, '家长端页面建议', '希望预约列表能够更清楚地展示最新处理状态。', 'pending', NULL, NULL, '2026-04-08 10:00:00', '2026-04-08 10:00:00'),
(2, 'doctor', 5, 2, '就诊沟通反馈', '本次问诊流程比较顺畅，希望候诊说明可以再清楚一些。', 'replied', '已收到，我们会继续优化预约候诊说明。', 1, '2026-04-08 11:00:00', '2026-04-08 14:30:00'),
(3, 'system', 6, NULL, '系统使用反馈', '高峰时段家长端疫苗提醒页面加载略慢。', 'processing', NULL, NULL, '2026-04-09 09:15:00', '2026-04-09 09:15:00'),
(4, 'doctor', 3, 4, '医生沟通建议', '希望医生在体检后给出更明确的饮食和用药说明。', 'pending', NULL, NULL, '2026-04-09 15:20:00', '2026-04-09 15:20:00'),
(5, 'system', 5, NULL, '个人信息修改反馈', '个人信息页面资料已经完成修正。', 'closed', '问题已记录并关闭。', 1, '2026-04-10 10:10:00', '2026-04-10 15:00:00');

-- ----------------------------
-- Table structure for questionnaire_template
-- ----------------------------
DROP TABLE IF EXISTS `questionnaire_template`;
CREATE TABLE `questionnaire_template` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '模板ID',
  `code` varchar(50) NOT NULL COMMENT '模板编码',
  `name` varchar(100) NOT NULL COMMENT '模板名称',
  `version` int NOT NULL DEFAULT 1 COMMENT '模板版本',
  `description` varchar(255) DEFAULT NULL COMMENT '模板说明',
  `questions_json` json NOT NULL COMMENT '固定题目JSON',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_questionnaire_template_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='固定随访问卷模板';

INSERT INTO `questionnaire_template` VALUES
(1, 'followup_v1', '儿童健康随访问卷', 1, '固定版通用随访问卷，供家长按孩子近期情况填写。', JSON_ARRAY(
  JSON_OBJECT('key', 'sleep_quality', 'label', '最近一周孩子睡眠情况如何？', 'type', 'radio', 'required', true, 'options', JSON_ARRAY('很好', '一般', '较差')),
  JSON_OBJECT('key', 'appetite', 'label', '最近食欲如何？', 'type', 'radio', 'required', true, 'options', JSON_ARRAY('正常', '一般', '较差')),
  JSON_OBJECT('key', 'mental_status', 'label', '最近精神状态如何？', 'type', 'radio', 'required', true, 'options', JSON_ARRAY('很好', '一般', '较差')),
  JSON_OBJECT('key', 'recent_discomfort', 'label', '最近是否有发热、咳嗽、腹泻等不适？', 'type', 'textarea', 'required', false),
  JSON_OBJECT('key', 'daily_adjustment', 'label', '是否按医生建议进行饮食或作息调整？', 'type', 'radio', 'required', true, 'options', JSON_ARRAY('一直坚持', '部分做到', '尚未做到')),
  JSON_OBJECT('key', 'parent_remark', 'label', '家长是否还有其他需要补充说明的情况？', 'type', 'textarea', 'required', false)
), 1, '2026-04-10 16:00:00', '2026-04-10 16:00:00');

-- ----------------------------
-- Table structure for questionnaire_submission
-- ----------------------------
DROP TABLE IF EXISTS `questionnaire_submission`;
CREATE TABLE `questionnaire_submission` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '提交记录ID',
  `template_id` int NOT NULL COMMENT '模板ID',
  `child_id` int NOT NULL COMMENT '儿童ID',
  `parent_id` int NOT NULL COMMENT '家长ID',
  `doctor_id` int DEFAULT NULL COMMENT '关联医生ID',
  `answers_json` json NOT NULL COMMENT '问卷答案JSON',
  `summary` varchar(255) DEFAULT NULL COMMENT '摘要',
  `submitted_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_questionnaire_submission_template_id` (`template_id`),
  KEY `idx_questionnaire_submission_child_id` (`child_id`),
  KEY `idx_questionnaire_submission_parent_id` (`parent_id`),
  KEY `idx_questionnaire_submission_doctor_id` (`doctor_id`),
  KEY `idx_questionnaire_submission_submitted_at` (`submitted_at`),
  CONSTRAINT `fk_questionnaire_submission_template` FOREIGN KEY (`template_id`) REFERENCES `questionnaire_template` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_questionnaire_submission_child` FOREIGN KEY (`child_id`) REFERENCES `children` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_questionnaire_submission_parent` FOREIGN KEY (`parent_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_questionnaire_submission_doctor` FOREIGN KEY (`doctor_id`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='儿童健康随访问卷提交记录';

SET FOREIGN_KEY_CHECKS = 1;
