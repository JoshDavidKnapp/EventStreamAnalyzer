package eventstream.aggregate;

import eventstream.model.AccessRecord;
import eventstream.model.AccessResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

//Per door: decision-time stats, GRANTED/DENIED counts, and users with 3+ denials
public class AccessAggregator implements Aggregator<AccessRecord> {

    private static final int FLAG_THRESHOLD = 3;

    private final Map<String, DoorData> doors = new TreeMap<>();

    /** Everything we track for one door. */
    private static class DoorData {
        final List<Integer> durations = new ArrayList<>();
        int granted = 0;
        int denied = 0;
        final Map<String, Integer> deniedByUser = new TreeMap<>();
    }

    @Override
    public void add(AccessRecord record) {
        DoorData door = doors.computeIfAbsent(record.door(), name -> new DoorData());
        door.durations.add(record.durationMs());

        if (record.result() == AccessResult.GRANTED) {
            door.granted++;
        } else {
            door.denied++;
            door.deniedByUser.merge(record.user(), 1, Integer::sum);
        }
    }

    @Override
    public Map<String, Object> results() {
        Map<String, Object> results = new LinkedHashMap<>();

        for (Map.Entry<String, DoorData> entry : doors.entrySet()) {
            DoorData door = entry.getValue();
            List<Integer> sorted = new ArrayList<>(door.durations);
            Collections.sort(sorted);

            Map<String, Object> times = new LinkedHashMap<>();
            times.put("min", sorted.get(0));
            times.put("50_percentile", Stats.percentile(sorted, 50));
            times.put("90_percentile", Stats.percentile(sorted, 90));
            times.put("99_percentile", Stats.percentile(sorted, 99));
            times.put("max", sorted.get(sorted.size() - 1));

            Map<String, Object> counts = new LinkedHashMap<>();
            counts.put("GRANTED", door.granted);
            counts.put("DENIED", door.denied);

            List<String> flagged = new ArrayList<>();
            for (Map.Entry<String, Integer> u : door.deniedByUser.entrySet()) {
                if (u.getValue() >= FLAG_THRESHOLD) {
                    flagged.add(u.getKey());
                }
            }

            Map<String, Object> doorStats = new LinkedHashMap<>();
            doorStats.put("decision_times", times);
            doorStats.put("results", counts);
            doorStats.put("flagged_users", flagged);
            results.put(entry.getKey(), doorStats);
        }
        return results;
    }
}