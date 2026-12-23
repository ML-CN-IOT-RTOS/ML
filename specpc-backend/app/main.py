import os
from contextlib import asynccontextmanager
from typing import Optional

import joblib
import pandas as pd
from fastapi import FastAPI, HTTPException, Query
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

from app.specpc_features import PC_CPU_COLS, PC_GPU_COLS, make_pair_features

MODEL_PATH = os.getenv("MODEL_PATH", "models/specpc_ml_bundle.joblib")

LABEL_MAP = {
    0: ("Can't Run",   "Below minimum requirements — upgrade needed."),
    1: ("Minimum",     "Playable on low/medium settings."),
    2: ("Recommended", "Smooth performance on high settings."),
}

state: dict = {}


@asynccontextmanager
async def lifespan(app: FastAPI):
    if not os.path.exists(MODEL_PATH):
        raise RuntimeError(f"Model bundle not found at: {MODEL_PATH}")

    artifacts = joblib.load(MODEL_PATH)
    cpu_lookup = artifacts["cpu_lookup"]
    gpu_lookup = artifacts["gpu_lookup"]
    games_lookup = artifacts["games_lookup"]

    desktop_laptop_cpus = cpu_lookup[cpu_lookup["category"].isin(["Desktop", "Laptop"])]

    state["artifacts"] = artifacts
    state["cpu_lookup"] = cpu_lookup
    state["gpu_lookup"] = gpu_lookup
    state["games_lookup"] = games_lookup
    state["cpu_display_to_key"] = dict(zip(cpu_lookup["cpuName"], cpu_lookup.index))
    state["gpu_display_to_key"] = dict(zip(gpu_lookup["gpu_full_name"], gpu_lookup.index))
    state["cpu_names"] = sorted(desktop_laptop_cpus["cpuName"].dropna().unique().tolist())
    state["gpu_items"] = [
        {"name": row["gpu_full_name"], "vram_gb": round(float(row["vram_gb"]), 1)}
        for _, row in gpu_lookup.drop_duplicates(subset=["gpu_full_name"]).sort_values("gpu_full_name").iterrows()
    ]
    state["game_names"] = sorted(games_lookup.index.dropna().astype(str).unique().tolist())
    yield
    state.clear()


app = FastAPI(title="SpecPC ML API", version="3.0.0", lifespan=lifespan)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)


class PredictRequest(BaseModel):
    cpu: str = Field(..., examples=["Intel Core i5-12400"])
    gpu: str = Field(..., examples=["Nvidia GeForce GTX 1060"])
    ram_gb: float = Field(..., gt=0, le=512, examples=[16])
    game: str = Field(..., examples=["Cyberpunk 2077"])


@app.get("/")
def health_check():
    is_updating = os.path.exists("/code/models/.updating")
    artifacts = state.get("artifacts", {})
    return {
        "status": "updating" if is_updating else "online",
        "model": artifacts.get("stage1_model_name", "unknown"),
        "cpus_loaded": len(state.get("cpu_names", [])),
        "gpus_loaded": len(state.get("gpu_items", [])),
        "games_loaded": len(state.get("game_names", [])),
    }


def _matches_tokens(name: str, query: str) -> bool:
    tokens = query.strip().lower().replace("-", " ").split()
    target = name.lower().replace("-", " ")
    return all(tok in target for tok in tokens)


@app.get("/search/cpus")
def search_cpus(q: str = Query("", max_length=80), limit: int = Query(25, ge=1, le=100)):
    matches = [c for c in state["cpu_names"] if _matches_tokens(c, q)] if q.strip() else state["cpu_names"]
    return {"results": matches[:limit]}


@app.get("/search/gpus")
def search_gpus(q: str = Query("", max_length=80), limit: int = Query(25, ge=1, le=100)):
    matches = [g for g in state["gpu_items"] if _matches_tokens(g["name"], q)] if q.strip() else state["gpu_items"]
    return {"results": matches[:limit]}


@app.get("/search/games")
def search_games(q: str = Query("", max_length=80), limit: int = Query(25, ge=1, le=100)):
    matches = [g for g in state["game_names"] if _matches_tokens(g, q)] if q.strip() else state["game_names"]
    return {"results": matches[:limit]}


