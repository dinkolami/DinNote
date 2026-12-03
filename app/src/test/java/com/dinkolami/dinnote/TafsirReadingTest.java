package com.dinkolami.dinnote;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Looper;
import android.text.SpannableStringBuilder;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class TafsirReadingTest {
    private static final String BOOK = "m_tafsir_test";
    private static final TafsirIndex.Verse VERSE = new TafsirIndex.Verse(23, 57);
    private static final String COMMENTARY = "Huraian yang telah disimpan.";

    @Test
    public void displaysOfflineVerseTranslationAndCommentary() throws Exception {
        MainActivity activity = activity();
        String key = activity.tafsirStorageKey(BOOK, VERSE);
        activity.prefs.edit().putString(key, COMMENTARY).apply();

        String ayah = activity.loadTafsirQuran().getJSONObject(22).getJSONArray("verses")
                .getJSONObject(56).getString("text");
        activity.showTafsirIndex(BOOK, 23);
        TextView indexEntry = findText(activity.root, ayah);
        assertNotNull(indexEntry);
        indexEntry.performClick();
        TextView arabic = findText(activity.root, ayah);
        assertNotNull(arabic);
        assertEquals(Gravity.RIGHT, arabic.getGravity() & Gravity.HORIZONTAL_GRAVITY_MASK);
        assertNotNull(findText(activity.root, "Ayat 23:57"));
        String malay = MalayQuranTranslation.verse(activity, VERSE);
        assertFalse(malay.isBlank());
        assertNotNull(findText(activity.root, malay));
        assertNotNull(findText(activity.root, "Tafsir · Tafsir Ujian"));
        assertNotNull(findText(activity.root, COMMENTARY));
        assertNotNull(findText(activity.root, "Abdullah Basumayyah · QuranEnc.com · v1.0.0"));
    }

    @Test
    public void savesRangeAndOpensSameCommentaryFromNextVerse() {
        MainActivity activity = activity();
        String key = activity.tafsirStorageKey(BOOK, VERSE);
        activity.prefs.edit().putString(key, COMMENTARY).apply();
        activity.showTafsirReading(BOOK, VERSE);

        findText(activity.root, "Julat ayat").performClick();
        shadowOf(Looper.getMainLooper()).idle();
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        EditText ending = (EditText) findText(dialog.getWindow().getDecorView(), "57");
        assertNotNull(ending);
        ending.setText("61");
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        shadowOf(Looper.getMainLooper()).idle();

        assertEquals(61, activity.prefs.getInt("tafsir_end_" + key, 0));
        assertNotNull(findText(activity.root, "Huraian ayat 23:57–61"));
        findText(activity.root, "›").performClick();
        assertNotNull(findText(activity.root, "Ayat 23:58"));
        assertNotNull(findText(activity.root, "Huraian ayat 23:57–61"));
        assertNotNull(findText(activity.root, COMMENTARY));
    }

    @Test
    public void verseNavigationTraversesSurahBoundaries() {
        assertEquals(new TafsirIndex.Verse(2, 1), new TafsirIndex.Verse(1, 7).next());
        assertEquals(new TafsirIndex.Verse(1, 7), new TafsirIndex.Verse(2, 1).previous());
        assertNull(new TafsirIndex.Verse(1, 1).previous());
        assertNull(new TafsirIndex.Verse(114, 6).next());
    }

    @Test
    public void pastedQuranWordKeepsOneSizeSpanAcrossJoiningCharacters() {
        MainActivity activity = activity();
        String copied = "بِـَٔايَٰتِ";
        SpannableStringBuilder text = new SpannableStringBuilder(activity.smartPasteText(copied));
        activity.enlargeSacredArabic(text, 0, text.length());
        MainActivity.SacredArabicSizeSpan[] spans = text.getSpans(0, text.length(), MainActivity.SacredArabicSizeSpan.class);
        assertEquals(1, spans.length);
        assertEquals(0, text.getSpanStart(spans[0]));
        assertEquals(copied.length(), text.getSpanEnd(spans[0]));
        assertEquals(copied, text.toString());
    }

    private static MainActivity activity() {
        MainActivity activity = Robolectric.buildActivity(MainActivity.class).get();
        activity.prefs = activity.getSharedPreferences("notes", Context.MODE_PRIVATE);
        activity.prefs.edit().putString("book_template_" + BOOK, "tafsir-v1")
                .putString("title_" + BOOK, "Tafsir Ujian").apply();
        return activity;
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
}
