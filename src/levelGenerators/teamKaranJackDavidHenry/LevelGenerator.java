package levelGenerators.teamKaranJackDavidHenry;

import engine.core.MarioLevelGenerator;
import engine.core.MarioLevelModel;
import engine.core.MarioTimer;
import java.util.Random;

public class LevelGenerator implements MarioLevelGenerator {
    private Random rnd;
    
    /**
     * Generate a playable mario level
     *
     * @param model contain a model of the level
     */
    @Override 
    public String getGeneratedLevel(MarioLevelModel model, MarioTimer timer) {
        return null;
    }

    /**
     * Return the name of the level generator
     *
     * @return the name of the level generator
     */
    @Override 
    public String getGeneratorName() {
        return null;
    }
}
