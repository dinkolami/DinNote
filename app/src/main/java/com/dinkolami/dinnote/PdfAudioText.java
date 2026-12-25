package com.dinkolami.dinnote;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.function.Supplier;

/** Page text selection and speech segmentation, independent of the Android PDF renderer. */
final class PdfAudioText {
    static final int AUTO = 0, SAVED_ONLY = 1, PDF_ONLY = 2;
    enum Status { READY, SAVED_MISSING, NO_TEXT, UNAVAILABLE }
    static final class Result {
        final String text;
        final boolean damagedArabic;
        final Status status;
        Result(String text, boolean damagedArabic, Status status) {
            this.text = text;
            this.damagedArabic = damagedArabic;
            this.status = status;
        }
    }
    private static String normalized(String value) {
        return value == null ? null : Normalizer.normalize(value, Normalizer.Form.NFKC);
    }

    // A null reader result means extraction failed; an empty result means no text layer.
    static Result resolve(int mode, String saved, Supplier<String> nativeReader) {
        return resolve(mode, "", saved, nativeReader);
    }

    // Audio-specific text is user-reviewed and used only in Auto mode.
    // Explicit source choices continue to bypass it.
    static Result resolve(int mode, String audioText, String saved, Supplier<String> nativeReader) {
        if (mode == AUTO && audioText != null && !audioText.trim().isEmpty())
            return new Result(audioText, encodedQuranGlyphs(audioText), Status.READY);
        if (mode != PDF_ONLY && saved != null && !saved.trim().isEmpty())
            return new Result(saved, encodedQuranGlyphs(saved), Status.READY);
        if (mode == SAVED_ONLY) return new Result("", false, Status.SAVED_MISSING);

        String raw = nativeReader.get();
        String nativeText = normalized(raw);
        if (hasLetters(nativeText))
            return new Result(nativeText, encodedQuranGlyphs(raw) || fragmentedArabic(nativeText), Status.READY);
        return new Result("", false, nativeText == null ? Status.UNAVAILABLE : Status.NO_TEXT);
    }

    // Applies only to damaged Arabic pages. Never override an explicit Arabic-only
    // filter, and never attempt Latin playback when there is no Latin text.
    static boolean shouldReadMalayForDamagedArabic(boolean hasLatin, int languageFilter,
                                                   boolean defaultMalay, boolean sessionConsent) {
        return hasLatin && languageFilter != 1 && (languageFilter == 2 || defaultMalay || sessionConsent);
    }

    static boolean hasLetters(String text) {
        return text != null && text.codePoints().anyMatch(Character::isLetter);
    }
    private static int script(int cp) {
        if (!Character.isLetter(cp)) return 0;
        Character.UnicodeScript s = Character.UnicodeScript.of(cp);
        return s == Character.UnicodeScript.ARABIC ? 1 : s == Character.UnicodeScript.LATIN ? 2 : 0;
    }
    static boolean isArabicPhrase(String value) {
        for (int i = 0; i < value.length();) {
            int cp = value.codePointAt(i);
            int language = script(cp);
            if (language != 0) return language == 1;
            i += Character.charCount(cp);
        }
        return false;
    }
    // Some Quran page fonts (QCF_Pxxx) map whole words to consecutive
    // presentation-form code points. Normalization destroys this evidence.
    // A sequence of five consecutive glyph codes is not ordinary Arabic text.
    static boolean sequentialPresentationGlyphs(String value) {
        if (value == null) return false;
        int previous = -1, direction = 0, count = 0;
        for (int offset = 0; offset < value.length();) {
            int cp = value.codePointAt(offset);
            offset += Character.charCount(cp);
            int type = Character.getType(cp);
            if (Character.isWhitespace(cp) || type == Character.SPACE_SEPARATOR
                    || type == Character.FORMAT || type == Character.NON_SPACING_MARK
                    || type == Character.COMBINING_SPACING_MARK) continue;
            if (cp < 0xFB50 || cp > 0xFDFF) {
                previous = -1;
                direction = count = 0;
                continue;
            }
            int delta = cp - previous;
            if (Math.abs(delta) == 1) {
                count = delta == direction ? count + 1 : 2;
                direction = delta;
            } else {
                count = 1;
                direction = 0;
            }
            if (count >= 5) return true;
            previous = cp;
        }
        return false;
    }

