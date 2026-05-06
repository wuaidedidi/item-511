-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS reservation_db 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

USE reservation_db;

-- =============================================
-- 用户表
-- =============================================
DROP TABLE IF EXISTS t_reservation;
DROP TABLE IF EXISTS t_resource;
DROP TABLE IF EXISTS t_user;

CREATE TABLE t_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色(ADMIN/USER)',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态(1:启用, 0:禁用)',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =============================================
-- 资源表
-- =============================================
CREATE TABLE t_resource (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '资源ID',
    name VARCHAR(100) NOT NULL COMMENT '资源名称',
    type VARCHAR(50) COMMENT '资源类型',
    location VARCHAR(200) COMMENT '位置描述',
    description TEXT COMMENT '详细描述',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态(1:可用, 0:不可用)',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源表';

-- =============================================
-- 预约表
-- =============================================
CREATE TABLE t_reservation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '预约ID',
    user_id BIGINT NOT NULL COMMENT '预约用户ID',
    resource_id BIGINT NOT NULL COMMENT '预约资源ID',
    reserve_date DATE NOT NULL COMMENT '预约日期',
    start_time TIME NOT NULL COMMENT '开始时间',
    end_time TIME NOT NULL COMMENT '结束时间',
    purpose VARCHAR(500) COMMENT '使用目的',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态(PENDING/APPROVED/REJECTED/CANCELLED)',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
    FOREIGN KEY (resource_id) REFERENCES t_resource(id) ON DELETE CASCADE,
    INDEX idx_reserve_date (reserve_date),
    INDEX idx_resource_date (resource_id, reserve_date),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约表';

-- =============================================
-- 初始化数据
-- =============================================

-- 初始化用户数据（密码为123456的BCrypt加密，但会被DataInitializer修正）
INSERT INTO t_user (username, password, real_name, phone, email, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKl23sDXE82ou6Ym/5rJ8cRAAXKi', '系统管理员', '13800138000', 'admin@example.com', 'ADMIN', 1),
('user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKl23sDXE82ou6Ym/5rJ8cRAAXKi', '张三', '13800138001', 'zhangsan@example.com', 'USER', 1),
('user2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKl23sDXE82ou6Ym/5rJ8cRAAXKi', '李四', '13800138002', 'lisi@example.com', 'USER', 1);

-- 初始化资源数据
INSERT INTO t_resource (name, type, location, description, status) VALUES
('会议室A', '会议室', '行政楼1层101室', '可容纳20人的中型会议室，配备投影仪、白板、视频会议设备', 1),
('会议室B', '会议室', '行政楼1层102室', '可容纳10人的小型会议室，配备投影仪、白板', 1),
('会议室C', '会议室', '行政楼2层201室', '可容纳50人的大型会议室，配备音响系统、投影仪、舞台', 1),
('培训教室1', '培训室', '培训中心1层', '可容纳30人的培训教室，配备电脑、投影仪', 1),
('培训教室2', '培训室', '培训中心2层', '可容纳40人的培训教室，配备电脑、投影仪、录播设备', 1),
('多功能厅', '活动场地', '综合楼3层', '可容纳100人的多功能厅，适合举办各类活动', 1),
('休息室', '休息区', '行政楼1层103室', '员工休息室，配备沙发、饮水机、咖啡机', 1),
('VIP接待室', '接待室', '行政楼5层501室', 'VIP客户接待室，装修豪华，配备茶具', 1);

-- 初始化预约数据（使用固定日期便于测试）
INSERT INTO t_reservation (user_id, resource_id, reserve_date, start_time, end_time, purpose, status, remark) VALUES
-- 今天的预约
(2, 1, CURDATE(), '09:00:00', '10:30:00', '部门周会', 'APPROVED', '每周例行会议'),
(2, 1, CURDATE(), '14:00:00', '16:00:00', '项目讨论', 'APPROVED', '新项目启动会议'),
(3, 2, CURDATE(), '10:00:00', '12:00:00', '客户洽谈', 'APPROVED', '重要客户来访'),
(3, 3, CURDATE(), '15:00:00', '17:00:00', '培训会议', 'PENDING', '新员工培训'),
-- 明天的预约
(2, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:00:00', '11:00:00', '产品评审', 'APPROVED', '产品方案评审'),
(2, 4, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '14:00:00', '17:00:00', '技术培训', 'APPROVED', 'Java技术分享'),
(3, 2, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '10:00:00', '11:30:00', '面试', 'PENDING', '招聘面试'),
-- 后天的预约
(2, 3, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '09:00:00', '12:00:00', '年度总结', 'PENDING', '年度工作总结大会'),
(3, 5, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '14:00:00', '16:30:00', '外部培训', 'APPROVED', '供应商培训');
