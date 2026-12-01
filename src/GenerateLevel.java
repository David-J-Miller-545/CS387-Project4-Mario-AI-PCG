import engine.core.MarioGame;
import engine.core.MarioLevelGenerator;
import engine.core.MarioLevelModel;
import engine.core.MarioResult;
import engine.core.MarioTimer;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import levelGenerators.teamKaranJackDavidHenry.BestNeighborSelector;
import levelGenerators.teamKaranJackDavidHenry.FitnessScorer;
import levelGenerators.teamKaranJackDavidHenry.LevelGenerator;
import levelGenerators.teamKaranJackDavidHenry.LevelMutator;
import levelGenerators.teamKaranJackDavidHenry.LevelVariantGenerator;
import levelGenerators.teamKaranJackDavidHenry.RndCntVariantGenerator;
import levelGenerators.teamKaranJackDavidHenry.SegmentInitializer;
import levelGenerators.teamKaranJackDavidHenry.mutators.AddEnemiesMutator;
import levelGenerators.teamKaranJackDavidHenry.mutators.AddPipesMutator;
import levelGenerators.teamKaranJackDavidHenry.mutators.RandomMutationMutator;
import levelGenerators.teamKaranJackDavidHenry.mutators.RemoveEnemiesMutator;
import levelGenerators.teamKaranJackDavidHenry.mutators.RemovePipesMutator;
import levelGenerators.teamKaranJackDavidHenry.mutators.SwapEnemiesMutator;
import levelGenerators.teamKaranJackDavidHenry.mutators.SwapTilesMutator;

public class GenerateLevel {
    public static void printResults(MarioResult result) {
        System.out.println("****************************************************************");
        System.out.println("Game Status: " + result.getGameStatus().toString() +
                " Percentage Completion: " + result.getCompletionPercentage());
        System.out.println("Lives: " + result.getCurrentLives() + " Coins: " + result.getCurrentCoins() +
                " Remaining Time: " + (int) Math.ceil(result.getRemainingTime() / 1000f));
        System.out.println("Mario State: " + result.getMarioMode() +
                " (Mushrooms: " + result.getNumCollectedMushrooms() + " Fire Flowers: " + result.getNumCollectedFireflower() + ")");
        System.out.println("Total Kills: " + result.getKillsTotal() + " (Stomps: " + result.getKillsByStomp() +
                " Fireballs: " + result.getKillsByFire() + " Shells: " + result.getKillsByShell() +
                " Falls: " + result.getKillsByFall() + ")");
        System.out.println("Bricks: " + result.getNumDestroyedBricks() + " Jumps: " + result.getNumJumps() +
                " Max X Jump: " + result.getMaxXJump() + " Max Air Time: " + result.getMaxJumpAirTime());
        System.out.println("****************************************************************");
    }

    public static void main(String[] args) {
        Path root = Path.of("levels", "teamKaranJackDavidHenry");

        String latestLevel = "";
        int latestLevelNum = 1;
        int numLevels = 20;

        try {
            Files.createDirectories(root);

            for (int i = 1; i <= numLevels; i++) {
                latestLevelNum = i;

                long seed = 387L + i;

                latestLevel = generate(seed);

                Path output = root.resolve(
                        String.format("lvl-%d.txt", i)
                );

                Files.writeString(
                        output,
                        latestLevel,
                        StandardCharsets.UTF_8
                );

                System.out.println("Generated " + output);
            }

            System.out.println("Successfully generated " + String.format("%d", numLevels) + " levels in " + root);

        } catch (IOException e) {
            throw new RuntimeException("Could not write levels", e);
        }

        if (latestLevel != "") {
            MarioGame game = new MarioGame();
            System.out.println("Now playing the newly generated level " + String.format("%d", numLevels));
            printResults(game.runGame(new agents.robinBaumgarten.Agent(), latestLevel, 20, 0, true));
        }
    }

    private static String generate(long seed) {
        List<LevelMutator> mutations = new ArrayList<>();

        mutations.add(new AddEnemiesMutator(1, 3));
        mutations.add(new AddPipesMutator(1, 2));
        mutations.add(new RemoveEnemiesMutator(1, 2));
        mutations.add(new RemovePipesMutator(1));
        mutations.add(new SwapEnemiesMutator(1, 2));
        mutations.add(new SwapTilesMutator(1, 3));

        LevelMutator mutator = new RandomMutationMutator(
                new Random(seed + 100),
                mutations
        );

        LevelVariantGenerator variants =
                new RndCntVariantGenerator(
                        mutator,
                        4,
                        8,
                        new Random(seed + 200)
                );

        MarioLevelGenerator generator = new LevelGenerator(
                new SegmentInitializer(seed),
                new FitnessScorer(),
                new BestNeighborSelector(seed + 300),
                variants,
                30
        );

        MarioLevelModel model = new MarioLevelModel(150, 16);

        return generator.getGeneratedLevel(
                model,
                new MarioTimer(20_000)
        );
    }
}
