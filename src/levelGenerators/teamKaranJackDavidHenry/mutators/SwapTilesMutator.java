package levelGenerators.teamKaranJackDavidHenry.mutators;

import java.util.List;
import java.util.Random;

import levelGenerators.teamKaranJackDavidHenry.LevelMutator;
import engine.core.MarioLevelModel;

/** Changes types of a random subset of movable individual tiles. */
public class SwapTilesMutator extends CountMutator {
    private final boolean randomizeType;
    public SwapTilesMutator(int min) {
        this(min, min, true);
    }

    public SwapTilesMutator(int min, int max) {
        this(min, max, true);
    }

    public SwapTilesMutator(int min, int max, boolean randomizeType) {
        super(min, max);
        this.randomizeType = randomizeType;
    }

    public SwapTilesMutator(Random rnd, int min, int max,
                            boolean randomizeType) {
        super(rnd, min, max);
        this.randomizeType = randomizeType;
    }

    @Override public void mutateLevel(MarioLevelModel model) {
        List<MutationUtils.Cell> movableTiles = MutationUtils.all(model, 1);
        int swapCount = Math.min(count(), movableTiles.size());

        for (int tileIndex = 0; tileIndex < swapCount; tileIndex++) {
            MutationUtils.Cell cell = movableTiles.remove(
                    rnd.nextInt(movableTiles.size()));
            char oldType = model.getBlock(cell.column, cell.row);
            char newType = MutationUtils.randomTile(rnd, randomizeType, oldType);
            model.setBlock(cell.column, cell.row, newType);
        }
    }
}
