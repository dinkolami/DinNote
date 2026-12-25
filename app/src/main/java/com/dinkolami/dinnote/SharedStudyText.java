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
    static boolean clipboardRecent(long sent, long now) {
        return sent > 0 && now >= sent && now - sent <= 60L * 60 * 1000;
    }
    static String fingerprint(String content) {
        try {
            byte[] hash = java.security.MessageDigest.getInstance("SHA-256")
                .digest((content == null ? "" : content.trim()).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return java.util.Base64.getEncoder().encodeToString(hash);
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 unavailable", impossible);
        }
    }
    static boolean clipboardCandidate(String value, String promptHash, long sent, long copiedAt) {
        if (value == null || value.trim().isEmpty() || value.length() > 100000
                || linkOnly(value) || promptHash == null || promptHash.isEmpty() || sent <= 0) return false;
        // Some Android versions provide no timestamp. The armed prompt still must differ.
        if (copiedAt > 0 && copiedAt < sent) return false;
        return !fingerprint(value).equals(promptHash);
    }
    static String append(String old, String title, String answer) {
        return old + (old.isEmpty() ? "" : "\n\n") + "## " + title(title) + "\n" + answer;
    }
}
