-- 演示商家封面图和相册图
-- 图片文件在 backend/uploads/demo/，由本地脚本生成，可替换为真实门店照片
SET NAMES utf8mb4;
USE local_life_review;

DELETE FROM merchant_images WHERE url LIKE '/uploads/demo/%';

UPDATE merchants SET cover_image = '/uploads/demo/merchant-1-cover.jpg' WHERE id = 1;
UPDATE merchants SET cover_image = '/uploads/demo/merchant-2-cover.jpg' WHERE id = 2;
UPDATE merchants SET cover_image = '/uploads/demo/merchant-3-cover.jpg' WHERE id = 3;
UPDATE merchants SET cover_image = '/uploads/demo/merchant-4-cover.jpg' WHERE id = 4;
UPDATE merchants SET cover_image = '/uploads/demo/merchant-5-cover.jpg' WHERE id = 5;
UPDATE merchants SET cover_image = '/uploads/demo/merchant-6-cover.jpg' WHERE id = 6;
UPDATE merchants SET cover_image = '/uploads/demo/merchant-7-cover.jpg' WHERE id = 7;
UPDATE merchants SET cover_image = '/uploads/demo/merchant-8-cover.jpg' WHERE id = 8;
UPDATE merchants SET cover_image = '/uploads/demo/merchant-9-cover.jpg' WHERE id = 9;
UPDATE merchants SET cover_image = '/uploads/demo/merchant-10-cover.jpg' WHERE id = 10;
UPDATE merchants SET cover_image = '/uploads/demo/merchant-11-cover.jpg' WHERE id = 11;
UPDATE merchants SET cover_image = '/uploads/demo/merchant-12-cover.jpg' WHERE id = 12;

INSERT INTO merchant_images (merchant_id, url, sort_order) VALUES
(1, '/uploads/demo/merchant-1-1.jpg', 1),
(1, '/uploads/demo/merchant-1-2.jpg', 2),
(2, '/uploads/demo/merchant-2-1.jpg', 1),
(2, '/uploads/demo/merchant-2-2.jpg', 2),
(3, '/uploads/demo/merchant-3-1.jpg', 1),
(3, '/uploads/demo/merchant-3-2.jpg', 2),
(4, '/uploads/demo/merchant-4-1.jpg', 1),
(4, '/uploads/demo/merchant-4-2.jpg', 2),
(5, '/uploads/demo/merchant-5-1.jpg', 1),
(5, '/uploads/demo/merchant-5-2.jpg', 2),
(6, '/uploads/demo/merchant-6-1.jpg', 1),
(6, '/uploads/demo/merchant-6-2.jpg', 2),
(7, '/uploads/demo/merchant-7-1.jpg', 1),
(7, '/uploads/demo/merchant-7-2.jpg', 2),
(8, '/uploads/demo/merchant-8-1.jpg', 1),
(8, '/uploads/demo/merchant-8-2.jpg', 2),
(9, '/uploads/demo/merchant-9-1.jpg', 1),
(9, '/uploads/demo/merchant-9-2.jpg', 2),
(10, '/uploads/demo/merchant-10-1.jpg', 1),
(10, '/uploads/demo/merchant-10-2.jpg', 2),
(11, '/uploads/demo/merchant-11-1.jpg', 1),
(11, '/uploads/demo/merchant-11-2.jpg', 2),
(12, '/uploads/demo/merchant-12-1.jpg', 1),
(12, '/uploads/demo/merchant-12-2.jpg', 2);
