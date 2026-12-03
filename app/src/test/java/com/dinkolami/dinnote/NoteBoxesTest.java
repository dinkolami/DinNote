package com.dinkolami.dinnote;

import java.util.List;

public final class NoteBoxesTest {
    public static void main(String[] args) {
        keepsBoxOrderAndCategories();
        retainsNestedLegacyBorders();
        wrapsOnlyCompleteBoxes();
        repairsOlderUnclosedBoxes();
        preservesCrlfAndFormatting();
        ignoresMarkersInMermaid();
        splitsQuoteFields();
        handlesOptionalQuoteFields();
        recognizesPenuturAndNisbah();
        recognizesAsalAndRujukan();
        keepsHardWrappedSourceTogether();
        skipsEarlierSourceParagraphs();
        recognizesSourceWithCopiedFormatting();
        recognizesSourceAfterUnicodeLineBreak();
        System.out.println("14 NoteBoxes regression tests passed");
    }

    private static void keepsBoxOrderAndCategories() {
        String quote = block(NoteBoxes.Kind.FIRMAN, true, "نص");
        String second = block(NoteBoxes.Kind.ULAMA, true, "كلام");
        NoteBoxes.Document note = NoteBoxes.parse("Pengenalan\n" + quote + "Prosa\n" + second + "Penutup");
        equal(List.of(NoteBoxes.Kind.FIRMAN, NoteBoxes.Kind.ULAMA),
                note.boxes.stream().map(box -> box.kind).toList());
        equal("نص\n", body(note, note.boxes.get(0)));
        equal("كلام\n", body(note, note.boxes.get(1)));
        equal(0, NoteBoxes.parse("Tulisan biasa\nنص\nSumber: Kitab").boxes.size());
    }

    private static void retainsNestedLegacyBorders() {
        String inner = block(NoteBoxes.Kind.SABDA, true, "حديث");
        String legacy = block(NoteBoxes.Kind.TABII, false, "أثر");
        String outer = block(NoteBoxes.Kind.CATATAN, false, "Sejarah\n" + inner + legacy + "Sambungan");
        String original = outer + block(NoteBoxes.Kind.SAHABAT, true, "قول");
        NoteBoxes.Document note = NoteBoxes.parse(original);
        equal(2, note.roots.size());
        equal(4, note.boxes.size());
        equal(List.of(false, true, false, true), note.boxes.stream().map(box -> box.quote).toList());
        equal(List.of(NoteBoxes.Kind.SABDA, NoteBoxes.Kind.TABII),
                note.roots.get(0).children.stream().map(box -> box.kind).toList());
        equal(NoteBoxes.Kind.SABDA, note.at(original.indexOf("حديث")).kind);
        equal(NoteBoxes.Kind.CATATAN, note.at(original.indexOf("Sambungan")).kind);
        equal(original, NoteBoxes.repair(original));
    }

    private static void wrapsOnlyCompleteBoxes() {
        String child = block(NoteBoxes.Kind.DALIL, false, "Teks");
        NoteBoxes.Document note = NoteBoxes.parse(block(NoteBoxes.Kind.FIRMAN, true, "قبل\n" + child + "بعد"));
        NoteBoxes.Box inner = note.boxes.get(1);
        equal(true, note.canWrap(inner.start, inner.end));
        equal(true, note.canWrap(inner.bodyStart, inner.bodyEnd));
        equal(true, note.canWrap(inner.bodyEnd, inner.bodyEnd));
        equal(false, note.canWrap(inner.start + 1, inner.bodyEnd));
        equal(false, note.canWrap(inner.headEnd, inner.headEnd));
    }

    private static void repairsOlderUnclosedBoxes() {
        String broken = NoteBoxes.END + "\n" + NoteBoxes.Kind.DALIL.opening(false) + "\nSatu\n"
                + block(NoteBoxes.Kind.HIKMAH, false, "Dua") + "Akhir";
        String repaired = NoteBoxes.repair(broken);
        equal(block(NoteBoxes.Kind.DALIL, false, "Satu")
                + block(NoteBoxes.Kind.HIKMAH, false, "Dua") + "Akhir", repaired);
        equal(repaired, NoteBoxes.repair(repaired));
        equal(NoteBoxes.Kind.DALIL.opening(false) + "\n\n" + NoteBoxes.END,
                NoteBoxes.repair(NoteBoxes.Kind.DALIL.opening(false) + "\n\n"));
    }

