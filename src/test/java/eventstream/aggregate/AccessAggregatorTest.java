package eventstream.aggregate;

import eventstream.model.AccessRecord;
import eventstream.model.AccessResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AccessAggregatorTest {

    @Test
    void computesStatsForSampleDoorA() {
        AccessAggregator agg = new AccessAggregator();
        agg.add(new AccessRecord("user-42", "door-A", AccessResult.DENIED, 30));
        agg.add(new AccessRecord("user-42", "door-A", AccessResult.DENIED, 28));
        agg.add(new AccessRecord("user-42", "door-A", AccessResult.DENIED, 35));
        agg.add(new AccessRecord("user-08", "door-A", AccessResult.GRANTED, 18));

        assertEquals(Map.of(
                "decision_times", Map.of(
                        "min", 18, "50_percentile", 28, "90_percentile", 35,
                        "99_percentile", 35, "max", 35),
                "results", Map.of("GRANTED", 1, "DENIED", 3),
                "flagged_users", List.of("user-42")),
                agg.results().get("door-A"));
    }

    @Test
    void doesNotFlagUserWithOnlyTwoDenials() {
        AccessAggregator agg = new AccessAggregator();
        agg.add(new AccessRecord("user-99", "door-C", AccessResult.DENIED, 20));
        agg.add(new AccessRecord("user-99", "door-C", AccessResult.DENIED, 25));

        Map<?, ?> doorC = (Map<?, ?>) agg.results().get("door-C");

        assertEquals(List.of(), doorC.get("flagged_users"));
    }

    @Test
    void resultsAreEmptyWhenNoRecords() {
        assertTrue(new AccessAggregator().results().isEmpty());
    }
}