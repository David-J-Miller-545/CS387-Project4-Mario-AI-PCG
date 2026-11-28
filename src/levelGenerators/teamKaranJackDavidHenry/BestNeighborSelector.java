package levelGenerators.teamKaranJackDavidHenry;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Hill climbing step: moves to the best scoring neighbor unless it scores below the current level. */
public class BestNeighborSelector extends LevelSelector {
	public BestNeighborSelector(long seed) {
		super(new Random(seed));
	}

	public BestNeighborSelector(Random rnd) {
		super(rnd);
	}

	@Override
	public LevelCandidate selectLevel(LevelCandidate current, List<LevelCandidate> candidates) {
		List<LevelCandidate> best = new ArrayList<>();
		double bestScore = Double.NEGATIVE_INFINITY;
		for (LevelCandidate candidate : candidates) {
			double score = candidate.getScore();
			if (score > bestScore) {
				best.clear();
				bestScore = score;
			}
			if (score == bestScore) {
				best.add(candidate);
			}
		}

		// Ties with the current level are accepted so the search can cross flat stretches of the score.
		if (best.isEmpty() || bestScore < current.getScore()) {
			return current;
		}
		return best.get(rnd.nextInt(best.size()));
	}
}
