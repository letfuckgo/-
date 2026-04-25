-- 乐观锁字段（若表已存在且无 version 列时执行）
ALTER TABLE `book` ADD COLUMN `version` BIGINT NOT NULL DEFAULT 0 COMMENT '乐观锁' AFTER `stock`;
ALTER TABLE `reservation` ADD COLUMN `version` BIGINT NOT NULL DEFAULT 0 COMMENT '乐观锁' AFTER `status`;
