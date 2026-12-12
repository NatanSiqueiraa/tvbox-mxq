package io.github.natansiqueiraa.tvboxmxq;

import android.app.Application;

import java.util.Locale;

public final class HomeApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // Os textos do app são em português. Sem isto, a data sairia no idioma da box.
        Locale.setDefault(new Locale("pt", "BR"));
    }
}
