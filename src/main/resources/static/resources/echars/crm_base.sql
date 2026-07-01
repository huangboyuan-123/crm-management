-- ============================================================
-- CRM 系统完整建库脚本
-- 使用前：CREATE DATABASE IF NOT EXISTS crm DEFAULT CHARSET utf8;
-- ============================================================

USE crm;

-- ============================================================
-- 一、基础核心表
-- ============================================================

-- 1.1 部门表
DROP TABLE IF EXISTS `dept`;
CREATE TABLE `dept` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`        VARCHAR(100) NOT NULL COMMENT '部门名称',
    `loc`         VARCHAR(200) DEFAULT NULL COMMENT '部门地址',
    `parent_id`   BIGINT       DEFAULT NULL COMMENT '父部门ID',
    `manager_id`  BIGINT       DEFAULT NULL COMMENT '部门负责人ID',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='部门';

-- 1.2 账号表
DROP TABLE IF EXISTS `account`;
CREATE TABLE `account` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username`    VARCHAR(50)  NOT NULL COMMENT '用户名',
    `pwd`         VARCHAR(100) NOT NULL COMMENT '密码(MD5加盐)',
    `img_url`     VARCHAR(255) DEFAULT NULL COMMENT '头像路径',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `role`        INT          DEFAULT 0 COMMENT '角色 1=超级管理员 0=普通管理员',
    `status`      INT          DEFAULT 1 COMMENT '状态 1=启用 0=禁用',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='系统账号';

-- 1.3 客户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username`      VARCHAR(100) NOT NULL COMMENT '客户姓名',
    `birthday`      DATE         DEFAULT NULL COMMENT '生日',
    `sex`           VARCHAR(10)  DEFAULT NULL COMMENT '性别 1=男 0=女',
    `tel`           VARCHAR(20)  DEFAULT NULL COMMENT '电话',
    `sal`           DOUBLE       DEFAULT NULL COMMENT '薪资',
    `profession`    VARCHAR(100) DEFAULT NULL COMMENT '职业',
    `address`       VARCHAR(255) DEFAULT NULL COMMENT '地址',
    `remark`        TEXT         DEFAULT NULL COMMENT '备注',
    `dept_id`       BIGINT       DEFAULT NULL COMMENT '部门ID',
    `source`        VARCHAR(50)  DEFAULT NULL COMMENT '客户来源',
    `level`         VARCHAR(20)  DEFAULT NULL COMMENT '客户等级 A/B/C/D',
    `email`         VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `follow_status` VARCHAR(20)  DEFAULT '未跟进' COMMENT '跟进状态',
    `owner_id`      BIGINT       DEFAULT NULL COMMENT '负责人ID',
    `create_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_dept_id` (`dept_id`),
    KEY `idx_owner_id` (`owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='客户';

