package io.github.natansiqueiraa.tvboxmxq.settings;

import android.content.Intent;
import android.provider.Settings;

import java.util.ArrayList;
import java.util.List;

import io.github.natansiqueiraa.tvboxmxq.R;
import io.github.natansiqueiraa.tvboxmxq.data.ProcessLimit;
import io.github.natansiqueiraa.tvboxmxq.ui.Ui;

/**
 * Lista de melhorias com atalho para a tela certa do Android. Um app comum não pode mudar
 * esses ajustes sozinho, então a pessoa faz a troca. Detalhes em docs/MELHORIAS.md.
 */
public final class OptimizeActivity extends ListScreenActivity {

    @Override
    int titleText() {
        return R.string.set_optimize;
    }

    @Override
    List<Row> rows() {
        DeviceInfo.Space storage = DeviceInfo.storage();
        List<Row> rows = new ArrayList<>();
        rows.add(row(R.string.opt_process, processLimitText(),
                Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
        rows.add(new Row(getString(R.string.opt_storage),
                getString(R.string.opt_storage_desc,
                        DeviceInfo.size(this, storage.free), DeviceInfo.size(this, storage.total)),
                opener(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)));
        rows.add(row(R.string.opt_apps, R.string.opt_apps_desc, Settings.ACTION_APPLICATION_SETTINGS));
        rows.add(row(R.string.opt_display, R.string.opt_display_desc, Settings.ACTION_DISPLAY_SETTINGS));
        rows.add(row(R.string.opt_wifi, R.string.opt_wifi_desc, Settings.ACTION_WIFI_SETTINGS));
        rows.add(row(R.string.opt_animation, R.string.opt_animation_desc,
                Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
        rows.add(row(R.string.opt_date, R.string.opt_date_desc, Settings.ACTION_DATE_SETTINGS));
        rows.add(new Row(getString(R.string.opt_restart), getString(R.string.opt_restart_desc), null));
        return rows;
    }

    private static int processLimitText() {
        if (ProcessLimit.isRestricted()) {
            return R.string.opt_process_restricted;
        }
        return ProcessLimit.isStandard() ? R.string.opt_process_ok : R.string.opt_process_desc;
    }

    private Row row(int title, int description, String settingsScreen) {
        return new Row(getString(title), getString(description), opener(settingsScreen));
    }

    private Runnable opener(String settingsScreen) {
        return () -> Ui.openFirst(this, new Intent(settingsScreen), new Intent(Settings.ACTION_SETTINGS));
    }
}
