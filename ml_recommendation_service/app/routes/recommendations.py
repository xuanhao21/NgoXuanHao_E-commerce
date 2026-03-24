from fastapi import APIRouter, HTTPException, Query
from typing import List, Dict
from app.services.recommendation_service import RecommendationService
from app.services.data_processor import DataProcessor
import logging

logger = logging.getLogger(__name__)

router = APIRouter(prefix="/api/ml", tags=["recommendations"])

# Global recommendation service instance
recommendation_service = RecommendationService()


@router.post("/train")
async def train_model():
    """
    Train or retrain the recommendation model
    """
    try:
        success = recommendation_service.train_model()
        
        if success:
            return {
                "success": True,
                "message": "Model trained successfully",
                "stats": recommendation_service.get_model_info()
            }
        else:
            raise HTTPException(status_code=500, detail="Model training failed")
            
    except Exception as e:
        logger.error(f"Training error: {e}")
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/recommend/user/{user_id}")
async def get_user_recommendations(
    user_id: int,
    limit: int = Query(10, ge=1, le=50)
) -> List[int]:
    """
    Get product recommendations for a specific user
    """
    try:
        recommendations = recommendation_service.get_recommendations_for_user(user_id, limit)
        return recommendations
        
    except Exception as e:
        logger.error(f"Recommendation error for user {user_id}: {e}")
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/recommend/product/{product_id}")
async def get_similar_products(
    product_id: int,
    limit: int = Query(6, ge=1, le=20)
) -> List[Dict]:
    """
    Get similar products based on collaborative filtering
    """
    try:
        similar = recommendation_service.get_similar_products(product_id, limit)
        return similar
        
    except Exception as e:
        logger.error(f"Similar products error for {product_id}: {e}")
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/health")
async def health_check():
    """
    Health check endpoint
    """
    return {
        "status": "healthy",
        "service": "ml-recommendation",
        "model_info": recommendation_service.get_model_info()
    }


@router.get("/stats")
async def get_stats():
    """
    Get model statistics
    """
    return recommendation_service.get_model_info()


@router.get("/popular")
async def get_popular_products(
    limit: int = Query(10, ge=1, le=50)
) -> List[int]:
    """
    Get popular product IDs based on purchase_count, rating, review_count from DB.
    Works without model training.
    """
    try:
        data_processor = DataProcessor()
        products_df = data_processor.load_products()

        if products_df.empty:
            return []

        products_df = products_df.copy()
        products_df["popularity_score"] = (
            products_df["purchase_count"].fillna(0) * 5
            + products_df["rating"].fillna(0) * 10
            + products_df["review_count"].fillna(0)
        )

        top_products = (
            products_df.sort_values("popularity_score", ascending=False)
            .head(limit)["id"]
            .tolist()
        )
        return [int(pid) for pid in top_products]

    except Exception as e:
        logger.error(f"Error getting popular products: {e}")
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/trending")
async def get_trending_products(
    limit: int = Query(10, ge=1, le=50)
) -> List[int]:
    """
    Get trending product IDs (alias for popular products).
    Based on purchase_count, rating, review_count from DB.
    """
    try:
        data_processor = DataProcessor()
        products_df = data_processor.load_products()

        if products_df.empty:
            return []

        products_df = products_df.copy()
        # Enhanced trending score with recency and engagement
        products_df["trending_score"] = (
            products_df["purchase_count"].fillna(0) * 10  # Purchase count most important
            + products_df["rating"].fillna(0) * 15        # Rating
            + products_df["review_count"].fillna(0) * 2   # Reviews
            + products_df["is_featured"].fillna(0) * 30   # Featured bonus
            + products_df["is_on_sale"].fillna(0) * 15    # Sale bonus
        )

        top_products = (
            products_df.sort_values("trending_score", ascending=False)
            .head(limit)["id"]
            .tolist()
        )
        return [int(pid) for pid in top_products]

    except Exception as e:
        logger.error(f"Error getting trending products: {e}")
        raise HTTPException(status_code=500, detail=str(e))
