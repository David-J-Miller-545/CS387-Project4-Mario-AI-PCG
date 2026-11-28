package levelGenerators.teamKaranJackDavidHenry.mutators;

import java.util.List;
import java.util.Random;

import levelGenerators.teamKaranJackDavidHenry.LevelMutator;
import engine.core.MarioLevelModel;

/** Moves a random subset of enemies to valid random locations. */
public class MoveEnemiesMutator extends CountMutator {
    public MoveEnemiesMutator(int min) {
        this(min, min);
    }

    public MoveEnemiesMutator(int min, int max) {
        super(min, max);
    }

    public MoveEnemiesMutator(Random rnd, int min, int max) {
        super(rnd, min, max);
    }

    @Override public void mutateLevel(MarioLevelModel model) {
        List<MutationUtils.Cell> enemyCells = MutationUtils.all(model, 0);
        int moveCount = Math.min(count(), enemyCells.size());

        for (int enemyIndex = 0; enemyIndex < moveCount; enemyIndex++) {
            MutationUtils.Cell source = enemyCells.remove(
                    rnd.nextInt(enemyCells.size()));
            char enemyType = model.getBlock(source.column, source.row);
            model.setBlock(source.column, source.row, MarioLevelModel.EMPTY);
            MutationUtils.Cell destination = MutationUtils.randomEnemySpot(
                    model, rnd, enemyType);
            if (destination == null) {
                model.setBlock(source.column, source.row, enemyType);
            } else {
                model.setBlock(destination.column, destination.row, enemyType);
            }
        }
    }
}
