package levelGenerators.teamKaranJackDavidHenry.mutators;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import levelGenerators.teamKaranJackDavidHenry.LevelMutator;
import engine.core.MarioLevelModel;

/** Removes complete pipe structures. */
public class RemovePipesMutator extends CountMutator {
    public RemovePipesMutator(int min) {
        this(min, min);
    }

    public RemovePipesMutator(int min, int max) {
        super(min, max);
    }

    public RemovePipesMutator(Random rnd, int min, int max) {
        super(rnd, min, max);
    }

    @Override
    public void mutateLevel(MarioLevelModel model) {
        List<MutationUtils.Cell> pipeStarts = findPipeStarts(model);
        int removeCount = Math.min(count(), pipeStarts.size());

        for (int pipeIndex = 0; pipeIndex < removeCount; pipeIndex++) {
            MutationUtils.Cell pipeStart = pipeStarts.remove(
                    rnd.nextInt(pipeStarts.size()));
            int pipeHeight = getPipeHeight(model, pipeStart);

            if (pipeHeight > 0) {
                model.setRectangle(pipeStart.column, pipeStart.row, 2,
                        pipeHeight, MarioLevelModel.EMPTY);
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
}
