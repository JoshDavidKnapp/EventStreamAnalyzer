package eventstream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class EventStreamPipelineTest {

    @TempDir
    Path tempDir;

    // sample inputs
    private static final String SAMPLE = String.join("\n",
            "ts=2024-05-10T08:00:00Z sensor=temperature_celsius device=thermostat-01 reading=21.5",
            "ts=2024-05-10T08:00:05Z severity=INFO device=thermostat-01 msg=\"Heartbeat OK\"",
            "ts=2024-05-10T08:00:10Z user=user-42 door=door-A result=DENIED duration_ms=30",
            "ts=2024-05-10T08:00:15Z sensor=humidity_percent device=hygro-02 reading=45",
            "ts=2024-05-10T08:00:20Z severity=ERROR device=door-lock-07 msg=\"Latch jammed\" code=E41",
            "ts=2024-05-10T08:00:25Z user=user-42 door=door-A result=DENIED duration_ms=28",
            "ts=2024-05-10T08:00:30Z sensor=temperature_celsius device=thermostat-02 reading=25.0",
            "ts=2024-05-10T08:00:35Z severity=WARN device=thermostat-01 msg=\"Temp drifting\"",
            "ts=2024-05-10T08:00:40Z user=user-17 door=door-B result=GRANTED duration_ms=12",
            "ts=2024-05-10T08:00:45Z user=user-42 door=door-A result=DENIED duration_ms=35",
            "ts=2024-05-10T08:00:50Z ###CORRUPTED LINE### !!!",
            "ts=2024-05-10T08:00:55Z sensor=temperature_celsius device=thermostat-01 reading=abc",
            "ts=2024-05-10T08:01:00Z severity=CRITICAL device=door-lock-07 msg=\"Tamper detected\"",
            "ts=2024-05-10T08:01:05Z user=user-08 door=door-A result=GRANTED duration_ms=18");

    @Test
    void processesSampleFileEndToEnd() throws Exception {
        Path input = tempDir.resolve("events.txt");
        Files.writeString(input, SAMPLE);
        Path outDir = tempDir.resolve("results");

        AnalyzerFactory.createDefault().run(input, outDir);

        String sensors = Files.readString(outDir.resolve("sensors.json"));
        String devices = Files.readString(outDir.resolve("devices.json"));
        String access = Files.readString(outDir.resolve("access.json"));

        assertTrue(sensors.contains("\"count\": 2"));
        assertTrue(sensors.contains("\"median\": 23.3"));
        assertTrue(devices.contains("\"most_frequent_severity\": \"WARN\""));
        assertTrue(access.contains("\"user-42\""));
        assertTrue(access.contains("\"50_percentile\": 28"));
    }

    @Test
    void emptyInputStillWritesAllThreeFiles() throws Exception {
        Path input = tempDir.resolve("empty.txt");
        Files.writeString(input, "");
        Path outDir = tempDir.resolve("results");

        AnalyzerFactory.createDefault().run(input, outDir);

        assertEquals("{}", Files.readString(outDir.resolve("sensors.json")));
        assertEquals("{}", Files.readString(outDir.resolve("devices.json")));
        assertEquals("{}", Files.readString(outDir.resolve("access.json")));
    }
}