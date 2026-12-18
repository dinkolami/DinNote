package com.dinkolami.dinnote;

import org.junit.Test;
import static org.junit.Assert.*;

public class DalilAiPromptTest {
    @Test public void preservesTopicRequestsVerificationAndCapsCount() {
        String topic="فَاسْتَقِمْ كَمَا أُمِرْتَ — istiqamah";
        String p=DalilAiPrompt.build(topic,0,DalilAiPrompt.DEFAULT_COUNT);
        assertTrue(p.endsWith(topic));
        assertTrue(p.contains("sehingga 5 dalil"));
        assertTrue(p.contains("Jangan paksa cukup bilangan"));
        assertTrue(p.contains("Jangan mereka-reka"));
        assertTrue(p.contains("Syamilah"));
    }
    @Test public void respectsCategoryAndCount() {
        String p=DalilAiPrompt.build("Sabar",2,2);
        assertTrue(p.contains("Jenis: Hadis Nabi"));
        assertTrue(p.contains("sehingga 10 dalil"));
    }
    @Test public void rejectsEmptyOrInvalidSelections() {
        assertNotNull(DalilAiPrompt.topicError("  "));
        try { DalilAiPrompt.build("Sabar",99,0); fail("Invalid category"); } catch(IllegalArgumentException expected) {}
        try { DalilAiPrompt.build("Sabar",0,99); fail("Invalid count"); } catch(IllegalArgumentException expected) {}
        try { DalilAiPrompt.build(" ",0,0); fail("Blank topic"); } catch(IllegalArgumentException expected) {}
    }
    @Test public void rejectsOutgoingPromptInsteadOfAnswer() {
        assertNotNull(DalilAiPrompt.answerError(DalilAiPrompt.build("Sabar",0,0)));
        assertNotNull(DalilAiPrompt.answerError(""));
        assertNull(DalilAiPrompt.answerError("## Sabar\nTerjemahan dan syarah."));
    }
}
