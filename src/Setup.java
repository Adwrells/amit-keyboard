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
    private InputMethodManager ime;
    private int step = -1;
    private final View[] progress = new View[3];
    private LinearLayout root;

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
        colors=Palette.read(getSharedPreferences("appearance",MODE_PRIVATE).getString("theme",null));
        ScrollView scroll=new ScrollView(this);
        scroll.setBackgroundColor(colors.base);
        scroll.setOnApplyWindowInsetsListener((v,insets)-> {
            v.setPadding(0,insets.getSystemWindowInsetTop(),0,insets.getSystemWindowInsetBottom());
            return insets;
        });
        if(colors==Palette.LIGHT) scroll.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        page=new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(24),dp(28),dp(24),dp(30));
        page.setFocusableInTouchMode(true);
        scroll.addView(page);
        ImageView icon=new ImageView(this);
        icon.setImageDrawable(getApplicationInfo().loadIcon(getPackageManager()));
        page.addView(icon,dp(68),dp(68));
        label("Amit Keyboard",32,14,true);
        label("English and Romanized Nepali",16,2,false);
        root=page;
        LinearLayout card=new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20),dp(20),dp(20),dp(20));
        card.setBackground(rounded(colors.key,28));
        add(card,24);
        page=card;
        LinearLayout track=new LinearLayout(this);
        for(int i=0;i<3;i++) {
            progress[i]=new View(this);
            LinearLayout.LayoutParams cell=new LinearLayout.LayoutParams(0,dp(6),1);
            if(i>0) cell.leftMargin=dp(6);
            track.addView(progress[i],cell);
        }
        add(track,0);
        status=label("",13,18,true);
        status.setTextColor(colors.accent);
        status.setLetterSpacing(.1f);
        heading=label("",23,8,true);
        detail=label("",16,8,false);
        action=new Button(this);
        action.setAllCaps(false);
        action.setTextSize(16);
        action.setTextColor(colors.onAccent);
        action.setBackground(rounded(colors.accent,28));
        action.setStateListAnimator(null);
        action.setMinHeight(dp(56));
        action.setOnClickListener(v->advance());
        add(action,20);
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
        label("Typing tips",19,30,true);
        label("Hold Space and release to switch languages. Hold and slide left or right to move the cursor.",15,8,false);
        label("Hold Delete to erase several characters. Tap the arrow above the keys for more suggestions.",15,10,false);
        label("Works offline. Practice text is cleared when you leave this screen.",14,24,false);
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
            : "Choose your language on the keyboard. In Romanized Nepali, type namaste for नमस्ते.");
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
    @Override public void onResume() { super.onResume(); update(); }
    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if(hasFocus && page!=null) update();
    }
    @Override public void onStop() {
        practice.setText("");
        super.onStop();
    }
}
