package com.dinkolami.dinnote;
import org.junit.Test;
import static org.junit.Assert.*;
public class AiAnswerLinkTest {
    @Test public void sourcesDoNotShareStorage() {
        assertFalse(AiAnswerLink.storageKey("n_a").equals(AiAnswerLink.storageKey("n_b")));
        assertFalse(AiAnswerLink.storageKey("n_a").equals(AiAnswerLink.storageKey("m_a")));
        assertFalse(AiAnswerLink.postingKey("matan_local_a"));
        assertFalse(AiAnswerLink.postingKey(null));
    }
    @Test public void matchesExactQuoteIncludingArabic() {
        assertTrue(AiAnswerLink.matches("  نِعْمَتَانِ\n", "نِعْمَتَانِ"));
        assertFalse(AiAnswerLink.matches("نِعْمَتَانِ", "نعمتان"));
        assertFalse(AiAnswerLink.matches("Petikan lama", "Petikan baharu"));
    }
    @Test public void markdownHeadingsOnlyChangeReadingCopy() {
        String raw = "# Tajuk\n## Terjemahan\n### Syarah\nنِعْمَتَانِ\nAyat # bukan tajuk";
        assertEquals("## Tajuk\n## Terjemahan\n## Syarah\nنِعْمَتَانِ\nAyat # bukan tajuk", AiAnswerLink.displayMarkdown(raw));
        assertEquals("# Tajuk", raw.substring(0, 7));
    }
    @Test public void excerptPreviewHidesOnlyHeadingMarkers() {
        String raw = "##SIAPA LEBIH LAYAK?\n  ## Terjemahan\n### Syarah\n\u2063#Matan\nنِعْمَتَانِ\nAyat ## kekal\n# label kekal";
        assertEquals("SIAPA LEBIH LAYAK?\nTerjemahan\nSyarah\nMatan\nنِعْمَتَانِ\nAyat ## kekal\n# label kekal", AiAnswerLink.displayExcerpt(raw));
        assertTrue(AiAnswerLink.matches(raw, raw));
        assertFalse(AiAnswerLink.matches(raw, AiAnswerLink.displayExcerpt(raw)));
        assertEquals("", AiAnswerLink.displayExcerpt(null));
    }
    @Test public void matchesCurrentMatanCandidatesOnly() {
        java.util.Set<String> quotes = new java.util.HashSet<>(java.util.Arrays.asList(
                "##Tajuk matan\nPetikan utama", "Huraian matan", "Subtopik yang disimpan"));
        assertTrue(AiAnswerLink.matchesAny("  ##Tajuk matan\nPetikan utama  ", quotes));
        assertTrue(AiAnswerLink.matchesAny("Huraian matan", quotes));
        assertTrue(AiAnswerLink.matchesAny("Subtopik yang disimpan", quotes));
        assertFalse(AiAnswerLink.matchesAny("Petikan utama", quotes));
        assertFalse(AiAnswerLink.matchesAny("Matan lain", quotes));
        assertFalse(AiAnswerLink.matchesAny("", quotes));
        assertFalse(AiAnswerLink.matchesAny(null, quotes));
    }
    @Test public void rejectEmptyOversizedOrOutgoingPrompt() {
        assertTrue(AiAnswerLink.answerError("  ") != null);
        assertTrue(AiAnswerLink.answerError(new String(new char[100001]).replace('\0','a')) != null);
        for (int i=0;i<AiStudyPrompt.LABELS.length;i++)
            assertTrue(AiAnswerLink.answerError(AiStudyPrompt.build(i,"الصِّحَّةُ","Apakah makna?")) != null);
        assertEquals(null, AiAnswerLink.answerError("Kesihatan ialah nikmat Allah."));
    }
}
