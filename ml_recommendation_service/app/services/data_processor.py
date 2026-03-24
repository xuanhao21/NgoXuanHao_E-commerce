import pandas as pd
import psycopg2
from typing import Dict, List
import logging
import os
from dotenv import load_dotenv

load_dotenv()
logger = logging.getLogger(__name__)


class DataProcessor:
    """
    Handles data loading and preprocessing from PostgreSQL database
    """
    
    def __init__(self, database_url: str = None):
        self.database_url = database_url or os.getenv('DATABASE_URL')
        
    def get_db_connection(self):
        """Create database connection"""
        try:
            conn = psycopg2.connect(self.database_url)
            return conn
        except Exception as e:
            logger.error(f"Database connection error: {e}")
            raise
    
    def load_interactions(self) -> pd.DataFrame:
        """
        Load user interactions from database
        
        Returns:
            DataFrame with columns [user_id, product_id, interaction_score, created_at]
        """
        try:
            query = """
                SELECT 
                    user_id,
                    product_id,
                    interaction_score,
                    created_at
                FROM user_interactions
                WHERE user_id IS NOT NULL 
                  AND product_id IS NOT NULL
                ORDER BY created_at DESC
            """
            
            conn = self.get_db_connection()
            df = pd.read_sql(query, conn)
            conn.close()
            
            logger.info(f"Loaded {len(df)} interactions from database")
            return df
            
        except Exception as e:
            logger.error(f"Error loading interactions: {e}")
            return pd.DataFrame(columns=['user_id', 'product_id', 'interaction_score', 'created_at'])
    
    def load_products(self) -> pd.DataFrame:
        """
        Load product data from database with full features for content-based filtering
        
        Returns:
            DataFrame with product information including text features
        """
        try:
            query = """
                SELECT 
                    p.id,
                    p.name,
                    p.description,
                    p.category_id,
                    c.name as category_name,
                    p.original_price,
                    p.sale_price,
                    p.rating,
                    p.review_count,
                    p.purchase_count,
                    p.stock_quantity
                FROM products p
                LEFT JOIN categories c ON p.category_id = c.id
                WHERE p.id IS NOT NULL
            """
            
            conn = self.get_db_connection()
            df = pd.read_sql(query, conn)
            conn.close()
            
            # Fill missing text fields
            df['description'] = df['description'].fillna('')
            df['category_name'] = df['category_name'].fillna('')
            
            # Add empty columns for features not in DB
            df['tags'] = ''
            df['brand'] = ''
            
            logger.info(f"Loaded {len(df)} products from database")
            return df
            
        except Exception as e:
            logger.error(f"Error loading products: {e}")
            return pd.DataFrame()
    
    def aggregate_user_interactions(self, df: pd.DataFrame) -> pd.DataFrame:
        """
        Aggregate multiple interactions between same user-product pair
        
        Args:
            df: Raw interactions DataFrame
            
        Returns:
            Aggregated DataFrame with total scores
        """
        try:
            # Sum up all interaction scores for each user-product pair
            aggregated = df.groupby(['user_id', 'product_id']).agg({
                'interaction_score': 'sum',
                'created_at': 'max'
            }).reset_index()
            
            # Normalize scores to 0-10 range
            max_score = aggregated['interaction_score'].max()
            if max_score > 0:
                aggregated['interaction_score'] = (aggregated['interaction_score'] / max_score) * 10
            
            logger.info(f"Aggregated to {len(aggregated)} unique user-product pairs")
            return aggregated
            
        except Exception as e:
            logger.error(f"Error aggregating interactions: {e}")
            return df
    
    def save_product_similarities(self, similarities: List[Dict]):
        """
        Save product similarities to database
        
        Args:
            similarities: List of dicts with product_id, similar_product_id, similarity_score
        """
        try:
            conn = self.get_db_connection()
            cursor = conn.cursor()
            
            # Clear existing similarities
            cursor.execute("DELETE FROM product_similarities WHERE algorithm = 'collaborative_filtering'")
            
            # Insert new similarities
            insert_query = """
                INSERT INTO product_similarities 
                (product_id, similar_product_id, similarity_score, algorithm, updated_at)
                VALUES (%s, %s, %s, 'collaborative_filtering', NOW())
                ON CONFLICT (product_id, similar_product_id) 
                DO UPDATE SET 
                    similarity_score = EXCLUDED.similarity_score,
                    updated_at = NOW()
            """
            
            for sim in similarities:
                cursor.execute(insert_query, (
                    sim['product_id'],
                    sim['similar_product_id'],
                    sim['similarity_score']
                ))
            
            conn.commit()
            cursor.close()
            conn.close()
            
            logger.info(f"Saved {len(similarities)} product similarities to database")
            
        except Exception as e:
            logger.error(f"Error saving similarities: {e}")
            raise
    
    def get_user_stats(self, user_id: int) -> Dict:
        """
        Get statistics for a specific user
        """
        try:
            query = """
                SELECT 
                    COUNT(*) as total_interactions,
                    COUNT(DISTINCT product_id) as unique_products,
                    SUM(CASE WHEN interaction_type = 'PURCHASE' THEN 1 ELSE 0 END) as purchases,
                    AVG(interaction_score) as avg_score
                FROM user_interactions
                WHERE user_id = %s
            """
            
            conn = self.get_db_connection()
            cursor = conn.cursor()
            cursor.execute(query, (user_id,))
            result = cursor.fetchone()
            cursor.close()
            conn.close()
            
            return {
                'total_interactions': result[0] if result else 0,
                'unique_products': result[1] if result else 0,
                'purchases': result[2] if result else 0,
                'avg_score': float(result[3]) if result and result[3] else 0.0
            }
            
        except Exception as e:
            logger.error(f"Error getting user stats: {e}")
            return {}
