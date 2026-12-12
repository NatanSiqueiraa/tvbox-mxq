package io.github.natansiqueiraa.tvboxmxq.settings;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.text.format.Formatter;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Lê o hardware direto do sistema, porque a caixa desses aparelhos costuma exagerar. */
final class DeviceInfo {

    static final class Space {
        final long total;
        final long free;

        Space(long total, long free) {
            this.total = total;
            this.free = free;
        }
    }

    private static final int PAGE_BYTES = 4096;
    private static final String MAX_FREQUENCY = "/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq";

    private DeviceInfo() {
    }

    static String size(Context context, long bytes) {
        return Formatter.formatShortFileSize(context, bytes);
    }

    static Space storage() {
        StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
        return new Space(stat.getTotalBytes(), stat.getAvailableBytes());
    }

    static Space memory(Context context) {
        ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
        ((ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE)).getMemoryInfo(info);
        return new Space(info.totalMem, info.availMem);
    }

    /**
     * RAM que o kernel realmente administra, ou 0 se a box não deixar ler. Alguns clones
     * falsificam o total informado aos apps (ex.: 8 GB em uma box de 1 GB).
     */
    static long kernelMemory() {
        long pages = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader("/proc/zoneinfo"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.trim().split("\\s+");
                if (parts.length == 2 && parts[0].equals("managed")) {
                    pages += Long.parseLong(parts[1]);
                }
            }
        } catch (IOException | NumberFormatException e) {
            pages = 0;
        }
        return pages > 0 ? pages * PAGE_BYTES : memoryInUseAndFree();
    }

    /** Segunda opção: soma o que está livre e o que está em uso, sem olhar o total informado. */
    private static long memoryInUseAndFree() {
        List<String> parcels = Arrays.asList("MemFree:", "Buffers:", "Cached:", "AnonPages:",
                "Slab:", "KernelStack:", "PageTables:");
        long kilobytes = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader("/proc/meminfo"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.trim().split("\\s+");
                if (parts.length >= 2 && parcels.contains(parts[0])) {
                    kilobytes += Long.parseLong(parts[1]);
                }
            }
        } catch (IOException | NumberFormatException e) {
            return 0;
        }
        return kilobytes * 1024;
    }

    /** Junta as pistas do chip. Em clones elas podem discordar, por isso mostramos todas. */
    static String chip() {
        Set<String> clues = new LinkedHashSet<>();
        if (Build.HARDWARE.startsWith("sun8iw7")) {
            clues.add("Allwinner H3/H2+");
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            addClue(clues, Build.SOC_MODEL);
        }
        addClue(clues, cpuInfoHardware());
        addClue(clues, Build.HARDWARE);
        addClue(clues, Build.BOARD);
        StringBuilder text = new StringBuilder();
        for (String clue : clues) {
            text.append(text.length() == 0 ? "" : " / ").append(clue);
        }
        return text.toString();
    }

    private static void addClue(Set<String> clues, String value) {
        if (value != null && !value.isEmpty() && !value.equalsIgnoreCase(Build.UNKNOWN)) {
            clues.add(value);
        }
    }

    private static String cpuInfoHardware() {
        try (BufferedReader reader = new BufferedReader(new FileReader("/proc/cpuinfo"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Hardware")) {
                    return line.substring(line.indexOf(':') + 1).trim();
                }
            }
        } catch (IOException e) {
            // Alguns sistemas bloqueiam a leitura. As outras pistas continuam valendo.
        }
        return null;
    }

    /** Frequência máxima, como "1,2 GHz", ou null se o sistema não informar. */
    static String maxFrequency() {
        try (BufferedReader reader = new BufferedReader(new FileReader(MAX_FREQUENCY))) {
            return String.format(Locale.getDefault(), "%.1f GHz",
                    Long.parseLong(reader.readLine().trim()) / 1_000_000f);
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    @SuppressWarnings("deprecation")
    static String architecture() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP ? Build.SUPPORTED_ABIS[0] : Build.CPU_ABI;
    }

    /**
     * Versão do Android que corresponde ao nível de API. Alguns clones trocam só o texto da
     * versão: se a box diz "11" e a API é 25, o sistema é um Android 7.1.
     */
    static String androidForApi(int api) {
        switch (api) {
            case 19: return "4.4";
            case 21: return "5.0";
            case 22: return "5.1";
            case 23: return "6.0";
            case 24: return "7.0";
            case 25: return "7.1";
            case 26: return "8.0";
            case 27: return "8.1";
            case 28: return "9";
            case 29: return "10";
            case 30: return "11";
            case 31:
            case 32: return "12";
            default: return api > 32 ? String.valueOf(api - 20) : "?";
        }
    }
}
