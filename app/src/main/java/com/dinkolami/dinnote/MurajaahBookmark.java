package com.dinkolami.dinnote;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** The saved recall queue contains identities, not duplicate note text. */
final class MurajaahBookmark {
    final List<String> ids;
    final int next, assessed;

    private MurajaahBookmark(List<String> ids, int next, int assessed) {
        this.ids = ids;
        this.next = next;
        this.assessed = assessed;
    }

    static MurajaahBookmark start(List<String> ids) {
        return new MurajaahBookmark(Collections.unmodifiableList(new ArrayList<>(ids)), 0, 0);
    }

    boolean complete() { return next >= ids.size(); }

    MurajaahBookmark advance(boolean rated) {
        if (complete()) return this;
        return new MurajaahBookmark(ids, next + 1, assessed + (rated ? 1 : 0));
    }

    // Already processed items remain in the statistics; only unavailable future items are removed.
    MurajaahBookmark retainPending(Set<String> available) {
        ArrayList<String> kept = new ArrayList<>(ids.subList(0, next));
        for (int i = next; i < ids.size(); i++) {
            if (available.contains(ids.get(i))) kept.add(ids.get(i));
        }
        return new MurajaahBookmark(Collections.unmodifiableList(kept), next, assessed);
    }

    String encode() {
        return "v1\n" + next + "\n" + assessed + "\n" + String.join("\n", ids);
    }

    static MurajaahBookmark decode(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            String[] parts = value.split("\n", -1);
            if (parts.length < 4 || !"v1".equals(parts[0])) return null;
            int next = Integer.parseInt(parts[1]), assessed = Integer.parseInt(parts[2]);
            ArrayList<String> ids = new ArrayList<>();
            for (int i = 3; i < parts.length; i++) {
                // Normalize only valid, canonical UUIDs; reject malformed saved sessions.
                if (!UUID.fromString(parts[i]).toString().equals(parts[i])) return null;
                ids.add(parts[i]);
            }
            if (next < 0 || next >= ids.size() || assessed < 0 || assessed > next) return null;
            return new MurajaahBookmark(Collections.unmodifiableList(ids), next, assessed);
        } catch (IllegalArgumentException invalid) {
            return null;
        }
    }

    private static String identity(String key) {
        return UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8)).toString();
    }

    static String postingId(String key, String boxId) {
        return identity("posting\n" + key + "\n" + boxId);
    }

    static String myNoteId(String group, int position, String styleId, String body) {
        // Old items without a style ID use their original position plus a content fingerprint.
        // A stable ID survives reorder, but changed text always invalidates the bookmark item.
        return identity("mynote\n" + group + "\n" + (styleId.isEmpty() ? "position:" + position : "style:" + styleId)
                + "\n" + body);
    }
}
