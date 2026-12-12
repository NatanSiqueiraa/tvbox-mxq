package io.github.natansiqueiraa.tvboxmxq.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Tudo o que a home guarda: favoritos (em ordem), apps ocultos e wallpaper. */
public final class Prefs {

    private static final String FILE = "home";
    private static final String KEY_FAVORITES = "favorites";
    private static final String KEY_HIDDEN = "hidden";
    private static final String KEY_WALLPAPER = "wallpaper";

    private final SharedPreferences prefs;

    public Prefs(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    /** Falso só na primeira abertura, antes de a home sugerir os favoritos. */
    public boolean hasFavorites() {
        return prefs.contains(KEY_FAVORITES);
    }

    public List<String> getFavorites() {
        String saved = prefs.getString(KEY_FAVORITES, "");
        if (saved.isEmpty()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.asList(saved.split(",")));
    }

    public void setFavorites(List<String> packages) {
        prefs.edit().putString(KEY_FAVORITES, TextUtils.join(",", packages)).apply();
    }

    public Set<String> getHidden() {
        // Cópia: o Android não permite alterar o conjunto devolvido por getStringSet.
        return new HashSet<>(prefs.getStringSet(KEY_HIDDEN, new HashSet<>()));
    }

    public void setHidden(String packageName, boolean hidden) {
        Set<String> all = getHidden();
        if (hidden) {
            all.add(packageName);
        } else {
            all.remove(packageName);
        }
        prefs.edit().putStringSet(KEY_HIDDEN, all).apply();
    }

    public String getWallpaper() {
        return prefs.getString(KEY_WALLPAPER, "");
    }

    public void setWallpaper(String id) {
        prefs.edit().putString(KEY_WALLPAPER, id).apply();
    }
}
