package com.dinkolami.dinnote;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class PdfAudioTextTest {
    @Test public void savedExtractWinsWithoutReadingPdf() {
        PdfAudioText.Result r = PdfAudioText.resolve(0, "Teks yang dibetulkan", () -> { throw new AssertionError(); });
        assertEquals("Teks yang dibetulkan", r.text);
    }
    @Test public void explicitSavedOnlyDoesNotReadPdf() {
        assertEquals(PdfAudioText.Status.SAVED_MISSING,
                PdfAudioText.resolve(1, " ", () -> { throw new AssertionError(); }).status);
    }
    @Test public void nativeHealthyWinsAndPdfOnlyIgnoresSaved() {
        assertEquals("Teks PDF", PdfAudioText.resolve(2, "Teks simpanan", () -> "Teks PDF").text);
    }
    @Test public void autoReadsNativeLayerWhenSavedTextIsEmpty() {
        for (String saved : new String[]{null, "", "   "}) {
            PdfAudioText.Result result = PdfAudioText.resolve(0, saved, () -> "Bacaan بِسْمِ اللَّهِ");
            assertEquals(PdfAudioText.Status.READY, result.status);
            assertEquals(java.text.Normalizer.normalize("Bacaan بِسْمِ اللَّهِ", java.text.Normalizer.Form.NFKC), result.text);
        }
    }
    @Test public void fragmentedArabicIsFlaggedWithoutGuessing() {
        String bad = "Melayu ا ل ح م د ل ل ه";
        PdfAudioText.Result result = PdfAudioText.resolve(0, "", () -> bad);
        assertTrue(result.damagedArabic);
        assertEquals(bad, result.text);
        assertFalse(PdfAudioText.resolve(0, "", () -> "Melayu الحمد لله").damagedArabic);
        assertFalse(PdfAudioText.resolve(0, "Melayu الحمد لله", () -> { throw new AssertionError(); }).damagedArabic);
    }
    @Test public void QuranFontPage87GlyphsAreNotReadableArabic() {
        String glyphs = "\uFBF5 \uFBF6 \uFBF7 \uFBF8 \uFBF9 \uFBFA \uFBFB \uFBFC \uFBFD \uFBFE";
        PdfAudioText.Result result = PdfAudioText.resolve(0, "", () -> "Teks Melayu\n" + glyphs + "\nTerjemahan");
        assertTrue(result.damagedArabic);
        assertTrue(PdfAudioText.sequentialPresentationGlyphs(glyphs));
        assertTrue(PdfAudioText.sequentialPresentationGlyphs("\uFBFE\u200F\n\uFBFD \uFBFC \uFBFB \uFBFA"));
        assertFalse(PdfAudioText.sequentialPresentationGlyphs("بِسْمِ اللَّهِ"));
        assertFalse(PdfAudioText.sequentialPresentationGlyphs("\uFEB3\uFEFC\uFEE1"));
        assertFalse(PdfAudioText.resolve(0, "آمَنُوا بِاللَّهِ", () -> glyphs).damagedArabic);
    }
    @Test public void normalizedQcfGlyphsStillDetected() {
        // Actual page 5 QCF_P087 code points as returned by a PDF text extractor.
        String raw = "\uFBF5 \uFBF6 \uFBF7 \uFBF8 \uFBF9 \uFBFA \uFBFB \uFBFC \uFBFD \uFBFE";
        String normalized = java.text.Normalizer.normalize(raw, java.text.Normalizer.Form.NFKC);
        assertTrue(PdfAudioText.encodedQuranGlyphs(normalized));
        assertTrue(PdfAudioText.resolve(0, "", () -> "Melayu\n" + normalized).damagedArabic);
        assertTrue(PdfAudioText.resolve(0, normalized, () -> { throw new AssertionError(); }).damagedArabic);
        assertFalse(PdfAudioText.encodedQuranGlyphs("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"));
        assertFalse(PdfAudioText.encodedQuranGlyphs("يَا أَيُّهَا الَّذِينَ آمَنُوا أَطِيعُوا اللَّهَ"));
        assertFalse(PdfAudioText.encodedQuranGlyphs("Ini teks Rumi yang sah."));
        String reverse = new StringBuilder(raw).reverse().toString();
        assertTrue(PdfAudioText.encodedQuranGlyphs(java.text.Normalizer.normalize(reverse, java.text.Normalizer.Form.NFKC)));
    }
    @Test public void reviewedAudioTextOverridesOnlyInAutoAndPreservesMarks() {
        String reviewed = "مِنْكُمْ وَأُولِي الْأَمْرِ";
        String extracted = "منكم وأولي الأمر";
        assertEquals(reviewed, PdfAudioText.resolve(0, reviewed, extracted, () -> { throw new AssertionError(); }).text);
        assertEquals(extracted, PdfAudioText.resolve(1, reviewed, extracted, () -> { throw new AssertionError(); }).text);
        assertEquals("PDF Asal", PdfAudioText.resolve(2, reviewed, extracted, () -> "PDF Asal").text);
        assertEquals(extracted, PdfAudioText.resolve(0, "   ", extracted, () -> { throw new AssertionError(); }).text);
        assertEquals("PDF Asal", PdfAudioText.resolve(0, "", "", () -> "PDF Asal").text);
        assertTrue(PdfAudioText.resolve(0, "\uFBF5\uFBF6\uFBF7\uFBF8\uFBF9\uFBFA", extracted,
                () -> { throw new AssertionError(); }).damagedArabic);
    }
    @Test public void damagedArabicDefaultsToMalayWithoutOverridingExplicitArabic() {
        assertTrue(PdfAudioText.shouldReadMalayForDamagedArabic(true, 0, true, false));
        assertFalse(PdfAudioText.shouldReadMalayForDamagedArabic(true, 0, false, false));
        assertTrue(PdfAudioText.shouldReadMalayForDamagedArabic(true, 0, false, true));
        assertTrue(PdfAudioText.shouldReadMalayForDamagedArabic(true, 2, false, false));
        assertFalse(PdfAudioText.shouldReadMalayForDamagedArabic(true, 1, true, true));
        assertFalse(PdfAudioText.shouldReadMalayForDamagedArabic(false, 0, true, true));
    }
    @Test public void imageOnlyAndUnsupportedOrFailedReadsAreDifferent() {
        assertEquals(PdfAudioText.Status.NO_TEXT, PdfAudioText.resolve(0, "", () -> "").status);
        assertEquals(PdfAudioText.Status.NO_TEXT, PdfAudioText.resolve(0, "", () -> "123").status);
        assertEquals(PdfAudioText.Status.UNAVAILABLE, PdfAudioText.resolve(0, "", () -> null).status);
    }
    @Test public void mixedScriptsChangeVoiceWithinLineAndRespectFilter() {
        String mixed = "Maksudnya: بِسْمِ اللَّهِ kemudian baca.";
        assertEquals(Arrays.asList("Maksudnya:", "بِسْمِ اللَّهِ", "kemudian baca."), PdfAudioText.phrases(mixed, 0, 1000));
        assertEquals(Arrays.asList("بِسْمِ اللَّهِ"), PdfAudioText.phrases(mixed, 1, 1000));
        assertEquals(Arrays.asList("Maksudnya:", "kemudian baca."), PdfAudioText.phrases(mixed, 2, 1000));
        assertTrue(PdfAudioText.isArabicPhrase("١. بِسْمِ اللَّهِ"));
        assertFalse(PdfAudioText.isArabicPhrase("1. Maksudnya"));
    }
}
