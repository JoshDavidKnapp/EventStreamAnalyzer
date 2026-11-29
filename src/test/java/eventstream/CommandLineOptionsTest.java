package eventstream;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CommandLineOptionsTest {

    @Test
    void parsesFileAndOutdir() {
        CommandLineOptions options = CommandLineOptions.parse(
                new String[] {"--file", "events.txt", "--outdir", "results/"});

        assertEquals(Path.of("events.txt"), options.inputFile());
        assertEquals(Path.of("results/"), options.outDir());
    }

    @Test
    void outdirDefaultsToCurrentFolder() {
        CommandLineOptions options = CommandLineOptions.parse(new String[] {"--file", "events.txt"});

        assertEquals(Path.of("."), options.outDir());
    }

    @Test
    void rejectsMissingFileArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> CommandLineOptions.parse(new String[] {"--outdir", "results/"}));
    }

    @Test
    void rejectsFlagWithNoValue() {
        assertThrows(IllegalArgumentException.class,
                () -> CommandLineOptions.parse(new String[] {"--file"}));
    }
}