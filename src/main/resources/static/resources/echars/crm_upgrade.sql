-- ============================================================
-- CRM 系统升级 SQL 脚本
-- 功能：客户管理增强、产品管理、跟进记录、订单回款、操作日志、通知消息
-- 执行前请备份数据库
-- ============================================================

USE crm;

-- ============================================================
-- 一、修改现有表
-- ============================================================

-- 1.1 user 表（客户）- 加字段
ALTER TABLE `user`
    ADD COLUMN `source` VARCHAR(50) DEFAULT NULL COMMENT '客户来源',
    ADD COLUMN `level` VARCHAR(20) DEFAULT NULL COMMENT '客户等级(A/B/C/D)',
    ADD COLUMN `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    ADD COLUMN `follow_status` VARCHAR(20) DEFAULT '未跟进' COMMENT '跟进状态(未跟进/跟进中/已成交/已流失)',
    ADD COLUMN `owner_id` BIGINT DEFAULT NULL COMMENT '负责人ID(关联account.id)',
    ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    ADD COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- 1.2 dept 表（部门）- 加字段
ALTER TABLE `dept`
    ADD COLUMN `parent_id` BIGINT DEFAULT NULL COMMENT '父部门ID',
    ADD COLUMN `manager_id` BIGINT DEFAULT NULL COMMENT '部门负责人ID(关联account.id)';

-- ============================================================
-- 二、新建表
-- ============================================================

-- 2.1 标签字典表
DROP TABLE IF EXISTS `tag`;
CREATE TABLE `tag` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL COMMENT '标签名称',
    `type` VARCHAR(20) DEFAULT 'CUSTOMER' COMMENT '标签类型',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='标签字典';

-- 2.2 客户-标签关联表
DROP TABLE IF EXISTS `user_tag`;
CREATE TABLE `user_tag` (
    `user_id` BIGINT NOT NULL COMMENT '客户ID',
    `tag_id` BIGINT NOT NULL COMMENT '标签ID',
    PRIMARY KEY (`user_id`, `tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='客户标签关联';

-- 2.3 跟进记录表
DROP TABLE IF EXISTS `follow_up`;
CREATE TABLE `follow_up` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '客户ID',
    `method` VARCHAR(20) NOT NULL COMMENT '跟进方式(电话/拜访/邮件/其他)',
    `content` TEXT COMMENT '跟进内容',
    `next_time` DATETIME DEFAULT NULL COMMENT '下次跟进时间',
    `create_by` BIGINT DEFAULT NULL COMMENT '跟进人ID(关联account.id)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '跟进时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='跟进记录';

-- 2.4 产品表
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL COMMENT '产品名称',
    `category` VARCHAR(50) DEFAULT NULL COMMENT '产品分类',
    `price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
    `stock` INT DEFAULT 0 COMMENT '库存数量',
    `description` TEXT COMMENT '产品描述',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='产品库';

-- 2.5 订单表
DROP TABLE IF EXISTS `order_info`;
CREATE TABLE `order_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '客户ID',
    `total_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '订单总金额',
    `status` VARCHAR(20) DEFAULT '进行中' COMMENT '订单状态(进行中/已完成/已取消)',
    `attachment` VARCHAR(255) DEFAULT NULL COMMENT '附件路径',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建人ID(关联account.id)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='订单/合同';

-- 2.6 订单明细表
DROP TABLE IF EXISTS `order_item`;
CREATE TABLE `order_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `product_id` BIGINT NOT NULL COMMENT '产品ID',
    `quantity` INT DEFAULT 1 COMMENT '数量',
    `price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='订单明细';

-- 2.7 回款计划表
DROP TABLE IF EXISTS `payment_plan`;
CREATE TABLE `payment_plan` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `planned_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '计划回款金额',
    `actual_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '实际回款金额',
    `planned_date` DATE DEFAULT NULL COMMENT '计划回款日期',
    `paid_date` DATE DEFAULT NULL COMMENT '实际回款日期',
    `status` VARCHAR(20) DEFAULT '未回款' COMMENT '回款状态(未回款/已回款/逾期)',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='回款计划';

-- 2.8 操作日志表
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `operator` VARCHAR(50) DEFAULT NULL COMMENT '操作人',
    `module` VARCHAR(50) DEFAULT NULL COMMENT '操作模块',
    `action` VARCHAR(50) DEFAULT NULL COMMENT '操作类型(新增/修改/删除/登录)',
    `target` VARCHAR(255) DEFAULT NULL COMMENT '操作对象',
    `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='操作日志';

-- 2.9 通知消息表
DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT DEFAULT NULL COMMENT '接收人ID(关联account.id)',
    `title` VARCHAR(200) NOT NULL COMMENT '通知标题',
    `content` TEXT COMMENT '通知内容',
    `type` VARCHAR(20) DEFAULT 'SYSTEM' COMMENT '通知类型(SYSTEM/ASSIGN/OVERDUE/TASK)',
    `is_read` TINYINT(1) DEFAULT 0 COMMENT '是否已读(0未读/1已读)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='通知消息';
