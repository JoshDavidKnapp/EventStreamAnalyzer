package eventstream.output;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

// Writes results as JSON
public class JsonOutputWriter implements OutputWriter {

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .registerTypeAdapter(Double.class, wholeNumbersWithoutDecimalPoint())
            .create();

    @Override
    public void write(Path outDir, String name, Map<String, Object> results) throws IOException {
        Files.createDirectories(outDir);
        Path file = outDir.resolve(name + ".json");
        Files.writeString(file, gson.toJson(results));
    }

    private static JsonSerializer<Double> wholeNumbersWithoutDecimalPoint() {
        return (value, type, context) -> {
            if (value == Math.rint(value)) {
                return new JsonPrimitive(value.longValue());
            }
            return new JsonPrimitive(value);
        };
    }
}