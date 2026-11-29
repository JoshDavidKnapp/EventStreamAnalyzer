package eventstream;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EventStreamAnalyzerTest {

    @Test
    void missingFileArgumentGivesNonZeroExitCode() {
        assertEquals(1, EventStreamAnalyzer.run(new String[] {}));
    }

    @Test
    void nonexistentFileGivesNonZeroExitCode() {
        assertEquals(1, EventStreamAnalyzer.run(new String[] {"--file", "does-not-exist.txt"}));
    }
}