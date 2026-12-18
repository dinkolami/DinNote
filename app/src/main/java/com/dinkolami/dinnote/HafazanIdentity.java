package com.dinkolami.dinnote;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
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

    // Legacy boxes use a single open/close section, as in the finished reader.
    // Ignore marker-like lines in fenced diagrams.
    private static final Pattern LEGACY = Pattern.compile("(?m)^(?:(?s:\\x60\\x60\\x60mermaid[ \\t]*\\r?\\n.*?^\\x60\\x60\\x60[ \\t]*(?:\\r?\\n|$))|---(BERKOTAK|KOSONG|MATAN|SYARAHAN|DALIL|TERJEMAHAN|KHULASAH|DOA|IKTIBAR|SYAFII|HANAFI|MALIKI|HANBALI|MUQARAN|TAMAT)---[ \\t]*(?=\\r?$))");

    static final class StudyBox {
        final int start, end, bodyStart, editIndex;
        final String id;
        final NoteBoxes.Box modern;

        StudyBox(int start, int end, int bodyStart, int editIndex, String id, NoteBoxes.Box modern) {
            this.start = start;
            this.end = end;
            this.bodyStart = bodyStart;
            this.editIndex = editIndex;
            this.id = id;
            this.modern = modern;
        }
    }

    static ArrayList<StudyBox> studyBoxes(NoteBoxes.Document doc) {
        ArrayList<StudyBox> result = new ArrayList<>();
        String[] ids = boxIds(doc);
        for (NoteBoxes.Box box : doc.boxes) {
            result.add(new StudyBox(box.start, box.end, box.bodyStart, box.index, ids[box.index], box));
        }
        result.addAll(legacyBoxes(doc.text));
        result.sort(Comparator.comparingInt(box -> box.start));
        return result;
    }

    static ArrayList<StudyBox> legacyBoxes(String text) {
        ArrayList<StudyBox> result = new ArrayList<>();
        if (!text.contains("---TAMAT---")) return result;
        Matcher markers = LEGACY.matcher(text);
        HashMap<String, Integer> occurrences = new HashMap<>();
        int start = -1, bodyStart = -1;
        while (markers.find()) {
            String marker = markers.group(1);
            if (marker == null) continue;
            if (!marker.equals("TAMAT")) {
                start = markers.start();
                bodyStart = NoteBoxes.afterLine(text, markers.end());
                continue;
            }
            if (start >= 0 && markers.start() >= bodyStart) {
                int end = NoteBoxes.afterLine(text, markers.end());
                String signature = UUID.nameUUIDFromBytes(text.substring(start, end).trim().getBytes(StandardCharsets.UTF_8)).toString();
                int occurrence = occurrences.getOrDefault(signature, 0);
                occurrences.put(signature, occurrence + 1);
                // -1 means normal editor entry; other negative indices address legacy boxes.
                result.add(new StudyBox(start, end, bodyStart, -2 - result.size(), "legacy_" + signature + "_" + occurrence, null));
            }
            start = -1;
        }
        return result;
    }
}
