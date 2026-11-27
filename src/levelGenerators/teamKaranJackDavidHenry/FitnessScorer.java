package levelGenerators.teamKaranJackDavidHenry;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

import engine.core.MarioLevelModel;

public class FitnessScorer extends LevelScorer {
	private static final int MAX_RISE = 4, MAX_DX = 5, MAX_DX_HIGH = 4, MAX_DX_DROP = 6;
	private static final int WINDOW = 10, SAFE_START = 8, LANDING_ZONE = 2;
	private static final double TARGET_GAPS = 3, TARGET_ENEMIES = 8, TARGET_REWARDS = 10;
	private static final double W_FAIR = 0.30, W_PACING = 0.20, W_VARIETY = 0.20, W_GAPS = 0.10, W_ENEMIES = 0.10,
			W_REWARDS = 0.10;

	private static double closeness(double value, double target) {
		return Math.max(0, 1 - Math.abs(value - target) / target);
	}

	private static boolean isSolid(char c) {
		for (char b : MarioLevelModel.getBlockTiles()) {
			if (b == c) {
				return true;
			}
		}
		return false;
	}

	private static boolean isReward(char c) {
		for (char t : MarioLevelModel.getCollectablesTiles()) {
			if (t == c) {
				return true;
			}
		}
		return false;
	}

	private static boolean isGroundEnemy(char c) {
		for (char e : MarioLevelModel.getEnemyCharacters(false)) {
			if (c == e) {
				return true;
			}
		}
		return false;
	}

	private static int[] find(MarioLevelModel m, char tile) {
		for (int x = 0; x < m.getWidth(); x++) {
			for (int y = 0; y < m.getHeight(); y++) {
				if (m.getBlock(x, y) == tile) {
					return new int[] { x, y };
				}
			}
		}
		return null;
	}

	@Override
	public double scoreLevel(MarioLevelModel model) {
		return evaluate(model).score;
	}

	public Report evaluate(MarioLevelModel m) {
		Report r = new Report();
		int[] start = find(m, MarioLevelModel.MARIO_START);
		int[] exit = find(m, MarioLevelModel.MARIO_EXIT);
		if (start == null || exit == null || exit[0] <= start[0]) {
			return r;
		}

		int furthest = furthestReachable(m, start, exit[0]);
		r.playable = furthest >= exit[0];
		r.progress = Math.min(1.0, (furthest - start[0]) / (double) (exit[0] - start[0]));
		if (!r.playable) {
			r.score = 0.49 * Math.max(0, r.progress);
			return r;
		}

		int w = m.getWidth();
		int gapCount = 0, enemyCount = 0, rewardCount = 0, violations = 0;
		for (int x = 0; x < w; x++) {
			if (isPit(m, x) && !isPit(m, x - 1)) {
				gapCount++;
				int end = x;
				while (isPit(m, end)) {
					end++;
				}
				// Unfair, enemy waiting where the player lands.
				for (int lx = end; lx < end + LANDING_ZONE; lx++) {
					violations += enemiesIn(m, lx);
				}
			}
			int here = enemiesIn(m, x);
			enemyCount += here;
			// Unfair, enemy right next to the spawn point.
			if (Math.abs(x - start[0]) <= SAFE_START) {
				violations += here;
			}
			// Unfair, more than 3 enemies packed into 5 columns.
			if (x % 5 == 0) {
				int cluster = 0;
				for (int cx = x; cx < x + 5; cx++) {
					cluster += enemiesIn(m, cx);
				}
				violations += Math.max(0, cluster - 3);
			}
			for (int y = 0; y < m.getHeight(); y++) {
				if (isReward(m.getBlock(x, y))) {
					rewardCount++;
				}
			}
		}
		violations += brokenPipes(m) + misplacedTiles(m);

		double per100 = 100.0 / w;
		r.fairness = 1.0 / (1.0 + 0.5 * violations);
		r.gaps = closeness(gapCount * per100, TARGET_GAPS);
		r.enemies = closeness(enemyCount * per100, TARGET_ENEMIES);
		r.rewards = closeness(rewardCount * per100, TARGET_REWARDS);
		scorePacingAndVariety(m, r);

		double quality = W_FAIR * r.fairness + W_PACING * r.pacing + W_VARIETY * r.variety + W_GAPS * r.gaps
				+ W_ENEMIES * r.enemies + W_REWARDS * r.rewards;
		r.score = 0.5 + 0.5 * quality;
		return r;
	}

	private void scorePacingAndVariety(MarioLevelModel m, Report r) {
		int usable = m.getWidth() - 2 * SAFE_START;
		int n = Math.max(1, usable / WINDOW);
		double error = 0;
		Set<Integer> signatures = new HashSet<>();
		for (int i = 0; i < n; i++) {
			int from = SAFE_START + i * WINDOW;
			int pits = 0, foes = 0, obstacles = 0, signature = 0;
			for (int x = from; x < from + WINDOW; x++) {
				if (isPit(m, x)) {
					pits++;
					signature |= 1;
				}
				int e = enemiesIn(m, x);
				if (e > 0) {
					foes += e;
					signature |= 2;
				}
				for (int y = 0; y < m.getHeight(); y++) {
					char c = m.getBlock(x, y);
					if (c == MarioLevelModel.PIPE || c == MarioLevelModel.PIPE_FLOWER) {
						signature |= 4;
						obstacles = 1;
					} else if (c == MarioLevelModel.PYRAMID_BLOCK) {
						signature |= 8;
						obstacles = 1;
					} else if (isReward(c) || c == MarioLevelModel.NORMAL_BRICK) {
						signature |= 16;
					}
				}
			}
			signatures.add(signature);
			double intensity = Math.min(1.0, 0.15 * pits + 0.25 * foes + 0.2 * obstacles);
			double wanted = n == 1 ? 0.5 : 0.2 + 0.6 * i / (n - 1);
			error += Math.abs(intensity - wanted);
		}
		r.pacing = Math.max(0, 1 - error / n);
		r.variety = Math.min(1.0, signatures.size() / (double) Math.min(n, 10));
	}

