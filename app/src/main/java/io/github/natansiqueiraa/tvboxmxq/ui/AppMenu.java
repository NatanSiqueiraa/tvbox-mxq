package io.github.natansiqueiraa.tvboxmxq.ui;

import android.app.Activity;
import android.app.AlertDialog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import io.github.natansiqueiraa.tvboxmxq.R;
import io.github.natansiqueiraa.tvboxmxq.data.App;
import io.github.natansiqueiraa.tvboxmxq.data.Prefs;

/** Menu que aparece ao segurar OK ou o clique sobre um app. */
public final class AppMenu {

    private final Activity activity;
    private final Prefs prefs;
    private final Runnable onChanged;
    private final List<String> labels = new ArrayList<>();
    private final List<Runnable> actions = new ArrayList<>();

    private AppMenu(Activity activity, Runnable onChanged) {
        this.activity = activity;
        this.prefs = new Prefs(activity);
        this.onChanged = onChanged;
    }

    public static void show(Activity activity, App app, Runnable onChanged) {
        new AppMenu(activity, onChanged).build(app);
    }

    private void build(App app) {
        String pkg = app.packageName;
        List<String> favorites = prefs.getFavorites();
        int index = favorites.indexOf(pkg);

        add(R.string.menu_open, () -> Ui.launch(activity, app));
        if (prefs.getHidden().contains(pkg)) {
            add(R.string.menu_unhide, () -> {
                prefs.setHidden(pkg, false);
                onChanged.run();
            });
        } else if (index < 0) {
            add(R.string.menu_add_favorite, () -> {
                favorites.add(pkg);
                save(favorites);
            });
        } else {
            if (index > 0) {
                add(R.string.menu_move_left, () -> swap(favorites, index, index - 1));
            }
            if (index < favorites.size() - 1) {
                add(R.string.menu_move_right, () -> swap(favorites, index, index + 1));
            }
            add(R.string.menu_remove_favorite, () -> {
                favorites.remove(pkg);
                save(favorites);
            });
        }
        if (!prefs.getHidden().contains(pkg)) {
            add(R.string.menu_hide, () -> {
                favorites.remove(pkg);
                prefs.setHidden(pkg, true);
                save(favorites);
            });
        }
        add(R.string.menu_app_info, () -> Ui.openAppInfo(activity, pkg));

        new AlertDialog.Builder(activity)
                .setTitle(app.label)
                .setItems(labels.toArray(new String[0]), (dialog, which) -> actions.get(which).run())
                .show();
    }

    private void add(int label, Runnable action) {
        labels.add(activity.getString(label));
        actions.add(action);
    }

    private void swap(List<String> favorites, int from, int to) {
        Collections.swap(favorites, from, to);
        save(favorites);
    }

    private void save(List<String> favorites) {
        prefs.setFavorites(favorites);
        onChanged.run();
    }
}
