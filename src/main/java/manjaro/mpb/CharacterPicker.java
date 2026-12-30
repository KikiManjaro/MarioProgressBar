package manjaro.mpb;

import java.util.Random;

/**
 * Keeps the character drawn by a determinate progress bar stable during one task.
 * <p>
 * Resolving the choice on every repaint would make Mario and Luigi flicker while the value
 * moves, so {@code RANDOM} is resolved only when a task starts. A new task is detected when
 * the progress value goes backwards: IntelliJ resets the bar to 0 between tasks. Switching
 * the setting also resolves immediately, and a fixed choice is re-read on every call so the
 * settings page applies without restarting the IDE.
 * <p>
 * One instance belongs to one {@code ProgressBarUi} and is only used from the Swing EDT
 * inside {@code paintDeterminate}, so it is intentionally not thread-safe.
 */
public final class CharacterPicker {

    private final Random random;
    private MBCharacter current;
    private CharacterChoice lastChoice;
    private int previousValue;
    private boolean primed;

    public CharacterPicker() {
        this(new Random());
    }

    CharacterPicker(Random random) {
        this.random = random;
    }

    public MBCharacter next(CharacterChoice choice, int progressValue) {
        CharacterChoice effective = choice != null ? choice : CharacterChoice.MARIO;
        boolean newTask = !primed || progressValue < previousValue;
        if (effective.getFixedCharacter() != null) {
            current = effective.getFixedCharacter();
        } else if (newTask || effective != lastChoice) {
            current = effective.resolve(random);
        }
        lastChoice = effective;
        previousValue = progressValue;
        primed = true;
        return current;
    }
}
