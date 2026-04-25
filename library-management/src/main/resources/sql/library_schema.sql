-- =============================================================================
-- 图书管理系统 - 建表脚本（MySQL 8.x）
-- 字符集：utf8mb4；存储引擎：InnoDB
-- =============================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ---------------------------------------------------------------------------
-- 1. 图书分类 category
-- ---------------------------------------------------------------------------
DROP TABLE IF EXISTS `fine`;
DROP TABLE IF EXISTS `reservation`;
DROP TABLE IF EXISTS `borrow`;
DROP TABLE IF EXISTS `book`;
DROP TABLE IF EXISTS `reader`;
DROP TABLE IF EXISTS `admin`;
DROP TABLE IF EXISTS `category`;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name` VARCHAR(100) NOT NULL COMMENT '分类名称',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_category_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书分类';

-- ---------------------------------------------------------------------------
-- 2. 图书 book（关联 category）
-- ---------------------------------------------------------------------------
CREATE TABLE `book` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name` VARCHAR(200) NOT NULL COMMENT '书名',
    `author` VARCHAR(120) NOT NULL COMMENT '作者',
    `publisher` VARCHAR(200) DEFAULT NULL COMMENT '出版社',
    `publish_date` DATE DEFAULT NULL COMMENT '出版日期',
    `category_id` BIGINT NOT NULL COMMENT '分类ID，外键 category.id',
    `stock` INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    `status` VARCHAR(20) NOT NULL DEFAULT '可借' COMMENT '状态：可借/下架',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_book_category` (`category_id`),
    KEY `idx_book_name` (`name`),
    CONSTRAINT `fk_book_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书';

-- ---------------------------------------------------------------------------
-- 3. 读者 reader（username 唯一；密码 MD5 存储）
-- ---------------------------------------------------------------------------
CREATE TABLE `reader` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username` VARCHAR(64) NOT NULL COMMENT '登录名',
    `password` VARCHAR(64) NOT NULL COMMENT '密码（MD5 小写十六进制，32位）',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(120) DEFAULT NULL COMMENT '邮箱',
    `role` VARCHAR(32) NOT NULL DEFAULT '读者' COMMENT '角色：读者/图书管理员/超级管理员',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_reader_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='读者';

-- ---------------------------------------------------------------------------
-- 4. 管理员 admin（独立账号表）
-- ---------------------------------------------------------------------------
CREATE TABLE `admin` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username` VARCHAR(64) NOT NULL COMMENT '登录名',
    `password` VARCHAR(64) NOT NULL COMMENT '密码（MD5）',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(120) DEFAULT NULL COMMENT '邮箱',
    `role` VARCHAR(32) NOT NULL DEFAULT '超级管理员' COMMENT '角色',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_admin_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员';

