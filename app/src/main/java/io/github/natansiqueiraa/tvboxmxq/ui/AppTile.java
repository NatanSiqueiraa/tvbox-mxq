package io.github.natansiqueiraa.tvboxmxq.ui;

import android.os.Build;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import io.github.natansiqueiraa.tvboxmxq.R;
import io.github.natansiqueiraa.tvboxmxq.data.App;

/** Preenche um cartão com nome e ícone, e liga os jeitos de abrir o menu do app. */
public final class AppTile {

    private AppTile() {
    }

    public static void bind(View tile, App app) {
        ((TextView) tile.findViewById(R.id.label)).setText(app.label);
        IconLoader.into((ImageView) tile.findViewById(R.id.icon), app);
    }

    /** Segurar OK ou o clique, tecla Menu do teclado ou botão direito do mouse. */
    public static void onMenu(View tile, Runnable showMenu) {
        tile.setOnLongClickListener(v -> {
            showMenu.run();
            return true;
        });
        tile.setOnKeyListener((v, key, event) -> {
            if (key != KeyEvent.KEYCODE_MENU) {
                return false;
            }
            if (event.getAction() == KeyEvent.ACTION_UP) {
                showMenu.run();
            }
            return true;
        });
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            tile.setOnContextClickListener(v -> {
                showMenu.run();
                return true;
            });
        }
    }
}
