"""
Python AI Fraud Prediction REST Microservice (ASGI / Starlette + Uvicorn).
Provides /health, /metrics, and /predict endpoints consumed by the Java Spring Boot backend.
"""
import json
import os
from pathlib import Path
import joblib
import pandas as pd
import uvicorn
from starlette.applications import Starlette
from starlette.middleware.cors import CORSMiddleware
from starlette.requests import Request
from starlette.responses import JSONResponse
from starlette.routing import Route

from train_model import FEATURE_COLUMNS, train_and_save_model

BASE_DIR = Path(__file__).resolve().parent.parent
MODEL_PATH = BASE_DIR / "models" / "fraud_model.joblib"
METRICS_PATH = BASE_DIR / "models" / "model_metrics.json"

_model = None
_metrics = {}


def load_artifacts():
    global _model, _metrics
    if not MODEL_PATH.exists() or not METRICS_PATH.exists():
        train_and_save_model(BASE_DIR)
    _model = joblib.load(MODEL_PATH)
    _metrics = json.loads(METRICS_PATH.read_text(encoding="utf-8"))


async def health(request: Request) -> JSONResponse:
    if _model is None:
        load_artifacts()
    return JSONResponse({
        "status": "UP",
        "service": "python-ai-fraud-service",
        "model_loaded": _model is not None,
        "model_version": _metrics.get("model_version", "rf-balanced-v1"),
    })


async def metrics(request: Request) -> JSONResponse:
    if not _metrics:
        load_artifacts()
    return JSONResponse(_metrics)


async def predict(request: Request) -> JSONResponse:
    if _model is None:
        load_artifacts()

    try:
        payload = await request.json()
    except Exception:
        return JSONResponse({"error": "Invalid JSON payload"}, status_code=400)

    try:
        row = {
            "amount": float(payload.get("amount", 0.0)),
            "transaction_hour": int(payload.get("transaction_hour", 12)),
            "is_international": int(bool(payload.get("is_international", 0))),
            "failed_attempts_24h": int(payload.get("failed_attempts_24h", 0)),
            "distance_from_home_km": float(payload.get("distance_from_home_km", 0.0)),
            "location": str(payload.get("location", "Bengaluru, IN")),
            "merchant_category": str(payload.get("merchant_category", "RETAIL")),
            "device_type": str(payload.get("device_type", "MOBILE_APP")),
        }
    except (TypeError, ValueError) as exc:
        return JSONResponse({"error": f"Invalid feature value: {exc}"}, status_code=400)

    if row["amount"] <= 0:
        return JSONResponse({"error": "Transaction amount must be positive"}, status_code=400)

    df = pd.DataFrame([row], columns=FEATURE_COLUMNS)
    prob = float(_model.predict_proba(df)[0][1])
    risk_score = int(round(prob * 100))
    prediction = "SUSPICIOUS" if prob >= 0.50 else "LEGITIMATE"
    risk_level = "HIGH" if risk_score >= 75 else ("MEDIUM" if risk_score >= 45 else "LOW")

    return JSONResponse({
        "prediction": prediction,
        "fraud_probability": round(prob, 4),
        "risk_score": risk_score,
        "risk_level": risk_level,
        "model_version": _metrics.get("model_version", "rf-balanced-v1"),
        "disclaimer": "ML prediction is a probabilistic risk indicator and does not guarantee fraud detection.",
    })


load_artifacts()

app = Starlette(
    debug=False,
    routes=[
        Route("/health", health, methods=["GET"]),
        Route("/metrics", metrics, methods=["GET"]),
        Route("/predict", predict, methods=["POST"]),
    ],
)
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)


if __name__ == "__main__":
    port = int(os.environ.get("AI_PORT", "5000"))
    uvicorn.run(app, host="0.0.0.0", port=port)
