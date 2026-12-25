package com.dinkolami.dinnote;

import org.junit.Test;
import static org.junit.Assert.*;

public class SharedStudyTextTest {
    @Test public void distinguishesLinksFromArabicAndMalayText() {
        assertTrue(SharedStudyText.linkOnly("https://chatgpt.com/share/example"));
        assertTrue(SharedStudyText.linkOnly("ChatGPT\nhttps://chatgpt.com/share/example"));
        assertTrue(SharedStudyText.linkOnly("HTTPS://example.com/a"));
        assertFalse(SharedStudyText.linkOnly("## Syarah\nالْحَمْدُ لِلَّهِ\nSumber https://example.com"));
        assertFalse(SharedStudyText.linkOnly(""));
    }
    @Test public void appendPreservesOriginal() {
        assertEquals("Asal\n\n## Kajian\nنَصٌّ", SharedStudyText.append("Asal", "Kajian", "نَصٌّ"));
        assertEquals("## Jawapan AI\nTeks", SharedStudyText.append("", "", "Teks"));
    }
    @Test public void clipboardOnlyAcceptsNewNonLinkText() {
        String prompt = "ARAHAN KAJIAN AI";
        String hash = SharedStudyText.fingerprint(prompt);
        assertFalse(SharedStudyText.clipboardCandidate(prompt, hash, 100, 110));
        assertFalse(SharedStudyText.clipboardCandidate("  " + prompt + "  ", hash, 100, 110));
        assertFalse(SharedStudyText.clipboardCandidate("Teks lama", hash, 100, 99));
        assertFalse(SharedStudyText.clipboardCandidate("https://chatgpt.com/share/example", hash, 100, 110));
        assertFalse(SharedStudyText.clipboardCandidate("", hash, 100, 110));
        assertFalse(SharedStudyText.clipboardCandidate("Teks", "", 100, 110));
        assertFalse(SharedStudyText.clipboardCandidate("x".repeat(100001), hash, 100, 110));
        assertTrue(SharedStudyText.clipboardCandidate("Syarah الْحَمْدُ لِلَّهِ", hash, 100, 110));
        assertTrue(SharedStudyText.clipboardCandidate("Teks baharu", hash, 100, 0));
    }
    @Test public void clipboardSessionExpiresAfterOneHour() {
        assertTrue(SharedStudyText.clipboardRecent(100, 3600100));
        assertFalse(SharedStudyText.clipboardRecent(100, 3600101));
        assertFalse(SharedStudyText.clipboardRecent(100, 99));
        assertFalse(SharedStudyText.clipboardRecent(0, 100));
    }
    @Test public void everyTextStudyRequestsOneCompleteCopyBlock() {
        String arabic="رُبَّ عَمَلٍ صَغِيرٍ";
        for(int mode=0;mode<AiStudyPrompt.LABELS.length;mode++){
            String prompt=AiStudyPrompt.build(mode,arabic,"Soalan");
            assertTrue(prompt.contains(AiStudyPrompt.COPY_FORMAT));
            assertTrue(prompt.endsWith(arabic));
            assertNotNull(AiAnswerLink.answerError(prompt));
        }
        for(int scope=0;scope<AiHybridPrompt.LABELS.length;scope++){
            String prompt=AiHybridPrompt.build(0,arabic,"",scope,java.util.Collections.emptyList());
            assertTrue(prompt.contains(AiStudyPrompt.COPY_FORMAT));
        }
        for(int mode=0;mode<AiSuitePrompt.LABELS.length;mode++){
            String prompt=AiSuitePrompt.build(mode,"Soalan",arabic,"Kitab B",AiSuitePrompt.defaultOption(mode),1);
            assertTrue(prompt.contains(AiStudyPrompt.COPY_FORMAT));
            assertFalse(prompt.contains("elakkan jadual dan blok kod"));
            assertNotNull(AiAnswerLink.answerError(prompt));
        }
        String dalil=DalilAiPrompt.build("Sabar",0,0);
        assertTrue(dalil.contains(AiStudyPrompt.COPY_FORMAT));
        assertFalse(dalil.contains("Elakkan jadual dan blok kod"));
        assertNotNull(DalilAiPrompt.answerError(dalil));
    }
    @Test public void recencyAndTitles() {
        assertTrue(SharedStudyText.recent(123, 456));
        assertFalse(SharedStudyText.recent(123, 122));
        assertFalse(SharedStudyText.recent(123, 123 + 86400001L));
        assertEquals("Jawapan AI", SharedStudyText.title(null));
        assertEquals("Kajian Arab", SharedStudyText.title(" Kajian\nArab "));
    }
}
