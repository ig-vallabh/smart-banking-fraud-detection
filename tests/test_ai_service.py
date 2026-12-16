"""
Automated unit tests for the Python AI Fraud Detection service.
Run from project root:
    python -m unittest tests/test_ai_service.py -v
"""
import asyncio
import json
import sys
import tempfile
import unittest
from pathlib import Path

AI_SRC = Path(__file__).resolve().parent.parent / "ai-service" / "src"
sys.path.insert(0, str(AI_SRC))

from generate_dataset import generate_synthetic_dataset  # noqa: E402
from train_model import clean_dataset, train_and_save_model  # noqa: E402


class TestAiFraudService(unittest.TestCase):

    def test_dataset_cleaning_removes_invalid_and_duplicates(self):
        raw = generate_synthetic_dataset(n_samples=300, seed=7)
        cleaned = clean_dataset(raw)
        self.assertTrue((cleaned["amount"] > 0).all())
        self.assertEqual(cleaned["transaction_id"].nunique(), len(cleaned))

    def test_train_model_produces_metrics_and_joblib(self):
        with tempfile.TemporaryDirectory() as tmp:
            base = Path(tmp)
            metrics = train_and_save_model(base)
            self.assertTrue((base / "models" / "fraud_model.joblib").exists())
            self.assertTrue((base / "models" / "model_metrics.json").exists())
            self.assertGreater(metrics["f1_score"], 0.70)
            self.assertEqual(len(metrics["confusion_matrix"]), 2)

    def test_prediction_endpoint_logic(self):
        import app as ai_app

        async def invoke_predict(payload: dict):
            body = json.dumps(payload).encode("utf-8")

            class MockRequest:
                async def json(self):
                    return json.loads(body.decode("utf-8"))

            response = await ai_app.predict(MockRequest())
            return response.status_code, json.loads(response.body.decode("utf-8"))

        status_low, low_res = asyncio.run(invoke_predict({
            "amount": 1200.0,
            "transaction_hour": 13,
            "is_international": 0,
            "location": "Bengaluru, IN",
            "merchant_category": "GROCERY",
            "device_type": "MOBILE_APP",
            "failed_attempts_24h": 0,
            "distance_from_home_km": 3.0,
        }))
        self.assertEqual(status_low, 200)
        self.assertEqual(low_res["prediction"], "LEGITIMATE")

        status_high, high_res = asyncio.run(invoke_predict({
            "amount": 220000.0,
            "transaction_hour": 2,
            "is_international": 1,
            "location": "Moscow, RU",
            "merchant_category": "WIRE_TRANSFER",
            "device_type": "WEB_BROWSER",
            "failed_attempts_24h": 5,
            "distance_from_home_km": 5200.0,
        }))
        self.assertEqual(status_high, 200)
        self.assertEqual(high_res["prediction"], "SUSPICIOUS")
        self.assertGreaterEqual(high_res["risk_score"], 50)
        self.assertIn("does not guarantee", high_res["disclaimer"].lower())


if __name__ == "__main__":
    unittest.main()
