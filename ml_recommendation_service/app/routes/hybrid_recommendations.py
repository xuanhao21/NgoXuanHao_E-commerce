"""
Hybrid Recommendation API Routes
"""
from fastapi import APIRouter, HTTPException, Query
from pydantic import BaseModel, Field
from typing import List, Optional
import logging

from app.services.hybrid_recommendation_service import HybridRecommendationService

logger = logging.getLogger(__name__)
router = APIRouter()

# Initialize service
recommendation_service = HybridRecommendationService()


# Pydantic models
class TrainRequest(BaseModel):
    force: bool = Field(False, description="Force retraining even if data hasn't changed")


class IncrementalTrainRequest(BaseModel):
    user_ids: Optional[List[int]] = Field(None, description="User IDs to update incrementally")


class ProductEmbedRequest(BaseModel):
    product_ids: Optional[List[int]] = Field(None, description="Product IDs to update embeddings for")


class EvaluateRequest(BaseModel):
    test_size: float = Field(0.2, ge=0.1, le=0.5, description="Test set proportion")
    k: int = Field(10, ge=1, le=50, description="Number of recommendations for metrics")


# Endpoints
@router.post("/train")
async def train_model(request: TrainRequest = TrainRequest()):
    """
    Train the hybrid recommendation model
    
    - **force**: Force retraining even if data hasn't changed
    """
    try:
        result = recommendation_service.train_model(force=request.force)
        
        if result['success']:
            return {
                "success": True,
                "message": result['message'],
                "stats": result['stats']
            }
        else:
            raise HTTPException(status_code=500, detail=result['message'])
            
    except Exception as e:
        logger.error(f"Training error: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/train/incremental")
async def train_incremental(request: IncrementalTrainRequest = IncrementalTrainRequest()):
    """
    Incremental training - update only changed users
    
    - **user_ids**: Optional list of user IDs to update. If not provided, auto-detect new users.
    """
    try:
        result = recommendation_service.train_incremental(user_ids=request.user_ids)
        
        if result['success']:
            return {
                "success": True,
                "message": result['message'],
                "stats": result['stats']
            }
        else:
            raise HTTPException(status_code=500, detail=result['message'])
            
    except Exception as e:
        logger.error(f"Incremental training error: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/products/embed")
async def update_product_embeddings(request: ProductEmbedRequest = ProductEmbedRequest()):
    """
    Update TF-IDF embeddings for new/changed products
    
    - **product_ids**: Optional list of product IDs. If not provided, update all products.
    """
    try:
        result = recommendation_service.update_product_embeddings(product_ids=request.product_ids)
        
        if result['success']:
            return {
                "success": True,
                "message": result['message'],
                "n_products": result.get('n_products', 0)
            }
        else:
            raise HTTPException(status_code=500, detail=result['message'])
            
    except Exception as e:
        logger.error(f"Embedding update error: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/recommend/hybrid/{user_id}")
async def get_hybrid_recommendations(
    user_id: int,
    limit: int = Query(10, ge=1, le=50, description="Number of recommendations"),
    diversity: float = Query(0.7, ge=0.0, le=1.0, description="MMR diversity parameter (0=similarity, 1=diversity)")
):
    """
    Get hybrid recommendations for a user
    
    Combines:
    - 70% Collaborative Filtering (Cosine + SVD)
    - 20% Content-based (TF-IDF)
    - 10% Popularity
    
    With MMR diversity to avoid too similar items.
    
    - **user_id**: Target user ID
    - **limit**: Number of recommendations (1-50)
    - **diversity**: Diversity parameter (0-1). Higher = more diverse results.
    """
    try:
        recommendations = recommendation_service.get_hybrid_recommendations(
            user_id=user_id,
            limit=limit,
            diversity=diversity
        )
        
        return recommendations
        
    except Exception as e:
        logger.error(f"Recommendation error for user {user_id}: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/recommend/user/{user_id}")
async def get_user_recommendations(
    user_id: int,
    limit: int = Query(10, ge=1, le=50)
):
    """
    Get recommendations for a user (backward compatible endpoint)
    Uses hybrid recommendations with default diversity=0.7
    """
    return await get_hybrid_recommendations(user_id, limit, diversity=0.7)


