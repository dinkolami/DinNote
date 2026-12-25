package com.dinkolami.dinnote;
import org.junit.Test;
import static org.junit.Assert.*;
public class YoutubePostLinkTest {
    private static final String ID = "AbC_de-1234";
    @Test public void supportsVideoLinkForms() {
        assertEquals(ID, YoutubePostLink.videoId("https://www.youtube.com/watch?feature=share&v="+ID+"&t=10"));
        assertEquals(ID, YoutubePostLink.videoId("https://youtu.be/"+ID+"?si=abc"));
        assertEquals(ID, YoutubePostLink.videoId("https://m.youtube.com/shorts/"+ID));
        assertEquals(ID, YoutubePostLink.videoId("https://youtube.com/live/"+ID));
        assertEquals(ID, YoutubePostLink.videoId("https://youtube.com/embed/"+ID));
    }
    @Test public void rejectsInvalidLinksAndLookalikes() {
        for (String link : new String[]{"https://youtube.com.evil.test/watch?v="+ID,
            "https://youtube.com@evil.test/watch?v="+ID, "https://evil.test@youtube.com/watch?v="+ID,
            "https://youtube.com:443/watch?v="+ID, "https://youtu.be/short",
            "https://youtube.com/watch?v="+ID+"&v="+ID, "https://youtube.com/watch?v=%22"+ID,
            "https://youtube.com/shorts/other/"+ID, "https://youtu.be/"+ID+"/extra",
            "https://youtube.com/playlist?list="+ID, "javascript:alert(1)"}) {
            assertNull(link, YoutubePostLink.videoId(link));
        }
    }
    @Test public void matchesSeparateLinesAndKeepsTextRanges() {
        String first = "  https://youtu.be/"+ID+"  \r\n";
        String second = "https://youtube.com/shorts/"+ID;
        String source = "Tajuk\r\n"+first+"Teks https://youtu.be/"+ID+"\n"+second;
        java.util.List<YoutubePostLink.Match> matches = YoutubePostLink.find(source);
        assertEquals(2, matches.size());
        assertEquals(first, source.substring(matches.get(0).start, matches.get(0).end));
        assertEquals(second, source.substring(matches.get(1).start, matches.get(1).end));
        assertEquals(ID, matches.get(1).id);
    }
    @Test public void removesOnlySelectedDuplicateAndPreservesOtherText() {
        String link = "https://youtu.be/"+ID;
        String raw = "Tajuk\r\n"+link+"\r\n---BOX---\r\nTeks\r\n"+link+"\r\nAkhir";
        String display = raw.replace("\r\n","\n");
        java.util.List<YoutubePostLink.Match> matches = YoutubePostLink.mapToOriginal(raw,display,YoutubePostLink.find(display));
        assertEquals("Tajuk\r\n"+link+"\r\n---BOX---\r\nTeks\r\nAkhir",YoutubePostLink.remove(raw,matches.get(1)));
    }
    @Test public void mapsFilteredUniqueUrlButRejectsAmbiguousDuplicate() {
        String link = "https://youtu.be/"+ID;
        String other = "https://youtube.com/watch?v="+ID;
        String raw = link+"\n"+other+"\n"+link+"\nAkhir";
        String filtered = other+"\n";
        java.util.List<YoutubePostLink.Match> mapped = YoutubePostLink.mapToOriginal(raw,filtered,YoutubePostLink.find(filtered));
        assertEquals(link+"\n"+link+"\nAkhir",YoutubePostLink.remove(raw,mapped.get(0)));
        mapped = YoutubePostLink.mapToOriginal(raw,link,YoutubePostLink.find(link));
        assertNull("ambiguous duplicate",mapped.get(0));
        assertEquals(raw,YoutubePostLink.remove(raw,mapped.get(0)));
    }
}
