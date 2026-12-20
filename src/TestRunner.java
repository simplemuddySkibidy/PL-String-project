import java.io.File;
import java.util.Arrays;
import java.util.Set;

public class TestRunner {

    static String normalize(String text) {
        return text.replace("\r\n", "\n").trim();
    }

    public static void main(String[] args) throws Exception {
        Set<String> stopWords = TextAnalyzer.loadWordList("stopwords.txt", TextAnalyzer.DEFAULT_STOPWORDS);
        Set<String> positive = TextAnalyzer.loadWordList("positive.txt", TextAnalyzer.DEFAULT_POSITIVE);
        Set<String> negative = TextAnalyzer.loadWordList("negative.txt", TextAnalyzer.DEFAULT_NEGATIVE);

        File[] inputs = new File("tests/input").listFiles();
        Arrays.sort(inputs);

        int passed = 0;
        for (File input : inputs) {
            String name = input.getName().replace(".txt", "");
            String text = TextAnalyzer.readTextFile(input.getPath());
            String actual = TextAnalyzer.buildReport(input.getName(), text, stopWords, positive, negative);
            String expected = TextAnalyzer.readTextFile("tests/expected/" + name + "_expected.txt");

            if (normalize(actual).equals(normalize(expected))) {
                System.out.println("PASS  " + name);
                passed++;
            } else {
                System.out.println("FAIL  " + name);
                System.out.println("--- expected ---\n" + normalize(expected));
                System.out.println("--- actual ---\n" + normalize(actual));
            }
        }
        System.out.println(passed + " / " + inputs.length + " tests passed.");
    }
}
