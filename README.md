<div align="center">

<img src="assets/banner.svg" alt="SpecPC — Can my PC run this game?" width="100%"/>

<br/>

[![Python](https://img.shields.io/badge/Python-3.13-3776AB?style=for-the-badge&logo=python&logoColor=white)](specpc-backend/Dockerfile)
[![scikit-learn](https://img.shields.io/badge/scikit--learn-1.6-F7931E?style=for-the-badge&logo=scikitlearn&logoColor=white)](notebooks/)
[![FastAPI](https://img.shields.io/badge/FastAPI-0.115-009688?style=for-the-badge&logo=fastapi&logoColor=white)](specpc-backend/app/main.py)
[![Docker](https://img.shields.io/badge/Docker-ready-2496ED?style=for-the-badge&logo=docker&logoColor=white)](specpc-backend/docker-compose.yaml)
<br/>
[![Kotlin](https://img.shields.io/badge/Kotlin-2.5-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](SpecPC-android-app/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](SpecPC-android-app/)
[![Oracle Cloud](https://img.shields.io/badge/Oracle_Cloud-hosted-F80000?style=for-the-badge&logo=oracle&logoColor=white)](.github/workflows/deploy-oci.yaml)
[![Deploy](https://img.shields.io/github/actions/workflow/status/ML-CN-IOT-RTOS/ML/deploy-oci.yaml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=deploy)](https://github.com/ML-CN-IOT-RTOS/ML/actions/workflows/deploy-oci.yaml)

**Pick a game, enter your CPU, GPU and RAM, and SpecPC tells you if the game will run, roughly how many FPS you'll get, and which part is holding you back.**

[Overview](#-overview) •
[How it works](#-how-it-works) •
[Results](#-results) •
[API](#-api) •
[Quick start](#-quick-start) •
[Project layout](#-project-layout)

</div>

<img src="assets/stats.svg" alt="Key numbers" width="100%"/>

---

## 🎯 Overview

Store-page "minimum / recommended" specs are hard to compare against your own hardware. SpecPC uses machine learning to turn them into an actual answer:

| | Output | Model |
|:-:|---|---|
| 🟥🟨🟩 | **Verdict**: *Can't Run*, *Minimum* or *Recommended*, with class confidence | Tuned **Random Forest** classifier (Stage 1) |
| 🎞️ | **Estimated FPS @ 1080p** on medium and max settings | **Random Forest** regressor (Stage 2) |
| 🧠 | **CPU tier**: Entry-Level, Mid-Range or High-End / Workstation | **K-Means** clustering on CPU specs |
| ✅ | **Component check**: cores, GPU clock, RAM and VRAM vs. the game's minimum | Rule-based, from the lookup tables |

Everything is served by a **FastAPI** backend running in **Docker on Oracle Cloud**. You use it through a chat-style **Android app** built with **Jetpack Compose**.

<div align="center">
  <img src="assets/demo-response.svg" alt="Animated example of a SpecPC prediction" width="88%"/>
  <br/><sub><i>What a <code>/predict</code> response looks like. The numbers here are an example, not real model output.</i></sub>
</div>

---

## ⚙️ How it works

<div align="center">
  <img src="assets/pipeline.svg" alt="SpecPC pipeline" width="100%"/>
</div>

### System architecture

```mermaid
flowchart LR
    subgraph DATA["📦 Data (10 raw CSVs)"]
        A1[PassMark CPUs]:::d
        A2[GPU databases]:::d
        A3[Game requirements]:::d
        A4[FPS benchmarks]:::d
    end

    subgraph PREP["🧹 Data Preparation.ipynb"]
        B1[Clean and dedupe]
        B2[Fuzzy-match game hardware]
        B3["Stage 0: estimate cpuMark / GFLOPS from raw specs"]
        B4[Leak-free PC/game pairs]
    end

    subgraph ML["🧠 Model Development.ipynb"]
        C1["Stage 1: 8-model zoo + tuning"]
        C2["Stage 2: FPS regressor"]
        C3["K-Means CPU tiers"]
    end

    subgraph SERVE["☁️ Serving"]
        D1[(specpc_ml_bundle.joblib)]
        D2[FastAPI + Uvicorn]
        D3[Docker on OCI]
    end

    E1["📱 Android app (Compose)"]

    A1 & A2 & A3 & A4 --> B1 --> B2 --> B3 --> B4
    B4 --> C1 & C2 & C3
    C1 & C2 & C3 --> D1 --> D2 --> D3
    D3 <-->|REST / JSON| E1

    classDef d fill:#151823,stroke:#7C6CF6,color:#F2F3F8
```

### What happens on a prediction

```mermaid
sequenceDiagram
    autonumber
    actor U as 🎮 Player
    participant App as 📱 SpecPC App
    participant API as ⚡ FastAPI
    participant S1 as 🌲 Stage 1 RF
    participant S2 as 📈 Stage 2 RF
    participant KM as 🧩 K-Means

    U->>App: Type game / CPU / GPU / RAM
    App->>API: GET /search/games, /cpus, /gpus
    API-->>App: autocomplete results
    App->>API: POST /predict
    API->>API: make_pair_features(pc, game) → 58 features
    API->>S1: classify
    S1-->>API: verdict + class probabilities
    alt verdict ≥ Minimum
        API->>S2: predict FPS (medium & max)
        S2-->>API: estimated FPS @ 1080p
    end
    API->>KM: cluster CPU specs
    KM-->>API: CPU tier
    API-->>App: verdict · confidence · FPS · tier · component checks
    App-->>U: Result card 🎉
```

### Feature engineering highlights

- **No label leakage.** The label is computed from real PassMark `cpuMark` and GPU `GFLOPS`, so the model never sees those values. A small Stage 0 model estimates them from raw specs instead (R² 0.927 for cpuMark, 0.647 for GFLOPS).
- **Tested on unseen PCs.** PCs are split into train and test *before* they're paired with games (`GroupShuffleSplit` + `GroupKFold`), so no test machine shows up during training.
- **Relative features.** Each pair gets log₂ power ratios, margins against the minimum and recommended specs, and a "weakest link" bottleneck score, all computed by [`make_pair_features`](specpc-backend/app/specpc_features.py). Training and serving call the same function.

---

## 📊 Results

### Stage 1: Compatibility classifier

<div align="center">
  <img src="assets/leaderboard.svg" alt="Animated model leaderboard" width="88%"/>
</div>

<br/>

Five models were then hyperparameter-tuned with randomized search and 5-fold GroupKFold:

```mermaid
xychart-beta
    title "CV accuracy (%): baseline (line) vs tuned (bars)"
    x-axis ["Random Forest", "Decision Tree", "Neural Net", "SVM (RBF)", "KNN"]
    y-axis "CV accuracy (%)" 70 --> 92
    bar [89.02, 86.27, 85.52, 83.98, 78.55]
    line [88.85, 84.08, 84.56, 83.88, 72.83]
```

| Model | Baseline CV | Tuned CV | Tuned Test | Gain |
|---|:-:|:-:|:-:|:-:|
| 🏆 **Random Forest** | 88.85% | **89.02%** | **89.08%** | +0.17 |
| Decision Tree | 84.08% | 86.27% | 86.29% | +2.19 |
| Neural Network (MLP) | 84.56% | 85.52% | 86.75% | +0.96 |
| SVM (RBF) | 83.88% | 83.98% | 84.04% | +0.10 |
| KNN | 72.83% | 78.55% | 78.58% | +5.72 |

<details>
<summary><b>🔍 Confusion matrix &amp; feature importance (click to expand)</b></summary>
<br/>

<p align="center"><img src="assets/figures/best_model_diagnostics.png" alt="Random Forest confusion matrix and feature importance" width="100%"/></p>

The most important features are the engineered **"weakest component"** margins (`est_weakest_rec`, `est_weakest_min`) and the bottleneck score. In other words, the model learned that a PC is only as good as its weakest part for a given game.

<p align="center"><img src="assets/figures/final_confusion_matrix.png" alt="Final tuned model confusion matrix" width="55%"/></p>

| Class | Precision | Recall | F1 |
|---|:-:|:-:|:-:|
| 🟥 Can't Run | 0.93 | 0.89 | 0.91 |
| 🟨 Minimum | 0.86 | 0.86 | 0.86 |
| 🟩 Recommended | 0.88 | 0.93 | 0.90 |

</details>

<details>
<summary><b>📈 Full 8-model comparison chart (click to expand)</b></summary>
<br/>
<p align="center"><img src="assets/figures/leaderboard.png" alt="8 model comparison" width="100%"/></p>
</details>

### Stage 2: FPS forecaster

```mermaid
xychart-beta
    title "FPS regression: R² score (higher is better)"
    x-axis ["Linear Regression", "Random Forest"]
    y-axis "R²" 0 --> 1
    bar [0.4963, 0.9286]
```

| Model | R² | RMSE (FPS) | MAE (FPS) |
|---|:-:|:-:|:-:|
| Linear Regression | 0.496 | 38.92 | 29.24 |
| 🏆 **Random Forest Regressor** | **0.929** | **14.65** | **7.56** |

### Hardware tiering (K-Means, k = 3, silhouette 0.54)

| Tier | Avg cores | Avg TDP | Avg year | Avg cpuMark |
|---|:-:|:-:|:-:|:-:|
| 🥉 Entry-Level | 2.9 | 56.5 W | 2011 | 2,261 |
| 🥈 Mid-Range | 5.7 | 50.6 W | 2019 | 7,529 |
| 🥇 High-End / Workstation | 24.4 | 180.8 W | 2020 | 38,324 |

### Dataset at a glance

```mermaid
pie showData
    title Stage-1 training set (balanced classes, 18,000 pairs)
    "Can't Run" : 6000
    "Minimum" : 6000
    "Recommended" : 6000
```

<details>
<summary><b>🧪 Raw hardware EDA (click to expand)</b></summary>
<br/>
<p align="center"><img src="assets/figures/hardware_eda.png" alt="Hardware exploratory data analysis" width="100%"/></p>
</details>

---

## 🔌 API

Base URL (local): `http://localhost:8000`. Interactive docs: **`/docs`** (Swagger UI).

| Method | Endpoint | Description |
|:-:|---|---|
| `GET` | `/` | Health check: status, model name, loaded CPU/GPU/game counts |
| `GET` | `/search/cpus?q=&limit=` | Multi-word CPU search (desktop and laptop) |
| `GET` | `/search/gpus?q=&limit=` | GPU search, returns name and VRAM |
| `GET` | `/search/games?q=&limit=` | Game search across 52k titles |
| `POST` | `/predict` | Full prediction: verdict, confidence, FPS, CPU tier and component checks |

<details>
<summary><b>Example request &amp; response</b></summary>

```bash
curl -X POST http://localhost:8000/predict \
  -H "Content-Type: application/json" \
  -d '{"cpu": "Intel Core i5-12400", "gpu": "Nvidia GeForce GTX 1060", "ram_gb": 16, "game": "Cyberpunk 2077"}'
```

```jsonc
{
  "verdict_code": 1,
  "verdict": "Minimum",
  "subtitle": "Playable on low/medium settings.",
  "confidence": { "cant_run": 9.0, "minimum": 70.0, "recommended": 21.0 },
  "estimated_fps_1080p": { "medium": 62, "max": 41 },
  "cpu_tier": "Mid-Range",
  "pc_vram_gb": 6.0,
  "comparison": [
    { "component": "CPU Cores",  "your_pc": "6 cores (2022)", "game_min": "4 cores (2015)", "status": "PASS" },
    { "component": "System RAM", "your_pc": "16 GB",          "game_min": "12 GB",          "status": "PASS" }
    // ...
  ]
}
```
<sub>The values above show the response shape only. Run the API to get real predictions.</sub>
</details>

---

## 🚀 Quick start

### 1. Run the backend

```bash
git clone https://github.com/ML-CN-IOT-RTOS/ML.git
cd ML/specpc-backend
docker compose up -d --build
# → http://localhost:8000/docs
```

<details>
<summary>Without Docker</summary>

```bash
cd specpc-backend
python -m venv .venv && source .venv/bin/activate   # Windows: .venv\Scripts\activate
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```
</details>

### 2. Install the Android app

- **Fastest:** install the prebuilt [`app-debug.apk`](app-debug.apk) on an Android 10+ device (minSdk 29).
- **From source:** open [`SpecPC-android-app/`](SpecPC-android-app/) in Android Studio and run the `app` configuration.

### 3. Reproduce the models

Open the notebooks in order (they were written for Google Colab with Drive mounted):

1. [`Data Preparation.ipynb`](notebooks/Data%20Preparation.ipynb): cleans the raw data and writes `datasets/processed_data_sets/`
2. [`Model Development.ipynb`](notebooks/Model%20Development.ipynb): trains, tunes and exports `models/specpc_ml_bundle.joblib`

### 🔁 Continuous deployment

Every push to `main` that touches `specpc-backend/**` triggers [GitHub Actions](.github/workflows/deploy-oci.yaml). The workflow SSHes into the OCI instance, puts the API into an `updating` state, pulls, rebuilds the container and brings it back `online`.

```mermaid
flowchart LR
    P[git push main] --> GA{{GitHub Actions}}
    GA -->|SSH| OCI[OCI VM]
    OCI --> U[touch .updating] --> G[git pull] --> DC[docker compose up --build] --> R[rm .updating]
    R --> L((🟢 online))
```

---

## 🗂️ Project layout

```text
ML/
├── 📁 datasets/
│   ├── raw_data_sets/            # 10 source CSVs (CPUs, GPUs, games, FPS)
│   ├── processed_data_sets/      # master_dataset, fps_training_ready, lookups
│   └── specpc_features.py        # shared feature engineering
├── 📓 notebooks/
│   ├── Data Preparation.ipynb
│   └── Model Development.ipynb
├── 🧠 models/specpc_ml_bundle.joblib
├── ⚡ specpc-backend/             # FastAPI + Docker
│   ├── app/main.py
│   ├── app/specpc_features.py
│   ├── Dockerfile
│   └── docker-compose.yaml
├── 📱 SpecPC-android-app/         # Kotlin · Jetpack Compose · Retrofit
├── 📄 Docs/                       # report (PDF) & presentation (PPTX)
├── 🎨 assets/                     # README visuals
├── .github/workflows/deploy-oci.yaml
└── app-debug.apk
```

---

## 📚 Documentation

- 📄 [Full project report (PDF)](Docs/SpecPC_Report.pdf)
- 📊 [Presentation slides (PPTX)](Docs/SpecPC_Presentation.pptx)

## 👥 Contributors

<table>
  <tr>    
    <td align="center">
      <a href="https://github.com/joe02692">
        <img src="https://github.com/joe02692.png?size=100" width="80px;" alt="Youssef Elbasiouny"/><br/>
        <sub><b>Youssef Elbasiouny</b></sub>
      </a>
    </td>
    <td align="center">
      <a href="https://github.com/PHILOPATEER09">
        <img src="https://github.com/PHILOPATEER09.png?size=100" width="80px;" alt="PHILOPATEER09"/><br/>
        <sub><b>PHILOPATEER09</b></sub>
      </a>
    </td>
    <td align="center">
      <a href="https://github.com/dodo33264-prog">
        <img src="https://github.com/dodo33264-prog.png?size=100" width="80px;" alt="Kirollos Michel Amin"/><br/>
        <sub><b>Kirollos Michel Amin</b></sub>
      </a>
    </td>
    <td align="center">
      <a href="https://github.com/marwanisawi5">
        <img src="https://github.com/marwanisawi5.png?size=100" width="80px;" alt="Marwan Amr Isawi"/><br/>
        <sub><b>Marwan Amr Isawi</b></sub>
      </a>
    </td>
  </tr>
</table>

<div align="center">
  <br/>
  <sub>If SpecPC saved you from buying a game your PC can't run, consider giving the repo a ⭐</sub>
  <br/><br/>
  <img src="assets/footer.svg" alt="" width="100%"/>
</div>
