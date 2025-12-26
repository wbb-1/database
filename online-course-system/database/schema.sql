-- =====================================================
-- 在线课程管理系统 - 数据库设计
-- 数据库: MySQL 8.0+
-- 字符集: utf8mb4
-- =====================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS online_course DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE online_course;

-- =====================================================
-- 1. 用户表 (user)
-- =====================================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    `email` VARCHAR(100) NOT NULL UNIQUE COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `role` ENUM('STUDENT', 'TEACHER', 'ADMIN') NOT NULL DEFAULT 'STUDENT' COMMENT '角色',
    `certification_status` ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT NULL COMMENT '教师认证状态',
    `qualification` TEXT DEFAULT NULL COMMENT '教师资质证明',
    `status` ENUM('ACTIVE', 'FROZEN', 'DELETED') NOT NULL DEFAULT 'ACTIVE' COMMENT '账户状态',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX `idx_username` (`username`),
    INDEX `idx_email` (`email`),
    INDEX `idx_role` (`role`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =====================================================
-- 2. 课程分类表 (category)
-- =====================================================
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `parent_id` BIGINT DEFAULT NULL COMMENT '父分类ID',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序顺序',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX `idx_parent_id` (`parent_id`),
    FOREIGN KEY (`parent_id`) REFERENCES `category`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程分类表';

-- =====================================================
-- 3. 课程表 (course)
-- =====================================================
DROP TABLE IF EXISTS `course`;
CREATE TABLE `course` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '课程ID',
    `title` VARCHAR(200) NOT NULL COMMENT '课程标题',
    `description` TEXT NOT NULL COMMENT '课程描述',
    `cover_image` VARCHAR(255) DEFAULT NULL COMMENT '封面图片URL',
    `teacher_id` BIGINT NOT NULL COMMENT '教师ID',
    `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
    `price` DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '价格',
    `status` ENUM('DRAFT', 'PENDING', 'APPROVED', 'REJECTED', 'PUBLISHED', 'OFFLINE') NOT NULL DEFAULT 'DRAFT' COMMENT '课程状态',
    `audit_comment` VARCHAR(500) DEFAULT NULL COMMENT '审核意见',
    `enroll_count` INT NOT NULL DEFAULT 0 COMMENT '报名人数',
    `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览次数',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX `idx_teacher_id` (`teacher_id`),
    INDEX `idx_category_id` (`category_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_enroll_count` (`enroll_count`),
    FOREIGN KEY (`teacher_id`) REFERENCES `user`(`id`),
    FOREIGN KEY (`category_id`) REFERENCES `category`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程表';

-- =====================================================
-- 4. 章节表 (chapter)
-- =====================================================
DROP TABLE IF EXISTS `chapter`;
CREATE TABLE `chapter` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '章节ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `title` VARCHAR(200) NOT NULL COMMENT '章节标题',
    `description` TEXT DEFAULT NULL COMMENT '章节描述',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序顺序',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX `idx_course_id` (`course_id`),
    FOREIGN KEY (`course_id`) REFERENCES `course`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='章节表';

-- =====================================================
-- 5. 课时/资源表 (lesson)
-- =====================================================
DROP TABLE IF EXISTS `lesson`;
CREATE TABLE `lesson` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '课时ID',
    `chapter_id` BIGINT NOT NULL COMMENT '章节ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID(冗余字段,便于查询)',
    `title` VARCHAR(200) NOT NULL COMMENT '课时标题',
    `resource_type` ENUM('VIDEO', 'DOC', 'PDF', 'PPT') NOT NULL COMMENT '资源类型',
    `resource_url` VARCHAR(500) NOT NULL COMMENT '资源URL',
    `duration` INT DEFAULT NULL COMMENT '视频时长(秒)',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序顺序',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX `idx_chapter_id` (`chapter_id`),
    INDEX `idx_course_id` (`course_id`),
    FOREIGN KEY (`chapter_id`) REFERENCES `chapter`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`course_id`) REFERENCES `course`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课时/资源表';

-- =====================================================
-- 6. 课程报名表 (enrollment)
-- =====================================================
DROP TABLE IF EXISTS `enrollment`;
CREATE TABLE `enrollment` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '报名ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `paid_amount` DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '支付金额',
    `payment_status` ENUM('UNPAID', 'PAID') NOT NULL DEFAULT 'UNPAID' COMMENT '支付状态',
    `progress` INT NOT NULL DEFAULT 0 COMMENT '学习进度(0-100)',
    `enroll_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    `complete_time` DATETIME DEFAULT NULL COMMENT '完成时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_student_course` (`student_id`, `course_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_course_id` (`course_id`),
    INDEX `idx_payment_status` (`payment_status`),
    FOREIGN KEY (`student_id`) REFERENCES `user`(`id`),
    FOREIGN KEY (`course_id`) REFERENCES `course`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程报名表';

-- =====================================================
-- 7. 学习进度表 (learning_progress)
-- =====================================================
DROP TABLE IF EXISTS `learning_progress`;
CREATE TABLE `learning_progress` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '进度ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `lesson_id` BIGINT NOT NULL COMMENT '课时ID',
    `completed` TINYINT NOT NULL DEFAULT 0 COMMENT '是否完成',
    `study_duration` INT NOT NULL DEFAULT 0 COMMENT '学习时长(秒)',
    `last_position` INT NOT NULL DEFAULT 0 COMMENT '最后播放位置(秒)',
    `last_study_time` DATETIME DEFAULT NULL COMMENT '最后学习时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_student_lesson` (`student_id`, `lesson_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_course_id` (`course_id`),
    INDEX `idx_lesson_id` (`lesson_id`),
    FOREIGN KEY (`student_id`) REFERENCES `user`(`id`),
    FOREIGN KEY (`course_id`) REFERENCES `course`(`id`),
    FOREIGN KEY (`lesson_id`) REFERENCES `lesson`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学习进度表';

-- =====================================================
-- 8. 作业/考试表 (assignment)
-- =====================================================
DROP TABLE IF EXISTS `assignment`;
CREATE TABLE `assignment` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '作业ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `title` VARCHAR(200) NOT NULL COMMENT '作业标题',
    `description` TEXT DEFAULT NULL COMMENT '作业描述',
    `type` ENUM('HOMEWORK', 'EXAM') NOT NULL COMMENT '类型:作业/考试',
    `total_score` INT NOT NULL DEFAULT 100 COMMENT '满分',
    `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
    `deadline` DATETIME NOT NULL COMMENT '截止时间',
    `duration` INT DEFAULT NULL COMMENT '考试时长(分钟)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX `idx_course_id` (`course_id`),
    INDEX `idx_type` (`type`),
    INDEX `idx_deadline` (`deadline`),
    FOREIGN KEY (`course_id`) REFERENCES `course`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='作业/考试表';

-- =====================================================
-- 9. 题目表 (question)
-- =====================================================
DROP TABLE IF EXISTS `question`;
CREATE TABLE `question` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '题目ID',
    `assignment_id` BIGINT NOT NULL COMMENT '作业ID',
    `type` ENUM('CHOICE', 'MULTI_CHOICE', 'FILL', 'SHORT_ANSWER') NOT NULL COMMENT '题目类型',
    `content` TEXT NOT NULL COMMENT '题目内容',
    `options` JSON DEFAULT NULL COMMENT '选项(JSON格式)',
    `answer` TEXT NOT NULL COMMENT '正确答案',
    `score` INT NOT NULL DEFAULT 10 COMMENT '分值',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序顺序',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX `idx_assignment_id` (`assignment_id`),
    FOREIGN KEY (`assignment_id`) REFERENCES `assignment`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='题目表';

-- =====================================================
-- 10. 作业提交表 (submission)
-- =====================================================
DROP TABLE IF EXISTS `submission`;
CREATE TABLE `submission` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '提交ID',
    `assignment_id` BIGINT NOT NULL COMMENT '作业ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `answers` JSON NOT NULL COMMENT '提交答案(JSON格式)',
    `score` INT DEFAULT NULL COMMENT '得分',
    `feedback` TEXT DEFAULT NULL COMMENT '教师评语',
    `status` ENUM('SUBMITTED', 'GRADED') NOT NULL DEFAULT 'SUBMITTED' COMMENT '状态',
    `submit_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    `grade_time` DATETIME DEFAULT NULL COMMENT '批改时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_assignment_student` (`assignment_id`, `student_id`),
    INDEX `idx_assignment_id` (`assignment_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_status` (`status`),
    FOREIGN KEY (`assignment_id`) REFERENCES `assignment`(`id`),
    FOREIGN KEY (`student_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='作业提交表';

-- =====================================================
-- 11. 讨论区帖子表 (discussion)
-- =====================================================
DROP TABLE IF EXISTS `discussion`;
CREATE TABLE `discussion` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '帖子ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `user_id` BIGINT NOT NULL COMMENT '发帖人ID',
    `parent_id` BIGINT DEFAULT NULL COMMENT '父帖子ID(用于回复)',
    `title` VARCHAR(200) DEFAULT NULL COMMENT '帖子标题',
    `content` TEXT NOT NULL COMMENT '帖子内容',
    `pinned` TINYINT NOT NULL DEFAULT 0 COMMENT '是否置顶',
    `is_announcement` TINYINT NOT NULL DEFAULT 0 COMMENT '是否为公告',
    `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览次数',
    `reply_count` INT NOT NULL DEFAULT 0 COMMENT '回复数量',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX `idx_course_id` (`course_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_parent_id` (`parent_id`),
    INDEX `idx_pinned` (`pinned`),
    FOREIGN KEY (`course_id`) REFERENCES `course`(`id`),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
    FOREIGN KEY (`parent_id`) REFERENCES `discussion`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='讨论区帖子表';

-- =====================================================
-- 创建视图: 课程详情视图
-- =====================================================
CREATE OR REPLACE VIEW v_course_detail AS
SELECT 
    c.id,
    c.title,
    c.description,
    c.cover_image,
    c.price,
    c.status,
    c.enroll_count,
    c.view_count,
    c.create_time,
    u.id AS teacher_id,
    u.username AS teacher_username,
    u.real_name AS teacher_name,
    u.avatar AS teacher_avatar,
    cat.id AS category_id,
    cat.name AS category_name
FROM course c
LEFT JOIN user u ON c.teacher_id = u.id
LEFT JOIN category cat ON c.category_id = cat.id
WHERE c.deleted = 0;

-- =====================================================
-- 创建视图: 学生学习统计视图
-- =====================================================
CREATE OR REPLACE VIEW v_student_learning_stats AS
SELECT 
    e.student_id,
    e.course_id,
    c.title AS course_title,
    e.progress,
    e.enroll_time,
    e.complete_time,
    COUNT(DISTINCT lp.lesson_id) AS completed_lessons,
    SUM(lp.study_duration) AS total_study_duration
FROM enrollment e
JOIN course c ON e.course_id = c.id
LEFT JOIN learning_progress lp ON e.student_id = lp.student_id 
    AND e.course_id = lp.course_id AND lp.completed = 1
GROUP BY e.student_id, e.course_id, c.title, e.progress, e.enroll_time, e.complete_time;

-- =====================================================
-- 创建存储过程: 统计课程报名数据
-- =====================================================
DELIMITER //
CREATE PROCEDURE sp_course_enrollment_stats(
    IN p_course_id BIGINT,
    IN p_start_date DATE,
    IN p_end_date DATE
)
BEGIN
    SELECT 
        DATE(enroll_time) AS enroll_date,
        COUNT(*) AS daily_enrollments,
        SUM(paid_amount) AS daily_income
    FROM enrollment
    WHERE course_id = p_course_id
        AND DATE(enroll_time) BETWEEN p_start_date AND p_end_date
        AND payment_status = 'PAID'
    GROUP BY DATE(enroll_time)
    ORDER BY enroll_date;
END //
DELIMITER ;

-- =====================================================
-- 创建存储过程: 计算学生课程完成率
-- =====================================================
DELIMITER //
CREATE PROCEDURE sp_calculate_course_progress(
    IN p_student_id BIGINT,
    IN p_course_id BIGINT,
    OUT p_progress INT
)
BEGIN
    DECLARE total_lessons INT;
    DECLARE completed_lessons INT;
    
    SELECT COUNT(*) INTO total_lessons
    FROM lesson WHERE course_id = p_course_id AND deleted = 0;
    
    SELECT COUNT(*) INTO completed_lessons
    FROM learning_progress 
    WHERE student_id = p_student_id 
        AND course_id = p_course_id 
        AND completed = 1;
    
    IF total_lessons > 0 THEN
        SET p_progress = FLOOR(completed_lessons * 100 / total_lessons);
    ELSE
        SET p_progress = 0;
    END IF;
END //
DELIMITER ;

-- =====================================================
-- 创建触发器: 课程报名后更新报名人数
-- =====================================================
DELIMITER //
CREATE TRIGGER tr_enrollment_after_insert
AFTER INSERT ON enrollment
FOR EACH ROW
BEGIN
    UPDATE course 
    SET enroll_count = enroll_count + 1 
    WHERE id = NEW.course_id;
END //
DELIMITER ;

-- =====================================================
-- 创建索引优化查询
-- =====================================================
-- 课程搜索优化
CREATE FULLTEXT INDEX ft_course_search ON course(title, description);

-- =====================================================
-- 初始化数据
-- =====================================================

-- 插入管理员账户 (密码: admin123)
INSERT INTO `user` (`username`, `password`, `email`, `real_name`, `role`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'admin@example.com', '系统管理员', 'ADMIN', 'ACTIVE');

-- 插入测试教师账户 (密码: teacher123)
INSERT INTO `user` (`username`, `password`, `email`, `real_name`, `role`, `certification_status`, `status`) VALUES
('teacher1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'teacher1@example.com', '张老师', 'TEACHER', 'APPROVED', 'ACTIVE');

-- 插入测试学生账户 (密码: student123)
INSERT INTO `user` (`username`, `password`, `email`, `real_name`, `role`, `status`) VALUES
('student1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'student1@example.com', '李同学', 'STUDENT', 'ACTIVE');

-- 插入课程分类
INSERT INTO `category` (`name`, `sort_order`) VALUES
('编程开发', 1),
('人工智能', 2),
('数据库', 3),
('前端开发', 4),
('后端开发', 5),
('移动开发', 6);

-- 插入示例课程
INSERT INTO `course` (`title`, `description`, `teacher_id`, `category_id`, `price`, `status`, `enroll_count`, `view_count`) VALUES
('Java从入门到精通', '本课程将带你系统学习Java编程语言，从基础语法到高级特性，帮助你成为Java开发高手。', 2, 1, 199.00, 'PUBLISHED', 100, 1000),
('MySQL数据库设计与优化', '深入学习MySQL数据库的设计原则、优化技巧和实战经验，提升数据库开发能力。', 2, 3, 149.00, 'PUBLISHED', 80, 800),
('Vue3前端开发实战', '学习Vue3框架的核心概念和实战技巧，掌握现代前端开发技术。', 2, 4, 129.00, 'PUBLISHED', 120, 1200);

-- 插入示例章节
INSERT INTO `chapter` (`course_id`, `title`, `description`, `sort_order`) VALUES
(1, '第一章 Java基础入门', 'Java开发环境搭建和基础语法学习', 1),
(1, '第二章 面向对象编程', '类、对象、继承、多态等核心概念', 2),
(1, '第三章 集合框架', 'List、Set、Map等集合类的使用', 3),
(2, '第一章 数据库基础', '关系型数据库概念和SQL基础', 1),
(2, '第二章 表设计与规范化', 'ER图设计和数据库规范化', 2),
(3, '第一章 Vue3入门', 'Vue3基础概念和项目搭建', 1),
(3, '第二章 组件化开发', '组件的创建、通信和复用', 2);

-- 插入示例课时
INSERT INTO `lesson` (`chapter_id`, `course_id`, `title`, `resource_type`, `resource_url`, `duration`, `sort_order`) VALUES
(1, 1, '1.1 Java开发环境搭建', 'VIDEO', '/uploads/videos/java-setup.mp4', 1800, 1),
(1, 1, '1.2 第一个Java程序', 'VIDEO', '/uploads/videos/hello-java.mp4', 1200, 2),
(2, 1, '2.1 类和对象', 'VIDEO', '/uploads/videos/class-object.mp4', 2400, 1),
(4, 2, '1.1 数据库概述', 'VIDEO', '/uploads/videos/db-intro.mp4', 1500, 1),
(5, 2, '2.1 ER图设计', 'VIDEO', '/uploads/videos/er-design.mp4', 2000, 1),
(6, 3, '1.1 Vue3简介', 'VIDEO', '/uploads/videos/vue3-intro.mp4', 1800, 1),
(7, 3, '2.1 组件基础', 'VIDEO', '/uploads/videos/component-basic.mp4', 2100, 1);

SELECT '数据库初始化完成!' AS message;