-- ---------------------------------------------------------------------------
-- 5. 借阅 borrow（关联 book、reader）
-- ---------------------------------------------------------------------------
CREATE TABLE `borrow` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `book_id` BIGINT NOT NULL COMMENT '图书ID',
    `reader_id` BIGINT NOT NULL COMMENT '读者ID',
    `borrow_time` DATETIME NOT NULL COMMENT '借出时间',
    `return_time` DATETIME NOT NULL COMMENT '应还时间',
    `actual_return_time` DATETIME DEFAULT NULL COMMENT '实际归还时间',
    `status` VARCHAR(20) NOT NULL DEFAULT '未还' COMMENT '状态：未还/已还/超期',
    PRIMARY KEY (`id`),
    KEY `idx_borrow_book` (`book_id`),
    KEY `idx_borrow_reader` (`reader_id`),
    KEY `idx_borrow_status` (`status`),
    KEY `idx_borrow_return_time` (`return_time`),
    CONSTRAINT `fk_borrow_book` FOREIGN KEY (`book_id`) REFERENCES `book` (`id`)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_borrow_reader` FOREIGN KEY (`reader_id`) REFERENCES `reader` (`id`)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='借阅';

-- ---------------------------------------------------------------------------
-- 6. 预约 reservation（关联 book、reader）
-- ---------------------------------------------------------------------------
CREATE TABLE `reservation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `book_id` BIGINT NOT NULL COMMENT '图书ID',
    `reader_id` BIGINT NOT NULL COMMENT '读者ID',
    `reserve_time` DATETIME NOT NULL COMMENT '预约时间',
    `expire_time` DATETIME NOT NULL COMMENT '预约过期时间',
    `status` VARCHAR(20) NOT NULL DEFAULT '待处理' COMMENT '状态：待处理/已完成/已取消',
    PRIMARY KEY (`id`),
    KEY `idx_reservation_book` (`book_id`),
    KEY `idx_reservation_reader` (`reader_id`),
    CONSTRAINT `fk_reservation_book` FOREIGN KEY (`book_id`) REFERENCES `book` (`id`)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_reservation_reader` FOREIGN KEY (`reader_id`) REFERENCES `reader` (`id`)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约';

-- ---------------------------------------------------------------------------
-- 7. 罚款 fine（关联 borrow；同一借阅一条罚款主记录）
-- ---------------------------------------------------------------------------
CREATE TABLE `fine` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `borrow_id` BIGINT NOT NULL COMMENT '借阅记录ID',
    `fine_amount` DECIMAL(10, 2) NOT NULL COMMENT '罚款金额',
    `fine_time` DATETIME NOT NULL COMMENT '生成/登记时间',
    `pay_status` VARCHAR(20) NOT NULL DEFAULT '未支付' COMMENT '支付状态：未支付/已支付',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_fine_borrow` (`borrow_id`),
    CONSTRAINT `fk_fine_borrow` FOREIGN KEY (`borrow_id`) REFERENCES `borrow` (`id`)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='罚款';

-- =============================================================================
-- 触发器：借阅入库时 book.stock - 1（库存不足则拒绝插入）
-- =============================================================================
DROP TRIGGER IF EXISTS `trg_borrow_before_insert_stock`;
DELIMITER $$
CREATE TRIGGER `trg_borrow_before_insert_stock`
BEFORE INSERT ON `borrow`
FOR EACH ROW
BEGIN
    DECLARE v_stock INT;
    SELECT `stock` INTO v_stock FROM `book` WHERE `id` = NEW.`book_id` FOR UPDATE;
    IF v_stock IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '图书不存在';
    END IF;
    IF v_stock < 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '库存不足，无法借阅';
    END IF;
    UPDATE `book` SET `stock` = `stock` - 1 WHERE `id` = NEW.`book_id`;
END$$
DELIMITER ;

-- =============================================================================
-- 触发器：归还
--   1) 状态从未还变为已还时 book.stock + 1（只加一次）；
--   2) 当 status=已还 且 actual_return_time > return_time 时生成罚款（1 元/天），
--      若同一借阅尚未有 fine 记录则插入（支持分步 UPDATE：先改 status 再补 actual_return_time）。
-- =============================================================================
DROP TRIGGER IF EXISTS `trg_borrow_after_update_return`;
DELIMITER $$
CREATE TRIGGER `trg_borrow_after_update_return`
AFTER UPDATE ON `borrow`
FOR EACH ROW
BEGIN
    DECLARE v_days INT DEFAULT 0;
    DECLARE v_fine_exists INT DEFAULT 0;
    IF NEW.`status` = '已还' AND IFNULL(OLD.`status`, '') <> '已还' THEN
        UPDATE `book` SET `stock` = `stock` + 1 WHERE `id` = NEW.`book_id`;
    END IF;
    IF NEW.`status` = '已还' AND NEW.`actual_return_time` IS NOT NULL
       AND NEW.`actual_return_time` > NEW.`return_time` THEN
        SELECT COUNT(*) INTO v_fine_exists FROM `fine` WHERE `borrow_id` = NEW.`id`;
        IF v_fine_exists = 0 THEN
            SET v_days = TIMESTAMPDIFF(DAY, NEW.`return_time`, NEW.`actual_return_time`);
            IF v_days > 0 THEN
                INSERT INTO `fine` (`borrow_id`, `fine_amount`, `fine_time`, `pay_status`)
                VALUES (NEW.`id`, v_days * 1.00, NOW(), '未支付');
            END IF;
        END IF;
    END IF;
END$$
DELIMITER ;
