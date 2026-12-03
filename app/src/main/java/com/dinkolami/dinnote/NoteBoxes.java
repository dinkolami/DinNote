package com.dinkolami.dinnote;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class NoteBoxes {
    static final String END = "---KOTAKTAMAT---";
    static final String PREFIX = "---KOTAK";
    static final String QUOTE = "PETIKAN";
    static final String MARKER = PREFIX + "(" + QUOTE
            + ")?(DALIL|HIKMAH|CATATAN|FIRMAN|SABDA|SAHABAT|TABII|ULAMA|TAMAT)---";
    static final Pattern LINE = Pattern.compile("(?m)^" + MARKER + "[ \\t]*(?=\\r?$)");
    private static final String DIAGRAM = "(?s:\\x60\\x60\\x60mermaid[ \\t]*\\r?\\n.*?"
            + "^\\x60\\x60\\x60[ \\t]*(?:\\r?\\n|$))";
    private static final Pattern STRUCTURE = Pattern.compile("(?m)^"
            + "(?:" + DIAGRAM + "|" + MARKER + "[ \\t]*(?=\\r?$))");
    private static final Pattern QUOTE_DIVIDER = Pattern.compile("(?m)^[ \\t]*---[ \\t]*(?=\\r?$)");
    private static final Pattern SOURCE_LABEL = Pattern.compile(
            "(?i)^(?:Sumber|Penutur(?: */ *Nisbah)?|Asal|Rujukan|Riwayat|المصدر) *[:：]");
    private static final Pattern SOURCE_IGNORABLE = Pattern.compile("\\p{Cf}");
    private static final Pattern SOURCE_SPACES = Pattern.compile("[\\p{Zs}\\t]");
    private static final Pattern FORMATTING = Pattern.compile("</?[biu]>|<color=#[0-9a-fA-F]{6}>|</color>|\\*");

    enum Kind {
        DALIL("Dalil", 3),
        HIKMAH("Kalam Hikmah", 14),
        CATATAN("Catatan Penting", 0),
        FIRMAN("Firman Allah SWT", 3),
        SABDA("Sabda Nabi SAW", 3),
        SAHABAT("Kata Sahabat Rdh.", 12),
        TABII("Kata Tabi'in Rhm.", 13),
        ULAMA("Kata Ulama' Rhm.", 14);

        final String label;
        final int readingMode;

        Kind(String label, int readingMode) {
            this.label = label;
            this.readingMode = readingMode;
        }

        boolean sacred() {
            return this == FIRMAN || this == SABDA;
        }

        String opening(boolean quote) {
            return PREFIX + (quote ? QUOTE : "") + name() + "---";
        }
    }

    static final class Box {
        final Kind kind;
        final boolean quote;
        final int index, start, headEnd, bodyStart;
        final List<Box> children = new ArrayList<>();
        int bodyEnd, closeEnd, end, depth;
        boolean closed;

        Box(Matcher opening, String text, int index) {
            this.kind = Kind.valueOf(opening.group(2));
            this.quote = opening.group(1) != null;
            this.index = index;
            start = opening.start();
            headEnd = opening.end();
            bodyStart = afterLine(text, headEnd);
            bodyEnd = closeEnd = end = text.length();
        }

        boolean overlaps(int from, int to) {
            return start < to && end > from;
        }
    }

    static final class Document {
        final String text;
        final List<Box> boxes = new ArrayList<>();
        final List<Box> roots = new ArrayList<>();
        final List<int[]> orphanEnds = new ArrayList<>();

        Document(String text) {
            this.text = text;
        }

        Box at(int cursor) {
            Box current = null;
            for (Box box : boxes) {
                if (box.start > cursor) break;
                if (cursor < box.end || cursor == box.start) current = box;
            }
            return current;
        }

        boolean canWrap(int from, int to) {
            for (Box box : boxes) {
                if (box.start >= to && from != to) break;
                if (from == to) {
                    if (from > box.start && from < box.end
                            && (from < box.bodyStart || from > box.bodyEnd)) return false;
                } else if (box.overlaps(from, to)
                        && !(from <= box.start && to >= box.closeEnd)
                        && !(from >= box.bodyStart && to <= box.bodyEnd)) {
                    return false;
                }
            }
            return true;
        }
    }

    private NoteBoxes() {}

    static Document parse(String text) {
        Document document = new Document(text);
        if (!text.contains(PREFIX)) return document;
        ArrayDeque<Box> open = new ArrayDeque<>();
        Matcher markers = STRUCTURE.matcher(text);
        while (markers.find()) {
            if (markers.group(2) == null) continue;
            if (markers.group(2).equals("TAMAT")) {
                if (open.isEmpty()) {
                    document.orphanEnds.add(new int[]{markers.start(), afterLine(text, markers.end())});
                    continue;
                }
                Box box = open.pop();
                box.bodyEnd = markers.start();
                box.closeEnd = markers.end();
                box.end = afterLine(text, box.closeEnd);
                box.closed = true;
            } else {
                Box box = new Box(markers, text, document.boxes.size());
                document.boxes.add(box);
                open.push(box);
            }
        }

        open.clear();
        for (Box box : document.boxes) {
            // Older malformed runs treated the next opening as the end of an unclosed box.
            if (!box.closed && box.index + 1 < document.boxes.size()) {
                box.bodyEnd = box.closeEnd = box.end = document.boxes.get(box.index + 1).start;
            }
            while (!open.isEmpty() && box.start >= open.peek().bodyEnd) open.pop();
            if (open.isEmpty()) {
                document.roots.add(box);
            } else {
                box.depth = open.peek().depth + 1;
                open.peek().children.add(box);
            }
            open.push(box);
        }
        return document;
    }

    static String repair(String text) {
        Document document = parse(text);
        List<int[]> edits = new ArrayList<>(document.orphanEnds);
        for (Box box : document.boxes) {
            if (!box.closed) edits.add(new int[]{box.end, box.end});
        }
        if (edits.isEmpty()) return text;
        edits.sort((first, second) -> Integer.compare(first[0], second[0]));
        StringBuilder result = new StringBuilder(text.length());
        int previous = 0;
        for (int[] edit : edits) {
            result.append(text, previous, edit[0]);
            if (edit[0] == edit[1]) {
                if (result.length() > 0 && result.charAt(result.length() - 1) != '\n') result.append('\n');
                result.append(END);
                if (edit[0] < text.length()) result.append('\n');
            }
            previous = edit[1];
        }
        return result.append(text, previous, text.length()).toString();
    }

    static int afterLine(String text, int end) {
        if (end < text.length() && text.charAt(end) == '\r') end++;
        if (end < text.length() && text.charAt(end) == '\n') end++;
        return end;
    }

    static String normalizeMarker(String line) {
        if (!line.contains(PREFIX)) return line;
        String marker = FORMATTING.matcher(line).replaceAll("").trim();
        return LINE.matcher(marker).matches() ? marker : line;
    }

    static String removeMarkers(String text) {
        if (!text.contains(PREFIX)) return text;
        Matcher markers = STRUCTURE.matcher(text);
        StringBuilder result = new StringBuilder(text.length());
        int previous = 0;
        while (markers.find()) {
            if (markers.group(2) == null) continue;
            result.append(text, previous, markers.start());
            previous = afterLine(text, markers.end());
        }
        return result.append(text, previous, text.length()).toString();
    }

    static final class SourceParagraph {
        final int start, end;
        final boolean hasText;

        SourceParagraph(int start, int end, boolean hasText) {
            this.start = start;
            this.end = end;
            this.hasText = hasText;
        }
    }

    static SourceParagraph sourceParagraph(String text, boolean lastPart) {
        if (lastPart) {
            int start = -1, end = -1;
            boolean hasText = false;
            boolean textBelow = false;
            for (int lineEnd = text.length();;) {
                int lineStart = sourceLineStart(text, lineEnd);
                // Ignore rich-text and directional marks for matching. Keep the original source range.
                String line = cleanSourceLine(text.substring(lineStart, lineEnd));
                if (line.equals("---") || line.startsWith("```")) break;
                if (line.isEmpty()) {
                    if (end >= 0) break;
                } else {
                    if (end < 0) {
                        end = lineEnd;
                        while (end > lineStart && (Character.isWhitespace(text.charAt(end - 1))
                                || Character.isSpaceChar(text.charAt(end - 1)))) end--;
                    }
                    Matcher label = SOURCE_LABEL.matcher(line);
                    if (label.find()) {
                        start = lineStart;
                        textBelow |= !line.substring(label.end()).trim().isEmpty();
                        hasText = textBelow;
                    } else {
                        textBelow = true;
                    }
                }
                if (lineStart == 0) break;
                lineEnd = previousSourceLineEnd(text, lineStart);
            }
            if (start >= 0) return new SourceParagraph(start, end, hasText);
        }
        return new SourceParagraph(text.length(), text.length(), false);
    }

    record SourceGap(int textEnd, int blankLines) {}

    static SourceGap sourceGap(String text, int sourceStart) {
        if (sourceStart == text.length()) return new SourceGap(sourceStart, 0);
        int textEnd = sourceStart;
        int blankLines = 0;
        for (int start = sourceStart; start > 0;) {
            textEnd = previousSourceLineEnd(text, start);
            start = sourceLineStart(text, textEnd);
            if (!cleanSourceLine(text.substring(start, textEnd)).isEmpty()) break;
            blankLines++;
        }
        return new SourceGap(textEnd, blankLines);
    }

    private static String cleanSourceLine(String line) {
        String plain = FORMATTING.matcher(line).replaceAll("");
        plain = SOURCE_IGNORABLE.matcher(plain).replaceAll("");
        return SOURCE_SPACES.matcher(plain).replaceAll(" ").trim();
    }

    private static int sourceLineStart(String text, int end) {
        int start = end;
        while (start > 0 && !sourceLineBreak(text.charAt(start - 1))) start--;
        return start;
    }

    private static int previousSourceLineEnd(String text, int start) {
        int end = start - 1;
        return end > 0 && text.charAt(end) == '\n' && text.charAt(end - 1) == '\r' ? end - 1 : end;
    }

    private static boolean sourceLineBreak(char character) {
        return character == '\n' || character == '\r' || character == '\u2028' || character == '\u2029';
    }

    static final class QuoteParts {
        final int arabicEnd, translationStart, translationEnd;
        final boolean explicitDivider;

        QuoteParts(String text, int sourceStart) {
            translationEnd = sourceStart;
            Matcher divider = QUOTE_DIVIDER.matcher(text);
            explicitDivider = divider.find() && divider.start() < sourceStart;
            if (explicitDivider) {
                arabicEnd = divider.start();
                translationStart = afterLine(text, divider.end());
            } else {
                arabicEnd = translationStart = translationBoundary(text, sourceStart);
            }
        }
    }

    private static int translationBoundary(String text, int limit) {
        boolean seenArabic = false;
        for (int start = 0; start < limit;) {
            int end = text.indexOf('\n', start);
            if (end < 0 || end > limit) end = limit;
            String line = FORMATTING.matcher(text.substring(start, end)).replaceAll("").trim();
            if (!line.isEmpty()) {
                boolean arabic = false;
                boolean latin = false;
                for (int i = 0; i < line.length();) {
                    int cp = line.codePointAt(i);
                    i += Character.charCount(cp);
                    if (!Character.isLetter(cp)) continue;
                    Character.UnicodeScript script = Character.UnicodeScript.of(cp);
                    arabic |= script == Character.UnicodeScript.ARABIC;
                    latin |= script == Character.UnicodeScript.LATIN;
                }
                if (seenArabic && latin) return start;
                if (!seenArabic && latin) return limit;
                seenArabic |= arabic;
            }
            start = end + 1;
        }
        return limit;
    }
}
