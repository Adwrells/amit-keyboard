package amit.keyboard;

class Checks {
    static int count;
    static void eq(String expected, String actual) {
        if (!expected.equals(actual)) throw new AssertionError(expected + " != " + actual);
        count++;
    }
    public static void main(String[] args) {
        Engine e = new Engine();
        eq("क", e.convert("k"));
        eq("का", e.convert("ka"));
        eq("कि", e.convert("ki"));
        eq("नमस्ते", e.convert("namaste"));
        eq("००१२५", e.convert("00125"));
        eq("०१२३४५६७८९", e.convert("0123456789"));
        eq("Ka|का|क", String.join("|", java.util.Arrays.copyOf(e.choices("Ka"), 3)));
        eq("00125|००१२५", String.join("|", e.choices("00125")));
        eq("gai|गाई|गै", String.join("|", e.choices("gai")));
        eq("K", e.key('K', false));
        eq("", e.raw);
        eq("क", e.key('K', true));
        eq("का", e.key('a', true));
        eq("क", e.erase());
        eq("", e.erase());
        e.key('K', true);
        e.key('a', true);
        eq("का ", e.space());
        eq("Ka ", e.pick(0));
        eq("क", e.key('k', true));
        eq("k", e.raw);
        eq("choose", Engine.mode(null, false));
        eq("English", Engine.mode("Romanized Nepali", true));
        eq("Romanized Nepali", Engine.mode("English", true));
        eq("English", Engine.mode("English", false));
        eq("घर", e.choices("ghar")[1]);
        eq("म", e.choices("ma")[1]);
        eq("नेपाल", e.choices("nepal")[1]);
        for (int type : new int[]{0, 0x81, 0x91, 0xe1, 0x12, 2, 0x80001})
            eq("false", String.valueOf(Engine.compose(type)));
        eq("true", String.valueOf(Engine.compose(1)));
        eq("Light", Palette.read(null).label);
        eq("Dark", Palette.read("Dark").label);
        eq("ff000000", Integer.toHexString(Palette.read("AMOLED").base));
        for (Palette p : Palette.values())
            if (p.key == p.ink || p.accent == p.onAccent) throw new AssertionError();
        eq("ghar|घर|घार|भर|गर|हर", String.join("|", e.choices("ghar")));
        eq("Ka|का|क|कहाँ|काम", String.join("|", e.choices("Ka")));
        e.reset();
        eq("अ", e.key('a',true));
        eq("आ", e.pick(2));
        eq("आ", e.key('a',true));
        eq("आए", e.pick(2));
        eq("आए", e.key('e',true));
        eq("aae|आए|आये|याए", String.join("|",e.choices(e.raw)));
        eq("आए ", e.space());
        eq("आये ", e.pick(2));
        eq("याए ", e.pick(3));
        eq("aae ", e.pick(0));
        eq("Hi|हि|ही|हाइ|हाई", String.join("|",e.choices("Hi")));
        eq("नेपाल", e.choices("nep")[2]);
        eq("नेपाली", e.choices("nep")[3]);
        eq("नेपाल", e.choices("nepa")[2]);
        eq("नेपाली", e.choices("nepali")[1]);
        eq("नेपाली", e.choices("nepall")[2]);
        eq("साथी", e.choices("saT")[2]);
        eq("घर", e.choices("gh")[2]);
        eq("आए", e.choices("AA")[2]);
        e.reset();
        e.key('n',true);
        e.key('e',true);
        eq("नेप", e.key('p',true));
        eq("नेपाल", e.pick(2));
        eq("ने", e.erase());
        eq("नेपाल", e.pick(2));
        eq("ने ", e.space());
        eq("नेपाल ", e.pick(2));
        eq("hi", e.choices("hi")[0]);
        eq("आए", e.choices("aae")[1]);
        e.reset();
        e.key('k',true);
        String[] strip = e.choices(e.raw);
        eq("true", String.valueOf(strip == e.choices(e.raw)));
        e.reset();
        e.key('k',true);
        eq("false", String.valueOf(strip == e.choices(e.raw)));
        for (String typo : new String[]{"neapli","nepli","nepalii","nepaliq","nepall"}) {
            String[] options = e.choices(typo);
            eq(typo, options[0]);
            eq(e.convert(typo), options[1]);
            eq("नेपाली", options[2]);
        }
        eq("नमस्ते", e.choices("namsate")[2]);
        eq("साथी", e.choices("sathiI")[2]);
        e.reset();
        for (char c : "ma".toCharArray()) e.key(c,true);
        eq("म ",e.space());
        for (char c : "pani".toCharArray()) e.key(c,true);
        eq("पनि",e.pick(1));
        eq("पानी",e.pick(2));
        e.reset();
        for (char c : "pani".toCharArray()) e.key(c,true);
        eq("पानी",e.pick(1));
        eq("मलाई", e.choices("mal")[2]);
        eq("मलाई", e.choices("malai")[1]);
        eq("तिमीलाई", e.choices("timilai")[1]);
        eq("छैन", e.choices("chhaina")[1]);
        eq("छैन", e.choices("chaina")[1]);
        eq("जान्छु", e.choices("janchhu")[1]);
        eq("जान्छु", e.choices("janchu")[1]);
        eq("हुन्छ", e.choices("hunchha")[1]);
        eq("धन्यवाद", e.choices("dhanyavaad")[1]);
        eq("Enable Amit Keyboard", Engine.setupStep(false,false));
        eq("Choose Amit Keyboard", Engine.setupStep(true,false));
        eq("Try your keyboard", Engine.setupStep(true,true));
        System.out.println(count + " checks passed");
    }
}
