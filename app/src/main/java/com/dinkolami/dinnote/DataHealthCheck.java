package com.dinkolami.dinnote;

import java.util.Map;
import java.util.TreeSet;
import org.json.JSONArray;
import org.json.JSONObject;

/** Read-only checks on a snapshot of the local preference store. */
final class DataHealthCheck {
 static String inspect(Map<String,?> data) {
  int notes=0, books=0, groups=0, issues=0;
  StringBuilder details=new StringBuilder();
  for(String key:new TreeSet<String>(data.keySet())){
   Object value=data.get(key);
   boolean post=key.startsWith("n_")||key.startsWith("m_");
   boolean collection=key.startsWith("smart_collection_")&&!key.startsWith("smart_collection_name_")&&!key.startsWith("smart_collection_pin_")&&!key.startsWith("smart_collection_created_")&&data.containsKey("smart_collection_name_"+key.substring("smart_collection_".length()));
   boolean matan=post&&"matan-v1".equals(data.get("book_template_"+key));
   if(post&&Boolean.TRUE.equals(data.get("deleted_"+key)))continue;
   if(post){if(key.startsWith("n_"))notes++;else books++;}
   if(collection)groups++;
   String title=String.valueOf(data.containsKey("title_"+key)?data.get("title_"+key):key);
   if(collection)title=String.valueOf(data.get("smart_collection_name_"+key.substring("smart_collection_".length())));
   if(post&&!(value instanceof String)){issues++;add(details,title,"Ralat: jenis kandungan tidak sah");continue;}
   if(post&&!matan&&((String)value).trim().isEmpty()){issues++;add(details,title,"Kandungan kosong (mungkin draf)");}
   if(post){
    Object category=data.get("cat_"+key);
    if(category!=null&&!(category instanceof String)){issues++;add(details,title,"Ralat: jenis Board tidak sah");}
    else if(category instanceof String&&!knownBoard(data,key,(String)category)){issues++;add(details,title,"Board tidak tersenarai: "+category);}
    if(!matan){issues+=checkBoxes((String)value,title,details);issues+=checkTables((String)value,title,details);}
   }
   if(matan||collection){
    try{
     JSONArray array=new JSONArray((String)value);
     if(matan&&array.length()==0){issues++;add(details,title,"Tiada halaman matan");}
     for(int i=0;i<array.length();i++){
      JSONObject item=array.optJSONObject(i);
      if(item==null){issues++;add(details,title,"Rekod "+(i+1)+" bukan objek JSON");continue;}
      if(matan){issues+=checkMatan(item,title+" · Halaman "+(i+1),details);}
      if(collection){
       String source=item.optString("source","");
       if((source.startsWith("n_")||source.startsWith("m_"))&&(!data.containsKey(source)||Boolean.TRUE.equals(data.get("deleted_"+source)))){issues++;add(details,title,"Petikan "+(i+1)+": amaran pautan sumber tidak tersedia (petikan dikekalkan)");}
      }
     }
    }catch(Exception e){issues++;add(details,title,"Ralat: struktur JSON tidak sah");}
   }
  }
  return "Nota: "+notes+"\nMaktabah: "+books+"\nKumpulan MyNote: "+groups+"\nPerhatian: "+issues+"\n\n"+(issues==0?"Tiada masalah dikesan dalam skop ini.":details.toString())+"\nPemeriksaan ini turut menyemak Board, penanda kotak, jadual berformat Markdown dan medan teks Matan. Fail backup belum disahkan. Tiada data diubah.";
 }
 static boolean knownBoard(Map<String,?> data,String key,String category){
  if(category.trim().isEmpty()||category.equals("Tanpa kategori")||category.equals("Semua"))return true;
  Object raw=data.get(key.startsWith("n_")?"categories_n":"categories_m");
  if(!(raw instanceof String))return false;
  for(String name:((String)raw).split("\\|")){
   String n=name.trim();if(n.equals(category)||n.startsWith(category+" › ")||n.startsWith(category+" / "))return true;
  }
  return false;
 }
 private static int checkBoxes(String body,String title,StringBuilder details){
  NoteBoxes.Document doc=NoteBoxes.parse(body);int count=0;
  for(NoteBoxes.Box box:doc.boxes)if(!box.closed){count++;add(details,title,"Ralat: kotak "+box.kind.label+" tidak ditutup");}
  if(!doc.orphanEnds.isEmpty()){count+=doc.orphanEnds.size();add(details,title,"Ralat: penutup kotak tanpa pembuka ("+doc.orphanEnds.size()+")");}
  return count;
 }
 private static int checkMatan(JSONObject item,String title,StringBuilder details){
  int count=0;
  for(String field:new String[]{"title","arabic","translation","syarah_arab","syarah","notes","scroll_main","scroll_detail","source"}){
   Object value=item.opt(field);
   if(value==null||value==JSONObject.NULL)continue;
   if(!(value instanceof String)){count++;add(details,title,"Ralat: medan "+field+" bukan teks");continue;}
   if(!field.equals("title")&&!field.equals("source")){count+=checkBoxes((String)value,title+" / "+field,details);count+=checkTables((String)value,title+" / "+field,details);}
  }
  return count;
 }
 private static int columns(String line){
  String t=line.trim();if(!t.startsWith("|")||!t.endsWith("|"))return -1;
  return t.split("\\|",-1).length-2;
 }
 static int checkTables(String body,String title,StringBuilder details){
  String[] lines=body.split("\\r?\\n",-1);int count=0;boolean fenced=false;
  for(int i=0;i<lines.length;i++){
   String t=lines[i].trim();if(t.startsWith("```")){fenced=!fenced;continue;}if(fenced||i==0||!t.matches("\\|(?:[ \\t]*:?-{3,}:?[ \\t]*\\|)+"))continue;
   int expected=columns(lines[i-1]),separator=columns(t);
   if(expected<0)continue;
   if(expected<2||expected>3||expected!=separator){count++;add(details,title,"Amaran: kepala jadual dan pemisah tidak sepadan (baris "+(i+1)+", sepatutnya "+expected+", dikesan "+separator+")");}
   for(int j=i+1;j<lines.length&&lines[j].trim().startsWith("|");j++){
    if(columns(lines[j])<0){count++;add(details,title,"Amaran: kemungkinan baris di luar jadual (baris "+(j+1)+", semak format asal)");break;}
    if(columns(lines[j])!=expected){count++;add(details,title,"Amaran: bilangan kolum tidak sepadan (baris "+(j+1)+", sepatutnya "+expected+", dikesan "+(columns(lines[j])<0?"format tidak lengkap":String.valueOf(columns(lines[j])))+")");}
   }
  }
  return count;
 }
 private static void add(StringBuilder out,String title,String message){
  if(out.length()<12000)out.append("• ").append(title).append(": ").append(message).append('\n');
 }
}
