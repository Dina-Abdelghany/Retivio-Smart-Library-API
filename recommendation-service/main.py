from __future__ import annotations

import os
import time
from typing import Any

import httpx
from fastapi import FastAPI, HTTPException, Query
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics.pairwise import cosine_similarity

app = FastAPI(title="Retivio Recommendation Service", version="1.0.0")
BOOKS_API_URL = os.getenv("BOOKS_API_URL", "http://localhost:8080/api/books")
CACHE_SECONDS = int(os.getenv("CATALOG_CACHE_SECONDS", "300"))
_catalog: list[dict[str, Any]] = []
_matrix = None
_vectorizer: TfidfVectorizer | None = None
_loaded_at = 0.0


def _book_text(book: dict[str, Any]) -> str:
    tags = book.get("tags") or []
    if isinstance(tags, str):
        tags = [tags]
    return " ".join(str(value or "") for value in (
        book.get("title"), book.get("author"), book.get("category"),
        book.get("description"), *tags
    ))


async def _load_catalog(force: bool = False) -> None:
    global _catalog, _matrix, _vectorizer, _loaded_at
    if _catalog and not force and time.time() - _loaded_at < CACHE_SECONDS:
        return
    try:
        async with httpx.AsyncClient(timeout=15.0) as client:
            response = await client.get(BOOKS_API_URL)
            response.raise_for_status()
            payload = response.json()
    except (httpx.HTTPError, ValueError) as exc:
        raise HTTPException(status_code=503, detail="Book catalogue is unavailable") from exc
    if not isinstance(payload, list):
        raise HTTPException(status_code=502, detail="Book API returned an invalid catalogue")
    _catalog = [book for book in payload if isinstance(book, dict) and book.get("isbn")]
    if not _catalog:
        raise HTTPException(status_code=503, detail="Book catalogue is empty")
    _vectorizer = TfidfVectorizer(stop_words="english", ngram_range=(1, 2), max_features=50000)
    _matrix = _vectorizer.fit_transform([_book_text(book) for book in _catalog])
    _loaded_at = time.time()


@app.get("/health")
async def health() -> dict[str, str]:
    return {"status": "ok", "service": "retivio-recommendations"}


@app.get("/recommendations/{user_id}")
async def recommend(
    user_id: str,
    searchText: str | None = Query(default=None, max_length=300),
    localIsbns: str | None = Query(default=None, max_length=10000),
    limit: int = Query(default=12, ge=1, le=40),
) -> dict[str, Any]:
    await _load_catalog()
    assert _matrix is not None and _vectorizer is not None
    excluded = {item.strip() for item in (localIsbns or "").split(",") if item.strip()}
    query = (searchText or "").strip()
    if query:
        query_vector = _vectorizer.transform([query])
        scores = cosine_similarity(query_vector, _matrix).ravel()
        reason = "Matches your search"
    else:
        # A stable, transparent fallback when no interests are supplied:
        # rank by available rating and then title, without pretending to know the user.
        scores = [float(book.get("avgRating") or 0) / 5 for book in _catalog]
        reason = "Popular in the catalogue"
    ranked = sorted(
        ((index, float(score)) for index, score in enumerate(scores)
         if _catalog[index].get("isbn") not in excluded),
        key=lambda item: (-item[1], str(_catalog[item[0]].get("title", "")).casefold()),
    )[:limit]
    results = [
        {"book": _catalog[index], "score": round(score, 4), "reason": reason}
        for index, score in ranked if score > 0
    ]
    return {"userId": user_id, "query": query, "recommendations": results}


@app.post("/admin/catalog/reload", include_in_schema=False)
async def reload_catalog() -> dict[str, str]:
    await _load_catalog(force=True)
    return {"status": "reloaded", "books": str(len(_catalog))}
