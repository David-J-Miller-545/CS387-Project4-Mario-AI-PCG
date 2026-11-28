package levelGenerators.teamKaranJackDavidHenry;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import engine.core.MarioLevelModel;

/** Generates a random count of candidates, applying one mutation to each. */
public class RndCntVariantGenerator extends LevelVariantGenerator {
    private final int minMutations;
    private final int maxMutations;

    
    /** Creates exactly {@code mutations} candidates. */
    public RndCntVariantGenerator(LevelMutator mutator, int mutations) {
        this(mutator, mutations, mutations, new Random());
    }

    
    /** Creates exactly {@code mutations} candidates. */
    public RndCntVariantGenerator(LevelMutator mutator, int mutations, Random rnd) {
        this(mutator, mutations, mutations, rnd);
    }

    
    /** Creates a random number of candidates in the inclusive range. */
    public RndCntVariantGenerator(LevelMutator mutator, int minMutations, int maxMutations) {
        this(mutator, minMutations, maxMutations, new Random());
    }

    
    /** Creates a random number of candidates in the inclusive range. */
    public RndCntVariantGenerator(LevelMutator mutator, int minMutations,
                                         int maxMutations, Random rnd) {
        super(mutator, rnd);
        if (mutator == null) throw new IllegalArgumentException("mutator cannot be null");
        if (rnd == null) throw new IllegalArgumentException("random source cannot be null");
        if (minMutations < 0 || maxMutations < minMutations) {
            throw new IllegalArgumentException("mutation counts must satisfy 0 <= min <= max");
        }
        this.minMutations = minMutations;
        this.maxMutations = maxMutations;
    }

    
    /** Returns independent mutated candidates without modifying the supplied model. */
    @Override
    public List<LevelCandidate> generateVariants(MarioLevelModel model) {
        if (model == null) throw new IllegalArgumentException("model cannot be null");

        List<LevelCandidate> candidates = new ArrayList<>();

        int mutationCount = minMutations + rnd.nextInt(maxMutations - minMutations + 1);
        for (int i = 0; i < mutationCount; i++) {
            MarioLevelModel variant = model.clone();
            mutator.mutateLevel(variant);
            candidates.add(new LevelCandidate(variant));
        }
        return candidates;
    }
}
