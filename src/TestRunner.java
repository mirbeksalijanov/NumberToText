import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Runs every test: takes tests/input/<name>.txt, processes it with the program
 * and compares the result with tests/output/<name>.txt (expected output).
 *
 * Usage: java -cp out TestRunner [inputDir] [expectedDir]
 */
public class TestRunner {

    public static void main(String[] args) throws IOException {
        Path inputDir = Paths.get(args.length > 0 ? args[0] : "tests/input");
        Path expectedDir = Paths.get(args.length > 1 ? args[1] : "tests/output");

        List<Path> inputFiles = listTestFiles(inputDir);
        int passed = 0;

        for (Path inputFile : inputFiles) {
            Path expectedFile = expectedDir.resolve(inputFile.getFileName());
            if (runTest(inputFile, expectedFile)) {
                passed++;
            }
        }

        System.out.println("-----------------------------");
        System.out.println("Passed " + passed + " of " + inputFiles.size() + " tests");
        if (passed != inputFiles.size()) {
            System.exit(1);
        }
    }

    static List<Path> listTestFiles(Path dir) throws IOException {
        try (Stream<Path> stream = Files.list(dir)) {
            return stream.filter(p -> p.toString().endsWith(".txt"))
                         .sorted()
                         .collect(Collectors.toList());
        }
    }

    static boolean runTest(Path inputFile, Path expectedFile) throws IOException {
        String name = inputFile.getFileName().toString();
        if (!Files.exists(expectedFile)) {
            System.out.println("FAIL  " + name + "  (no expected output file)");
            return false;
        }

        List<String> actual = Main.processLines(Main.readLines(inputFile.toString()));
        List<String> expected = Main.readLines(expectedFile.toString());

        if (actual.equals(expected)) {
            System.out.println("PASS  " + name);
            return true;
        }
        System.out.println("FAIL  " + name);
        printDifference(expected, actual);
        return false;
    }

    static void printDifference(List<String> expected, List<String> actual) {
        int max = Math.max(expected.size(), actual.size());
        for (int i = 0; i < max; i++) {
            String e = i < expected.size() ? expected.get(i) : "<missing>";
            String a = i < actual.size() ? actual.get(i) : "<missing>";
            if (!e.equals(a)) {
                System.out.println("   line " + (i + 1));
                System.out.println("   expected: " + e);
                System.out.println("   actual:   " + a);
            }
        }
    }
}
