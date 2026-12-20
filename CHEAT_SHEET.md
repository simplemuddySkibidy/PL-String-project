# Video Cheat Sheet (English)

## Intro (30-60 sec)
"Hello, my name is ___ and this is my Text Analyzer project. The program reads a text file and reports its structure, readability, vocabulary, keywords, and sentiment. I wrote it in Java using small static functions, so every step is easy to follow."

## Suggested video plan (about 20 min)
1. Intro and project goal (1 min)
2. Project structure and files (2 min)
3. Code walkthrough, function by function (9 min)
4. Live demo of the menu (4 min)
5. Run the tests and explain two of them (3 min)
6. Challenges, limitations, improvements (1 min)

## Key phrases for each function

**readTextFile / loadWordList**
"This function reads the whole file into one String. For the dictionaries, if the file is missing, I use a built-in fallback list, so the program never crashes."

**splitIntoSentences**
"I go through the text character by character. When I see a dot, exclamation mark or question mark, I check the next character. It is a sentence end only if the next character is a space or the text is over. That already protects decimals like 2.5 and the inside of e.g. Then I skip abbreviations like Dr. and ellipses with three dots."

**endsWithAbbreviation / endsWithEllipsis**
"Helper functions. The first takes the last token of the text so far and checks it against my abbreviation list. The second checks if the text ends with dots in a row."

**extractWords / extractNumbers**
"I walk through the text and build a word from letters. An apostrophe or a dot inside a word is allowed, so don't and U.S. are single words. Numbers are collected separately, which gives us the numeric tokens in the report."

**countSyllables**
"Rule one: count groups of vowels in a row, including y. Rule two: subtract a silent final e, but not when the word ends in le, like table. Rule three: every word has at least one syllable. It is an estimate, not a dictionary."

**calculateFleschReadingEase / calculateFleschKincaidGrade**
"Both use the same three numbers: words, sentences, syllables. Reading Ease: a higher score means easier text. Grade Level shows the US school grade needed to understand it. getReadingLevel turns the score into a label like Easy or Difficult."

**calculateTTR**
"Type-Token Ratio is unique words divided by total words, times 100. A high percentage means a rich vocabulary; a low one means many repeated words."

**countWordFrequency**
"A HashMap where the key is a word and the value is how many times it appears. Stop-words like the, and, was are skipped, so we see meaningful keywords."

**extractNGrams**
"The same idea, but the key is a phrase of n words. I slide a window of size 2 or 3 over each sentence. Phrases never cross a sentence border."

**getTopEntries**
"I need the top N items. I sort the words by count, biggest first, and ties alphabetically. Then I take the first N entries, and stop when the count is below the minimum."

**analyzeSentiment**
"For each word that is in the positive or negative list, I look back up to two words. If I find not, never, no, or hardly, I flip the sign. So 'not worried' becomes positive. The final score is positives minus negatives."

**searchKWIC**
"Keyword in Context. I find each occurrence of the word and print four words before and four after it, with the keyword in brackets."

**calculateReadingTimeSeconds / calculateLongWordPercentage (custom option)**
"My own feature. Reading time uses an average speed of 200 words per minute. Long-word percentage counts words with seven or more letters. Together they tell the reader how long and how heavy the text is."

**buildReport / runMenu / main**
"buildReport collects all results into one String in the same format as the assignment. runMenu shows the menu and calls the right function. main only reads the path and starts everything."

## Demo script
1. Run `java TextAnalyzer`, press Enter to use `article_input.txt`.
2. Try options 1 to 7, then 8 (custom).
3. Option 9: search `plan`, show the context.
4. Option 10: show the report and open `analysis_report.txt`.
5. Run `java TestRunner` and show `12 / 12 tests passed`.
6. Open two test files (test02 abbreviations, test05 negation) and compare input with expected output.

## Useful sentences
- "I kept the code simple on purpose: loops and small functions, no complex regular expressions."
- "This is a heuristic, so the result is an estimate."
- "This edge case is covered by test number ..."
- "A possible improvement is ..."

## Likely questions
- **Why a HashMap?** Fast counting: looking up and updating a word is almost O(1).
- **Why not split on every dot?** Dots appear in abbreviations, decimals and ellipses.
- **Why can Flesch Reading Ease be above 100?** The formula is not capped; very short, simple sentences push it over 100.
- **Complexity?** Linear, O(n), over the text.
