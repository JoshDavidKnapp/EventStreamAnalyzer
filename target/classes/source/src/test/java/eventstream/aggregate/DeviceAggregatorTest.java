package eventstream.aggregate;

import eventstream.model.DeviceEvent;
import eventstream.model.Severity;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DeviceAggregatorTest {

    @Test
    void countsBySeverityAndByDevice() {
        DeviceAggregator agg = new DeviceAggregator();
        agg.add(new DeviceEvent("thermostat-01", Severity.INFO));
        agg.add(new DeviceEvent("door-lock-07", Severity.ERROR));
        agg.add(new DeviceEvent("thermostat-01", Severity.WARN));
        agg.add(new DeviceEvent("door-lock-07", Severity.CRITICAL));

        Map<String, Object> results = agg.results();

        assertEquals(Map.of("CRITICAL", 1, "ERROR", 1, "WARN", 1, "INFO", 1),
                results.get("by_severity"));
        assertEquals(Map.of(
                "thermostat-01", Map.of("total", 2, "most_frequent_severity", "WARN"),
                "door-lock-07", Map.of("total", 2, "most_frequent_severity", "CRITICAL")),
                results.get("by_device"));
    }

    @Test
    void tieGoesToHigherSeverity() {
        DeviceAggregator agg = new DeviceAggregator();
        agg.add(new DeviceEvent("sensor-hub", Severity.INFO));
        agg.add(new DeviceEvent("sensor-hub", Severity.ERROR));
        agg.add(new DeviceEvent("sensor-hub", Severity.INFO));
        agg.add(new DeviceEvent("sensor-hub", Severity.ERROR));

        Map<?, ?> byDevice = (Map<?, ?>) agg.results().get("by_device");

        assertEquals(Map.of("total", 4, "most_frequent_severity", "ERROR"), byDevice.get("sensor-hub"));
    }

    @Test
    void resultsAreEmptyWhenNoEvents() {
        assertTrue(new DeviceAggregator().results().isEmpty());
    }
}