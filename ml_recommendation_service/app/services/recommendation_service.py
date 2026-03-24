import logging
from typing import List, Dict
from app.models.collaborative_filter import CollaborativeFilter
from app.services.data_processor import DataProcessor

logger = logging.getLogger(__name__)


class RecommendationService:
    """
    Main recommendation service that coordinates data loading and model training
    """
    
    def __init__(self):
        self.cf_model = CollaborativeFilter(min_interactions=5)
        self.data_processor = DataProcessor()
        self.is_trained = False
        
    def train_model(self):
        """
        Train the collaborative filtering model with latest data
        """
        try:
            logger.info("Starting model training...")
            
            # Load interactions
            interactions_df = self.data_processor.load_interactions()
            
            if len(interactions_df) < 2:
                logger.warning("Not enough interactions to train model")
                return False
            
            # Aggregate interactions
            aggregated_df = self.data_processor.aggregate_user_interactions(interactions_df)
            
            # Train model
            self.cf_model.fit(aggregated_df)
            
            # Cache product similarities
            self._cache_product_similarities()
            
            self.is_trained = True
            logger.info("Model training completed successfully")
            return True
            
        except Exception as e:
            logger.error(f"Error training model: {e}")
            return False
    
    def get_recommendations_for_user(self, user_id: int, limit: int = 10) -> List[int]:
        """
        Get product recommendations for a user
        """
        if not self.is_trained:
            logger.warning("Model not trained, training now...")
            self.train_model()
        
        try:
            recommendations = self.cf_model.recommend_for_user(user_id, limit)
            logger.info(f"Generated {len(recommendations)} recommendations for user {user_id}")
            return recommendations
        except Exception as e:
            logger.error(f"Error getting recommendations: {e}")
            return []
    
    def get_similar_products(self, product_id: int, limit: int = 6) -> List[Dict]:
        """
        Get similar products
        """
        if not self.is_trained:
            logger.warning("Model not trained, training now...")
            self.train_model()
        
        try:
            similar = self.cf_model.get_similar_products(product_id, limit)
            return [
                {"product_id": pid, "similarity_score": score}
                for pid, score in similar
            ]
        except Exception as e:
            logger.error(f"Error getting similar products: {e}")
            return []
    
    def _cache_product_similarities(self):
        """
        Pre-calculate and cache product similarities in database
        """
        try:
            logger.info("Caching product similarities...")
            
            products_df = self.data_processor.load_products()
            similarities = []
            
            for product_id in products_df['id'].tolist():
                similar_products = self.cf_model.get_similar_products(product_id, 10)
                
                for similar_id, score in similar_products:
                    similarities.append({
                        'product_id': product_id,
                        'similar_product_id': similar_id,
                        'similarity_score': score
                    })
            
            if similarities:
                self.data_processor.save_product_similarities(similarities)
                logger.info(f"Cached {len(similarities)} product similarities")
            
        except Exception as e:
            logger.error(f"Error caching similarities: {e}")
    
    def get_model_info(self) -> Dict:
        """
        Get model information and statistics
        """
        stats = self.cf_model.get_model_stats()
        stats['is_trained'] = self.is_trained
        return stats
    
    def retrain_if_needed(self, force: bool = False) -> bool:
        """
        Retrain model if needed or forced
        """
        if force or not self.is_trained:
            return self.train_model()
        return True
