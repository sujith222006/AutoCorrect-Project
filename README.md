# AutoCorrect Search Suggestion System (BK-Tree & Levenshtein Distance)

An **AutoCorrect & Search Suggestion Engine** built from scratch in **Java**, paired with an interactive **TechGear Store** web interface to demonstrate real-world typo tolerance, smart product recommendations, and algorithm speed benchmarking.

Instead of scanning every word one by one, this project uses a **BK-Tree (Burkhard-Keller Tree)** with **Levenshtein Edit Distance** to search **370,133 dictionary words** in milliseconds and compare its performance directly against a naive linear scan.

---

## Why This Project Exists
When a user types a misspelled word into a search bar (for example, `iphnoe`, `hemet`, `lapto`, or `laptaar`), a basic exact-match search returns zero results. This project solves that problem algorithm-first by:
1. Measuring how close two words are using **Levenshtein Edit Distance** (insertions, deletions, and substitutions).
2. Organizing over 370,000 English dictionary words and product keywords inside a **BK-Tree** so irrelevant branches are skipped.
3. Benchmarking **BK-Tree search time vs. Naive linear scan time** on every query.
4. Wrapping the engine in a lightweight e-commerce interface (**TechGear Store**) so anyone can test typos visually and see instant product recommendations.

---

## Key Features
- **BK-Tree AutoCorrect Engine:** Searches 370,133 words using Dynamic Programming-based Levenshtein Edit Distance (supports typos up to edit distance `3`).
- **Live Speed Benchmark Panel:** Displays BK-Tree time vs. Naive Scan time in milliseconds with animated comparison bars and a live speedup multiplier (e.g., `2.8x` to `9.5x` faster).
- **Input → Corrected Readout:** Clearly highlights the original typed word, the top auto-corrected word, and the number of close suggestions found.
- **Clickable Suggestion Pills:** Lets users click any suggested word returned by the BK-Tree to immediately re-run the search.
- **Interactive E-Commerce Storefront:** Includes 45 categorized products (`Riding Gear`, `Electronics`, `Audio`, `Wearables`, `Kitchen`) with images, category filters, a working cart counter, Enter-key search, and a clickable logo to return home.
- **Console Mode (`Main.java`):** Also supports running the interactive BK-Tree spell-checker directly in the terminal.

---

## Project Structure

```text
AutoCorrectJava/
├── BKTree.java          # BK-Tree data structure & Levenshtein Edit Distance (DP)
├── Main.java            # Terminal-based interactive spell-checker
├── Server.java          # Built-in Java HttpServer API (localhost:8080) & 45-item catalog
├── words.txt            # Dictionary dataset (~370,122 words + product keywords)
├── .gitignore           # Excludes compiled .class files from Git
└── frontend/
    ├── index.html       # Storefront layout & AutoCorrect Spotlight Panel
    ├── style.css        # Responsive grid, benchmark bars & suggestion pill styling
    └── script.js        # API calls, Enter-key search, category filter & live UI updates
```

---

## How I Built This (Step-by-Step)
1. **Phase 1 — Edit Distance & Naive Baseline (`Main.java`):** Implemented 2D Dynamic Programming Levenshtein Edit Distance and built a naive linear dictionary scan as the performance baseline.
2. **Phase 2 — BK-Tree Optimization (`BKTree.java`):** Implemented the BK-Tree data structure to index words by edit distance and prune branches outside the search threshold, significantly reducing lookup time.
3. **Phase 3 — Large Dictionary & Sorting (`words.txt`):** Expanded the dictionary to over 370,000 everyday words, sorted suggestions by edit distance, and added an interactive terminal loop.
4. **Phase 4 — Java HTTP Backend (`Server.java`):** Built a zero-dependency REST server using Java's `com.sun.net.httpserver.HttpServer` exposing `/api/products` and `/api/search?q=<query>&dist=<distance>`.
5. **Phase 5 — Interactive Frontend (`frontend/`):** Created a clean HTML/CSS/JavaScript web app featuring the AutoCorrect spotlight panel, visual BK-Tree vs. Naive Scan benchmark bars, clickable suggestion pills, category filtering, Enter-key search, and a 45-product TechGear catalog.

---

## API Endpoints

| Endpoint | Description |
| :--- | :--- |
| `GET /api/products` | Returns the full list of 45 products with IDs, names, categories, prices, images, and search tags. |
| `GET /api/search?q=iphnoe&dist=3` | Runs the BK-Tree and Naive Scan for the query, returning `corrected`, `suggestions`, `bkTimeMs`, `naiveTimeMs`, and matching `products`. |

---

## How to Run Locally

### Prerequisites
- **Java JDK** (installed and available in your PATH)
- **VS Code** with the **Live Server** extension (or any local static server)

### 1. Start the Java Backend
Open a terminal inside the `AutoCorrectJava` folder and run:
```powershell
javac Server.java
java Server
```
You should see:
```text
Loaded 370133 words into BK-Tree.
E-Commerce AutoCorrect Server running at http://localhost:8080
```
*(Leave this terminal open while using the website.)*

### 2. Start the Frontend
1. Open `frontend/index.html` in VS Code.
2. Click **Go Live** in the bottom-right status bar.
3. Your browser will open `http://127.0.0.1:5500/frontend/index.html`.

### 3. Optional — Run in Console Mode
```powershell
javac Main.java
java Main
```

---

## Demo Tips
- Try typing **`iphnoe`** to see `iphone` auto-corrected with `BK-Tree` vs `Naive Scan` timing bars and product cards.
- Try heavy typos like **`laptaar`** to see edit distance `3` matching and suggestion pills.
- Click the **`TechGear`** logo in the top-left corner at any time to reset the search and return to the full catalog.

---

## Tech Stack
- **Backend & Algorithms:** Java (`HttpServer`, BK-Tree, Levenshtein Edit Distance DP)
- **Frontend:** HTML5, CSS3, Vanilla JavaScript (`fetch` API)
- **Tools:** Visual Studio Code, Git & GitHub