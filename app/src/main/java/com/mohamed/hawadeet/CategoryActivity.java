package com.mohamed.hawadeet;

import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

/** One section: the list of its episodes. */
public class CategoryActivity extends BaseActivity {

    @Override
    protected boolean refreshOnResume() { return true; }

    @Override
    protected void build() {
        int catIndex = getIntent().getIntExtra("cat", 0);
        List<Repo.Category> cats = Repo.categories(this);
        if (catIndex < 0 || catIndex >= cats.size()) { finish(); return; }
        final Repo.Category cat = cats.get(catIndex);
        int k = cat.index % t.ink.length;

        LinearLayout col = Ui.column(this);
        int pad = Ui.dp(this, 18);
        col.setPadding(pad, Ui.dp(this, 14), pad, Ui.dp(this, 28));

        LinearLayout top = Ui.row(this);
        top.addView(backButton());
        TextView title = Ui.text(this, t, cat.emoji + "  " + cat.title, 24, true, t.text);
        top.addView(title, Ui.margins(Ui.lp(0, Ui.WRAP, 1), Ui.dp(this, 12), 0, Ui.dp(this, 8), 0));
        top.addView(themeButton());
        col.addView(top);

        if (!cat.subtitle.isEmpty()) {
            col.addView(Ui.text(this, t, cat.subtitle, 16, false, t.muted),
                    Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Ui.dp(this, 10), 0, Ui.dp(this, 16)));
        }

        for (final Repo.Story s : cat.stories) {
            LinearLayout item = Ui.row(this);
            item.setBackground(Ui.card(this, t, t.surface));
            int p = Ui.dp(this, 14);
            item.setPadding(p, p, p, p + (t.dark ? 0 : Ui.dp(this, 5)));

            TextView pic = Ui.text(this, t, firstEmoji(s.scene), 30, false, t.text);
            pic.setGravity(Gravity.CENTER);
            pic.setBackground(Ui.shape(this, t.dark ? t.tints[k] : t.tints[k], 16, 0, 0));
            item.addView(pic, Ui.lp(Ui.dp(this, 64), Ui.dp(this, 64)));

            LinearLayout texts = Ui.column(this);
            texts.addView(Ui.text(this, t, "الحلقة " + (s.index + 1), 14, true, t.ink[k]));
            texts.addView(Ui.text(this, t, s.title, 19, true, t.text));
            if (Repo.isRead(this, s)) {
                texts.addView(Ui.text(this, t, "✓ قريناها", 14, false, t.muted));
            }
            item.addView(texts, Ui.margins(Ui.lp(0, Ui.WRAP, 1), Ui.dp(this, 14), 0, 0, 0));

            item.setClickable(true);
            item.setFocusable(true);
            item.setContentDescription("الحلقة " + (s.index + 1) + ": " + s.title);
            item.setOnClickListener(v -> StoryActivity.open(this, cat.index, s.index));
            col.addView(item, Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, 0, 0, Ui.dp(this, 12)));
        }

        ScrollView sv = new ScrollView(this);
        sv.addView(col);
        setContentRoot(sv);
    }

    private static String firstEmoji(String scene) {
        if (scene == null || scene.isEmpty()) return "📖";
        int end = scene.offsetByCodePoints(0, 1);
        // keep a following variation selector, if any
        if (end < scene.length() && scene.charAt(end) == '️') end++;
        return scene.substring(0, end);
    }
}
