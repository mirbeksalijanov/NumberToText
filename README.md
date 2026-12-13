# Number to Text Converter (Java)

A Java program that converts integers from **0 to 1 000 000** into their written form in **Russian**.

```
123456  ->  сто двадцать три тысячи четыреста пятьдесят шесть
```

## Links

- **Presentation:** _paste the link to your slides here_
- **Video demo:** _paste the link to your video here_

## Overview

### Design

The project is split into small, single-purpose functions (17 in total):

| Class | Responsibility | Functions |
|---|---|---|
| `Main` | Input/output, validation, program modes | `main`, `printUsage`, `runConsoleMode`, `isExitCommand`, `runFileMode`, `readLines`, `writeLines`, `processLines`, `processLine`, `parseNumber`, `validateRange` |
| `NumberConverter` | Conversion logic | `convert`, `convertBelowThousand`, `convertTensAndUnits`, `thousandWord`, `pluralForm`, `isInRange` |
| `TestRunner` | Automatic testing | `main`, `listTestFiles`, `runTest`, `printDifference` |

The program works in two modes:

1. **Console mode** - run without arguments and type numbers one by one. Type `выход` or `exit` to quit.
2. **File mode** - run with two arguments: an input file (one number per line) and an output file. Every line is processed independently, so a wrong line does not stop the program.

Output format: `<number> -> <text>` or `<input> -> Ошибка: <reason>`.

### Challenges

- **Grammatical gender.** In Russian, thousands are feminine (`одна тысяча`, `две тысячи`), but the last group is masculine (`один`, `два`). The functions take a `feminine` flag to choose the right word list.
- **Plural forms of "тысяча".** The word changes by the last digits: `1 тысяча`, `2-4 тысячи`, `5-20 тысяч`, and `11-14` are always `тысяч` even though they end in 1-4 (`11 тысяч`, not `11 тысяча`).
- **Invalid input.** The program must not crash on empty lines, letters, decimals, negative numbers, or numbers too large for `long`.
- **UTF-8.** Cyrillic text must be read and written with an explicit UTF-8 charset, otherwise the result depends on the operating system.

### Possible improvements

- Support larger numbers (millions, billions) and negative numbers.
- Support other languages (for example Kyrgyz or English) through separate word tables.
- Add a graphical interface.
- Support decimal numbers and currency format.

## Algorithms and data structures

**Algorithm (divide and conquer by groups of three digits):**

1. Check the range `0..1000000`. Handle special cases: `0` -> `ноль`, `1000000` -> `один миллион`.
2. Split the number: `thousands = n / 1000`, `rest = n % 1000`.
3. Convert each group (1..999) with `convertBelowThousand`:
   - hundreds digit -> word from the `HUNDREDS` array,
   - the remaining 1..99 -> `convertTensAndUnits` (units, teens `10..19`, or tens + units).
4. Append the correct form of "тысяча" using `pluralForm`.
5. Join the parts with spaces.

**Data structures:**

- `String[]` arrays as lookup tables (`UNITS_MASCULINE`, `UNITS_FEMININE`, `TEENS`, `TENS`, `HUNDREDS`): access by digit in O(1).
- `StringBuilder` for building the result without creating many temporary strings.
- `List<String>` for the lines of input and output files.

**Complexity:** the number of digits is bounded (at most 7), so one conversion takes O(1) time and memory. Processing a file with `k` lines takes O(k).

**Input validation:** the text is checked with the regular expression `-?\d+`, then parsed with `Long.parseLong`. If parsing fails because the number is too long, it is reported as out of range.

## Project structure

```
NumberToText/
├── src/
│   ├── Main.java
│   ├── NumberConverter.java
│   └── TestRunner.java
├── tests/
│   ├── input/      12 input files
│   └── output/     12 expected output files (same names)
├── screenshots/
└── README.md
```

## How to run

Requirements: JDK 11 or newer.

```bash
# compile
mkdir out
javac -encoding UTF-8 -d out src/*.java

# console mode
java -Dfile.encoding=UTF-8 -cp out Main

# file mode
java -Dfile.encoding=UTF-8 -cp out Main tests/input/test06_complex_numbers.txt result.txt

# run all tests
java -Dfile.encoding=UTF-8 -cp out TestRunner
```

On Windows, if Cyrillic letters look broken in the console, run `chcp 65001` first. In IntelliJ IDEA, run `Main` or `TestRunner` from the project root so that the relative `tests/` path works.

## Test cases

12 test cases: each has an input file in `tests/input/` and an expected output file with the same name in `tests/output/`. `TestRunner` runs all of them and compares the result line by line.

| # | File | What it checks |
|---|---|---|
| 1 | `test01_single_digits` | Digits 1-9 |
| 2 | `test02_zero_and_teens` | Zero and numbers 10-19 |
| 3 | `test03_tens` | Tens and tens + units (20, 21, 55, 99) |
| 4 | `test04_hundreds` | Hundreds (100, 101, 111, 250, 999) |
| 5 | `test05_thousand_word_forms` | тысяча / тысячи / тысяч after 1, 2-4, 5, 11, 21, 22 |
| 6 | `test06_complex_numbers` | Large mixed numbers up to 999999 |
| 7 | `test07_maximum_value` | Upper boundary 1000000 |
| 8 | `test08_out_of_range` | 1000001, -1, number too long for `long` |
| 9 | `test09_invalid_input` | Letters, decimal number, mixed text |
| 10 | `test10_spaces_empty_leading_zeros` | Extra spaces, empty line, leading zeros |
| 11 | `test11_round_thousands` | 10000, 20000, 50000, 90000, 500000 |
| 12 | `test12_teens_in_thousands` | 11-14 in thousands, 101000, 102000 |

Result: **12 / 12 tests pass.**

## Screenshots

Add your screenshots to the `screenshots/` folder and link them here:

```
![Console mode](screenshots/console.png)
![File mode](screenshots/file_mode.png)
![All tests passed](screenshots/tests.png)
```
