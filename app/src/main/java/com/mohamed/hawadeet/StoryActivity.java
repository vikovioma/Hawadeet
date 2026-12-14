package com.mohamed.hawadeet;

import android.app.Activity;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.text.method.LinkMovementMethod;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Reading one story: text with tappable words, read aloud, lessons. */
public class StoryActivity extends BaseActivity {

    public static void open(Activity from, int cat, int idx) {
        Intent i = new Intent(from, StoryActivity.class);
        i.putExtra("cat", cat);
        i.putExtra("idx", idx);
        from.startActivity(i);
    }

    private int cat, idx;
    private TextView body, speakButton;
    private TextToSpeech tts;
    private boolean ttsReady, speaking;
    private String lastUtterance;

    @Override
    protected void onCreate(android.os.Bundle state) {
        cat = getIntent().getIntExtra("cat", 0);
        idx = getIntent().getIntExtra("idx", 0);
        if (state != null) idx = state.getInt("idx", idx);
        tts = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.SUCCESS) return;
            int r = tts.setLanguage(new Locale("ar"));
            ttsReady = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED;
            tts.setSpeechRate(0.9f);
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) {}
                @Override public void onDone(String id) {
                    if (id.equals(lastUtterance)) runOnUiThread(() -> setSpeaking(false));
                }
                @Override public void onError(String id) {
                    runOnUiThread(() -> setSpeaking(false));
                }
            });
        });
        super.onCreate(state);
    }

    @Override
    protected void onSaveInstanceState(android.os.Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("idx", idx);
    }

    @Override
    protected void build() {
        stopSpeaking();
        final Repo.Story s = Repo.story(this, cat, idx);
        if (s == null) { finish(); return; }
        Repo.markRead(this, s);
        int k = s.category.index % t.ink.length;

        LinearLayout screen = Ui.column(this);

        // Top bar: back, where we are, text size, day/night
        LinearLayout top = Ui.row(this);
        int pad = Ui.dp(this, 16);
        top.setPadding(pad, Ui.dp(this, 10), pad, Ui.dp(this, 10));
        top.addView(backButton());
        TextView where = Ui.text(this, t, s.category.title + " · الحلقة " + (s.index + 1), 14, false, t.muted);
        where.setMaxLines(2);
        top.addView(where, Ui.margins(Ui.lp(0, Ui.WRAP, 1), Ui.dp(this, 10), 0, Ui.dp(this, 6), 0));
        TextView smaller = Ui.smallButton(this, t, "أ-", "تصغير الخط");
        TextView bigger = Ui.smallButton(this, t, "أ+", "تكبير الخط");
        smaller.setOnClickListener(v -> changeSize(-2));
        bigger.setOnClickListener(v -> changeSize(2));
        top.addView(smaller);
        top.addView(bigger, Ui.margins(Ui.lp(Ui.WRAP, Ui.WRAP), Ui.dp(this, 6), 0, 0, 0));
        top.addView(themeButton(), Ui.margins(Ui.lp(Ui.WRAP, Ui.WRAP), Ui.dp(this, 6), 0, 0, 0));
        screen.addView(top);

        // The story
        LinearLayout content = Ui.column(this);
        content.setPadding(Ui.dp(this, 20), Ui.dp(this, 4), Ui.dp(this, 20), Ui.dp(this, 28));

        TextView scene = Ui.text(this, t, s.scene, 54, false, t.text);
        scene.setGravity(Gravity.CENTER);
        scene.setBackground(Ui.shape(this, t.dark ? t.tints[k] : t.tints[k], t.radiusDp, t.dark ? t.border : 0, 1));
        content.addView(scene, Ui.lp(Ui.MATCH, Ui.dp(this, 160)));

        content.addView(Ui.text(this, t, s.title, 28, true, t.text),
                Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Ui.dp(this, 18), 0, Ui.dp(this, 8)));

        body = Ui.text(this, t, Ui.linkify(this, t, s.text), Theme.fontSize(this), false, t.text);
        body.setLineSpacing(0, 1.55f);
        body.setMovementMethod(LinkMovementMethod.getInstance());
        body.setHighlightColor(Color.TRANSPARENT);
        content.addView(body);

        content.addView(Ui.text(this, t, "👆 الكلمات الملونة دوس عليها، هتفتحلك حكاية عن الشخص أو المكان", 14, false, t.muted),
                Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Ui.dp(this, 16), 0, 0));

        if (s.lessons.length > 0) {
            TextView lessons = Ui.primaryButton(this, t, "⭐  الدروس المستفادة");
            lessons.setOnClickListener(v -> showLessons(s));
            content.addView(lessons, Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Ui.dp(this, 20), 0, 0));
        }

        if (!s.next.isEmpty()) {
            content.addView(Ui.text(this, t, "⏭️  " + s.next, 16, true, t.ink[k]),
                    Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Ui.dp(this, 18), 0, 0));
        }

        ScrollView sv = new ScrollView(this);
        sv.addView(content);
        screen.addView(sv, Ui.lp(Ui.MATCH, 0, 1));

        // Bottom bar: previous, listen, next
        LinearLayout bottom = Ui.row(this);
        bottom.setPadding(pad, Ui.dp(this, 12), pad, Ui.dp(this, 12));
        bottom.setBackground(Ui.shape(this, t.dark ? t.surface : t.surface, 0, 0, 0));
        int count = s.category.stories.size();

        TextView prev = Ui.secondaryButton(this, t, "السابقة");
        Ui.setEnabled(prev, idx > 0);
        prev.setOnClickListener(v -> { if (idx > 0) { idx--; build(); } });

        speakButton = Ui.primaryButton(this, t, "🔊  اسمعها");
        speakButton.setOnClickListener(v -> toggleSpeak(s));

        TextView next = Ui.secondaryButton(this, t, "التالية");
        Ui.setEnabled(next, idx < count - 1);
        next.setOnClickListener(v -> { if (idx < count - 1) { idx++; build(); } });

        int g = Ui.dp(this, 8);
        bottom.addView(prev, Ui.lp(0, Ui.WRAP, 1));
        bottom.addView(speakButton, Ui.margins(Ui.lp(0, Ui.WRAP, 1.3f), g, 0, g, 0));
        bottom.addView(next, Ui.lp(0, Ui.WRAP, 1));
        screen.addView(bottom, Ui.lp(Ui.MATCH, Ui.WRAP));

        setContentRoot(screen);
    }

    private void changeSize(float delta) {
        float size = Math.max(16, Math.min(32, Theme.fontSize(this) + delta));
        Theme.setFontSize(this, size);
        if (body != null) body.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
    }

    private void showLessons(Repo.Story s) {
        final Dialog d = new Dialog(this);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = Ui.column(this);
        int p = Ui.dp(this, 22);
        box.setPadding(p, p, p, p);
        box.setBackground(Ui.shape(this, t.surface, 24, t.dark ? t.border : 0, 1));

        box.addView(Ui.text(this, t, "⭐ الدروس المستفادة", 23, true, t.text));
        box.addView(Ui.text(this, t, "من حدوتة: " + s.title, 15, false, t.muted),
                Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Ui.dp(this, 2), 0, Ui.dp(this, 10)));

        for (int i = 0; i < s.lessons.length; i++) {
            LinearLayout row = Ui.row(this);
            row.setGravity(Gravity.TOP);
            TextView num = Ui.text(this, t, String.valueOf(i + 1), 17, true, t.onPrimary);
            num.setGravity(Gravity.CENTER);
            num.setBackground(Ui.shape(this, t.primary, 18, 0, 0));
            row.addView(num, Ui.lp(Ui.dp(this, 36), Ui.dp(this, 36)));
            TextView line = Ui.text(this, t, s.lessons[i], 19, false, t.text);
            line.setLineSpacing(0, 1.3f);
            row.addView(line, Ui.margins(Ui.lp(0, Ui.WRAP, 1), Ui.dp(this, 12), Ui.dp(this, 2), 0, 0));
            box.addView(row, Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Ui.dp(this, 12), 0, 0));
        }

        TextView ok = Ui.primaryButton(this, t, "تمام 👍");
        ok.setOnClickListener(v -> d.dismiss());
        box.addView(ok, Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Ui.dp(this, 22), 0, 0));

        d.setContentView(box);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = Math.min(getResources().getDisplayMetrics().widthPixels * 9 / 10, Ui.dp(this, 480));
            w.setLayout(width, Ui.WRAP);
        }
        d.show();
    }

    private void toggleSpeak(Repo.Story s) {
        if (speaking) { stopSpeaking(); return; }
        if (!ttsReady) {
            Toast.makeText(this, "صوت اللغة العربية مش متسطب على الموبايل. نزّله من إعدادات «تحويل النص إلى كلام».",
                    Toast.LENGTH_LONG).show();
            try {
                startActivity(new Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA));
            } catch (ActivityNotFoundException ignored) { }
            return;
        }
        List<String> parts = new ArrayList<>();
        parts.add(s.title);
        for (String para : Ui.plain(s.text).split("\\n+")) {
            if (!para.trim().isEmpty()) parts.add(para.trim());
        }
        for (int i = 0; i < parts.size(); i++) {
            String id = "p" + i;
            tts.speak(parts.get(i), i == 0 ? TextToSpeech.QUEUE_FLUSH : TextToSpeech.QUEUE_ADD, null, id);
            lastUtterance = id;
        }
        setSpeaking(true);
    }

    private void stopSpeaking() {
        if (tts != null) tts.stop();
        setSpeaking(false);
    }

    private void setSpeaking(boolean on) {
        speaking = on;
        if (speakButton != null) speakButton.setText(on ? "⏹  وقّف" : "🔊  اسمعها");
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopSpeaking();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }
}
