from fastapi import FastAPI
import os

app = FastAPI(title="SpecPC ML API")

@app.get("/")
def health_check():
    saved_models = os.listdir("/code/models") if os.path.exists("/code/models") else []
    return {"status": "online", "loaded_models": saved_models}