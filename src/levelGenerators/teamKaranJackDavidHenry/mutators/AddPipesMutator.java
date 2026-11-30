package levelGenerators.teamKaranJackDavidHenry.mutators;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import levelGenerators.teamKaranJackDavidHenry.LevelMutator;
import engine.core.MarioLevelModel;

/** Adds 2-cell-wide pipes of random height on clear ground. */
public class AddPipesMutator extends CountMutator {
    public AddPipesMutator(int min) {
        this(min, min);
    }

    public AddPipesMutator(int min, int max) {
        super(min, max);
    }

    public AddPipesMutator(Random rnd, int min, int max) {
        super(rnd, min, max);
    }

    @Override
    public void mutateLevel(MarioLevelModel model) {
        int pipeCount = count();

        for (int pipeIndex = 0; pipeIndex < pipeCount; pipeIndex++) {
            int groundRow = MutationUtils.floorRange(model)[0];
            List<MutationUtils.Cell> starts = new ArrayList<MutationUtils.Cell>();
            int maxPipeHeight = Math.max(1, Math.min(4, groundRow - 1));

            for (int pipeColumn = 1; pipeColumn < model.getWidth() - 1; pipeColumn++) {
                if (model.getBlock(pipeColumn, groundRow) != MarioLevelModel.GROUND
                        || model.getBlock(pipeColumn + 1, groundRow) != MarioLevelModel.GROUND) {
                    continue;
                }

                boolean clear = true;
                for (int pipeColumnOffset = 0; pipeColumnOffset < 2; pipeColumnOffset++) {
                    for (int tileRow = groundRow - maxPipeHeight; tileRow < groundRow; tileRow++) {
                        if (model.getBlock(pipeColumn + pipeColumnOffset, tileRow) != MarioLevelModel.EMPTY) {
                            clear = false;
                        }
                    }
                }

                if (clear) {
                    starts.add(new MutationUtils.Cell(pipeColumn, 0));
                }
            }

            if (starts.isEmpty()) {
                break;
            }

            MutationUtils.Cell pipeStart = starts.get(
                    rnd.nextInt(starts.size()));
            int pipeHeight = 1 + rnd.nextInt(maxPipeHeight);
            model.setRectangle(pipeStart.column, groundRow - pipeHeight, 2,
                    pipeHeight, MarioLevelModel.PIPE);
        }
    }
}
