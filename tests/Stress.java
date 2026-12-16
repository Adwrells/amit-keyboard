package amit.keyboard;

import java.util.Locale;
import java.util.Random;

final class Stress {
    static int checks;
    static void require(boolean ok, String category) {
        checks++;
        if (!ok) throw new AssertionError(category + " at check " + checks);
    }

    static void token(Engine e, String raw) {
        String[] list = e.choices(raw);
        require(list.length >= 2 && list.length <= 6, "two rows");
        require(raw.equals(list[0]), "exact original");
        require(list[1].equals(e.choices(raw.toLowerCase(Locale.ROOT))[1]), "case");
        for (int i = 1; i < list.length; i++) {
            require(!list[i].isEmpty(), "empty candidate");
            for (int j = 0; j < list[i].length(); j++) {
                char c = list[i].charAt(j);
                require(c >= 0x900 && c <= 0x97f, "script");
            }
            require(i == 1 || !list[i].equals(list[1]), "duplicate");
        }
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        Engine e = new Engine();
        String alphabet = "abcdefghijklmnopqrstuvwxyz";
        for (char a : alphabet.toCharArray()) {
            token(e, "" + a);
            for (char b : alphabet.toCharArray()) {
                token(e, "" + a + b);
                for (char c : alphabet.toCharArray()) token(e, "" + a + b + c);
            }
        }
        for (int n = 0; n < 10000; n++) {
            String s = Integer.toString(10000+n).substring(1);
            String digits = e.choices(s)[1];
            require(digits.length() == 4, "digit width");
            for (int i = 0; i < 4; i++)
                require(digits.charAt(i)-'०' == s.charAt(i)-'0', "digit value");
        }
        for (int flags = 0; flags < 256; flags++) {
            for (int kind : new int[]{0x81,0x91,0xe1,0x12,0x21,0x80001})
                require(!Engine.compose(kind | flags << 12), "private field");
        }
        Random random = new Random(239);
        String raw = "";
        boolean spaced = false;
        for (int step = 0; step < 100000; step++) {
            int op = random.nextInt(10);
            if (op == 0 || raw.length() == 48) {
                e.reset();
                raw = "";
                spaced = false;
            } else if (op <= 3 && !spaced) {
                raw = raw.substring(0, Math.max(0, raw.length()-1));
                require(e.erase().equals(raw.isEmpty() ? "" : e.choices(raw)[1]), "delete");
            } else if (op == 4 && !raw.isEmpty() && !spaced) {
                require(e.space().equals(e.choices(raw)[1] + " "), "space");
                require(e.pick(0).equals(raw + " "), "replacement");
                spaced = true;
            } else {
                char c = alphabet.charAt(random.nextInt(26));
                if (random.nextBoolean()) c = Character.toUpperCase(c);
                raw = (spaced ? "" : raw) + c;
                spaced = false;
                require(e.key(c,true).equals(e.choices(raw)[1]), "append");
            }
            require(e.raw.equals(raw) && e.spaced == spaced, "session");
        }
        for (int i = 0; i < 10000; i++)
            require(Engine.EN.equals(Engine.mode(Engine.mode(Engine.EN,true),true)), "mode");
        System.out.println(checks + " synthetic invariant checks passed");
    }
}
