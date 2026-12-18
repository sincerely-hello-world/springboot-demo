-- 课程模块 MySQL 初始化脚本（教学示例）
CREATE DATABASE IF NOT EXISTS springboot_demo
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE springboot_demo;

DROP TABLE IF EXISTS course;

CREATE TABLE course (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '课程ID（自增主键）',
    name VARCHAR(100) NOT NULL COMMENT '课程名称',
    category VARCHAR(50) NOT NULL COMMENT '课程分类',
    hot TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否为热门课程（1:热门, 0:普通）',
    teacher_id BIGINT DEFAULT NULL COMMENT '讲师ID（可选）',
    difficulty VARCHAR(20) DEFAULT '入门' COMMENT '课程难度（如：入门、进阶、高级）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

INSERT INTO course (id, name, category, hot, teacher_id, difficulty) VALUES
    (1, 'Spring Boot 入门与实战', '后端开发', 1, 1, '入门'),
    (2, 'Java 核心技术进阶', '编程语言', 1, 2, '进阶'),
    (3, 'MySQL 数据库设计与优化', '数据库', 0, 3, '进阶'),
    (4, 'Docker 与云原生部署', '运维部署', 1, 4, '高级'),
    (5, '数据结构与算法基础', '计算机基础', 0, 2, '入门');
