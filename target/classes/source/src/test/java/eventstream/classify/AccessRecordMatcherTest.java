package eventstream.classify;

import eventstream.model.AccessRecord;
import eventstream.model.AccessResult;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AccessRecordMatcherTest {

    private final AccessRecordMatcher matcher = new AccessRecordMatcher();

    @Test
    void matchesValidRecord() {
        AccessRecord a = matcher.match(Map.of(
                "user", "user-42", "door", "door-A", "result", "DENIED", "duration_ms", "30"))
                .orElseThrow();

        assertEquals("user-42", a.user());
        assertEquals("door-A", a.door());
        assertEquals(AccessResult.DENIED, a.result());
        assertEquals(30, a.durationMs());
    }

    @Test
    void rejectsInvalidResult() {
        assertTrue(matcher.match(Map.of(
                "user", "user-42", "door", "door-A", "result", "MAYBE", "duration_ms", "30"))
                .isEmpty());
    }

    @Test
    void rejectsNonIntegerDuration() {
        assertTrue(matcher.match(Map.of(
                "user", "user-42", "door", "door-A", "result", "GRANTED", "duration_ms", "12.5"))
                .isEmpty());
    }

    @Test
    void rejectsMissingUser() {
        assertTrue(matcher.match(Map.of(
                "door", "door-A", "result", "GRANTED", "duration_ms", "12"))
                .isEmpty());
    }
}