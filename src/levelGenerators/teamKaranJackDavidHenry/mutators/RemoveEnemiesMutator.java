package levelGenerators.teamKaranJackDavidHenry.mutators;

import java.util.List;
import java.util.Random;

import levelGenerators.teamKaranJackDavidHenry.LevelMutator;
import engine.core.MarioLevelModel;

/** Removes a random count of enemies between the configured minimum and maximum. */
public class RemoveEnemiesMutator extends CountMutator {
    public RemoveEnemiesMutator(int min) {
        this(min, min);
    }

    public RemoveEnemiesMutator(int min, int max) {
        super(min, max);
    }

    public RemoveEnemiesMutator(Random rnd, int min, int max) {
        super(rnd, min, max);
    }

    @Override
    public void mutateLevel(MarioLevelModel model) {
        List<MutationUtils.Cell> enemies = MutationUtils.all(model, 0);
        int removeCount = Math.min(count(), enemies.size());

        for (int enemyIndex = 0; enemyIndex < removeCount; enemyIndex++) {
            MutationUtils.Cell cell = enemies.remove(rnd.nextInt(enemies.size()));
            model.setBlock(cell.column, cell.row, MarioLevelModel.EMPTY);
        }
    }
}
