# Heroes Battle — Algorithms & Data Structures

![Java](https://img.shields.io/badge/Java-21-orange)
![Gradle](https://img.shields.io/badge/Gradle-8.14.8-02303A)
![JUnit](https://img.shields.io/badge/JUnit-37_tests-success)
![JMH](https://img.shields.io/badge/JMH-1.37-blue)

Implementation and performance analysis of four core algorithms for a turn-based strategy game.

Developed as a semester project for the Software Development Master's program at National Research Nuclear University
MEPhI.

## Overview

The project implements four algorithms integrated into the existing Heroes Battle game engine through its provided Java
interfaces.

The implementation focuses on:

- Algorithmic efficiency and appropriate data structures.
- Separation of responsibilities and encapsulation.
- Compatibility with the existing game engine.
- Functional and stress testing.
- Mathematical complexity analysis.
- Reproducible performance benchmarking.

## Gameplay

### Army Generation

Computer army generated using the greedy selection
algorithm with budget and per-type unit constraints.

![Army generation](docs/screenshots/army-generation.png)

### Battle Simulation

Turn-based combat with shortest path search,
target selection, and battle logging.

![Battle in progress](docs/screenshots/battle-in-progress.png)

### Battle Completion

Completed battle demonstrating successful integration
of the implemented algorithms with the game engine.

![Battle completed](docs/screenshots/battle-completed.png)

## Algorithms

| Algorithm                      | Approach                                         | Time complexity | Auxiliary space |
|--------------------------------|--------------------------------------------------|-----------------|-----------------|
| `GeneratePreset`               | Greedy selection                                 | O(T log T + N)  | O(T)            |
| `SimulateBattle`               | Sorted turn queues and hash-based state tracking | O(N + RN log N) | O(N)            |
| `SuitableForAttackUnitsFinder` | Occupancy grid                                   | O(N)            | O(1)            |
| `UnitTargetPathFinder`         | Breadth-first search                             | O(WH)           | O(WH)           |

Where:

- T — number of unit types.
- N — number of units.
- R — number of battle rounds.
- W, H — battlefield dimensions.

The complexity estimates assume constant-time attack and logging operations, bounded unit attributes, fixed army
dimensions for target selection, and a valid battlefield configuration.

Under the additional assumption that R = O(N), the total battle simulation complexity is O(N² log N).

See the [detailed algorithm descriptions and complexity analysis](docs/algorithms.md) for derivations, assumptions, and
correctness arguments.

## Implementation Highlights

### Army Generation

Greedy army construction based on attack-to-cost and health-to-cost efficiency ratios, subject to budget and per-type
unit limits.

### Battle Simulation

Turn-based battle management using `LinkedHashSet` and `ArrayDeque`, with stable attack ordering and lazy removal of
defeated units from turn queues.

### Attack Target Selection

Linear-time target selection using a boolean occupancy grid and direction-aware adjacency checks.

### Shortest Path Search

Breadth-first search on an implicit unweighted grid graph, supporting eight-directional movement, obstacles, unreachable
targets, and shortest path reconstruction.

## Testing

The project includes 37 automated tests implemented with JUnit 5.

| Test suite              |  Tests |
|-------------------------|-------:|
| Army generation         |      8 |
| Battle simulation       |     13 |
| Attack target selection |      7 |
| Shortest path search    |      9 |
| **Total**               | **37** |

Test coverage includes boundary conditions, budget constraints, turn ordering, defeated units, unreachable targets, and
large synthetic armies.

A stress test verifies battle simulation with 20,000 units.

The implementation has also been integrated and tested with the Heroes Battle game engine.

## Performance Benchmarks

Performance evaluation is implemented using Java Microbenchmark Harness (JMH).

The experimental baseline includes:

- Four benchmark classes.
- 23 parameterized scenarios.
- 46 independent JVM forks.
- 230 measurement iterations.
- GC and allocation profiling.

Selected benchmark results:

| Operation                                 | Average time |
|-------------------------------------------|-------------:|
| Army generation, 1,500-point budget       |     1.007 µs |
| Target selection, 63 units, right army    |     0.230 µs |
| BFS, open battlefield                     |    16.825 µs |
| Synthetic battle simulation, 20,000 units |     3.115 ms |

These results represent controlled microbenchmarks on a specific hardware and JVM configuration. They do not represent
end-to-end game performance or constitute mathematical proof of asymptotic complexity.

Detailed methodology, results, and raw measurements are available in the [benchmark report](docs/benchmarks.md).

## Technology Stack

- Java 21
- Gradle 8.14.8
- JUnit 5
- JMH 1.37

## Project Structure

```text
.
├── artifacts/           # Prebuilt game integration JAR
├── docs/
│   ├── algorithms.md    # Algorithm and complexity analysis
│   ├── benchmarks.md    # Performance evaluation
│   └── benchmarks/     # Raw results and environment details
├── gradle/              # Gradle Wrapper
├── libs/                # External game library
├── src/
│   ├── main/java/       # Algorithm implementations
│   ├── test/java/       # Automated tests
│   └── jmh/java/        # Performance benchmarks
├── build.gradle
├── settings.gradle
├── gradlew
└── gradlew.bat
```

## Build and Test

### Prerequisites

- JDK 21.
- The Heroes Battle student library supplied with the original assignment.

Place the external library at:

```text
libs/heroes_task_lib-1.0-SNAPSHOT.jar
```

The external library is not distributed with this repository.

### Build

```bash
./gradlew clean build
```

### Run Tests

```bash
./gradlew test
```

### Run Benchmarks

```bash
./gradlew jmh
```

To build a standalone benchmark JAR:

```bash
./gradlew jmhJar
```

For the complete experimental configuration, see the [benchmark report](docs/benchmarks.md).

## Game Integration

A prebuilt implementation JAR is available in the [artifacts](artifacts/) directory.

To integrate the algorithms into the original game:

1. Back up the original `jars/obf.jar`.
2. Copy the implementation JAR into the game's `jars` directory.
3. Rename the copied file to `obf.jar`.
4. Launch the game using Java 21.

```bash
java -jar "Heroes Battle-1.0.0.jar"
```

The original game distribution, assets, and external game library must be obtained separately.

## Documentation

- [Algorithm implementations and complexity analysis](docs/algorithms.md)
- [Performance benchmark report](docs/benchmarks.md)
- [Raw JMH results](docs/benchmarks/results.json)
- [Benchmark execution log](docs/benchmarks/results.log)
- [Benchmark environment](docs/benchmarks/environment.txt)

Detailed technical documentation is written in Russian.

## Acknowledgements

Developed as part of the Algorithms and Data Structures course at MEPhI.

The original Heroes Battle game engine and its interfaces were provided as educational materials. This repository
contains the student-developed algorithm implementations, tests, benchmarks, and documentation.
