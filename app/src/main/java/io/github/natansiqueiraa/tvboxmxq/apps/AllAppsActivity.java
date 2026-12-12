package io.github.natansiqueiraa.tvboxmxq.apps;

import android.content.Context;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.GridView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import io.github.natansiqueiraa.tvboxmxq.R;
import io.github.natansiqueiraa.tvboxmxq.data.App;
import io.github.natansiqueiraa.tvboxmxq.data.AppRepository;
import io.github.natansiqueiraa.tvboxmxq.data.Prefs;
import io.github.natansiqueiraa.tvboxmxq.ui.AppMenu;
import io.github.natansiqueiraa.tvboxmxq.ui.AppTile;
import io.github.natansiqueiraa.tvboxmxq.ui.Background;
import io.github.natansiqueiraa.tvboxmxq.ui.TvActivity;
import io.github.natansiqueiraa.tvboxmxq.ui.Ui;

/** Grade com todos os apps. Os ocultos só aparecem quando a pessoa pede. */
public final class AllAppsActivity extends TvActivity {

    private static final float HIDDEN_ALPHA = 0.45f;

    private Prefs prefs;
    private Set<String> hidden;
    private List<App> allApps = new ArrayList<>();
    private boolean showHidden;

    private GridView grid;
    private TextView hiddenButton;
    private AppsAdapter adapter;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_all_apps);
        Ui.fadeIn(findViewById(R.id.content));
        prefs = new Prefs(this);
        hidden = prefs.getHidden();

        hiddenButton = findViewById(R.id.button_hidden);
        hiddenButton.setOnClickListener(v -> {
            showHidden = !showHidden;
            refresh();
        });

        adapter = new AppsAdapter(this);
        grid = findViewById(R.id.grid);
        grid.setAdapter(adapter);
        grid.setOnItemClickListener((parent, view, position, id) ->
                Ui.launch(this, adapter.getItem(position)));
        grid.setOnItemLongClickListener((parent, view, position, id) -> {
            showMenu(adapter.getItem(position));
            return true;
        });
        grid.setOnKeyListener((v, key, event) -> {
            if (key != KeyEvent.KEYCODE_MENU) {
                return false;
            }
            Object selected = grid.getSelectedItem();
            if (event.getAction() == KeyEvent.ACTION_UP && selected != null) {
                showMenu((App) selected);
            }
            return true;
        });
        grid.requestFocus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recarrega sempre: a pessoa pode ter voltado de uma desinstalação.
        Context context = getApplicationContext();
        Background.run(() -> AppRepository.load(context), apps -> {
            allApps = apps;
            refresh();
        });
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }

    private void showMenu(App app) {
        if (!isFinishing()) {
            AppMenu.show(this, app, this::refresh);
        }
    }

    private void refresh() {
        hidden = prefs.getHidden();
        List<App> visible = new ArrayList<>();
        int hiddenCount = 0;
        for (App app : allApps) {
            boolean isHidden = hidden.contains(app.packageName);
            if (isHidden) {
                hiddenCount++;
            }
            if (!isHidden || showHidden) {
                visible.add(app);
            }
        }
        adapter.setNotifyOnChange(false);
        adapter.clear();
        adapter.addAll(visible);
        adapter.notifyDataSetChanged();

        hiddenButton.setVisibility(hiddenCount > 0 ? View.VISIBLE : View.GONE);
        hiddenButton.setText(showHidden
                ? getString(R.string.hide_hidden)
                : getString(R.string.show_hidden, hiddenCount));
    }

    private final class AppsAdapter extends ArrayAdapter<App> {

        AppsAdapter(Context context) {
            super(context, R.layout.item_app);
        }

        @Override
        public View getView(int position, View recycled, ViewGroup parent) {
            View tile = recycled;
            if (tile == null) {
                tile = getLayoutInflater().inflate(R.layout.item_app, parent, false);
                Ui.highlightOnHover(tile);
            }
            App app = getItem(position);
            AppTile.bind(tile, app);
            tile.setAlpha(hidden.contains(app.packageName) ? HIDDEN_ALPHA : 1f);
            return tile;
        }
    }
}
