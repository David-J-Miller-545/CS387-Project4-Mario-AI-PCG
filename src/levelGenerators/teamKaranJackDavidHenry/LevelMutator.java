package levelGenerators.teamKaranJackDavidHenry;

import java.util.Random;
import engine.core.MarioLevelModel;

/** Applies a change to a level model. */
public abstract class LevelMutator {
    protected final Random rnd;
    
    
    public LevelMutator() {
        this(new Random()); 
    }
    
    
    public LevelMutator(Random rnd) {
        this.rnd = rnd; 
    }
    
    
    /** Mutates the supplied model in place. */
    public abstract void mutateLevel(MarioLevelModel model);
}
