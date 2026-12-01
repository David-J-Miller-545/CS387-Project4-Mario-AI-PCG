# CS 387 Project 4: Search-Based Mario Level Generator

**Team:** Karan, Jack, David, Henry

Our generator builds a playable Super Mario Bros level with a constructive initializer, then improves it with hill climbing guided by a fitness function. The code is in `src/levelGenerators/teamKaranJackDavidHenry/`, and 20 generated levels are in `levels/teamKaranJackDavidHenry/`. See the project description document for the full technique write-up.

The original Mario AI Framework README follows below our section.

## Repository layout (our additions)

| Path | What it is |
|---|---|
| `src/GenerateLevel.java` | Entry point: generates the 20 levels, then has the A* agent play the last one |
| `src/levelGenerators/teamKaranJackDavidHenry/LevelGenerator.java` | The hill-climbing loop (implements the framework's `MarioLevelGenerator`) |
| `.../SegmentInitializer.java` | Seeded constructive generator for the starting level (ground, gaps, pipes, pyramids, blocks, enemies) |
| `.../FitnessScorer.java` | Fitness function: reachability check plus fairness, pacing, variety and density measures |
| `.../RndCntVariantGenerator.java` | Creates a random number of mutated neighbors per step |
| `.../BestNeighborSelector.java` | Keeps the best neighbor if it scores at least as well as the current level |
| `.../mutators/` | Mutation operators (add/remove/move/swap enemies, pipes and tiles) |
| `levels/teamKaranJackDavidHenry/lvl-1.txt` … `lvl-20.txt` | Our 20 generated levels, loadable by the framework |

## Setup

**Requirements:** Java 25 (JDK 25). No other libraries or build tools are needed. Everything uses the Java standard library.

> Java 25 is required, not just recommended. `RandomMutationMutator` assigns a field before calling `super(...)`. That is a "flexible constructor body," which is only standard in Java 25. Older JDKs fail to compile with *"call to super must be first statement in constructor."*

Check your version:

```bash
java -version    # should report 25
javac -version   # should report 25
```

**Option A: IntelliJ IDEA**

1. Open the repository folder as a project.
2. Go to *File → Project Structure → Project*. Set the SDK to a JDK 25 and the language level to 25.
3. Make sure `src` is marked as a *Sources Root*.
4. In each run configuration, set the working directory to the repository root. Level and image paths are relative to it.

**Option B: Command line (macOS / Linux)**

Run from the repository root:

```bash
mkdir -p out
javac -d out $(find src -name '*.java')
```

On Windows PowerShell, use:

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```

## How to run the generator

From the repository root, after compiling:

```bash
java -cp out GenerateLevel
```

This will:

1. Generate 20 levels (150 × 16 tiles each) and write them to `levels/teamKaranJackDavidHenry/lvl-1.txt` … `lvl-20.txt`. Existing files are overwritten.
2. Open a game window and have the Robin Baumgarten A* agent play the last generated level (`lvl-20`), then print the result.

**To play a generated level yourself:** in `src/PlayLevel.java`, change the level path to one of ours and switch to the human-play line:

```java
printResults(game.playGame(getLevel("./levels/teamKaranJackDavidHenry/lvl-1.txt"), 200, 0));
```

Controls: arrow keys to move, `S` to jump, `A` to run/fire.

**To watch the A\* agent play one of our levels:** keep the `runGame` line in `PlayLevel.java` and change its path to one of our levels.

**To use the generator from your own code:**

```java
MarioLevelGenerator generator = new LevelGenerator(
        new SegmentInitializer(seed),
        new FitnessScorer(),
        new BestNeighborSelector(seed + 300),
        variants,      // an RndCntVariantGenerator, see GenerateLevel.generate()
        30);           // hill-climbing iterations
String level = generator.getGeneratedLevel(new MarioLevelModel(150, 16), new MarioTimer(20_000));
```

## How to reproduce our experiments

Every random choice comes from a `Random` seeded from the level's seed. The same seed and the same code always give the same level, byte for byte.

**Settings used for the submitted levels (all set in `GenerateLevel.java`):**

| Setting | Value |
|---|---|
| Number of levels | 20 |
| Seed for level *i* | `387 + i` (so `lvl-1` uses seed 388, …, `lvl-20` uses seed 407) |
| Level size | 150 × 16 tiles |
| Hill-climbing iterations | 30 |
| Neighbors per iteration | 4–8 (random) |
| Mutators (one picked at random per neighbor) | add 1–3 enemies, add 1–2 pipes, remove 1–2 enemies, remove 1 pipe, swap the type of 1–2 enemies, swap the type of 1–3 tiles |
| Time limit per level | 20 s (generation normally finishes well under 1 s, so the iteration count decides when it stops) |
| Seed offsets | initializer `seed`, mutator choice `seed + 100`, neighbor count `seed + 200`, selector `seed + 300`, mutator internals `seed + 400` |

**Steps:**

1. Compile with JDK 25 (see *Setup*).
2. Run `java -cp out GenerateLevel`.
3. Check that the regenerated files match the committed ones:

   ```bash
   git status levels/teamKaranJackDavidHenry
   ```

   No changes means the levels were reproduced exactly.

**To generate more or different levels,** change `numLevels` or the seed formula (`387L + i`) in `GenerateLevel.main`. To change how hard the search works, change the iteration count (`30`) or the neighbor range (`4, 8`) in `GenerateLevel.generate`.

## Third-party code and libraries

- **Mario AI Framework, v0.8.0**, by Ahmed Khalifa ([amidos2006/Mario-AI-Framework](https://github.com/amidos2006/Mario-AI-Framework)). This is the game engine (`src/engine/`), the level file format and `MarioLevelModel`, and `PlayLevel.java` / `GenerateLevel.java`, which we modified. It is based on the original Mario AI Framework by Sergey Karakovskiy, Noor Shaker and Julian Togelius, which in turn is based on *Infinite Mario Bros* by Markus Persson.
- **Robin Baumgarten's A\* agent** (`src/agents/robinBaumgarten/`, included with the framework). We used it only to test that generated levels can be completed.
- **Game art** (`img/`, included with the framework). Mario and all graphical assets belong to Nintendo. The framework is for non-commercial research use and is not endorsed by Nintendo.
- **Unmodified framework content we did not use for generation:** the other agents in `src/agents/`, the other generators in `src/levelGenerators/` (notch, benWeber, linear, random, sampler), and the example levels in `levels/` other than ours.
- **Libraries:** none beyond the Java 25 standard library.

All code in `src/levelGenerators/teamKaranJackDavidHenry/` was written by our team.

---
