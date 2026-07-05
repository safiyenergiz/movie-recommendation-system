# Movie Recommendation System
## Heap-Based Collaborative Filtering — Data Structures Project #2

---

## Project Structure

```
MovieRecommendation/
├── src/main/java/com/movierecommendation/
│   ├── model/
│   │   ├── Movie.java            – Movie entity (id + name)
│   │   ├── User.java             – User entity with LinkedList of ratings
│   │   └── UserSimilarity.java   – User + cosine score (Comparable for heap)
│   ├── heap/
│   │   └── MaxHeap.java          – Generic max-heap (array-based)
│   ├── util/
│   │   ├── CSVReader.java        – Reads main_data / target_user / movies CSV
│   │   ├── SimilarityCalculator.java – Cosine similarity computation
│   │   └── RecommendationEngine.java – Builds heap, extracts X×K movies
│   └── gui/
│       ├── MainFrame.java        – Main window with two tabs
│       ├── TargetUserPanel.java  – Tab A: recommend by target user
│       ├── MovieRatingPanel.java – Tab B: recommend by movie ratings
│       └── RecommendationCellRenderer.java – Alternating-row list renderer
├── data/
│   ├── main_data.csv             – User-movie rating matrix
│   ├── target_user.csv           – Target users
│   └── movies.csv                – Movie ID → Name mapping
├── build.sh                      – Linux/Mac build script
├── build.bat                     – Windows build script
└── README.md
```

---

## Build & Run

### Prerequisites
- JDK 11 or higher (OpenJDK or Oracle JDK)

### Linux / macOS
```bash
chmod +x build.sh
./build.sh
java -jar MovieRecommendation.jar
```

### Windows
```
Double-click build.bat
java -jar MovieRecommendation.jar
```

**Important:** The `data/` folder must be in the same directory as `MovieRecommendation.jar`.

---

## Data File Formats

### main_data.csv & target_user.csv
```
UserID,1,2,3,...,20
U1,5,3,0,1,...
```
- Column headers after `UserID` are movie IDs.
- Values are ratings 0–5 (0 = not rated).

### movies.csv
```
MovieID,MovieName
1,The Shawshank Redemption
2,The Godfather
```

---

## Algorithm

1. **Read** user-movie matrix into a `LinkedList<User>` (each user stores ratings in a `LinkedList<RatingEntry>`).
2. **Compute cosine similarity** between the target user vector and every user in `main_data.csv`.
3. **Insert** each `UserSimilarity` into a `MaxHeap<UserSimilarity>` (heap ordered by similarity score).
4. **Extract** the top-X users from the heap using `extractMax()`.
5. For each of the X similar users, collect their **K highest-rated movies** (excluding movies the target has already rated).
6. Return the full **X × K** recommendation list with movie names.

### MaxHeap Implementation
- Internal array with dynamic doubling.
- `insert()` → places at end, then **sift-up** (O log n).
- `extractMax()` → swaps root with last, shrinks, then **sift-down** (O log n).
- No Java `PriorityQueue` or other built-in heap is used.

### Cosine Similarity
```
sim(A, B) = (A · B) / (||A|| × ||B||)
```
Computed over all movie dimensions (0 for unrated movies).

---

## GUI

### Tab A – Target User
- Select a target user from the combo box (loaded from `target_user.csv`).
- Enter X (number of similar users) and K (movies per user).
- Click **Get Recommendations** → shows X × K movie names.

### Tab B – Movie Ratings
- Select 5 different movies from randomly chosen 10-movie combo boxes.
- Enter a rating [1–5] for each.
- Enter X and K, then click **Get Recommendations**.

---

## Grading Checklist

| Requirement | Implementation |
|---|---|
| Read user-movie matrix with proper data structure | `LinkedList<User>` + `LinkedList<RatingEntry>` in `CSVReader` |
| Heap to store similar users | `MaxHeap<UserSimilarity>` in `heap/MaxHeap.java` |
| Correct movie retrieval (X × K) | `RecommendationEngine.extractRecommendations()` |
| GUI with both screens | `TargetUserPanel` + `MovieRatingPanel` in `MainFrame` |
| Parametric X and K | Text fields in both panels |
| Movie names (not IDs) | Resolved via `movieMap` in `RecommendationEngine` |
| Report | See project report document |
