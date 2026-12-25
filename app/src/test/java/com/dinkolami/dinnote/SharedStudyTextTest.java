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
    @Test public void recencyAndTitles() {
        assertTrue(SharedStudyText.recent(123, 456));
        assertFalse(SharedStudyText.recent(123, 122));
        assertFalse(SharedStudyText.recent(123, 123 + 86400001L));
        assertEquals("Jawapan AI", SharedStudyText.title(null));
        assertEquals("Kajian Arab", SharedStudyText.title(" Kajian\nArab "));
    }
}
