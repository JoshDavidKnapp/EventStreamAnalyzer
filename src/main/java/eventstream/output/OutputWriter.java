package eventstream.output;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

/**
 * Strategy interface: writes one category's results somewhere.
 * New output formats (e.g. CSV) add a new implementation of this.
 */
public interface OutputWriter {

    /**
     * @param outDir  the folder to write into
     * @param name    the category name, e.g. "sensors" (used as the file name)
     * @param results the aggregator's results
     */
    void write(Path outDir, String name, Map<String, Object> results) throws IOException;
}