package com.dinkolami.dinnote;

/** Local-only rules for text returned via Android's share sheet. */
final class SharedStudyText {
    private SharedStudyText() {}
    static boolean linkOnly(String raw) {
        if (raw == null) return false;
        String value = raw.trim();
        if (value.matches("(?i)<?https?://[^\\s<>]+>?")) return true;
        // Some share sheets include a generic app label on a separate line.
        return value.matches("(?is)(?:ChatGPT|OpenAI|Shared from ChatGPT|Kongsi daripada ChatGPT)\\s*[:\\-]?\\s*<?https?://[^\\s<>]+>?");
    }
    static String title(String raw) {
        String value = raw == null ? "" : raw.replaceAll("\\s+", " ").trim();
        if (value.isEmpty() || linkOnly(value)) return "Jawapan AI";
        int count = value.codePointCount(0, value.length());
        return count > 140 ? value.substring(0, value.offsetByCodePoints(0, 140)) : value;
    }
    static boolean recent(long sent, long now) {
        return sent > 0 && now >= sent && now - sent <= 24L * 60 * 60 * 1000;
    }
    static String append(String old, String title, String answer) {
        return old + (old.isEmpty() ? "" : "\n\n") + "## " + title(title) + "\n" + answer;
    }
}
