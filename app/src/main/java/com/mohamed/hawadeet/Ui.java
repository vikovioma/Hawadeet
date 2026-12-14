package com.mohamed.hawadeet;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.ClickableSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Small helpers that build the app's views in code. */
public final class Ui {
    private Ui() {}

    public static final int MATCH = LinearLayout.LayoutParams.MATCH_PARENT;
    public static final int WRAP = LinearLayout.LayoutParams.WRAP_CONTENT;

    private static final Pattern LINK = Pattern.compile("\\[\\[([^\\]|]+)(?:\\|([^\\]]+))?\\]\\]");
    private static final Pattern EMOJI = Pattern.compile(
            "[\\x{1F000}-\\x{1FFFF}\\x{2600}-\\x{27BF}\\x{2B00}-\\x{2BFF}\\x{2300}-\\x{23FF}"
                    + "\\x{2190}-\\x{21FF}\\x{FE0F}\\x{200D}\\x{20E3}]");

    public static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                c.getResources().getDisplayMetrics()));
    }

    public static TextView text(Context c, Theme t, CharSequence s, float sp, boolean bold, int color) {
        TextView tv = new TextView(c);
        tv.setText(s);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTypeface(bold ? t.bold(c) : t.regular(c));
        tv.setTextColor(color);
        tv.setTextDirection(View.TEXT_DIRECTION_RTL);
        tv.setGravity(Gravity.START);
        tv.setIncludeFontPadding(true);
        return tv;
    }

    public static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return l;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    public static LinearLayout.LayoutParams lp(int w, int h, float weight) {
        return new LinearLayout.LayoutParams(w, h, weight);
    }

    public static LinearLayout.LayoutParams margins(LinearLayout.LayoutParams p, int l, int t, int r, int b) {
        p.setMargins(l, t, r, b);
        return p;
    }

    public static GradientDrawable shape(Context c, int fill, float radiusDp, int stroke, float strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(c, radiusDp));
        if (stroke != 0 && strokeDp > 0) g.setStroke(dp(c, strokeDp), stroke);
        return g;
    }

    /** Card background: a soft drop under it in the bright look, a thin border in the night look. */
    public static Drawable card(Context c, Theme t, int fill) {
        if (t.dark) {
            return shape(c, fill, t.radiusDp, t.border, 1);
        }
        LayerDrawable ld = new LayerDrawable(new Drawable[]{
                shape(c, t.shadow, t.radiusDp, 0, 0),
                shape(c, fill, t.radiusDp, 0, 0)});
        ld.setLayerInset(1, 0, 0, 0, dp(c, 5));
        return ld;
    }

    private static Drawable pressable(Drawable base, boolean darkRipple) {
        return new RippleDrawable(ColorStateList.valueOf(darkRipple ? 0x22000000 : 0x33FFFFFF), base, null);
    }

    public static TextView primaryButton(Context c, Theme t, String label) {
        TextView b = text(c, t, label, 17, true, t.onPrimary);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(c, 54));
        b.setPadding(dp(c, 20), 0, dp(c, 20), 0);
        b.setBackground(pressable(shape(c, t.primary, t.buttonRadiusDp, 0, 0), t.dark));
        b.setClickable(true);
        b.setFocusable(true);
        return b;
    }

    public static TextView secondaryButton(Context c, Theme t, String label) {
        TextView b = text(c, t, label, 17, true, t.dark ? t.text : t.primary);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(c, 54));
        b.setPadding(dp(c, 16), 0, dp(c, 16), 0);
        b.setBackground(pressable(shape(c, Color.TRANSPARENT, t.buttonRadiusDp, t.primary, 2), true));
        b.setClickable(true);
        b.setFocusable(true);
        return b;
    }

    public static TextView smallButton(Context c, Theme t, String label, String description) {
        TextView b = text(c, t, label, 17, true, t.text);
        b.setGravity(Gravity.CENTER);
        b.setMinWidth(dp(c, 48));
        b.setMinHeight(dp(c, 48));
        b.setPadding(dp(c, 10), 0, dp(c, 10), 0);
        int stroke = t.dark ? t.border : 0x1F000000;
        b.setBackground(pressable(shape(c, t.surface, Math.min(t.buttonRadiusDp, 24), stroke, 1), true));
        b.setClickable(true);
        b.setFocusable(true);
        b.setContentDescription(description);
        return b;
    }

    public static void setEnabled(View v, boolean enabled) {
        v.setEnabled(enabled);
        v.setAlpha(enabled ? 1f : 0.35f);
    }

    /** Turns [[key]] or [[key|label]] into colored words that open the info page. */
    public static CharSequence linkify(final Activity a, final Theme t, String raw) {
        SpannableStringBuilder sb = new SpannableStringBuilder();
        Matcher m = LINK.matcher(raw);
        int last = 0;
        while (m.find()) {
            sb.append(raw, last, m.start());
            final String key = m.group(1);
            String label = m.group(2) != null ? m.group(2) : key;
            int start = sb.length();
            sb.append(label);
            sb.setSpan(new ClickableSpan() {
                @Override public void onClick(View widget) { InfoActivity.open(a, key); }
                @Override public void updateDrawState(TextPaint p) {
                    p.setColor(t.link);
                    p.setUnderlineText(true);
                    p.setFakeBoldText(true);
                }
            }, start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            last = m.end();
        }
        sb.append(raw.substring(last));
        return sb;
    }

    /** The story text without link marks and emoji, for reading aloud. */
    public static String plain(String raw) {
        Matcher m = LINK.matcher(raw);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String label = m.group(2) != null ? m.group(2) : m.group(1);
            m.appendReplacement(sb, Matcher.quoteReplacement(label));
        }
        m.appendTail(sb);
        return EMOJI.matcher(sb.toString()).replaceAll("");
    }

    public static String episodes(int n) {
        return n + ((n >= 3 && n <= 10) ? " حلقات" : " حلقة");
    }
}
