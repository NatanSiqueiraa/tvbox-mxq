package io.github.natansiqueiraa.tvboxmxq.guard;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.ResolveInfo;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.accessibility.AccessibilityEvent;

import java.util.HashSet;
import java.util.Set;

import io.github.natansiqueiraa.tvboxmxq.home.HomeActivity;

/**
 * "Modo forte". Em algumas boxes o firmware abre o launcher de fábrica mesmo com outra tela
 * inicial escolhida. Quando isso acontece, este serviço abre a MXQ Home por cima.
 *
 * <p>Recebe só o nome do app que abriu (canRetrieveWindowContent=false em xml/home_guard).
 */
public final class HomeGuardService extends AccessibilityService {

    private static final long MIN_INTERVAL_MS = 800;

    private final Set<String> factoryLaunchers = new HashSet<>();
    private long lastOpen;

    @Override
    protected void onServiceConnected() {
        findFactoryLaunchers();
        // O serviço liga alguns segundos depois do boot, quando o launcher de fábrica já abriu.
        openHome();
    }

    /** Só launchers de sistema. Um launcher que a própria pessoa instalou não é coberto. */
    private void findFactoryLaunchers() {
        factoryLaunchers.clear();
        Intent home = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
        for (ResolveInfo info : getPackageManager().queryIntentActivities(home, 0)) {
            String pkg = info.activityInfo.packageName;
            boolean system = (info.activityInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
            // As telas de configurações e de primeiro uso também se declaram HOME.
            boolean systemScreen = pkg.equals("android") || pkg.contains("settings")
                    || pkg.contains("provision") || pkg.contains("setupwizard");
            if (system && !systemScreen) {
                factoryLaunchers.add(pkg);
            }
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        CharSequence pkg = event.getPackageName();
        if (pkg != null && factoryLaunchers.contains(pkg.toString())) {
            openHome();
        }
    }

    private void openHome() {
        long now = SystemClock.elapsedRealtime();
        if (lastOpen != 0 && now - lastOpen < MIN_INTERVAL_MS) {
            return;
        }
        lastOpen = now;
        startActivity(new Intent(this, HomeActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION));
    }

    @Override
    public void onInterrupt() {
        // Nada em andamento para interromper.
    }

    public static boolean isEnabled(Context context) {
        String enabled = Settings.Secure.getString(context.getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        return enabled != null && enabled.contains(context.getPackageName() + "/");
    }
}
