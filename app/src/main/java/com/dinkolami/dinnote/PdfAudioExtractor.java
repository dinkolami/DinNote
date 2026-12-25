package com.dinkolami.dinnote;

import android.content.Context;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.io.MemoryUsageSetting;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;
import java.io.File;
import java.io.IOException;

/** Offline text-layer fallback for PDF pages, not image recognition. */
final class PdfAudioExtractor {
    static String read(Context context, File file, int pageIndex) throws IOException {
        PDFBoxResourceLoader.init(context.getApplicationContext());
        MemoryUsageSetting memory = MemoryUsageSetting.setupMixed(16L * 1024 * 1024);
        memory.setTempDir(context.getCacheDir());
        try (PDDocument document = PDDocument.load(file, memory)) {
            if (pageIndex < 0 || pageIndex >= document.getNumberOfPages())
                throw new IOException("PDF page out of range");
            String sorted = extract(document, pageIndex, true);
            if (PdfAudioText.hasLetters(sorted) && !PdfAudioText.fragmentedArabic(sorted))
                return sorted;
            // Some PDFs store words in logical stream order rather than visual order.
            String streamOrder;
            try { streamOrder = extract(document, pageIndex, false); }
            catch (IOException failure) { if (PdfAudioText.hasLetters(sorted)) return sorted; throw failure; }
            if (PdfAudioText.hasLetters(streamOrder) && !PdfAudioText.fragmentedArabic(streamOrder)
                    && (!PdfAudioText.fragmentedArabic(sorted) || PdfAudioText.hasArabic(streamOrder)))
                return streamOrder;
            return PdfAudioText.hasLetters(sorted) ? sorted : streamOrder;
        }
    }

    private static String extract(PDDocument document, int index, boolean sort) throws IOException {
        PDFTextStripper stripper = new PDFTextStripper();
        stripper.setStartPage(index + 1);
        stripper.setEndPage(index + 1);
        stripper.setSortByPosition(sort);
        return stripper.getText(document);
    }
}
