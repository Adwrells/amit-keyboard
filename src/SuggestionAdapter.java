package amit.keyboard;

import java.util.Arrays;
import java.util.function.Function;

/** Combine optional sources without changing the original or the Space reading. */
final class SuggestionAdapter {
    private final SyllableSuggestions syllables;
    private boolean includeSyllables = true;
    final ContextRanker context = new ContextRanker();
    final FrequencyRanker frequency = new FrequencyRanker();

    SuggestionAdapter(Function<String,String> phonetic) {
        syllables=new SyllableSuggestions(phonetic);
    }

    String[] combine(String input,String[] base) {
        if (!includeSyllables) return base;
        String extra=syllables.candidate(input);
        if (extra==null) return base;
        for(String word:base) if(word.equals(extra)) return base;
        String[] list=Arrays.copyOf(base,Math.min(6,base.length+1));
        System.arraycopy(base,2,list,3,list.length-3);
        list[2]=extra;
        return list;
    }

    void syllables(boolean enabled) { includeSyllables = enabled; }

    private double score(String candidate, boolean composing) {
        // Diminishing returns let a relevant context cue outweigh a common word.
        int taps = frequency.score(candidate);
        if (!composing || !context.active()) return taps;
        return Math.log1p(taps) + context.score(candidate);
    }

    String[] order(String input, String[] list, boolean composing) {
        if (composing && context.also() && "pani".equalsIgnoreCase(input)) {
            list[1]="पनि";
            list[2]="पानी";
        }
        if (!context.active() && !frequency.enabled()) return list;
        for (int i=3; i<list.length; i++) {
            String value=list[i];
            double weight=score(value,composing);
            int j=i;
            while (j>2 && weight>score(list[j-1],composing)) {
                list[j]=list[j-1];
                j--;
            }
            list[j]=value;
        }
        return list;
    }
}
