package levelGenerators.teamKaranJackDavidHenry;

import java.util.Random;
import engine.core.MarioLevelModel;

/** Creates the starting level model for the search. */
public abstract class LevelInitializer {
    protected final Random rnd;
    
    
    public LevelInitializer() {
        this(new Random());
    }
    
    
    public LevelInitializer(Random rnd) {
        this.rnd = rnd;
    }
    
    
    /** Fills the supplied model with the starting level. */
    public abstract void initializeLevel(MarioLevelModel model);
}
