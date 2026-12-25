-- 演示轮播图数据
SET NAMES utf8mb4;
USE local_life_review;

DELETE FROM banners WHERE image_url LIKE '/uploads/demo/banner-%';

INSERT INTO banners (title, image_url, link_url, sort_order, status)
VALUES
('周末探店指南', '/uploads/demo/banner-1.jpg', '/merchants?categoryId=1', 1, 1),
('咖啡与下午茶', '/uploads/demo/banner-2.jpg', '/merchants?categoryId=2', 2, 1),
('人气火锅榜', '/uploads/demo/banner-3.jpg', '/merchants?categoryId=3', 3, 1);
