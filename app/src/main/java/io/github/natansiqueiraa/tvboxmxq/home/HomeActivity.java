package io.github.natansiqueiraa.tvboxmxq.home;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.github.natansiqueiraa.tvboxmxq.R;
import io.github.natansiqueiraa.tvboxmxq.apps.AllAppsActivity;
import io.github.natansiqueiraa.tvboxmxq.data.App;
import io.github.natansiqueiraa.tvboxmxq.data.AppRepository;
import io.github.natansiqueiraa.tvboxmxq.data.Prefs;
import io.github.natansiqueiraa.tvboxmxq.data.ProcessLimit;
import io.github.natansiqueiraa.tvboxmxq.settings.SettingsActivity;
import io.github.natansiqueiraa.tvboxmxq.ui.AppMenu;
import io.github.natansiqueiraa.tvboxmxq.ui.AppTile;
import io.github.natansiqueiraa.tvboxmxq.ui.Background;
import io.github.natansiqueiraa.tvboxmxq.ui.IconLoader;
import io.github.natansiqueiraa.tvboxmxq.ui.TvActivity;
import io.github.natansiqueiraa.tvboxmxq.ui.Ui;
import io.github.natansiqueiraa.tvboxmxq.wallpaper.Wallpapers;

/** Tela inicial: relógio, favoritos e dois botões. */
public final class HomeActivity extends TvActivity {

    /** Ano mínimo aceitável. Sem bateria de relógio, a box liga em 1970 até achar a internet. */
    private static final int FIRST_VALID_YEAR = 2025;

    private Prefs prefs;
    private ViewGroup favoritesRow;
    private View emptyHint;
    private View processLimitButton;
    private ImageView wallpaperView;

    private String shownWallpaper;
    private List<String> shownFavorites;

    private final BroadcastReceiver packagesChanged = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            reload();
        }
    };

    private final BroadcastReceiver timeChanged = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            showClock();
        }
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_home);
        prefs = new Prefs(this);
        favoritesRow = findViewById(R.id.favorites);
        emptyHint = findViewById(R.id.favorites_empty);
        wallpaperView = findViewById(R.id.wallpaper);

        findViewById(R.id.button_all_apps).setOnClickListener(v -> Ui.open(this, AllAppsActivity.class));
        findViewById(R.id.button_settings).setOnClickListener(v -> Ui.open(this, SettingsActivity.class));

        processLimitButton = findViewById(R.id.button_process_limit);
        processLimitButton.setOnClickListener(v -> {
            Ui.toast(this, R.string.fix_process_limit_help);
            Ui.openFirst(this, new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS),
                    new Intent(Settings.ACTION_SETTINGS));
        });

        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_PACKAGE_ADDED);
        filter.addAction(Intent.ACTION_PACKAGE_REMOVED);
        filter.addAction(Intent.ACTION_PACKAGE_CHANGED);
        filter.addDataScheme("package");
        registerReceiver(packagesChanged, filter);
        registerReceiver(timeChanged, new IntentFilter(Intent.ACTION_TIME_CHANGED));

        reload();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Ui.fadeIn(findViewById(R.id.content));
        processLimitButton.setVisibility(ProcessLimit.isRestricted() ? View.VISIBLE : View.GONE);
        showClock();
        String wallpaper = prefs.getWallpaper();
        if (!wallpaper.equals(shownWallpaper)) {
            shownWallpaper = wallpaper;
            Wallpapers.show(wallpaperView, wallpaper);
        }
        if (shownFavorites != null && !shownFavorites.equals(prefs.getFavorites())) {
            reload();
        }
    }

    @Override
    protected void onDestroy() {
        unregisterReceiver(packagesChanged);
        unregisterReceiver(timeChanged);
        super.onDestroy();
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level >= TRIM_MEMORY_BACKGROUND) {
            IconLoader.clear();
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        focusFirstFavorite();
    }

    /** Na tela inicial, Voltar não tem para onde ir. */
    @Override
    public void onBackPressed() {
        focusFirstFavorite();
    }

    /** Troca uma hora claramente errada por um aviso, até o Android acertar o relógio. */
    private void showClock() {
        boolean valid = Calendar.getInstance().get(Calendar.YEAR) >= FIRST_VALID_YEAR;
        findViewById(R.id.clock).setVisibility(valid ? View.VISIBLE : View.GONE);
        findViewById(R.id.date).setVisibility(valid ? View.VISIBLE : View.GONE);
        findViewById(R.id.clock_pending).setVisibility(valid ? View.GONE : View.VISIBLE);
    }

    private void reload() {
        Context context = getApplicationContext();
        Background.run(() -> loadFavorites(context, prefs), this::showFavorites);
    }

    private static List<App> loadFavorites(Context context, Prefs prefs) {
        List<App> apps = AppRepository.load(context);
        if (!prefs.hasFavorites()) {
            prefs.setFavorites(AppRepository.suggestFavorites(context, apps));
        }
        Map<String, App> byPackage = new HashMap<>();
        for (App app : apps) {
            byPackage.put(app.packageName, app);
        }
        List<App> favorites = new ArrayList<>();
        for (String pkg : prefs.getFavorites()) {
            App app = byPackage.get(pkg);
            // Um app em pendrive ou cartão pode sumir e voltar, então continua salvo.
            if (app != null) {
                favorites.add(app);
            }
        }
        return favorites;
    }

    private void showFavorites(List<App> favorites) {
        if (isFinishing()) {
            return;
        }
        shownFavorites = prefs.getFavorites();
        int focused = favoritesRow.indexOfChild(favoritesRow.getFocusedChild());

        favoritesRow.removeAllViews();
        LayoutInflater inflater = getLayoutInflater();
        for (App app : favorites) {
            View tile = inflater.inflate(R.layout.item_favorite, favoritesRow, false);
            AppTile.bind(tile, app);
            AppTile.onMenu(tile, () -> AppMenu.show(this, app, this::reload));
            Ui.growOnFocus(tile);
            tile.setOnClickListener(v -> Ui.launch(this, app));
            favoritesRow.addView(tile);
        }
        emptyHint.setVisibility(favorites.isEmpty() ? View.VISIBLE : View.GONE);

        if (favorites.isEmpty()) {
            findViewById(R.id.button_all_apps).requestFocus();
        } else {
            int index = Math.max(0, Math.min(focused, favorites.size() - 1));
            favoritesRow.getChildAt(index).requestFocus();
        }
    }

    private void focusFirstFavorite() {
        if (favoritesRow.getChildCount() > 0) {
            favoritesRow.getChildAt(0).requestFocus();
        }
    }
}
