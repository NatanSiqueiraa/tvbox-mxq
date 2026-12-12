package io.github.natansiqueiraa.tvboxmxq.settings;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.provider.Settings;

import java.util.ArrayList;
import java.util.List;

import io.github.natansiqueiraa.tvboxmxq.R;
import io.github.natansiqueiraa.tvboxmxq.guard.HomeGuardService;
import io.github.natansiqueiraa.tvboxmxq.ui.Ui;
import io.github.natansiqueiraa.tvboxmxq.wallpaper.WallpaperActivity;

/** Ajustes da própria home e entrada para as telas de melhoria da box. */
public final class SettingsActivity extends ListScreenActivity {

    @Override
    int titleText() {
        return R.string.settings;
    }

    @Override
    List<Row> rows() {
        List<Row> rows = new ArrayList<>();
        rows.add(new Row(getString(R.string.set_wallpaper), getString(R.string.set_wallpaper_desc),
                () -> Ui.open(this, WallpaperActivity.class)));
        rows.add(new Row(getString(R.string.set_default_home),
                getString(isDefaultHome() ? R.string.set_default_home_on : R.string.set_default_home_off),
                this::chooseDefaultHome));
        rows.add(new Row(getString(R.string.set_guard),
                getString(HomeGuardService.isEnabled(this) ? R.string.set_guard_on : R.string.set_guard_off),
                this::explainGuard));
        rows.add(new Row(getString(R.string.set_optimize), getString(R.string.set_optimize_desc),
                () -> Ui.open(this, OptimizeActivity.class)));
        rows.add(new Row(getString(R.string.set_device), getString(R.string.set_device_desc),
                () -> Ui.open(this, DeviceInfoActivity.class)));
        rows.add(new Row(getString(R.string.set_android), getString(R.string.set_android_desc),
                () -> Ui.openFirst(this, new Intent(Settings.ACTION_SETTINGS))));
        return rows;
    }

    private boolean isDefaultHome() {
        Intent home = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
        ResolveInfo current = getPackageManager().resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY);
        return current != null && getPackageName().equals(current.activityInfo.packageName);
    }

    private void chooseDefaultHome() {
        Ui.openFirst(this,
                new Intent(Settings.ACTION_HOME_SETTINGS),
                new Intent("android.settings.MANAGE_DEFAULT_APPS_SETTINGS"),
                new Intent(Settings.ACTION_APPLICATION_SETTINGS),
                new Intent(Settings.ACTION_SETTINGS));
    }

    private void explainGuard() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.set_guard)
                .setMessage(R.string.guard_dialog)
                .setPositiveButton(R.string.continue_button, (dialog, which) ->
                        Ui.openFirst(this, new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
