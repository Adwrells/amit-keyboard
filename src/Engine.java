package amit.keyboard;

import java.util.Locale;

final class Engine {
    private final SuggestionAdapter suggestions=new SuggestionAdapter(this::convert);
    private static final String LETTERS = "abcdefghijklmnopqrstuvwxyz";
    private static final String MAP = "अबचदएफगहइजकलमनओपकरसतउववकयज";
    private static final String[] PAIRS = {"kh","gh","ch","jh","th","dh","ph","bh","sh","aa","ee","oo","ai","au","ii","uu"};
    private static final String SOUNDS = "खघछझथधफभशआईऊऐऔईऊ";
    private static final String VOWELS = "अआइईउऊएऐओऔ";
    private static final String MARKS = "ाािीुूेैोौ";
    // Whole-syllable shortcuts avoid reinterpreting doubled letters inside words.
    private static final String[] SPECIAL = {"tth","ddh","ksh","gy","ng","ny","tt","dd","nn","ss"};
    private static final String[] BASE = {"ठ","ढ","क्ष","ज्ञ","ङ","ञ","ट","ड","ण","ष"};
    private static final String[] ENDING = {"","a","aa","i","ee","u","oo","e","ai","o","au","ii","uu"};
    private static final String[] SIGN = {"","ा","ा","ि","ी","ु","ू","े","ै","ो","ौ","ी","ू"};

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
        if (s.endsWith("rri") && s.length()>3) {
            String left = convert(s.substring(0,s.length()-3));
            char last = left.charAt(left.length()-1);
            return left + (last >= 'क' && last <= 'ह' ? "ृ" : "ऋ");
        }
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
        String result = NativeEngine.basic(s);
        return result != null ? result : basicJava(s);
    }

    static String basicJava(String s) {
        StringBuilder out = new StringBuilder();
        boolean consonant = false;
        for (int i = 0; i < s.length(); i++) {
            if (s.startsWith("rri", i)) {
                out.append(consonant ? 'ृ' : 'ऋ');
                consonant = false;
                i += 2;
                continue;
            }
            // Keep a conjunct intact when the next syllable extends the word.
            boolean ksh = s.startsWith("ksh", i);
            if (ksh || s.startsWith("gy", i)) {
                if (consonant) out.append('्');
                out.append(ksh ? "क्ष" : "ज्ञ");
                consonant = true;
                i += ksh ? 2 : 1;
                continue;
            }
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
        {"piunu","पिउनु"},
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
        {"batau","बताऊ"}, {"bataau","बताऊ"},
        {"sabai","सबै"}, {"sanga","सँग"}, {"dai","दाइ"}, {"didi","दिदी"},
        {"bhai","भाइ"}, {"bahini","बहिनी"}, {"buwa","बुवा"}, {"aama","आमा"},
        {"bihana","बिहान"}, {"beluka","बेलुका"}, {"samaya","समय"},
        {"feri","फेरि"}, {"aba","अब"}, {"ani","अनि"}, {"tara","तर"},
        {"thaha","थाहा"}, {"hajur","हजुर"}, {"hajurko","हजुरको"},
        {"ramri","राम्री"}, {"mitho","मिठो"}, {"khusi","खुसी"}, {"school","स्कूल"},
        {"kaksha","कक्षा"}, {"kakshaa","कक्षा"}, {"tribhuj","त्रिभुज"},
        {"shri","श्री","श्रि"}, {"yuddha","युद्ध"}, {"kripa","कृपा"},
        {"rishi","ऋषि"}, {"karma","कर्म"}, {"prapta","प्राप्त"},
        {"swachchha","स्वच्छ"}, {"suraksha","सुरक्षा"}, {"ram","राम"},
        {"ri","रि","ऋ"}, {"kri","क्रि","कृ"}, {"am","अम","अं"}, {"ah","अह","अः"}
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
    static String[][] vocabulary() { return WORDS; }

    static boolean mayLearn(int type, int options, boolean optedIn) {
        return optedIn && compose(type) && (options & 0x01000000) == 0;
    }

    void syllables(boolean enabled) { suggestions.syllables(enabled); active=null; }
    void context(boolean enabled) { suggestions.context.enable(enabled); active=null; }
    void personalize(boolean enabled) { suggestions.frequency.personalize(enabled); active=null; }
    int vocabularySize() { return suggestions.frequency.vocabularySize(); }
    int count(int id) { return suggestions.frequency.count(id); }
    void restore(int id,int value) { suggestions.frequency.restore(id,value); active=null; }
    int learn(String word) { active=null; return suggestions.frequency.learn(word); }
    String knownWord(int id) { return suggestions.frequency.knownWord(id); }

    String[] choices(String s) {
        if (!s.equals(raw) || s.isEmpty()) return suggestions.order(s,rank(s),false);
        if (active == null) active=suggestions.order(s,rank(s),true);
        return active;
    }
    private static final String PLAIN_BASES="तथदधनस";
    private static final String[] MARKED_BASES={"ट","ठ","ड","ढ","णङञ","शष"};

    private static int suggestSyllable(String input,String best,String[] result,int size) {
        if(best.isEmpty() || best.length()>2) return size;
        int index=PLAIN_BASES.indexOf(best.charAt(0));
        if(index<0 || (best.length()==2 && MARKS.indexOf(best.charAt(1))<0)) return size;
        // A trailing single a can be the inherent vowel in a Roman letter name.
        boolean inherent=best.endsWith("ा") && !input.endsWith("aa");
        if(inherent) size=add(result,size,best.substring(0,1));
        String suffix=inherent ? "" : best.substring(1);
        String variants=MARKED_BASES[index];
        for(int i=0;i<variants.length();i++)
            size=add(result,size,variants.charAt(i)+suffix);
        return size;
    }

    // Read a lone "a" after a consonant as its built-in vowel: nagar is नगर, not नागार.
    // With lastOnly, earlier ones keep the long sign: bharat is भारत.
    private static String inherent(String s, boolean lastOnly) {
        StringBuilder out = new StringBuilder();
        int start = 0;
        int last = s.lastIndexOf('a');
        for (int i = lastOnly ? Math.max(1, last) : 1; i < s.length(); i++) {
            if (s.charAt(i) != 'a' || "aeiou".indexOf(s.charAt(i-1)) >= 0
                    || (i+1 < s.length() && "aiu".indexOf(s.charAt(i+1)) >= 0)) continue;
            out.append(basicJava(s.substring(start, i)));
            start = i+1;
        }
        return start == 0 ? "" : out.append(basicJava(s.substring(start))).toString();
    }

    private static boolean known(String reading) {
        for (String[] row : WORDS)
            for (int i = 1; i < row.length; i++) if (row[i].equals(reading)) return true;
        return false;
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
        // Nasal variants can occupy every remaining slot. Keep word completions
        // such as ne → नेपाल ahead of these when a vowel mark is present.
        boolean deferNasals = !exact && best.startsWith("न") && best.length()==2 && !best.endsWith("ा");
        // A partial match must never replace the user's current word on Space.
        if (!exact) {
            size = add(result, size, best);
            if (best.equals("अ")) size = add(result, size, "आ");
            // Plain QWERTY alternatives for diacritics such as kṣa, śrī and jña.
            // Keep the direct reading in slot one so Space remains predictable.
            switch (input) {
                case "r": size = add(result,size,"ऋ"); break;
                case "i": size = add(result,size,"ई"); break;
                case "u": size = add(result,size,"ऊ"); break;
                case "ksa":
                case "ksha":
                    size = add(result, size, "क्ष");
                    size = add(result, size, "क्षा");
                    break;
                case "jn":
                case "jna":
                    size = add(result, size, "ज्ञ");
                    break;
                case "sri":
                case "srii":
                    size = add(result, size, "श्री");
                    break;
                default:
                    if (!deferNasals) size = suggestSyllable(input,best,result,size);
                    if (best.contains("क्स")) size = add(result, size, best.replace("क्स","क्ष"));
            }
        }
        if (size < 4) {
            for (int extra = 1; extra <= 6 && size < 6; extra++) {
                for (String[] word : bucket) {
                    if (word[0].length() == input.length()+extra && word[0].startsWith(input))
                        size = add(result, size, word[1]);
                }
            }
            if (deferNasals) size = suggestSyllable(input,best,result,size);
            if (!exact && input.length() >= 4 && size < 6) {
                for (int delta = 0; delta <= 1; delta++) {
                    for (String[] word : WORDS)
                        if (Math.abs(input.length()-word[0].length()) == delta && near(input, word[0]))
                            size = add(result, size, word[1]);
                }
            }
            size = add(result, size, best);
            if (best.endsWith("ा")) size = add(result, size, best.substring(0,best.length()-1));
            // Only basic readings qualify. Special spellings such as tta and kaxn have their own rules.
            if (!exact && input.length() >= 3 && !known(best) && best.equals(basicJava(input))) {
                size = add(result, size, inherent(input, false));
                size = add(result, size, inherent(input, true));
            }
        }
        return suggestions.combine(input,java.util.Arrays.copyOf(result, size));
    }
    String raw = "";

    String key(char c, boolean nepali) {
        if (!nepali) return String.valueOf(c);
        if (spaced) {
            // Retain only a temporary cue for the next token.
            String previous = pick(1).trim();
            reset();
            suggestions.context.after(previous);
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
        suggestions.context.clear();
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

    // Android inputType: allow prose fields. Passwords, URIs and email addresses stay Latin.
    static boolean compose(int type) {
        if ((type & 0x80000) != 0) return false;
        switch (type & 0xfff) {
            case 0x01: // plain text
            case 0x31: // email subject
            case 0x41: // short message
            case 0x51: // long message
            case 0x61: // person name
            case 0x71: // postal address
            case 0xa1: // text field on a web page
            case 0xb1: // list filter
                return true;
            default:
                return false;
        }
    }
}
