package lk.webpoint.util;

import java.util.HashMap;
import java.util.Map;

public class SinhalaTransliterator {
    private static final Map<String, String> CONSONANTS = new HashMap<>();
    private static final Map<String, String> VOWELS = new HashMap<>();
    private static final Map<String, String> VOWEL_SIGNS = new HashMap<>();
    private static final Map<String, String> SPECIAL_COMBINATIONS = new HashMap<>();

    static {
        initializeMappings();
    }

    private static void initializeMappings() {
        // Vowels (independent)
        VOWELS.put("a", "අ");
        VOWELS.put("aa", "ආ");
        VOWELS.put("A", "ආ");
        VOWELS.put("ae", "ඇ");
        VOWELS.put("aE", "ඈ");
        VOWELS.put("i", "ඉ");
        VOWELS.put("ii", "ඊ");
        VOWELS.put("I", "ඊ");
        VOWELS.put("u", "උ");
        VOWELS.put("uu", "ඌ");
        VOWELS.put("U", "ඌ");
        VOWELS.put("e", "එ");
        VOWELS.put("ee", "ඒ");
        VOWELS.put("E", "ඒ");
        VOWELS.put("o", "ඔ");
        VOWELS.put("oo", "ඕ");
        VOWELS.put("O", "ඕ");

        // Vowel signs (dependent - attached to consonants)
        VOWEL_SIGNS.put("a", "");  // inherent vowel
        VOWEL_SIGNS.put("aa", "ා");
        VOWEL_SIGNS.put("A", "ා");
        VOWEL_SIGNS.put("ae", "ැ");
        VOWEL_SIGNS.put("aE", "ෑ");
        VOWEL_SIGNS.put("i", "ි");
        VOWEL_SIGNS.put("ii", "ී");
        VOWEL_SIGNS.put("I", "ී");
        VOWEL_SIGNS.put("u", "ු");
        VOWEL_SIGNS.put("uu", "ූ");
        VOWEL_SIGNS.put("U", "ූ");
        VOWEL_SIGNS.put("e", "ෙ");
        VOWEL_SIGNS.put("ee", "ේ");
        VOWEL_SIGNS.put("E", "ේ");
        VOWEL_SIGNS.put("o", "ො");
        VOWEL_SIGNS.put("oo", "ෝ");
        VOWEL_SIGNS.put("O", "ෝ");

        // Consonants
        CONSONANTS.put("k", "ක");
        CONSONANTS.put("K", "ඛ");
        CONSONANTS.put("g", "ග");
        CONSONANTS.put("G", "ඝ");
        CONSONANTS.put("c", "ච");
        CONSONANTS.put("C", "ඡ");
        CONSONANTS.put("j", "ජ");
        CONSONANTS.put("J", "ඣ");
        CONSONANTS.put("t", "ට");
        CONSONANTS.put("T", "ඨ");
        CONSONANTS.put("d", "ඩ");
        CONSONANTS.put("D", "ඪ");
        CONSONANTS.put("N", "ණ");
        CONSONANTS.put("n", "න");
        CONSONANTS.put("p", "ප");
        CONSONANTS.put("P", "ඵ");
        CONSONANTS.put("b", "බ");
        CONSONANTS.put("B", "භ");
        CONSONANTS.put("m", "ම");
        CONSONANTS.put("y", "ය");
        CONSONANTS.put("r", "ර");
        CONSONANTS.put("l", "ල");
        CONSONANTS.put("v", "ව");
        CONSONANTS.put("s", "ස");
        CONSONANTS.put("S", "ශ");
        CONSONANTS.put("h", "හ");
        CONSONANTS.put("L", "ළ");
        CONSONANTS.put("f", "ෆ");

        // Special combinations and common words
        SPECIAL_COMBINATIONS.put("parippu", "පරිප්පු");
        SPECIAL_COMBINATIONS.put("haal", "හාල්");
        SPECIAL_COMBINATIONS.put("kakulu", "කැකුළු");
        SPECIAL_COMBINATIONS.put("thuna", "තුන");
        SPECIAL_COMBINATIONS.put("dehi", "දෙහි");
        SPECIAL_COMBINATIONS.put("rata", "රට");
        SPECIAL_COMBINATIONS.put("kiri", "කිරි");
        SPECIAL_COMBINATIONS.put("siiri", "සීරි");
        SPECIAL_COMBINATIONS.put("lun", "ලුණු");
        SPECIAL_COMBINATIONS.put("mi", "මි");
        SPECIAL_COMBINATIONS.put("kot", "කොට");
        SPECIAL_COMBINATIONS.put("parippu", "පරිප්පු");
        SPECIAL_COMBINATIONS.put("haal", "හාල්");
        SPECIAL_COMBINATIONS.put("kakulu", "කැකුළු");
    }

