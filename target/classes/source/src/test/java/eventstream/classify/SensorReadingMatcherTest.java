package eventstream.classify;

import eventstream.model.SensorReading;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SensorReadingMatcherTest {

    private final SensorReadingMatcher matcher = new SensorReadingMatcher();

    @Test
    void matchesValidReading() {
        SensorReading r = matcher.match(Map.of("sensor", "temperature_celsius", "reading", "21.5"))
                .orElseThrow();

        assertEquals("temperature_celsius", r.sensor());
        assertEquals(21.5, r.reading());
    }

    @Test
    void rejectsNonNumericReading() {
        assertTrue(matcher.match(Map.of("sensor", "temperature_celsius", "reading", "abc")).isEmpty());
    }

    @Test
    void rejectsMissingReading() {
        assertTrue(matcher.match(Map.of("sensor", "temperature_celsius")).isEmpty());
    }

    @Test
    void ignoresExtraKeys() {
        Map<String, String> fields = Map.of(
                "ts", "2024-05-10T08:00:00Z", "sensor", "humidity_percent",
                "device", "hygro-02", "reading", "45");

        assertTrue(matcher.match(fields).isPresent());
    }
}