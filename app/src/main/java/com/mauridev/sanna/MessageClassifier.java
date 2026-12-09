package com.mauridev.sanna;

public final class MessageClassifier {
    private MessageClassifier() {}
    public static boolean isLong(String text, int threshold) {
        if (text == null) return false;
        return text.trim().length() > Math.max(1, threshold);
    }
    public static String localFallback(String text, int threshold) {
        if (!isLong(text, threshold)) return text == null ? "" : text.trim();
        String clean = text.trim().replaceAll("\\s+", " ");
        int cut = Math.min(clean.length(), Math.max(120, threshold));
        return "Mensaje largo (vista previa). Primeras ideas: " + clean.substring(0, cut) + (cut < clean.length() ? "…" : "");
    }
}
