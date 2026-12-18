package com.dinkolami.dinnote;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class MurajaahBookmarkTest {
    private static String id(String name) {
        return MurajaahBookmark.postingId("n_test", name);
    }

    @Test public void savedQueueRetainsExactOrderAndProgress() {
        MurajaahBookmark original = MurajaahBookmark.start(Arrays.asList(id("C"), id("A"), id("B")));
        MurajaahBookmark saved = original.advance(true).advance(false);
        MurajaahBookmark restored = MurajaahBookmark.decode(saved.encode());
        assertNotNull(restored);
        assertEquals(original.ids, restored.ids);
        assertEquals(2, restored.next);
        assertEquals(1, restored.assessed);
        assertFalse(restored.complete());
    }

    @Test public void prunesOnlyUnavailablePendingEntries() {
        MurajaahBookmark saved = MurajaahBookmark.start(Arrays.asList(id("A"), id("B"), id("C"), id("D"))).advance(true);
        MurajaahBookmark restored = saved.retainPending(new HashSet<>(Arrays.asList(id("B"), id("D"))));
        assertEquals(Arrays.asList(id("A"), id("B"), id("D")), restored.ids);
        assertEquals(1, restored.next);
        assertEquals(1, restored.assessed);
    }

    @Test public void changedOrRemovedItemsCannotBeRatedAfterRestore() {
        MurajaahBookmark saved = MurajaahBookmark.start(Arrays.asList(id("A"), id("B"))).advance(false);
        MurajaahBookmark restored = saved.retainPending(Collections.singleton(id("changed B")));
        assertTrue(restored.complete());
        assertEquals(0, restored.assessed);
    }

    @Test public void stableMyNoteIdentitySurvivesReorderButNotTextEdit() {
        String first = MurajaahBookmark.myNoteId("group", 0, "style", "Arabic");
        assertEquals(first, MurajaahBookmark.myNoteId("group", 9, "style", "Arabic"));
        assertNotEquals(first, MurajaahBookmark.myNoteId("group", 0, "style", "Edited"));
        assertNotEquals(first, MurajaahBookmark.myNoteId("another group", 0, "style", "Arabic"));
        assertNotEquals(MurajaahBookmark.myNoteId("group", 0, "", "Same"), MurajaahBookmark.myNoteId("group", 1, "", "Same"));
    }

    @Test public void completedAndMalformedBookmarksCannotResume() {
        MurajaahBookmark completed = MurajaahBookmark.start(Collections.singletonList(id("A"))).advance(true);
        assertTrue(completed.complete());
        assertNull(MurajaahBookmark.decode(completed.encode()));
        assertNull(MurajaahBookmark.decode("v1\n1\n2\n" + id("A") + "\n" + id("B")));
        assertNull(MurajaahBookmark.decode("v1\n0\n0\nnot-an-id"));
        assertNull(MurajaahBookmark.decode(""));
    }
}
