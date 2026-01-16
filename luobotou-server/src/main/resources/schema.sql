-- 创建数据库
CREATE DATABASE IF NOT EXISTS luobotou DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE luobotou;

-- 用户表
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密）',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 游戏记录表
CREATE TABLE game_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    score INT NOT NULL DEFAULT 0 COMMENT '得分',
    hit_count INT NOT NULL DEFAULT 0 COMMENT '命中次数',
    miss_count INT NOT NULL DEFAULT 0 COMMENT '未命中次数',
    accuracy DECIMAL(5,2) COMMENT '命中率',
    duration INT NOT NULL COMMENT '游戏时长（秒）',
    difficulty TINYINT NOT NULL COMMENT '难度：1-简单，2-中等，3-困难',
    game_mode VARCHAR(20) COMMENT '游戏模式',
    started_at DATETIME COMMENT '开始时间',
    ended_at DATETIME COMMENT '结束时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_score (score DESC),
    INDEX idx_created_at (created_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='游戏记录表';

-- 排行榜表
CREATE TABLE leaderboard (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    score INT NOT NULL COMMENT '最高分',
    hit_count INT NOT NULL COMMENT '命中次数',
    difficulty TINYINT NOT NULL COMMENT '难度',
    game_date DATETIME NOT NULL COMMENT '游戏日期',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_difficulty (user_id, difficulty),
    INDEX idx_score_difficulty (score DESC, difficulty),
    INDEX idx_difficulty (difficulty)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排行榜表';

-- 游戏配置表
CREATE TABLE game_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    user_id BIGINT COMMENT '用户ID（NULL表示默认配置）',
    difficulty TINYINT NOT NULL DEFAULT 2 COMMENT '难度：1-简单，2-中等，3-困难',
    mole_duration INT NOT NULL DEFAULT 2000 COMMENT '地鼠出现时长（毫秒）',
    mole_interval INT NOT NULL DEFAULT 1500 COMMENT '地鼠出现间隔（毫秒）',
    game_duration INT NOT NULL DEFAULT 60 COMMENT '游戏时长（秒）',
    hitsound_enabled TINYINT DEFAULT 1 COMMENT '击打音效开关：1-开启，0-关闭',
    bgm_enabled TINYINT DEFAULT 0 COMMENT '背景音乐开关：1-开启，0-关闭',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='游戏配置表';

-- 插入默认游戏配置
INSERT INTO game_config (user_id, difficulty, mole_duration, mole_interval, game_duration, hitsound_enabled, bgm_enabled) VALUES
(NULL, 1, 3000, 2000, 60, 1, 0),
(NULL, 2, 2000, 1500, 60, 1, 0),
(NULL, 3, 1000, 800, 60, 1, 0);
