package io.github.natansiqueiraa.tvboxmxq.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.widget.Toast;

import io.github.natansiqueiraa.tvboxmxq.R;
import io.github.natansiqueiraa.tvboxmxq.data.App;

/** Pequenas ações usadas por várias telas. */
public final class Ui {

    private static final int FADE_MS = 180;
    private static final int FOCUS_MS = 120;
    private static final float FOCUS_SCALE = 1.07f;

    private Ui() {
    }

    /**
     * Transição entre telas. Usa AlphaAnimation porque ela continua funcionando quando as
     * animações do sistema estão desligadas, ajuste comum nessas boxes.
     */
    public static void fadeIn(View view) {
        AlphaAnimation fade = new AlphaAnimation(0f, 1f);
        fade.setDuration(FADE_MS);
        view.startAnimation(fade);
    }

    /** Troca a animação padrão da box pela nossa. */
    public static void open(Activity from, Class<? extends Activity> screen) {
        from.startActivity(new Intent(from, screen));
        from.overridePendingTransition(0, 0);
    }

    public static void growOnFocus(View view) {
        view.setOnFocusChangeListener((v, focused) -> {
            float scale = focused ? FOCUS_SCALE : 1f;
            v.animate().scaleX(scale).scaleY(scale).setDuration(FOCUS_MS).start();
        });
    }

    /** Itens de grade e lista não reagem ao mouse sozinhos. Aqui ganham o mesmo destaque do foco. */
    public static void highlightOnHover(View view) {
        view.setOnHoverListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_HOVER_ENTER) {
                v.setHovered(true);
            } else if (event.getAction() == MotionEvent.ACTION_HOVER_EXIT) {
                v.setHovered(false);
            }
            return false;
        });
    }

    public static void launch(Context context, App app) {
        Intent intent = new Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setComponent(app.component)
                .addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        openFirst(context, intent);
    }

    public static void openAppInfo(Context context, String packageName) {
        openFirst(context, new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + packageName)));
    }

    /**
     * Abre a primeira opção que a box aceitar. O firmware desses aparelhos costuma vir sem
     * algumas telas, então quem chama passa alternativas em ordem de preferência.
     */
    public static void openFirst(Context context, Intent... options) {
        for (Intent intent : options) {
            try {
                context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                return;
            } catch (RuntimeException e) {
                // ActivityNotFoundException ou SecurityException: tenta a próxima.
            }
        }
        toast(context, R.string.open_failed);
    }

    public static void toast(Context context, int text) {
        Toast.makeText(context, text, Toast.LENGTH_LONG).show();
    }
}
