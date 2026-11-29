package eventstream;

import eventstream.aggregate.Aggregator;
import eventstream.classify.RecordMatcher;

import java.util.Map;
import java.util.Optional;

/**
 * One link in the classification chain (Chain of Responsibility).
 * Pairs a matcher (is this line mine?) with an aggregator (do the math).
 *
 * @param <T> the record type this category handles, e.g. SensorReading
 */
public class RecordCategory<T> {

    private final String name;
    private final RecordMatcher<T> matcher;
    private final Aggregator<T> aggregator;

    public RecordCategory(String name, RecordMatcher<T> matcher, Aggregator<T> aggregator) {
        this.name = name;
        this.matcher = matcher;
        this.aggregator = aggregator;
    }

    /**
     * If the fields match this category, the record is aggregated and we return true
     * (the chain stops). Otherwise we return false and the next link gets a turn.
     */
    public boolean tryAccept(Map<String, String> fields) {
        Optional<T> record = matcher.match(fields);
        record.ifPresent(aggregator::add);
        return record.isPresent();
    }

    /** Used as the output file name, e.g. "sensors" -> sensors.json */
    public String name() {
        return name;
    }

    public Map<String, Object> results() {
        return aggregator.results();
    }
}