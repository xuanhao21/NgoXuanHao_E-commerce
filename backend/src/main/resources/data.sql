-- Khởi tạo dữ liệu mẫu cho database

-- Xóa dữ liệu cũ (nếu có)
TRUNCATE TABLE products CASCADE;
TRUNCATE TABLE categories CASCADE;

-- Thêm danh mục
INSERT INTO categories (id, name, description, icon, product_count, created_at, updated_at) VALUES
(1, 'Phones', 'Điện thoại và phụ kiện', '📱', 120, NOW(), NOW()),
(2, 'Headphones', 'Tai nghe và âm thanh', '🎧', 85, NOW(), NOW()),
(3, 'Watches', 'Đồng hồ thông minh', '⌚', 64, NOW(), NOW()),
(4, 'Cameras', 'Camera và thiết bị quay', '📷', 42, NOW(), NOW()),
(5, 'Laptops', 'Máy tính xách tay', '💻', 95, NOW(), NOW()),
(6, 'Speakers', 'Loa và âm thanh', '🔊', 58, NOW(), NOW());

-- Thêm sản phẩm
INSERT INTO products (name, description, original_price, sale_price, rating, review_count, image_url, stock_quantity, category_id, is_featured, is_on_sale, created_at, updated_at) VALUES
('Phone Holder Stand', 'Giá đỡ điện thoại tiện dụng, xoay 360 độ', 39.99, 29.99, 4.5, 738, 'https://images.unsplash.com/photo-1601784551446-20c9e07cdbdb', 100, 1, true, true, NOW(), NOW()),
('Wireless Headband', 'Tai nghe không dây cao cấp, âm thanh sống động', 120.00, 97.00, 4.8, 1205, 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e', 50, 2, true, true, NOW(), NOW()),
('Smart Speaker Alexa', 'Loa thông minh điều khiển bằng giọng nói', 45.00, 29.90, 4.3, 456, 'https://images.unsplash.com/photo-1589492477829-5e65395b66cc', 75, 6, true, true, NOW(), NOW()),
('Security Camera CCTV', 'Camera an ninh HD, quay đêm rõ nét', 120.00, 95.00, 4.6, 892, 'https://images.unsplash.com/photo-1557324232-b8917d3c3dcb', 30, 4, true, true, NOW(), NOW()),
('Bluetooth Speaker Polar 32', 'Loa bluetooth chống nước, âm bass mạnh mẽ', 110.00, 91.10, 4.7, 634, 'https://images.unsplash.com/photo-1608043152269-423dbba4e7e1', 60, 6, true, true, NOW(), NOW()),
('Wireless Earbuds R175', 'Tai nghe nhét tai không dây, pin 24h', 70.00, 54.70, 4.5, 521, 'https://images.unsplash.com/photo-1590658268037-6bf12165a8df', 120, 2, true, true, NOW(), NOW()),
('TWS Earbuds Bulug', 'Tai nghe True Wireless nhỏ gọn', 45.00, 29.90, 4.4, 312, 'https://images.unsplash.com/photo-1606841837239-c5a1a4a07af7', 90, 2, true, true, NOW(), NOW()),
('Premium Headband Replis', 'Tai nghe over-ear cao cấp, chống ồn chủ động', 100.00, 82.00, 4.9, 1456, 'https://images.unsplash.com/photo-1546435770-a3e426bf472b', 40, 2, true, true, NOW(), NOW()),
('Smart Watch Pro', 'Đồng hồ thông minh theo dõi sức khỏe', 199.00, 149.00, 4.6, 823, 'https://images.unsplash.com/photo-1523275335684-37898b6baf30', 55, 3, true, true, NOW(), NOW()),
('Laptop Gaming X15', 'Laptop gaming hiệu năng cao, RTX 4060', 1499.00, 1299.00, 4.8, 567, 'https://images.unsplash.com/photo-1603302576837-37561b2e2302', 25, 5, true, true, NOW(), NOW()),
('Mirrorless Camera Alpha', 'Máy ảnh mirrorless chuyên nghiệp 24MP', 899.00, 799.00, 4.7, 234, 'https://images.unsplash.com/photo-1516035069371-29a1b244cc32', 15, 4, false, true, NOW(), NOW()),
('Portable SSD 1TB', 'Ổ cứng SSD di động tốc độ cao', 129.00, 99.00, 4.5, 678, 'https://images.unsplash.com/photo-1597872200969-2b65d56bd16b', 80, 5, false, true, NOW(), NOW());

-- Thêm users mẫu
INSERT INTO users (id, name, email, password, phone, address, city, country, zip_code, member_status, created_at, updated_at) VALUES
(1, 'John Doe', 'john.doe@example.com', '$2a$10$dummyhashedpassword', '+1 234 567 8900', '123 Main Street', 'New York', 'United States', '10001', 'Premium', NOW(), NOW()),
(2, 'Jane Smith', 'jane.smith@example.com', '$2a$10$dummyhashedpassword', '+1 234 567 8901', '456 Oak Avenue', 'Los Angeles', 'United States', '90001', 'Standard', NOW(), NOW());

-- Thêm orders mẫu
INSERT INTO orders (id, order_number, user_id, status, total_amount, shipping_fee, tax_amount, shipping_address, shipping_city, shipping_country, shipping_zip_code, payment_method, payment_status, order_date, delivered_date, created_at, updated_at) VALUES
(1, 'ORD-2024-001', 1, 'Delivered', 326.99, 10.00, 28.90, '123 Main Street', 'New York', 'United States', '10001', 'Credit Card', 'Paid', NOW() - INTERVAL '15 days', NOW() - INTERVAL '10 days', NOW() - INTERVAL '15 days', NOW()),
(2, 'ORD-2024-002', 1, 'Shipped', 1408.00, 0.00, 129.90, '123 Main Street', 'New York', 'United States', '10001', 'PayPal', 'Paid', NOW() - INTERVAL '5 days', NULL, NOW() - INTERVAL '5 days', NOW()),
(3, 'ORD-2024-003', 1, 'Processing', 126.90, 10.00, 10.90, '123 Main Street', 'New York', 'United States', '10001', 'Credit Card', 'Paid', NOW() - INTERVAL '2 days', NULL, NOW() - INTERVAL '2 days', NOW()),
(4, 'ORD-2024-004', 2, 'Delivered', 211.00, 10.00, 18.10, '456 Oak Avenue', 'Los Angeles', 'United States', '90001', 'Credit Card', 'Paid', NOW() - INTERVAL '20 days', NOW() - INTERVAL '15 days', NOW() - INTERVAL '20 days', NOW());

-- Thêm order items
INSERT INTO order_items (order_id, product_id, quantity, price, subtotal) VALUES
-- Order 1
(1, 1, 2, 29.99, 59.98),
(1, 2, 1, 97.00, 97.00),
(1, 3, 1, 29.90, 29.90),
(1, 6, 2, 54.70, 109.40),
-- Order 2
(2, 10, 1, 1299.00, 1299.00),
(2, 11, 1, 99.00, 99.00),
-- Order 3
(3, 7, 1, 29.90, 29.90),
(3, 12, 1, 99.00, 99.00),
-- Order 4
(4, 2, 1, 97.00, 97.00),
(4, 5, 1, 91.10, 91.10);

-- Thêm wishlist items
INSERT INTO wishlist (user_id, product_id, added_at) VALUES
(1, 9, NOW() - INTERVAL '3 days'),
(1, 10, NOW() - INTERVAL '5 days'),
(1, 11, NOW() - INTERVAL '7 days'),
(1, 4, NOW() - INTERVAL '1 day'),
(2, 1, NOW() - INTERVAL '2 days'),
(2, 3, NOW() - INTERVAL '4 days'),
(2, 8, NOW() - INTERVAL '6 days'),
(2, 12, NOW() - INTERVAL '8 days');

-- Reset sequences
ALTER SEQUENCE categories_id_seq RESTART WITH 7;
ALTER SEQUENCE products_id_seq RESTART WITH 13;
ALTER SEQUENCE users_id_seq RESTART WITH 3;
ALTER SEQUENCE orders_id_seq RESTART WITH 5;
ALTER SEQUENCE order_items_id_seq RESTART WITH 15;
ALTER SEQUENCE wishlist_id_seq RESTART WITH 9;
