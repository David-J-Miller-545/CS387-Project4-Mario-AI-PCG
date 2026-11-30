package levelGenerators.teamKaranJackDavidHenry.mutators;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import levelGenerators.teamKaranJackDavidHenry.LevelMutator;
import engine.core.MarioLevelModel;

/** Relocates a random subset of individual non-ground, non-pipe tiles. */
public class MoveTilesMutator extends CountMutator {
    public MoveTilesMutator(int min) {
        this(min, min);
    }

    public MoveTilesMutator(int min, int max) {
        super(min, max);
    }

    public MoveTilesMutator(Random rnd, int min, int max) {
        super(rnd, min, max);
    }

    @Override public void mutateLevel(MarioLevelModel model) {
        List<MutationUtils.Cell> movableTiles = MutationUtils.all(model, 1);
        int moveCount = Math.min(count(), movableTiles.size());

        for (int tileIndex = 0; tileIndex < moveCount; tileIndex++) {
            MutationUtils.Cell source = movableTiles.remove(
                    rnd.nextInt(movableTiles.size()));
            char tileType = model.getBlock(source.column, source.row);
            model.setBlock(source.column, source.row, MarioLevelModel.EMPTY);
            List<MutationUtils.Cell> emptyCells = new ArrayList<MutationUtils.Cell>();

            for (int tileX = 0; tileX < model.getWidth(); tileX++) {
                for (int tileY = 0; tileY < model.getHeight(); tileY++) {
                    if (model.getBlock(tileX, tileY) == MarioLevelModel.EMPTY) {
                        emptyCells.add(new MutationUtils.Cell(tileX, tileY));
                    }
                }
            }

            if (emptyCells.isEmpty()) {
                model.setBlock(source.column, source.row, tileType);
            } else {
                MutationUtils.Cell destination = emptyCells.get(
                        rnd.nextInt(emptyCells.size()));
                model.setBlock(destination.column, destination.row, tileType);
            }
        }
    }
}
