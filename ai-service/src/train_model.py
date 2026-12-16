"""
Data cleaning, imbalance-aware training, evaluation, and serialization
for the Smart Banking AI Fraud Detection Model.
"""
import json
from pathlib import Path
import joblib
import numpy as np
import pandas as pd
from sklearn.compose import ColumnTransformer
from sklearn.ensemble import RandomForestClassifier
from sklearn.impute import SimpleImputer
from sklearn.metrics import (
    classification_report,
    confusion_matrix,
    f1_score,
    precision_score,
    recall_score,
    roc_auc_score,
)
from sklearn.model_selection import train_test_split
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import OneHotEncoder, StandardScaler

from generate_dataset import generate_synthetic_dataset

NUMERIC_FEATURES = [
    "amount",
    "transaction_hour",
    "is_international",
    "failed_attempts_24h",
    "distance_from_home_km",
]
CATEGORICAL_FEATURES = ["location", "merchant_category", "device_type"]
FEATURE_COLUMNS = NUMERIC_FEATURES + CATEGORICAL_FEATURES


def clean_dataset(df: pd.DataFrame) -> pd.DataFrame:
    """Removes duplicate IDs and invalid negative/zero amounts before modeling."""
    cleaned = df.drop_duplicates(subset=["transaction_id"]).copy()
    cleaned = cleaned[cleaned["amount"].notna() & (cleaned["amount"] > 0)]
    cleaned = cleaned[cleaned["transaction_hour"].between(0, 23)]
    return cleaned.reset_index(drop=True)


def train_and_save_model(base_dir: Path | None = None) -> dict:
    if base_dir is None:
        base_dir = Path(__file__).resolve().parent.parent

    data_path = base_dir / "data" / "synthetic_transactions.csv"
    models_dir = base_dir / "models"
    models_dir.mkdir(parents=True, exist_ok=True)

    if not data_path.exists():
        data_path.parent.mkdir(parents=True, exist_ok=True)
        generate_synthetic_dataset().to_csv(data_path, index=False)

    raw_df = pd.read_csv(data_path)
    df = clean_dataset(raw_df)

    X = df[FEATURE_COLUMNS]
    y = df["is_fraud"].astype(int)

    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.20, random_state=42, stratify=y
    )

    numeric_transformer = Pipeline(steps=[
        ("imputer", SimpleImputer(strategy="median")),
        ("scaler", StandardScaler()),
    ])

    categorical_transformer = Pipeline(steps=[
        ("imputer", SimpleImputer(strategy="most_frequent")),
        ("encoder", OneHotEncoder(handle_unknown="ignore")),
    ])

    preprocessor = ColumnTransformer(transformers=[
        ("num", numeric_transformer, NUMERIC_FEATURES),
        ("cat", categorical_transformer, CATEGORICAL_FEATURES),
    ])

    # Handle imbalanced classes using balanced class weights
    classifier = RandomForestClassifier(
        n_estimators=150,
        max_depth=12,
        min_samples_leaf=2,
        class_weight="balanced",
        random_state=42,
        n_jobs=-1,
    )

    pipeline = Pipeline(steps=[
        ("preprocessor", preprocessor),
        ("classifier", classifier),
    ])

    pipeline.fit(X_train, y_train)

    y_pred = pipeline.predict(X_test)
    y_prob = pipeline.predict_proba(X_test)[:, 1]

    cm = confusion_matrix(y_test, y_pred).tolist()
    metrics = {
        "model_version": "rf-balanced-v1",
        "total_cleaned_samples": int(len(df)),
        "train_samples": int(len(X_train)),
        "test_samples": int(len(X_test)),
        "fraud_rate_percent": round(float(y.mean() * 100), 2),
        "precision": round(float(precision_score(y_test, y_pred, zero_division=0)), 4),
        "recall": round(float(recall_score(y_test, y_pred, zero_division=0)), 4),
        "f1_score": round(float(f1_score(y_test, y_pred, zero_division=0)), 4),
        "roc_auc": round(float(roc_auc_score(y_test, y_prob)), 4),
        "confusion_matrix": cm,
        "disclaimer": "Model outputs probabilistic risk scores and does not guarantee fraud detection.",
    }

    model_file = models_dir / "fraud_model.joblib"
    metrics_file = models_dir / "model_metrics.json"
    joblib.dump(pipeline, model_file)
    metrics_file.write_text(json.dumps(metrics, indent=2), encoding="utf-8")

    print("=== AI Fraud Model Training Complete ===")
    print(f"Cleaned rows: {len(df)} (dropped {len(raw_df) - len(df)} invalid/duplicate rows)")
    print(classification_report(y_test, y_pred, digits=4))
    print("Confusion Matrix [[TN, FP], [FN, TP]]:", cm)
    print("Saved model:", model_file)
    print("Saved metrics:", metrics_file)
    return metrics


if __name__ == "__main__":
    train_and_save_model()
