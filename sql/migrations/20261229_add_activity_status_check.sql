-- 旧库升级脚本：给已经存在的 activity 表补充活动状态检查约束。
-- 适用：2026-12-29 之前用旧版 schema.sql 建过的 campus_club 库。
-- 说明：新建库直接执行根目录 schema.sql 即可，那里已经包含同名约束；
--       本脚本只对旧库执行一次，重复执行会因约束已存在而报错。

USE `campus_club`;

ALTER TABLE `activity`
    ADD CONSTRAINT `chk_status`
    CHECK (`status` IN ('normal', 'end', 'cancel'));

-- 执行后可用下面的查询确认约束已经存在：
-- SELECT CONSTRAINT_NAME, CHECK_CLAUSE
-- FROM information_schema.CHECK_CONSTRAINTS
-- WHERE CONSTRAINT_SCHEMA = 'campus_club' AND CONSTRAINT_NAME = 'chk_status';
