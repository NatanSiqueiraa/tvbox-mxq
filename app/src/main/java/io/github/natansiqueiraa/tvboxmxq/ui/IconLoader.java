package io.github.natansiqueiraa.tvboxmxq.ui;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.util.LruCache;
import android.widget.ImageView;

import io.github.natansiqueiraa.tvboxmxq.data.App;

/** Carrega ícones em segundo plano e guarda os últimos em memória, já no tamanho da tela. */
public final class IconLoader {

    private static final int SIZE_DP = 60;
    private static final int CACHE_KB = 4 * 1024;

    private static final LruCache<String, Bitmap> CACHE = new LruCache<String, Bitmap>(CACHE_KB) {
        @Override
        protected int sizeOf(String key, Bitmap icon) {
            return icon.getByteCount() / 1024;
        }
    };

    private IconLoader() {
    }

    public static void into(ImageView view, App app) {
        String key = app.packageName;
        view.setTag(key);
        Bitmap cached = CACHE.get(key);
        view.setImageBitmap(cached);
        if (cached != null) {
            return;
        }
        Context context = view.getContext().getApplicationContext();
        int size = Math.round(SIZE_DP * view.getResources().getDisplayMetrics().density);
        Background.run(() -> render(context, app, size), icon -> {
            if (icon == null) {
                return;
            }
            CACHE.put(key, icon);
            // A grade reaproveita as células: confere se esta ainda é do mesmo app.
            if (key.equals(view.getTag())) {
                view.setImageBitmap(icon);
            }
        });
    }

    public static void clear() {
        CACHE.evictAll();
    }

    private static Bitmap render(Context context, App app, int size) {
        try {
            Drawable drawable = context.getPackageManager().getActivityIcon(app.component);
            Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            drawable.setBounds(0, 0, size, size);
            drawable.draw(new Canvas(bitmap));
            return bitmap;
        } catch (PackageManager.NameNotFoundException | RuntimeException | OutOfMemoryError e) {
            // App removido no meio do caminho ou ícone com defeito: fica sem ícone, só com o nome.
            return null;
        }
    }
}
