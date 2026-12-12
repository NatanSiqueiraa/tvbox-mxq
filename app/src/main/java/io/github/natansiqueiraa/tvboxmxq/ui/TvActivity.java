package io.github.natansiqueiraa.tvboxmxq.ui;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import java.util.Locale;

/**
 * Base de todas as telas. Faz a largura valer sempre 960 dp, a medida padrão de TV, seja a box
 * em 720p, 1080p ou 4K. Sem isso, um firmware com a densidade errada deixa tudo pequeno.
 */
public abstract class TvActivity extends Activity {

    private static final int TV_WIDTH_DP = 960;
    private static final Locale LANGUAGE = new Locale("pt", "BR");

    @Override
    protected void attachBaseContext(Context base) {
        DisplayMetrics screen = new DisplayMetrics();
        ((WindowManager) base.getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay().getRealMetrics(screen);
        int width = Math.max(screen.widthPixels, screen.heightPixels);
        int height = Math.min(screen.widthPixels, screen.heightPixels);

        Configuration config = new Configuration(base.getResources().getConfiguration());
        config.densityDpi = Math.round(width * 160f / TV_WIDTH_DP);
        config.screenWidthDp = TV_WIDTH_DP;
        config.screenHeightDp = Math.round(height * 160f / config.densityDpi);
        config.setLocale(LANGUAGE);
        super.attachBaseContext(base.createConfigurationContext(config));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Os textos são em português. Sem isto, a data sairia no idioma da box.
        Locale.setDefault(LANGUAGE);
    }
}
