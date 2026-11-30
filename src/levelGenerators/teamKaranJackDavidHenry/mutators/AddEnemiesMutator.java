package levelGenerators.teamKaranJackDavidHenry.mutators;

import java.util.Random;

import levelGenerators.teamKaranJackDavidHenry.LevelMutator;
import engine.core.MarioLevelModel;

/** Adds a random count of enemies between the configured minimum and maximum. */
public class AddEnemiesMutator extends CountMutator {
    public AddEnemiesMutator(int min) {
        this(min, min);
    }

    public AddEnemiesMutator(int min, int max) {
        super(min, max);
    }

    public AddEnemiesMutator(Random rnd, int min, int max) {
        super(rnd, min, max);
    }

    @Override public void mutateLevel(MarioLevelModel model) {
        int enemyCount = count();
        char[] enemyTypes = MarioLevelModel.getEnemyCharacters();

        for (int enemyIndex = 0; enemyIndex < enemyCount; enemyIndex++) {
            char enemyType = enemyTypes[rnd.nextInt(enemyTypes.length)];
            MutationUtils.Cell destination = MutationUtils.randomEnemySpot(
                    model, rnd, enemyType);
            if (destination == null) {
                break;
            }
            model.setBlock(destination.column, destination.row, enemyType);
        }
    }
}
