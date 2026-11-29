package eventstream.aggregate;

import eventstream.model.DeviceEvent;
import eventstream.model.Severity;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/** Counts events per severity, and per device with that device's most frequent severity. */
public class DeviceAggregator implements Aggregator<DeviceEvent> {

    // device name -> (severity -> how many times that device reported it)
    private final Map<String, Map<Severity, Integer>> countsByDevice = new TreeMap<>();

    @Override
    public void add(DeviceEvent record) {
        countsByDevice
                .computeIfAbsent(record.device(), name -> new EnumMap<>(Severity.class))
                .merge(record.severity(), 1, Integer::sum);
    }

    @Override
    public Map<String, Object> results() {
        if (countsByDevice.isEmpty()) {
            return new LinkedHashMap<>();
        }

        Map<Severity, Integer> severityTotals = new EnumMap<>(Severity.class);
        Map<String, Object> byDevice = new LinkedHashMap<>();
        for (Map.Entry<String, Map<Severity, Integer>> entry : countsByDevice.entrySet()) {
            Map<Severity, Integer> counts = entry.getValue();

            int total = 0;
            for (Map.Entry<Severity, Integer> c : counts.entrySet()) {
                total += c.getValue();
                severityTotals.merge(c.getKey(), c.getValue(), Integer::sum);
            }

            Map<String, Object> deviceStats = new LinkedHashMap<>();
            deviceStats.put("total", total);
            deviceStats.put("most_frequent_severity", mostFrequent(counts).name());
            byDevice.put(entry.getKey(), deviceStats);
        }

        Map<String, Object> bySeverity = new LinkedHashMap<>();
        for (Severity s : Severity.values()) {
            bySeverity.put(s.name(), severityTotals.getOrDefault(s, 0));
        }

        Map<String, Object> results = new LinkedHashMap<>();
        results.put("by_severity", bySeverity);
        results.put("by_device", byDevice);
        return results;
    }

    /**
     * Severity.values() runs from HIGHEST to LOWEST. We only replace the current best
     * when a count is strictly greater, so on a tie the higher severity (seen first) wins.
     */
    private static Severity mostFrequent(Map<Severity, Integer> counts) {
        Severity best = null;
        int bestCount = 0;
        for (Severity s : Severity.values()) {
            int count = counts.getOrDefault(s, 0);
            if (count > bestCount) {
                best = s;
                bestCount = count;
            }
        }
        return best;
    }
}