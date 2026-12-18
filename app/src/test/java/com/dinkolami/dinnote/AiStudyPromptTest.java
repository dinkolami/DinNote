package com.dinkolami.dinnote;

import java.util.HashSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class AiStudyPromptTest {
    private static final String ARABIC = "نِعْمَتَانِ مَغْبُونٌ فِيهِمَا كَثِيرٌ مِنَ النَّاسِ";

    @Test public void allModesKeepExactArabicAndHaveDistinctInstructions() {
        HashSet<String> prompts = new HashSet<>();
        for (int i = 0; i < AiStudyPrompt.LABELS.length; i++) {
            String value = AiStudyPrompt.build(i, ARABIC, "Apakah maksud maghbun?");
            assertTrue(value.endsWith("\n\nPETIKAN:\n" + ARABIC));
            assertTrue(value.contains("Jangan mereka-reka rujukan"));
            assertTrue(prompts.add(value));
        }
        assertEquals(7, prompts.size());
    }

    @Test public void customQuestionOnlyAppearsInCustomMode() {
        String question = "Apakah makna مَغْبُونٌ?";
        assertTrue(AiStudyPrompt.build(AiStudyPrompt.CUSTOM, ARABIC, question).contains("\n\nSOALAN:\n" + question));
        assertFalse(AiStudyPrompt.build(0, ARABIC, question).contains(question));
    }

    @Test public void blankCustomQuestionIsRejected() {
        try {
            AiStudyPrompt.build(AiStudyPrompt.CUSTOM, ARABIC, "  ");
            fail("Expected blank question rejection");
        } catch (IllegalArgumentException expected) {
            assertEquals("Masukkan soalan", expected.getMessage());
        }
    }

    @Test public void invalidModesAndEmptyExcerptAreRejected() {
        try {
            AiStudyPrompt.build(-1, ARABIC, "");
            fail("Expected invalid mode rejection");
        } catch (IllegalArgumentException expected) {}
        try {
            AiStudyPrompt.build(0, "", "");
            fail("Expected empty excerpt rejection");
        } catch (IllegalArgumentException expected) {}
    }
}
