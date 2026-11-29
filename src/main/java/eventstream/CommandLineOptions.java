package eventstream;

import java.nio.file.Path;

/** The parsed command-line arguments: --file <path> (required) and --outdir <path> (optional). */
public record CommandLineOptions(Path inputFile, Path outDir) {

    /**
     * Reads the arguments array.
     *
     * @throws IllegalArgumentException with a readable message if the arguments are wrong
     */
    public static CommandLineOptions parse(String[] args) {
        Path inputFile = null;
        Path outDir = Path.of(".");                   // default: current folder

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--file" -> {
                    inputFile = Path.of(valueAfter(args, i));
                    i++;                              // skip the value we just used
                }
                case "--outdir" -> {
                    outDir = Path.of(valueAfter(args, i));
                    i++;
                }
                default -> throw new IllegalArgumentException("Unknown argument: " + args[i]);
            }
        }

        if (inputFile == null) {
            throw new IllegalArgumentException("Missing required argument: --file <filename>");
        }
        return new CommandLineOptions(inputFile, outDir);
    }

    private static String valueAfter(String[] args, int flagIndex) {
        if (flagIndex + 1 >= args.length) {
            throw new IllegalArgumentException(args[flagIndex] + " needs a value after it");
        }
        return args[flagIndex + 1];
    }
}