@router.get("/recommend/similar/{product_id}")
async def get_similar_products(
    product_id: int,
    limit: int = Query(6, ge=1, le=20)
):
    """
    Get similar products using content-based filtering
    
    Uses TF-IDF similarity on product name, description, category, and tags.
    
    - **product_id**: Source product ID
    - **limit**: Number of similar products (1-20)
    """
    try:
        recommendations = recommendation_service.get_similar_products(
            product_id=product_id,
            limit=limit
        )
        
        return recommendations
        
    except Exception as e:
        logger.error(f"Similar products error for {product_id}: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/recommend/category/{category_id}")
async def get_category_recommendations(
    category_id: int,
    limit: int = Query(10, ge=1, le=50)
):
    """
    Get top products in a category (for cold-start users)
    
    Returns trending products in the specified category based on popularity score.
    
    - **category_id**: Category ID
    - **limit**: Number of recommendations (1-50)
    """
    try:
        recommendations = recommendation_service.get_category_recommendations(
            category_id=category_id,
            limit=limit
        )
        
        return recommendations
        
    except Exception as e:
        logger.error(f"Category recommendations error for {category_id}: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/recommend/cold-start")
async def get_cold_start_recommendations(
    category_id: Optional[int] = Query(None, description="Optional category filter"),
    limit: int = Query(10, ge=1, le=50)
):
    """
    Get recommendations for new users (cold start)
    
    Returns trending products overall or in a specific category.
    
    - **category_id**: Optional category to filter by
    - **limit**: Number of recommendations (1-50)
    """
    try:
        recommendations = recommendation_service.get_cold_start_recommendations(
            category_id=category_id,
            limit=limit
        )
        
        return recommendations
        
    except Exception as e:
        logger.error(f"Cold start recommendations error: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/popular")
async def get_popular_products(
    limit: int = Query(10, ge=1, le=50)
):
    """
    Get popular/trending products (backward compatible)
    
    Same as cold-start recommendations without category filter.
    """
    return await get_cold_start_recommendations(category_id=None, limit=limit)


@router.post("/evaluate")
async def evaluate_model(request: EvaluateRequest = EvaluateRequest()):
    """
    Evaluate model performance using train/test split
    
    Computes:
    - Precision@K
    - Recall@K
    - NDCG@K
    
    - **test_size**: Proportion of users for testing (0.1-0.5)
    - **k**: Number of recommendations for metrics (1-50)
    """
    try:
        result = recommendation_service.evaluate_model(
            test_size=request.test_size,
            k=request.k
        )
        
        if result['success']:
            return {
                "success": True,
                "message": result['message'],
                "metrics": result['metrics'],
                "test_users": result.get('test_users', 0),
                "test_interactions": result.get('test_interactions', 0)
            }
        else:
            raise HTTPException(status_code=500, detail=result['message'])
            
    except Exception as e:
        logger.error(f"Evaluation error: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/stats")
async def get_model_stats():
    """
    Get model statistics and metadata
    
    Returns:
    - Model version
    - Last trained timestamp
    - Number of users and products
    - Sparsity and coverage metrics
    - Hyperparameters
    - Component status
    """
    try:
        stats = recommendation_service.get_model_info()
        return stats
        
    except Exception as e:
        logger.error(f"Stats error: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/health")
async def health_check():
    """
    Health check endpoint with model status
    
    Returns:
    - Service status
    - Model version
    - Last trained timestamp
    - Key metrics (sparsity, coverage)
    """
    try:
        info = recommendation_service.get_model_info()
        
        return {
            "status": "healthy",
            "service": "Hybrid Recommendation System",
            "model_trained": info.get('is_trained', False),
            "model_version": info.get('model_version'),
            "last_trained": info.get('last_trained'),
            "sparsity": info.get('sparsity'),
            "coverage": info.get('coverage'),
            "components": info.get('components', {})
        }
        
    except Exception as e:
        logger.error(f"Health check error: {e}", exc_info=True)
        return {
            "status": "unhealthy",
            "error": str(e)
        }