	private int furthestReachable(MarioLevelModel m, int[] start, int goalX) {
		int w = m.getWidth(), h = m.getHeight();
		int sy = start[1];
		while (sy < h && !standable(m, start[0], sy)) {
			sy++;
		}
		if (sy >= h) {
			return start[0];
		}

		boolean[][] seen = new boolean[w][h];
		ArrayDeque<int[]> queue = new ArrayDeque<>();
		seen[start[0]][sy] = true;
		queue.add(new int[] { start[0], sy });
		int furthest = start[0];

		while (!queue.isEmpty()) {
			int[] p = queue.poll();
			furthest = Math.max(furthest, p[0]);
			if (furthest >= goalX) {
				break;
			}
			for (int tx = p[0] - MAX_DX_DROP; tx <= p[0] + MAX_DX_DROP; tx++) {
				for (int ty = Math.max(0, p[1] - MAX_RISE); ty < h; ty++) {
					if (tx < 0 || tx >= w || seen[tx][ty] || !standable(m, tx, ty)) {
						continue;
					}
					int rise = p[1] - ty, dx = Math.abs(tx - p[0]);
					int limit = rise >= MAX_RISE ? MAX_DX_HIGH : rise <= -2 ? MAX_DX_DROP : MAX_DX;
					if (dx <= limit && canMove(m, p[0], p[1], tx, ty)) {
						seen[tx][ty] = true;
						queue.add(new int[] { tx, ty });
					}
				}
			}
		}
		return furthest;
	}

	private boolean canMove(MarioLevelModel m, int x, int y, int tx, int ty) {
		int highest = y - MAX_RISE;
		for (int apex = Math.min(y, ty); apex >= highest; apex--) {
			if (clear(m, x, apex, x, y) && clear(m, x, apex, tx, apex) && clear(m, tx, apex, tx, ty)) {
				return true;
			}
		}
		return false;
	}

	private boolean clear(MarioLevelModel m, int x1, int y1, int x2, int y2) {
		for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
			for (int y = Math.max(0, Math.min(y1, y2)); y <= Math.max(y1, y2); y++) {
				if (isSolid(m.getBlock(x, y))) {
					return false;
				}
			}
		}
		return true;
	}

	private boolean standable(MarioLevelModel m, int x, int y) {
		if (y + 1 >= m.getHeight() || isSolid(m.getBlock(x, y))) {
			return false;
		}
		char below = m.getBlock(x, y + 1);
		return isSolid(below) || below == MarioLevelModel.PLATFORM;
	}

	private boolean isPit(MarioLevelModel m, int x) {
		if (x < 0 || x >= m.getWidth()) {
			return false;
		}
		return !isSolid(m.getBlock(x, m.getHeight() - 1));
	}

	private int enemiesIn(MarioLevelModel m, int x) {
		if (x < 0 || x >= m.getWidth()) {
			return 0;
		}
		int count = 0;
		for (int y = 0; y < m.getHeight(); y++) {
			char c = m.getBlock(x, y);
			for (char e : MarioLevelModel.getEnemyCharacters()) {
				if (c == e) {
					count++;
				}
			}
		}
		return count;
	}

	private int brokenPipes(MarioLevelModel m) {
		int broken = 0;
		for (int y = 0; y < m.getHeight(); y++) {
			int run = 0;
			for (int x = 0; x <= m.getWidth(); x++) {
				char c = x < m.getWidth() ? m.getBlock(x, y) : MarioLevelModel.EMPTY;
				if (c == MarioLevelModel.PIPE || c == MarioLevelModel.PIPE_FLOWER) {
					run++;
				} else {
					if (run % 2 != 0) {
						broken++;
					}
					run = 0;
				}
			}
		}
		return broken;
	}

	private int misplacedTiles(MarioLevelModel m) {
		int count = 0, h = m.getHeight();
		for (int x = 0; x < m.getWidth(); x++) {
			for (int y = 0; y < h; y++) {
				char c = m.getBlock(x, y);
				if (y >= h - 2) {
					if (c != MarioLevelModel.GROUND && c != MarioLevelModel.EMPTY) {
						count++;
					}
					if (y == h - 2 && c != m.getBlock(x, h - 1)) {
						count++;
					}
				} else if ((c == MarioLevelModel.PIPE || c == MarioLevelModel.PIPE_FLOWER
						|| c == MarioLevelModel.PYRAMID_BLOCK) && !isSolid(m.getBlock(x, y + 1))) {
					count++;
				} else if (isGroundEnemy(c) && !isSolid(m.getBlock(x, y + 1))
						&& m.getBlock(x, y + 1) != MarioLevelModel.PLATFORM) {
					count++;
				}
			}
		}
		return count;
	}

	public static class Report {
		public double progress, fairness, pacing, variety, gaps, enemies, rewards, score;
		public boolean playable;

		@Override
		public String toString() {
			return String.format(
					"score=%.3f playable=%b progress=%.2f fair=%.2f pacing=%.2f "
							+ "variety=%.2f gaps=%.2f enemies=%.2f rewards=%.2f",
					score, playable, progress, fairness, pacing, variety, gaps, enemies, rewards);
		}
	}
}