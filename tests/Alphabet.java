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
        System.out.println(count+" mandatory Nepali tap sequences passed");
    }
}
