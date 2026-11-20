package levelGenerators.teamKaranJackDavidHenry;

import engine.core.MarioLevelGenerator;
import engine.core.MarioLevelModel;
import engine.core.MarioTimer;
import java.util.List;

/** Runs the level search and returns its selected model as a map string. */
public class LevelGenerator implements MarioLevelGenerator {
    private final LevelInitializer initializer;
    private final LevelScorer scorer;
    private final LevelSelector selector;
    private final LevelVariantGenerator variantGenerator;
    private final int iterations;

    
    /** Framework-compatible constructor. Supply components to enable search. */
    public LevelGenerator() {
        this(null, null, null, null, 100);
    }

    
    /** Creates a generator with the supplied search components and default iteration limit. */
    public LevelGenerator(LevelInitializer initializer, LevelScorer scorer,
                          LevelSelector selector, LevelVariantGenerator variantGenerator) {
        this(initializer, scorer, selector, variantGenerator, 100);
    }

    
    /** Creates a generator with the supplied components and iteration limit. */
    public LevelGenerator(LevelInitializer initializer, LevelScorer scorer,
                          LevelSelector selector, LevelVariantGenerator variantGenerator, int iterations) {
        this.initializer = initializer;
        this.scorer = scorer;
        this.selector = selector;
        this.variantGenerator = variantGenerator;
        this.iterations = Math.max(0, iterations);
    }

    
    /** Runs the search while time remains and returns the chosen map. */
    @Override
    public String getGeneratedLevel(MarioLevelModel model, MarioTimer timer) {
        if (initializer == null || scorer == null || selector == null || variantGenerator == null) {
            model.clearMap();
            return model.getMap();
        }

        initializer.initializeLevel(model);
        LevelCandidate current = new LevelCandidate(model.clone());
        current.setScore(scorer.scoreLevel(current.getModel()));
        for (int i = 0; i < iterations && timer.getRemainingTime() > 0; i++) {
            List<LevelCandidate> candidates = variantGenerator.generateVariants(current.getModel().clone());
            if (candidates == null || candidates.isEmpty()) continue;
            for (LevelCandidate candidate : candidates) {
                candidate.setScore(scorer.scoreLevel(candidate.getModel()));
            }
            LevelCandidate selected = selector.selectLevel(current, candidates);
            if (selected != null) current = selected;
        }
        model.copyFromString(current.getModel().getMap());
        return model.getMap();
    }

    
    /** Returns this generator's display name. */
    @Override
    public String getGeneratorName() {
        return "Team Karan Jack David Henry";
    }
}
