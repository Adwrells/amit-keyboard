package amit.keyboard;

final class Alphabet {
    static int count;
    static void taps(String keys, String expected) {
        Engine e = new Engine();
        String before = "", current = "";
        for (char c : keys.toCharArray()) {
            if (!e.key(c,false).equals(String.valueOf(c))) throw new AssertionError("English "+keys);
            before=current;
            current=e.key(c,true);
        }
        if(!expected.equals(current) || !keys.equals(e.pick(0)))
            throw new AssertionError(keys+" expected "+expected+" got "+current);
        if(!before.equals(e.erase())) throw new AssertionError("Backspace "+keys);
        e.key(keys.charAt(keys.length()-1),true);
        if(!(expected+" ").equals(e.space())) throw new AssertionError("Space "+keys);
        count++;
    }
    static void row(String keys, String letters) {
        String[] input=keys.split(" "), output=letters.split(" ");
        if(input.length!=output.length) throw new AssertionError("incomplete row");
        for(int i=0;i<input.length;i++) taps(input[i],output[i]);
    }
    static void alternative(String keys, String usual, String alternate) {
        Engine e=new Engine();
        String prefix="";
        for(char c:keys.toCharArray()){
            prefix=e.raw;
            e.key(c,true);
        }
        if(!keys.equals(e.pick(0)) || !usual.equals(e.pick(1)) ||
                e.choices(keys).length<3 || !alternate.equals(e.pick(2)))
            throw new AssertionError("missing alternative for "+keys);
        e.erase();
        if(!prefix.equals(e.raw)) throw new AssertionError("erase "+keys);
        e.key(keys.charAt(keys.length()-1),true);
        if(!(usual+" ").equals(e.space()) || !(alternate+" ").equals(e.pick(2)))
            throw new AssertionError("replacement "+keys);
        count++;
    }
    public static void main(String[] args) {
        row("a aa i ee u oo rri e ai o au","अ आ इ ई उ ऊ ऋ ए ऐ ओ औ");
        row("k kh g gh ng","क ख ग घ ङ");
        row("c ch j jh ny","च छ ज झ ञ");
        row("tt tth dd ddh nn","ट ठ ड ढ ण");
        row("t th d dh n","त थ द ध न");
        row("p ph b bh m","प फ ब भ म");
        row("y r l v sh ss s h","य र ल व श ष स ह");
        row("ksh tr gy shr","क्ष त्र ज्ञ श्र");
        row("ka ki kee ku koo krri ke kai ko kau","का कि की कु कू कृ के कै को कौ");
        row("axm axn axh kxm kxn kxh kxv","अं अँ अः कं कँ कः क्");
        row("0 1 2 3 4 5 6 7 8 9","० १ २ ३ ४ ५ ६ ७ ८ ९");
        if(count!=75) throw new AssertionError("incomplete alphabet");
        String[] bases="k kh g gh ng c ch j jh ny tt tth dd ddh nn t th d dh n p ph b bh m y r l v sh ss s h".split(" ");
        String letters="कखगघङचछजझञटठडढणतथदधनपफबभमयरलवशषसह";
        String[] endings="aa i ee u oo rri e ai o au xm xn xh xv".split(" ");
        String marks="ािीुूृेैोौंँः्";
        for(int i=0;i<33;i++) for(int j=0;j<14;j++) {
            String keys=bases[i]+endings[j];
            String expected=""+letters.charAt(i)+marks.charAt(j);
            if(keys.equals("gai") || keys.equals("dai") || keys.equals("bhai")) {
                Engine e=new Engine();
                for(char c:keys.toCharArray()) e.key(c,true);
                String word=keys.equals("gai")?"गाई":keys.equals("dai")?"दाइ":"भाइ";
                if(!e.pick(1).equals(word) || !e.pick(2).equals(expected)) throw new AssertionError(keys);
                count++;
            } else taps(keys,expected);
        }
        if(count!=537) throw new AssertionError("incomplete sign matrix");
        // Explicit halant keeps both sides distinct, even where tt normally means ट.
        for(int i=0;i<33;i++) for(int j=0;j<33;j++)
            taps(bases[i]+"xv"+bases[j],""+letters.charAt(i)+"्"+letters.charAt(j));
        row("kxvri sxvta kxvss txvr jxvny shxvr kxvtxvr kshxv gyxv trxv shrxv",
            "क्रि स्ता क्ष त्र ज्ञ श्र क्त्र क्ष् ज्ञ् त्र् श्र्");
        if(count!=1637) throw new AssertionError("incomplete half-letter matrix");
        row("ii uu","ई ऊ");
        for(int i=0;i<bases.length;i++) {
            taps(bases[i]+"ii",letters.charAt(i)+"ी");
            taps(bases[i]+"uu",letters.charAt(i)+"ू");
        }
        row("kshii gyuu shrii tree","क्षी ज्ञू श्री त्री");
        row("kshitij gyan jigyasa aksh kshxvri","क्षितिज ज्ञान जिज्ञासा अक्ष क्ष्रि");
        row("krripaa rritu krri","कृपा ऋतु कृ");
        row("kaksha kakshaa tribhuj shri yuddha kripa rishi karma prapta swachchha suraksha ram",
            "कक्षा कक्षा त्रिभुज श्री युद्ध कृपा ऋषि कर्म प्राप्त स्वच्छ सुरक्षा राम");
        alternative("Ksa","क्सा","क्ष");
        alternative("ks","क्स","क्ष");
        alternative("KSA","क्सा","क्ष");
        alternative("ksi","क्सि","क्षि");
        alternative("ksii","क्सी","क्षी");
        alternative("ksitij","क्सितिज","क्षितिज");
        alternative("ksha","क्षा","क्ष");
        alternative("jna","ज्ना","ज्ञ");
        alternative("sri","स्रि","श्री");
        alternative("s","स","श");
        if(!java.util.Arrays.asList(new Engine().choices("s")).contains("ष"))
            throw new AssertionError("missing retroflex s");
        rowAlternatives("t th d dh n r i u","त थ द ध न र इ उ","ट ठ ड ढ ण ऋ ई ऊ");
        rowAlternatives("ta tha da dha na sa","ता था दा धा ना सा","त थ द ध न स");
        rowAlternatives("ti dhu nii su","ति धु नी सु","टि ढु णी शु");
        for(String sample:new String[]{"n:णङञ","na:णङञ","ta:ट","tha:ठ","da:ड","dha:ढ","sa:शष"}){
            String[] pair=sample.split(":");
            java.util.List<String> list=java.util.Arrays.asList(new Engine().choices(pair[0]));
            for(char c:pair[1].toCharArray()) if(!list.contains(""+c))
                throw new AssertionError("missing marked form for "+pair[0]);
        }
        row("batau bataau","बताऊ बताऊ");
        System.out.println(count+" mandatory Nepali tap sequences passed");
    }

    static void rowAlternatives(String keys,String usual,String alternatives) {
        String[] inputs=keys.split(" "), first=usual.split(" "), second=alternatives.split(" ");
        for(int i=0;i<inputs.length;i++) alternative(inputs[i],first[i],second[i]);
    }
}
