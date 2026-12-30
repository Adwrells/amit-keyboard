package amit.keyboard;

import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.inputmethodservice.InputMethodService;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.View;
import android.view.MotionEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class Keyboard extends InputMethodService {
    private final Engine engine = new Engine();
    private final Button[] slots = new Button[6];
    private LinearLayout alternatives;
    private Button menu;
    private Button space;
    private Button punctuation;
    private float anchor;
    private boolean holding, moved;
    private final Runnable showCursorHint = () -> {
        if (space != null && holding) space.setText("←   →");
    };

    private void cancelSpace() {
        if (space != null && holding) {
            space.removeCallbacks(showCursorHint);
            space.setPressed(false);
            updateSpace();
        }
        holding = false;
    }

    private boolean spaceTouch(View v, MotionEvent event) {
        int delay = android.view.ViewConfiguration.getLongPressTimeout();
        boolean held = event.getEventTime()-event.getDownTime() >= delay;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                anchor = event.getX();
                holding = true;
                moved = false;
                v.setPressed(true);
                v.postDelayed(showCursorHint, delay);
                break;
            case MotionEvent.ACTION_MOVE:
            case MotionEvent.ACTION_UP:
                if (!holding) break;
                int step = dp(14);
                if (held) {
                    int distance = (int)((event.getX()-anchor)/step);
                    if (distance != 0) {
                        if (!moved) finishWord();
                        moved = true;
                        anchor += distance*step;
                        int code = distance<0 ? KeyEvent.KEYCODE_DPAD_LEFT : KeyEvent.KEYCODE_DPAD_RIGHT;
                        for (int i=0; i<Math.abs(distance); i++) sendDownUpKeyEvents(code);
                    }
                }
                if (event.getActionMasked()==MotionEvent.ACTION_UP) {
                    cancelSpace();
                    if (!moved && event.getX()>=0 && event.getX()<v.getWidth()
                            && event.getY()>=0 && event.getY()<v.getHeight()) {
                        if (held) v.performLongClick();
                        else v.performClick();
                    }
                }
                break;
            default:
                cancelSpace();
        }
        return true;
    }
    private View deleting;
    private final Runnable repeatDelete = new Runnable() {
        @Override public void run() {
            View v = deleting;
            if (v == null || !v.isAttachedToWindow() || !isInputViewShown()) {
                stopDelete();
                return;
            }
            erase();
            if (deleting == v) v.postDelayed(this, 75);
        }
    };

    private void stopDelete() {
        if (deleting == null) return;
        deleting.removeCallbacks(repeatDelete);
        deleting.setPressed(false);
        deleting = null;
    }

    private boolean deleteTouch(View v, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                stopDelete();
                deleting = v;
                v.setPressed(true);
                v.performClick();
                v.postDelayed(repeatDelete, 400);
                break;
            case MotionEvent.ACTION_MOVE:
                if (event.getX()<0 || event.getX()>=v.getWidth()
                        || event.getY()<0 || event.getY()>=v.getHeight()) stopDelete();
                break;
            default:
                stopDelete();
        }
        return true;
    }
    private boolean expanded;
    private LinearLayout panel;
    private TextView bubble;
    private boolean secret;
    private Palette colors;
    private String mode;
    private boolean shift, symbols, moreSymbols, themes, allowed;

    private SharedPreferences prefs() {
        return getSharedPreferences("appearance", MODE_PRIVATE);
    }

    private final SharedPreferences.OnSharedPreferenceChangeListener languageChanged = (settings,key) -> {
        if (!"mode".equals(key)) return;
        String next=Engine.mode(settings.getString(key,null),false);
        if (next.equals(mode)) return;
        if (panel!=null) {
            cancelSpace();
            stopDelete();
            finishWord();
        }
        mode=next;
        if(panel==null) return;
        if(space==null || "choose".equals(next)) render();
        else updateSpace();
    };

    private final SharedPreferences.OnSharedPreferenceChangeListener predictionChanged = (settings,key) -> {
        if (settings == PredictionSettings.SYLLABLES.preferences(this)) {
            engine.syllables(PredictionSettings.SYLLABLES.enabled(this));
        } else {
            if (panel!=null) finishWord();
            engine.context(PredictionSettings.CONTEXT.enabled(this));
        }
        if (panel!=null) refresh();
    };

    @Override public void onCreate() {
        super.onCreate();
        prefs().registerOnSharedPreferenceChangeListener(languageChanged);
        for (PredictionSettings setting:PredictionSettings.values())
            setting.preferences(this).registerOnSharedPreferenceChangeListener(predictionChanged);
        engine.syllables(PredictionSettings.SYLLABLES.enabled(this));
        engine.context(PredictionSettings.CONTEXT.enabled(this));
    }

    @Override public void onDestroy() {
        for (PredictionSettings setting:PredictionSettings.values())
            setting.preferences(this).unregisterOnSharedPreferenceChangeListener(predictionChanged);
        prefs().unregisterOnSharedPreferenceChangeListener(languageChanged);
        super.onDestroy();
    }

    private SharedPreferences feedback() {
        return getSharedPreferences(Feedback.BUCKET.name, MODE_PRIVATE);
    }

    private int session;
    private void loadFeedback(EditorInfo info) {
        int current=++session;
        SharedPreferences settings = feedback();
        boolean enabled = Engine.mayLearn(info.inputType, info.imeOptions,
                settings.getBoolean("enabled", false));
        engine.personalize(false);
        if (!enabled) return;
        Feedback.process(settings,null,values->{
            if(current!=session) return;
            engine.personalize(true);
            for(int i=0;i<values.length;i++) engine.restore(i,values[i]);
            refresh();
        });
    }

    @Override public View onCreateInputView() {
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        bubble = new TextView(this);
        bubble.setGravity(android.view.Gravity.CENTER);
        bubble.setTextSize(28);
        bubble.setTypeface(android.graphics.Typeface.create("sans-serif-medium", 0));
        bubble.setAlpha(0);
        panel.getOverlay().add(bubble);
        // Edge-to-edge IME windows share the bottom strip with system gestures.
        panel.setOnApplyWindowInsetsListener((view, insets) -> {
            android.view.WindowInsets root = view.getRootWindowInsets();
            if (root == null) root = insets;
            view.setPadding(root.getSystemWindowInsetLeft(), 0,
                    root.getSystemWindowInsetRight(), root.getSystemWindowInsetBottom());
            return insets;
        });
        mode = Engine.mode(prefs().getString("mode", null), false);
        colors = Palette.read(prefs().getString("theme", null));
        render();
        return panel;
    }

    @Override public void onStartInput(EditorInfo info, boolean restarting) {
        cancelSpace();
        stopDelete();
        super.onStartInput(info, restarting);
        engine.reset();
        allowed = Engine.compose(info.inputType);
        secret = Engine.secret(info.inputType);
        loadFeedback(info);
        symbols = (info.inputType & 15) == 2 || (info.inputType & 15) == 3;
        shift = themes = moreSymbols = false;
        if (panel != null) render();
    }

    @Override public void onFinishInput() {
        session++;
        engine.personalize(false);
        cancelSpace();
        stopDelete();
        engine.reset();
        refresh();
        super.onFinishInput();
    }

    @Override public void onFinishInputView(boolean finishing) {
        cancelSpace();
        stopDelete();
        finishWord();
        super.onFinishInputView(finishing);
    }

    @Override public void onUpdateSelection(int a, int b, int start, int end, int left, int right) {
        super.onUpdateSelection(a, b, start, end, left, right);
        if (!engine.raw.isEmpty() && (start != end || end != right)) finishWord();
    }

    private void finishWord() {
        if (engine.raw.isEmpty()) return;
        engine.reset();
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.finishComposingText();
        refresh();
    }

    private void choose(String next) {
        finishWord();
        mode = next;
        prefs().edit().putString("mode", next).apply();
        // Keep the existing key targets attached during a language switch.
        if (space == null) render();
        else updateSpace();
    }

    private void updateSpace() {
        if (punctuation != null) {
            char mark = Engine.fullStop(mode, allowed, symbols);
            punctuation.setText(String.valueOf(mark));
            punctuation.setContentDescription(mark == '।' ? "पूर्णविराम" : "Period");
        }
        space.setText(mode);
        space.setContentDescription(mode + " space, hold to switch language");
    }

    private void type(char c) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        // Finish the old word and start the next in one editor update.
        ic.beginBatchEdit();
        try {
            typeInEditor(ic, c);
        } finally {
            ic.endBatchEdit();
        }
    }

    private void typeInEditor(InputConnection ic, char c) {
        boolean token = Character.isLetterOrDigit(c);
        if (c == ' ' && !engine.raw.isEmpty() && !engine.spaced) {
            compose(ic, engine.space());
        } else {
            if (token && engine.spaced) {
                ic.finishComposingText();
            } else if (!token || engine.raw.length() >= 48 ||
                (!engine.raw.isEmpty() && Character.isDigit(engine.raw.charAt(0)) != Character.isDigit(c)))
                finishWord();
            if (token && allowed && Engine.NE.equals(mode)) compose(ic, engine.key(c, true));
            else ic.commitText(String.valueOf(c), 1);
        }
        if (shift) {
            shift = false;
            render();
        }
    }

    private void compose(InputConnection ic, String text) {
        if (!ic.setComposingText(text, 1)) engine.reset();
        refresh();
    }

    private void erase() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        if (engine.raw.isEmpty()) sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
        else if (engine.spaced) {
            engine.spaced = false;
            compose(ic, engine.pick(1));
        } else compose(ic, engine.erase());
    }

    private void select(int index) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null || engine.raw.isEmpty() || index >= engine.choices(engine.raw).length) return;
        String text = engine.pick(index);
        engine.reset();
        if (ic.commitText(text, 1) && index>0 && engine.vocabularySize()>0
                && feedback().getBoolean("enabled",false)) {
            int id = engine.learn(text.trim());
            if (id>=0) Feedback.process(feedback(),engine.knownWord(id),null);
        }
        refresh();
    }

    private void refresh() {
        String[] list = engine.raw.isEmpty() ? null : engine.choices(engine.raw);
        boolean more = list != null && list.length > 3 && !themes;
        if (!more) expanded = false;
        if (alternatives != null) alternatives.setVisibility(expanded ? View.VISIBLE : View.GONE);
        if (menu != null) {
            icon(menu, themes ? Icon.CLOSE : more ? (expanded ? Icon.LESS : Icon.MORE) : Icon.THEME, colors.ink);
            menu.setContentDescription(themes ? "Close themes" : more ?
                    (expanded ? "Fewer suggestions" : "More suggestions") : "Themes");
        }
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] == null) continue;
            boolean show = list != null && i < list.length;
            slots[i].setText(show ? list[i] : "");
            slots[i].setEnabled(show);
        }
    }

    private int dp(int n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }

    private LinearLayout row() {
        LinearLayout row = new LinearLayout(this);
        int height = getResources().getConfiguration().screenHeightDp < 480 ? 40 : 54;
        row.setPadding(dp(4),0,dp(4),0);
        panel.addView(row, -1, dp(height));
        return row;
    }

    private GradientDrawable shape(int fill, int radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fill);
        bg.setCornerRadius(dp(radius));
        return bg;
    }

    private Drawable face(int fill, int radius, boolean pressed) {
        if (!colors.glass()) return shape(fill, radius);
        boolean dark = colors == Palette.GLASS_DARK;
        if (pressed) fill = dark ? 0x4dffffff : 0x33000000;
        return fill == colors.base ? shape(0, 0) : new Glass(fill, dark, dp(12), dp(1));
    }

    private Button icon(Button button, String lines, int color) {
        // An empty single-line button scrolls its foreground out of view.
        button.setSingleLine(false);
        button.setForeground(new Icon(lines, color, dp(24)/24f));
        return button;
    }

    /** Show the pressed letter above the finger. Passwords stay private. */
    private void preview(View key, CharSequence letter) {
        if (secret) return;
        View row = (View)key.getParent();
        int width = key.getWidth()+dp(10), height = dp(50);
        int left = Math.max(0, Math.min(panel.getWidth()-width, row.getLeft()+key.getLeft()-dp(5)));
        int top = Math.max(0, row.getTop()+key.getTop()-height-dp(2));
        bubble.animate().cancel();
        bubble.setText(letter);
        bubble.setTextColor(colors.onAccent);
        bubble.setBackground(shape(colors.accent, 14));
        bubble.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        bubble.layout(left, top, left+width, top+height);
        bubble.setAlpha(1);
    }

    private void hidePreview() {
        bubble.animate().alpha(0).setDuration(90);
    }

    private Button key(LinearLayout row, String label, float weight, int fill, Runnable action) {
        Button button = new Button(this);
        button.setAllCaps(false);
        button.setSingleLine();
        button.setText(label);
        button.setTextSize(label.length() > 4 ? 14 : label.length() > 1 ? 16 : 23);
        button.setTypeface(android.graphics.Typeface.create("sans-serif-medium", 0));
        button.setAutoSizeTextTypeUniformWithConfiguration(10, label.length() > 4 ? 15 :
                label.length() > 1 ? 17 : 23, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
        button.setStateListAnimator(null);
        button.setElevation(fill == colors.base || colors.glass() ? 0 : dp(1));
        button.setTextColor(fill == colors.accent ? colors.onAccent : colors.ink);
        button.setPadding(0, 0, 0, 0);
        StateListDrawable bg = new StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_pressed}, face(fill == colors.tone ? colors.key : colors.tone, 6, true));
        bg.addState(new int[]{}, face(fill, 9, false));
        button.setBackground(bg);
        button.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            action.run();
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, weight);
        lp.setMargins(dp(2), dp(4), dp(2), dp(4));
        row.addView(button, lp);
        return button;
    }

    private void letters(LinearLayout row, String chars) {
        for (char c : chars.toCharArray()) {
            char shown = shift ? Character.toUpperCase(c) : c;
            Button letter = key(row, String.valueOf(shown), 1, colors.key, () -> type(shown));
            // Dispatch on release, without queuing a later Button click between taps.
            letter.setOnTouchListener((view, event) -> {
                switch (event.getActionMasked()) {
                    case android.view.MotionEvent.ACTION_DOWN:
                        view.setPressed(true);
                        preview(view, letter.getText());
                        return true;
                    case android.view.MotionEvent.ACTION_UP:
                        view.setPressed(false);
                        hidePreview();
                        if (event.getX() >= 0 && event.getX() < view.getWidth()
                                && event.getY() >= 0 && event.getY() < view.getHeight())
                            view.performClick();
                        return true;
                    case android.view.MotionEvent.ACTION_CANCEL:
                        view.setPressed(false);
                        hidePreview();
                        return true;
                    default:
                        return true;
                }
            });
        }
    }

    private void render() {
        cancelSpace();
        stopDelete();
        panel.removeAllViews();
        punctuation = null;
        space = null;
        java.util.Arrays.fill(slots, null);
        menu = null;
        alternatives = null;
        panel.setBackground(colors.glass() ? Glass.backdrop(colors == Palette.GLASS_DARK, dp(14)) : shape(colors.base, 14));
        LinearLayout top = row();
        if ("choose".equals(mode)) {
            key(top, Engine.EN, 1, colors.key, () -> choose(Engine.EN));
            key(top, Engine.NE, 1, colors.accent, () -> choose(Engine.NE));
            return;
        }
        if (themes) {
            for (Palette p : Palette.values()) {
                Button choice = key(top, p.label.replace(' ', '\n'), 1, p == colors ? colors.accent : colors.key, () -> {
                    colors = p;
                    prefs().edit().putString("theme", p.label).apply();
                    themes = false;
                    render();
                });
                // A line limit lets the label shrink to fit. Single-line mode would cut it off.
                choice.setSingleLine(false);
                choice.setMaxLines(p.glass() ? 2 : 1);
                choice.setPadding(dp(4), 0, dp(4), 0);
            }
        } else {
            for (int i = 0; i < 3; i++) {
                int index = i;
                slots[i] = key(top, "", 2, colors.base, () -> select(index));
                slots[i].setAutoSizeTextTypeUniformWithConfiguration(11, 20, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
                slots[i].setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            }
        }
        menu = key(top, "", 1, colors.base, () -> {
            if (!themes && !engine.raw.isEmpty() && engine.choices(engine.raw).length > 3) {
                expanded = !expanded;
                refresh();
            } else {
                themes = !themes;
                render();
            }
        });
        if (!themes) {
            alternatives = row();
            if (!colors.glass()) alternatives.setBackground(shape(colors.key, 12));
            for (int i = 3; i < slots.length; i++) {
                int index = i;
                slots[i] = key(alternatives, "", 1, colors.key, () -> select(index));
                slots[i].setElevation(0);
                slots[i].setAutoSizeTextTypeUniformWithConfiguration(11, 19, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
            }
        }
        letters(row(), !symbols ? "qwertyuiop" : moreSymbols ? "~`|^<>{}[]" : "1234567890");
        LinearLayout middle = row();
        middle.setPadding(dp(20), 0, dp(20), 0);
        letters(middle, !symbols ? "asdfghjkl" : moreSymbols ? "\\_=₹€£°×÷" : "@#$%&-+()/");
        LinearLayout lower = row();
        Button left = key(lower, !symbols ? "" : moreSymbols ? "?123" : "=\\<", 1.5f, shift ? colors.accent : colors.tone, () -> {
            if (symbols) moreSymbols = !moreSymbols;
            else shift = !shift;
            render();
        });
        if (!symbols) icon(left, Icon.SHIFT, shift ? colors.onAccent : colors.ink);
        left.setContentDescription(!symbols ? "Shift" : moreSymbols ? "Numbers and symbols" : "More symbols");
        letters(lower, !symbols ? "zxcvbnm" : moreSymbols ? "“”‘’–•…" : "*\"':;!?");
        Button delete = icon(key(lower, "", 1.5f, colors.tone, this::erase), Icon.DELETE, colors.ink);
        delete.setContentDescription("Delete");
        delete.setOnTouchListener(this::deleteTouch);
        LinearLayout bottom = row();
        key(bottom, symbols ? "ABC" : "?123", 1.6f, colors.tone, () -> {
            symbols = !symbols;
            shift = moreSymbols = false;
            render();
        });
        key(bottom, ",", 1, colors.key, () -> type(','));
        space = key(bottom, mode, 5, colors.key, () -> type(' '));
        space.setOnTouchListener(this::spaceTouch);
        space.setOnLongClickListener(v -> {
            choose(Engine.mode(mode, true));
            return true;
        });
        punctuation = key(bottom, ".", 1, colors.key, () -> type(Engine.fullStop(mode, allowed, symbols)));
        updateSpace();
        Button enter = key(bottom, "", 1.6f, colors.accent, () -> {
            finishWord();
            if (!sendDefaultEditorAction(true)) sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER);
        });
        icon(enter, Icon.ENTER, colors.onAccent).setContentDescription("Enter");
        refresh();
    }
}