    private static void preservesCrlfAndFormatting() {
        String marker = NoteBoxes.Kind.SABDA.opening(true);
        equal(marker, NoteBoxes.normalizeMarker("  <b>**" + marker + "**</b>\r"));
        String text = (block(NoteBoxes.Kind.SABDA, true, "<b>حديث</b>") + "Hujung").replace("\n", "\r\n");
        NoteBoxes.Document note = NoteBoxes.parse(text);
        equal("<b>حديث</b>\r\n", body(note, note.boxes.get(0)));
        equal("<b>حديث</b>\r\nHujung", NoteBoxes.removeMarkers(text));
        equal(text, NoteBoxes.repair(text));
    }

    private static void ignoresMarkersInMermaid() {
        String diagram = "```mermaid\ngraph TD\n" + block(NoteBoxes.Kind.FIRMAN, true, "nod") + "```\n";
        NoteBoxes.Document note = NoteBoxes.parse(block(NoteBoxes.Kind.CATATAN, false, diagram));
        equal(1, note.boxes.size());
        equal(diagram, body(note, note.boxes.get(0)));
        equal(diagram, NoteBoxes.removeMarkers(note.text));
    }

    private static void splitsQuoteFields() {
        String text = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ\n---\nAmalan bergantung pada niat.\nSumber: al-Bukhari\n";
        NoteBoxes.SourceParagraph source = NoteBoxes.sourceParagraph(text, true);
        NoteBoxes.QuoteParts parts = new NoteBoxes.QuoteParts(text, source.start);
        equal(true, parts.explicitDivider);
        equal("إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ", text.substring(0, parts.arabicEnd).trim());
        equal("Amalan bergantung pada niat.", text.substring(parts.translationStart, parts.translationEnd).trim());
        equal("Sumber: al-Bukhari", text.substring(source.start, source.end));
        equal(true, source.hasText);
    }

    private static void handlesOptionalQuoteFields() {
        String text = "<b>الْعِلْمُ نُورٌ</b>\nIlmu ialah cahaya.\nSumber: ";
        NoteBoxes.SourceParagraph source = NoteBoxes.sourceParagraph(text, true);
        NoteBoxes.QuoteParts parts = new NoteBoxes.QuoteParts(text, source.start);
        equal(false, parts.explicitDivider);
        equal("Ilmu ialah cahaya.", text.substring(parts.translationStart, parts.translationEnd).trim());
        equal(false, source.hasText);
        String prose = "Teks Rumi sahaja\nالحمد لله";
        NoteBoxes.QuoteParts plain = new NoteBoxes.QuoteParts(prose, NoteBoxes.sourceParagraph(prose, true).start);
        equal(prose.length(), plain.translationStart);
    }

    private static void recognizesPenuturAndNisbah() {
        String translation = "الْعِلْمُ نُورٌ\nIlmu ialah cahaya.\n\n";
        for (String label : List.of("Penutur:", "**Penutur / Nisbah:**", "<b>Penutur/Nisbah</b>：")) {
            String attribution = label + " Sering dinisbahkan kepada Ali bin Abi Talib r.a.";
            String text = translation + attribution + "\n";
            NoteBoxes.SourceParagraph source = NoteBoxes.sourceParagraph(text, true);
            equal(true, source.hasText);
            equal(attribution, text.substring(source.start, source.end));
            NoteBoxes.QuoteParts parts = new NoteBoxes.QuoteParts(text, source.start);
            equal("Ilmu ialah cahaya.", text.substring(parts.translationStart, parts.translationEnd).trim());
        }
    }

