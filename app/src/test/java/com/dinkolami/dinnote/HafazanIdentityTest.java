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
}
