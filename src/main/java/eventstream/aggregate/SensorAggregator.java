package eventstream.aggregate;

import eventstream.model.SensorReading;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Per sensor: count, minimum, median, average, maximum, std_dev. */
public class SensorAggregator implements Aggregator<SensorReading> {

    // sensor name -> every reading seen for that sensor
    private final Map<String, List<Double>> readingsBySensor = new TreeMap<>();

    @Override
    public void add(SensorReading record) {
        readingsBySensor
                .computeIfAbsent(record.sensor(), name -> new ArrayList<>())
                .add(record.reading());
    }

    @Override
    public Map<String, Object> results() {
        Map<String, Object> results = new LinkedHashMap<>();

        for (Map.Entry<String, List<Double>> entry : readingsBySensor.entrySet()) {
            List<Double> sorted = new ArrayList<>(entry.getValue());
            Collections.sort(sorted);

            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("count", sorted.size());
            stats.put("minimum", Stats.round1(sorted.get(0)));
            stats.put("median", Stats.round1(Stats.median(sorted)));
            stats.put("average", Stats.round1(Stats.mean(sorted)));
            stats.put("maximum", Stats.round1(sorted.get(sorted.size() - 1)));
            stats.put("std_dev", Stats.round1(Stats.populationStdDev(sorted)));

            results.put(entry.getKey(), stats);
        }
        return results;
    }
}