package levelGenerators.teamKaranJackDavidHenry;

import java.util.Random;
import java.util.List;
import engine.core.MarioLevelModel;

/** Chooses the next current candidate from the scored variants. */
public abstract class LevelSelector {
    protected final Random rnd;


    public LevelSelector() {
        this(new Random()); 
    }


    public LevelSelector(Random rnd) {
        this.rnd = rnd; 
    }


    /** Selects the candidate that should continue the search. */
    public abstract LevelCandidate selectLevel(LevelCandidate current, List<LevelCandidate> candidates);
}
