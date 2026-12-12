package io.github.natansiqueiraa.tvboxmxq.data;

import android.content.ComponentName;

/** Um app instalado que pode ser aberto pela home. */
public final class App {

    public final String packageName;
    public final String label;
    public final ComponentName component;

    App(String packageName, String label, ComponentName component) {
        this.packageName = packageName;
        this.label = label;
        this.component = component;
    }
}
