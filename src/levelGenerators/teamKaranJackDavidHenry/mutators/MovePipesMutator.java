package levelGenerators.teamKaranJackDavidHenry.mutators;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import levelGenerators.teamKaranJackDavidHenry.LevelMutator;
import engine.core.MarioLevelModel;

/** Moves complete 2-cell-wide pipe structures to clear ground locations. */
public class MovePipesMutator extends CountMutator {
    public MovePipesMutator(int min) {
        this(min, min);
    }

    public MovePipesMutator(int min, int max) {
        super(min, max);
    }

    public MovePipesMutator(Random rnd, int min, int max) {
        super(rnd, min, max);
    }

    @Override
    public void mutateLevel(MarioLevelModel model) {
        List<MutationUtils.Cell> pipeStarts = findPipeStarts(model);
        int moveCount = Math.min(count(), pipeStarts.size());
        int groundRow = MutationUtils.floorRange(model)[0];

        for (int pipeIndex = 0; pipeIndex < moveCount; pipeIndex++) {
            MutationUtils.Cell pipeStart = pipeStarts.remove(
                    rnd.nextInt(pipeStarts.size()));
            char pipeType = model.getBlock(pipeStart.column, pipeStart.row);
            int pipeHeight = getPipeHeight(model, pipeStart);

            if (pipeHeight == 0) {
                continue;
            }

            model.setRectangle(pipeStart.column, pipeStart.row, 2, pipeHeight, MarioLevelModel.EMPTY);
            List<Integer> destinations = findDestinations(model, pipeStart, groundRow, pipeHeight);

            if (destinations.isEmpty()) {
                model.setRectangle(pipeStart.column, pipeStart.row, 2, pipeHeight, pipeType);
            } else {
                int destinationColumn = destinations.get(
                        rnd.nextInt(destinations.size()));
                model.setRectangle(destinationColumn, groundRow - pipeHeight, 2,
                        pipeHeight, pipeType);
            }
        }
    }

    private List<MutationUtils.Cell> findPipeStarts(MarioLevelModel model) {
        List<MutationUtils.Cell> starts = new ArrayList<MutationUtils.Cell>();
        for (int tileX = 0; tileX < model.getWidth() - 1; tileX++) {
            for (int tileY = 0; tileY < model.getHeight(); tileY++) {
                boolean isTop = tileY == 0
                        || !MutationUtils.isPipe(model.getBlock(tileX, tileY - 1));
                if (MutationUtils.isPipe(model.getBlock(tileX, tileY)) && isTop) {
                    starts.add(new MutationUtils.Cell(tileX, tileY));
                }
            }
        }
        return starts;
    }

    private int getPipeHeight(MarioLevelModel model, MutationUtils.Cell pipeStart) {
        int pipeHeight = 0;
        while (pipeStart.row + pipeHeight < model.getHeight()
                && MutationUtils.isPipe(model.getBlock(pipeStart.column, pipeStart.row + pipeHeight))
                && MutationUtils.isPipe(model.getBlock(pipeStart.column + 1,
                        pipeStart.row + pipeHeight))) {
            pipeHeight++;
        }
        return pipeHeight;
    }

    private List<Integer> findDestinations(MarioLevelModel model, MutationUtils.Cell originalStart,
                                           int groundRow, int pipeHeight) {
        List<Integer> destinations = new ArrayList<Integer>();
        for (int pipeColumn = 1; pipeColumn < model.getWidth() - 1; pipeColumn++) {
            if (pipeColumn == originalStart.column
                    || model.getBlock(pipeColumn, groundRow) != MarioLevelModel.GROUND
                    || model.getBlock(pipeColumn + 1, groundRow) != MarioLevelModel.GROUND) {
                continue;
            }

            boolean clear = true;
            for (int pipeColumnOffset = 0; pipeColumnOffset < 2; pipeColumnOffset++) {
                for (int tileRow = groundRow - pipeHeight; tileRow < groundRow; tileRow++) {
                    if (model.getBlock(pipeColumn + pipeColumnOffset, tileRow) != MarioLevelModel.EMPTY) {
                        clear = false;
                    }
                }
            }

            if (clear) {
                destinations.add(pipeColumn);
            }
        }
        return destinations;
    }
}
