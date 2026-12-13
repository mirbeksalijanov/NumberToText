import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Number to Text Converter (Russian).
 *
 * Usage:
 *   java Main                      - interactive console mode
 *   java Main <input> <output>     - read numbers (one per line) from a file
 *                                    and write the results to another file
 */
public class Main {

    public static void main(String[] args) {
        // Print Cyrillic correctly regardless of the default console encoding
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        if (args.length == 0) {
            runConsoleMode();
        } else if (args.length == 2) {
            runFileMode(args[0], args[1]);
        } else {
            printUsage();
        }
    }

    static void printUsage() {
        System.out.println("Использование:");
        System.out.println("  java Main                      - консольный режим");
        System.out.println("  java Main <input> <output>     - чтение из файла и запись в файл");
    }

    /** Interactive mode: the user types numbers, the program prints the text. */
    static void runConsoleMode() {
        System.out.println("Конвертер чисел в текст (0..1000000). Для выхода введите: выход");
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String line = scanner.nextLine().trim();
            if (isExitCommand(line)) {
                break;
            }
            System.out.println(processLine(line));
        }
        System.out.println("До свидания!");
    }

    static boolean isExitCommand(String line) {
        return line.equalsIgnoreCase("exit") || line.equalsIgnoreCase("выход");
    }

    /** File mode: input file -> processing -> output file. */
    static void runFileMode(String inputPath, String outputPath) {
        try {
            List<String> lines = readLines(inputPath);
            List<String> results = processLines(lines);
            writeLines(outputPath, results);
            System.out.println("Готово: обработано строк - " + lines.size()
                    + ". Результат записан в " + outputPath);
        } catch (IOException e) {
            System.out.println("Ошибка работы с файлом: " + e.getMessage());
        }
    }

    static List<String> readLines(String path) throws IOException {
        return Files.readAllLines(Paths.get(path), StandardCharsets.UTF_8);
    }

    static void writeLines(String path, List<String> lines) throws IOException {
        Path file = Paths.get(path);
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    /** Processes every line independently, so one bad line does not stop the program. */
    static List<String> processLines(List<String> lines) {
        List<String> results = new ArrayList<>();
        for (String line : lines) {
            results.add(processLine(line));
        }
        return results;
    }

    /** Converts one input line into "<number> -> <text>" or "<input> -> Ошибка: ...". */
    static String processLine(String rawLine) {
        String line = rawLine.trim();
        String label = line.isEmpty() ? "(пустая строка)" : line;
        try {
            long number = parseNumber(line);
            validateRange(number);
            return label + " -> " + NumberConverter.convert((int) number);
        } catch (IllegalArgumentException e) {
            return label + " -> Ошибка: " + e.getMessage();
        }
    }

    /** Checks the format of the text (optional minus + digits) and parses it. */
    static long parseNumber(String text) {
        if (text.isEmpty()) {
            throw new IllegalArgumentException("пустая строка");
        }
        if (!text.matches("-?\\d+")) {
            throw new IllegalArgumentException("введено не целое число");
        }
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            // Too many digits even for long -> definitely out of range
            throw new IllegalArgumentException(NumberConverter.RANGE_MESSAGE);
        }
    }

    static void validateRange(long number) {
        if (!NumberConverter.isInRange(number)) {
            throw new IllegalArgumentException(NumberConverter.RANGE_MESSAGE);
        }
    }
}
