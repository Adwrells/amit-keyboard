package amit.keyboard;

import java.util.Locale;

final class Engine {
    private static final String LETTERS = "abcdefghijklmnopqrstuvwxyz";
    private static final String MAP = "अबचदएफगहइजकलमनओपकरसतउववकयज";
    private static final String[] PAIRS = {"kh","gh","ch","jh","th","dh","ph","bh","sh","aa","ee","oo","ai","au"};
    private static final String SOUNDS = "खघछझथधफभशआईऊऐऔ";
    private static final String VOWELS = "अआइईउऊएऐओऔ";
    private static final String MARKS = "ाािीुूेैोौ";
    // Whole-syllable shortcuts avoid reinterpreting doubled letters inside words.
    private static final String[] SPECIAL = {"tth","ddh","ksh","gy","ng","ny","tt","dd","nn","ss"};
    private static final String[] BASE = {"ठ","ढ","क्ष","ज्ञ","ङ","ञ","ट","ड","ण","ष"};
    private static final String[] ENDING = {"","a","aa","i","ee","u","oo","e","ai","o","au"};
    private static final String[] SIGN = {"","ा","ा","ि","ी","ु","ू","े","ै","ो","ौ"};

    String convert(String input) {
        String s = input.toLowerCase(Locale.ROOT);
        // An explicit half letter can be continued within the same composing word.
        int join = s.indexOf("xv", 1);
        if (join > 0 && join+2 < s.length()) {
            String left = convert(s.substring(0,join));
            char last = left.charAt(left.length()-1);
            if (last >= 'क' && last <= 'ह')
                return left + "्" + convert(s.substring(join+2));
        }
        if (s.equals("namaste")) return "नमस्ते";
        if (s.equals("rri")) return "ऋ";
        if (s.endsWith("rri") && s.length()>3)
            return convert(s.substring(0,s.length()-3))+"ृ";
        if (s.length()>2 && s.charAt(s.length()-2)=='x') {
            int mark="mnhv".indexOf(s.charAt(s.length()-1));
            if(mark>=0) return convert(s.substring(0,s.length()-2))+"ंँः्".charAt(mark);
        }
        if (s.length()>=2 && s.length()<=5) {
            for(int i=0;i<SPECIAL.length;i++) {
                if(!s.startsWith(SPECIAL[i])) continue;
                for(int j=0;j<ENDING.length;j++)
                    if(s.length()==SPECIAL[i].length()+ENDING[j].length() && s.endsWith(ENDING[j]))
                        return BASE[i]+SIGN[j];
            }
        }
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
    private java.util.Map<String,Integer> ids;
    private byte[] counts;
    private static final class Vocabulary {
        static final java.util.Map<String,Integer> ids=new java.util.HashMap<>();
        static {
            for (String[] row : WORDS)
                for (int i=1; i<row.length; i++) ids.putIfAbsent(row[i], ids.size());
        }
    }

    static byte[] snapshot(FrequencyTable table) throws java.security.GeneralSecurityException {
        byte[] result=new byte[Vocabulary.ids.size()];
        for (java.util.Map.Entry<String,Integer> item : Vocabulary.ids.entrySet())
            result[item.getValue()]=(byte)table.count(item.getKey());
        return result;
    }

    static boolean mayLearn(int type, int options, boolean optedIn) {
        // Android IME_FLAG_NO_PERSONALIZED_LEARNING.
        return optedIn && compose(type) && (options & 0x01000000) == 0;
    }

    int vocabularySize() { return counts == null ? 0 : counts.length; }
    int count(int id) { return counts[id]; }
    void restore(int id, int value) {
        if (id<0 || id>=vocabularySize()) return;
        counts[id] = (byte)Math.max(0, Math.min(127, value));
        active = null;
    }

    void personalize(boolean enabled) {
        active = null;
        if (!enabled) {
            ids = null;
            counts = null;
        } else if (ids == null) {
            ids = Vocabulary.ids;
            counts = new byte[ids.size()];
        }
    }

    int learn(String reading) {
        Integer id = ids == null ? null : ids.get(reading);
        if (id == null) return -1;
        if (counts[id] < 127) counts[id]++;
        active = null;
        return id;
    }

    String knownWord(int id) {
        for (java.util.Map.Entry<String,Integer> item : Vocabulary.ids.entrySet())
            if(item.getValue()==id) return item.getKey();
        throw new IllegalArgumentException();
    }

    private int score(String value) {
        Integer id = ids.get(value);
        return id == null ? 0 : counts[id];
    }

    private String[] reorder(String[] list) {
        if (counts == null) return list;
        // Stable insertion sort on at most four alternatives. Protect Latin and Space.
        for (int i=3; i<list.length; i++) {
            String value = list[i];
            int weight = score(value);
            int j = i;
            while (j>2 && weight>score(list[j-1])) {
                list[j]=list[j-1];
                j--;
            }
            list[j]=value;
        }
        return list;
    }

    String[] choices(String s) {
        if (!s.equals(raw) || s.isEmpty()) return reorder(rank(s));
        if (active == null) {
            active = rank(s);
            if (followsPronoun && "pani".equalsIgnoreCase(s)) {
                active[1] = "पनि";
                active[2] = "पानी";
            }
            reorder(active);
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

    static char fullStop(String mode, boolean textField, boolean symbols) {
        return NE.equals(mode) && textField && !symbols ? '।' : '.';
    }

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