@app.post("/predict")
def predict(req: PredictRequest):
    if req.game not in state["games_lookup"].index:
        raise HTTPException(status_code=404, detail=f"Game not found: '{req.game}'")
    if req.cpu not in state["cpu_display_to_key"]:
        raise HTTPException(status_code=404, detail=f"CPU not found: '{req.cpu}'")
    if req.gpu not in state["gpu_display_to_key"]:
        raise HTTPException(status_code=404, detail=f"GPU not found: '{req.gpu}'")

    artifacts = state["artifacts"]
    g_row = state["games_lookup"].loc[req.game]
    c_row = state["cpu_lookup"].loc[state["cpu_display_to_key"][req.cpu]]
    v_row = state["gpu_lookup"].loc[state["gpu_display_to_key"][req.gpu]]

    # Layer 1
    p_dict = {"pc_ram_gb": req.ram_gb}
    for src, dst in PC_CPU_COLS.items():
        p_dict[dst] = c_row[src]
    for src, dst in PC_GPU_COLS.items():
        p_dict[dst] = v_row[src]

    p_df = pd.DataFrame([p_dict])
    g_df = pd.DataFrame([g_row]).reset_index(drop=True)
    X_s1 = make_pair_features(p_df, g_df)[artifacts["stage1_feature_cols"]]

    stage1_model = artifacts["stage1_model"]
    pred_class = int(stage1_model.predict(X_s1)[0])
    probs = (stage1_model.predict_proba(X_s1)[0] * 100) if hasattr(stage1_model, "predict_proba") else [0.0, 0.0, 0.0]
    verdict, subtitle = LABEL_MAP[pred_class]

    # Layer 2
    estimated_fps: Optional[dict] = None
    if pred_class >= 1:
        fps_base = {
            "CpuNumberOfCores":        c_row["cores"],
            "CpuNumberOfThreads":      c_row["threads"],
            "cpu_base_ghz":            c_row["base_clock_ghz"],
            "cpu_turbo_ghz":           c_row["boost_clock_ghz"],
            "CpuTDP":                  c_row["TDP"],
            "GpuBaseClock":            v_row["core_clock_mhz"],
            "GpuBoostClock":           v_row["core_clock_mhz"],
            "gpu_gflops":              v_row["processing_power_gflops"],
            "gpu_vram_gb":             v_row["vram_gb"],
            "GpuMemoryBus":            v_row["memory_bus_bit"],
            "GpuNumberOfShadingUnits": v_row["shaders"],
            "GpuNumberOfTMUs":         v_row["tmus"],
            "GpuNumberOfROPs":         v_row["rops"],
            "game_min_cpuMark":        g_row["game_min_cpuMark"],
            "game_min_gpu_gflops":     g_row["game_min_gpu_gflops"],
            "game_min_gpu_vram":       g_row["game_min_gpu_vram"],
            "game_min_ram_gb":         g_row["ram_gb"],
            "GameResolution":          1080.0,
        }
        X_s2 = pd.DataFrame([
            {**fps_base, "GameSetting": "med"},
            {**fps_base, "GameSetting": "max"},
        ])[artifacts["stage2_feature_cols"]]
        est_med, est_max = artifacts["stage2_fps_model"].predict(X_s2)
        estimated_fps = {"medium": int(round(est_med)), "max": int(round(est_max))}

    # K-Means Pipeline
    tier_input = pd.DataFrame(
        [[c_row["cores"], c_row["TDP"], c_row["testDate"], c_row["cpuMark"]]],
        columns=["cores", "TDP", "testDate", "cpuMark"],
    )
    tier_id = int(artifacts["cpu_tier_model"].predict(tier_input)[0])
    cpu_tier = artifacts["tier_names"][tier_id]

    return {
        "verdict_code": pred_class,
        "verdict": verdict,
        "subtitle": subtitle,
        "confidence": {
            "cant_run":    round(float(probs[0]), 1),
            "minimum":     round(float(probs[1]), 1),
            "recommended": round(float(probs[2]), 1),
        },
        "estimated_fps_1080p": estimated_fps,
        "cpu_tier": cpu_tier,
        "pc_vram_gb": round(float(v_row["vram_gb"]), 1),
        "comparison": [
            {"component": "CPU Cores",  "your_pc": f"{int(c_row['cores'])} cores ({int(c_row['testDate'])})", "game_min": f"{int(g_row['game_min_cpu_cores'])} cores ({int(g_row['game_min_cpu_year'])})", "status": "PASS" if c_row["cores"] >= g_row["game_min_cpu_cores"] else "WEAK"},
            {"component": "GPU Clock",  "your_pc": f"{v_row['core_clock_mhz']:.0f} MHz ({int(v_row['launch_year'])})", "game_min": f"{g_row['game_min_gpu_clock']:.0f} MHz ({int(g_row['game_min_gpu_year'])})", "status": "PASS" if v_row["core_clock_mhz"] >= g_row["game_min_gpu_clock"] else "WEAK"},
            {"component": "System RAM", "your_pc": f"{req.ram_gb:.0f} GB", "game_min": f"{g_row['ram_gb']:.0f} GB", "status": "PASS" if req.ram_gb >= g_row["ram_gb"] else "FAIL"},
            {"component": "GPU VRAM",   "your_pc": f"{v_row['vram_gb']:.1f} GB", "game_min": f"{g_row['game_min_gpu_vram']:.1f} GB", "status": "PASS" if v_row["vram_gb"] >= g_row["game_min_gpu_vram"] else "FAIL"},
        ],
    }