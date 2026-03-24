-- Migration script to add purchase_count column to products table
-- Run this SQL script in your PostgreSQL database

-- Add purchase_count column to products table
ALTER TABLE products 
ADD COLUMN IF NOT EXISTS purchase_count INTEGER DEFAULT 0;

-- Update existing products to have purchase_count = 0 if null
UPDATE products 
SET purchase_count = 0 
WHERE purchase_count IS NULL;

-- Optional: Update isFeatured flag based on purchase count for top selling products
-- This will mark top 20 products as featured
UPDATE products 
SET is_featured = TRUE 
WHERE id IN (
    SELECT id 
    FROM products 
    ORDER BY purchase_count DESC, rating DESC 
    LIMIT 20
);

-- Create index on purchase_count for better query performance
CREATE INDEX IF NOT EXISTS idx_products_purchase_count ON products(purchase_count DESC);

-- Verify the changes
SELECT id, name, purchase_count, is_featured 
FROM products 
ORDER BY purchase_count DESC 
LIMIT 10;
