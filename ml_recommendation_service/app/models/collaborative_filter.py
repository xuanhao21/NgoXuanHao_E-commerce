import numpy as np
import pandas as pd
from sklearn.metrics.pairwise import cosine_similarity
from scipy.sparse import csr_matrix
from typing import List, Dict, Tuple
import logging

logger = logging.getLogger(__name__)


class CollaborativeFilter:
    """
    Collaborative Filtering recommendation system
    Supports both user-based and item-based filtering
    """
    
    def __init__(self, min_interactions: int = 5):
        self.min_interactions = min_interactions
        self.user_item_matrix = None
        self.user_similarity = None
        self.item_similarity = None
        self.user_ids = None
        self.product_ids = None
        
    def fit(self, interactions_df: pd.DataFrame):
        """
        Train the collaborative filtering model
        
        Args:
            interactions_df: DataFrame with columns [user_id, product_id, interaction_score]
        """
        try:
            logger.info(f"Training CF model with {len(interactions_df)} interactions")
            
            # Create user-item matrix
            self.user_item_matrix = interactions_df.pivot_table(
                index='user_id',
                columns='product_id',
                values='interaction_score',
                fill_value=0
            )
            
            self.user_ids = self.user_item_matrix.index.tolist()
            self.product_ids = self.user_item_matrix.columns.tolist()
            
            # Calculate user similarity
            user_matrix = self.user_item_matrix.values
            self.user_similarity = cosine_similarity(user_matrix)
            
            # Calculate item similarity
            item_matrix = self.user_item_matrix.T.values
            self.item_similarity = cosine_similarity(item_matrix)
            
            logger.info(f"Model trained: {len(self.user_ids)} users, {len(self.product_ids)} products")
            
        except Exception as e:
            logger.error(f"Error training CF model: {e}")
            raise
    
    def recommend_for_user(self, user_id: int, n_recommendations: int = 10) -> List[int]:
        """
        Get product recommendations for a user
        
        Args:
            user_id: User ID
            n_recommendations: Number of recommendations to return
            
        Returns:
            List of recommended product IDs
        """
        try:
            if user_id not in self.user_ids:
                logger.warning(f"User {user_id} not in training data, returning popular items")
                return self._get_popular_items(n_recommendations)
            
            user_idx = self.user_ids.index(user_id)
            
            # Get similar users
            user_similarities = self.user_similarity[user_idx]
            similar_users_idx = np.argsort(user_similarities)[::-1][1:11]  # Top 10 similar users
            
            # Aggregate scores from similar users
            recommendations_scores = np.zeros(len(self.product_ids))
            
            for similar_user_idx in similar_users_idx:
                similarity_score = user_similarities[similar_user_idx]
                user_ratings = self.user_item_matrix.iloc[similar_user_idx].values
                recommendations_scores += similarity_score * user_ratings
            
            # Remove items user has already interacted with
            user_interactions = self.user_item_matrix.iloc[user_idx].values
            recommendations_scores[user_interactions > 0] = -1
            
            # Get top N recommendations
            top_indices = np.argsort(recommendations_scores)[::-1][:n_recommendations]
            recommended_products = [self.product_ids[idx] for idx in top_indices if recommendations_scores[idx] > 0]
            
            # If not enough recommendations, add popular items
            if len(recommended_products) < n_recommendations:
                popular = self._get_popular_items(n_recommendations - len(recommended_products))
                recommended_products.extend([p for p in popular if p not in recommended_products])
            
            return recommended_products[:n_recommendations]
            
        except Exception as e:
            logger.error(f"Error generating recommendations for user {user_id}: {e}")
            return self._get_popular_items(n_recommendations)
    
    def get_similar_products(self, product_id: int, n_similar: int = 6) -> List[Tuple[int, float]]:
        """
        Get similar products based on item-based collaborative filtering
        
        Args:
            product_id: Product ID
            n_similar: Number of similar products to return
            
        Returns:
            List of tuples (product_id, similarity_score)
        """
        try:
            if product_id not in self.product_ids:
                logger.warning(f"Product {product_id} not in training data")
                return []
            
            product_idx = self.product_ids.index(product_id)
            
            # Get similarity scores
            similarities = self.item_similarity[product_idx]
            
            # Get top N similar products (excluding itself)
            similar_indices = np.argsort(similarities)[::-1][1:n_similar+1]
            
            similar_products = [
                (self.product_ids[idx], float(similarities[idx]))
                for idx in similar_indices
                if similarities[idx] > 0
            ]
            
            return similar_products
            
        except Exception as e:
            logger.error(f"Error finding similar products for {product_id}: {e}")
            return []
    
    def _get_popular_items(self, n_items: int) -> List[int]:
        """
        Get most popular items based on interaction counts
        """
        if self.user_item_matrix is None:
            return []
        
        item_popularity = self.user_item_matrix.sum(axis=0)
        top_items_idx = np.argsort(item_popularity.values)[::-1][:n_items]
        return [self.product_ids[idx] for idx in top_items_idx]
    
    def get_model_stats(self) -> Dict:
        """
        Get model statistics
        """
        if self.user_item_matrix is None:
            return {"status": "not_trained"}
        
        total_interactions = (self.user_item_matrix > 0).sum().sum()
        sparsity = 1 - (total_interactions / (len(self.user_ids) * len(self.product_ids)))
        
        return {
            "status": "trained",
            "n_users": len(self.user_ids),
            "n_products": len(self.product_ids),
            "total_interactions": int(total_interactions),
            "sparsity": float(sparsity),
            "avg_interactions_per_user": float(total_interactions / len(self.user_ids))
        }
