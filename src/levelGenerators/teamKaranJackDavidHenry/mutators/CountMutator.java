package levelGenerators.teamKaranJackDavidHenry.mutators;

import java.util.Random;

import levelGenerators.teamKaranJackDavidHenry.LevelMutator;

/** Base for mutations that apply a random count within an inclusive range. */
abstract class CountMutator extends LevelMutator {
    protected final int minCount;
    protected final int maxCount;

    CountMutator(int min, int max) {
        this(new Random(), min, max);
    }

    CountMutator(Random rnd, int min, int max) {
        super(rnd);
        if (min < 0 || max < min) {
            throw new IllegalArgumentException("Require 0 <= min <= max");
        }
        minCount = min;
        maxCount = max;
    }

    int count() {
        return MutationUtils.count(rnd, minCount, maxCount);
    }
}
