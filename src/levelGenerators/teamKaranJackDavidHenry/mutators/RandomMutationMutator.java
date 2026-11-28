package levelGenerators.teamKaranJackDavidHenry.mutators;

import java.util.List;
import java.util.Random;
import engine.core.MarioLevelModel;
import levelGenerators.teamKaranJackDavidHenry.LevelMutator;

/** Applies a change to a level model. */
public class RandomMutationMutator extends LevelMutator {    
    private List<LevelMutator> possibleMutators;


    public RandomMutationMutator(List<LevelMutator> possibleMutators) {
        this(new Random(), possibleMutators); 
    }
    
    
    public RandomMutationMutator(Random rnd, List<LevelMutator> possibleMutators) {
        this.possibleMutators = possibleMutators;
        super(rnd);
    }
    
    
    /** Mutates the supplied model in place. */
    @Override 
    public void mutateLevel(MarioLevelModel model) {
        int mutatorIndex = this.rnd.nextInt(possibleMutators.size());

        LevelMutator mutator = possibleMutators.get(mutatorIndex);
        mutator.mutateLevel(model);
    }
}
