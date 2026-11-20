package levelGenerators.teamKaranJackDavidHenry;

import java.util.Random;
import engine.core.MarioLevelModel;

/** Assigns a fitness score to a level model. */
public abstract class LevelScorer {
    protected final Random rnd;
    
    
    public LevelScorer() {
        this(new Random()); 
    }
    
    
    public LevelScorer(Random rnd) {
        this.rnd = rnd; 
    }
    
    
    /** Returns the fitness score for the supplied model. */
    public abstract double scoreLevel(MarioLevelModel model);
}
