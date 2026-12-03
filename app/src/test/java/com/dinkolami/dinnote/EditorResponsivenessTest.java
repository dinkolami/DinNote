package com.dinkolami.dinnote;

import android.os.Looper;
import android.text.Editable;
import android.text.SpannableString;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.time.Duration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class EditorResponsivenessTest {
    private static final String KEY = "n_editor_typing";
    private static final String NOTE = "\u2063Muqaddimah\n"
            + "Ini kandungan Arab العربية dan Melayu yang panjang. ".repeat(180) + "\n";

    @Test
    public void groupsTypingIntoOneSaveAndOneFormatRefresh() {
        CountingActivity activity = openEditor(NOTE);
        for (int i = 0; i < 8; i++) type(activity, "a");
        assertEquals(0, activity.encodes);
        assertEquals(0, activity.reformats);
        assertEquals(NOTE, activity.prefs.getString(KEY, ""));

        waitForEditor(250);

        assertEquals(1, activity.encodes);
        assertEquals(1, activity.reformats);
        assertEquals(NOTE + "aaaaaaaa", activity.prefs.getString(KEY, ""));
    }

    @Test
    public void autosavesDuringContinuousTypingAndFlushesOnBackground() {
        CountingActivity activity = openEditor(NOTE);
        for (int i = 0; i < 7; i++) {
            type(activity, "a");
            waitForEditor(100);
        }
        assertEquals(NOTE + "aaaaaaa", activity.prefs.getString(KEY, ""));
        type(activity, "ب");
        activity.onPause();
        assertEquals(NOTE + "aaaaaaaب", activity.prefs.getString(KEY, ""));
    }

    @Test
    public void savesLateKeyboardInputBeforeReturningToReader() {
        CountingActivity activity = openEditor(NOTE);
        type(activity, "a");
        activity.finishEditingSafely();
        waitForEditor(35);
        type(activity, "ب");
        waitForEditor(175);

        assertNull(activity.editor);
        assertEquals(KEY, activity.finishedKey);
        assertEquals(NOTE + "aب", activity.prefs.getString(KEY, ""));
    }

    @Test
    public void cursorMovementSavesPositionWithoutEncodingTheNote() {
        CountingActivity activity = openEditor(NOTE);
        for (int i = 1; i <= 12; i++) activity.editor.setSelection(i);
        assertEquals(0, activity.prefs.getInt("edit_cursor_" + KEY, -1));
        assertEquals(0, activity.encodes);
        waitForEditor(300);
        assertEquals(12, activity.prefs.getInt("edit_cursor_" + KEY, -1));
        assertEquals(0, activity.encodes);
    }

    @Test
    public void keepsTypedBoxMarkersAndUndo() {
        String opening = NoteBoxes.Kind.FIRMAN.opening(true);
        String body = opening + "\nPetikan\n" + NoteBoxes.END;
        CountingActivity activity = openEditor(body);
        activity.editor.getText().insert(opening.length(), "teks");
        assertTrue(activity.editor.getText().toString().startsWith(opening + "\nteks\n"));
        waitForEditor(250);
        assertTrue(activity.prefs.getString(KEY, "").startsWith(opening + "\nteks\n"));

        TextView undo = findText(activity.root, "↶");
        assertNotNull(undo);
        undo.performClick();
        assertEquals(body, activity.prefs.getString(KEY, ""));
    }

    @Test
    public void copiesFullAndPartialHeadingDisplayRanges() {
        String prose = "Ayat العربية dan Melayu. ".repeat(100);
        String heading = "\u2063Bab awal\r\n";
        MainActivity.LectureHeadingDisplay display =
                new MainActivity.LectureHeadingDisplay(new SpannableString(heading + prose + "\n\u2063Penutup"));
        String expected = "#BAB AWAL\r\n" + prose + "\n#PENUTUP";
        assertEquals(expected, display.toString());
        char[] range = new char[expected.length()];
        display.getChars(2, expected.length() - 1, range, 1);
        assertEquals(expected.substring(2, expected.length() - 1), new String(range, 1, expected.length() - 3));
    }

    private static CountingActivity openEditor(String note) {
        CountingActivity activity = Robolectric.buildActivity(CountingActivity.class).setup().get();
        activity.prefs.edit().putString(KEY, note).putString("title_" + KEY, "Ujian editor").apply();
        activity.editContentSafely(KEY, -1);
        waitForEditor(800);
        activity.encodes = 0;
        activity.reformats = 0;
        return activity;
    }

    private static void type(CountingActivity activity, String text) {
        EditText editor = activity.editor;
        editor.getText().append(text);
        editor.setSelection(editor.length());
    }

    private static void waitForEditor(long millis) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(millis));
    }

    private static TextView findText(View view, String text) {
        if (view instanceof TextView label && label.getText().toString().equals(text)) return label;
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView match = findText(group.getChildAt(i), text);
                if (match != null) return match;
            }
        }
        return null;
    }

    public static class CountingActivity extends MainActivity {
        int encodes;
        int reformats;
        String finishedKey;

        @Override void openHomeSafely() {}

        @Override String encodedEditorText() {
            encodes++;
            return super.encodedEditorText();
        }

        @Override void refreshEditorBoxes(Editable value) {
            reformats++;
            super.refreshEditorBoxes(value);
        }

        @Override void readContentSafely(String key) { finishedKey = key; }
    }
}
