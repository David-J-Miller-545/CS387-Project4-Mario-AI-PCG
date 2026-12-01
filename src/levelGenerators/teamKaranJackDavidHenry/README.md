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



