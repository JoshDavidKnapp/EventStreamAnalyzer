package eventstream.classify;

import eventstream.model.DeviceEvent;
import eventstream.model.Severity;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DeviceEventMatcherTest {

    private final DeviceEventMatcher matcher = new DeviceEventMatcher();

    @Test
    void matchesValidEvent() {
        DeviceEvent e = matcher.match(Map.of("severity", "ERROR", "device", "door-lock-07"))
                .orElseThrow();

        assertEquals("door-lock-07", e.device());
        assertEquals(Severity.ERROR, e.severity());
    }

    @Test
    void rejectsUnknownSeverity() {
        assertTrue(matcher.match(Map.of("severity", "DEBUG", "device", "door-lock-07")).isEmpty());
    }

    @Test
    void rejectsMissingDevice() {
        assertTrue(matcher.match(Map.of("severity", "INFO")).isEmpty());
    }

    @Test
    void doesNotMatchSensorLine() {
        Map<String, String> sensorLine = Map.of(
            "ts", "2024-05-10T08:00:00Z", "sensor", "temperature_celsius",
            "device", "thermostat-01", "reading", "21.5");

    assertTrue(matcher.match(sensorLine).isEmpty());
    }
}