package amit.keyboard;

import java.util.Locale;

final class Engine {
    private static final String LETTERS = "abcdefghijklmnopqrstuvwxyz";
    private static final String MAP = "अबचदएफगहइजकलमनओपकरसतउववकयज";
    private static final String[] PAIRS = {"kh","gh","ch","jh","th","dh","ph","bh","sh","aa","ee","oo","ai","au"};
    private static final String SOUNDS = "खघछझथधफभशआईऊऐऔ";
    private static final String VOWELS = "अआइईउऊएऐओऔ";
    private static final String MARKS = "ाािीुूेैोौ";

    String convert(String input) {
        String s = input.toLowerCase(Locale.ROOT);
        if (s.equals("namaste")) return "नमस्ते";
        StringBuilder out = new StringBuilder();
        boolean consonant = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            int index = LETTERS.indexOf(c);
            if (index < 0) {
                out.append(c >= '0' && c <= '9' ? (char) ('०' + c - '0') : c);
                consonant = false;
                continue;
            }
            char sound = MAP.charAt(index);
            for (int j = 0; j < PAIRS.length; j++) {
                if (s.startsWith(PAIRS[j], i)) {
                    sound = SOUNDS.charAt(j);
                    i++;
                    break;
                }
            }
            int vowel = VOWELS.indexOf(sound);
            if (consonant && vowel < 0) out.append('्');
            out.append(consonant && vowel >= 0 ? MARKS.charAt(vowel) : sound);
            consonant = vowel < 0;
        }
        return out.toString();
    }

    // Original starter vocabulary. Each row holds a spelling and its readings.
    // Row order breaks ties between equally near completions.
    private static final String[][] WORDS = {
        {"aae","आए","आये","याए"}, {"hi","हि","ही","हाइ","हाई"},
        {"ghar","घर","घार","भर","गर","हर"}, {"ka","का","क","कहाँ","काम"},
        {"nepal","नेपाल"}, {"nepali","नेपाली"}, {"ma","म","मा"}, {"gai","गाई","गै"},
        {"sathi","साथी"}, {"namaste","नमस्ते"}, {"mero","मेरो"}, {"timro","तिम्रो"},
        {"hami","हामी"}, {"timi","तिमी"}, {"tapai","तपाईं"}, {"ramro","राम्रो"},
        {"cha","छ"}, {"chha","छ"}, {"chu","छु"}, {"chhu","छु"}, {"huncha","हुन्छ"},
        {"pani","पानी","पनि"}, {"paani","पानी"},
        {"kaha","कहाँ"}, {"kaam","काम"}, {"aja","आज"}, {"aaja","आज"},
        {"bholi","भोलि"}, {"bhayo","भयो"}, {"maya","माया"}, {"hijo","हिजो"},
        {"kasto","कस्तो"}, {"kasari","कसरी"}, {"kina","किन"}, {"ahile","अहिले"},
        {"naam","नाम"}, {"sanchai","सञ्चै"}, {"din","दिन"}, {"raat","रात"},
        {"ho","हो"}, {"ke","के"}, {"thik","ठीक"}, {"hunuhuncha","हुनुहुन्छ"},
        {"malai","मलाई","मलाइ"}, {"malaai","मलाई"}, {"timilai","तिमीलाई"},
        {"hamilai","हामीलाई"}, {"tapailai","तपाईंलाई"},
        {"hamro","हाम्रो"}, {"tapaiko","तपाईंको"}, {"usko","उसको"},
        {"chhaina","छैन"}, {"chaina","छैन"}, {"hunchha","हुन्छ"},
        {"janchhu","जान्छु"}, {"janchu","जान्छु"}, {"jancha","जान्छ"},
        {"janchha","जान्छ"}, {"garchu","गर्छु"}, {"garchhu","गर्छु"},
        {"garcha","गर्छ"}, {"garchha","गर्छ"}, {"garnu","गर्नु"},
        {"dhanyavaad","धन्यवाद"}, {"dhanyabad","धन्यवाद"}, {"dhanyavad","धन्यवाद"},
        {"bato","बाटो"}, {"dudh","दूध"}, {"kalam","कलम"}, {"kitaab","किताब"},
        {"khana","खाना"}, {"khaye","खाएँ","खाए"}, {"khanu","खानु"},
        {"kati","कति"}, {"kahile","कहिले"},
        {"aau","आऊ"}, {"aunu","आउनु"}, {"jaane","जाने"}, {"jaanu","जानु"},
        {"sabai","सबै"}, {"sanga","सँग"}, {"dai","दाइ"}, {"didi","दिदी"},
        {"bhai","भाइ"}, {"bahini","बहिनी"}, {"buwa","बुवा"}, {"aama","आमा"},
        {"bihana","बिहान"}, {"beluka","बेलुका"}, {"samaya","समय"},
        {"feri","फेरि"}, {"aba","अब"}, {"ani","अनि"}, {"tara","तर"},
        {"thaha","थाहा"}, {"hajur","हजुर"}, {"hajurko","हजुरको"},
        {"ramri","राम्री"}, {"mitho","मिठो"}, {"khusi","खुसी"}, {"school","स्कूल"}
    };

    // Only references are indexed. Preserve vocabulary order within each bucket.
    private static final String[][][] BY_INITIAL = index();

    private static String[][][] index() {
        int[] counts = new int[26];
        for (String[] row : WORDS) counts[row[0].charAt(0)-'a']++;
        String[][][] buckets = new String[26][][];
        for (int i=0; i<26; i++) buckets[i] = new String[counts[i]][];
        for (int i=WORDS.length-1; i>=0; i--) {
            int key = WORDS[i][0].charAt(0)-'a';
            buckets[key][--counts[key]] = WORDS[i];
        }
        return buckets;
    }

    private static int add(String[] result, int size, String word) {
        if (size == result.length || word.isEmpty()) return size;
        for (int i = 0; i < size; i++) if (result[i].equals(word)) return size;
        result[size] = word;
        return size + 1;
    }

    // One insertion, deletion, substitution or adjacent swap, without a distance matrix.
    private static boolean near(String a, String b) {
        if (a.length() > b.length()) return near(b, a);
        int n = a.length();
        if (b.length() - n > 1) return false;
        int i = 0;
        while (i < n && a.charAt(i) == b.charAt(i)) i++;
        if (n < b.length()) return b.regionMatches(i+1, a, i, n-i);
        if (i == n) return false;
        if (a.regionMatches(i+1,b,i+1,n-i-1)) return true;
        return i+1 < n && a.charAt(i) == b.charAt(i+1) && a.charAt(i+1) == b.charAt(i)
                && a.regionMatches(i+2,b,i+2,n-i-2);
    }

    // The editor and strip share a read-only result for the active token only.
    private String[] active;
    private boolean followsPronoun;

    String[] choices(String s) {
        if (!s.equals(raw) || s.isEmpty()) return rank(s);
        if (active == null) {
            active = rank(s);
            if (followsPronoun && "pani".equalsIgnoreCase(s)) {
                active[1] = "पनि";
                active[2] = "पानी";
            }
        }
        return active;
    }

    private String[] rank(String s) {
        String best = convert(s);
        if (s.isEmpty()) return new String[0];
        if (Character.isDigit(s.charAt(0))) return new String[]{s, best};
        String input = s.toLowerCase(Locale.ROOT);
        int initial = LETTERS.indexOf(input.charAt(0));
        if (initial < 0) return new String[]{s, best};
        String[][] bucket = BY_INITIAL[initial];
        String[] result = new String[6];
        result[0] = s;
        int size = 1;
        for (String[] word : bucket) {
            if (!word[0].equals(input)) continue;
            for (int i = 1; i < word.length; i++) size = add(result, size, word[i]);
            break;
        }
        boolean exact = size > 1;
        // A partial match must never replace the user's current word on Space.
        if (!exact) {
            size = add(result, size, best);
            if (best.equals("अ")) size = add(result, size, "आ");
        }
        if (size < 4) {
            for (int extra = 1; extra <= 6 && size < 6; extra++) {
                for (String[] word : bucket) {
                    if (word[0].length() == input.length()+extra && word[0].startsWith(input))
                        size = add(result, size, word[1]);
                }
            }
            if (!exact && input.length() >= 4 && size < 6) {
                for (int delta = 0; delta <= 1; delta++) {
                    for (String[] word : WORDS)
                        if (Math.abs(input.length()-word[0].length()) == delta && near(input, word[0]))
                            size = add(result, size, word[1]);
                }
            }
            size = add(result, size, best);
            if (best.endsWith("ा")) size = add(result, size, best.substring(0,best.length()-1));
        }
        return java.util.Arrays.copyOf(result, size);
    }
    String raw = "";

    String key(char c, boolean nepali) {
        if (!nepali) return String.valueOf(c);
        if (spaced) {
            // Keep one context bit, never the previous text or an editor history.
            String previous = pick(1).trim();
            reset();
            followsPronoun = previous.equals("म") || previous.equals("तिमी")
                    || previous.equals("हामी") || previous.equals("तपाईं");
        }
        raw += c;
        active = null;
        return choices(raw)[1];
    }

    String erase() {
        active = null;
        if (!raw.isEmpty()) raw = raw.substring(0, raw.length()-1);
        return raw.isEmpty() ? "" : choices(raw)[1];
    }

    boolean spaced;

    void reset() {
        followsPronoun = false;
        active = null;
        raw = "";
        spaced = false;
    }

    String space() {
        spaced = true;
        return pick(1);
    }

    String pick(int slot) {
        return choices(raw)[slot] + (spaced ? " " : "");
    }

    static final String EN = "English", NE = "Romanized Nepali";

    static String setupStep(boolean enabled, boolean selected) {
        return !enabled ? "Enable Amit Keyboard" : !selected ? "Choose Amit Keyboard" : "Try your keyboard";
    }

    static String mode(String saved, boolean toggle) {
        if (!EN.equals(saved) && !NE.equals(saved)) return "choose";
        if (!toggle) return saved;
        return EN.equals(saved) ? NE : EN;
    }

    // Android inputType: allow plain text and short/long messages only.
    static boolean compose(int type) {
        int kind = type & 0xfff;
        return (type & 0x80000) == 0 && (kind == 1 || kind == 0x41 || kind == 0x51);
    }
}
