import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class TextAnalyzer {

    static final String[] DEFAULT_STOPWORDS = ("a an the and or but if is am are was were be been of in on at to for "
            + "with by from as it this that he she they we you i had has have do does did not no yes so then than dr mr ms").split(" ");
    static final String[] DEFAULT_POSITIVE = ("good great excellent happy love best easy clear nice wonderful pleased "
            + "calm safe strong helpful perfect success").split(" ");
    static final String[] DEFAULT_NEGATIVE = ("bad terrible awful sad hate worst difficult angry weak boring worried "
            + "problem fail poor hard useless confusing").split(" ");
    static final List<String> NEGATIONS = Arrays.asList("not", "never", "no", "hardly");
    static final List<String> ABBREVIATIONS = Arrays.asList("dr.", "mr.", "ms.", "mrs.", "prof.", "e.g.", "i.e.", "u.s.");
    static final int LONG_WORD_LENGTH = 7;
    static final int WORDS_PER_MINUTE = 200;

    static class SentimentResult {
        List<String> positiveSignals = new ArrayList<>();
        List<String> negativeSignals = new ArrayList<>();
        int score = 0;
    }

    static String readTextFile(String path) throws IOException {
        return new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8).trim();
    }

    static Set<String> loadWordList(String path, String[] fallback) {
        Set<String> words = new HashSet<>();
        try {
            for (String line : Files.readAllLines(Paths.get(path), StandardCharsets.UTF_8)) {
                if (!line.trim().isEmpty()) {
                    words.add(line.trim().toLowerCase());
                }
            }
        } catch (IOException e) {
            System.out.println("Note: " + path + " not found, using the built-in list.");
        }
        if (words.isEmpty()) {
            words.addAll(Arrays.asList(fallback));
        }
        return words;
    }

    static void saveReport(String path, String report) throws IOException {
        Files.write(Paths.get(path), report.getBytes(StandardCharsets.UTF_8));
    }

    static boolean endsWithAbbreviation(String text) {
        int start = text.length();
        while (start > 0 && !Character.isWhitespace(text.charAt(start - 1))) {
            start--;
        }
        String token = text.substring(start).toLowerCase();
        while (!token.isEmpty() && !Character.isLetter(token.charAt(0))) {
            token = token.substring(1);
        }
        return ABBREVIATIONS.contains(token);
    }

    static List<String> splitIntoSentences(String text) {
        List<String> sentences = new ArrayList<>();
        String current = "";
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            current += c;
            boolean endMark = c == '.' || c == '!' || c == '?';
            boolean skip = c == '.' && (current.endsWith("..") || endsWithAbbreviation(current));
            if (!endMark || skip) {
                continue;
            }
            int next = i + 1;
            while (next < text.length() && "\"')]\u201D\u2019".indexOf(text.charAt(next)) >= 0) {
                next++;
            }
            if (next == text.length() || Character.isWhitespace(text.charAt(next))) {
                sentences.add((current + text.substring(i + 1, next)).trim());
                current = "";
                i = next - 1;
            }
        }
        if (!current.trim().isEmpty()) {
            sentences.add(current.trim());
        }
        return sentences;
    }

    static List<String> extractWords(String text) {
        List<String> words = new ArrayList<>();
        String current = "";
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            boolean insideWord = (c == '\'' || c == '\u2019' || c == '.') && !current.isEmpty()
                    && i + 1 < text.length() && Character.isLetter(text.charAt(i + 1));
            if (Character.isLetter(c) || insideWord) {
                current += Character.toLowerCase(c);
            } else if (!current.isEmpty()) {
                words.add(current);
                current = "";
            }
        }
        if (!current.isEmpty()) {
            words.add(current);
        }
        return words;
    }

    static List<String> extractNumbers(String text) {
        List<String> numbers = new ArrayList<>();
        String current = "";
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            boolean insideNumber = c == '.' && !current.isEmpty()
                    && i + 1 < text.length() && Character.isDigit(text.charAt(i + 1));
            if (Character.isDigit(c) || insideNumber) {
                current += c;
            } else if (!current.isEmpty()) {
                numbers.add(current);
                current = "";
            }
        }
        if (!current.isEmpty()) {
            numbers.add(current);
        }
        return numbers;
    }

    static int countWords(List<String> words) {
        return words.size();
    }

    static int countSentences(List<String> sentences) {
        return sentences.size();
    }

    static int countUniqueWords(List<String> words) {
        return new HashSet<>(words).size();
    }

    static double calculateAverageWordLength(List<String> words) {
        int letters = 0;
        for (String word : words) {
            letters += word.length();
        }
        return words.isEmpty() ? 0 : (double) letters / words.size();
    }

    static double calculateAverageSentenceLength(List<String> words, List<String> sentences) {
        return sentences.isEmpty() ? 0 : (double) words.size() / sentences.size();
    }

    static String findLongestWord(List<String> words) {
        String longest = "";
        for (String word : words) {
            if (word.length() > longest.length()) {
                longest = word;
            }
        }
        return longest;
    }

    static String findShortestWord(List<String> words) {
        String shortest = words.isEmpty() ? "" : words.get(0);
        for (String word : words) {
            if (word.length() < shortest.length()) {
                shortest = word;
            }
        }
        return shortest;
    }

    static int countSyllables(String word) {
        int count = 0;
        boolean previousWasVowel = false;
        for (char c : word.toCharArray()) {
            boolean vowel = "aeiouy".indexOf(c) >= 0;
            if (vowel && !previousWasVowel) {
                count++;
            }
            previousWasVowel = vowel;
        }
        if (word.endsWith("e") && !word.endsWith("le")) {
            count--;
        }
        return Math.max(count, 1);
    }

    static int countTotalSyllables(List<String> words) {
        int total = 0;
        for (String word : words) {
            total += countSyllables(word);
        }
        return total;
    }

    static double calculateFleschReadingEase(int words, int sentences, int syllables) {
        return 206.835 - 1.015 * words / sentences - 84.6 * syllables / words;
    }

    static double calculateFleschKincaidGrade(int words, int sentences, int syllables) {
        return 0.39 * words / sentences + 11.8 * syllables / words - 15.59;
    }

    static String getReadingLevel(double score) {
        if (score >= 90) return "Very Easy";
        if (score >= 80) return "Easy";
        if (score >= 70) return "Fairly Easy";
        if (score >= 60) return "Standard";
        if (score >= 50) return "Fairly Difficult";
        if (score >= 30) return "Difficult";
        return "Very Confusing";
    }

    static double calculateTTR(List<String> words) {
        return words.isEmpty() ? 0 : 100.0 * countUniqueWords(words) / words.size();
    }

    static Map<String, Integer> countWordFrequency(List<String> words, Set<String> stopWords) {
        Map<String, Integer> frequency = new HashMap<>();
        for (String word : words) {
            if (!stopWords.contains(word)) {
                frequency.put(word, frequency.getOrDefault(word, 0) + 1);
            }
        }
        return frequency;
    }

    static Map<String, Integer> extractNGrams(List<String> sentences, int n) {
        Map<String, Integer> frequency = new HashMap<>();
        for (String sentence : sentences) {
            List<String> words = extractWords(sentence);
            for (int i = 0; i + n <= words.size(); i++) {
                String phrase = String.join(" ", words.subList(i, i + n));
                frequency.put(phrase, frequency.getOrDefault(phrase, 0) + 1);
            }
        }
        return frequency;
    }

    static List<String> getTopEntries(Map<String, Integer> frequency, int limit, int minCount) {
        List<String> keys = new ArrayList<>(frequency.keySet());
        keys.sort((a, b) -> {
            int byCount = frequency.get(b) - frequency.get(a);
            return byCount != 0 ? byCount : a.compareTo(b);
        });
        List<String> result = new ArrayList<>();
        for (String key : keys) {
            if (result.size() == limit || frequency.get(key) < minCount) {
                break;
            }
            result.add(key + " (" + frequency.get(key) + ")");
        }
        return result;
    }

    static SentimentResult analyzeSentiment(List<String> sentences, Set<String> positive, Set<String> negative) {
        SentimentResult result = new SentimentResult();
        for (String sentence : sentences) {
            List<String> words = extractWords(sentence);
            for (int i = 0; i < words.size(); i++) {
                boolean isPositive = positive.contains(words.get(i));
                if (!isPositive && !negative.contains(words.get(i))) {
                    continue;
                }
                int start = i;
                for (int back = 1; back <= 2 && i - back >= 0; back++) {
                    if (NEGATIONS.contains(words.get(i - back))) {
                        start = i - back;
                        break;
                    }
                }
                boolean negated = start != i;
                String phrase = String.join(" ", words.subList(start, i + 1));
                String note = negated ? ", negated" : "";
                if (isPositive != negated) {
                    result.score++;
                    result.positiveSignals.add("\"" + phrase + "\" (+1" + note + ")");
                } else {
                    result.score--;
                    result.negativeSignals.add("\"" + phrase + "\" (-1" + note + ")");
                }
            }
        }
        return result;
    }

    static String getSentimentLabel(int score) {
        return score > 0 ? "POSITIVE" : score < 0 ? "NEGATIVE" : "NEUTRAL";
    }

    static List<String> searchKWIC(List<String> words, String target) {
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < words.size(); i++) {
            if (words.get(i).equals(target.toLowerCase())) {
                List<String> context = new ArrayList<>(words.subList(Math.max(0, i - 4), Math.min(words.size(), i + 5)));
                context.set(i - Math.max(0, i - 4), "[" + words.get(i) + "]");
                lines.add(String.join(" ", context));
            }
        }
        return lines;
    }

    static int calculateReadingTimeSeconds(int wordCount) {
        return (int) Math.round(wordCount * 60.0 / WORDS_PER_MINUTE);
    }

    static double calculateLongWordPercentage(List<String> words) {
        int longWords = 0;
        for (String word : words) {
            if (word.length() >= LONG_WORD_LENGTH) {
                longWords++;
            }
        }
        return words.isEmpty() ? 0 : 100.0 * longWords / words.size();
    }

    static String joinOrNone(List<String> items) {
        return items.isEmpty() ? "None" : String.join(", ", items);
    }

    static List<String> addQuotes(List<String> entries) {
        List<String> result = new ArrayList<>();
        for (String entry : entries) {
            int cut = entry.lastIndexOf(" (");
            result.add("\"" + entry.substring(0, cut) + "\"" + entry.substring(cut));
        }
        return result;
    }

    static String buildReport(String fileName, String text, Set<String> stopWords,
                              Set<String> positive, Set<String> negative) {
        List<String> sentences = splitIntoSentences(text);
        List<String> words = extractWords(text);
        List<String> numbers = extractNumbers(text);
        int syllables = countTotalSyllables(words);
        SentimentResult sentiment = analyzeSentiment(sentences, positive, negative);

        String ease = "N/A";
        String grade = "N/A";
        if (!words.isEmpty() && !sentences.isEmpty()) {
            double easeScore = calculateFleschReadingEase(words.size(), sentences.size(), syllables);
            ease = String.format(Locale.US, "%.2f / 100 (%s)", easeScore, getReadingLevel(easeScore));
            grade = String.format(Locale.US, "%.2f", calculateFleschKincaidGrade(words.size(), sentences.size(), syllables));
        }
        String numberText = numbers.size() + (numbers.isEmpty() ? "" : " (" + String.join(", ", numbers) + ")");

        return "=== TEXT ANALYSIS REPORT ===\n"
            + "Source File: " + fileName + "\n\n"
            + "--- 1. STRUCTURAL METRICS ---\n"
            + "Characters (with spaces): " + text.length() + "\n"
            + "Characters (no spaces): " + text.replaceAll("\\s", "").length() + "\n"
            + "Alphabetic Words: " + words.size() + "\n"
            + "Numeric Tokens: " + numberText + "\n"
            + "Sentences: " + sentences.size() + "\n"
            + String.format(Locale.US, "Avg. Sentence Length: %.2f words\n\n", calculateAverageSentenceLength(words, sentences))
            + "--- 2. READABILITY & VOCABULARY ---\n"
            + "Estimated Syllables: " + syllables + "\n"
            + "Flesch Reading Ease: " + ease + "\n"
            + "Flesch-Kincaid Grade: " + grade + "\n"
            + "Unique Words: " + countUniqueWords(words) + "\n"
            + String.format(Locale.US, "Vocabulary Richness (TTR): %.2f%%\n\n", calculateTTR(words))
            + "--- 3. TOP KEYWORDS & PHRASES (EXCLUDING STOP-WORDS) ---\n"
            + "Top Words: " + joinOrNone(getTopEntries(countWordFrequency(words, stopWords), 5, 1)) + "\n"
            + "Top 2-Grams: " + joinOrNone(addQuotes(getTopEntries(extractNGrams(sentences, 2), 5, 2))) + "\n"
            + "Top 3-Grams: " + joinOrNone(addQuotes(getTopEntries(extractNGrams(sentences, 3), 5, 2))) + "\n\n"
            + "--- 4. SENTIMENT & TONE ANALYSIS ---\n"
            + "Positive Signals: " + joinOrNone(sentiment.positiveSignals) + "\n"
            + "Negative Signals: " + joinOrNone(sentiment.negativeSignals) + "\n"
            + String.format("Net Sentiment Score: %+d (%s)\n", sentiment.score, getSentimentLabel(sentiment.score));
    }

    static void printMenu() {
        System.out.print("\n=========== TEXT ANALYZER MENU ===========\n"
            + " 1. Total word count\n 2. Unique word count\n 3. Average word length\n 4. Sentence count\n"
            + " 5. Most frequent words\n 6. Longest word\n 7. Shortest word\n"
            + " 8. Reading time and long words (custom)\n 9. Keyword in Context (KWIC) search\n"
            + "10. Full report (saved to analysis_report.txt)\n 0. Exit\nChoose an option: ");
    }

    static void runMenu(Scanner scanner, String fileName, String text) {
        Set<String> stopWords = loadWordList("stopwords.txt", DEFAULT_STOPWORDS);
        Set<String> positive = loadWordList("positive.txt", DEFAULT_POSITIVE);
        Set<String> negative = loadWordList("negative.txt", DEFAULT_NEGATIVE);
        List<String> words = extractWords(text);
        List<String> sentences = splitIntoSentences(text);

        while (true) {
            printMenu();
            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = scanner.nextLine().trim();
            if (choice.equals("0")) {
                break;
            }
            switch (choice) {
                case "1":
                    System.out.println("Total words: " + countWords(words));
                    break;
                case "2":
                    System.out.println("Unique words: " + countUniqueWords(words));
                    break;
                case "3":
                    System.out.printf(Locale.US, "Average word length: %.2f letters%n", calculateAverageWordLength(words));
                    break;
                case "4":
                    System.out.println("Sentences: " + countSentences(sentences));
                    break;
                case "5":
                    System.out.println("Most frequent words: " + joinOrNone(getTopEntries(countWordFrequency(words, stopWords), 10, 1)));
                    break;
                case "6":
                    System.out.println("Longest word: " + findLongestWord(words));
                    break;
                case "7":
                    System.out.println("Shortest word: " + findShortestWord(words));
                    break;
                case "8":
                    int seconds = calculateReadingTimeSeconds(words.size());
                    System.out.println("Estimated reading time: " + seconds + " seconds (" + seconds / 60 + " min " + seconds % 60 + " s)");
                    System.out.printf(Locale.US, "Long words (%d+ letters): %.2f%%%n", LONG_WORD_LENGTH, calculateLongWordPercentage(words));
                    break;
                case "9":
                    System.out.print("Enter a word to search: ");
                    String target = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
                    List<String> lines = searchKWIC(words, target);
                    System.out.println(lines.isEmpty() ? "\"" + target + "\" was not found." : String.join("\n", lines));
                    break;
                case "10":
                    String report = buildReport(fileName, text, stopWords, positive, negative);
                    System.out.println(report);
                    try {
                        saveReport("analysis_report.txt", report);
                        System.out.println("Report saved to analysis_report.txt");
                    } catch (IOException e) {
                        System.out.println("Could not save the report: " + e.getMessage());
                    }
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
        System.out.println("Goodbye!");
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String path;
        if (args.length > 0) {
            path = args[0];
        } else {
            System.out.print("Enter path to a text file (Enter = article_input.txt): ");
            path = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
            if (path.isEmpty()) {
                path = "article_input.txt";
            }
        }
        try {
            runMenu(scanner, Paths.get(path).getFileName().toString(), readTextFile(path));
        } catch (IOException e) {
            System.out.println("Error: cannot read file \"" + path + "\".");
        }
    }
}
