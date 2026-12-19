package amit.keyboard;

import java.util.function.Function;

/** Alternate parse for a short stem followed by a or a-u. */
final class SyllableSuggestions {
    private final Function<String,String> phonetic;

    SyllableSuggestions(Function<String,String> phonetic) {
        this.phonetic = phonetic;
    }

    String candidate(String input) {
        boolean finalU=input.endsWith("au");
        if (input.length()<4 || (!finalU && !input.endsWith("a"))) return null;
        int end=finalU ? (input.endsWith("aau")?3:2) : 1;
        String stem = input.substring(0,input.length()-end);
        int vowel = 0;
        while (vowel<stem.length() && "aeiou".indexOf(stem.charAt(vowel))<0) vowel++;
        if (vowel==0 || vowel+1>=stem.length()) return null;
        int split = vowel+1;
        while (split<stem.length() && "aeiou".indexOf(stem.charAt(split))>=0) split++;
        if (split==stem.length()) return null;
        // ba-ta-u: the first a is inherent, while the second becomes the aa sign.
        String first=phonetic.apply(stem.substring(0,
            split==vowel+1 && stem.charAt(vowel)=='a' ? vowel : split));
        String last=phonetic.apply(stem.substring(split));
        if (last.length()!=1 || last.charAt(0)<'क' || last.charAt(0)>'ह') return null;
        return first+last+(finalU ? "ाउ" : "ा");
    }
}
