package levelGenerators.teamKaranJackDavidHenry.mutators;

import java.util.List;
import java.util.Random;

import levelGenerators.teamKaranJackDavidHenry.LevelMutator;
import engine.core.MarioLevelModel;

/** Changes the types of a random subset of enemies. */
public class SwapEnemiesMutator extends CountMutator {
    private final boolean randomizeType;
    public SwapEnemiesMutator(int min) {
        this(min, min, true);
    }

    public SwapEnemiesMutator(int min, int max) {
        this(min, max, true);
    }

    public SwapEnemiesMutator(int min, int max, boolean randomizeType) {
        super(min, max);
        this.randomizeType = randomizeType;
    }

    public SwapEnemiesMutator(Random rnd, int min, int max,
                              boolean randomizeType) {
        super(rnd, min, max);
        this.randomizeType = randomizeType;
    }

    @Override public void mutateLevel(MarioLevelModel model) {
        List<MutationUtils.Cell> enemyCells = MutationUtils.all(model, 0);
        int swapCount = Math.min(count(), enemyCells.size());

        for (int enemyIndex = 0; enemyIndex < swapCount; enemyIndex++) {
            MutationUtils.Cell cell = enemyCells.remove(
                    rnd.nextInt(enemyCells.size()));
            char oldType = model.getBlock(cell.column, cell.row);
            char newType = MutationUtils.randomEnemy(rnd, randomizeType, oldType);
            model.setBlock(cell.column, cell.row, newType);
        }
    }
}
