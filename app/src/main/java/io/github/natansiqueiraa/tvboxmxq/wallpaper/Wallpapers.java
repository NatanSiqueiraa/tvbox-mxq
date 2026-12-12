package io.github.natansiqueiraa.tvboxmxq.wallpaper;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.DisplayMetrics;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import io.github.natansiqueiraa.tvboxmxq.R;
import io.github.natansiqueiraa.tvboxmxq.data.Prefs;
import io.github.natansiqueiraa.tvboxmxq.ui.Background;

/** Fundos prontos e a foto escolhida pela pessoa. */
public final class Wallpapers {

    /** Degradês em XML: não ocupam espaço de imagem no APK. O primeiro é o padrão. */
    enum BuiltIn {
        FOREST(R.string.wall_forest, R.drawable.wall_forest),
        NIGHT(R.string.wall_night, R.drawable.wall_night),
        SUNSET(R.string.wall_sunset, R.drawable.wall_sunset),
        SEA(R.string.wall_sea, R.drawable.wall_sea),
        GRAPHITE(R.string.wall_graphite, R.drawable.wall_graphite);

        final int name;
        final int drawable;

        BuiltIn(int name, int drawable) {
            this.name = name;
            this.drawable = drawable;
        }
    }

    private static final String PHOTO_PREFIX = "photo:";
    private static final String PHOTO_FILE = "wallpaper.jpg";
    private static final int JPEG_QUALITY = 90;

    private Wallpapers() {
    }

    /** Mostra o wallpaper salvo em {@link Prefs}. */
    public static void show(ImageView view, String id) {
        view.setImageBitmap(null);
        if (!id.startsWith(PHOTO_PREFIX)) {
            view.setBackgroundResource(builtIn(id).drawable);
            return;
        }
        File photo = photoFile(view.getContext());
        DisplayMetrics screen = view.getResources().getDisplayMetrics();
        Background.run(() -> decode(photo, screen.widthPixels, screen.heightPixels), bitmap -> {
            if (bitmap == null) {
                view.setBackgroundResource(BuiltIn.values()[0].drawable);
            } else {
                view.setBackgroundResource(0);
                view.setImageBitmap(bitmap);
            }
        });
    }

    private static BuiltIn builtIn(String id) {
        for (BuiltIn option : BuiltIn.values()) {
            if (option.name().equals(id)) {
                return option;
            }
        }
        return BuiltIn.values()[0];
    }

    /**
     * Copia a foto para dentro do app, já reduzida ao tamanho da tela. Assim o wallpaper
     * continua depois de tirar o pendrive. Devolve false se a imagem não puder ser lida.
     */
    static boolean savePhoto(Context context, File source) {
        DisplayMetrics screen = context.getResources().getDisplayMetrics();
        Bitmap bitmap = decode(source, screen.widthPixels, screen.heightPixels);
        if (bitmap == null) {
            return false;
        }
        File temporary = new File(context.getFilesDir(), PHOTO_FILE + ".tmp");
        try (FileOutputStream out = new FileOutputStream(temporary)) {
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)) {
                return false;
            }
        } catch (IOException e) {
            return false;
        }
        if (!temporary.renameTo(photoFile(context))) {
            return false;
        }
        // O horário muda o id, e a home percebe que precisa recarregar o arquivo.
        new Prefs(context).setWallpaper(PHOTO_PREFIX + System.currentTimeMillis());
        return true;
    }

    private static File photoFile(Context context) {
        return new File(context.getFilesDir(), PHOTO_FILE);
    }

    /** Lê a imagem gastando pouca memória: reduz na leitura e usa 2 bytes por pixel. */
    static Bitmap decode(File file, int minWidth, int minHeight) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getPath(), options);
        if (options.outWidth <= 0 || options.outHeight <= 0) {
            return null;
        }
        int sample = 1;
        while (options.outWidth / (sample * 2) >= minWidth && options.outHeight / (sample * 2) >= minHeight) {
            sample *= 2;
        }
        options.inJustDecodeBounds = false;
        options.inSampleSize = sample;
        options.inPreferredConfig = Bitmap.Config.RGB_565;
        try {
            return BitmapFactory.decodeFile(file.getPath(), options);
        } catch (OutOfMemoryError e) {
            return null;
        }
    }
}
