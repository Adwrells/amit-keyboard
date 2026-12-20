package amit.keyboard;

import android.app.Activity;
import android.content.*;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;

public final class Setup extends Activity {
    private LinearLayout page;
    private Palette colors;
    private EditText practice;
    private TextView status, heading, detail;
    private Button action;
    private Button english, nepali;
    private SharedPreferences appearance;
    private final SharedPreferences.OnSharedPreferenceChangeListener languageChanged =
        (prefs,key) -> { if ("mode".equals(key)) showLanguage(); };

    private Button languageButton(LinearLayout row, String language, float weight) {
        Button button = new Button(this);
        button.setText(language);
        button.setAllCaps(false);
        button.setTextSize(15);
        button.setMinHeight(dp(48));
        button.setPadding(dp(6),0,dp(6),0);
        button.setStateListAnimator(null);
        button.setOnClickListener(v -> appearance.edit().putString("mode",language).apply());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,-1,weight);
        params.setMargins(dp(2),dp(2),dp(2),dp(2));
        row.addView(button,params);
        return button;
    }

    private void showLanguage() {
        String current=Engine.mode(appearance.getString("mode",null),false);
        for (Button choice : new Button[]{english,nepali}) {
            boolean selected=current.contentEquals(choice.getText());
            choice.setSelected(selected);
            choice.setBackground(rounded(selected ? colors.accent : colors.key,24));
            choice.setTextColor(selected ? colors.onAccent : colors.ink);
            choice.setContentDescription(choice.getText()+(selected ? " selected" : ""));
        }
        practice.setHint(Engine.NE.equals(current) ? "Try namaste → नमस्ते" : "Try typing here");
    }
    private InputMethodManager ime;
    private int step = -1;
    private final View[] progress = new View[3];
    private LinearLayout root;
    private final android.database.ContentObserver inputChanges =
        new android.database.ContentObserver(new android.os.Handler(android.os.Looper.getMainLooper())) {
            @Override public void onChange(boolean selfChange) { update(); }
        };

    private LinearLayout card(int gap) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18),dp(16),dp(18),dp(18));
        box.setBackground(rounded(colors.key,24));
        add(box,gap);
        return box;
    }

    private void rule() {
        View rule=new View(this);
        rule.setBackgroundColor(colors.tone);
        LinearLayout.LayoutParams line=new LinearLayout.LayoutParams(-1,dp(1));
        line.topMargin=dp(14);
        page.addView(rule,line);
    }

    private void predictionOption(PredictionSettings setting, String hint) {
        Switch control=new Switch(this);
        control.setText(setting.label);
        control.setTextColor(colors.ink);
        control.setTextSize(17);
        control.setMinHeight(dp(48));
        control.setChecked(setting.enabled(this));
        control.setOnCheckedChangeListener((button,enabled)->setting.set(this,enabled));
        add(control,12);
        label(hint,14,0,false);
    }

    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    private GradientDrawable rounded(int fill, int radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fill);
        bg.setCornerRadius(dp(radius));
        return bg;
    }

    private void add(View v, int gap) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2);
        p.topMargin = dp(gap);
        page.addView(v,p);
    }

    private TextView label(String value, int size, int gap, boolean bold) {
        TextView t=new TextView(this);
        t.setText(value);
        t.setTextColor(colors.ink);
        t.setTextSize(size);
        t.setLineSpacing(dp(2),1);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        add(t,gap);
        return t;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ime=getSystemService(InputMethodManager.class);
        appearance=getSharedPreferences("appearance",MODE_PRIVATE);
        colors=Palette.read(appearance.getString("theme",null));
        ScrollView scroll=new ScrollView(this);
        if(colors.glass()) scroll.setBackground(Glass.backdrop(colors==Palette.GLASS_DARK,0));
        else scroll.setBackgroundColor(colors.base);
        scroll.setOnApplyWindowInsetsListener((v,insets)-> {
            v.setPadding(0,insets.getSystemWindowInsetTop(),0,insets.getSystemWindowInsetBottom());
            return insets;
        });
        if(colors==Palette.LIGHT || colors==Palette.GLASS_LIGHT) scroll.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        page=new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18),dp(18),dp(18),dp(30));
        page.setFocusableInTouchMode(true);
        scroll.addView(page);
        ImageView icon=new ImageView(this);
        icon.setImageDrawable(getApplicationInfo().loadIcon(getPackageManager()));
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(icon,dp(52),dp(52));
        TextView title=new TextView(this);
        title.setText("Amit Keyboard");
        title.setTextColor(colors.ink);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextSize(26);
        title.setPadding(dp(12),0,0,0);
        header.addView(title);
        add(header,0);
        label("Typing language",16,20,true);
        LinearLayout languages=new LinearLayout(this);
        languages.setBackground(rounded(colors.tone,28));
        languages.setPadding(dp(2),dp(2),dp(2),dp(2));
        english=languageButton(languages,Engine.EN,2);
        nepali=languageButton(languages,Engine.NE,3);
        add(languages,8);
        root=page;
        page=card(16);
        LinearLayout track=new LinearLayout(this);
        for(int i=0;i<3;i++) {
            progress[i]=new View(this);
            LinearLayout.LayoutParams cell=new LinearLayout.LayoutParams(0,dp(6),1);
            if(i>0) cell.leftMargin=dp(6);
            track.addView(progress[i],cell);
        }
        add(track,0);
        status=label("",12,12,true);
        status.setTextColor(colors.accent);
        status.setLetterSpacing(.1f);
        heading=label("",22,4,true);
        detail=label("",15,6,false);
        action=new Button(this);
        action.setAllCaps(false);
        action.setTextSize(16);
        action.setTextColor(colors.onAccent);
        action.setBackground(rounded(colors.accent,28));
        action.setStateListAnimator(null);
        action.setMinHeight(dp(56));
        action.setOnClickListener(v->advance());
        add(action,14);
        practice=new EditText(this);
        practice.setHint("Try typing namaste");
        practice.setTextColor(colors.ink);
        practice.setHintTextColor((colors.ink & 0xffffff) | 0xaa000000);
        practice.setBackground(rounded(colors.base,16));
        practice.setPadding(dp(18),dp(14),dp(18),dp(14));
        practice.setSaveEnabled(false);
        practice.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        practice.setImeOptions(EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        practice.setInputType(1);
        add(practice,14);
        page=root;
        label("Suggestions",19,20,true);
        page=card(8);
        page.setPadding(dp(18),0,dp(18),dp(18));
        predictionOption(PredictionSettings.SYLLABLES,
            "Type batau to choose between बताऊ and बताउ.");
        rule();
        predictionOption(PredictionSettings.CONTEXT,
            "After म, typing ga can suggest गर्छु.");
        rule();
        SharedPreferences feedback=getSharedPreferences(Feedback.BUCKET.name,MODE_PRIVATE);
        Switch learn=new Switch(this);
        learn.setText("Learn from suggestion taps");
        learn.setTextColor(colors.ink);
        learn.setTextSize(17);
        learn.setMinHeight(dp(48));
        learn.setChecked(feedback.getBoolean("enabled",false));
        add(learn,12);
        label("Reorder alternatives using encrypted counts of built-in words you select. Counts stay on this device. Turn off to clear them.",14,2,false);
        Button clear=new Button(this);
        clear.setText("Reset suggestions");
        clear.setAllCaps(false);
        clear.setTextColor(colors.ink);
        clear.setBackground(rounded(colors.tone,22));
        clear.setEnabled(learn.isChecked());
        clear.setVisibility(learn.isChecked()?View.VISIBLE:View.GONE);
        clear.setOnClickListener(v->{
            Feedback.reset(feedback,true);
            Toast.makeText(this,"Suggestion counts cleared",Toast.LENGTH_SHORT).show();
        });
        learn.setOnCheckedChangeListener((button,enabled)->{
            Feedback.reset(feedback,enabled);
            clear.setEnabled(enabled);
            clear.setVisibility(enabled?View.VISIBLE:View.GONE);
        });
        add(clear,12);
        page=root;
        label("Typing tips",19,20,true);
        page=card(8);
        label("Hold Space and release to switch languages. Hold and slide left or right to move the cursor.",15,8,false);
        label("Hold Delete to erase several characters. Tap the arrow above the keys for more suggestions.",15,10,false);
        label("Works offline. Practice text is cleared when you leave this screen.",14,24,false);
        page=root;
        setContentView(scroll);
        page.requestFocus();
    }

    private void update() {
        boolean enabled=false;
        String current=Settings.Secure.getString(getContentResolver(),Settings.Secure.DEFAULT_INPUT_METHOD);
        boolean selected=false;
        for(InputMethodInfo info:ime.getEnabledInputMethodList()) {
            if(getPackageName().equals(info.getPackageName())) {
                enabled=true;
                selected=info.getId().equals(current);
                break;
            }
        }
        step=selected ? 3 : enabled ? 2 : 1;
        for(int i=0;i<3;i++) progress[i].setBackground(rounded(i<step?colors.accent:colors.tone,4));
        status.setText("STEP "+step+" OF 3");
        heading.setText(Engine.setupStep(enabled,selected));
        detail.setText(step==1 ? "In Android settings, turn on Amit Keyboard, review the system prompt, then come back here."
            : step==2 ? "Select Amit Keyboard from the list of input methods."
            : "Pick a language above or hold Space to switch while typing.");
        action.setText(step==1 ? "Open keyboard settings" : step==2 ? "Choose keyboard" : "Start typing");
        practice.setVisibility(step==3 ? View.VISIBLE : View.GONE);
    }

    private void advance() {
        if(step==1) {
            try { startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)); }
            catch(ActivityNotFoundException ex) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
        } else if(step==2) ime.showInputMethodPicker();
        else {
            practice.requestFocus();
            ime.showSoftInput(practice,InputMethodManager.SHOW_IMPLICIT);
        }
    }
    @Override public void onStart() {
        super.onStart();
        getContentResolver().registerContentObserver(Settings.Secure.getUriFor(Settings.Secure.DEFAULT_INPUT_METHOD),false,inputChanges);
        getContentResolver().registerContentObserver(Settings.Secure.getUriFor(Settings.Secure.ENABLED_INPUT_METHODS),false,inputChanges);
        appearance.registerOnSharedPreferenceChangeListener(languageChanged);
        showLanguage();
    }
    @Override public void onResume() { super.onResume(); update(); }
    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if(hasFocus && page!=null) update();
    }
    @Override public void onStop() {
        getContentResolver().unregisterContentObserver(inputChanges);
        appearance.unregisterOnSharedPreferenceChangeListener(languageChanged);
        practice.setText("");
        super.onStop();
    }
}
