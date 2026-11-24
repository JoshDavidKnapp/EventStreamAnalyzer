package eventstream.aggregate;

import eventstream.model.SensorReading;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SensorAggregatorTest {

    @Test
    void computesStatsForSampleData() {
        SensorAggregator agg = new SensorAggregator();
        agg.add(new SensorReading("temperature_celsius", 21.5));
        agg.add(new SensorReading("humidity_percent", 45));
        agg.add(new SensorReading("temperature_celsius", 25.0));

        Map<String, Object> results = agg.results();

        assertEquals(Map.of(
                "count", 2, "minimum", 21.5, "median", 23.3,
                "average", 23.3, "maximum", 25.0, "std_dev", 1.8),
                results.get("temperature_celsius"));

        assertEquals(Map.of(
                "count", 1, "minimum", 45.0, "median", 45.0,
                "average", 45.0, "maximum", 45.0, "std_dev", 0.0),
                results.get("humidity_percent"));
    }

    @Test
    void resultsAreEmptyWhenNoReadings() {
        assertTrue(new SensorAggregator().results().isEmpty());
    }
}