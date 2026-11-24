package levelGenerators.teamKaranJackDavidHenry;

import engine.core.MarioLevelModel;

/** Stores a level model together with its score. */
public class LevelCandidate {
    private final MarioLevelModel model;
    private double score;

    
    /** Creates a candidate whose score has not been calculated yet. */
    public LevelCandidate(MarioLevelModel model) {
        this(model, Double.NaN);
    }

    
    /** Creates a candidate with a model and an existing score. */
    public LevelCandidate(MarioLevelModel model, double score) {
        this.model = model;
        this.score = score;
    }

    
    /** Returns this candidate's level model. */
    public MarioLevelModel getModel() { 
        return model; 
    }
    
    
    /** Returns this candidate's score. */
    public double getScore() { 
        return score; 
    }
    
    
    /** Stores the score calculated for this candidate. */
    public void setScore(double score) { 
        this.score = score; 
    }
}
