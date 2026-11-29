package eventstream;

import eventstream.aggregate.AccessAggregator;
import eventstream.aggregate.DeviceAggregator;
import eventstream.aggregate.SensorAggregator;
import eventstream.classify.AccessRecordMatcher;
import eventstream.classify.DeviceEventMatcher;
import eventstream.classify.SensorReadingMatcher;
import eventstream.output.JsonOutputWriter;
import eventstream.output.OutputWriter;
import eventstream.parse.KeyValueLineParser;
import eventstream.parse.LineParser;

import java.util.List;

/**
 * Factory: the ONE place that knows which concrete classes the program uses.
 * Adding a record type, input format or output format means editing only this class
 * (plus adding the new classes themselves).
 */
public final class AnalyzerFactory {

    private AnalyzerFactory() {
    }

    public static EventStreamPipeline createDefault() {
        LineParser parser = new KeyValueLineParser();

        // Order matters: this is the classification chain. First match wins.
        List<RecordCategory<?>> categories = List.of(
                new RecordCategory<>("sensors", new SensorReadingMatcher(), new SensorAggregator()),
                new RecordCategory<>("devices", new DeviceEventMatcher(), new DeviceAggregator()),
                new RecordCategory<>("access", new AccessRecordMatcher(), new AccessAggregator()));

        List<OutputWriter> writers = List.of(new JsonOutputWriter());

        return new EventStreamPipeline(parser, categories, writers);
    }
}