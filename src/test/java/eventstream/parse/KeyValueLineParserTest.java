package eventstream.parse;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class KeyValueLineParserTest {

    private final LineParser parser = new KeyValueLineParser();

    @Test
    void parsesSimpleKeyValuePairs() {
        Map<String, String> f = parser.parse(
                "ts=2024-05-10T08:00:00Z sensor=temperature_celsius reading=21.5").orElseThrow();

        assertEquals("2024-05-10T08:00:00Z", f.get("ts"));
        assertEquals("temperature_celsius", f.get("sensor"));
        assertEquals("21.5", f.get("reading"));
    }

    @Test
    void parsesQuotedValueContainingSpaces() {
        Map<String, String> f = parser.parse(
                "ts=1 severity=INFO device=thermostat-01 msg=\"Heartbeat OK\"").orElseThrow();

        assertEquals("Heartbeat OK", f.get("msg"));
        assertEquals("thermostat-01", f.get("device"));
    }

    @Test
    void keepsExtraKeys() {
        Map<String, String> f = parser.parse(
                "ts=1 severity=ERROR device=door-lock-07 msg=\"Latch jammed\" code=E41").orElseThrow();

        assertEquals("E41", f.get("code"));
        assertEquals(5, f.size());
    }

    @Test
    void toleratesExtraSpacesBetweenPairs() {
        Map<String, String> f = parser.parse("ts=1   sensor=a    reading=2  ").orElseThrow();

        assertEquals("a", f.get("sensor"));
        assertEquals("2", f.get("reading"));
    }

    @Test
    void allowsEmptyQuotedValue() {
        Map<String, String> f = parser.parse("ts=1 msg=\"\"").orElseThrow();

        assertEquals("", f.get("msg"));
    }

    @Test
    void rejectsCorruptedLine() {
        assertTrue(parser.parse("ts=2024-05-10T08:00:50Z ###CORRUPTED LINE### !!!").isEmpty());
    }

    @Test
    void rejectsBlankLines() {
        assertTrue(parser.parse("").isEmpty());
        assertTrue(parser.parse("    ").isEmpty());
    }

    @Test
    void rejectsUnclosedQuote() {
        assertTrue(parser.parse("ts=1 msg=\"never closed").isEmpty());
    }

    @Test
    void rejectsEmptyKey() {
        assertTrue(parser.parse("ts=1 =value").isEmpty());
    }
}