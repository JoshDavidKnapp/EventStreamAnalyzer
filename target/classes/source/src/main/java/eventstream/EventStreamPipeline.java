package eventstream;

import eventstream.output.OutputWriter;
import eventstream.parse.LineParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Runs every line through the four stations: parse -> classify -> aggregate -> output. */
public class EventStreamPipeline {

    private final LineParser parser;
    private final List<RecordCategory<?>> categories;
    private final List<OutputWriter> writers;

    public EventStreamPipeline(LineParser parser,
                               List<RecordCategory<?>> categories,
                               List<OutputWriter> writers) {
        this.parser = parser;
        this.categories = categories;
        this.writers = writers;
    }

    public void run(Path inputFile, Path outDir) throws IOException {
        // Read one line at a time, so even a huge file never has to fit in memory.
        // InputStreamReader replaces unreadable bytes instead of crashing on them.
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(Files.newInputStream(inputFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                processLine(line);
            }
        }

        for (RecordCategory<?> category : categories) {
            for (OutputWriter writer : writers) {
                writer.write(outDir, category.name(), category.results());
            }
        }
    }

    private void processLine(String line) {
        Optional<Map<String, String>> fields = parser.parse(line);
        if (fields.isEmpty()) {
            return;                                   // broken syntax: skip silently
        }
        for (RecordCategory<?> category : categories) {
            if (category.tryAccept(fields.get())) {
                return;                               // first match wins
            }
        }
        // no category matched: skip silently
    }
}