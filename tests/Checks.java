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
        for (int type : new int[]{1, 0x31, 0x41, 0x51, 0x61, 0x71, 0xa1, 0xb1, 0x280a1})
            eq("true", String.valueOf(Engine.compose(type)));
        for (int type : new int[]{0xd1, 0x800a1, 3, 4})
            eq("false", String.valueOf(Engine.compose(type)));
        for (int type : new int[]{0x81, 0x91, 0xe1, 0x12, 0x80081})
            eq("true", String.valueOf(Engine.secret(type)));
        for (int type : new int[]{1, 2, 0x11, 0x21, 0xa1, 0xd1})
            eq("false", String.valueOf(Engine.secret(type)));
        // Sound variants fill free slots only. Keep exact spelling and Space stable.
        for (String[] sample : new String[][]{
                {"Sanchay","सन्छय","सञ्चै","सञ्चय","सान्छाय","सान्छय"},
                {"sancho","सन्छो","सञ्चो","सन्चो"},{"panch","पान्छ","पञ्च","पन्च"},
                {"anchal","अन्छल","अञ्चल"},{"manch","मान्छ","मञ्च"},
                {"bank","बान्क","बङ्क"},{"anka","अन्का","अङ्क"}}) {
            Engine typed = new Engine();
            for (char c : "namaste".toCharArray()) typed.key(c,true);
            typed.space();
            String previous="", live="";
            for (char c : sample[0].toCharArray()) {
                previous=live;
                live=typed.key(c,true);
            }
            eq(sample[1],live);
            eq(previous,typed.erase());
            eq(live,typed.key(sample[0].charAt(sample[0].length()-1),true));
            eq(sample[0],typed.pick(0));
            eq(sample[1]+" ",typed.space());
            java.util.List<String> options=java.util.Arrays.asList(typed.choices(typed.raw));
            eq(sample[2],options.get(2));
            for (int i=2;i<sample.length;i++) {
                int index=options.indexOf(sample[i]);
                eq("true",String.valueOf(index>=2));
                eq(sample[i]+" ",typed.pick(index));
            }
            for (String option : options) eq("false",String.valueOf(option.contains("ञ्छ")));
        }
        eq("nxvch|न्छ",String.join("|",e.choices("nxvch")));
        eq("sanchai|सञ्चै|सान्छै",String.join("|",e.choices("sanchai")));
        eq("janchha|जान्छ|जान्छ्हा|जान्छ्ह",String.join("|",e.choices("janchha")));
        eq("band|बान्द|बन्द",String.join("|",e.choices("band")));
        eq("sanchha|सान्छ्हा|जान्छ|सान्छ्ह|सन्छ्ह",String.join("|",e.choices("sanchha")));
        // Unlisted words, mixed case, digraphs and explicit long vowels.
        for (String[] word : new String[][]{
                {"nagar","नगर","नागार"},{"NaGar","नगर","नागार"},
                {"garera","गरेर","गारेरा"},{"gareko","गरेको","गारेको"},
                {"mandir","मन्दिर","मान्दिर"},{"bharat","भरत","भारत"},
                {"kamal","कमल","कामाल"},{"gagan","गगन","गागान"},
                {"pawan","पवन","पावान"},{"sagar","सगर","सागर"},
                {"saagar","सागर","सागार"},{"naagaar","नागार","नागार"},
                {"katha","काथा","कथा"},{"banau","बनौ","बानौ"}}) {
            Engine typed = new Engine();
            String previous="",live="";
            for(char c:word[0].toCharArray()) {
                previous=live;
                live=typed.key(c,true);
            }
            eq(word[1],live);
            eq(word[0],typed.pick(0));
            eq(previous,typed.erase());
            eq(word[1],typed.key(word[0].charAt(word[0].length()-1),true));
            eq(word[1]+" ",typed.space());
            int alternative=java.util.Arrays.asList(typed.choices(word[0])).indexOf(word[2]);
            eq(word[2]+" ",typed.pick(alternative));
        }
        eq("tta|टा|ट", String.join("|", e.choices("tta")));
        eq("kaxn|काँ", String.join("|", e.choices("kaxn")));
        eq("माह", e.choices("maha")[5]);
        eq("Light", Palette.read(null).label);
        eq("Dark", Palette.read("Dark").label);
        eq("Glass light", Palette.read("Glass light").label);
        eq("Glass dark", Palette.read("Glass dark").label);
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
        for (String typo : new String[]{"neapli","nepli","nepaliq","nepall"}) {
            String[] options = e.choices(typo);
            eq(typo, options[0]);
            eq(e.convert(typo), options[1]);
            eq("नेपाली", options[2]);
        }
        eq("नमस्ते", e.choices("namsate")[2]);
        eq("nepalii|नेपाली", String.join("|", e.choices("nepalii")));
        eq("sathiI|साथी", String.join("|", e.choices("sathiI")));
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
        Engine personal = new Engine();
        eq("-1", ""+personal.learn("नेपाली"));
        personal.personalize(true);
        eq("नेपाल",personal.choices("nep")[2]);
        int id=personal.learn("नेपाली");
        eq("true",""+(id>=0));
        eq("नेपाली",personal.choices("nep")[2]);
        eq("नेप",personal.choices("nep")[1]);
        eq("NeP",personal.choices("NeP")[0]);
        eq("-1",""+personal.learn("NeP"));
        eq("-1",""+personal.learn("१२५"));
        eq("-1",""+personal.learn("अज्ञातशब्द"));
        personal.personalize(false);
        eq("नेपाल",personal.choices("nep")[2]);
        personal.personalize(true);
        for(int i=0;i<150;i++) personal.learn("नेपाली");
        eq("127",""+personal.count(id));
        personal.personalize(false);
        personal.personalize(true);
        personal.restore(id,12);
        eq("नेपाली",personal.choices("nep")[2]);
        personal.restore(id,0);
        eq("नेपाल",personal.choices("nep")[2]);
        eq("false",""+Engine.mayLearn(1,0x1000000,true));
        eq("false",""+Engine.mayLearn(0x81,0,true));
        eq("false",""+Engine.mayLearn(1,0,false));
        eq("true",""+Engine.mayLearn(1,0,true));
        eq("।", String.valueOf(Engine.fullStop(Engine.NE,true,false)));
        eq(".", String.valueOf(Engine.fullStop(Engine.EN,true,false)));
        eq(".", String.valueOf(Engine.fullStop(Engine.NE,false,false)));
        eq(".", String.valueOf(Engine.fullStop(Engine.NE,true,true)));
        for(String[] example:new String[][]{{"ri","रि","ऋ"},{"kri","क्रि","कृ"},{"am","अम","अं"},{"ah","अह","अः"}}) {
            String[] options=e.choices(example[0]);
            eq(example[0],options[0]);
            eq(example[1],options[1]);
            eq(example[2],options[2]);
        }
        Engine syllables=new Engine();
        for(char c:"BaTau".toCharArray()) syllables.key(c,true);
        eq("BaTau",syllables.pick(0));
        eq("बताऊ",syllables.pick(1));
        eq("बताउ",syllables.pick(2));
        eq("बताऊ ",syllables.space());
        eq("बताउ ",syllables.pick(2));
        eq("बताउ",syllables.choices("bataau")[2]);
        eq("बनाउ",syllables.choices("banau")[2]);
        eq("सिकाउ",syllables.choices("sikau")[2]);
        eq("देखाउ",syllables.choices("dekhau")[2]);
        eq("सुनाउ",syllables.choices("sunau")[2]);
        eq("बोलाउ",syllables.choices("bolau")[2]);
        eq("कौ",syllables.choices("kau")[1]);
        syllables.syllables(false);
        eq("बातौ",syllables.pick(2).trim());
        syllables.syllables(true);
        eq("बताउ ",syllables.pick(2));
        Engine context=new Engine();
        for(char c:"ma".toCharArray()) context.key(c,true);
        context.space();
        context.key('g',true);
        eq("गा",context.key('a',true));
        eq("गर्छु",context.pick(2));
        context.personalize(true);
        context.learn("गाई");
        eq("गर्छु",context.pick(2));
        context.context(false);
        eq("गाई",context.pick(2));
        context.reset();
        context.context(true);
        eq("गाई",context.choices("ga")[2]);
        eq("बताउ",context.choices("batau")[2]);
        for(char c:"ma".toCharArray()) context.key(c,true);
        context.space();
        for(char c:"ja".toCharArray()) context.key(c,true);
        eq("जान्छु",context.pick(2));
        context.reset();
        eq("जाने",context.choices("ja")[2]);
        for(char c:"paani".toCharArray()) context.key(c,true);
        context.space();
        context.key('p',true);
        eq("पिउनु",context.pick(2));
        context.reset();
        for(char c:"khana".toCharArray()) context.key(c,true);
        context.space();
        context.key('k',true);
        context.key('h',true);
        eq("खानु",context.pick(2));
        context.reset();
        eq("खाना",context.choices("kh")[2]);
        eq("बता",context.choices("bata")[2]);
        eq("सिका",context.choices("sika")[1]);
        eq("देखा",context.choices("dekha")[1]);
        Engine mixed=new Engine();
        mixed.personalize(true);
        for(int i=0;i<10;i++) mixed.learn("गाई");
        mixed.syllables(false);
        for(char c:"ma".toCharArray()) mixed.key(c,true);
        mixed.space();
        mixed.key('g',true);
        mixed.key('a',true);
        eq("गर्छु",mixed.pick(2));
        mixed.context(false);
        eq("गाई",mixed.pick(2));
        mixed.syllables(true);
        eq("बताउ",mixed.choices("batau")[2]);
        eq("true",""+(mixed.learn("बताउ")>=0));
        eq("-1",""+mixed.learn("unlisted"));
        System.out.println(count + " checks passed");
    }
}
