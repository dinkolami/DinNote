package com.dinkolami.dinnote;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.Spanned;
import android.text.style.LineHeightSpan;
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
import org.robolectric.annotation.GraphicsMode;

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
        assertSourceStyle("Sumber: " + ATTRIBUTION, "\n\n", "");
    }

    @Test
    public void finishedLectureStylesSourceWithCopiedDirectionalMarks() {
        assertSourceStyle("\u200e\u00a0<b>Sumber</b>\u200f: " + ATTRIBUTION,
                "\n\n", "\n\n\u200b");
    }

    @Test
    public void finishedLectureUsesCompactGapAfterBlankLines() {
        assertSourceStyle("Penutur: " + ATTRIBUTION, "\n\n\n", "");
    }

    @Test
    public void finishedLectureUsesCompactGapWithoutBlankLines() {
        assertSourceStyle("Rujukan: " + ATTRIBUTION, "\n", "");
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void finishedLectureKeepsGlyphDescendersOnLastLines() {
        LinearLayout body = renderFinishedLecture("Penutur: " + ATTRIBUTION + " Seorang ulama agung.", "\n\n", "");
        TextView translation = findText(body, "Maksud:");
        TextView source = findText(body, ATTRIBUTION);
        assertNotNull(translation);
        assertNotNull(source);
        MainActivity activity = (MainActivity) body.getContext();
        for (int widthDp : new int[]{320, 680}) {
            int width = activity.dp(widthDp);
            body.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            body.layout(0, 0, width, body.getMeasuredHeight());
            assertLastLineFitsDescenders(translation);
            assertLastLineFitsDescenders(source);
        }
    }

    private static void assertLastLineFitsDescenders(TextView view) {
        Layout layout = view.getLayout();
        assertNotNull(layout);
        Rect glyph = new Rect();
        view.getPaint().getTextBounds("g", 0, 1, glyph);
        assertTrue(glyph.bottom > 0);
        int lastLine = layout.getLineCount() - 1;
        assertTrue("Last line should fit the glyph g", layout.getLineDescent(lastLine) >= glyph.bottom);

        // Selectable TextViews can add platform-specific leading. Check the text's line-height
        // spans also leave enough descent when the renderer lays out this final line tightly.
        Spanned text = (Spanned) view.getText();
        int start = layout.getLineStart(lastLine);
        int end = layout.getLineEnd(lastLine);
        assertTrue(text.subSequence(start, end).toString().contains("g"));
        Paint.FontMetricsInt metrics = view.getPaint().getFontMetricsInt();
        int naturalDescent = metrics.descent;
        for (LineHeightSpan span : text.getSpans(start, end, LineHeightSpan.class)) {
            span.chooseHeight(text, start, end, 0, 0, metrics);
        }
        assertTrue("Last line should keep the font descent", metrics.descent >= naturalDescent);
    }

    private static LinearLayout renderFinishedLecture(String attribution, String separator, String trailingText) {
        MainActivity activity = Robolectric.buildActivity(MainActivity.class).get();
        activity.prefs = activity.getSharedPreferences("notes", Context.MODE_PRIVATE);
        activity.prefs.edit().putInt("lecture_view_" + KEY, 2).putInt("reader_font_level", 2).apply();
        String note = "\u2063Muqaddimah\n\n" + NoteBoxes.Kind.SAHABAT.opening(true)
                + "\nمَنْ أَرَادَ وَلِيًّا فَاللَّهُ يَكْفِيهِ\n" + TRANSLATION + separator
                + attribution + trailingText + "\n" + NoteBoxes.END + "\n";
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);

        String savedNote = activity.encodeLectureEditable(activity.formattedReadingText(note));
        activity.renderLectureTemplate(body, savedNote, 16, KEY);
        return body;
    }

    private static void assertSourceStyle(String attribution, String separator, String trailingText) {
        LinearLayout body = renderFinishedLecture(attribution, separator, trailingText);
        MainActivity activity = (MainActivity) body.getContext();
        TextView translation = findText(body, "Maksud:");
        TextView source = findText(body, ATTRIBUTION);
        assertNotNull(translation);
        assertNotNull(source);
        assertEquals(TRANSLATION, translation.getText().toString());
        assertTrue(source.getTextSize() < translation.getTextSize());
        assertTrue((source.getTypeface().getStyle() & Typeface.ITALIC) != 0);
        assertEquals(Gravity.RIGHT, source.getGravity() & Gravity.HORIZONTAL_GRAVITY_MASK);
        assertEquals(View.TEXT_ALIGNMENT_VIEW_END, source.getTextAlignment());
        assertEquals(activity.dp(5), source.getPaddingTop());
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
