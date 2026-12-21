# Text Analyzer

> A console Java program that analyzes a text file: sentences, words, syllables, readability scores, vocabulary richness, keywords, phrases, and sentiment (with negation handling).

## Links
- **Presentation:** https://drive.google.com/file/d/1hpgaOT7diCwVMpVc90LhItG9jKx6cQup/view?usp=sharing
- **Video demo (20 min):** https://drive.google.com/file/d/1_vhXEBdnOyoe2YJWUPZMS-9KV1QOR0Vz/view?usp=sharing

## Overview

**Problem.** Raw text (articles, essays, reviews) is hard to evaluate "by eye". The program reads a `.txt` file and produces a clear report with numbers about its structure, difficulty, vocabulary, and tone.

**Features**
- Smart sentence splitting (does not break on `Dr.`, `Mr.`, `Ms.`, `e.g.`, `i.e.`, `U.S.`, `2.5`, or `...`)
- Syllable estimation, **Flesch Reading Ease** and **Flesch-Kincaid Grade Level**
- **Type-Token Ratio (TTR)** - vocabulary richness
- Top keywords (stop-words removed) and repeated **2-grams / 3-grams**
- **Negation-aware sentiment** ("not worried" counts as positive)
- **KWIC** search: a word with 4 words of context on each side
- Custom feature: **estimated reading time** and **percentage of long words**
- Full report saved to `analysis_report.txt`

### Design
All logic is in small `static` methods (no classes needed except one tiny result holder). `main` only reads the file and starts the menu.

| Group | Functions |
|---|---|
| Files | `readTextFile`, `loadWordList`, `saveReport` |
| Sentences | `splitIntoSentences`, `endsWithAbbreviation`, `endsWithEllipsis` |
| Words | `extractWords`, `extractNumbers` |
| Statistics | `countWords`, `countUniqueWords`, `countSentences`, `calculateAverageWordLength`, `calculateAverageSentenceLength`, `findLongestWord`, `findShortestWord` |
| Readability | `countSyllables`, `countTotalSyllables`, `calculateFleschReadingEase`, `calculateFleschKincaidGrade`, `getReadingLevel` |
| Vocabulary | `calculateTTR`, `countWordFrequency`, `extractNGrams`, `getTopEntries` |
| Sentiment | `analyzeSentiment`, `getSentimentLabel` |
| KWIC / custom | `searchKWIC`, `calculateReadingTimeSeconds`, `calculateLongWordPercentage` |
| Output | `buildReport`, `printMenu`, `runMenu`, `main` |

If `stopwords.txt`, `positive.txt` or `negative.txt` is missing, the program uses built-in fallback lists and does not crash.

## Algorithms and Data Structures

| Task | Algorithm | Data structure |
|---|---|---|
| Sentence splitting | One pass over characters. A `.`, `!` or `?` ends a sentence only if followed by whitespace/end of text; then abbreviations and `...` are skipped. | `List<String>` |
| Syllables | Count groups of vowels (`a e i o u y`); subtract silent final `e` (not `-le`); minimum 1. | - |
| Readability | `FRE = 206.835 - 1.015*(W/S) - 84.6*(Syl/W)`; `Grade = 0.39*(W/S) + 11.8*(Syl/W) - 15.59` | - |
| TTR | `unique / total * 100` | `HashSet<String>` |
| Word / n-gram frequency | Count with a map, sort the words by count (ties alphabetical), take the first N | `HashMap<String,Integer>` |
| Sentiment | For each sentiment word, look back 2 words; if a negation (`not, never, no, hardly`) is found, flip the sign | `HashSet<String>`, `List<String>` |
| KWIC | Find the word, print 4 words before and after | `List<String>` |

Complexity: every analysis is a linear pass over the text, **O(n)**. Sorting the k distinct words for the top N costs O(k log k).

## How to Run

Requirements: JDK 11+.

```bash
javac -d out src/*.java
java -cp out TextAnalyzer                # asks for a path; Enter = article_input.txt
java -cp out TextAnalyzer my_essay.txt   # or pass the path directly
java -cp out TestRunner                  # runs all tests
```
Put `stopwords.txt`, `positive.txt`, `negative.txt` in the folder where you run the program.
In IntelliJ IDEA: open the folder as a project, keep the `.txt` files in the project root, run `TextAnalyzer`.

### Menu
```
1 Total word count      6 Longest word
2 Unique word count     7 Shortest word
3 Average word length   8 Reading time and long words (custom)
4 Sentence count        9 KWIC search
5 Most frequent words  10 Full report -> analysis_report.txt
```

## Project Structure
```
TextAnalyzer/
├── src/
│   ├── TextAnalyzer.java
│   └── TestRunner.java
├── stopwords.txt, positive.txt, negative.txt
├── article_input.txt          (sample input)
├── analysis_report.txt        (sample output)
├── tests/
│   ├── input/      test01 ... test12 (.txt)
│   └── expected/   test01 ... test12 (_expected.txt)
└── README.md
```

## Tests
`TestRunner` builds a report for every file in `tests/input/` and compares it with the matching file in `tests/expected/`.

| # | Input file | What it checks |
|---|---|---|
| 1 | test01_sample_article | Sample from the assignment: `Dr.`, `2.5`, `not worried` |
| 2 | test02_abbreviations | `Mr.`, `Ms.`, `U.S.`, `e.g.`, `i.e.` do not split sentences |
| 3 | test03_decimals | `2.5` and `3.75` stay inside a sentence |
| 4 | test04_ellipsis | `...` does not end a sentence |
| 5 | test05_negation | `not good` (flipped to negative), `never bad` (flipped to positive) |
| 6 | test06_silent_e_and_le | `table` keeps `-le`, `the` stays at 1 syllable |
| 7 | test07_single_word | One word, no punctuation |
| 8 | test08_empty_file | Empty file: no crash, no division by zero |
| 9 | test09_repeated_phrases | 2-grams and 3-grams |
| 10 | test10_multiple_punctuation | `!!!`, `?!`, a number-only token |
| 11 | test11_hardly_and_mixed | `hardly` and mixed signals |
| 12 | test12_no_final_punctuation | Last sentence without `.` |

## Challenges and Improvements
**Challenges**
- Deciding where a sentence really ends: a dot can be a decimal point, part of an abbreviation, or an ellipsis.
- Syllables are only an estimate - English spelling has many exceptions.
- Keeping the code simple: no complicated regular expressions, only loops and small functions.

**Known limitations**
- A sentence that ends with an abbreviation (e.g. "...in the U.S. The next...") is not split.
- Numbers are not words, so a phrase like "to 2.5 dollars" becomes the 2-gram "to dollars".
- Very short texts can give Flesch scores above 100 or a negative grade. This is how the formula behaves.
- Negation window is only 2 words and works only for the words in the lists.
- Syllable rules are made for English; other alphabets get 1 syllable per word.

**Possible improvements**
- Larger sentiment dictionaries, more abbreviations, and support for other languages.
- Handle `n't` words (don't, isn't) as negations.
- Export the report to CSV/JSON; add a graphical interface.

## Screenshots
_Add screenshots here: (1) the menu, (2) the full report, (3) KWIC search, (4) `java TestRunner` output._
