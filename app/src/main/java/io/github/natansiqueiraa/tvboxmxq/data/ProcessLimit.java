package io.github.natansiqueiraa.tvboxmxq.data;

import android.app.ActivityManager;
import android.os.Build;

/**
 * Limite de processos em 2º plano, das opções do desenvolvedor. Algumas boxes voltam esse valor
 * para zero ao ligar. O Android só deixa apps de sistema mudarem, então aqui apenas lemos.
 */
public final class ProcessLimit {

    private static final int STANDARD = -1;
    private static final int UNKNOWN = -2;

    private ProcessLimit() {
    }

    /** Verdadeiro só quando a box informa um limite diferente do padrão. */
    public static boolean isRestricted() {
        return read() >= 0;
    }

    public static boolean isStandard() {
        return read() == STANDARD;
    }

    private static int read() {
        try {
            // Não há API pública para ler. Se o firmware bloquear, o app só não mostra o aviso.
            Object manager = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    ? ActivityManager.class.getMethod("getService").invoke(null)
                    : Class.forName("android.app.ActivityManagerNative").getMethod("getDefault").invoke(null);
            return (Integer) manager.getClass().getMethod("getProcessLimit").invoke(manager);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return UNKNOWN;
        }
    }
}
