package com.dinkolami.dinnote;

import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class AiHybridPromptTest {
    @Test public void normalizesArabicAndSkipsCommonWords(){
        String[] terms=AiHybridPrompt.autoTerms("قَالَ رَسُولُ اللَّهِ: الْوُضُوءُ طَهَارَةٌ","");
        assertTrue(Arrays.asList(terms).contains("الوضوء"));
        assertFalse(Arrays.asList(terms).contains("الله"));
        assertEquals(1,AiHybridPrompt.manualTerms("صلاة صلاة").length);
    }
    @Test public void scopesIncludeOnlyPermittedReferences(){
        AiHybridPrompt.Reference reference=new AiHybridPrompt.Reference("فتح المعين · Hlm. 40","الوضوء طهارة",new String[]{"الوضوء"});
        List<AiHybridPrompt.Reference> refs=Collections.singletonList(reference);
        String hybrid=AiHybridPrompt.build(0,"عبارة","",AiHybridPrompt.HYBRID,refs);
        assertTrue(hybrid.contains("Hibrid")&&hybrid.contains("Hlm. 40"));
        String local=AiHybridPrompt.build(0,"عبارة","",AiHybridPrompt.LOCAL,refs);
        assertTrue(local.contains("Jangan buat carian web")&&local.contains("Hlm. 40"));
        String online=AiHybridPrompt.build(0,"عبارة","",AiHybridPrompt.ONLINE,refs);
        assertFalse(online.contains("Hlm. 40"));
        assertFalse(online.contains("RUJUKAN KITAB TEMPATAN"));
        assertTrue(AiHybridPrompt.build(0,"عبارة","",AiHybridPrompt.HYBRID,Collections.emptyList()).contains("Tiada rujukan tempatan"));
    }
    @Test public void boundedExcerptKeepsMatchingArabic(){
        StringBuilder b=new StringBuilder();
        for(int i=0;i<800;i++)b.append("awal ");
        b.append(" الوضوء طهارة ");
        for(int i=0;i<800;i++)b.append("akhir ");
        String snippet=AiHybridPrompt.snippet(b.toString(),new String[]{"الوضوء"});
        assertTrue(snippet.contains("الوضوء")&&snippet.contains("[...]"));
        assertTrue(snippet.length()<1500);
    }
    @Test public void capsReferencesAtThree(){
        List<AiHybridPrompt.Reference> refs=new ArrayList<>();
        for(int i=1;i<=6;i++)refs.add(new AiHybridPrompt.Reference("UniqueRef"+i,"نص",new String[]{"نص"}));
        String prompt=AiHybridPrompt.build(0,"عبارة","",AiHybridPrompt.HYBRID,refs);
        assertTrue(prompt.contains("UniqueRef3"));
        assertFalse(prompt.contains("UniqueRef4"));
    }
}