-- 1.4 岗位表
DROP TABLE IF EXISTS `position`;
CREATE TABLE `position` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`        VARCHAR(100) NOT NULL COMMENT '岗位名称',
    `dept_id`     BIGINT       DEFAULT NULL COMMENT '部门ID',
    `sort_order`  INT          DEFAULT 0 COMMENT '排序号',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_dept_id` (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='岗位';

-- ============================================================
-- 二、业务字典表
-- ============================================================

-- 2.1 字典值表
DROP TABLE IF EXISTS `tbl_dic_value`;
CREATE TABLE `tbl_dic_value` (
    `id`        CHAR(32)     NOT NULL COMMENT '主键UUID',
    `value`     VARCHAR(255) DEFAULT NULL COMMENT '字典值',
    `text`      VARCHAR(255) DEFAULT NULL COMMENT '显示文本',
    `order_no`  VARCHAR(255) DEFAULT NULL COMMENT '排序号',
    `type_code` VARCHAR(255) DEFAULT NULL COMMENT '字典类型编码',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='字典值';

-- ============================================================
-- 三、标签管理
-- ============================================================

-- 3.1 标签字典表
DROP TABLE IF EXISTS `tag`;
CREATE TABLE `tag` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT,
    `name`        VARCHAR(50) NOT NULL COMMENT '标签名称',
    `type`        VARCHAR(20) DEFAULT 'CUSTOMER' COMMENT '标签类型',
    `create_time` DATETIME    DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='标签字典';

-- 3.2 客户-标签关联表
DROP TABLE IF EXISTS `user_tag`;
CREATE TABLE `user_tag` (
    `user_id` BIGINT NOT NULL COMMENT '客户ID',
    `tag_id`  BIGINT NOT NULL COMMENT '标签ID',
    PRIMARY KEY (`user_id`, `tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='客户标签关联';

-- ============================================================
-- 四、交易表
-- ============================================================

DROP TABLE IF EXISTS `tbl_tran`;
CREATE TABLE `tbl_tran` (
    `id`                CHAR(32)     NOT NULL,
    `owner`             CHAR(32)     DEFAULT NULL,
    `money`             VARCHAR(255) DEFAULT NULL,
    `name`              VARCHAR(255) DEFAULT NULL,
    `expected_date`     CHAR(10)     DEFAULT NULL,
    `customer_id`       CHAR(32)     DEFAULT NULL,
    `stage`             VARCHAR(255) DEFAULT NULL,
    `type`              VARCHAR(255) DEFAULT NULL,
    `source`            VARCHAR(255) DEFAULT NULL,
    `activity_id`       CHAR(32)     DEFAULT NULL,
    `contacts_id`       CHAR(32)     DEFAULT NULL,
    `create_by`         VARCHAR(255) DEFAULT NULL,
    `create_time`       CHAR(19)     DEFAULT NULL,
    `edit_by`           VARCHAR(255) DEFAULT NULL,
    `edit_time`         CHAR(19)     DEFAULT NULL,
    `description`       VARCHAR(255) DEFAULT NULL,
    `contact_summary`   VARCHAR(255) DEFAULT NULL,
    `next_contact_time` CHAR(10)     DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='交易';

-- ============================================================
-- 五、跟进记录
-- ============================================================

DROP TABLE IF EXISTS `follow_up`;
CREATE TABLE `follow_up` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT      NOT NULL COMMENT '客户ID',
    `method`      VARCHAR(20) NOT NULL COMMENT '跟进方式',
    `content`     TEXT        DEFAULT NULL COMMENT '跟进内容',
    `next_time`   DATETIME    DEFAULT NULL COMMENT '下次跟进时间',
    `create_by`   BIGINT      DEFAULT NULL COMMENT '跟进人ID',
    `create_time` DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '跟进时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='跟进记录';

-- ============================================================
-- 六、产品与订单
-- ============================================================

-- 6.1 产品表
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
    `id`          BIGINT         NOT NULL AUTO_INCREMENT,
    `name`        VARCHAR(100)   NOT NULL COMMENT '产品名称',
    `category`    VARCHAR(50)    DEFAULT NULL COMMENT '产品分类',
    `price`       DECIMAL(10,2)  DEFAULT 0.00 COMMENT '单价',
    `stock`       INT            DEFAULT 0 COMMENT '库存',
    `description` TEXT           DEFAULT NULL COMMENT '产品描述',
    `create_time` DATETIME       DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='产品库';

-- 6.2 订单表
DROP TABLE IF EXISTS `order_info`;
CREATE TABLE `order_info` (
    `id`           BIGINT         NOT NULL AUTO_INCREMENT,
    `user_id`      BIGINT         NOT NULL COMMENT '客户ID',
    `total_amount` DECIMAL(12,2)  DEFAULT 0.00 COMMENT '订单总金额',
    `status`       VARCHAR(20)    DEFAULT '进行中' COMMENT '订单状态',
    `attachment`   VARCHAR(255)   DEFAULT NULL COMMENT '附件路径',
    `create_by`    BIGINT         DEFAULT NULL COMMENT '创建人ID',
    `create_time`  DATETIME       DEFAULT CURRENT_TIMESTAMP,
    `update_time`  DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='订单/合同';

-- 6.3 订单明细表
DROP TABLE IF EXISTS `order_item`;
CREATE TABLE `order_item` (
    `id`         BIGINT        NOT NULL AUTO_INCREMENT,
    `order_id`   BIGINT        NOT NULL COMMENT '订单ID',
    `product_id` BIGINT        NOT NULL COMMENT '产品ID',
    `quantity`   INT           DEFAULT 1 COMMENT '数量',
    `price`      DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='订单明细';

-- ============================================================
-- 七、回款计划
-- ============================================================

DROP TABLE IF EXISTS `payment_plan`;
CREATE TABLE `payment_plan` (
    `id`             BIGINT         NOT NULL AUTO_INCREMENT,
    `order_id`       BIGINT         NOT NULL COMMENT '订单ID',
    `planned_amount` DECIMAL(12,2)  DEFAULT 0.00 COMMENT '计划回款金额',
    `actual_amount`  DECIMAL(12,2)  DEFAULT 0.00 COMMENT '实际回款金额',
    `planned_date`   DATE           DEFAULT NULL COMMENT '计划回款日期',
    `paid_date`      DATE           DEFAULT NULL COMMENT '实际回款日期',
    `status`         VARCHAR(20)    DEFAULT '未回款' COMMENT '回款状态',
    `remark`         VARCHAR(500)   DEFAULT NULL COMMENT '备注',
    `create_time`    DATETIME       DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='回款计划';

-- ============================================================
-- 八、操作日志
-- ============================================================

DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `operator`    VARCHAR(50)  DEFAULT NULL COMMENT '操作人',
    `module`      VARCHAR(50)  DEFAULT NULL COMMENT '操作模块',
    `action`      VARCHAR(50)  DEFAULT NULL COMMENT '操作类型',
    `target`      VARCHAR(255) DEFAULT NULL COMMENT '操作对象',
    `ip`          VARCHAR(50)  DEFAULT NULL COMMENT 'IP地址',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='操作日志';

-- ============================================================
-- 九、通知消息
-- ============================================================

DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT       DEFAULT NULL COMMENT '接收人ID',
    `title`       VARCHAR(200) NOT NULL COMMENT '通知标题',
    `content`     TEXT         DEFAULT NULL COMMENT '通知内容',
    `type`        VARCHAR(20)  DEFAULT 'SYSTEM' COMMENT '通知类型',
    `is_read`     TINYINT(1)   DEFAULT 0 COMMENT '是否已读 0=未读 1=已读',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='通知消息';

-- ============================================================
-- 十、初始数据
-- ============================================================

-- 10.1 默认管理员 (admin / 123456，密码经 MD5Util.finalMD5 加密)
INSERT INTO `account` (`username`, `pwd`, `role`, `status`) VALUES
('admin', 'c2f365c379ea6da2c2e42675fae561ac', 1, 1);

-- 10.2 默认部门
INSERT INTO `dept` (`name`, `loc`) VALUES
('总经办', '北京'),
('技术部', '北京'),
('销售部', '上海'),
('市场部', '广州'),
('人事部', '北京');

-- 10.3 字典数据
INSERT INTO `tbl_dic_value` VALUES
('06e3cbdf10a44eca8511dddfc6896c55', '虚假线索', '虚假线索', '4', 'clueState'),
('0fe33840c6d84bf78df55d49b169a894', '销售邮件', '销售邮件', '8', 'source'),
('12302fd42bd349c1bb768b19600e6b20', '交易会', '交易会', '11', 'source'),
('1615f0bb3e604552a86cde9a2ad45bea', '最高', '最高', '2', 'returnPriority'),
('176039d2a90e4b1a81c5ab8707268636', '教授', '教授', '5', 'appellation'),
('1e0bd307e6ee425599327447f8387285', '将来联系', '将来联系', '2', 'clueState'),
('2173663b40b949ce928db92607b5fe57', '丢失线索', '丢失线索', '5', 'clueState'),
('2876690b7e744333b7f1867102f91153', '未启动', '未启动', '1', 'returnState'),
('29805c804dd94974b568cfc9017b2e4c', '07成交', '07成交', '7', 'stage'),
('310e6a49bd8a4962b3f95a1d92eb76f4', '试图联系', '试图联系', '1', 'clueState'),
('31539e7ed8c848fc913e1c2c93d76fd1', '博士', '博士', '4', 'appellation'),
('37ef211719134b009e10b7108194cf46', '01资质审查', '01资质审查', '1', 'stage'),
('391807b5324d4f16bd58c882750ee632', '08丢失的线索', '08丢失的线索', '8', 'stage'),
('3a39605d67da48f2a3ef52e19d243953', '聊天', '聊天', '14', 'source'),
('474ab93e2e114816abf3ffc596b19131', '低', '低', '3', 'returnPriority'),
('48512bfed26145d4a38d3616e2d2cf79', '广告', '广告', '1', 'source'),
('4d03a42898684135809d380597ed3268', '合作伙伴研讨会', '合作伙伴研讨会', '9', 'source'),
('59795c49896947e1ab61b7312bd0597c', '先生', '先生', '1', 'appellation'),
('5c6e9e10ca414bd499c07b886f86202a', '高', '高', '1', 'returnPriority'),
('67165c27076e4c8599f42de57850e39c', '夫人', '夫人', '2', 'appellation'),
('68a1b1e814d5497a999b8f1298ace62b', '09因竞争丢失关闭', '09因竞争丢失关闭', '9', 'stage'),
('6b86f215e69f4dbd8a2daa22efccf0cf', 'web调研', 'web调研', '13', 'source'),
('72f13af8f5d34134b5b3f42c5d477510', '合作伙伴', '合作伙伴', '6', 'source'),
('7c07db3146794c60bf975749952176df', '未联系', '未联系', '6', 'clueState'),
('86c56aca9eef49058145ec20d5466c17', '内部研讨会', '内部研讨会', '10', 'source'),
('9095bda1f9c34f098d5b92fb870eba17', '进行中', '进行中', '3', 'returnState'),
('954b410341e7433faa468d3c4f7cf0d2', '已有业务', '已有业务', '1', 'transactionType'),
('966170ead6fa481284b7d21f90364984', '已联系', '已联系', '3', 'clueState'),
('96b03f65dec748caa3f0b6284b19ef2f', '推迟', '推迟', '2', 'returnState'),
('97d1128f70294f0aac49e996ced28c8a', '新业务', '新业务', '2', 'transactionType'),
('9ca96290352c40688de6596596565c12', '完成', '完成', '4', 'returnState'),
('9e6d6e15232549af853e22e703f3e015', '需要条件', '需要条件', '7', 'clueState'),
('9ff57750fac04f15b10ce1bbb5bb8bab', '02需求分析', '02需求分析', '2', 'stage'),
('a70dc4b4523040c696f4421462be8b2f', '等待某人', '等待某人', '5', 'returnState'),
('a83e75ced129421dbf11fab1f05cf8b4', '推销电话', '推销电话', '2', 'source'),
('ab8472aab5de4ae9b388b2f1409441c1', '常规', '常规', '5', 'returnPriority'),
('ab8c2a3dc05f4e3dbc7a0405f721b040', '05提案/报价', '05提案/报价', '5', 'stage'),
('b924d911426f4bc5ae3876038bc7e0ad', 'web下载', 'web下载', '12', 'source'),
('c13ad8f9e2f74d5aa84697bb243be3bb', '03价值建议', '03价值建议', '3', 'stage'),
('c83c0be184bc40708fd7b361b6f36345', '最低', '最低', '4', 'returnPriority'),
('db867ea866bc44678ac20c8a4a8bfefb', '员工介绍', '员工介绍', '3', 'source'),
('e44be1d99158476e8e44778ed36f4355', '04确定决策者', '04确定决策者', '4', 'stage'),
('e5f383d2622b4fc0959f4fe131dafc80', '女士', '女士', '3', 'appellation'),
('e81577d9458f4e4192a44650a3a3692b', '06谈判/复审', '06谈判/复审', '6', 'stage'),
('fb65d7fdb9c6483db02713e6bc05dd19', '在线商场', '在线商场', '5', 'source'),
('fd677cc3b5d047d994e16f6ece4d3d45', '公开媒介', '公开媒介', '7', 'source'),
('ff802a03ccea4ded8731427055681d48', '外部介绍', '外部介绍', '4', 'source');
