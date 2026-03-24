"""
Hybrid Recommendation System
Combines: 70% Collaborative Filtering (Cosine + SVD) + 20% Content-based + 10% Popularity
"""
import numpy as np
import pandas as pd
from sklearn.metrics.pairwise import cosine_similarity
from sklearn.decomposition import TruncatedSVD
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics import ndcg_score
from scipy.sparse import csr_matrix
import joblib
import logging
from pathlib import Path
from typing import List, Dict, Tuple, Optional
from datetime import datetime

logger = logging.getLogger(__name__)


class HybridRecommender:
    """
    Production-grade Hybrid Recommendation System
    """
    
    def __init__(self, model_dir: str = "./models"):
        self.model_dir = Path(model_dir)
        self.model_dir.mkdir(parents=True, exist_ok=True)
        
        # Collaborative Filtering components
        self.user_item_matrix = None
        self.user_similarity = None
        self.item_similarity = None
        self.svd_model = None
        self.user_factors = None
        self.item_factors = None
        
        # Content-based components
        self.tfidf_vectorizer = None
        self.content_matrix = None
        self.product_features_df = None
        
        # Metadata
        self.user_ids = []
        self.product_ids = []
        self.model_version = None
        self.last_trained = None
        self.is_trained = False
        
        # Hyperparameters
        self.cf_weight = 0.7
        self.content_weight = 0.2
        self.popularity_weight = 0.1
        self.svd_components = 50
        self.min_interactions = 2
        
    def fit(self, interactions_df: pd.DataFrame, products_df: pd.DataFrame):
        """
        Train hybrid model on interactions and product features
        
        Args:
            interactions_df: user_id, product_id, interaction_score
            products_df: id, name, description, category_id, price, etc.
        """
        logger.info("Starting hybrid model training...")
        
        if len(interactions_df) < self.min_interactions:
            logger.warning(f"Not enough interactions: {len(interactions_df)}")
            return False
        
        # 1. Collaborative Filtering
        self._train_collaborative_filtering(interactions_df)
        
        # 2. Content-based Filtering
        self._train_content_based(products_df)
        
        # 3. Update metadata
        self.model_version = datetime.now().strftime("%Y%m%d_%H%M%S")
        self.last_trained = datetime.now().isoformat()
        self.is_trained = True
        
        logger.info(f"Hybrid model trained successfully. Version: {self.model_version}")
        return True
    
    def _train_collaborative_filtering(self, interactions_df: pd.DataFrame):
        """Train CF with both cosine similarity and SVD"""
        logger.info("Training Collaborative Filtering...")
        
        # Create user-item matrix
        self.user_item_matrix = interactions_df.pivot_table(
            index='user_id',
            columns='product_id',
            values='interaction_score',
            fill_value=0
        )
        
        self.user_ids = self.user_item_matrix.index.tolist()
        self.product_ids = self.user_item_matrix.columns.tolist()
        
        # Cosine similarity
        user_matrix = self.user_item_matrix.values
        item_matrix = self.user_item_matrix.T.values
        
        self.user_similarity = cosine_similarity(user_matrix)
        self.item_similarity = cosine_similarity(item_matrix)
        
        # SVD for dimensionality reduction
        n_components = min(self.svd_components, min(user_matrix.shape) - 1)
        if n_components > 0:
            self.svd_model = TruncatedSVD(n_components=n_components, random_state=42)
            self.user_factors = self.svd_model.fit_transform(user_matrix)
            self.item_factors = self.svd_model.transform(item_matrix.T)
            
            logger.info(f"SVD trained with {n_components} components, "
                       f"explained variance: {self.svd_model.explained_variance_ratio_.sum():.3f}")
        
        logger.info(f"CF trained: {len(self.user_ids)} users, {len(self.product_ids)} products")
    
    def _train_content_based(self, products_df: pd.DataFrame):
        """Train content-based filtering using TF-IDF on product features"""
        logger.info("Training Content-based Filtering...")
        
        self.product_features_df = products_df.copy()
        
        # Combine text features
        products_df['combined_features'] = (
            products_df['name'].fillna('') + ' ' +
            products_df.get('description', '').fillna('') + ' ' +
            products_df.get('category_name', '').fillna('') + ' ' +
            products_df.get('tags', '').fillna('')
        )
        
        # TF-IDF vectorization
        self.tfidf_vectorizer = TfidfVectorizer(
            max_features=500,
            stop_words='english',
            ngram_range=(1, 2)
        )
        
        self.content_matrix = self.tfidf_vectorizer.fit_transform(
            products_df['combined_features']
        )
        
        logger.info(f"Content-based trained: {self.content_matrix.shape[0]} products, "
                   f"{self.content_matrix.shape[1]} features")
    
    def recommend_hybrid(
        self,
        user_id: int,
        n_recommendations: int = 10,
        diversity: float = 0.7,
        exclude_interacted: bool = True
    ) -> List[Tuple[int, float]]:
        """
        Generate hybrid recommendations
        
        Args:
            user_id: Target user
            n_recommendations: Number of recommendations
            diversity: MMR diversity parameter (0=similarity, 1=diversity)
            exclude_interacted: Exclude products user already interacted with
            
        Returns:
            List of (product_id, score) tuples
        """
        if not self.is_trained:
            logger.warning("Model not trained")
            return []
        
        # Get scores from each component
        cf_scores = self._get_cf_scores(user_id)
        content_scores = self._get_content_scores(user_id)
        popularity_scores = self._get_popularity_scores()
        
        # Combine scores
        hybrid_scores = {}
        all_products = set(cf_scores.keys()) | set(content_scores.keys()) | set(popularity_scores.keys())
        
        for product_id in all_products:
            score = (
                self.cf_weight * cf_scores.get(product_id, 0) +
                self.content_weight * content_scores.get(product_id, 0) +
                self.popularity_weight * popularity_scores.get(product_id, 0)
            )
            hybrid_scores[product_id] = score
        
        # Exclude already interacted products
        if exclude_interacted and user_id in self.user_ids:
            user_idx = self.user_ids.index(user_id)
            interacted = set(
                self.product_ids[i] 
                for i in range(len(self.product_ids))
                if self.user_item_matrix.iloc[user_idx, i] > 0
            )
            hybrid_scores = {k: v for k, v in hybrid_scores.items() if k not in interacted}
        
        # Sort by score
        sorted_products = sorted(hybrid_scores.items(), key=lambda x: x[1], reverse=True)
        
        # Apply MMR for diversity
        if diversity > 0 and len(sorted_products) > n_recommendations:
            sorted_products = self._apply_mmr(
                sorted_products,
                n_recommendations,
                diversity
            )
        else:
            sorted_products = sorted_products[:n_recommendations]
        
        return sorted_products
    
    def _get_cf_scores(self, user_id: int) -> Dict[int, float]:
        """Get collaborative filtering scores (cosine + SVD)"""
        scores = {}
        
        if user_id not in self.user_ids:
            return scores
        
        user_idx = self.user_ids.index(user_id)
        
        # User-based CF with cosine similarity
        # Ensure we don't go out of bounds
        max_similar_users = min(10, len(self.user_similarity[user_idx]) - 1)
        if max_similar_users <= 0:
            return scores
        
        similar_users_idx = np.argsort(self.user_similarity[user_idx])[::-1][1:max_similar_users+1]
        
        for product_idx, product_id in enumerate(self.product_ids):
            if self.user_item_matrix.iloc[user_idx, product_idx] == 0:
                # Weighted average of similar users' ratings
                similar_ratings = []
                similarities = []
                
                for sim_user_idx in similar_users_idx:
                    rating = self.user_item_matrix.iloc[sim_user_idx, product_idx]
                    if rating > 0:
                        similar_ratings.append(rating)
                        similarities.append(self.user_similarity[user_idx, sim_user_idx])
                
                if similar_ratings:
                    score = np.average(similar_ratings, weights=similarities)
                    scores[product_id] = score
        
        # Add SVD-based predictions
        if self.svd_model is not None:
            user_vector = self.user_factors[user_idx]
            predicted_ratings = np.dot(user_vector, self.item_factors.T)
            
            for product_idx, product_id in enumerate(self.product_ids):
                if product_id in scores:
                    # Average cosine and SVD scores
                    scores[product_id] = (scores[product_id] + predicted_ratings[product_idx]) / 2
                else:
                    scores[product_id] = predicted_ratings[product_idx]
        
        # Normalize scores to 0-1
        if scores:
            max_score = max(scores.values())
            if max_score > 0:
                scores = {k: v / max_score for k, v in scores.items()}
        
        return scores
    
    def _get_content_scores(self, user_id: int) -> Dict[int, float]:
        """Get content-based scores based on user's interaction history"""
        scores = {}
        
        if user_id not in self.user_ids or self.content_matrix is None:
            return scores
        
        user_idx = self.user_ids.index(user_id)
        
        # Get products user has interacted with
        interacted_products = []
        for product_idx, product_id in enumerate(self.product_ids):
            if self.user_item_matrix.iloc[user_idx, product_idx] > 0:
                # Find product in content matrix
                prod_df_idx = self.product_features_df[
                    self.product_features_df['id'] == product_id
                ].index
                if len(prod_df_idx) > 0:
                    interacted_products.append(prod_df_idx[0])
        
        if not interacted_products:
            return scores
        
        # Compute average content vector of interacted products
        user_profile = self.content_matrix[interacted_products].mean(axis=0)
        
        # Compute similarity with all products
        similarities = cosine_similarity(user_profile, self.content_matrix)[0]
        
        # Map back to product IDs
        for idx, product_row in self.product_features_df.iterrows():
            product_id = product_row['id']
            if idx < len(similarities):
                scores[product_id] = similarities[idx]
        
        # Normalize
        if scores:
            max_score = max(scores.values())
            if max_score > 0:
                scores = {k: v / max_score for k, v in scores.items()}
        
        return scores
    
    def _get_popularity_scores(self) -> Dict[int, float]:
        """Get popularity scores from product features"""
        scores = {}
        
        if self.product_features_df is None:
            return scores
        
        # Compute popularity score
        self.product_features_df['popularity'] = (
            self.product_features_df.get('purchase_count', 0).fillna(0) * 5 +
            self.product_features_df.get('rating', 0).fillna(0) * 10 +
            self.product_features_df.get('review_count', 0).fillna(0)
        )
        
        max_pop = self.product_features_df['popularity'].max()
        if max_pop > 0:
            for _, row in self.product_features_df.iterrows():
                scores[row['id']] = row['popularity'] / max_pop
        
        return scores
    
    def _apply_mmr(
        self,
        candidates: List[Tuple[int, float]],
        n: int,
        diversity: float
    ) -> List[Tuple[int, float]]:
        """
        Apply Maximal Marginal Relevance for diversity
        
        Args:
            candidates: List of (product_id, score)
            n: Number of items to select
            diversity: Lambda parameter (0=relevance, 1=diversity)
        """
        if self.content_matrix is None:
            return candidates[:n]
        
        selected = []
        candidate_ids = [p[0] for p in candidates]
        candidate_scores = {p[0]: p[1] for p in candidates}
        
        # Get content vectors for candidates
        candidate_vectors = []
        valid_candidates = []
        
        for product_id in candidate_ids:
            prod_idx = self.product_features_df[
                self.product_features_df['id'] == product_id
            ].index
            if len(prod_idx) > 0:
                candidate_vectors.append(self.content_matrix[prod_idx[0]].toarray()[0])
                valid_candidates.append(product_id)
        
        if not valid_candidates:
            return candidates[:n]
        
        candidate_vectors = np.array(candidate_vectors)
        
        # Select first item (highest score)
        first_id = valid_candidates[0]
        selected.append((first_id, candidate_scores[first_id]))
        remaining = set(valid_candidates) - {first_id}
        
        # Iteratively select items with MMR
        while len(selected) < n and remaining:
            mmr_scores = {}
            
            selected_vectors = np.array([
                candidate_vectors[valid_candidates.index(pid)]
                for pid, _ in selected
            ])
            
            for product_id in remaining:
                idx = valid_candidates.index(product_id)
                product_vector = candidate_vectors[idx].reshape(1, -1)
                
                # Relevance score
                relevance = candidate_scores[product_id]
                
                # Similarity to selected items
                similarities = cosine_similarity(product_vector, selected_vectors)[0]
                max_similarity = similarities.max() if len(similarities) > 0 else 0
                
                # MMR score
                mmr = diversity * relevance - (1 - diversity) * max_similarity
                mmr_scores[product_id] = mmr
            
            # Select item with highest MMR
            best_id = max(mmr_scores.items(), key=lambda x: x[1])[0]
            selected.append((best_id, candidate_scores[best_id]))
            remaining.remove(best_id)
        
        return selected
    
    def recommend_cold_start_user(
        self,
        category_id: Optional[int] = None,
        n_recommendations: int = 10
    ) -> List[Tuple[int, float]]:
        """
        Recommend for new users (cold start)
        Returns trending products in category or overall
        """
        popularity_scores = self._get_popularity_scores()
        
        if category_id and self.product_features_df is not None:
            # Filter by category
            category_products = self.product_features_df[
                self.product_features_df.get('category_id') == category_id
            ]['id'].tolist()
            
            popularity_scores = {
                k: v for k, v in popularity_scores.items()
                if k in category_products
            }
        
        sorted_products = sorted(
            popularity_scores.items(),
            key=lambda x: x[1],
            reverse=True
        )[:n_recommendations]
        
        return sorted_products
    
    def recommend_similar_products(
        self,
        product_id: int,
        n_recommendations: int = 6
    ) -> List[Tuple[int, float]]:
        """
        Recommend similar products using content-based similarity
        """
        if self.content_matrix is None or self.product_features_df is None:
            return []
        
        # Find product index
        prod_idx = self.product_features_df[
            self.product_features_df['id'] == product_id
        ].index
        
        if len(prod_idx) == 0:
            return []
        
        prod_idx = prod_idx[0]
        
        # Compute similarities
        product_vector = self.content_matrix[prod_idx]
        similarities = cosine_similarity(product_vector, self.content_matrix)[0]
        
        # Get top similar products (exclude self)
        similar_indices = np.argsort(similarities)[::-1][1:n_recommendations+1]
        
        results = []
        for idx in similar_indices:
            if idx < len(self.product_features_df):
                sim_product_id = self.product_features_df.iloc[idx]['id']
                results.append((sim_product_id, float(similarities[idx])))
        
        return results
    
    def evaluate(
        self,
        test_interactions: pd.DataFrame,
        k: int = 10
    ) -> Dict[str, float]:
        """
        Evaluate model performance
        
        Returns:
            Dict with precision@k, recall@k, ndcg@k
        """
        if not self.is_trained:
            return {}
        
        precisions = []
        recalls = []
        ndcgs = []
        
        # Group by user
        for user_id, group in test_interactions.groupby('user_id'):
            if user_id not in self.user_ids:
                continue
            
            # Get actual products user interacted with
            actual = set(group['product_id'].tolist())
            
            # Get recommendations
            recommendations = self.recommend_hybrid(user_id, k, diversity=0.5)
            predicted = set([p[0] for p in recommendations])
            
            # Precision@K
            if len(predicted) > 0:
                precision = len(actual & predicted) / len(predicted)
                precisions.append(precision)
            
            # Recall@K
            if len(actual) > 0:
                recall = len(actual & predicted) / len(actual)
                recalls.append(recall)
            
            # NDCG@K
            if len(recommendations) > 0:
                # Create relevance scores
                true_relevance = [1 if p[0] in actual else 0 for p in recommendations]
                predicted_scores = [p[1] for p in recommendations]
                
                if sum(true_relevance) > 0:
                    ndcg = ndcg_score([true_relevance], [predicted_scores])
                    ndcgs.append(ndcg)
        
        return {
            'precision_at_k': np.mean(precisions) if precisions else 0.0,
            'recall_at_k': np.mean(recalls) if recalls else 0.0,
            'ndcg_at_k': np.mean(ndcgs) if ndcgs else 0.0,
            'n_users_evaluated': len(precisions)
        }
    
    def save_model(self):
        """Save model to disk"""
        model_path = self.model_dir / f"hybrid_model_{self.model_version}.joblib"
        
        model_data = {
            'user_item_matrix': self.user_item_matrix,
            'user_similarity': self.user_similarity,
            'item_similarity': self.item_similarity,
            'svd_model': self.svd_model,
            'user_factors': self.user_factors,
            'item_factors': self.item_factors,
            'tfidf_vectorizer': self.tfidf_vectorizer,
            'content_matrix': self.content_matrix,
            'product_features_df': self.product_features_df,
            'user_ids': self.user_ids,
            'product_ids': self.product_ids,
            'model_version': self.model_version,
            'last_trained': self.last_trained,
            'hyperparameters': {
                'cf_weight': self.cf_weight,
                'content_weight': self.content_weight,
                'popularity_weight': self.popularity_weight,
                'svd_components': self.svd_components
            }
        }
        
        joblib.dump(model_data, model_path)
        logger.info(f"Model saved to {model_path}")
        
        # Save as latest
        latest_path = self.model_dir / "hybrid_model_latest.joblib"
        joblib.dump(model_data, latest_path)
        logger.info(f"Model saved as latest: {latest_path}")
    
    def load_model(self, version: str = "latest"):
        """Load model from disk"""
        if version == "latest":
            model_path = self.model_dir / "hybrid_model_latest.joblib"
        else:
            model_path = self.model_dir / f"hybrid_model_{version}.joblib"
        
        if not model_path.exists():
            logger.warning(f"Model file not found: {model_path}")
            return False
        
        try:
            model_data = joblib.load(model_path)
            
            self.user_item_matrix = model_data['user_item_matrix']
            self.user_similarity = model_data['user_similarity']
            self.item_similarity = model_data['item_similarity']
            self.svd_model = model_data['svd_model']
            self.user_factors = model_data['user_factors']
            self.item_factors = model_data['item_factors']
            self.tfidf_vectorizer = model_data['tfidf_vectorizer']
            self.content_matrix = model_data['content_matrix']
            self.product_features_df = model_data['product_features_df']
            self.user_ids = model_data['user_ids']
            self.product_ids = model_data['product_ids']
            self.model_version = model_data['model_version']
            self.last_trained = model_data['last_trained']
            
            if 'hyperparameters' in model_data:
                hyper = model_data['hyperparameters']
                self.cf_weight = hyper.get('cf_weight', 0.7)
                self.content_weight = hyper.get('content_weight', 0.2)
                self.popularity_weight = hyper.get('popularity_weight', 0.1)
                self.svd_components = hyper.get('svd_components', 50)
            
            self.is_trained = True
            logger.info(f"Model loaded from {model_path}, version: {self.model_version}")
            return True
            
        except Exception as e:
            logger.error(f"Error loading model: {e}")
            return False
    
    def get_model_info(self) -> Dict:
        """Get model metadata and statistics"""
        if not self.is_trained:
            return {
                'status': 'not_trained',
                'is_trained': False
            }
        
        sparsity = 0
        if self.user_item_matrix is not None:
            total_cells = self.user_item_matrix.size
            non_zero = np.count_nonzero(self.user_item_matrix.values)
            sparsity = 1 - (non_zero / total_cells) if total_cells > 0 else 0
        
        coverage = 0
        if len(self.product_ids) > 0 and self.product_features_df is not None:
            coverage = len(self.product_ids) / len(self.product_features_df)
        
        return {
            'status': 'trained',
            'is_trained': True,
            'model_version': self.model_version,
            'last_trained': self.last_trained,
            'n_users': len(self.user_ids),
            'n_products': len(self.product_ids),
            'total_interactions': int(np.sum(self.user_item_matrix.values)) if self.user_item_matrix is not None else 0,
            'sparsity': float(sparsity),
            'coverage': float(coverage),
            'hyperparameters': {
                'cf_weight': self.cf_weight,
                'content_weight': self.content_weight,
                'popularity_weight': self.popularity_weight,
                'svd_components': self.svd_components
            },
            'components': {
                'collaborative_filtering': self.user_similarity is not None,
                'svd': self.svd_model is not None,
                'content_based': self.content_matrix is not None
            }
        }
