package amit.keyboard;

/** Handwritten one-word cues. Never retain an editor string. */
final class ContextRanker {
    private enum Cue { NONE, SELF, PRONOUN, WATER, FOOD }
    private Cue cue = Cue.NONE;
    private boolean enabled = true;

    void enable(boolean value) {
        enabled = value;
        clear();
    }

    void clear() { cue = Cue.NONE; }
    boolean active() { return cue != Cue.NONE; }

    void after(String word) {
        clear();
        if (!enabled) return;
        switch(word) {
            case "म": cue = Cue.SELF; break;
            case "हामी": case "तिमी": case "तपाईं": cue = Cue.PRONOUN; break;
            case "पानी": cue = Cue.WATER; break;
            case "खाना": cue = Cue.FOOD; break;
        }
    }

    boolean also() { return cue == Cue.SELF || cue == Cue.PRONOUN; }

    int score(String choice) {
        switch(cue) {
            case SELF: return choice.equals("गर्छु") || choice.equals("जान्छु") ? 4 : 0;
            case WATER: return choice.equals("पिउनु") ? 4 : 0;
            case FOOD: return choice.equals("खानु") ? 4 : 0;
            default: return 0;
        }
    }
}
