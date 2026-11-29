package eventstream.output;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonOutputWriterTest {

    @TempDir
    Path tempDir;

    private final JsonOutputWriter writer = new JsonOutputWriter();

    @Test
    void writesPrettyPrintedJsonWithTwoSpaceIndent() throws Exception {
        writer.write(tempDir, "access", Map.of("door-A", Map.of("count", 2)));

        String json = Files.readString(tempDir.resolve("access.json"));

        assertEquals("{\n  \"door-A\": {\n    \"count\": 2\n  }\n}", json);
    }

    @Test
    void writesWholeNumbersWithoutDecimalPoint() throws Exception {
        Map<String, Object> results = new LinkedHashMap<>();
        results.put("whole", 45.0);
        results.put("fraction", 23.3);

        writer.write(tempDir, "sensors", results);
        String json = Files.readString(tempDir.resolve("sensors.json"));

        assertTrue(json.contains("\"whole\": 45,"));
        assertTrue(json.contains("\"fraction\": 23.3"));
    }

    @Test
    void writesEmptyObjectWhenNoResults() throws Exception {
        writer.write(tempDir, "devices", Map.of());

        assertEquals("{}", Files.readString(tempDir.resolve("devices.json")));
    }

    @Test
    void createsOutputFolderIfMissing() throws Exception {
        Path outDir = tempDir.resolve("results").resolve("nested");

        writer.write(outDir, "sensors", Map.of());

        assertTrue(Files.exists(outDir.resolve("sensors.json")));
    }

    @Test
    void keepsSpecialCharacterReadable() throws Exception {
    writer.write(tempDir, "access", Map.of("door=A", 1));

    String json = Files.readString(tempDir.resolve("access.json"));   // ← the missing line

    assertTrue(json.contains("door=A"));
}
}