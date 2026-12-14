package com.mohamed.hawadeet;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Loads the stories and the info pages from the app's assets folder. */
public final class Repo {
    private Repo() {}

    /** To add a section: put its JSON file in assets and add its name here. */
    private static final String[] FILES = {"pharaohs", "prophets", "animals", "scientists", "wonders"};

    public static final class Category {
        public String id, title, subtitle, emoji;
        public int index;
        public final List<Story> stories = new ArrayList<>();
    }

    public static final class Story {
        public String title, scene, text, next;
        public String[] lessons;
        public int index;
        public Category category;
    }

    private static List<Category> categories;
    private static JSONObject glossary;

    public static synchronized List<Category> categories(Context c) {
        if (categories != null) return categories;
        List<Category> list = new ArrayList<>();
        for (int i = 0; i < FILES.length; i++) {
            try {
                JSONObject o = new JSONObject(read(c, FILES[i] + ".json"));
                Category cat = new Category();
                cat.id = o.getString("id");
                cat.title = o.getString("title");
                cat.subtitle = o.optString("subtitle", "");
                cat.emoji = o.optString("emoji", "📖");
                cat.index = list.size();
                JSONArray arr = o.getJSONArray("stories");
                for (int j = 0; j < arr.length(); j++) {
                    JSONObject s = arr.getJSONObject(j);
                    Story st = new Story();
                    st.title = s.getString("title");
                    st.scene = s.optString("scene", "📖");
                    st.text = s.getString("text");
                    st.next = s.optString("next", "");
                    JSONArray les = s.optJSONArray("lessons");
                    st.lessons = new String[les == null ? 0 : les.length()];
                    for (int k = 0; k < st.lessons.length; k++) st.lessons[k] = les.getString(k);
                    st.index = j;
                    st.category = cat;
                    cat.stories.add(st);
                }
                list.add(cat);
            } catch (Exception e) {
                // A broken file should not crash the whole app; skip it.
            }
        }
        categories = list;
        return list;
    }

    public static Story story(Context c, int cat, int idx) {
        List<Category> cats = categories(c);
        if (cat < 0 || cat >= cats.size()) return null;
        List<Story> st = cats.get(cat).stories;
        if (idx < 0 || idx >= st.size()) return null;
        return st.get(idx);
    }

    public static synchronized JSONObject info(Context c, String key) {
        try {
            if (glossary == null) glossary = new JSONObject(read(c, "glossary.json"));
            return glossary.optJSONObject(key);
        } catch (Exception e) {
            return null;
        }
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("progress", Context.MODE_PRIVATE);
    }

    public static boolean isRead(Context c, Story s) {
        return prefs(c).getBoolean(s.category.id + ":" + s.index, false);
    }

    public static void markRead(Context c, Story s) {
        prefs(c).edit().putBoolean(s.category.id + ":" + s.index, true).apply();
    }

    /** Today's story: the first episode of the first section not read yet. */
    public static Story today(Context c) {
        List<Category> cats = categories(c);
        if (cats.isEmpty()) return null;
        for (Story s : cats.get(0).stories) {
            if (!isRead(c, s)) return s;
        }
        List<Story> all = cats.get(0).stories;
        long day = System.currentTimeMillis() / 86_400_000L;
        return all.isEmpty() ? null : all.get((int) (day % all.size()));
    }

    private static String read(Context c, String name) throws Exception {
        try (InputStream in = c.getAssets().open(name)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}
