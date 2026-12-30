package manjaro.mpb;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CharacterPickerTest {

    /** Random that returns a fixed sequence of nextBoolean() answers and fails when exhausted. */
    private static final class ScriptedRandom extends Random {
        private final Deque<Boolean> answers;

        ScriptedRandom(Boolean... answers) {
            this.answers = new ArrayDeque<>(Arrays.asList(answers));
        }

        @Override
        public boolean nextBoolean() {
            Boolean answer = answers.poll();
            if (answer == null) {
                throw new AssertionError("resolve() drew more characters than expected");
            }
            return answer;
        }
    }

    @Test
    void fixedChoiceIgnoresRandom() {
        ScriptedRandom random = new ScriptedRandom();
        CharacterPicker picker = new CharacterPicker(random);

        assertEquals(MBCharacter.MARIO, picker.next(CharacterChoice.MARIO, 0));
        assertEquals(MBCharacter.MARIO, picker.next(CharacterChoice.MARIO, 50));
        assertEquals(MBCharacter.LUIGI, picker.next(CharacterChoice.LUIGI, 50));
        assertEquals(MBCharacter.LUIGI, picker.next(CharacterChoice.LUIGI, 0));
    }

    @Test
    void randomIsResolvedOncePerTaskAndRerolledOnReset() {
        // true -> MARIO, false -> LUIGI, true -> MARIO
        CharacterPicker picker = new CharacterPicker(new ScriptedRandom(true, false, true));

        // first task: 0, 10, 20, 30 keeps the first draw
        assertEquals(MBCharacter.MARIO, picker.next(CharacterChoice.RANDOM, 0));
        assertEquals(MBCharacter.MARIO, picker.next(CharacterChoice.RANDOM, 10));
        assertEquals(MBCharacter.MARIO, picker.next(CharacterChoice.RANDOM, 20));
        assertEquals(MBCharacter.MARIO, picker.next(CharacterChoice.RANDOM, 30));

        // value drops to 0: a new task starts and draws again
        assertEquals(MBCharacter.LUIGI, picker.next(CharacterChoice.RANDOM, 0));
        assertEquals(MBCharacter.LUIGI, picker.next(CharacterChoice.RANDOM, 15));

        // another reset draws a third time
        assertEquals(MBCharacter.MARIO, picker.next(CharacterChoice.RANDOM, 0));
        assertEquals(MBCharacter.MARIO, picker.next(CharacterChoice.RANDOM, 5));
    }

    @Test
    void switchingSettingToRandomDrawsImmediately() {
        CharacterPicker picker = new CharacterPicker(new ScriptedRandom(true));

        assertEquals(MBCharacter.LUIGI, picker.next(CharacterChoice.LUIGI, 40));
        assertEquals(MBCharacter.LUIGI, picker.next(CharacterChoice.LUIGI, 60));
        // switching to RANDOM at the same value must not wait for the next task
        assertEquals(MBCharacter.MARIO, picker.next(CharacterChoice.RANDOM, 70));
    }

    @Test
    void switchingBackToFixedAppliesWithoutReset() {
        CharacterPicker picker = new CharacterPicker(new ScriptedRandom(true));

        assertEquals(MBCharacter.MARIO, picker.next(CharacterChoice.RANDOM, 100));
        assertEquals(MBCharacter.LUIGI, picker.next(CharacterChoice.LUIGI, 100));
        assertEquals(MBCharacter.MARIO, picker.next(CharacterChoice.MARIO, 100));
    }

    @Test
    void nullChoiceFallsBackToMario() {
        CharacterPicker picker = new CharacterPicker(new ScriptedRandom());

        assertEquals(MBCharacter.MARIO, picker.next(null, 0));
    }

    @Test
    void randomChoiceResolvesBothCharactersEvenly() {
        Random random = new Random(20261230L);
        int mario = 0;
        int luigi = 0;
        for (int i = 0; i < 1000; i++) {
            MBCharacter character = CharacterChoice.RANDOM.resolve(random);
            if (character == MBCharacter.MARIO) {
                mario++;
            } else if (character == MBCharacter.LUIGI) {
                luigi++;
            }
        }
        assertEquals(1000, mario + luigi);
        // with a fixed seed the split is known; 400..600 only asserts it is not biased to one side
        assertTrue(mario > 400 && luigi > 400, "mario=" + mario + " luigi=" + luigi);
    }

    @Test
    void optionsExposeThreeChoices() {
        assertEquals(3, CharacterChoice.values().length);
        assertEquals(CharacterChoice.MARIO, CharacterChoice.valueOf("MARIO"));
        assertEquals(CharacterChoice.LUIGI, CharacterChoice.valueOf("LUIGI"));
        assertEquals(CharacterChoice.RANDOM, CharacterChoice.valueOf("RANDOM"));
    }
}
