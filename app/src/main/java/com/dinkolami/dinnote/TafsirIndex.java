package com.dinkolami.dinnote;

/** Shared, immutable Kufan-numbered Quran index. No user content or preferences. */
public final class TafsirIndex {
    private TafsirIndex() {}
    private static final String[] NAMES = {"الفاتحة", "البقرة", "آل عمران", "النساء", "المائدة", "الأنعام", "الأعراف", "الأنفال", "التوبة", "يونس", "هود", "يوسف", "الرعد", "إبراهيم", "الحجر", "النحل", "الإسراء", "الكهف", "مريم", "طه", "الأنبياء", "الحج", "المؤمنون", "النور", "الفرقان", "الشعراء", "النمل", "القصص", "العنكبوت", "الروم", "لقمان", "السجدة", "الأحزاب", "سبأ", "فاطر", "يس", "الصافات", "ص", "الزمر", "غافر", "فصلت", "الشورى", "الزخرف", "الدخان", "الجاثية", "الأحقاف", "محمد", "الفتح", "الحجرات", "ق", "الذاريات", "الطور", "النجم", "القمر", "الرحمن", "الواقعة", "الحديد", "المجادلة", "الحشر", "الممتحنة", "الصف", "الجمعة", "المنافقون", "التغابن", "الطلاق", "التحريم", "الملك", "القلم", "الحاقة", "المعارج", "نوح", "الجن", "المزمل", "المدثر", "القيامة", "الإنسان", "المرسلات", "النبأ", "النازعات", "عبس", "التكوير", "الانفطار", "المطففين", "الانشقاق", "البروج", "الطارق", "الأعلى", "الغاشية", "الفجر", "البلد", "الشمس", "الليل", "الضحى", "الشرح", "التين", "العلق", "القدر", "البينة", "الزلزلة", "العاديات", "القارعة", "التكاثر", "العصر", "الهمزة", "الفيل", "قريش", "الماعون", "الكوثر", "الكافرون", "النصر", "المسد", "الإخلاص", "الفلق", "الناس"};
    private static final int[] COUNTS = {7, 286, 200, 176, 120, 165, 206, 75, 129, 109, 123, 111, 43, 52, 99, 128, 111, 110, 98, 135, 112, 78, 118, 64, 77, 227, 93, 88, 69, 60, 34, 30, 73, 54, 45, 83, 182, 88, 75, 85, 54, 53, 89, 59, 37, 35, 38, 29, 18, 45, 60, 49, 62, 55, 78, 96, 29, 22, 24, 13, 14, 11, 11, 18, 12, 12, 30, 52, 52, 44, 28, 28, 20, 56, 40, 31, 50, 40, 46, 42, 29, 19, 36, 25, 22, 17, 19, 26, 30, 20, 15, 21, 11, 8, 8, 19, 5, 8, 8, 11, 11, 8, 3, 9, 5, 4, 7, 3, 6, 3, 5, 4, 5, 6};
    public static final int SURAH_COUNT = 114;
    public static final int VERSE_COUNT = 6236;
    static {
        int total = 0;
        for (int count : COUNTS) total += count;
        if (NAMES.length != SURAH_COUNT || COUNTS.length != SURAH_COUNT || total != VERSE_COUNT)
            throw new IllegalStateException("Invalid Quran index");
    }
    public static String name(int surah) {
        checkSurah(surah);
        return NAMES[surah - 1];
    }
    public static int verseCount(int surah) {
        checkSurah(surah);
        return COUNTS[surah - 1];
    }
    public static boolean valid(int surah, int verse) {
        return surah >= 1 && surah <= SURAH_COUNT && verse >= 1 && verse <= COUNTS[surah - 1];
    }
    public static String verseKey(int surah, int verse) {
        if (!valid(surah, verse)) throw new IllegalArgumentException("Invalid verse");
        return surah + ":" + verse;
    }

    record Verse(int surah, int number) {
        Verse {
            if (!valid(surah, number)) throw new IllegalArgumentException("Invalid verse");
        }

        String reference() {
            return verseKey(surah, number);
        }

        Verse previous() {
            if (number > 1) return new Verse(surah, number - 1);
            return surah > 1 ? new Verse(surah - 1, verseCount(surah - 1)) : null;
        }

        Verse next() {
            if (number < verseCount(surah)) return new Verse(surah, number + 1);
            return surah < SURAH_COUNT ? new Verse(surah + 1, 1) : null;
        }
    }

    private static void checkSurah(int surah) {
        if (surah < 1 || surah > SURAH_COUNT) throw new IllegalArgumentException("Invalid surah");
    }
}
