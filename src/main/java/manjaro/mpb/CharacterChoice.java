package manjaro.mpb;

import org.jetbrains.annotations.Nullable;

import java.util.Random;

/**
 * Character option selected in Settings &gt; Tools &gt; Mario Progress Bar.
 * <p>
 * {@code MARIO} and {@code LUIGI} are fixed choices. {@code RANDOM} is not a third drawing:
 * {@link #resolve(Random)} draws one of the two real characters. The enum constant names are
 * also what the persisted settings file stores, so the values written by 1.9 (MARIO/LUIGI) are
 * still readable after switching the persisted field to this type.
 */
public enum CharacterChoice {

    MARIO("Mario", MBCharacter.MARIO),
    LUIGI("Luigi", MBCharacter.LUIGI),
    RANDOM("Random (Mario or Luigi)", null);

    private final String label;
    private final MBCharacter fixed;

    CharacterChoice(String label, MBCharacter fixed) {
        this.label = label;
        this.fixed = fixed;
    }

    public String getLabel() {
        return label;
    }

    /**
     * The character of a fixed choice, or {@code null} for {@link #RANDOM}.
     */
    @Nullable
    public MBCharacter getFixedCharacter() {
        return fixed;
    }

    /**
     * Returns the character to paint. Fixed choices ignore the random source; {@code RANDOM}
     * returns Mario or Luigi with equal probability.
     */
    public MBCharacter resolve(Random random) {
        return fixed != null ? fixed : (random.nextBoolean() ? MBCharacter.MARIO : MBCharacter.LUIGI);
    }
}