    public static String transliterate(String englishText) {
        if (englishText == null || englishText.isEmpty()) {
            return "";
        }

        // First check for special combinations
        for (String combo : SPECIAL_COMBINATIONS.keySet()) {
            if (englishText.toLowerCase().equals(combo)) {
                return SPECIAL_COMBINATIONS.get(combo);
            }
        }

        StringBuilder sinhalaBuilder = new StringBuilder();
        String text = englishText.toLowerCase();
        int i = 0;
        int n = text.length();

        while (i < n) {
            // Check for vowels first (independent vowels)
            boolean vowelFound = false;
            for (int length = 2; length >= 1; length--) {
                if (i + length <= n) {
                    String substring = text.substring(i, i + length);
                    if (VOWELS.containsKey(substring)) {
                        sinhalaBuilder.append(VOWELS.get(substring));
                        i += length;
                        vowelFound = true;
                        break;
                    }
                }
            }

            if (vowelFound) continue;

            // Check for consonants
            boolean consonantFound = false;
            for (int length = 1; length <= 1; length++) { // Consonants are single chars
                if (i + length <= n) {
                    String consonantChar = text.substring(i, i + length);
                    if (CONSONANTS.containsKey(consonantChar)) {
                        String consonant = CONSONANTS.get(consonantChar);
                        i += length;

                        // Check for vowel sign after consonant
                        boolean vowelSignFound = false;
                        for (int vLength = 2; vLength >= 1; vLength--) {
                            if (i + vLength <= n) {
                                String vowelSubstring = text.substring(i, i + vLength);
                                if (VOWEL_SIGNS.containsKey(vowelSubstring)) {
                                    String vowelSign = VOWEL_SIGNS.get(vowelSubstring);
                                    sinhalaBuilder.append(consonant).append(vowelSign);
                                    i += vLength;
                                    vowelSignFound = true;
                                    break;
                                }
                            }
                        }

                        if (!vowelSignFound) {
                            // No vowel sign, use inherent vowel 'a'
                            sinhalaBuilder.append(consonant);
                        }

                        consonantFound = true;
                        break;
                    }
                }
            }

            if (!consonantFound) {
                // If no mapping found, keep the original character
                String charToAdd = text.substring(i, i + 1);
                sinhalaBuilder.append(charToAdd);
                i++;
            }
        }

        return sinhalaBuilder.toString();
    }

    // Helper method for common word patterns
    private static String handleCommonPatterns(String text) {
        // Handle common Sinhala patterns
        text = text.replace("pp", "ප්ප");
        text = text.replace("tt", "ට්ට");
        text = text.replace("kk", "ක්ක");
        text = text.replace("ll", "ල්ල");
        text = text.replace("mm", "ම්ම");
        text = text.replace("nn", "න්න");

        return text;
    }
    // Add this method to your SinhalaTransliterator class

    public static String transliterateWord(String englishWord) {
        if (englishWord == null || englishWord.isEmpty()) {
            return "";
        }

        String lowercaseWord = englishWord.toLowerCase();

        // Check for special combinations first
        if (SPECIAL_COMBINATIONS.containsKey(lowercaseWord)) {
            return SPECIAL_COMBINATIONS.get(lowercaseWord);
        }

        // Handle common word patterns
        StringBuilder result = new StringBuilder();
        int i = 0;
        int n = lowercaseWord.length();

        while (i < n) {
            // Handle consonants with vowel signs
            if (i < n && CONSONANTS.containsKey(lowercaseWord.substring(i, i + 1))) {
                String consonant = CONSONANTS.get(lowercaseWord.substring(i, i + 1));
                i++;

                // Check for vowel sign
                String vowelSign = "";
                if (i < n) {
                    // Check for 2-character vowel combinations first
                    if (i + 1 < n) {
                        String twoCharVowel = lowercaseWord.substring(i, i + 2);
                        if (VOWEL_SIGNS.containsKey(twoCharVowel)) {
                            vowelSign = VOWEL_SIGNS.get(twoCharVowel);
                            i += 2;
                        }
                    }

                    // Check for single character vowel
                    if (vowelSign.isEmpty() && i < n) {
                        String oneCharVowel = lowercaseWord.substring(i, i + 1);
                        if (VOWEL_SIGNS.containsKey(oneCharVowel)) {
                            vowelSign = VOWEL_SIGNS.get(oneCharVowel);
                            i++;
                        }
                    }
                }

                result.append(consonant).append(vowelSign);
            }
            // Handle independent vowels
            else if (i < n) {
                boolean vowelFound = false;
                // Check for 2-character vowels first
                if (i + 1 < n) {
                    String twoCharVowel = lowercaseWord.substring(i, i + 2);
                    if (VOWELS.containsKey(twoCharVowel)) {
                        result.append(VOWELS.get(twoCharVowel));
                        i += 2;
                        vowelFound = true;
                    }
                }

                // Check for single character vowels
                if (!vowelFound && i < n) {
                    String oneCharVowel = lowercaseWord.substring(i, i + 1);
                    if (VOWELS.containsKey(oneCharVowel)) {
                        result.append(VOWELS.get(oneCharVowel));
                        i++;
                    } else {
                        // If no mapping found, keep the original character
                        result.append(oneCharVowel);
                        i++;
                    }
                }
            }
        }

        return result.toString();
    }


}