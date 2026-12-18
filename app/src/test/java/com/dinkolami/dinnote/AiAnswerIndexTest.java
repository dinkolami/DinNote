package com.dinkolami.dinnote;

import org.junit.Test;
import static org.junit.Assert.*;

public class AiAnswerIndexTest {
    private AiAnswerIndex.Entry note() {
        return new AiAnswerIndex.Entry("n_1","a","Syarah · AI","Kuliah Rejab","إِنَّ لِلْقُلُوبِ شَهْوَةً","Kelemahan hati dan istiqamah.",100);
    }
    @Test public void matchesAcrossFieldsAndArabicWithoutVowels() {
        AiAnswerIndex.Entry entry=note();
        assertTrue(entry.matches(AiAnswerIndex.terms("للقلوب ISTIQAMAH Rejab"),AiAnswerIndex.ALL));
        assertTrue(entry.matches(AiAnswerIndex.terms("إِنَّ"),AiAnswerIndex.ALL));
        assertTrue(entry.matches(AiAnswerIndex.terms("kelemahan hati"),AiAnswerIndex.ALL));
        assertFalse(entry.matches(AiAnswerIndex.terms("Ramadan"),AiAnswerIndex.ALL));
    }
    @Test public void filtersNoteAndBookIndependently() {
        AiAnswerIndex.Entry n=note(),b=new AiAnswerIndex.Entry("m_1","b","Terjemahan","Kitab","علم","Ilmu",200);
        assertTrue(n.matches(AiAnswerIndex.terms(""),AiAnswerIndex.NOTES));
        assertFalse(n.matches(AiAnswerIndex.terms(""),AiAnswerIndex.BOOKS));
        assertTrue(b.matches(AiAnswerIndex.terms(""),AiAnswerIndex.BOOKS));
        assertFalse(b.matches(AiAnswerIndex.terms(""),AiAnswerIndex.NOTES));
    }
    @Test public void newestEntriesFirst() {
        AiAnswerIndex.Entry n=note(),b=new AiAnswerIndex.Entry("m_1","b","Terjemahan","Kitab","علم","Ilmu",200);
        assertTrue(AiAnswerIndex.NEWEST_FIRST.compare(b,n)<0);
        assertTrue(AiAnswerIndex.NEWEST_FIRST.compare(n,b)>0);
        assertEquals(0,AiAnswerIndex.NEWEST_FIRST.compare(n,n));
    }
}