    private static void recognizesAsalAndRujukan() {
        String translation = "الْعِلْمُ نُورٌ\nIlmu ialah cahaya.\n";
        for (String attribution : List.of(
                "Asal: Nukilan klasik.",
                "Rujukan: Kitab, halaman 12.",
                "Asal: Nukilan klasik.\nRujukan: Kitab, halaman 12.")) {
            String text = translation + attribution + "\n";
            NoteBoxes.SourceParagraph source = NoteBoxes.sourceParagraph(text, true);
            equal(true, source.hasText);
            equal(attribution, text.substring(source.start, source.end));
            NoteBoxes.QuoteParts parts = new NoteBoxes.QuoteParts(text, source.start);
            equal("Ilmu ialah cahaya.", text.substring(parts.translationStart, parts.translationEnd).trim());
        }
        equal(false, NoteBoxes.sourceParagraph(translation + "Asal:\nRujukan: ", true).hasText);
    }

    private static void keepsHardWrappedSourceTogether() {
        String attribution = "Penutur / Nisbah:\r\nSering dinisbahkan kepada Ali bin Abi Talib\r\natau ulama klasik.";
        String text = "Terjemahan.\r\n\r\n" + attribution + "\r\n \t\r\n";
        NoteBoxes.SourceParagraph source = NoteBoxes.sourceParagraph(text, true);
        equal(true, source.hasText);
        equal(attribution, text.substring(source.start, source.end));
    }

    private static void skipsEarlierSourceParagraphs() {
        for (String text : List.of(
                "Sumber: Petikan pertama.\n\nHuraian terakhir.",
                "Sumber ilmu boleh diperoleh melalui pengajian.",
                "Penutur: Ayat pertama.\n---\nTerjemahan.",
                "```mermaid\nSumber: Label dalam rajah\n```")) {
            equal(text.length(), NoteBoxes.sourceParagraph(text, true).start);
        }
        String beforeNestedBox = "Penutur: Ali bin Abi Talib.\n";
        equal(beforeNestedBox.length(), NoteBoxes.sourceParagraph(beforeNestedBox, false).start);
    }

    private static void recognizesSourceWithCopiedFormatting() {
        String attribution = "\u200e\u00a0<b>Sumber</b>\u200f: Sering dinisbahkan kepada Ali bin Abi Talib r.a.";
        String quote = block(NoteBoxes.Kind.SAHABAT, true,
                "الْعِلْمُ نُورٌ\nMaksud: Ilmu ialah cahaya.\n\n" + attribution + "\n\n\u200b");
        NoteBoxes.Document document = NoteBoxes.parse(quote);
        String content = body(document, document.boxes.get(0));
        NoteBoxes.SourceParagraph source = NoteBoxes.sourceParagraph(content, true);
        equal(true, source.hasText);
        equal(attribution, content.substring(source.start, source.end));
        NoteBoxes.QuoteParts parts = new NoteBoxes.QuoteParts(content, source.start);
        equal("Maksud: Ilmu ialah cahaya.", content.substring(parts.translationStart, parts.translationEnd).trim());
    }

    private static void recognizesSourceAfterUnicodeLineBreak() {
        String attribution = "Sumber: Nukilan klasik.";
        for (String separator : List.of("\u2028", "\u2029")) {
            String content = "Maksud: Amalan bergantung pada niat." + separator + attribution + separator;
            NoteBoxes.SourceParagraph source = NoteBoxes.sourceParagraph(content, true);
            equal(true, source.hasText);
            equal(attribution, content.substring(source.start, source.end));
        }
        equal(false, NoteBoxes.sourceParagraph("Sumber:\u200b\u00a0", true).hasText);
    }

    private static String block(NoteBoxes.Kind kind, boolean quote, String text) {
        return kind.opening(quote) + "\n" + text + (text.endsWith("\n") ? "" : "\n") + NoteBoxes.END + "\n";
    }

    private static String body(NoteBoxes.Document document, NoteBoxes.Box box) {
        return document.text.substring(box.bodyStart, box.bodyEnd);
    }

    private static void equal(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected " + expected + " but got " + actual);
        }
    }
}
