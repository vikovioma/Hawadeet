package com.mohamed.hawadeet;

import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

/** Home: today's story and the sections. */
public class MainActivity extends BaseActivity {

    @Override
    protected boolean refreshOnResume() { return true; }

    @Override
    protected void build() {
        int pad = Ui.dp(this, 18);
        LinearLayout col = Ui.column(this);
        col.setPadding(pad, Ui.dp(this, 20), pad, Ui.dp(this, 28));

        // Header: name of the app and the day/night switch
        LinearLayout header = Ui.row(this);
        LinearLayout titles = Ui.column(this);
        titles.addView(Ui.text(this, t, "حواديت", 36, true, t.text));
        titles.addView(Ui.text(this, t, "كل يوم حدوتة جديدة", 17, false, t.muted));
        header.addView(titles, Ui.lp(0, Ui.WRAP, 1));
        header.addView(themeButton());
        col.addView(header);

        // Today's story
        final Repo.Story today = Repo.today(this);
        if (today != null) {
            LinearLayout hero = Ui.column(this);
            hero.setBackground(Ui.card(this, t, t.hero));
            int hp = Ui.dp(this, 18);
            hero.setPadding(hp, hp, hp, hp + (t.dark ? 0 : Ui.dp(this, 5)));
            hero.addView(Ui.text(this, t, "حدوتة النهارده", 14, true, t.ink[0]));
            TextView title = Ui.text(this, t, today.title, 24, true, t.text);
            hero.addView(title, Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Ui.dp(this, 4), 0, 0));
            hero.addView(Ui.text(this, t, today.category.title + " · الحلقة " + (today.index + 1), 15, false, t.muted));
            LinearLayout btnRow = Ui.row(this);
            TextView read = Ui.primaryButton(this, t, "اقرا دلوقتي");
            read.setOnClickListener(v -> StoryActivity.open(this, today.category.index, today.index));
            btnRow.addView(read, Ui.lp(Ui.WRAP, Ui.WRAP));
            hero.addView(btnRow, Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Ui.dp(this, 12), 0, 0));
            col.addView(hero, Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Ui.dp(this, 20), 0, 0));
        }

        col.addView(Ui.text(this, t, "الأقسام", 20, true, t.text),
                Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Ui.dp(this, 24), 0, Ui.dp(this, 10)));

        // Sections: the first one full width, then two per row
        List<Repo.Category> cats = Repo.categories(this);
        int gap = Ui.dp(this, 12);
        LinearLayout pairRow = null;
        for (int i = 0; i < cats.size(); i++) {
            View card = categoryCard(cats.get(i));
            if (i == 0) {
                col.addView(card, Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, 0, 0, gap));
                continue;
            }
            if (pairRow == null) {
                pairRow = Ui.row(this);
                pairRow.setGravity(Gravity.TOP);
                pairRow.setBaselineAligned(false);
                col.addView(pairRow, Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, 0, 0, gap));
                pairRow.addView(card, Ui.lp(0, Ui.MATCH, 1));
            } else {
                pairRow.addView(card, Ui.margins(Ui.lp(0, Ui.MATCH, 1), gap, 0, 0, 0));
                pairRow = null;
            }
        }
        if (pairRow != null) {
            // Odd count: keep the last card half width
            pairRow.addView(new View(this), Ui.margins(Ui.lp(0, 1, 1), gap, 0, 0, 0));
        }

        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.addView(col);
        setContentRoot(sv);
    }

    private View categoryCard(final Repo.Category c) {
        int k = c.index % t.tints.length;
        LinearLayout card = Ui.column(this);
        card.setBackground(Ui.card(this, t, t.tints[k]));
        int p = Ui.dp(this, 16);
        card.setPadding(p, p, p, p + (t.dark ? 0 : Ui.dp(this, 5)));
        card.setMinimumHeight(Ui.dp(this, 120));
        card.addView(Ui.text(this, t, c.emoji, 30, false, t.ink[k]));
        card.addView(Ui.text(this, t, c.title, 19, true, t.text),
                Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Ui.dp(this, 6), 0, 0));
        card.addView(Ui.text(this, t, Ui.episodes(c.stories.size()), 14, false, t.dark ? t.ink[k] : t.muted));
        card.setClickable(true);
        card.setFocusable(true);
        card.setContentDescription(c.title);
        card.setOnClickListener(v -> {
            Intent i = new Intent(this, CategoryActivity.class);
            i.putExtra("cat", c.index);
            startActivity(i);
        });
        return card;
    }
}
