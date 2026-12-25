-- 第 2 课初始数据：管理员、演示用户、10 个商家分类
-- 所有初始账号的密码都是 123456
SET NAMES utf8mb4;
USE local_life_review;

INSERT IGNORE INTO users (username, password_hash, nickname, role, status) VALUES
('admin', '$2b$10$Def4QfK9r1PrpQPCzM7Idui7KXQaR7P6UyYUf51s8IYye8PnsiEru', '平台管理员', 'ADMIN', 1),
('demo',  '$2b$10$jsyWGGJt9uG4HCyFn8nf0uWm9qkIbR081XYTTSC5uzIXx7UO/Wcti', '体验用户', 'USER', 1);

INSERT IGNORE INTO categories (id, name, icon, sort_order, status) VALUES
(1, '美食', '🍜', 1, 1),
(2, '咖啡饮品', '☕', 2, 1),
(3, '火锅', '🍲', 3, 1),
(4, '甜品烘焙', '🍰', 4, 1),
(5, '休闲娱乐', '🎮', 5, 1),
(6, '电影演出', '🎬', 6, 1),
(7, '丽人美发', '💇', 7, 1),
(8, '酒店民宿', '🏨', 8, 1),
(9, '运动健身', '🏋️', 9, 1),
(10, '购物', '🛍️', 10, 1);
