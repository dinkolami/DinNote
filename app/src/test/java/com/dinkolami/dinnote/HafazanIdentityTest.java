package com.dinkolami.dinnote;

import org.junit.Test;
import static org.junit.Assert.*;

public class HafazanIdentityTest {
    private static String box(String value) {
        return "---KOTAKHIKMAH---\n" + value + "\n---KOTAKTAMAT---\n";
    }

    @Test public void differentBoxesKeepIdentityWhenReordered() {
        String a = box("Petikan A");
        String b = box("Petikan B");
        String[] before = HafazanIdentity.boxIds(NoteBoxes.parse(a + b));
        String[] after = HafazanIdentity.boxIds(NoteBoxes.parse(b + a));
        assertEquals(before[0], after[1]);
        assertEquals(before[1], after[0]);
        assertNotEquals(before[0], before[1]);
    }

    @Test public void identicalBoxesHaveDifferentIdentities() {
        String a = box("Petikan sama");
        String[] ids = HafazanIdentity.boxIds(NoteBoxes.parse(a + a));
        assertEquals(2, ids.length);
        assertNotEquals(ids[0], ids[1]);
    }

    @Test public void contentChangeGetsNewIdentity() {
        String[] before = HafazanIdentity.boxIds(NoteBoxes.parse(box("Teks lama")));
        String[] after = HafazanIdentity.boxIds(NoteBoxes.parse(box("Teks baharu")));
        assertNotEquals(before[0], after[0]);
    }

    private static String legacy(String value) {
        return "---BERKOTAK---\n## Muqaddimah\n" + value + "\n---TAMAT---\n";
    }

    @Test public void legacyBoxExcludesFollowingBoldAndDivider() {
        String block = legacy("Teks pembukaan.");
        String source = block + "\n<b>Alhamdulillah...</b>\n---DIAMONDS---\nTeks luar";
        java.util.List<HafazanIdentity.StudyBox> entries = HafazanIdentity.studyBoxes(NoteBoxes.parse(source));
        assertEquals(1, entries.size());
        HafazanIdentity.StudyBox entry = entries.get(0);
        assertEquals(block, source.substring(entry.start, entry.end));
        assertEquals(-2, entry.editIndex);
        assertTrue(source.substring(entry.bodyStart, entry.end).startsWith("## Muqaddimah"));
    }

    @Test public void mixedBoxesFollowSourceAndPreserveModernIds() {
        String a = legacy("A"), b = box("B"), c = legacy("C");
        NoteBoxes.Document doc = NoteBoxes.parse(a + b + c);
        java.util.List<HafazanIdentity.StudyBox> entries = HafazanIdentity.studyBoxes(doc);
        assertEquals(3, entries.size());
        assertEquals(-2, entries.get(0).editIndex);
        assertEquals(0, entries.get(1).editIndex);
        assertEquals(-3, entries.get(2).editIndex);
        assertEquals(HafazanIdentity.boxIds(doc)[0], entries.get(1).id);
        java.util.List<HafazanIdentity.StudyBox> reordered = HafazanIdentity.studyBoxes(NoteBoxes.parse(c + b + a));
        assertEquals(entries.get(0).id, reordered.get(2).id);
        assertEquals(entries.get(2).id, reordered.get(0).id);
    }

    @Test public void ignoreUnclosedAndDiagramMarkers() {
        String source = "\u0060\u0060\u0060mermaid\n" + legacy("Diagram") + "\u0060\u0060\u0060\n"
                + "---BERKOTAK---\nUnclosed\n---DIAMONDS---\nOutside";
        assertTrue(HafazanIdentity.studyBoxes(NoteBoxes.parse(source)).isEmpty());
    }

    @Test public void duplicateLegacyBoxesHaveDifferentIds() {
        String block = legacy("Sama");
        java.util.List<HafazanIdentity.StudyBox> entries = HafazanIdentity.studyBoxes(NoteBoxes.parse(block + block));
        assertEquals(2, entries.size());
        assertNotEquals(entries.get(0).id, entries.get(1).id);
    }
}
