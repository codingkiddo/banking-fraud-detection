from fastapi import FastAPI
from pydantic import BaseModel
from typing import Dict, Any, List
import math
from prometheus_client import Counter, Histogram, generate_latest
from fastapi.responses import PlainTextResponse

app = FastAPI()
REQS = Counter("scoring_requests_total", "Total scoring requests")
LAT = Histogram("scoring_latency_seconds", "Latency")

class EnrichedTxn(BaseModel):
    event_id: str
    account_id: str
    features: Dict[str, Any]

def sigmoid(x): return 1/(1+math.exp(-x))

@app.post("/score")
def score(txn: EnrichedTxn):
    REQS.inc()
    with LAT.time():
        f = txn.features or {{}}
        amt_z = float(f.get("amt_z", 0.0))
        mcc_risk = float(f.get("mcc_risk", 0.0))
        ip_dist = float(f.get("ip_dist_km", 0.0))
        dev_vel = float(f.get("device_velocity_1h", 0.0))
        acc_vel = float(f.get("acct_velocity_24h", 0.0))
        # simple linear scoring
        z = -1.0 + 0.8*amt_z + 1.2*mcc_risk + 0.002*ip_dist + 0.1*dev_vel + 0.05*acc_vel
        s = sigmoid(z)
        reasons: List[str] = []
        if amt_z > 3: reasons.append("HIGH_AMOUNT_Z")
        if mcc_risk > 0.8: reasons.append("RISKY_MCC")
        return {
            "event_id": txn.event_id,
            "account_id": txn.account_id,
            "model_version": "toy-1.0",
            "score": s,
            "reason_codes": reasons,
            "features": f
        }

@app.get("/metrics", response_class=PlainTextResponse)
def metrics():
    return PlainTextResponse(generate_latest().decode("utf-8"))