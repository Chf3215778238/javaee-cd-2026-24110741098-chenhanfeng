-- 演示数据：在已执行 schema.sql 的 campus_club 库上执行一次。
-- 活动状态共覆盖 8 条：normal 5 条、end 2 条、cancel 1 条。
-- 时间都围绕 NOW() 生成，方便在同一台机器上验证报名时间窗和现场签到。
USE campus_club;

-- normal 1/5：正在报名中，报名窗口覆盖当前时间
INSERT INTO `activity` (`club_id`, `title`, `content`, `tag`, `points`,
                        `start_time`, `end_time`, `sign_start`, `sign_end`, `max_num`, `status`)
VALUES (1, '校园摄影作品分享会', '图书馆三楼报告厅，现场点评与器材体验，参与者可获得社团积分。', '文体', 5,
        DATE_ADD(NOW(), INTERVAL 30 MINUTE), DATE_ADD(NOW(), INTERVAL 3 HOUR),
        DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY), 50, 'normal');

-- normal 2/5：名额已满（max_num = 1，脚本末尾会预置 1 条报名）
INSERT INTO `activity` (`club_id`, `title`, `content`, `tag`, `points`,
                        `start_time`, `end_time`, `sign_start`, `sign_end`, `max_num`, `status`)
VALUES (2, '篮球社战术训练（限额 1 人）', '限额演示数据，用于验证名额上限规则。', '体育', 3,
        DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 2 DAY) + INTERVAL 2 HOUR,
        DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY), 1, 'normal');

-- normal 3/5：状态仍是进行中，但报名已经截止，用于验证报名时间窗
INSERT INTO `activity` (`club_id`, `title`, `content`, `tag`, `points`,
                        `start_time`, `end_time`, `sign_start`, `sign_end`, `max_num`, `status`)
VALUES (1, '摄影协会招新宣讲', '报名截止时间已过，用于验证报名时间窗规则。', '综合', 2,
        DATE_ADD(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 5 DAY) + INTERVAL 2 HOUR,
        DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 100, 'normal');

-- normal 4/5：活动正在进行，用于验证现场签到（签到窗口 = 活动开始~结束）
INSERT INTO `activity` (`club_id`, `title`, `content`, `tag`, `points`,
                        `start_time`, `end_time`, `sign_start`, `sign_end`, `max_num`, `status`)
VALUES (2, '新生篮球友谊赛（现场签到演示）', '活动正在进行，已报名同学可在详情页签到。', '体育', 8,
        DATE_SUB(NOW(), INTERVAL 30 MINUTE), DATE_ADD(NOW(), INTERVAL 90 MINUTE),
        DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 1 HOUR), 40, 'normal');

-- normal 5/5：正在报名的普通活动，补足 normal 状态示例数量
INSERT INTO `activity` (`club_id`, `title`, `content`, `tag`, `points`,
                        `start_time`, `end_time`, `sign_start`, `sign_end`, `max_num`, `status`)
VALUES (1, '图书馆志愿整理活动', '协助图书馆整理书架，按签到记录计入志愿积分。', '志愿公益', 4,
        DATE_ADD(NOW(), INTERVAL 12 HOUR), DATE_ADD(NOW(), INTERVAL 14 HOUR),
        DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 6 HOUR), 20, 'normal');

-- end 1/2：已经结束的公益活动，活动时间和报名时间都已过去
INSERT INTO `activity` (`club_id`, `title`, `content`, `tag`, `points`,
                        `start_time`, `end_time`, `sign_start`, `sign_end`, `max_num`, `status`)
VALUES (1, '旧书回收公益行（已结束）', '旧书回收活动已结束，用于验证 end 状态下的展示和报名字段。', '志愿公益', 3,
        DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY) + INTERVAL 3 HOUR,
        DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY), 30, 'end');

-- end 2/2：已经结束的社团见面会
INSERT INTO `activity` (`club_id`, `title`, `content`, `tag`, `points`,
                        `start_time`, `end_time`, `sign_start`, `sign_end`, `max_num`, `status`)
VALUES (2, '社团骨干见面会（已结束）', '见面会已结束，用于验证已结束活动的状态展示。', '综合', 2,
        DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY) + INTERVAL 2 HOUR,
        DATE_SUB(NOW(), INTERVAL 8 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), 0, 'end');

-- cancel 1/1：原本安排在未来的活动，已被管理员取消
INSERT INTO `activity` (`club_id`, `title`, `content`, `tag`, `points`,
                        `start_time`, `end_time`, `sign_start`, `sign_end`, `max_num`, `status`)
VALUES (2, '周末登山活动（已取消）', '活动已取消，用于验证 cancel 状态下的展示和报名限制。', '体育', 5,
        DATE_ADD(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 7 DAY) + INTERVAL 4 HOUR,
        DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 2 DAY), 25, 'cancel');

-- 给限额活动预置 1 条报名，制造“名额已满”
INSERT INTO `sign_up` (`activity_id`, `user_id`)
SELECT a.id, 2 FROM `activity` a WHERE a.title = '篮球社战术训练（限额 1 人）' LIMIT 1;

-- 核对本脚本插入的 8 条演示活动，预期输出：cancel=1、end=2、normal=5。
SELECT `status`, COUNT(*) AS demo_count
FROM `activity`
WHERE `title` IN (
    '校园摄影作品分享会',
    '篮球社战术训练（限额 1 人）',
    '摄影协会招新宣讲',
    '新生篮球友谊赛（现场签到演示）',
    '图书馆志愿整理活动',
    '旧书回收公益行（已结束）',
    '社团骨干见面会（已结束）',
    '周末登山活动（已取消）'
)
GROUP BY `status`
ORDER BY `status`;
