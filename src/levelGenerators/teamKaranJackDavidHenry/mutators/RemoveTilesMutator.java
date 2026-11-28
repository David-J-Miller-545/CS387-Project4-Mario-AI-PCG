package levelGenerators.teamKaranJackDavidHenry.mutators;

import java.util.List;
import java.util.Random;

import levelGenerators.teamKaranJackDavidHenry.LevelMutator;
import engine.core.MarioLevelModel;

/** Removes a random count of movable tiles between the configured minimum and maximum. */
public class RemoveTilesMutator extends CountMutator {
    public RemoveTilesMutator(int min) {
        this(min, min);
    }

    public RemoveTilesMutator(int min, int max) {
        super(min, max);
    }

    public RemoveTilesMutator(Random rnd, int min, int max) {
        super(rnd, min, max);
    }

    @Override
    public void mutateLevel(MarioLevelModel model) {
        List<MutationUtils.Cell> tiles = MutationUtils.all(model, 1);
        int removeCount = Math.min(count(), tiles.size());

        for (int tileIndex = 0; tileIndex < removeCount; tileIndex++) {
            MutationUtils.Cell cell = tiles.remove(rnd.nextInt(tiles.size()));
            model.setBlock(cell.column, cell.row, MarioLevelModel.EMPTY);
        }
    }
}
