package com.mohamed.hawadeet;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.text.method.LinkMovementMethod;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;

/** A short page about a person, place or fact that was tapped in a story. */
public class InfoActivity extends BaseActivity {

    public static void open(Activity from, String key) {
        Intent i = new Intent(from, InfoActivity.class);
        i.putExtra("key", key);
        from.startActivity(i);
    }

    @Override
    protected void build() {
        String key = getIntent().getStringExtra("key");
        if (key == null) { finish(); return; }
        JSONObject info = Repo.info(this, key);
        String emoji = info != null ? info.optString("emoji", "📌") : "📌";
        String text = info != null ? info.optString("text", "") : "";
        if (text.isEmpty()) text = "لسه مفيش معلومات عن ده.. قريب هنضيفها!";

        LinearLayout col = Ui.column(this);
        int pad = Ui.dp(this, 20);
        col.setPadding(pad, Ui.dp(this, 14), pad, Ui.dp(this, 28));

        LinearLayout top = Ui.row(this);
        top.addView(backButton());
        top.addView(Ui.text(this, t, "تعرف إيه عن…", 16, false, t.muted),
                Ui.margins(Ui.lp(0, Ui.WRAP, 1), Ui.dp(this, 12), 0, 0, 0));
        col.addView(top);

        TextView pic = Ui.text(this, t, emoji, 64, false, t.text);
        pic.setGravity(Gravity.CENTER);
        pic.setBackground(Ui.shape(this, t.hero, t.radiusDp, t.dark ? t.border : 0, 1));
        col.addView(pic, Ui.margins(Ui.lp(Ui.MATCH, Ui.dp(this, 150)), 0, Ui.dp(this, 16), 0, 0));

        col.addView(Ui.text(this, t, key, 28, true, t.text),
                Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Ui.dp(this, 18), 0, Ui.dp(this, 8)));

        TextView body = Ui.text(this, t, Ui.linkify(this, t, text), Theme.fontSize(this), false, t.text);
        body.setLineSpacing(0, 1.55f);
        body.setMovementMethod(LinkMovementMethod.getInstance());
        body.setHighlightColor(Color.TRANSPARENT);
        col.addView(body);

        TextView back = Ui.primaryButton(this, t, "رجوع للحدوتة");
        back.setOnClickListener(v -> finish());
        col.addView(back, Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Ui.dp(this, 28), 0, 0));

        ScrollView sv = new ScrollView(this);
        sv.addView(col);
        setContentRoot(sv);
    }
}
