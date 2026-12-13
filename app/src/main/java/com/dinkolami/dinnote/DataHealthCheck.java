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
   if(matan||collection){
    try{
     JSONArray array=new JSONArray((String)value);
     if(matan&&array.length()==0){issues++;add(details,title,"Tiada halaman matan");}
     for(int i=0;i<array.length();i++){
      JSONObject item=array.optJSONObject(i);
      if(item==null){issues++;add(details,title,"Rekod "+(i+1)+" bukan objek JSON");continue;}
      if(collection){
       String source=item.optString("source","");
       if((source.startsWith("n_")||source.startsWith("m_"))&&(!data.containsKey(source)||Boolean.TRUE.equals(data.get("deleted_"+source)))){issues++;add(details,title,"Petikan "+(i+1)+": amaran pautan sumber tidak tersedia (petikan dikekalkan)");}
      }
     }
    }catch(Exception e){issues++;add(details,title,"Ralat: struktur JSON tidak sah");}
   }
  }
  return "Nota: "+notes+"\nMaktabah: "+books+"\nKumpulan MyNote: "+groups+"\nPerhatian: "+issues+"\n\n"+(issues==0?"Tiada masalah dikesan dalam skop ini.":details.toString())+"\nPemeriksaan ini tidak mengesahkan fail backup, format kotak atau keseluruhan struktur board. Tiada data diubah.";
 }
 private static void add(StringBuilder out,String title,String message){
  if(out.length()<12000)out.append("• ").append(title).append(": ").append(message).append('\n');
 }
}
