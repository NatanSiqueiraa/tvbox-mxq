package io.github.natansiqueiraa.tvboxmxq.settings;

import android.content.pm.PackageManager;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import java.util.ArrayList;
import java.util.List;

import io.github.natansiqueiraa.tvboxmxq.R;

/** Mostra tudo em uma tela só, para caber em uma foto. */
public final class DeviceInfoActivity extends ListScreenActivity {

    @Override
    int titleText() {
        return R.string.set_device;
    }

    @Override
    int rowLayout() {
        return R.layout.item_row_compact;
    }

    @Override
    List<Row> rows() {
        List<Row> rows = new ArrayList<>();
        add(rows, R.string.dev_android, "Android " + Build.VERSION.RELEASE);
        add(rows, R.string.dev_api, getString(R.string.dev_api_value,
                DeviceInfo.androidForApi(Build.VERSION.SDK_INT), Build.VERSION.SDK_INT));
        add(rows, R.string.dev_model, Build.MANUFACTURER + " " + Build.MODEL);
        add(rows, R.string.dev_chip, DeviceInfo.chip());

        String frequency = DeviceInfo.maxFrequency();
        add(rows, R.string.dev_cpu, getString(R.string.dev_cpu_value,
                Runtime.getRuntime().availableProcessors(),
                frequency == null ? getString(R.string.dev_cpu_speed_unknown)
                        : getString(R.string.dev_cpu_speed, frequency),
                DeviceInfo.architecture()));

        DeviceInfo.Space ram = DeviceInfo.memory(this);
        add(rows, R.string.dev_ram, getString(R.string.dev_ram_value,
                DeviceInfo.size(this, ram.total), DeviceInfo.size(this, ram.free)));
        long estimatedRam = DeviceInfo.estimatedMemory();
        add(rows, R.string.dev_ram_estimated, estimatedRam == 0 ? null
                : getString(R.string.dev_ram_estimated_value, DeviceInfo.size(this, estimatedRam)));
        DeviceInfo.Space storage = DeviceInfo.storage();
        add(rows, R.string.dev_storage, getString(R.string.dev_storage_value,
                DeviceInfo.size(this, storage.total), DeviceInfo.size(this, storage.free)));

        DisplayMetrics screen = new DisplayMetrics();
        // Pelo contexto do app, que mostra a densidade original da box e não a corrigida.
        ((WindowManager) getApplicationContext().getSystemService(WINDOW_SERVICE))
                .getDefaultDisplay().getRealMetrics(screen);
        add(rows, R.string.dev_screen, screen.widthPixels + " x " + screen.heightPixels
                + ", " + screen.densityDpi + " dpi");
        add(rows, R.string.dev_kernel, System.getProperty("os.version"));
        add(rows, R.string.dev_app, appVersion());
        return rows;
    }

    private void add(List<Row> rows, int title, String value) {
        rows.add(new Row(getString(title),
                value == null || value.isEmpty() ? getString(R.string.unknown) : value, null));
    }

    private String appVersion() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }
}
