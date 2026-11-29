package eventstream;

import java.io.IOException;
import java.nio.file.Files;

/** Entry point. Usage: java -jar <jar> --file events.txt [--outdir results/] */
public class EventStreamAnalyzer {

    private static final String USAGE =
            "Usage: java -jar EventStreamAnalyzer.jar --file <events.txt> [--outdir <directory>]";

    public static void main(String[] args) {
        System.exit(run(args));
    }

    /** Does all the work and returns the exit code (0 = success). Separate from main so tests can call it. */
    static int run(String[] args) {
        CommandLineOptions options;
        try {
            options = CommandLineOptions.parse(args);
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.err.println(USAGE);
            return 1;
        }

        if (!Files.isRegularFile(options.inputFile())) {
            System.err.println("Error: input file not found: " + options.inputFile());
            return 1;
        }

        try {
            AnalyzerFactory.createDefault().run(options.inputFile(), options.outDir());
        } catch (IOException e) {
            System.err.println("Error: could not process files: " + e.getMessage());
            return 2;
        }

        System.out.println("Done. Results written to " + options.outDir().toAbsolutePath().normalize());
        return 0;
    }
}