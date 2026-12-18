package com.dinkolami.dinnote;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.UUID;

/** Identifies an unchanged box without modifying or inserting markers in the source. */
final class HafazanIdentity {
    private HafazanIdentity() {}

    static String[] boxIds(NoteBoxes.Document doc) {
        String[] ids = new String[doc.boxes.size()];
        HashMap<String, Integer> occurrences = new HashMap<>();
        for (NoteBoxes.Box box : doc.boxes) {
            String block = doc.text.substring(box.start, box.end).trim();
            String signature = UUID.nameUUIDFromBytes(block.getBytes(StandardCharsets.UTF_8)).toString();
            int occurrence = occurrences.getOrDefault(signature, 0);
            occurrences.put(signature, occurrence + 1);
            ids[box.index] = signature + "_" + occurrence;
        }
        return ids;
    }
}
