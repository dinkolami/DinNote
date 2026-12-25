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
    @Test public void recencyAndTitles() {
        assertTrue(SharedStudyText.recent(123, 456));
        assertFalse(SharedStudyText.recent(123, 122));
        assertFalse(SharedStudyText.recent(123, 123 + 86400001L));
        assertEquals("Jawapan AI", SharedStudyText.title(null));
        assertEquals("Kajian Arab", SharedStudyText.title(" Kajian\nArab "));
    }
}
