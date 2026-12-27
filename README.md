<p align="center">
  <img src="docs/banner.svg" width="100%" alt="Cairo Pathfinding Visualizer: the 25-node network with the route from Downtown Cairo to Helwan highlighted" />
</p>

Watch Dijkstra, A*, Bellman-Ford and Floyd-Warshall solve the same route on a 25-node model of Cairo's road network. The algorithms are written twice from scratch: in Java for the analysis, and in JavaScript for the animated web app.

**Team coursework, spring 2026** · CSE112 Design and Analysis of Algorithms, Alamein International University · corrected and re-tested in December 2026

**[Theoretical analysis](THEORETICAL_ANALYSIS.md)** · [Benchmarks](results/benchmark_results.md) · [Demo of the original version](https://algo-gules.vercel.app)

## What it does

- **Algorithm race:** pick two places and watch up to five algorithms explore the network step by step.
- **Theory and proof:** a written analysis with a correctness proof, complexity bounds and transport-specific changes to Dijkstra.
- **Traffic model demo:** a small TensorFlow.js network fitted in the browser. It is tested on the values it learned from, so it shows how the tool works, not forecasting accuracy.

## Results

Nodes explored from Downtown Cairo to Helwan in the web app. All five find the same 21.2 km route.

| Algorithm | Complexity | Nodes explored | Operations |
|:---|:---|---:|---:|
| **A* (scaled heuristic)** | O((V + E) log V) | **14** | **39** |
| Dijkstra, binary heap | O((V + E) log V) | 19 | 50 |
| Dijkstra, array | O(V²) | 19 | 50 |
| Bellman-Ford | O(V · E) | 25 | 105 |
| Floyd-Warshall (all pairs) | O(V³) | 25 | 15,625 |

Across all 600 source-target pairs, A* explores **31% fewer nodes** than Dijkstra on average.

## The bug worth knowing about

The original A* used straight-line distance as its heuristic. That is only safe if no road is shorter than the straight line between its ends. In this dataset, 15 of the 35 roads are.

| | Original | Corrected |
|:---|---:|---:|
| Pairs where A* missed the shortest route | 9 of 600 | **0 of 600** |
| Average saving over Dijkstra | 46% | 31% |

The old tests passed because they tried only four starting points. The fix scales the heuristic by the smallest ratio of road length to straight-line distance (0.597), which makes it a true lower bound again. The tests now cover every pair. Part of the original speed came from skipping work that was needed for a correct answer.

## Run it

**Web app:** open `webapp/index.html` in a browser. The traffic demo needs internet access to load TensorFlow.js.

**Java, no Maven needed (JDK 17 or newer):**

```bash
bash build.sh
java -cp out com.aiu.cse112.Main                        # demo
java -ea -cp out com.aiu.cse112.CorrectnessRunner       # 8 checks
```

**Web app tests:**

```bash
node tests/webapp.test.js
```

**Docker:** `docker compose up --build`, then open http://localhost:8080

## Data and limits

- The network has 15 neighborhoods, 10 facilities and 28 roads from the course dataset. The web app adds 7 short links so that every facility can be reached, so its counts differ from the Java ones.
- Road lengths are course data, not surveyed distances. That is why some are shorter than a straight line.
- With 25 nodes, wall-clock times mostly reflect overhead. Compare the operation counts instead.

## Repository map

| Path | Contents |
|:---|:---|
| [`src/main/java/`](src/main/java/com/aiu/cse112) | Java algorithms, graph model, data loader and benchmark |
| [`webapp/`](webapp) | Browser app in plain HTML, CSS and JavaScript |
| [`tests/`](tests), [`src/test/`](src/test) | Web app and Java tests |
| [`data/`](data) | Network and traffic tables (CSV) |

## Team

Built by [Ahmed Yasser](https://github.com/Homd11), [Mohamed Mostafa Awad Bekhit](https://github.com/mufargella), [Marawan Khaled](https://github.com/marawankhaled77) and [Ahmed Khaled](https://github.com/ahklsfg). The original repository is [Homd11/algo](https://github.com/Homd11/algo), and its commit history is kept here.
