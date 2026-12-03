package com.dinkolami.dinnote;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.AtomicFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

final class MalayQuranTranslation {
    static final String PUBLISHER = "QuranEnc.com";
    static final String TRANSLATOR = "Abdullah Basumayyah";
    static final String VERSION = "1.0.0";
    static final String SOURCE = "https://quranenc.com/en/browse/malay_basumayyah/";

    private MalayQuranTranslation() {}

    static String verse(Context context, TafsirIndex.Verse verse) throws IOException {
        File file = new File(context.getCacheDir(), "malay_basumayyah_" + VERSION + ".sqlite");
        if (!file.isFile()) install(context, file);
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getPath(), null, SQLiteDatabase.OPEN_READONLY);
             Cursor cursor = db.rawQuery("SELECT translation FROM translations WHERE sura = ? AND aya = ?",
                     new String[]{Integer.toString(verse.surah()), Integer.toString(verse.number())})) {
            if (!cursor.moveToFirst()) throw new IOException("Terjemahan " + verse.reference() + " tiada");
            return cursor.getString(0);
        }
    }

    private static void install(Context context, File file) throws IOException {
        AtomicFile copy = new AtomicFile(file);
        try (InputStream original = context.getAssets().open("quran/malay_basumayyah.sqlite")) {
            FileOutputStream target = copy.startWrite();
            try {
                byte[] buffer = new byte[8192];
                for (int count; (count = original.read(buffer)) != -1;) target.write(buffer, 0, count);
                copy.finishWrite(target);
            } catch (IOException | RuntimeException failure) {
                copy.failWrite(target);
                throw failure;
            }
        }
    }
}