    // Android may already have expanded the presentation glyphs before returning
    // text. Match distinctive normalized runs as well, in either glyph order.
    private static final class NormalizedGlyphSignatures {
        static final java.util.Set<String> VALUES = build();
        private static java.util.Set<String> build() {
            java.util.Set<String> signatures = new java.util.HashSet<>();
            for (int first = 0xFB50; first <= 0xFBFF - 5; first++) {
                for (int direction : new int[]{1, -1}) {
                    StringBuilder raw = new StringBuilder();
                    for (int i = 0; i < 6; i++)
                        raw.appendCodePoint(first + (direction == 1 ? i : 5 - i));
                    String signature = compactArabic(normalized(raw.toString()));
                    // Only use distinctive extended-script sequences, not ordinary Arabic letters.
                    long extended = signature.codePoints().filter(cp -> cp >= 0x0671 && cp <= 0x06FF).count();
                    if (extended >= 3 && signature.length() >= 6 && signature.indexOf('|') < 0)
                        signatures.add(signature);
                }
            }
            return signatures;
        }
    }
    private static String compactArabic(String value) {
        StringBuilder out = new StringBuilder();
        if (value == null) return "";
        for (int offset = 0; offset < value.length();) {
            int cp = value.codePointAt(offset);
            offset += Character.charCount(cp);
            int type = Character.getType(cp);
            if (Character.isWhitespace(cp) || type == Character.SPACE_SEPARATOR || type == Character.FORMAT
                    || type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK
                    || type == Character.ENCLOSING_MARK) continue;
            if (script(cp) == 1) out.appendCodePoint(cp);
            else out.append('|');
        }
        return out.toString();
    }
    static boolean encodedQuranGlyphs(String value) {
        if (value == null || value.isEmpty()) return false;
        if (sequentialPresentationGlyphs(value)) return true;
        String compact = compactArabic(normalized(value));
        if (!compact.codePoints().anyMatch(cp -> cp >= 0x0671 && cp <= 0x06FF)) return false;
        for (String signature : NormalizedGlyphSignatures.VALUES)
            if (compact.contains(signature)) return true;
        return false;
    }

    static boolean fragmentedArabic(String value) {
        if (value == null || value.isEmpty()) return false;
        String normalized = normalized(value);
        int letters = 0, consecutive = 0, single = 0, words = 0;
        for (int i = 0; i <= normalized.length();) {
            int cp = i < normalized.length() ? normalized.codePointAt(i) : -1;
            i += cp < 0 ? 1 : Character.charCount(cp);
            if (cp >= 0 && script(cp) == 1) { letters++; continue; }
            int type = cp < 0 ? -1 : Character.getType(cp);
            if (type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK
                    || type == Character.ENCLOSING_MARK || type == Character.FORMAT) continue;
            if (letters > 0) {
                words++;
                if (letters == 1) { single++; consecutive++; if (consecutive >= 5) return true; }
                else consecutive = 0;
                letters = 0;
            }
            if (cp >= 0 && Character.isLetter(cp)) consecutive = 0;
        }
        return single >= 6 && single * 100 >= words * 65;
    }

    // Preserve words and diacritics; change voices at script boundaries, even within a line.
    static ArrayList<String> phrases(String clean, int languageFilter, int limit) {
        ArrayList<String> result = new ArrayList<>();
        limit = Math.max(2, limit);
        for (String line : clean.split("\\n+")) {
            StringBuilder run = new StringBuilder();
            int lang = 0;
            for (int p = 0; p < line.length();) {
                int cp = line.codePointAt(p);
                p += Character.charCount(cp);
                int next = script(cp);
                if (next != 0 && lang != 0 && next != lang) {
                    append(result, run.toString(), lang, languageFilter, limit);
                    run.setLength(0);
                }
                if (next != 0) lang = next;
                run.appendCodePoint(cp);
            }
            append(result, run.toString(), lang, languageFilter, limit);
        }
        return result;
    }
    private static void append(ArrayList<String> out, String run, int lang, int filter, int limit) {
        if (lang == 0 || (filter != 0 && filter != lang)) return;
        String part = run.trim();
        for (int a = 0; a < part.length();) {
            int b = Math.min(part.length(), a + limit);
            if (b < part.length()) {
                int space = part.lastIndexOf(' ', b);
                if (space > a) b = space;
                else if (Character.isHighSurrogate(part.charAt(b - 1))) b--;
            }
            String phrase = part.substring(a, b).trim();
            if (!phrase.isEmpty()) out.add(phrase);
            a = b;
        }
    }
}
