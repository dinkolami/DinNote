package com.dinkolami.dinnote;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class QuoteSourceRenderingTest {
    private static final String KEY = "n_quote_source";
    private static final String TRANSLATION = "Maksud: Sesiapa yang mahukan pelindung, maka Allah cukup baginya.";
    private static final String ATTRIBUTION = "Sering dinisbahkan kepada Ali bin Abi Talib r.a.";

    @Test
    public void finishedLectureStylesSourceEditedInPlace() {
        assertSourceStyle("Sumber: " + ATTRIBUTION, "\n\n", "", 1);
    }

    @Test
    public void finishedLectureStylesSourceWithCopiedDirectionalMarks() {
        assertSourceStyle("\u200e\u00a0<b>Sumber</b>\u200f: " + ATTRIBUTION,
                "\n\u200e\u00a0\n", "\n\n\u200b", 1);
    }

    @Test
    public void finishedLectureKeepsTwoBlankLinesBeforeSource() {
        assertSourceStyle("Penutur: " + ATTRIBUTION, "\n\n\n", "", 2);
    }

    @Test
    public void finishedLectureUsesCompactGapWithoutBlankLines() {
        assertSourceStyle("Rujukan: " + ATTRIBUTION, "\n", "", 0);
    }

    private static void assertSourceStyle(String attribution, String separator, String trailingText, int blankLines) {
        MainActivity activity = Robolectric.buildActivity(MainActivity.class).get();
        activity.prefs = activity.getSharedPreferences("notes", Context.MODE_PRIVATE);
        activity.prefs.edit().putInt("lecture_view_" + KEY, 2).putInt("reader_font_level", 2).apply();
        String note = "\u2063Muqaddimah\n\n" + NoteBoxes.Kind.SAHABAT.opening(true)
                + "\nمَنْ أَرَادَ وَلِيًّا فَاللَّهُ يَكْفِيهِ\n" + TRANSLATION + separator
                + attribution + trailingText + "\n" + NoteBoxes.END + "\n";
        LinearLayout body = new LinearLayout(activity);

        String savedNote = activity.encodeLectureEditable(activity.formattedReadingText(note));
        activity.renderLectureTemplate(body, savedNote, 16, KEY);

        TextView translation = findText(body, "Maksud:");
        TextView source = findText(body, ATTRIBUTION);
        assertNotNull(translation);
        assertNotNull(source);
        assertEquals(TRANSLATION, translation.getText().toString());
        assertTrue(source.getTextSize() < translation.getTextSize());
        assertTrue((source.getTypeface().getStyle() & Typeface.ITALIC) != 0);
        assertEquals(Gravity.RIGHT, source.getGravity() & Gravity.HORIZONTAL_GRAVITY_MASK);
        assertEquals(View.TEXT_ALIGNMENT_VIEW_END, source.getTextAlignment());
        assertEquals(Math.max(activity.dp(8), blankLines * translation.getLineHeight()), source.getPaddingTop());
    }

    private static TextView findText(View view, String text) {
        if (view instanceof TextView label && label.getText().toString().contains(text)) return label;
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView match = findText(group.getChildAt(i), text);
                if (match != null) return match;
            }
        }
        return null;
    }
}
