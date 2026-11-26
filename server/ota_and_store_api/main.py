#!/usr/bin/env python3
import os
from typing import List, Optional
from fastapi import FastAPI, HTTPException
from fastapi.responses import FileResponse
from pydantic import BaseModel

app = FastAPI(title="FriOS Infrastructure API", version="1.0.0")
ARTIFACTS_DIR = os.environ.get("FRIOS_ARTIFACTS_DIR", "./artifacts")
os.makedirs(ARTIFACTS_DIR, exist_ok=True)

class OtaManifest(BaseModel):
    version: str
    codename: str
    channel: str
    device: str
    size_bytes: int
    sha256: str
    download_url: str
    changelog: str

class StorePackage(BaseModel):
    package_name: str
    name: str
    category: str
    version: str
    min_api: int
    abi: str
    sha256: str
    download_url: str
    description: str

OTA_RELEASES: List[OtaManifest] = [
    OtaManifest(
        version="1.0.0-preview.1",
        codename="Prism",
        channel="preview",
        device="generic_arm64",
        size_bytes=155189248,
        sha256="e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
        download_url="/downloads/FriOS-1.0.0-preview.1-arm64.zip",
        changelog="Initial FriOS 1.0 Preview 1 release with FriSystemUI, Prism Launcher, FriStore, and FriBrowser."
    )
]

STORE_PACKAGES: List[StorePackage] = [
    StorePackage(
        package_name="org.frios.browser",
        name="FriBrowser",
        category="Internet",
        version="1.4.2",
        min_api=33,
        abi="arm64-v8a",
        sha256="9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08",
        download_url="/downloads/FriBrowser-1.4.2.apk",
        description="Multi-tab HTTPS-enforced browser with private ephemeral tabs."
    )
]

@app.get("/api/v1/ota/latest", response_model=OtaManifest)
def get_latest_ota(device: str = "generic_arm64", channel: str = "preview"):
    for rel in OTA_RELEASES:
        if rel.device == device and rel.channel == channel:
            return rel
    raise HTTPException(status_code=404, detail="No OTA package found for device/channel.")

@app.get("/api/v1/store/apps", response_model=List[StorePackage])
def list_store_apps(q: Optional[str] = None, category: Optional[str] = None):
    results = STORE_PACKAGES
    if category and category.lower() != "all":
        results = [p for p in results if p.category.lower() == category.lower()]
    if q:
        results = [p for p in results if q.lower() in p.name.lower() or q.lower() in p.description.lower()]
    return results

@app.get("/downloads/{filename}")
def download_artifact(filename: str):
    safe_name = os.path.basename(filename)
    path = os.path.join(ARTIFACTS_DIR, safe_name)
    if not os.path.isfile(path):
        raise HTTPException(status_code=404, detail=f"Artifact {safe_name} not staged on server.")
    return FileResponse(path, filename=safe_name)
