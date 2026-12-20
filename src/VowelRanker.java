package amit.keyboard;

/** Prefer inherent vowels in multisyllable readings, keeping the literal one available. */
final class VowelRanker {
    private static boolean vowel(char c) {
        return "aeiou".indexOf(c) >= 0;
    }

    // Swap only the two readings so a spelling correction keeps its position.
    static void promote(String input, String candidate, String[] choices, int size) {
        if (candidate.isEmpty() || !prefer(input)) return;
        for (int i = 2; i < size; i++) {
            if (!choices[i].equals(candidate)) continue;
            choices[i] = choices[1];
            choices[1] = candidate;
            return;
        }
    }

    private static boolean prefer(String s) {
        // Preserve final vowel signs except for the verb ending -era.
        if (s.endsWith("a") && !s.endsWith("era")) return false;
        int nuclei = 0;
        boolean interior = false;
        for (int i = 0; i < s.length(); i++) {
            if (!vowel(s.charAt(i)) || (i > 0 && vowel(s.charAt(i-1)))) continue;
            // Protect words whose first syllable already uses another vowel.
            if (nuclei == 0 && s.charAt(i) != 'a') return false;
            nuclei++;
            if (i > 0 && s.charAt(i)=='a' && i+1 < s.length() && !vowel(s.charAt(i+1)))
                interior = true;
        }
        return interior && nuclei >= 2;
    }

    static String reading(String s, boolean lastOnly) {
        int start = 0;
        StringBuilder out = null;
        for (int i = lastOnly ? Math.max(1, s.lastIndexOf('a')) : 1; i < s.length(); i++) {
            if (s.charAt(i) != 'a' || vowel(s.charAt(i-1))) continue;
            if (i+1 < s.length() && "aiu".indexOf(s.charAt(i+1)) >= 0) continue;
            if (out == null) out = new StringBuilder();
            // Convert segments separately so consonants across a vowel never join.
            out.append(Engine.basicJava(s.substring(start,i)));
            start = i+1;
        }
        return out == null ? "" : out.append(Engine.basicJava(s.substring(start))).toString();
    }
}
