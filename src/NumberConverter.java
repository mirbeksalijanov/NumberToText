/**
 * Converts integers from 0 to 1 000 000 into their written form in Russian.
 *
 * Idea: split the number into "thousands" and "rest" (e.g. 123456 -> 123 | 456),
 * convert each three-digit group separately and glue the pieces together
 * with the correct word form of "тысяча".
 */
public class NumberConverter {

    public static final int MIN = 0;
    public static final int MAX = 1_000_000;
    public static final String RANGE_MESSAGE = "число вне диапазона " + MIN + ".." + MAX;

    // Lookup tables (arrays give O(1) access by digit)
    private static final String[] UNITS_MASCULINE = {
            "", "один", "два", "три", "четыре", "пять", "шесть", "семь", "восемь", "девять"};

    // Feminine forms are needed for thousands: "одна тысяча", "две тысячи"
    private static final String[] UNITS_FEMININE = {
            "", "одна", "две", "три", "четыре", "пять", "шесть", "семь", "восемь", "девять"};

    private static final String[] TEENS = {
            "десять", "одиннадцать", "двенадцать", "тринадцать", "четырнадцать",
            "пятнадцать", "шестнадцать", "семнадцать", "восемнадцать", "девятнадцать"};

    private static final String[] TENS = {
            "", "", "двадцать", "тридцать", "сорок", "пятьдесят",
            "шестьдесят", "семьдесят", "восемьдесят", "девяносто"};

    private static final String[] HUNDREDS = {
            "", "сто", "двести", "триста", "четыреста", "пятьсот",
            "шестьсот", "семьсот", "восемьсот", "девятьсот"};

    /** Returns true if the number is inside the supported range. */
    public static boolean isInRange(long number) {
        return number >= MIN && number <= MAX;
    }

    /** Main entry point: converts a number from 0..1000000 to words. */
    public static String convert(int number) {
        if (!isInRange(number)) {
            throw new IllegalArgumentException(RANGE_MESSAGE);
        }
        if (number == 0) {
            return "ноль";
        }
        if (number == MAX) {
            return "один миллион";
        }

        int thousands = number / 1000; // 0..999
        int rest = number % 1000;      // 0..999

        StringBuilder result = new StringBuilder();
        if (thousands > 0) {
            result.append(convertBelowThousand(thousands, true))
                  .append(' ')
                  .append(thousandWord(thousands));
        }
        if (rest > 0) {
            if (result.length() > 0) {
                result.append(' ');
            }
            result.append(convertBelowThousand(rest, false));
        }
        return result.toString();
    }

    /**
     * Converts 1..999 to words.
     * @param feminine true for the thousands group ("одна", "две")
     */
    static String convertBelowThousand(int number, boolean feminine) {
        int hundreds = number / 100;
        int rest = number % 100;

        StringBuilder result = new StringBuilder();
        if (hundreds > 0) {
            result.append(HUNDREDS[hundreds]);
        }
        if (rest > 0) {
            if (result.length() > 0) {
                result.append(' ');
            }
            result.append(convertTensAndUnits(rest, feminine));
        }
        return result.toString();
    }

    /** Converts 1..99 to words. */
    static String convertTensAndUnits(int number, boolean feminine) {
        String[] units = feminine ? UNITS_FEMININE : UNITS_MASCULINE;

        if (number < 10) {
            return units[number];
        }
        if (number < 20) {
            return TEENS[number - 10];
        }
        int tens = number / 10;
        int unit = number % 10;
        if (unit == 0) {
            return TENS[tens];
        }
        return TENS[tens] + " " + units[unit];
    }

    /** Chooses the correct form of the word "тысяча" for the given count. */
    static String thousandWord(int count) {
        return pluralForm(count, "тысяча", "тысячи", "тысяч");
    }

    /**
     * Russian plural rule:
     *  - ends with 1 (but not 11)      -> one  (1 тысяча, 21 тысяча)
     *  - ends with 2..4 (but not 12-14) -> few  (2 тысячи, 23 тысячи)
     *  - everything else               -> many (5 тысяч, 11 тысяч, 100 тысяч)
     */
    static String pluralForm(int count, String one, String few, String many) {
        int lastTwo = count % 100;
        int last = count % 10;

        if (lastTwo >= 11 && lastTwo <= 14) {
            return many;
        }
        if (last == 1) {
            return one;
        }
        if (last >= 2 && last <= 4) {
            return few;
        }
        return many;
    }
}
