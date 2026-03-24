"""
Hybrid Recommendation Service
Handles training, incremental updates, and recommendation generation
"""
import pandas as pd
import logging
from typing import List, Dict, Optional
from app.models.hybrid_recommender import HybridRecommender
from app.services.data_processor import DataProcessor
from datetime import datetime

logger = logging.getLogger(__name__)


class HybridRecommendationService:
    """
    Service layer for hybrid recommendation system
    """
    
    def __init__(self, model_dir: str = "./models"):
        self.recommender = HybridRecommender(model_dir=model_dir)
        self.data_processor = DataProcessor()
        self.last_training_data_hash = None
        
        # Try to load existing model on startup
        self.recommender.load_model(version="latest")
    
    def train_model(self, force: bool = False) -> Dict:
        """
        Train the hybrid recommendation model
        
        Args:
            force: Force retraining even if data hasn't changed
            
        Returns:
            Training results and statistics
        """
        try:
            logger.info("Starting model training...")
            
            # Load data
            interactions_df = self.data_processor.load_interactions()
            products_df = self.data_processor.load_products()
            
            if interactions_df.empty:
                logger.warning("No interactions data available")
                return {
                    'success': False,
                    'message': 'No interactions data available',
                    'stats': {}
                }
            
            # Check if data has changed
            current_hash = hash(str(interactions_df.values.tobytes()))
            if not force and current_hash == self.last_training_data_hash:
                logger.info("Data hasn't changed, skipping training")
                return {
                    'success': True,
                    'message': 'Model already up-to-date',
                    'stats': self.recommender.get_model_info()
                }
            
            # Aggregate interactions
            interactions_df = self.data_processor.aggregate_user_interactions(interactions_df)
            
            # Train model
            success = self.recommender.fit(interactions_df, products_df)
            
            if success:
                # Save model
                self.recommender.save_model()
                self.last_training_data_hash = current_hash
                
                return {
                    'success': True,
                    'message': 'Model trained successfully',
                    'stats': self.recommender.get_model_info()
                }
            else:
                return {
                    'success': False,
                    'message': 'Training failed',
                    'stats': {}
                }
                
        except Exception as e:
            logger.error(f"Error training model: {e}", exc_info=True)
            return {
                'success': False,
                'message': f'Training error: {str(e)}',
                'stats': {}
            }
    
    def train_incremental(self, user_ids: Optional[List[int]] = None) -> Dict:
        """
        Incremental training - update only changed users
        
        Args:
            user_ids: List of user IDs to update. If None, detect changed users.
            
        Returns:
            Training results
        """
        try:
            logger.info("Starting incremental training...")
            
            if not self.recommender.is_trained:
                logger.info("No existing model, performing full training")
                return self.train_model()
            
            # Load current interactions
            interactions_df = self.data_processor.load_interactions()
            products_df = self.data_processor.load_products()
            
            if interactions_df.empty:
                return {
                    'success': False,
                    'message': 'No interactions data',
                    'stats': {}
                }
            
            # Aggregate interactions
            interactions_df = self.data_processor.aggregate_user_interactions(interactions_df)
            
            # If user_ids not specified, detect new/changed users
            if user_ids is None:
                current_users = set(interactions_df['user_id'].unique())
                existing_users = set(self.recommender.user_ids)
                user_ids = list(current_users - existing_users)
                
                if not user_ids:
                    logger.info("No new users detected")
                    # Still update content-based for new products
                    self.recommender._train_content_based(products_df)
                    self.recommender.save_model()
                    
                    return {
                        'success': True,
                        'message': 'Content model updated',
                        'stats': self.recommender.get_model_info()
                    }
            
            logger.info(f"Updating {len(user_ids)} users incrementally")
            
            # For simplicity, retrain full model
            # In production, you could implement true incremental updates
            # by only updating affected rows in similarity matrices
            success = self.recommender.fit(interactions_df, products_df)
            
            if success:
                self.recommender.save_model()
                return {
                    'success': True,
                    'message': f'Incremental training completed for {len(user_ids)} users',
                    'stats': self.recommender.get_model_info()
                }
            else:
                return {
                    'success': False,
                    'message': 'Incremental training failed',
                    'stats': {}
                }
                
        except Exception as e:
            logger.error(f"Error in incremental training: {e}", exc_info=True)
            return {
                'success': False,
                'message': f'Incremental training error: {str(e)}',
                'stats': {}
            }
    
    def update_product_embeddings(self, product_ids: Optional[List[int]] = None) -> Dict:
        """
        Update TF-IDF embeddings for new/changed products
        
        Args:
            product_ids: List of product IDs to update. If None, update all.
            
        Returns:
            Update results
        """
        try:
            logger.info("Updating product embeddings...")
            
            products_df = self.data_processor.load_products()
            
            if products_df.empty:
                return {
                    'success': False,
                    'message': 'No products data',
                }
            
            # Filter products if specified
            if product_ids:
                products_df = products_df[products_df['id'].isin(product_ids)]
                logger.info(f"Updating embeddings for {len(products_df)} products")
            
            # Retrain content-based component
            self.recommender._train_content_based(products_df)
            self.recommender.save_model()
            
            return {
                'success': True,
                'message': f'Product embeddings updated for {len(products_df)} products',
                'n_products': len(products_df)
            }
            
        except Exception as e:
            logger.error(f"Error updating product embeddings: {e}", exc_info=True)
            return {
                'success': False,
                'message': f'Error: {str(e)}'
            }
    
    def get_hybrid_recommendations(
        self,
        user_id: int,
        limit: int = 10,
        diversity: float = 0.7
    ) -> List[int]:
        """
        Get hybrid recommendations for a user
        
        Args:
            user_id: Target user ID
            limit: Number of recommendations
            diversity: MMR diversity parameter (0-1)
            
        Returns:
            List of recommended product IDs
        """
        if not self.recommender.is_trained:
            logger.warning("Model not trained, returning empty recommendations")
            return []
        
        try:
            recommendations = self.recommender.recommend_hybrid(
                user_id=user_id,
                n_recommendations=limit,
                diversity=diversity,
                exclude_interacted=True
            )
            
            return [product_id for product_id, score in recommendations]
            
        except Exception as e:
            logger.error(f"Error getting recommendations for user {user_id}: {e}")
            return []
    
    def get_cold_start_recommendations(
        self,
        category_id: Optional[int] = None,
        limit: int = 10
    ) -> List[int]:
        """
        Get recommendations for new users (cold start)
        
        Args:
            category_id: Optional category to filter by
            limit: Number of recommendations
            
        Returns:
            List of recommended product IDs
        """
        try:
            recommendations = self.recommender.recommend_cold_start_user(
                category_id=category_id,
                n_recommendations=limit
            )
            
            return [product_id for product_id, score in recommendations]
            
        except Exception as e:
            logger.error(f"Error getting cold start recommendations: {e}")
            return []
    
    def get_similar_products(
        self,
        product_id: int,
        limit: int = 6
    ) -> List[int]:
        """
        Get similar products using content-based filtering
        
        Args:
            product_id: Source product ID
            limit: Number of recommendations
            
        Returns:
            List of similar product IDs
        """
        if not self.recommender.is_trained:
            logger.warning("Model not trained")
            return []
        
        try:
            recommendations = self.recommender.recommend_similar_products(
                product_id=product_id,
                n_recommendations=limit
            )
            
            return [product_id for product_id, score in recommendations]
            
        except Exception as e:
            logger.error(f"Error getting similar products for {product_id}: {e}")
            return []
    
    def get_category_recommendations(
        self,
        category_id: int,
        limit: int = 10
    ) -> List[int]:
        """
        Get top products in a category (for cold start)
        
        Args:
            category_id: Category ID
            limit: Number of recommendations
            
        Returns:
            List of product IDs
        """
        return self.get_cold_start_recommendations(
            category_id=category_id,
            limit=limit
        )
    
    def evaluate_model(self, test_size: float = 0.2, k: int = 10) -> Dict:
        """
        Evaluate model performance using train/test split
        
        Args:
            test_size: Proportion of data to use for testing
            k: Number of recommendations for metrics
            
        Returns:
            Evaluation metrics
        """
        if not self.recommender.is_trained:
            return {
                'success': False,
                'message': 'Model not trained',
                'metrics': {}
            }
        
        try:
            logger.info(f"Evaluating model with test_size={test_size}, k={k}")
            
            # Load all interactions
            interactions_df = self.data_processor.load_interactions()
            interactions_df = self.data_processor.aggregate_user_interactions(interactions_df)
            
            # Split by user
            users = interactions_df['user_id'].unique()
            n_test_users = int(len(users) * test_size)
            test_users = set(users[-n_test_users:])
            
            test_interactions = interactions_df[
                interactions_df['user_id'].isin(test_users)
            ]
            
            # Evaluate
            metrics = self.recommender.evaluate(test_interactions, k=k)
            
            return {
                'success': True,
                'message': 'Evaluation completed',
                'metrics': metrics,
                'test_users': len(test_users),
                'test_interactions': len(test_interactions)
            }
            
        except Exception as e:
            logger.error(f"Error evaluating model: {e}", exc_info=True)
            return {
                'success': False,
                'message': f'Evaluation error: {str(e)}',
                'metrics': {}
            }
    
    def get_model_info(self) -> Dict:
        """Get model information and statistics"""
        return self.recommender.get_model_info()
