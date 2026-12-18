package com.dinkolami.dinnote;
import org.junit.Test;
import static org.junit.Assert.*;
public class AiSuitePromptTest {
 @Test public void lectureDurationAndOriginalMaterial(){
  String p=AiSuitePrompt.build(AiSuitePrompt.LECTURE,"Sabar","نص عربي","",3,0);
  assertTrue(p.contains("60 minit"));assertTrue(p.endsWith("نص عربي"));
 }
 @Test public void comparisonIncludesTwoSources(){
  String p=AiSuitePrompt.build(AiSuitePrompt.COMPARE,"Wuduk","Fathul Mu‘in","I‘anatut Talibin",0,0);
  assertTrue(p.contains("KITAB / PANDANGAN A:\nFathul Mu‘in"));assertTrue(p.endsWith("I‘anatut Talibin"));
  assertNotNull(AiSuitePrompt.validate(AiSuitePrompt.COMPARE,"Wuduk","A","",0,0));
 }
 @Test public void allModesAndLimits(){
  for(int mode=0;mode<AiSuitePrompt.LABELS.length;mode++){
   String p=AiSuitePrompt.build(mode,"Soalan","نص عربي","Kitab B",AiSuitePrompt.defaultOption(mode),1);
   assertTrue(AiSuitePrompt.isOutgoing(p));assertTrue(p.contains("Jangan mereka-reka"));assertNotNull(AiAnswerLink.answerError(p));
  }
  assertNotNull(AiSuitePrompt.validate(AiSuitePrompt.FOLLOWUP,"","Jawapan","",0,0));
  assertNotNull(AiSuitePrompt.validate(AiSuitePrompt.TAHQIQ,"","","",0,0));
  assertNotNull(AiSuitePrompt.validate(AiSuitePrompt.MURAJAAH,"","","",0,0));
  assertNotNull(AiSuitePrompt.validate(AiSuitePrompt.LECTURE,"Tajuk",new String(new char[30001]),"",0,0));
 }
 @Test public void murajaahAndShare(){
  String p=AiSuitePrompt.build(AiSuitePrompt.MURAJAAH,"","Bahan","",2,2);
  assertTrue(p.contains("15 soalan"));assertTrue(p.contains("Hafazan dengan petunjuk"));
  assertTrue(AiSuitePrompt.linkOnly("https://chatgpt.com/share/123"));
  assertFalse(AiSuitePrompt.linkOnly("Jawapan: https://chatgpt.com/share/123"));
  assertNull(AiAnswerLink.answerError("## Jawapan\nTeks sebenar"));
 }
}
