-- 本地生活商家点评平台 第 2 课：数据库表结构
-- 数据库：local_life_review
-- 说明：使用逻辑外键（不建物理外键），通过索引和服务层保证数据关系。
SET NAMES utf8mb4;
USE local_life_review;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    username VARCHAR(50) NOT NULL COMMENT '登录用户名',
    password_hash VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码哈希',
    nickname VARCHAR(50) NOT NULL COMMENT '昵称',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
    phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT 'USER-普通用户，MERCHANT-商家，ADMIN-管理员',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1-正常，0-禁用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username),
    KEY idx_users_role (role),
    KEY idx_users_status (status),
    CONSTRAINT chk_users_role CHECK (role IN ('USER', 'MERCHANT', 'ADMIN')),
    CONSTRAINT chk_users_status CHECK (status IN (0, 1))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表';

-- 2. 商家分类表
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    icon VARCHAR(50) DEFAULT NULL COMMENT '分类图标（emoji 或图标名）',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1-启用，0-停用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_categories_name (name),
    KEY idx_categories_status_sort (status, sort_order),
    CONSTRAINT chk_categories_status CHECK (status IN (0, 1))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商家分类表';

-- 3. 商家表
CREATE TABLE IF NOT EXISTS merchants (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    owner_user_id BIGINT DEFAULT NULL COMMENT '所属商家账号（users.id）',
    category_id BIGINT NOT NULL COMMENT '分类（categories.id）',
    name VARCHAR(100) NOT NULL COMMENT '商家名称',
    description TEXT COMMENT '商家简介',
    contact_phone VARCHAR(30) DEFAULT NULL COMMENT '联系电话',
    address VARCHAR(255) NOT NULL COMMENT '详细地址',
    city VARCHAR(50) NOT NULL COMMENT '城市',
    district VARCHAR(50) NOT NULL COMMENT '区/县',
    business_hours VARCHAR(100) DEFAULT NULL COMMENT '营业时间，例如 09:00-22:00',
    avg_price DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '人均价格',
    cover_image VARCHAR(255) DEFAULT NULL COMMENT '封面图地址',
    audit_status TINYINT NOT NULL DEFAULT 0 COMMENT '审核状态：0-待审核，1-已通过，2-已拒绝',
    audit_remark VARCHAR(255) DEFAULT NULL COMMENT '审核备注',
    audited_at DATETIME DEFAULT NULL COMMENT '审核时间',
    online_status TINYINT NOT NULL DEFAULT 1 COMMENT '上架状态：1-上架，0-下架',
    rating DECIMAL(2, 1) NOT NULL DEFAULT 0.0 COMMENT '平均评分（0-5）',
    review_count INT NOT NULL DEFAULT 0 COMMENT '已通过的评价数量',
    view_count INT NOT NULL DEFAULT 0 COMMENT '访问量',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_merchants_owner (owner_user_id),
    KEY idx_merchants_category (category_id),
    KEY idx_merchants_audit_online (audit_status, online_status),
    KEY idx_merchants_area (city, district),
    KEY idx_merchants_avg_price (avg_price),
    KEY idx_merchants_rating (rating),
    CONSTRAINT chk_merchants_audit_status CHECK (audit_status IN (0, 1, 2)),
    CONSTRAINT chk_merchants_online_status CHECK (online_status IN (0, 1)),
    CONSTRAINT chk_merchants_rating CHECK (rating >= 0 AND rating <= 5)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商家表';

-- 4. 商家图片表
CREATE TABLE IF NOT EXISTS merchant_images (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    merchant_id BIGINT NOT NULL COMMENT '商家（merchants.id）',
    url VARCHAR(255) NOT NULL COMMENT '图片地址',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_merchant_images_merchant (merchant_id, sort_order)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商家图片表';

-- 5. 用户评价表
CREATE TABLE IF NOT EXISTS reviews (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    merchant_id BIGINT NOT NULL COMMENT '商家（merchants.id）',
    user_id BIGINT NOT NULL COMMENT '评价用户（users.id）',
    rating TINYINT NOT NULL COMMENT '星级评分：1-5',
    content TEXT NOT NULL COMMENT '评价内容',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '审核状态：0-待审核，1-已通过，2-已拒绝/隐藏',
    like_count INT NOT NULL DEFAULT 0 COMMENT '点赞数',
    reply_content TEXT COMMENT '商家回复（第二阶段使用）',
    reply_at DATETIME DEFAULT NULL COMMENT '商家回复时间',
    audit_remark VARCHAR(255) DEFAULT NULL COMMENT '审核备注',
    audited_at DATETIME DEFAULT NULL COMMENT '审核时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_reviews_merchant_status_created (merchant_id, status, created_at),
    KEY idx_reviews_user_created (user_id, created_at),
    KEY idx_reviews_status_created (status, created_at),
    CONSTRAINT chk_reviews_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT chk_reviews_status CHECK (status IN (0, 1, 2))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户评价表';

-- 6. 评价图片表
CREATE TABLE IF NOT EXISTS review_images (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    review_id BIGINT NOT NULL COMMENT '评价（reviews.id）',
    url VARCHAR(255) NOT NULL COMMENT '图片地址',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_review_images_review (review_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评价图片表';

-- 7. 评价点赞表
CREATE TABLE IF NOT EXISTS review_likes (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    review_id BIGINT NOT NULL COMMENT '评价（reviews.id）',
    user_id BIGINT NOT NULL COMMENT '点赞用户（users.id）',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_review_likes_review_user (review_id, user_id),
    KEY idx_review_likes_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评价点赞表';

-- 8. 商家收藏表
CREATE TABLE IF NOT EXISTS favorites (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id BIGINT NOT NULL COMMENT '用户（users.id）',
    merchant_id BIGINT NOT NULL COMMENT '商家（merchants.id）',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_favorites_user_merchant (user_id, merchant_id),
    KEY idx_favorites_merchant (merchant_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商家收藏表';

-- 9. 首页轮播图表
CREATE TABLE IF NOT EXISTS banners (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    title VARCHAR(100) NOT NULL COMMENT '轮播图标题',
    image_url VARCHAR(255) NOT NULL COMMENT '图片地址',
    link_url VARCHAR(255) DEFAULT NULL COMMENT '跳转地址',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1-显示，0-隐藏',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_banners_status_sort (status, sort_order),
    CONSTRAINT chk_banners_status CHECK (status IN (0, 1))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '首页轮播图表';
