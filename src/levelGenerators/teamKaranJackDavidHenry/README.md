## Setup

**Requirements:** Java 25 (JDK 25). No external libraries or build tools were used

## How to run the generator

Run main in GenerateLevel, as we updated our code generate the 20 levels. This generates the 20 levels and writes them
to 'levels/teamKaranJackDavidHenry' folder.

To play levels, run main in PlayLevel with the updated path (ex: './levels/teamKaranJackDavidHenry/lvl-1.txt)
This will default to using the Robin Baumgarten A* agent, but it can be changed in the first argument of game.runGame().

## How to reproduce our experiments

The settings for our submitted levels generated to reproduce our generation:

| Setting                                      | Value                                                                                                                              |
|----------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------|
| seeding                                      | 387 + i                                                                       |
| Level size                                   | 150 × 16 tiles                                                                                                                     |
| Hill-climbing iterations                     | 30                                                                                                                                 |
| Neighbors per iteration                      | 4–8 (random)                                                                                                                       |
| Mutators (one picked at random per neighbor) | add 1–3 enemies, add 1–2 pipes, remove 1–2 enemies, remove 1 pipe, swap the type of 1–2 enemies, swap the type of 1–3 tiles        |
| Time limit per level                         | 20 s                                                                                                                               |
| Seeding offsets                              | initializer seed, mutator choice is seed + 100, neighbor count is seed + 200, selector is seed + 300, mutator internals is seed + 400 |

## How the generator works

### Initialization

For the initializer, we created the LevelInitializer subclass SegementInitializer, which builds the starting level the search improves.
Based on the searched-based PCG, we start from a complete design and improve it in pieces. It builds the whole 150x16 tile level from short column
segements. The level creates a two row ground-floor and flat 8 column zones that hold the start and ending flag. The segements are 30% flat land, 15% gaps, 15% pipes, 10% stairs, and 15% blocks with 15% enemies. We built the initializer with the idea that every starting level is playable
and can be reproduced. The placement of gaps, pyramids, pipes, etc are placed based on Marios capabilities to make them playable, while we set the  seed for each run to make sure that it can be reproduced. 

### Scoring
We implemented the fitness function as FitnessScorer which is a child class of LevelScorer that assigns each candidate level a score between 0 and 1. 
It first checks the playability by running a BFS over standable tiles, using a conservative jump limit and seeing if Mario is able to get from the start to the exit
Levels with no start or exit get a 0, levels that can't be completed always score under 0.5. Playable levels score between 0.5 and 1 using a weighted sum of six measurements
30% fairness
20% pacing
20% variety
10% target gap
10% enemy density
10% reward density
Fairness penalizes enemies spawning near the spawn pooint or on gap landing zones, tight enemy clusters, malformed pipes or misplaced tiles. 
Pacing compares the challenge in each 10-column section with a target that ramps from easy to hard.
Variety counts the distinct feature combinations across sections.

### Selection

We use hill climbing. Each iteration makes 4 to 8 neighbors of the current level. Each neighbor gets one random mutation. The fitness scorer then scores them.

`BestNeighborSelector` picks the neighbor with the highest score. Ties are broken at random with a seeded generator. If the best neighbor scores lower, we keep the current level. If it scores the same, we move to it. This keeps the search from getting stuck on flat spots.

The loop stops after 30 iterations or 20 seconds. The last level is our output.

## Variation / Mutation

One of the most important parts of our hill climbing approach is the function which mutates a level. The generation of a level's variants is what allows the **Scoring** and **Selection** to converge to an ideal procedurally generated level. In this specific project the variant generation was broken up into two separate parts. The first part is the `LevelVariantGenerator` which utilizes the second part which is the `LevelMutator`.

The heart of how this project mutates levels is found inside the `LevelMutator` and its concrete implementations. The `LevelMutator` has one key function; `mutateLevel`, which takes a `MarioLevelModel` (which contains the current level) and modifies it in place. The goal is that after `mutateLevel` runs the level contained within the `MarioLevelModel` is different than it was initially. Most of the concrete implementations of the `LevelMutator` are variants of adding, moving, removing, or swapping entities such as enemies, pipes, and tiles. One distinct concrete implementation is the `RandomMutationMutator` which is initialized with a list of `LevelMutator`s. This is because the implementation of `mutateLevel` for that class selects a random mutator from the provided list and passes the `MarioLevelModel` to that mutator's `mutateLevel`.

The orchestrator of the `LevelMutator` is the `LevelVariantGenerator`. In concept, it is passed one `LevelMutator` upon initialization which it then intended to be used inside of concrete implementations of its `generateVariants` function to return a list of `LevelCandidate`s (a data structure which contains the `MarioLevelModel` and some `double score`). The only current concrete implementation of the `LevelVariantGenerator` is the `RndCntVariantGenerator` whose constructor takes `minMutations` and/or `maxMutations` integers which define a range of how many neighbors should be generated as a result of `generateVariants`.

The power of the current implementations of each the `LevelMutator` and the `LevelVariantGenerator` can prove to be very powerful. For instance can create a `LevelGenerator` with a `RndCntVariantGenerator` with a `RandomMutationMutator` which has a list of eligible `LevelMutator`s. This allows the `RndCntVariantGenerator` to create some number of neighbors of the same level all impacts each one with the possibility of having a different mutation.


