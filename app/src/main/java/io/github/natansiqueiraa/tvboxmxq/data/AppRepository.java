package io.github.natansiqueiraa.tvboxmxq.data;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Lista os apps instalados. Chame {@link #load} fora da thread da tela. */
public final class AppRepository {

    private AppRepository() {
    }

    public static List<App> load(Context context) {
        Map<String, App> found = new LinkedHashMap<>();
        // A entrada de TV vem primeiro: quando existe, abre a versão feita para televisão.
        collect(context, Intent.CATEGORY_LEANBACK_LAUNCHER, found);
        collect(context, Intent.CATEGORY_LAUNCHER, found);

        List<App> apps = new ArrayList<>(found.values());
        Collator collator = Collator.getInstance();
        collator.setStrength(Collator.PRIMARY);
        Collections.sort(apps, (a, b) -> collator.compare(a.label, b.label));
        return apps;
    }

    private static void collect(Context context, String category, Map<String, App> out) {
        PackageManager pm = context.getPackageManager();
        Intent intent = new Intent(Intent.ACTION_MAIN).addCategory(category);
        for (ResolveInfo info : pm.queryIntentActivities(intent, 0)) {
            String pkg = info.activityInfo.packageName;
            if (pkg.equals(context.getPackageName()) || out.containsKey(pkg)) {
                continue;
            }
            CharSequence label = info.loadLabel(pm);
            out.put(pkg, new App(pkg,
                    label == null ? pkg : label.toString().trim(),
                    new ComponentName(pkg, info.activityInfo.name)));
        }
    }

    /** Primeiros favoritos: YouTube, UniTV e navegador, quando estiverem instalados. */
    public static List<String> suggestFavorites(Context context, List<App> apps) {
        List<String> favorites = new ArrayList<>();
        addFirstMatch(apps, "youtube", favorites);
        addFirstMatch(apps, "unitv", favorites);

        Intent web = new Intent(Intent.ACTION_VIEW, Uri.parse("http://example.com"));
        ResolveInfo browser = context.getPackageManager()
                .resolveActivity(web, PackageManager.MATCH_DEFAULT_ONLY);
        String browserPackage = browser == null ? null : browser.activityInfo.packageName;
        boolean added = false;
        for (App app : apps) {
            if (app.packageName.equals(browserPackage) && !favorites.contains(browserPackage)) {
                favorites.add(browserPackage);
                added = true;
            }
        }
        // Com mais de um navegador, o Android devolve a janela de escolha, e não um app.
        if (!added) {
            addFirstMatch(apps, "chrome", favorites);
        }
        return favorites;
    }

    private static void addFirstMatch(List<App> apps, String text, List<String> out) {
        for (App app : apps) {
            String name = (app.label + " " + app.packageName).toLowerCase(Locale.ROOT).replace(" ", "");
            if (name.contains(text)) {
                if (!out.contains(app.packageName)) {
                    out.add(app.packageName);
                }
                return;
            }
        }
    }
}
