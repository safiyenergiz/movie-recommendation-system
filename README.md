# 🎬 Movie Recommendation System

A Java Swing content-based movie recommender using **cosine similarity** for matching and a custom **MaxHeap** for ranking top results.

## Features
- Recommends movies similar to a selected one
- Content-based filtering
- Java Swing GUI
- Custom MaxHeap for efficient top-N ranking
- Reads data from a CSV dataset

## Tech Stack
Java · Java Swing · Cosine Similarity · Custom MaxHeap · CSV

## How It Works

**Cosine Similarity** — each movie is represented as a feature vector (genre, cast, description, etc.). Similarity between two movies is:
similarity(A, B) = (A · B) / (||A|| × ||B||)

Values closer to `1` mean higher similarity.

**MaxHeap** — instead of sorting the full movie list, similarity scores are pushed into a MaxHeap, and the top **N** recommendations are pulled out with `extractMax()`. This avoids a full `O(n log n)` sort for top-k retrieval.

## Getting Started

**Requirements:** Java JDK 8+

```bash
git clone https://github.com/safiyenergiz/movie-recommendation-system.git
cd movie-recommendation-system/MovieRecommendation
javac -d bin src/*.java
java -cp bin Main
```

> Replace `Main` with your actual main class name.

## Dataset
Movie data (title, genre, description, etc.) is loaded from a CSV file included in the project.

## Future Improvements
- Collaborative filtering
- Larger dataset (e.g. MovieLens)
- Poster/image support
- Search & filter UI

