package amit.keyboard;

enum Palette {
    LIGHT("Light", 0xffe6e3fb, 0xffffffff, 0xff17152a, 0xffccc7ef, 0xff4941bb, 0xffffffff),
    DARK("Dark", 0xff1b1927, 0xff353344, 0xfff6f4ff, 0xff494563, 0xffc7bfff, 0xff23195d),
    OLED("AMOLED", 0xff000000, 0xff151518, 0xfffafaff, 0xff292638, 0xffb4acff, 0xff191440);

    final String label;
    final int base, key, ink, tone, accent, onAccent;

    Palette(String label, int base, int key, int ink, int tone, int accent, int onAccent) {
        this.label = label;
        this.base = base;
        this.key = key;
        this.ink = ink;
        this.tone = tone;
        this.accent = accent;
        this.onAccent = onAccent;
    }

    static Palette read(String label) {
        for (Palette p : values()) if (p.label.equals(label)) return p;
        return LIGHT;
    }
}
