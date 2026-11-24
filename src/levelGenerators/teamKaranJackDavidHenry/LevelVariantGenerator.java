package levelGenerators.teamKaranJackDavidHenry;

import java.util.Random;
import java.util.List;
import engine.core.MarioLevelModel;

/** Creates alternative level candidates from a model. */
public abstract class LevelVariantGenerator {
    protected final Random rnd;
    protected final LevelMutator mutator;
    
    
    public LevelVariantGenerator(LevelMutator mutator) {
        this(mutator, new Random()); 
    }
    
    
    public LevelVariantGenerator(LevelMutator mutator, Random rnd) {
        this.mutator = mutator; 
        this.rnd = rnd; 
    }
    
    
    /** Returns candidate variants derived from the supplied model. */
    public abstract List<LevelCandidate> generateVariants(MarioLevelModel model);
}
