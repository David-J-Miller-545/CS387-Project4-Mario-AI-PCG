package levelGenerators.teamKaranJackDavidHenry;

import java.util.Random;

import engine.core.MarioLevelModel;

public class SegmentInitializer extends LevelInitializer {
	private static final int START_ZONE = 8, END_ZONE = 8, MAX_GAP = 4, MAX_STEP = 4, MAX_SEGMENT_WIDTH = 9;

	public SegmentInitializer(long seed) {
		super(new Random(seed));
	}

	public SegmentInitializer(Random rnd) {
		super(rnd);
	}

	@Override
	public void initializeLevel(MarioLevelModel model) {
		int w = model.getWidth(), h = model.getHeight(), groundY = h - 2;
		model.clearMap();
		model.setRectangle(0, groundY, w, 2, MarioLevelModel.GROUND);

		int x = START_ZONE;
		while (x < w - END_ZONE) {
			x = placeSegment(model, x, groundY, w - END_ZONE); // returns next free x
		}
		model.setBlock(2, groundY - 1, MarioLevelModel.MARIO_START);
		model.setBlock(w - 3, groundY - 1, MarioLevelModel.MARIO_EXIT);
	}

	private int placeSegment(MarioLevelModel m, int x, int groundY, int limit) {
		// Not enough room for any segment: leave the rest flat.
		if (limit - x < MAX_SEGMENT_WIDTH) {
			return limit;
		}

		int roll = rnd.nextInt(100);
		if (roll < 30) {
			return placeFlat(x);
		}
		if (roll < 45) {
			return placeGap(m, x, groundY);
		}
		if (roll < 60) {
			return placePipe(m, x, groundY);
		}
		if (roll < 70) {
			return placePyramid(m, x, groundY);
		}
		if (roll < 85) {
			return placeBlocks(m, x, groundY);
		}
		return placeEnemies(m, x, groundY);
	}

	private int placeFlat(int x) {
		return x + 3 + rnd.nextInt(4);
	}

	private int placeGap(MarioLevelModel m, int x, int groundY) {
		int gw = 2 + rnd.nextInt(MAX_GAP - 1);
		m.setRectangle(x, groundY, gw, 2, MarioLevelModel.EMPTY);
		return x + gw + 2;
	}

	private int placePipe(MarioLevelModel m, int x, int groundY) {
		int ph = 2 + rnd.nextInt(MAX_STEP - 1);
		m.setRectangle(x + 1, groundY - ph, 2, ph, MarioLevelModel.PIPE);
		return x + 4;
	}

	private int placePyramid(MarioLevelModel m, int x, int groundY) {
		int sh = 2 + rnd.nextInt(MAX_STEP - 1);
		for (int i = 0; i < sh; i++) {
			int up = i + 1;
			int down = sh - i;
			m.setRectangle(x + i, groundY - up, 1, up, MarioLevelModel.PYRAMID_BLOCK);
			m.setRectangle(x + sh + i, groundY - down, 1, down, MarioLevelModel.PYRAMID_BLOCK);
		}
		return x + 2 * sh + 1;
	}

	private int placeBlocks(MarioLevelModel m, int x, int groundY) {
		int bw = 3 + rnd.nextInt(3);
		int y = groundY - 4;
		for (int i = 0; i < bw; i++) {
			int r = rnd.nextInt(10);
			char c = r < 5 ? MarioLevelModel.NORMAL_BRICK
					: r < 8 ? MarioLevelModel.COIN_QUESTION_BLOCK
							: r < 9 ? MarioLevelModel.SPECIAL_QUESTION_BLOCK : MarioLevelModel.COIN_BRICK;
			m.setBlock(x + 1 + i, y, c);
		}
		return x + bw + 2;
	}

	private int placeEnemies(MarioLevelModel m, int x, int groundY) {
		int count = 1 + rnd.nextInt(2);
		for (int i = 0; i < count; i++) {
			char e = rnd.nextInt(3) == 0 ? MarioLevelModel.GREEN_KOOPA : MarioLevelModel.GOOMBA;
			m.setBlock(x + 1 + 2 * i, groundY - 1, e);
		}
		return x + 5;
	}
}
