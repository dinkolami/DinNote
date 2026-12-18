package com.dinkolami.dinnote;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.Locale;

/** Search model for local AI side notes. No network or posting mutations. */
final class AiAnswerIndex {
    private AiAnswerIndex() {}
    static final int ALL=0, NOTES=1, BOOKS=2;

    static String normalize(String value) {
        String s=Normalizer.normalize(value==null?"":value,Normalizer.Form.NFD).toLowerCase(Locale.ROOT);
        StringBuilder out=new StringBuilder(s.length());
        boolean space=true;
        for(int i=0;i<s.length();) {
            int cp=s.codePointAt(i); i+=Character.charCount(cp);
            int kind=Character.getType(cp);
            if(kind==Character.NON_SPACING_MARK||kind==Character.COMBINING_SPACING_MARK||
                    kind==Character.ENCLOSING_MARK||kind==Character.FORMAT||cp==0x0640) continue;
            if(cp==0x0649) cp=0x064a;
            if(cp==0x0671) cp=0x0627;
            if(Character.isLetterOrDigit(cp)) {
                out.appendCodePoint(cp); space=false;
            } else if(!space) {
                out.append(' '); space=true;
            }
        }
        return out.toString().trim();
    }

    static String[] terms(String query) {
        String q=normalize(query);return q.isEmpty()?new String[0]:q.split(" ");
    }

    static final class Entry {
        final String source,id,title,sourceTitle,excerpt,search;
        final long updated;
        Entry(String source,String id,String title,String sourceTitle,String excerpt,String answer,long updated) {
            this.source=source;this.id=id;this.title=title;this.sourceTitle=sourceTitle;this.excerpt=excerpt;this.updated=updated;
            this.search=normalize(title+" "+sourceTitle+" "+excerpt+" "+answer);
        }
        boolean book() {return source.startsWith("m_");}
        boolean matches(String[] terms,int filter) {
            if(filter==NOTES&&book()||filter==BOOKS&&!book())return false;
            for(String term:terms)if(!search.contains(term))return false;
            return true;
        }
    }

    static final Comparator<Entry> NEWEST_FIRST=(a,b)->{
        int date=Long.compare(b.updated,a.updated);
        if(date!=0)return date;
        int title=a.sourceTitle.compareToIgnoreCase(b.sourceTitle);
        if(title!=0)return title;
        int key=a.source.compareTo(b.source);
        return key!=0?key:a.id.compareTo(b.id);
    };
}
