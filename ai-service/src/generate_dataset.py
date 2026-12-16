"""
Generates a synthetic imbalanced banking transaction dataset for academic fraud detection training.
Never uses real customer data or real banking records.
"""
from pathlib import Path
import numpy as np
import pandas as pd


def generate_synthetic_dataset(n_samples: int = 6000, seed: int = 42) -> pd.DataFrame:
    rng = np.random.default_rng(seed)

    # ~4.5% fraudulent transactions to mirror realistic class imbalance
    is_fraud = rng.choice([0, 1], size=n_samples, p=[0.955, 0.045])

    domestic_locations = ["Bengaluru, IN", "Mumbai, IN", "Hyderabad, IN", "Delhi, IN", "Chennai, IN"]
    foreign_locations = ["London, UK", "Singapore, SG", "Moscow, RU", "Lagos, NG", "Dubai, AE"]
    categories = ["GROCERY", "UTILITIES", "RETAIL", "ELECTRONICS", "TRAVEL", "WIRE_TRANSFER"]
    devices = ["MOBILE_APP", "WEB_BROWSER", "POS_TERMINAL", "ATM_CARD"]

    amounts = []
    hours = []
    internationals = []
    locations = []
    merchant_cats = []
    device_types = []
    failed_attempts = []
    distances = []

    for fraud_flag in is_fraud:
        if fraud_flag == 1:
            amounts.append(round(float(rng.uniform(35000, 280000)), 2))
            hours.append(int(rng.choice([0, 1, 2, 3, 4, 23, 14], p=[0.18, 0.2, 0.22, 0.16, 0.12, 0.08, 0.04])))
            intl = int(rng.choice([0, 1], p=[0.22, 0.78]))
            internationals.append(intl)
            locations.append(rng.choice(foreign_locations if intl else domestic_locations))
            merchant_cats.append(rng.choice(["WIRE_TRANSFER", "ELECTRONICS", "TRAVEL", "RETAIL"], p=[0.45, 0.3, 0.15, 0.1]))
            device_types.append(rng.choice(["WEB_BROWSER", "MOBILE_APP", "ATM_CARD"], p=[0.55, 0.25, 0.2]))
            failed_attempts.append(int(rng.choice([1, 2, 3, 4, 5], p=[0.1, 0.2, 0.3, 0.25, 0.15])))
            distances.append(round(float(rng.uniform(450, 6500)), 2))
        else:
            amounts.append(round(float(rng.lognormal(mean=7.4, sigma=0.9)), 2))
            hours.append(int(rng.integers(7, 23)))
            intl = int(rng.choice([0, 1], p=[0.94, 0.06]))
            internationals.append(intl)
            locations.append(rng.choice(foreign_locations[:2] if intl else domestic_locations))
            merchant_cats.append(rng.choice(categories, p=[0.3, 0.22, 0.22, 0.12, 0.1, 0.04]))
            device_types.append(rng.choice(devices, p=[0.42, 0.25, 0.23, 0.1]))
            failed_attempts.append(int(rng.choice([0, 1, 2], p=[0.86, 0.11, 0.03])))
            distances.append(round(float(rng.exponential(scale=18.0)), 2))

    df = pd.DataFrame({
        "transaction_id": [f"SYN-{i + 10000}" for i in range(n_samples)],
        "amount": amounts,
        "transaction_hour": hours,
        "is_international": internationals,
        "location": locations,
        "merchant_category": merchant_cats,
        "device_type": device_types,
        "failed_attempts_24h": failed_attempts,
        "distance_from_home_km": distances,
        "is_fraud": is_fraud,
    })

    # Inject small realistic imperfections so train_model.py demonstrates data cleaning
    missing_idx = rng.choice(n_samples, size=60, replace=False)
    df.loc[missing_idx[:30], "distance_from_home_km"] = np.nan
    df.loc[missing_idx[30:], "device_type"] = np.nan

    # Add a few invalid negative-amount rows and duplicate rows
    invalid_rows = df.iloc[:5].copy()
    invalid_rows["amount"] = -100.0
    duplicate_rows = df.iloc[10:15].copy()
    df = pd.concat([df, invalid_rows, duplicate_rows], ignore_index=True)

    return df


if __name__ == "__main__":
    base_dir = Path(__file__).resolve().parent.parent
    data_dir = base_dir / "data"
    data_dir.mkdir(parents=True, exist_ok=True)
    out_path = data_dir / "synthetic_transactions.csv"

    dataset = generate_synthetic_dataset()
    dataset.to_csv(out_path, index=False)
    print(f"Saved synthetic dataset ({len(dataset)} rows) to {out_path}")
    print("Class distribution:\n", dataset["is_fraud"].value_counts())
