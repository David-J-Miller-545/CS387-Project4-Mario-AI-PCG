package levelGenerators.teamKaranJackDavidHenry.mutators;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import engine.core.MarioLevelModel;

/** Shared helpers for grid-based level mutations. */
final class MutationUtils {
    private MutationUtils() {
    }

    static final class Cell {
        final int column;
        final int row;

        Cell(int column, int row) {
            this.column = column;
            this.row = row;
        }
    }

    static int count(Random rnd, int min, int max) {
        if (min < 0 || max < min) {
            throw new IllegalArgumentException("Require 0 <= min <= max");
        }
        return min + rnd.nextInt(max - min + 1);
    }

    static boolean isEnemy(char tileType) {
        for (char enemy : MarioLevelModel.getEnemyCharacters()) {
            if (enemy == tileType) {
                return true;
            }
        }
        return false;
    }

    static boolean isPipe(char tileType) {
        return tileType == MarioLevelModel.PIPE || tileType == MarioLevelModel.PIPE_FLOWER;
    }

    static boolean isMovableTile(char tileType) {
        return tileType != MarioLevelModel.EMPTY && tileType != MarioLevelModel.GROUND
                && tileType != MarioLevelModel.MARIO_START && tileType != MarioLevelModel.MARIO_EXIT
                && !isEnemy(tileType) && !isPipe(tileType);
    }

    static List<Cell> cells(MarioLevelModel model, int minimumX, int maximumX,
                            int minimumY, int maximumY, int cellKind) {
        List<Cell> result = new ArrayList<Cell>();
        for (int tileX = Math.max(0, minimumX);
             tileX <= Math.min(model.getWidth() - 1, maximumX); tileX++) {
            for (int tileY = Math.max(0, minimumY);
                 tileY <= Math.min(model.getHeight() - 1, maximumY); tileY++) {
                char tileType = model.getBlock(tileX, tileY);
                if ((cellKind == 0 && isEnemy(tileType))
                        || (cellKind == 1 && isMovableTile(tileType))
                        || (cellKind == 2 && isPipe(tileType))) {
                    result.add(new Cell(tileX, tileY));
                }
            }
        }
        return result;
    }

    static List<Cell> all(MarioLevelModel model, int cellKind) {
        return cells(model, 0, model.getWidth() - 1, 0, model.getHeight() - 1, cellKind);
    }

    static boolean supported(MarioLevelModel model, int tileX, int tileY) {
        if (tileY + 1 >= model.getHeight()) {
            return false;
        }
        char tileBelow = model.getBlock(tileX, tileY + 1);
        for (char solid : MarioLevelModel.getBlockTiles()) {
            if (solid == tileBelow) {
                return true;
            }
        }
        return false;
    }

    static boolean enemySpot(MarioLevelModel model, int tileX, int tileY, char enemyType) {
        if (model.getBlock(tileX, tileY) != MarioLevelModel.EMPTY) {
            return false;
        }
        boolean isWingedEnemy = enemyType == MarioLevelModel.GOOMBA_WINGED
                || enemyType == MarioLevelModel.RED_KOOPA_WINGED
                || enemyType == MarioLevelModel.GREEN_KOOPA_WINGED
                || enemyType == MarioLevelModel.SPIKY_WINGED;
        return isWingedEnemy || supported(model, tileX, tileY);
    }

    static Cell randomEnemySpot(MarioLevelModel model, Random rnd, char enemyType) {
        List<Cell> candidates = new ArrayList<Cell>();
        for (int tileX = 0; tileX < model.getWidth(); tileX++) {
            for (int tileY = 0; tileY < model.getHeight(); tileY++) {
                if (enemySpot(model, tileX, tileY, enemyType)) {
                    candidates.add(new Cell(tileX, tileY));
                }
            }
        }
        return candidates.isEmpty() ? null : candidates.get(rnd.nextInt(candidates.size()));
    }

    static char randomEnemy(Random rnd, boolean randomizeType, char oldType) {
        if (!randomizeType) {
            return oldType;
        }
        char[] types = MarioLevelModel.getEnemyCharacters();
        char newType = types[rnd.nextInt(types.length)];
        if (newType == oldType) {
            return types[(rnd.nextInt(types.length - 1) + 1) % types.length];
        }
        return newType;
    }

    static char randomTile(Random rnd, boolean randomizeType, char oldType) {
        if (!randomizeType) {
            return oldType;
        }
        char[] types = {MarioLevelModel.PYRAMID_BLOCK, MarioLevelModel.NORMAL_BRICK,
                MarioLevelModel.COIN_BRICK, MarioLevelModel.LIFE_BRICK, MarioLevelModel.SPECIAL_BRICK,
                MarioLevelModel.SPECIAL_QUESTION_BLOCK, MarioLevelModel.COIN_QUESTION_BLOCK,
                MarioLevelModel.COIN_HIDDEN_BLOCK, MarioLevelModel.LIFE_HIDDEN_BLOCK,
                MarioLevelModel.USED_BLOCK, MarioLevelModel.COIN, MarioLevelModel.PLATFORM};
        char newType = types[rnd.nextInt(types.length)];
        if (newType == oldType) {
            return types[(rnd.nextInt(types.length - 1) + 1) % types.length];
        }
        return newType;
    }

    static int[] floorRange(MarioLevelModel model) {
        for (int tileY = model.getHeight() - 1; tileY >= 0; tileY--) {
            for (int tileX = 0; tileX < model.getWidth(); tileX++) {
                if (model.getBlock(tileX, tileY) == MarioLevelModel.GROUND) {
                    return new int[]{tileY, tileX};
                }
            }
        }
        return new int[]{model.getHeight() - 1, 0};
    }
}
