package amit.keyboard;

import java.util.Arrays;

/** Add a bounded set of alternatives for one ambiguous nasal cluster. */
final class SoundRanker {
    private static boolean contains(String[] list, String word) {
        for (String choice : list) if (choice.equals(word)) return true;
        return false;
    }

    static String[] rank(String input, String[] base) {
        if (base.length >= 6 || input.indexOf('n') < 0 || input.contains("xv")) return base;
        String stem = base[1];
        int pos = stem.indexOf("न्");
        if (pos < 0 || pos + 2 >= stem.length()) return base;
        char stop = stem.charAt(pos + 2);
        boolean mixed = stop == 'छ';
        char nasal;
        if (mixed) {
            if (!input.contains("nch") || input.contains("nchh")) return base;
            nasal = 'ञ';
        } else if ("चजझ".indexOf(stop) >= 0) nasal = 'ञ';
        else if ("कखगघ".indexOf(stop) >= 0) nasal = 'ङ';
        else if ("टठडढ".indexOf(stop) >= 0) nasal = 'ण';
        else if ("पफबभ".indexOf(stop) >= 0) nasal = 'म';
        else return base;

        // Only shorten a vowel when the vowel engine already offers that stem.
        if (pos > 0 && stem.charAt(pos - 1) == 'ा' && !input.contains("aan")) {
            String shortForm = stem.substring(0,pos-1) + stem.substring(pos);
            if (contains(base,shortForm)) {
                stem = shortForm;
                pos--;
            }
        }
        if (stem.endsWith("ा") && !input.endsWith("aa")) {
            String bare = stem.substring(0,stem.length()-1);
            if (contains(base,bare)) stem = bare;
        }

        // For nch, prefer ञ्च and then न्च. Do not also generate ञ्छ.
        String left = stem.substring(0,pos);
        String right = stem.substring(pos+3);
        String primary = left + nasal + "्" + (mixed ? 'च' : stop) + right;
        String secondary = mixed ? left + "न्च" + right : null;
        int at = base.length > 2 && Engine.known(base[2]) ? 3 : 2;
        if (!contains(base,primary)) {
            base = insert(base,at,primary);
            at++;
        }
        if (secondary != null && base.length < 6 && !contains(base,secondary))
            base = insert(base,at,secondary);
        return base;
    }

    private static String[] insert(String[] base, int at, String value) {
        String[] result = Arrays.copyOf(base,base.length+1);
        System.arraycopy(base,at,result,at+1,base.length-at);
        result[at] = value;
        return result;
    }
}
