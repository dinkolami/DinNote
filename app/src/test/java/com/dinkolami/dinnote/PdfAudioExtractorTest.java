package com.dinkolami.dinnote;

import android.content.Context;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.pdmodel.PDPage;
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream;
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import java.io.File;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class PdfAudioExtractorTest {
    @Test public void readsRequestedPageOfflineAndDetectsBlankPage() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        PDFBoxResourceLoader.init(context);
        File file = File.createTempFile("dinnote-audio", ".pdf", context.getCacheDir());
        try {
            try (PDDocument document = new PDDocument()) {
                for (String text : new String[]{"Halaman pertama", "Halaman kedua", null}) {
                    PDPage page = new PDPage();
                    document.addPage(page);
                    if (text == null) continue;
                    try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                        stream.beginText();
                        stream.setFont(PDType1Font.HELVETICA, 12);
                        stream.newLineAtOffset(40, 700);
                        stream.showText(text);
                        stream.endText();
                    }
                }
                document.save(file);
            }
            String second = PdfAudioExtractor.read(context, file, 1);
            assertTrue(second.contains("Halaman kedua"));
            assertFalse(second.contains("Halaman pertama"));
            assertFalse(PdfAudioText.hasLetters(PdfAudioExtractor.read(context, file, 2)));
        } finally {
            file.delete();
        }
    }
}
