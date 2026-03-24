from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from app.routes import hybrid_recommendations
import logging
import uvicorn

# Configure logging
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)

logger = logging.getLogger(__name__)

# Create FastAPI app
app = FastAPI(
    title="Hybrid ML Recommendation Service",
    description="Production-grade Hybrid Recommendation System (CF + Content-based + Popularity)",
    version="2.0.0"
)

# Configure CORS
app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:8080", "http://localhost:3000", "http://localhost:3001"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Include routers
app.include_router(hybrid_recommendations.router, prefix="/api/ml", tags=["recommendations"])


@app.on_event("startup")
async def startup_event():
    """
    Run on application startup
    """
    logger.info("ML Recommendation Service starting up...")
    logger.info("Service ready at http://localhost:5000")


@app.on_event("shutdown")
async def shutdown_event():
    """
    Run on application shutdown
    """
    logger.info("ML Recommendation Service shutting down...")


@app.get("/")
async def root():
    """
    Root endpoint
    """
    return {
        "service": "Hybrid ML Recommendation Service",
        "version": "2.0.0",
        "status": "running",
        "description": "70% CF (Cosine + SVD) + 20% Content-based + 10% Popularity",
        "endpoints": {
            "train": "POST /api/ml/train",
            "train_incremental": "POST /api/ml/train/incremental",
            "update_embeddings": "POST /api/ml/products/embed",
            "evaluate": "POST /api/ml/evaluate",
            "hybrid_recommendations": "GET /api/ml/recommend/hybrid/{user_id}?limit=10&diversity=0.7",
            "user_recommendations": "GET /api/ml/recommend/user/{user_id}",
            "similar_products": "GET /api/ml/recommend/similar/{product_id}",
            "category_recommendations": "GET /api/ml/recommend/category/{category_id}",
            "cold_start": "GET /api/ml/recommend/cold-start?category_id=1",
            "popular": "GET /api/ml/popular",
            "health": "GET /api/ml/health",
            "stats": "GET /api/ml/stats"
        }
    }


if __name__ == "__main__":
    uvicorn.run(
        "app.main:app",
        host="0.0.0.0",
        port=5000,
        reload=True,
        log_level="info"
    )
