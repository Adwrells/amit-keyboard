package amit.keyboard;

import android.content.Context;
import android.content.SharedPreferences;

/** Only on/off switches. No editor content or learned data goes here. */
enum PredictionSettings {
    SYLLABLES("amit.syllables", "Syllable suggestions"),
    CONTEXT("amit.context", "Context suggestions");

    final String name, label;
    PredictionSettings(String name, String label) {
        this.name=name;
        this.label=label;
    }

    SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(name,Context.MODE_PRIVATE);
    }

    boolean enabled(Context context) {
        return preferences(context).getBoolean("enabled",true);
    }

    void set(Context context, boolean value) {
        preferences(context).edit().putBoolean("enabled",value).apply();
    }
}
