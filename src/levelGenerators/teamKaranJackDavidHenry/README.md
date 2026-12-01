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
segements. The level creates a two row ground-floor and flat 8 column zones that hold the start and ending flag. The segements are 30% flat land, 
15% gaps, 15% pipes, 10 % pyramids, and 15% blocks with 15% enemies. We built the initializer with the idea that every starting level is playable
and can be reproduced. The placement of gaps, pyramids, pipes, etc are placed based on Marios capabilities to make them playable, while we set the 
seed for each run to make sure that it can be reproduced. 

### Selection

We use hill climbing. Each iteration makes 4 to 8 neighbors of the current level. Each neighbor gets one random mutation. The fitness scorer then scores them.

`BestNeighborSelector` picks the neighbor with the highest score. Ties are broken at random with a seeded generator. If the best neighbor scores lower, we keep the current level. If it scores the same, we move to it. This keeps the search from getting stuck on flat spots.

The loop stops after 30 iterations or 20 seconds. The last level is our output.



