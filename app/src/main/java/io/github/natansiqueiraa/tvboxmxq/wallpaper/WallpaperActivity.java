package io.github.natansiqueiraa.tvboxmxq.wallpaper;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.File;

import io.github.natansiqueiraa.tvboxmxq.R;
import io.github.natansiqueiraa.tvboxmxq.data.Prefs;
import io.github.natansiqueiraa.tvboxmxq.ui.Background;
import io.github.natansiqueiraa.tvboxmxq.ui.TvActivity;
import io.github.natansiqueiraa.tvboxmxq.ui.Ui;

/** Escolha do fundo: primeiro os prontos, depois as fotos encontradas. */
public final class WallpaperActivity extends TvActivity {

    private static final int THUMB_WIDTH = 320;
    private static final int THUMB_HEIGHT = 180;

    /** Cada item é um {@link Wallpapers.BuiltIn} ou um {@link File}. */
    private ArrayAdapter<Object> adapter;
    private TextView status;
    private boolean saving;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_wallpaper);
        Ui.fadeIn(findViewById(R.id.content));
        status = findViewById(R.id.status);

        adapter = new WallpaperAdapter(this);
        adapter.addAll((Object[]) Wallpapers.BuiltIn.values());
        GridView grid = findViewById(R.id.grid);
        grid.setAdapter(adapter);
        grid.setOnItemClickListener((parent, view, position, id) -> choose(adapter.getItem(position)));
        grid.requestFocus();

        if (canReadFiles()) {
            searchImages();
        } else {
            status.setText(R.string.wall_hint);
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 0);
        }
    }

    private boolean canReadFiles() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.M
                || checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        if (canReadFiles()) {
            searchImages();
        }
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }

    private void searchImages() {
        status.setText(R.string.wall_searching);
        Context context = getApplicationContext();
        Background.run(() -> ImageFinder.find(context), images -> {
            adapter.addAll(images.toArray());
            status.setText(images.isEmpty()
                    ? getString(R.string.wall_hint)
                    : getString(R.string.wall_found, images.size()));
        });
    }

    private void choose(Object item) {
        if (item instanceof Wallpapers.BuiltIn) {
            new Prefs(this).setWallpaper(((Wallpapers.BuiltIn) item).name());
            done(true);
        } else if (!saving) {
            saving = true;
            Context context = getApplicationContext();
            Background.run(() -> Wallpapers.savePhoto(context, (File) item), this::done);
        }
    }

    private void done(boolean saved) {
        saving = false;
        Ui.toast(getApplicationContext(), saved ? R.string.wall_saved : R.string.wall_failed);
    }

    private final class WallpaperAdapter extends ArrayAdapter<Object> {

        WallpaperAdapter(Context context) {
            super(context, R.layout.item_wallpaper);
        }

        @Override
        public View getView(int position, View recycled, ViewGroup parent) {
            View view = recycled;
            if (view == null) {
                view = getLayoutInflater().inflate(R.layout.item_wallpaper, parent, false);
                Ui.highlightOnHover(view);
            }
            ImageView thumb = view.findViewById(R.id.thumb);
            TextView label = view.findViewById(R.id.label);
            Object item = getItem(position);

            thumb.setTag(item);
            thumb.setImageBitmap(null);
            if (item instanceof Wallpapers.BuiltIn) {
                Wallpapers.BuiltIn option = (Wallpapers.BuiltIn) item;
                label.setText(option.name);
                thumb.setBackgroundResource(option.drawable);
            } else {
                File file = (File) item;
                label.setText(file.getName());
                thumb.setBackgroundResource(R.color.card);
                Background.run(() -> Wallpapers.decode(file, THUMB_WIDTH, THUMB_HEIGHT), bitmap -> {
                    if (file.equals(thumb.getTag())) {
                        thumb.setImageBitmap(bitmap);
                    }
                });
            }
            return view;
        }
    }
}
