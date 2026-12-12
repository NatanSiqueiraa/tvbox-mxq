package io.github.natansiqueiraa.tvboxmxq.wallpaper;

import android.content.Context;
import android.os.Environment;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Procura imagens no pendrive, no cartão e na memória interna. Muitas boxes vêm sem o seletor
 * de arquivos do Android, então a busca é feita aqui, com limites para não travar.
 */
final class ImageFinder {

    private static final int MAX_DEPTH = 4;
    private static final int MAX_IMAGES = 200;
    private static final String[] MOUNT_POINTS = {"/storage", "/mnt/media_rw", "/mnt/usb_storage", "/mnt/usb"};

    private final Set<String> visited = new HashSet<>();
    private final List<File> images = new ArrayList<>();

    private ImageFinder() {
    }

    static List<File> find(Context context) {
        ImageFinder finder = new ImageFinder();
        // Caminho oficial: cada volume tem uma pasta .../Android/data do app, e a raiz vem antes dela.
        for (File folder : context.getExternalFilesDirs(null)) {
            int end = folder == null ? -1 : folder.getPath().indexOf("/Android/");
            if (end > 0) {
                finder.scan(new File(folder.getPath().substring(0, end)), 1);
            }
        }
        // Firmwares de box costumam montar o pendrive em outros lugares.
        for (String mount : MOUNT_POINTS) {
            finder.scan(new File(mount), 0);
        }
        finder.scan(Environment.getExternalStorageDirectory(), 1);
        return finder.images;
    }

    private void scan(File folder, int depth) {
        if (depth > MAX_DEPTH || images.size() >= MAX_IMAGES || !visited.add(realPath(folder))) {
            return;
        }
        File[] children = folder.listFiles();
        if (children == null) {
            return;
        }
        Arrays.sort(children);
        for (File child : children) {
            String name = child.getName();
            if (name.startsWith(".") || name.equals("Android")) {
                continue;
            }
            if (child.isDirectory()) {
                scan(child, depth + 1);
            } else if (isImage(name) && images.size() < MAX_IMAGES) {
                images.add(child);
            }
        }
    }

    /** O mesmo pendrive pode aparecer em dois caminhos. */
    private static String realPath(File folder) {
        try {
            return folder.getCanonicalPath();
        } catch (IOException e) {
            return folder.getAbsolutePath();
        }
    }

    private static boolean isImage(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".jpg") || lower.endsWith(".jpeg")
                || lower.endsWith(".png") || lower.endsWith(".webp");
    }
}
