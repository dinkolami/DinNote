package com.dinkolami.dinnote;
import android.app.*;import android.os.*;import android.graphics.Color;import android.view.*;import android.widget.*;import android.text.*;import android.content.*;import java.util.*;
public class MainActivity extends Activity {
 LinearLayout root,items,compactSummary; ScrollView listScroll,readerScroll; int savedNotesScroll=0,savedBooksScroll=0; String lastOpenedCard=null; android.view.GestureDetector readerDetector; Runnable lectureBackReveal; EditText editor,titleEditor; TextView saveIndicator; Spinner categoryPicker; String categoryFilter="Semua"; String sortMode="Terbaru"; String selected=null; boolean maktabah=false, sectionOpen=false; android.content.SharedPreferences prefs;
 int green=Color.rgb(23,107,71), gold=Color.rgb(197,166,107); static final int BACKUP_CREATE=4201, BACKUP_OPEN=4202, CONTENT_IMPORT=4203, BOOK_TEXT_IMPORT=4204, PDF_EXPORT_CREATE=4205; String pdfExportTitle="",pdfExportBody="";
 public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("notes",0);if(!recoverInterruptedRestore())return;if(!migrateLegacyHashHeadings())return;if(!prefs.getBoolean("font_14_16_18_22_migrated",false)){android.content.SharedPreferences.Editor migration=prefs.edit();for(String fontKey:new String[]{"reader_font_level","editor_font_level"}){if(prefs.getInt(fontKey,1)>3)migration.putInt(fontKey,3);}migration.putBoolean("font_14_16_18_22_migrated",true).apply();}if(!prefs.getBoolean("font_defaults_13_15_16_18_applied",false)){prefs.edit().putInt("reader_font_level",2).putInt("editor_font_level",2).putBoolean("font_defaults_13_15_16_18_applied",true).apply();}if(!prefs.getBoolean("fasa4_default_besar_applied",false)){android.content.SharedPreferences.Editor fontUpgrade=prefs.edit();if(prefs.getInt("reader_font_level",1)==1)fontUpgrade.putInt("reader_font_level",2);if(prefs.getInt("editor_font_level",1)==1)fontUpgrade.putInt("editor_font_level",2);fontUpgrade.putBoolean("fasa4_default_besar_applied",true).apply();}if(prefs.contains("security_pin_hash"))promptUnlock();else {openHomeSafely();receiveBookShare();}} // User content and categories are local; import them explicitly.}
 void openHomeSafely(){
  try{installMindmapDemoOnce();home();}
  catch(Exception problem){
   android.util.Log.e("DinNote","Home startup failure; entering data-safe recovery",problem);
   showDataSafeRecovery(problem);
  }
 }
 boolean isQuranDut(String key){return prefs.getBoolean("dut_quran_"+key,false);}
 void installQuranDutPilotOnce(){
  String key="m_demo_quran_dut_v1",flag="demo_quran_dut_v1_installed";
  if(prefs.getBoolean(flag,false))return;
  if(prefs.contains(key)){prefs.edit().putBoolean(flag,true).apply();return;}
  try{
   String[] ayat={"بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ","الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ","الرَّحْمَٰنِ الرَّحِيمِ"};
   String[] translations={"Dengan nama Allah Yang Maha Pemurah lagi Maha Penyayang.","Segala puji bagi Allah, Tuhan sekalian alam.","Yang Maha Pemurah lagi Maha Penyayang."};
   org.json.JSONArray entries=new org.json.JSONArray();
   for(int i=0;i<ayat.length;i++){org.json.JSONObject item=new org.json.JSONObject();item.put("title","Al-Fatihah · Ayat "+(i+1));item.put("arabic",ayat[i]);item.put("translation",translations[i]);item.put("source","Al-Fatihah 1:"+(i+1)+" · Terjemahan makna ringkas");item.put("syarah","");item.put("syarah_arab","");item.put("notes","");entries.put(item);}
   prefs.edit().putString(key,entries.toString()).putString("title_"+key,"Al-Quran DUT — Percubaan").putString("cat_"+key,"Kitab-Kitab › Tafsir").putString("book_template_"+key,"matan-v1").putBoolean("dut_quran_"+key,true).putBoolean("matan_resume_"+key,true).putLong("created_"+key,System.currentTimeMillis()).putLong("updated_"+key,System.currentTimeMillis()).putBoolean(flag,true).commit();
  }catch(Exception e){android.util.Log.e("DinNote","Quran DUT pilot",e);}
 }
 void installMindmapDemoOnce(){
  final String flag="demo_ikhlas_v1_installed";
  if(prefs.getBoolean(flag,false))return;
  final String key="m_demo_kitab_keikhlasan_v1";
  if(prefs.contains(key)){prefs.edit().putBoolean(flag,true).apply();return;}
  String content="Bab 1: Keutamaan Ikhlas\n"
   +"Fasal 1: Niat dalam Amalan\n"
   +"1. Amalan bergantung pada niat\n"
   +"إِنَّمَا الْأَعْمَالُ بِالنِّيَّاتِ\n"
   +"Maksud ringkas: Nilai sesuatu amalan berkait dengan niat pelakunya.\n\n"
   +"Fasal 2: Mengharap Keredaan Allah\n"
   +"1. Memperbetulkan tujuan ibadah\n"
   +"Lakukan kebaikan dengan tujuan mencari keredaan Allah.\n\n"
   +"Bab 2: Tanda-tanda Ikhlas\n"
   +"Fasal 1: Menjaga Niat\n"
   +"1. Muhasabah sebelum beramal\n"
   +"1. Muhasabah selepas beramal\n\n"
   +"Bab 3: Memelihara Keikhlasan\n"
   +"Fasal 1: Menghindari Riya\n"
   +"1. Tidak mengejar pujian manusia\n"
   +"1. Memohon pertolongan Allah\n\n"
   +"Nota: Kandungan ini ialah contoh demonstrasi Petaminda dan boleh disunting atau dipadam.";
  boolean saved=prefs.edit().putString(key,content)
   .putString("title_"+key,"Kitab Keikhlasan (Contoh Petaminda)")
   .putString("cat_"+key,"Kitab-Kitab")
   .putLong("updated_"+key,System.currentTimeMillis())
   .putBoolean(flag,true).commit();
  if(!saved)android.util.Log.w("DinNote","Demo Petaminda tidak berjaya disimpan");
 }
 void showDataSafeRecovery(Exception problem){
  editor=null;titleEditor=null;saveIndicator=null;selected=null;sectionOpen=false;
  LinearLayout safe=new LinearLayout(this);safe.setOrientation(1);safe.setPadding(dp(20),dp(35),dp(20),dp(20));safe.setBackgroundColor(0xfffafbf7);
  setContentView(safe);
  TextView heading=text("DinNote · Mod Pemulihan",20);heading.setTextColor(0xff176b47);safe.addView(heading);
  TextView warning=text("Paparan utama menghadapi masalah. Nota dan kitab tidak dipadam. Buat backup dahulu sebelum mencuba pembaikan.",15);warning.setPadding(0,dp(12),0,dp(18));safe.addView(warning);
  Button backup=new Button(this);backup.setText("Simpan backup data sekarang");safe.addView(backup);backup.setOnClickListener(v->startBackup());
  Button recoveryButton=new Button(this);recoveryButton.setText("Recovery Center");safe.addView(recoveryButton);recoveryButton.setOnClickListener(v->showRecoveryCenter());
  Button retry=new Button(this);retry.setText("Cuba buka halaman utama");safe.addView(retry);retry.setOnClickListener(v->openHomeSafely());
  TextView detail=text("Ralat: "+problem.getClass().getSimpleName()+": "+String.valueOf(problem.getMessage()),12);detail.setTextIsSelectable(true);safe.addView(detail);
 }
 void applySystemBarInsets(LinearLayout view){
  // Keep Android's real clock, battery and network status bar visible.
  getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN);
  getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
  getWindow().setStatusBarColor(0xfff6f8fa);
  if(android.os.Build.VERSION.SDK_INT>=30){
   android.view.WindowInsetsController controller=getWindow().getInsetsController();
   if(controller!=null){
    controller.show(android.view.WindowInsets.Type.statusBars()|android.view.WindowInsets.Type.navigationBars());
    controller.setSystemBarsAppearance(android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
   }
  }else{
   getWindow().getDecorView().setSystemUiVisibility(android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
  }
  getWindow().setNavigationBarColor(0xfffafaf7);
  if(android.os.Build.VERSION.SDK_INT>=30){
   getWindow().setDecorFitsSystemWindows(false);
  }
  view.setOnApplyWindowInsetsListener((v,insets)->{
   if(android.os.Build.VERSION.SDK_INT>=30){
    android.graphics.Insets bars=insets.getInsets(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout());
    int bottom=Math.max(bars.bottom,insets.getInsets(android.view.WindowInsets.Type.ime()).bottom);
    v.setPadding(0,bars.top,0,bottom);
   }else{
    v.setPadding(0,insets.getSystemWindowInsetTop(),0,insets.getSystemWindowInsetBottom());
   }
   return insets;
  });
  view.requestApplyInsets();
 }
 TextView text(String s,int size){TextView t=new BoxFrameTextView();t.setText(s);t.setTextSize(size);t.setTextColor(green);t.setPadding(24,20,24,20);return t;}

 void base(String title){
  readerDetector=null;
  root=new LinearLayout(this);root.setOrientation(1);root.setBackground(pageShade());
  setContentView(root);applySystemBarInsets(root);
  // Subtle content fade on navigation; keep system bars and all controls unchanged.
  root.setAlpha(0.94f);
  root.animate().alpha(1f).setDuration(140L).start();
  LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);
  header.setPadding(dp(8),dp(3),dp(8),dp(3));header.setBackgroundColor(Color.TRANSPARENT);
  ImageView menu=headerIcon("⌂",0xff9daeb9,"Halaman utama DinNote");header.addView(menu);
  menu.setOnClickListener(v->home());
  ImageView settingsMenu=headerIcon("⚙",0xff216e4e,"Tetapan DinNote");
  settingsMenu.setOnClickListener(v->showSettings());
  ImageView logo=new ImageView(this);logo.setImageBitmap(transparentHeaderLogo());logo.setScaleType(ImageView.ScaleType.FIT_CENTER);logo.setContentDescription("Logo DinNote");logo.setClickable(true);logo.setPadding(dp(3),dp(3),dp(3),dp(3));logo.setBackground(rounded(0xfffdfefe,0xffb89543,50));logo.setClipToOutline(true);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(34),dp(34));lp.leftMargin=dp(6);lp.rightMargin=dp(5);header.addView(logo,lp);
  logo.setOnClickListener(v->home());
  TextView name=text("DinNote",16);name.setTypeface(android.graphics.Typeface.create("sans-serif",android.graphics.Typeface.BOLD));name.setTextColor(0xff075033);
  name.setGravity(Gravity.CENTER_VERTICAL);name.setPadding(dp(3),0,0,0);name.setSingleLine(true);name.setAutoSizeTextTypeUniformWithConfiguration(10,16,1,android.util.TypedValue.COMPLEX_UNIT_SP);header.addView(name,new LinearLayout.LayoutParams(0,dp(40),1));
  name.setOnClickListener(v->home());
  ImageView inbox=headerIcon("▣",0xff9daeb9,"Buka nota");// Nota is accessible through the category tile and main menu.
  inbox.setOnClickListener(v->openSection(false));
  ImageView bell=headerIcon("▦",0xff216e4e,"Board & Sub-board");header.addView(bell);
  bell.setOnClickListener(v->{if(editor!=null){save();if(selected==null)return;}manageCategories();});
  header.addView(settingsMenu);
  root.addView(header,new LinearLayout.LayoutParams(-1,dp(54)));
  View border=new View(this){
   final android.graphics.Paint ink=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
   @Override protected void onDraw(android.graphics.Canvas canvas){
    float w=getWidth(),h=getHeight();if(w<=0||h<=0)return;
    ink.setShader(new android.graphics.LinearGradient(0,0,0,h,new int[]{0xff8e825d,0xffcbb77e,0xfff9f4dc},new float[]{0f,0.45f,1f},android.graphics.Shader.TileMode.CLAMP));
    canvas.drawRect(0,0,w,h,ink);ink.setShader(null);
    float phase=(android.os.SystemClock.uptimeMillis()%15000L)/15000f;
    for(int i=0;i<6;i++){
     float x=((phase+i/6f)%1f)*w;
     int c=i%3==0?0xff39a875:i%3==1?0xfff8da85:0xfff8fff9;
     ink.setShader(new android.graphics.RadialGradient(x,h*0.5f,dp(22),new int[]{c,c&0x00ffffff},null,android.graphics.Shader.TileMode.CLAMP));
     canvas.drawRect(0,h*0.25f,w,h*0.85f,ink);
    }
    ink.setShader(null);if(isShown())postInvalidateDelayed(40L);
   }
  };
  root.addView(border,new LinearLayout.LayoutParams(-1,dp(1)));
 }
 android.graphics.Bitmap transparentHeaderLogo(){
  android.graphics.Bitmap original=android.graphics.BitmapFactory.decodeResource(getResources(),R.drawable.dinnote_header_logo);
  if(original==null)return null;
  android.graphics.Bitmap result=original.copy(android.graphics.Bitmap.Config.ARGB_8888,true);
  int w=result.getWidth(),h=result.getHeight(),count=w*h;
  int[] pixels=new int[count];result.getPixels(pixels,0,w,0,0,w,h);
  boolean[] seen=new boolean[count];int[] queue=new int[count];int head=0,tail=0;
  for(int x=0;x<w;x++){
   int top=x,bottom=(h-1)*w+x;
   if(!seen[top]&&lightBackground(pixels[top])){seen[top]=true;queue[tail++]=top;}
   if(!seen[bottom]&&lightBackground(pixels[bottom])){seen[bottom]=true;queue[tail++]=bottom;}
  }
  for(int y=0;y<h;y++){
   int left=y*w,right=left+w-1;
   if(!seen[left]&&lightBackground(pixels[left])){seen[left]=true;queue[tail++]=left;}
   if(!seen[right]&&lightBackground(pixels[right])){seen[right]=true;queue[tail++]=right;}
  }
  while(head<tail){
   int pos=queue[head++],x=pos%w,y=pos/w;
   pixels[pos]=0x00000000;
   int[] neighbors={x>0?pos-1:-1,x<w-1?pos+1:-1,y>0?pos-w:-1,y<h-1?pos+w:-1};
   for(int next:neighbors)if(next>=0&&!seen[next]&&lightBackground(pixels[next])){
    seen[next]=true;queue[tail++]=next;
   }
  }
  result.setPixels(pixels,0,w,0,0,w,h);
  return result;
 }
 boolean lightBackground(int color){
  return android.graphics.Color.alpha(color)<20||
   (android.graphics.Color.red(color)>237&&android.graphics.Color.green(color)>237&&android.graphics.Color.blue(color)>237);
 }
 ImageView headerIcon(String symbol,int color,String description){
  int px=dp(34);android.graphics.Bitmap bitmap=android.graphics.Bitmap.createBitmap(px,px,android.graphics.Bitmap.Config.ARGB_8888);
  android.graphics.Canvas canvas=new android.graphics.Canvas(bitmap);
  android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
  paint.setColor(color);paint.setTextSize(dp(21));paint.setTypeface(android.graphics.Typeface.DEFAULT);
  paint.setTextAlign(android.graphics.Paint.Align.CENTER);
  android.graphics.Paint.FontMetrics fm=paint.getFontMetrics();
  if("⌂".equals(symbol)){
   paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setStrokeWidth(dp(1.5f));paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);
   android.graphics.Path house=new android.graphics.Path();
   house.moveTo(px*.20f,px*.46f);house.lineTo(px*.50f,px*.20f);house.lineTo(px*.80f,px*.46f);
   house.moveTo(px*.28f,px*.43f);house.lineTo(px*.28f,px*.78f);house.lineTo(px*.72f,px*.78f);house.lineTo(px*.72f,px*.43f);
   house.moveTo(px*.44f,px*.78f);house.lineTo(px*.44f,px*.57f);house.lineTo(px*.56f,px*.57f);house.lineTo(px*.56f,px*.78f);
   canvas.drawPath(house,paint);
  }else if("▦".equals(symbol)){
   paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setStrokeWidth(px*.045f);
   for(int row=0;row<2;row++)for(int col=0;col<2;col++){
    float x=px*(.23f+col*.31f),y=px*(.23f+row*.31f);
    canvas.drawRoundRect(x,y,x+px*.23f,y+px*.23f,px*.035f,px*.035f,paint);
   }
  }else{canvas.drawText(symbol,px/2f,px/2f-(fm.ascent+fm.descent)/2f,paint);}
  ImageView view=new ImageView(this);view.setImageBitmap(bitmap);view.setContentDescription(description);
  view.setClickable(true);view.setFocusable(true);view.setScaleType(ImageView.ScaleType.FIT_CENTER);
  android.graphics.drawable.GradientDrawable frame=new android.graphics.drawable.GradientDrawable();frame.setColor(0xfffdf9eb);frame.setCornerRadius(dp(10));frame.setStroke(dp(1),0xffb8c2ca);view.setBackground(frame);
  view.setPadding(dp(5),dp(5),dp(5),dp(5));
  LinearLayout.LayoutParams iconParams=new LinearLayout.LayoutParams(dp(30),dp(30));iconParams.leftMargin=dp(3);iconParams.rightMargin=dp(3);view.setLayoutParams(iconParams);
  return view;
 }

 String collectionSource=null;
 final java.util.HashMap<String,String> myNoteEditGroups=new java.util.HashMap<>();
 final java.util.HashMap<String,Integer> myNoteEditPositions=new java.util.HashMap<>();
 String myNoteEditKey(String id,int pos){
  org.json.JSONArray items=collectionItems(id);org.json.JSONObject item=items.optJSONObject(pos);
  String legacy="mynote_local_"+id+"_"+pos,key=legacy;
  if(item!=null){
   String uid=item.optString("styleId","");
   if(uid.isEmpty()){
    uid=java.util.UUID.randomUUID().toString();
    try{item.put("styleId",uid);collectionSave(id,items);}catch(org.json.JSONException ignored){}
    String stable="mynote_local_"+id+"_"+uid;
    java.util.regex.Matcher tables=SIMPLE_TABLE.matcher(item.optString("text"));
    android.content.SharedPreferences.Editor styles=prefs.edit();
    while(tables.find()){
     String raw=tables.group(),from=simpleTableRatioKey(legacy,raw),to=simpleTableRatioKey(stable,raw);
     for(String suffix:new String[]{"","_w0","_w1","_bg0","_bg1","_bg2"})if(prefs.contains(from+suffix))styles.putInt(to+suffix,prefs.getInt(from+suffix,0));
    }
    styles.apply();
   }
   key="mynote_local_"+id+"_"+uid;
  }
  myNoteEditGroups.put(key,id);myNoteEditPositions.put(key,pos);return key;
 }
  
 String scrollMatanValue(org.json.JSONObject item,boolean detail){if(item==null)return "";String field=detail?"scroll_detail":"scroll_main";if(item.has(field))return item.optString(field);StringBuilder out=new StringBuilder();for(String f:detail?new String[]{"syarah","syarah_arab","notes"}:new String[]{"arabic","translation","source"}){String v=item.optString(f);if(!v.trim().isEmpty()){if(out.length()>0)out.append("\n");out.append(v);}}return out.toString();}
 final java.util.HashMap<String,String> scrollMatanBooks=new java.util.HashMap<>();
 final java.util.HashMap<String,Integer> scrollMatanPositions=new java.util.HashMap<>();
 final java.util.HashMap<String,Boolean> scrollMatanDetails=new java.util.HashMap<>();
 String scrollMatanKey(String book,int pos,boolean detail){String k="matan_local_"+book+"_"+pos+"_"+detail;scrollMatanBooks.put(k,book);scrollMatanPositions.put(k,pos);scrollMatanDetails.put(k,detail);return k;}
 void editScrollMatan(String book,int pos,boolean detail){editContentSafely(scrollMatanKey(book,pos,detail),-1);}
 void returnLocalEditor(String key){if(sideEditors.containsKey(key)){SideRef ref=sideEditors.get(key);int pos=sideIndex(matanEntries(ref.book),"side_block_id",ref.block);if(pos<0||!prefs.contains(ref.book)||prefs.getBoolean("deleted_"+ref.book,false)){sideReturn=null;openSection(true);return;}sideReturn=ref;showMatanBook(ref.book,pos);return;}if(scrollMatanBooks.containsKey(key))showMatanBook(scrollMatanBooks.get(key),scrollMatanPositions.get(key));else showCollection(myNoteEditGroups.get(key));}


 // A section is a standalone ## heading and its following content, within one matan field.
 static final java.util.regex.Pattern SIDE_HEADING=java.util.regex.Pattern.compile("(?m)^[ \\t]*(?:<(?:b|i|u|fsize=\\d+|color=#[0-9A-Fa-f]{6}|align=\\d+)>)*[ \\t]*##(?!#)[ \\t]*([^\\r\\n]+)");
 static class SideSection{
  int start,end,headEnd;String title,body,id="";
  SideSection(int a,int h,String t){start=a;headEnd=h;title=t;}
 }
 ArrayList<SideSection> sideSections(String raw){
  ArrayList<SideSection> out=new ArrayList<>();java.util.regex.Matcher m=SIDE_HEADING.matcher(raw);
  while(m.find()){String title=m.group(1).replaceAll("<[^>]+>","").trim();if(!title.isEmpty())out.add(new SideSection(m.start(),m.end(),title));}
  for(int i=0;i<out.size();i++){SideSection s=out.get(i);s.end=i+1<out.size()?out.get(i+1).start:raw.length();s.body=java.util.UUID.nameUUIDFromBytes(raw.substring(s.headEnd,s.end).trim().getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString();}
  return out;
 }
 org.json.JSONArray sideSectionMeta(org.json.JSONObject block){org.json.JSONArray a=block.optJSONArray("side_sections");return a==null?new org.json.JSONArray():a;}
 // Match only unambiguous headings or unchanged bodies. Keep unresolved records in the archive.
 ArrayList<SideSection> syncSideSections(org.json.JSONObject block,boolean detail,String raw)throws org.json.JSONException{
  String field=detail?"detail":"main";ArrayList<SideSection> next=sideSections(raw);org.json.JSONArray meta=sideSectionMeta(block);
  ArrayList<org.json.JSONObject> prior=new ArrayList<>();for(int i=0;i<meta.length();i++){org.json.JSONObject o=meta.optJSONObject(i);if(o!=null&&field.equals(o.optString("field"))){if(o.optBoolean("active",true))prior.add(o);o.put("active",false);}}
  HashSet<String> used=new HashSet<>();
  for(int pass=0;pass<3;pass++)for(SideSection s:next){if(!s.id.isEmpty())continue;int matches=0,peers=0;org.json.JSONObject found=null;
   for(SideSection other:next){boolean match=pass==0?s.title.equals(other.title)&&s.body.equals(other.body):pass==1?s.title.equals(other.title):s.body.equals(other.body);if(match)peers++;}
   if(peers!=1)continue;
   for(org.json.JSONObject o:prior){if(used.contains(o.optString("id")))continue;boolean match=pass==0?s.title.equals(o.optString("title"))&&s.body.equals(o.optString("body")):pass==1?s.title.equals(o.optString("title")):s.body.equals(o.optString("body"));if(match){matches++;found=o;}}
   if(matches==1){s.id=found.optString("id");used.add(s.id);}
  }
  for(SideSection s:next){org.json.JSONObject o=null;if(!s.id.isEmpty())o=meta.optJSONObject(sideIndex(meta,"id",s.id));
   if(o==null){s.id=java.util.UUID.randomUUID().toString();o=new org.json.JSONObject();o.put("id",s.id);meta.put(o);}
   o.put("field",field);o.put("title",s.title);o.put("body",s.body);o.put("active",true);
  }
  block.put("side_sections",meta);return next;
 }
 int sideTotalCount(org.json.JSONObject block){int count=0;org.json.JSONArray notes=sideNotes(block);for(int i=0;i<notes.length();i++)if(notes.optJSONObject(i)!=null)count++;return count;}
 int sideScopeCount(org.json.JSONObject block,String scope){int count=0;org.json.JSONArray n=sideNotes(block);for(int i=0;i<n.length();i++){org.json.JSONObject o=n.optJSONObject(i);if(o!=null&&scope.equals(o.optString("scope","")))count++;}return count;}
 String sideScopeTitle(org.json.JSONObject block,String scope){org.json.JSONObject o=sideSectionMeta(block).optJSONObject(sideIndex(sideSectionMeta(block),"id",scope));return o==null?"Subtopik":o.optString("title","Subtopik");}
 final WeakHashMap<View,Runnable> sideSectionTargets=new WeakHashMap<>();
 Runnable sideSectionAt(View parent,float x,float y){
  if(parent==null||!parent.isShown())return null;android.graphics.Rect bounds=new android.graphics.Rect();if(!parent.getGlobalVisibleRect(bounds)||!bounds.contains((int)x,(int)y))return null;
  if(parent instanceof android.view.ViewGroup){android.view.ViewGroup group=(android.view.ViewGroup)parent;for(int i=group.getChildCount()-1;i>=0;i--){Runnable r=sideSectionAt(group.getChildAt(i),x,y);if(r!=null)return r;}}
  return sideSectionTargets.get(parent);
 }
 void sideOpenScopeAt(String book,int pos,String scope,Runnable refresh){
  org.json.JSONArray a=matanEntries(book);org.json.JSONObject b=a.optJSONObject(pos);if(b==null)return;String id=b.optString("side_block_id");
  if(id.isEmpty()){try{id=java.util.UUID.randomUUID().toString();b.put("side_block_id",id);if(!prefs.edit().putString(book,a.toString()).commit())return;}catch(org.json.JSONException e){return;}}
  sideOpen(book,id,scope,refresh);
 }

 // Index targets are the actual reading views, not a second copy of the book.
 static class InteractiveIndexEntry{
  final int block;final String title,context;final boolean detail,heading;final View target;
  InteractiveIndexEntry(int b,String t,String context,boolean d,boolean h,View v){block=b;title=t;this.context=context;detail=d;heading=h;target=v;}
 }
 final ArrayList<InteractiveIndexEntry> interactiveIndex=new ArrayList<>();
 final HashMap<Integer,Runnable> interactiveExpand=new HashMap<>();
 void addInteractiveIndex(int pos,String title,String context,boolean detail,boolean heading,View target){
  interactiveIndex.add(new InteractiveIndexEntry(pos,title,context,detail,heading,target));
 }
 void jumpInteractiveIndex(String book,InteractiveIndexEntry entry){
  final ScrollView scroll=sideBookScroll;
  if(scroll==null||!book.equals(sideBookKey)||!scroll.isAttachedToWindow())return;
  if(entry.detail){Runnable expand=interactiveExpand.get(entry.block);if(expand!=null)expand.run();}
  final Runnable jump=()->{
   if(sideBookScroll!=scroll||!scroll.isAttachedToWindow()||!entry.target.isShown()||!entry.target.isAttachedToWindow())return;
   View content=scroll.getChildAt(0);if(content==null)return;
   int y=Math.max(0,matanScrollTop(entry.target,content)-dp(5));scroll.scrollTo(0,y);
   prefs.edit().putInt("matan_last_"+book,entry.block).apply();
   recordMatanRead(book,entry.block,matanEntries(book).optJSONObject(entry.block),0);
  };
  if(scroll.isLayoutRequested()||entry.target.isLayoutRequested()){
   scroll.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener(){
    @Override public void onGlobalLayout(){if(scroll.getViewTreeObserver().isAlive())scroll.getViewTreeObserver().removeOnGlobalLayoutListener(this);scroll.post(jump);}
   });scroll.requestLayout();
  }else scroll.post(jump);
 }
 void showInteractiveIndex(String book){
  if(!book.equals(sideBookKey)||sideBookScroll==null||!sideBookScroll.isAttachedToWindow())return;
  final ArrayList<InteractiveIndexEntry> snapshot=new ArrayList<>(interactiveIndex);
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(10),dp(8),dp(10),dp(8));
  TextView title=text("☷  Indeks Kitab",17);title.setTypeface(null,android.graphics.Typeface.BOLD);title.setPadding(dp(5),dp(4),dp(5),dp(4));panel.addView(title);
  TextView info=text("",12);info.setTextColor(0xff68766d);info.setPadding(dp(5),0,dp(5),dp(5));panel.addView(info);
  EditText search=new EditText(this);search.setSingleLine(true);search.setTextSize(14);search.setHint("Cari tajuk atau subtopik…");search.setPadding(dp(10),dp(5),dp(10),dp(5));search.setBackground(floatingActionItem(false));panel.addView(search,new LinearLayout.LayoutParams(-1,dp(40)));
  ScrollView listScroll=new ScrollView(this);LinearLayout results=new LinearLayout(this);results.setOrientation(1);results.setPadding(0,dp(5),0,0);listScroll.addView(results,new ScrollView.LayoutParams(-1,-2));
  int height=Math.min(dp(420),Math.round(getResources().getDisplayMetrics().heightPixels*0.48f));panel.addView(listScroll,new LinearLayout.LayoutParams(-1,height));
  Dialog dialog=new Dialog(this);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);dialog.setContentView(panel);dialog.setCanceledOnTouchOutside(true);
  Runnable render=()->{
   results.removeAllViews();String query=normalizeCompareText(search.getText().toString()).toLowerCase(java.util.Locale.ROOT);int count=0;
   for(InteractiveIndexEntry entry:snapshot){
    String hay=normalizeCompareText(entry.title+" "+entry.context+(entry.detail?" Huraian":"")).toLowerCase(java.util.Locale.ROOT);
    if(!query.isEmpty()&&!hay.contains(query))continue;count++;
    LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(8),dp(5),dp(6),dp(5));row.setBackground(floatingActionItem(false));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(entry.heading?dp(12):0,0,0,dp(3));results.addView(row,lp);
    TextView number=text(entry.heading?(entry.detail?"↳":"·"):String.format(java.util.Locale.US,"%02d",entry.block+1),13);number.setPadding(0,0,0,0);number.setGravity(Gravity.CENTER);row.addView(number,new LinearLayout.LayoutParams(dp(28),-2));
    LinearLayout words=new LinearLayout(this);words.setOrientation(1);row.addView(words,new LinearLayout.LayoutParams(0,-2,1));
    TextView label=text(entry.title,14);label.setPadding(dp(4),0,dp(3),0);label.setTextColor(0xff216e4e);if(!entry.heading)label.setTypeface(null,android.graphics.Typeface.BOLD);words.addView(label);
    if(entry.heading&&(!query.isEmpty()||entry.detail)){TextView context=text(entry.context+(entry.detail?" · Huraian":""),11);context.setTextColor(0xff68766d);context.setPadding(dp(4),dp(2),0,0);words.addView(context);}
    TextView arrow=text("›",18);arrow.setGravity(Gravity.CENTER);arrow.setPadding(0,0,0,0);row.addView(arrow,new LinearLayout.LayoutParams(dp(22),-2));row.setMinimumHeight(dp(40));applyTouchFeedback(row);
    row.setOnClickListener(v->{android.view.inputmethod.InputMethodManager imm=(android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);if(imm!=null)imm.hideSoftInputFromWindow(search.getWindowToken(),0);dialog.dismiss();jumpInteractiveIndex(book,entry);});
   }
   info.setText(count+" daripada "+snapshot.size()+" tajuk");
   if(count==0){TextView empty=text("Tiada tajuk sepadan.",13);results.addView(empty);}listScroll.scrollTo(0,0);
  };
  search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int n,int after){}public void onTextChanged(CharSequence s,int a,int before,int n){render.run();}public void afterTextChanged(Editable e){}});
  panel.setFocusableInTouchMode(true);panel.requestFocus();render.run();dialog.show();Window w=dialog.getWindow();if(w!=null){styleFloatingActionWindow(w);w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN|WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);w.setLayout(Math.min(getResources().getDisplayMetrics().widthPixels-dp(24),dp(440)),-2);}
 }
 void renderSideSections(LinearLayout parent,String book,int pos,boolean detail,String raw,String local){
  ArrayList<SideSection> sections=sideSections(raw);if(sections.isEmpty()){renderBoxReading(parent,raw,16,local);return;}
  org.json.JSONArray all=matanEntries(book);org.json.JSONObject block=all.optJSONObject(pos);if(block==null){renderBoxReading(parent,raw,16,local);return;}
  try{String before=block.toString();sections=syncSideSections(block,detail,raw);if(!before.equals(block.toString())&&!prefs.edit().putString(book,all.toString()).commit()){renderBoxReading(parent,raw,16,local);return;}}
  catch(org.json.JSONException e){renderBoxReading(parent,raw,16,local);return;}
  // Never cut a structured box, fenced diagram or rich markup across views.
  boolean complex=false;
  NoteBoxes.Document structured=NoteBoxes.parse(normalizeStructuralMarkers(raw));
  for(SideSection s:sections){
   for(NoteBoxes.Box box:structured.boxes)if(s.start>box.start&&s.start<box.end)complex=true;
   java.util.regex.Matcher fence=java.util.regex.Pattern.compile("(?m)^\\x60\\x60\\x60").matcher(raw);int fences=0;while(fence.find()&&fence.start()<s.start)fences++;if(fences%2!=0)complex=true;
   java.util.regex.Matcher marker=java.util.regex.Pattern.compile("(?im)^\\s*---(BERKOTAK|MATAN|SYARAHAN|DALIL|TERJEMAHAN|KHULASAH|DOA|IKTIBAR|SYAFII|HANAFI|MALIKI|HANBALI|MUQARAN|TAMAT)---[ \\t]*$").matcher(raw);boolean inside=false;while(marker.find()&&marker.start()<s.start)inside=!marker.group(1).equalsIgnoreCase("TAMAT");if(inside)complex=true;
   for(int boundary:new int[]{s.start,s.headEnd}){java.util.regex.Matcher tags=java.util.regex.Pattern.compile("<(/?)(b|i|u|color|fsize|align)(?:=[^>]+)?>").matcher(raw);int depth=0;while(tags.find()&&tags.start()<boundary)depth+=tags.group(1).isEmpty()?1:-1;if(depth>0)complex=true;}
  }
  if(complex){
   LinearLayout index=new LinearLayout(this);index.setOrientation(1);parent.addView(index);
   for(SideSection s:sections){final String scope=s.id;final Runnable[] refresh={()->{}};Runnable open=()->sideOpenScopeAt(book,pos,scope,refresh[0]);TextView badge=sideRow(index,s.title+"  ·  "+sideScopeCount(block,scope)+"  ›",false,open);refresh[0]=()->{org.json.JSONObject current=matanEntries(book).optJSONObject(pos);badge.setText(s.title+"  ·  "+sideScopeCount(current,scope)+"  ›");};sideSectionTargets.put(badge,open);sideBookRefreshers.add(refresh[0]);addInteractiveIndex(pos,s.title,block.optString("title","Matan "+(pos+1)),detail,true,badge);sideScopeIndexTargets.put(pos+"|"+scope,interactiveIndex.get(interactiveIndex.size()-1));}
   renderBoxReading(parent,raw,16,local);return;
  }
  if(sections.get(0).start>0)renderBoxReading(parent,raw.substring(0,sections.get(0).start),16,local);
  for(SideSection s:sections){final String scope=s.id;LinearLayout section=new LinearLayout(this);section.setOrientation(1);parent.addView(section);addInteractiveIndex(pos,s.title,block.optString("title","Matan "+(pos+1)),detail,true,section);sideScopeIndexTargets.put(pos+"|"+scope,interactiveIndex.get(interactiveIndex.size()-1));
   LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);section.addView(header,new LinearLayout.LayoutParams(-1,-2));
   LinearLayout label=new LinearLayout(this);label.setOrientation(1);header.addView(label,new LinearLayout.LayoutParams(0,-2,1));
   boolean vocabulary=VOCABULARY_HEADING.matcher(raw.substring(s.start,s.headEnd)).find();if(vocabulary){TextView name=text(s.title,13);name.setTextColor(0xff216e4e);label.addView(name);}else renderBoxReading(label,raw.substring(s.start,s.headEnd),16,local);
   TextView badge=text("",11);badge.setGravity(Gravity.CENTER);badge.setPadding(0,0,0,0);badge.setTextColor(0xff47745d);badge.setBackground(floatingActionItem(false));header.addView(badge,new LinearLayout.LayoutParams(dp(34),dp(26)));
   Runnable refresh=()->{org.json.JSONObject current=matanEntries(book).optJSONObject(pos);int n=current==null?0:sideScopeCount(current,scope);badge.setText(n==0?"＋":"☷ "+n);badge.setContentDescription("Nota Sampingan "+s.title+", "+n+" catatan");};refresh.run();sideBookRefreshers.add(refresh);
   Runnable open=()->sideOpenScopeAt(book,pos,scope,refresh);badge.setOnClickListener(v->open.run());sideSectionTargets.put(section,open);
   String body=raw.substring(s.headEnd,s.end);if(body.startsWith("\r\n"))body=body.substring(2);else if(body.startsWith("\n"))body=body.substring(1);
   renderBoxReading(section,vocabulary?raw.substring(s.start,s.end):body,16,local);
  }
 }
 // The marginal notes travel with their owning block in the existing book JSON.
 static class SideRef{
  final String book,block,note,scope;
  SideRef(String b,String k,String n){this(b,k,n,"");}
  SideRef(String b,String k,String n,String s){book=b;block=k;note=n;scope=s;}
 }
 final HashMap<String,SideRef> sideEditors=new HashMap<>();
 int sideIndex(org.json.JSONArray list,String field,String id){
  for(int i=0;i<list.length();i++){org.json.JSONObject o=list.optJSONObject(i);if(o!=null&&id.equals(o.optString(field)))return i;}return -1;
 }
 org.json.JSONArray sideNotes(org.json.JSONObject block){
  org.json.JSONArray a=block==null?null:block.optJSONArray("side_notes");return a==null?new org.json.JSONArray():a;
 }
 org.json.JSONObject sideRecord(SideRef ref){
  org.json.JSONArray a=matanEntries(ref.book),n=sideNotes(a.optJSONObject(sideIndex(a,"side_block_id",ref.block)));
  return n.optJSONObject(sideIndex(n,"id",ref.note));
 }
 boolean sideSave(String book,org.json.JSONArray a){
  if(!prefs.contains(book)||prefs.getBoolean("deleted_"+book,false))return false;
  boolean ok=prefs.edit().putString(book,a.toString()).putLong("updated_"+book,System.currentTimeMillis()).commit();
  if(!ok)Toast.makeText(this,"Simpan Nota Sampingan gagal",Toast.LENGTH_SHORT).show();return ok;
 }
 boolean sideSaveText(SideRef ref,String old,String value){
  org.json.JSONArray a=matanEntries(ref.book),n=sideNotes(a.optJSONObject(sideIndex(a,"side_block_id",ref.block)));
  org.json.JSONObject item=n.optJSONObject(sideIndex(n,"id",ref.note));if(item==null||!old.equals(item.optString("text")))return false;
  try{item.put("text",value);return sideSave(ref.book,a);}catch(org.json.JSONException e){return false;}
 }
 String sideEditorKey(SideRef ref){String k="sampingan_local_"+ref.book+"_"+ref.block+"_"+ref.note;sideEditors.put(k,ref);return k;}
 ScrollView sideBookScroll;
 String sideBookKey;
 final HashSet<Integer> sideBookExpanded=new HashSet<>();
 final ArrayList<Runnable> sideBookRefreshers=new ArrayList<>();
 void refreshSideBookIndicators(String book){if(book.equals(sideBookKey))for(Runnable refresh:sideBookRefreshers)refresh.run();}
 final HashSet<Integer> sideReturnExpanded=new HashSet<>();
 SideRef sideReturn;
 int sideReturnY,sideReturnWidth;
 void editSide(SideRef ref){
  if(sideRecord(ref)==null)return;
  sideReturn=null;sideReturnY=0;sideReturnWidth=0;sideReturnExpanded.clear();
  if(ref.book.equals(sideBookKey)&&sideBookScroll!=null&&sideBookScroll.isAttachedToWindow()){sideReturnY=sideBookScroll.getScrollY();sideReturnWidth=sideBookScroll.getWidth();sideReturnExpanded.addAll(sideBookExpanded);}
  tafsirPageActive=false;tafsirPageBack=null;editContentSafely(sideEditorKey(ref),-1);maktabah=true;
 }
 boolean sideSelecting(View v){
  if(v instanceof TextView&&((TextView)v).hasSelection())return true;
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++)if(sideSelecting(g.getChildAt(i)))return true;}return false;
 }
 class SideSwipe extends LinearLayout{
  final boolean left;final Runnable callback;Runnable target;float x,y;boolean eligible,swiping;
  SideSwipe(boolean left,Runnable callback){super(MainActivity.this);this.left=left;this.callback=callback;}
  @Override public boolean dispatchTouchEvent(MotionEvent e){
   int a=e.getActionMasked();
   if(a==MotionEvent.ACTION_DOWN){x=e.getRawX();y=e.getRawY();eligible=!sideSelecting(this);swiping=false;target=left?sideSectionAt(this,x,y):null;}
   else if(a==MotionEvent.ACTION_POINTER_DOWN){eligible=false;swiping=false;}
   else if(a==MotionEvent.ACTION_MOVE&&eligible&&!swiping){
    float dx=(e.getRawX()-x)*(left?-1:1),dy=Math.abs(e.getRawY()-y);
    if((dy>dp(14)&&dy>Math.abs(dx))||e.getEventTime()-e.getDownTime()>=ViewConfiguration.getLongPressTimeout())eligible=false;
    else if(dx>dp(40)&&dx>dy*1.8f&&!sideSelecting(this)){
     swiping=true;MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);return true;
    }
   }
   if(swiping){if(a==MotionEvent.ACTION_UP){float dx=(e.getRawX()-x)*(left?-1:1),dy=Math.abs(e.getRawY()-y);swiping=false;eligible=false;if(dx>=dp(56)&&dx>dy*1.5f)post(target==null?callback:target);}else if(a==MotionEvent.ACTION_CANCEL){swiping=false;eligible=false;}return true;}
   return super.dispatchTouchEvent(e);
  }
 }
 LinearLayout sidePanel(String title,String subtitle){
  LinearLayout p=new LinearLayout(this);p.setOrientation(1);p.setPadding(dp(10),dp(7),dp(10),dp(7));TextView h=text(title,17);h.setTextColor(0xff216e4e);h.setTypeface(null,android.graphics.Typeface.BOLD);h.setPadding(dp(5),dp(5),dp(5),dp(4));p.addView(h);
  if(!subtitle.isEmpty()){TextView s=text(subtitle,12);s.setTextColor(0xff68766d);s.setPadding(dp(5),dp(1),dp(5),dp(6));p.addView(s);}return p;
 }
 Dialog sideDialog(LinearLayout p){
  Dialog d=new Dialog(this);d.requestWindowFeature(Window.FEATURE_NO_TITLE);SideSwipe f=new SideSwipe(false,d::dismiss);f.setOrientation(1);
  ScrollView scroll=new ScrollView(this){@Override protected void onMeasure(int w,int h){int cap=Math.round(getResources().getDisplayMetrics().heightPixels*0.76f);int n=View.MeasureSpec.getMode(h)==View.MeasureSpec.UNSPECIFIED?cap:Math.min(cap,View.MeasureSpec.getSize(h));super.onMeasure(w,View.MeasureSpec.makeMeasureSpec(n,View.MeasureSpec.AT_MOST));}};
  scroll.addView(p,new ScrollView.LayoutParams(-1,-2));f.addView(scroll,new LinearLayout.LayoutParams(-1,-2));d.setContentView(f);d.setCanceledOnTouchOutside(true);return d;
 }
 void sideShow(Dialog d){d.show();Window w=d.getWindow();if(w!=null){styleFloatingActionWindow(w);w.setLayout(Math.min(getResources().getDisplayMetrics().widthPixels-dp(24),dp(440)),-2);}}
 TextView sideRow(LinearLayout p,String name,boolean danger,Runnable run){
  TextView t=text(name,14);t.setGravity(Gravity.CENTER_VERTICAL);t.setTextColor(danger?0xffa42e2e:0xff216e4e);t.setPadding(dp(12),dp(5),dp(12),dp(5));t.setMinHeight(dp(42));t.setBackground(floatingActionItem(danger));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(3);p.addView(t,lp);applyTouchFeedback(t);t.setOnClickListener(v->run.run());return t;
 }
 void sideOpenAt(String book,int pos,Runnable refresh){
  org.json.JSONArray a=matanEntries(book);org.json.JSONObject block=a.optJSONObject(pos);if(block==null)return;
  String id=block.optString("side_block_id");if(id.isEmpty()){try{id=java.util.UUID.randomUUID().toString();block.put("side_block_id",id);if(!sideSave(book,a))return;}catch(org.json.JSONException e){return;}}sideOpen(book,id,refresh);
 }
 void sideOpen(String book,String id,Runnable refresh){sideOpen(book,id,"",refresh);}
 void sideOpen(String book,String id,String scope,Runnable refresh){
  org.json.JSONArray a=matanEntries(book);int pos=sideIndex(a,"side_block_id",id);org.json.JSONObject block=a.optJSONObject(pos);if(block==null)return;org.json.JSONArray n=sideNotes(block);
  String title=block.optString("title").trim();if(title.isEmpty())title="Matan "+(pos+1);
  LinearLayout p=sidePanel("Nota Sampingan · الحواشي",(scope.isEmpty()?title+" · "+sideTotalCount(block)+" catatan keseluruhan · "+sideScopeCount(block,"")+" umum":sideScopeTitle(block,scope)+" · "+sideScopeCount(block,scope)+" catatan"));Dialog d=sideDialog(p);
  ArrayList<org.json.JSONObject> ordered=new ArrayList<>();for(int i=0;i<n.length();i++){org.json.JSONObject item=n.optJSONObject(i);if(item!=null&&scope.equals(item.optString("scope","")))ordered.add(item);}
  Collections.sort(ordered,(x,y)->Boolean.compare(y.optBoolean("pinned"),x.optBoolean("pinned")));
  for(org.json.JSONObject item:ordered){SideRef ref=new SideRef(book,id,item.optString("id"),scope);TextView row=sideRow(p,(item.optBoolean("pinned")?"📌  ":"")+item.optString("title","Tanpa tajuk")+"  ›",false,()->{d.dismiss();sideRead(ref,refresh);});row.setOnLongClickListener(v->{d.dismiss();sideActions(ref,refresh);return true;});}
  if(ordered.isEmpty()){TextView empty=text("Belum ada catatan untuk bahagian ini.",13);empty.setPadding(dp(5),dp(4),dp(5),dp(7));p.addView(empty);}
  if(scope.isEmpty()){org.json.JSONArray meta=sideSectionMeta(block);for(int j=0;j<meta.length();j++){org.json.JSONObject s=meta.optJSONObject(j);if(s==null)continue;String sectionId=s.optString("id");if(sectionId.isEmpty())continue;int count=sideScopeCount(block,sectionId);if(count==0)continue;sideRow(p,(s.optBoolean("active",true)?"Subtopik · ":"Arkib · ")+s.optString("title")+"  ·  "+count+"  ›",false,()->{d.dismiss();sideOpen(book,id,sectionId,refresh);});}}
  TextView add=sideRow(p,"＋ Tambah Nota",false,()->{d.dismiss();sideName(book,id,null,scope,refresh);});add.setMinHeight(dp(36));add.setGravity(Gravity.CENTER);sideShow(d);
 }
 void sideName(String book,String blockId,String noteId,String scope,Runnable refresh){sideName(book,blockId,noteId,scope,refresh,()->sideOpen(book,blockId,scope,refresh));}
 void sideName(String book,String blockId,String noteId,String scope,Runnable refresh,Runnable returnTo){
  LinearLayout p=sidePanel(noteId==null?"Tambah Nota Sampingan":"Tukar nama nota","");EditText name=new EditText(this);name.setSingleLine(true);name.setHint("Tajuk nota");
  if(noteId!=null){org.json.JSONObject old=sideRecord(new SideRef(book,blockId,noteId));if(old==null)return;name.setText(old.optString("title"));}p.addView(name,new LinearLayout.LayoutParams(-1,-2));
  Dialog d=sideDialog(p);sideRow(p,"Simpan",false,()->{
   String title=name.getText().toString().trim();if(title.isEmpty()){name.setError("Masukkan tajuk");return;}
   org.json.JSONArray a=matanEntries(book);org.json.JSONObject block=a.optJSONObject(sideIndex(a,"side_block_id",blockId));if(block==null)return;org.json.JSONArray n=sideNotes(block);
   try{String id=noteId;if(id==null){id=java.util.UUID.randomUUID().toString();org.json.JSONObject item=new org.json.JSONObject();item.put("id",id);item.put("title",title);item.put("text","");item.put("scope",scope);n.put(item);}else{org.json.JSONObject item=n.optJSONObject(sideIndex(n,"id",id));if(item==null)return;item.put("title",title);}
    block.put("side_notes",n);if(!sideSave(book,a))return;d.dismiss();refresh.run();if(noteId==null){refreshSideBookIndicators(book);editSide(new SideRef(book,blockId,id,scope));}else returnTo.run();
   }catch(org.json.JSONException e){Toast.makeText(this,"Simpan gagal",Toast.LENGTH_SHORT).show();}
  });sideRow(p,"Batal",false,()->{d.dismiss();returnTo.run();});sideShow(d);
 }

 // Shared original reading-title divider, also used by Nota Sampingan.
 void drawTitleDiamonds(android.graphics.Canvas canvas,android.graphics.Paint ink,float left,float right,float y){
  float density=getResources().getDisplayMetrics().density,center=(left+right)/2f,gap=21*density;
  if(right-left<2*gap)return;
  ink.setStrokeWidth(density);ink.setColor(0xffafc1b6);
  canvas.drawLine(left,y,center-gap,y,ink);canvas.drawLine(center+gap,y,right,y,ink);
  ink.setColor(0xffffffff);
  canvas.drawLine(left,y+density,center-gap,y+density,ink);canvas.drawLine(center+gap,y+density,right,y+density,ink);
  for(int i=-1;i<=1;i++){float x=center+i*12*density,size=(i==0?5f:2.5f)*density;
   android.graphics.Path diamond=new android.graphics.Path();diamond.moveTo(x,y-size);diamond.lineTo(x+size,y);diamond.lineTo(x,y+size);diamond.lineTo(x-size,y);diamond.close();
   ink.setColor(i==0?0xff216e4e:0xfffd8c73);canvas.drawPath(diamond,ink);
  }
 }

 // Global Hawasyi index: transient references to the existing marginal-note JSON.
 static class GlobalSideEntry{
  final SideRef ref;final String title,bookTitle,blockTitle,scopeTitle,search;final boolean pinned,archived;
  GlobalSideEntry(SideRef ref,String title,String bookTitle,String blockTitle,String scopeTitle,String search,boolean pinned,boolean archived){this.ref=ref;this.title=title;this.bookTitle=bookTitle;this.blockTitle=blockTitle;this.scopeTitle=scopeTitle;this.search=search;this.pinned=pinned;this.archived=archived;}
  String source(){return bookTitle+" · "+blockTitle+(scopeTitle.isEmpty()?"":" · "+scopeTitle)+(archived?" (Arkib)":"");}
 }
 final HashMap<String,InteractiveIndexEntry> sideScopeIndexTargets=new HashMap<>();
 SideRef globalSideJump;
 String globalSideSearchText(String s){return normalizeCompareText(s.replaceAll("<[^>]+>"," ").replaceAll("\\s+"," ")).trim();}
 ArrayList<GlobalSideEntry> globalSideEntries(){
  ArrayList<GlobalSideEntry> found=new ArrayList<>();ArrayList<String> books=new ArrayList<>();
  for(String key:prefs.getAll().keySet())if(key.startsWith("m_")&&prefs.getBoolean("matan_scroll_"+key,false)&&!prefs.getBoolean("deleted_"+key,false))books.add(key);
  Collections.sort(books,(a,b)->prefs.getString("title_"+a,a).compareToIgnoreCase(prefs.getString("title_"+b,b)));
  for(String book:books){
   String bookTitle=prefs.getString("scroll_title_"+book,prefs.getString("title_"+book,"Kitab"));org.json.JSONArray blocks=matanEntries(book);
   for(int p=0;p<blocks.length();p++){org.json.JSONObject block=blocks.optJSONObject(p);if(block==null)continue;
    String blockId=block.optString("side_block_id");if(blockId.isEmpty())continue;
    String blockTitle=block.optString("title").trim();if(blockTitle.isEmpty())blockTitle="Matan "+(p+1);
    org.json.JSONArray notes=sideNotes(block),meta=sideSectionMeta(block);
    for(int n=0;n<notes.length();n++){org.json.JSONObject note=notes.optJSONObject(n);if(note==null)continue;String id=note.optString("id");if(id.isEmpty())continue;
     String scope=note.optString("scope","");org.json.JSONObject section=scope.isEmpty()?null:meta.optJSONObject(sideIndex(meta,"id",scope));
     boolean archived=!scope.isEmpty()&&(section==null||!section.optBoolean("active",true));
     String scopeTitle=scope.isEmpty()?"":section==null?"Subtopik":section.optString("title","Subtopik");
     String title=note.optString("title","Tanpa tajuk");
     String search=globalSideSearchText(title+" "+bookTitle+" "+blockTitle+" "+scopeTitle+" "+note.optString("text")+(archived?" Arkib":""));
     found.add(new GlobalSideEntry(new SideRef(book,blockId,id,scope),title,bookTitle,blockTitle,scopeTitle,search,note.optBoolean("pinned"),archived));
    }
   }
  }
  return found;
 }

 // A single undirected edge links two stable posting keys.
 final String crossLinkStore="dinnote_cross_links_v1";
 static class CrossVisit{
  final String from,to;final int pos,y,width;final boolean section;final HashSet<Integer> expanded;
  CrossVisit(String from,String to,int pos,int y,int width,boolean section,HashSet<Integer> expanded){this.from=from;this.to=to;this.pos=pos;this.y=y;this.width=width;this.section=section;this.expanded=expanded;}
 }
 final java.util.ArrayDeque<CrossVisit> crossVisits=new java.util.ArrayDeque<>();
 CrossVisit crossRestore;
 boolean crossEligible(String key){
  if(key==null||!(key.startsWith("n_")||key.startsWith("m_"))||!prefs.contains(key)||prefs.getBoolean("deleted_"+key,false)||!prefs.contains("title_"+key))return false;
  if(isTafsirBook(key)||isTafsirVerseKey(key)||prefs.contains("pdf_original_"+key))return false;
  return !isMatanBook(key)||prefs.getBoolean("matan_scroll_"+key,false);
 }
 String crossTitle(String key){return prefs.getString("scroll_title_"+key,prefs.getString("title_"+key,"Tanpa tajuk"));}
 String crossType(String key){return key.startsWith("m_")?"Maktabah":"Nota";}
 org.json.JSONArray crossEdges(){try{return new org.json.JSONArray(prefs.getString(crossLinkStore,"[]"));}catch(Exception e){return new org.json.JSONArray();}}
 ArrayList<String> crossPartners(String key){
  ArrayList<String> out=new ArrayList<>();org.json.JSONArray edges=crossEdges();
  for(int i=0;i<edges.length();i++){org.json.JSONObject edge=edges.optJSONObject(i);if(edge==null)continue;String a=edge.optString("a"),b=edge.optString("b");String other=key.equals(a)?b:key.equals(b)?a:"";if(!other.isEmpty()&&!key.equals(other)&&!out.contains(other))out.add(other);}
  Collections.sort(out,(a,b)->crossTitle(a).compareToIgnoreCase(crossTitle(b)));return out;
 }
 boolean crossChange(String a,String b,boolean add){
  if(a.equals(b)||!crossEligible(a)||(add&&!crossEligible(b)))return false;
  try{
   org.json.JSONArray old=crossEdges(),next=new org.json.JSONArray();boolean exists=false;
   for(int i=0;i<old.length();i++){org.json.JSONObject edge=old.optJSONObject(i);if(edge==null)continue;String x=edge.optString("a"),y=edge.optString("b");boolean same=(a.equals(x)&&b.equals(y))||(a.equals(y)&&b.equals(x));if(same){exists=true;if(!add)continue;}next.put(edge);}
   if(add&&!exists)next.put(new org.json.JSONObject().put("a",a).put("b",b));
   if(prefs.edit().putString(crossLinkStore,next.toString()).commit())return true;
  }catch(org.json.JSONException ignored){}
  Toast.makeText(this,"Simpan pautan gagal",Toast.LENGTH_SHORT).show();return false;
 }
 void crossOpen(String from,String to){
  if(!crossEligible(to)){Toast.makeText(this,"Sumber tidak tersedia",Toast.LENGTH_SHORT).show();return;}
  boolean book=prefs.getBoolean("matan_scroll_"+from,false);int pos=book?prefs.getInt("matan_last_"+from,0):0;
  ScrollView scroll=book&&from.equals(sideBookKey)?sideBookScroll:readerScroll;
  int y=scroll==null?0:scroll.getScrollY(),width=scroll==null?0:scroll.getWidth();
  if(!book&&from.equals(selected))saveReaderPosition(from);
  crossVisits.push(new CrossVisit(from,to,pos,y,width,sectionOpen,book?new HashSet<>(sideBookExpanded):new HashSet<Integer>()));
  if(crossVisits.size()>30)crossVisits.removeLast();
  crossRestore=null;tafsirPageActive=false;tafsirPageBack=null;selected=null;readerScroll=null;
  maktabah=to.startsWith("m_");sectionOpen=true;
  if(prefs.getBoolean("matan_scroll_"+to,false))showMatanBook(to,prefs.getInt("matan_last_"+to,0));else resumeReading(to);
 }
 boolean crossBack(String current){
  if(current==null||crossVisits.isEmpty()||!current.equals(crossVisits.peek().to))return false;
  CrossVisit visit=crossVisits.pop();
  if(!crossEligible(visit.from)){crossVisits.clear();Toast.makeText(this,"Sumber asal tidak tersedia",Toast.LENGTH_SHORT).show();return false;}
  if(current.equals(selected))saveReaderPosition(current);
  tafsirPageActive=false;tafsirPageBack=null;selected=null;readerScroll=null;
  maktabah=visit.from.startsWith("m_");sectionOpen=visit.section;
  if(prefs.getBoolean("matan_scroll_"+visit.from,false)){crossRestore=visit;showMatanBook(visit.from,visit.pos);}
  else {crossRestore=null;prefs.edit().putInt("reading_scroll_"+visit.from,visit.y).remove("reading_progress_permille_"+visit.from).apply();resumeReading(visit.from);}
  return true;
 }
 void showCrossLinks(String key){
  if(!crossEligible(key)){Toast.makeText(this,"Pautan belum tersedia untuk format ini",Toast.LENGTH_SHORT).show();return;}
  LinearLayout panel=sidePanel("Pautan Ilmu",crossTitle(key));Dialog dialog=sideDialog(panel);
  sideRow(panel,"＋  Tambah Pautan",false,()->{dialog.dismiss();chooseCrossLink(key);});
  ArrayList<String> links=crossPartners(key);
  if(links.isEmpty()){TextView empty=text("Belum ada pautan.",13);empty.setTextColor(0xff68766d);panel.addView(empty);}
  for(String other:links){
   boolean available=crossEligible(other);
   TextView row=sideRow(panel,(available?crossType(other)+" · "+crossTitle(other):"Sumber tidak tersedia")+"  ›",false,()->{if(crossEligible(other)){dialog.dismiss();crossOpen(key,other);}else Toast.makeText(this,"Sumber mungkin telah dipadam",Toast.LENGTH_SHORT).show();});
   row.setOnLongClickListener(v->{new AlertDialog.Builder(this).setTitle("Buang pautan?").setMessage("Pautan dua hala sahaja dibuang. Nota dan kitab tidak dipadam.").setNegativeButton("Batal",null).setPositiveButton("Buang",(d,w)->{if(crossChange(key,other,false)){dialog.dismiss();showCrossLinks(key);}}).show();return true;});
  }
  if(!links.isEmpty()){TextView hint=text("Tekan lama untuk buang pautan.",11);hint.setTextColor(0xff68766d);hint.setPadding(dp(5),dp(4),dp(5),0);panel.addView(hint);}
  sideShow(dialog);
 }
 void chooseCrossLink(String key){
  ArrayList<String> candidates=new ArrayList<>(),visible=new ArrayList<>();HashSet<String> linked=new HashSet<>(crossPartners(key));
  for(String other:prefs.getAll().keySet())if(!key.equals(other)&&crossEligible(other)&&!linked.contains(other))candidates.add(other);
  Collections.sort(candidates,(a,b)->crossTitle(a).compareToIgnoreCase(crossTitle(b)));
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(10),dp(8),dp(10),dp(8));
  TextView title=text("Tambah Pautan Ilmu",17);title.setTypeface(null,android.graphics.Typeface.BOLD);title.setPadding(dp(5),dp(5),dp(5),dp(5));panel.addView(title);
  EditText search=new EditText(this);search.setSingleLine(true);search.setTextSize(14);search.setHint("Cari tajuk Nota atau Kitab…");search.setBackground(floatingActionItem(false));search.setPadding(dp(10),dp(5),dp(10),dp(5));panel.addView(search,new LinearLayout.LayoutParams(-1,dp(40)));
  TextView count=text("",12);count.setPadding(dp(5),dp(5),dp(5),dp(3));panel.addView(count);
  ListView list=new ListView(this);list.setDivider(null);panel.addView(list,new LinearLayout.LayoutParams(-1,Math.min(dp(420),Math.round(getResources().getDisplayMetrics().heightPixels*0.48f))));
  Dialog dialog=new Dialog(this);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);dialog.setContentView(panel);dialog.setCanceledOnTouchOutside(true);
  BaseAdapter adapter=new BaseAdapter(){
   public int getCount(){return visible.size();}public Object getItem(int pos){return visible.get(pos);}public long getItemId(int pos){return pos;}
   public View getView(int pos,View old,android.view.ViewGroup parent){String other=visible.get(pos);TextView row=text(crossType(other)+" · "+crossTitle(other)+"  ›",14);row.setTextColor(0xff216e4e);row.setPadding(dp(10),dp(8),dp(10),dp(8));row.setMinimumHeight(dp(42));row.setBackground(floatingActionItem(false));return row;}
  };list.setAdapter(adapter);
  Runnable render=()->{visible.clear();String q=normalizeCompareText(search.getText().toString()).trim();for(String other:candidates)if(normalizeCompareText(crossTitle(other)+" "+crossType(other)).contains(q))visible.add(other);count.setText(visible.size()+" pilihan");adapter.notifyDataSetChanged();};
  search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int b,int n){}public void onTextChanged(CharSequence s,int a,int b,int n){render.run();}public void afterTextChanged(Editable e){}});
  list.setOnItemClickListener((parent,v,pos,id)->{String other=visible.get(pos);if(crossChange(key,other,true)){android.view.inputmethod.InputMethodManager imm=(android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);if(imm!=null)imm.hideSoftInputFromWindow(search.getWindowToken(),0);dialog.dismiss();showCrossLinks(key);}});
  sideRow(panel,"Kembali",false,()->{dialog.dismiss();showCrossLinks(key);});panel.setFocusableInTouchMode(true);panel.requestFocus();render.run();dialog.show();Window w=dialog.getWindow();if(w!=null){styleFloatingActionWindow(w);w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN|WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);w.setLayout(Math.min(getResources().getDisplayMetrics().widthPixels-dp(24),dp(440)),-2);}
 }
 void showGlobalSideIndex(String initialQuery){
  ArrayList<GlobalSideEntry> all=globalSideEntries();ArrayList<GlobalSideEntry> visible=new ArrayList<>();
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(10),dp(8),dp(10),dp(8));
  LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);panel.addView(header);
  TextView heading=text("Nota Sampingan",17);heading.setPadding(dp(5),dp(4),0,dp(4));heading.setTypeface(null,android.graphics.Typeface.BOLD);header.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
  TextView arabic=text("الحَوَاشِي",15);arabic.setPadding(dp(4),0,dp(5),0);arabic.setTextColor(0xff68766d);header.addView(arabic);
  View rule=new View(this){final android.graphics.Paint ink=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);@Override protected void onDraw(android.graphics.Canvas canvas){drawTitleDiamonds(canvas,ink,dp(4),getWidth()-dp(4),getHeight()/2f);}};panel.addView(rule,new LinearLayout.LayoutParams(-1,dp(15)));
  EditText search=new EditText(this);search.setSingleLine(true);search.setTextSize(14);search.setHint("Cari catatan atau kitab…");search.setPadding(dp(10),dp(5),dp(10),dp(5));search.setBackground(floatingActionItem(false));panel.addView(search,new LinearLayout.LayoutParams(-1,dp(40)));
  TextView info=text("",12);info.setTextColor(0xff68766d);info.setPadding(dp(5),dp(5),dp(5),dp(3));panel.addView(info);
  ListView list=new ListView(this);list.setDivider(null);list.setCacheColorHint(Color.TRANSPARENT);list.setPadding(0,dp(2),0,0);
  int height=Math.min(dp(470),Math.round(getResources().getDisplayMetrics().heightPixels*0.48f));panel.addView(list,new LinearLayout.LayoutParams(-1,height));
  Dialog dialog=new Dialog(this);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);dialog.setContentView(panel);dialog.setCanceledOnTouchOutside(true);
  BaseAdapter adapter=new BaseAdapter(){
   public int getCount(){return visible.size();}public Object getItem(int position){return visible.get(position);}public long getItemId(int position){return position;}
   public View getView(int position,View convert,android.view.ViewGroup parent){
    GlobalSideEntry entry=visible.get(position);
    LinearLayout row=new LinearLayout(MainActivity.this);row.setOrientation(1);row.setPadding(0,0,0,dp(4));
    LinearLayout card=new LinearLayout(MainActivity.this);card.setGravity(Gravity.CENTER_VERTICAL);card.setPadding(dp(8),dp(6),dp(6),dp(6));card.setBackground(floatingActionItem(false));row.addView(card,new LinearLayout.LayoutParams(-1,-2));
    LinearLayout labels=new LinearLayout(MainActivity.this);labels.setOrientation(1);card.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
    TextView title=text((entry.pinned?"📌  ":"")+entry.title,15);title.setTypeface(null,android.graphics.Typeface.BOLD);title.setPadding(0,0,0,dp(2));labels.addView(title);
    TextView source=text(entry.source(),11);source.setTextColor(0xff68766d);source.setPadding(0,0,0,0);labels.addView(source);
    TextView arrow=text("›",20);arrow.setGravity(Gravity.CENTER);arrow.setPadding(0,0,0,0);card.addView(arrow,new LinearLayout.LayoutParams(dp(25),-2));
    row.setLayoutParams(new AbsListView.LayoutParams(-1,-2));return row;
   }
  };list.setAdapter(adapter);
  Runnable render=()->{visible.clear();String q=globalSideSearchText(search.getText().toString());String[] terms=q.isEmpty()?new String[0]:q.split(" ");
   for(GlobalSideEntry entry:all){boolean match=true;for(String term:terms)if(!entry.search.contains(term)){match=false;break;}if(match)visible.add(entry);}
   HashSet<String> matchedBooks=new HashSet<>();for(GlobalSideEntry entry:visible)matchedBooks.add(entry.ref.book);
   info.setText(visible.size()+" catatan · "+matchedBooks.size()+" kitab"+(visible.isEmpty()?" · Tiada hasil":""));adapter.notifyDataSetChanged();list.setSelection(0);
  };
  list.setOnItemClickListener((parent,v,pos,id)->{GlobalSideEntry entry=visible.get(pos);String query=search.getText().toString();
   if(sideRecord(entry.ref)==null){dialog.dismiss();showGlobalSideIndex(query);return;}
   android.view.inputmethod.InputMethodManager imm=(android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);if(imm!=null)imm.hideSoftInputFromWindow(search.getWindowToken(),0);dialog.dismiss();
   sideRead(entry.ref,()->refreshSideBookIndicators(entry.ref.book),()->showGlobalSideIndex(query),()->openGlobalSideSource(entry.ref,query));
  });
  search.setText(initialQuery==null?"":initialQuery);search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){render.run();}public void afterTextChanged(Editable e){}});
  panel.setFocusableInTouchMode(true);panel.requestFocus();render.run();dialog.show();Window w=dialog.getWindow();if(w!=null){styleFloatingActionWindow(w);w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN|WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);w.setLayout(Math.min(getResources().getDisplayMetrics().widthPixels-dp(24),dp(460)),-2);}
 }
 void openGlobalSideSource(SideRef ref,String query){
  if(!prefs.contains(ref.book)||prefs.getBoolean("deleted_"+ref.book,false)){Toast.makeText(this,"Kitab sumber tidak dijumpai",Toast.LENGTH_SHORT).show();showGlobalSideIndex(query);return;}
  int pos=sideIndex(matanEntries(ref.book),"side_block_id",ref.block);
  if(pos<0){Toast.makeText(this,"Matan sumber tidak dijumpai",Toast.LENGTH_SHORT).show();showGlobalSideIndex(query);return;}
  globalSideJump=ref;showMatanBook(ref.book,pos);
  tafsirPageBack=()->{tafsirPageActive=false;tafsirPageBack=null;openSection(true);showGlobalSideIndex(query);};
 }
 void sideRead(SideRef ref,Runnable refresh){sideRead(ref,refresh,null,null);}
 void sideRead(SideRef ref,Runnable refresh,Runnable backTo,Runnable openSource){
  org.json.JSONObject item=sideRecord(ref);if(item==null)return;String value=item.optString("text");
  LinearLayout p=sidePanel(item.optString("title","Nota Sampingan"),"");
  String before=collectionSource;collectionSource=ref.book;try{renderBoxReading(p,value,16,sideEditorKey(ref));}finally{collectionSource=before;}
  if(value.trim().isEmpty())p.addView(text("Belum ada kandungan.",13));
  Dialog d=sideDialog(p);
  View title=p.getChildAt(0);p.removeViewAt(0);
  LinearLayout heading=new LinearLayout(this);heading.setGravity(Gravity.CENTER_VERTICAL);p.addView(heading,0,new LinearLayout.LayoutParams(-1,-2));
  TextView back=text("‹",23);back.setGravity(Gravity.CENTER);back.setPadding(0,0,0,0);back.setTextColor(0xff216e4e);back.setContentDescription("Kembali ke senarai Nota Sampingan");back.setBackground(floatingActionItem(false));heading.addView(back,new LinearLayout.LayoutParams(dp(36),dp(36)));applyTouchFeedback(back);back.setOnClickListener(v->{d.dismiss();if(backTo!=null)backTo.run();else sideOpen(ref.book,ref.block,ref.scope,refresh);});
  heading.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  final long[] titleTap={0};title.setContentDescription(item.optString("title","Nota Sampingan")+", ketik dua kali untuk tukar tajuk");title.setOnClickListener(v->{long now=android.os.SystemClock.uptimeMillis();if(titleTap[0]>0&&now-titleTap[0]<=android.view.ViewConfiguration.getDoubleTapTimeout()){titleTap[0]=0;sideName(ref.book,ref.block,ref.note,ref.scope,refresh,()->{org.json.JSONObject updated=sideRecord(ref);if(updated!=null&&title instanceof TextView){String newTitle=updated.optString("title","Nota Sampingan");((TextView)title).setText(newTitle);title.setContentDescription(newTitle+", ketik dua kali untuk tukar tajuk");}});}else titleTap[0]=now;});
  TextView sideLabel=text("الحَوَاشِي",12);sideLabel.setTextColor(0xff68766d);sideLabel.setGravity(Gravity.CENTER_VERTICAL);sideLabel.setPadding(dp(4),0,dp(4),0);heading.addView(sideLabel,new LinearLayout.LayoutParams(-2,-2));
  View divider=new View(this){final android.graphics.Paint ink=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);@Override protected void onDraw(android.graphics.Canvas canvas){super.onDraw(canvas);drawTitleDiamonds(canvas,ink,dp(4),getWidth()-dp(4),getHeight()/2f);}};
  p.addView(divider,1,new LinearLayout.LayoutParams(-1,dp(15)));
  LinearLayout footer=new LinearLayout(this);footer.setGravity(Gravity.CENTER_VERTICAL);p.addView(footer,new LinearLayout.LayoutParams(-1,-2));
  TextView edit=sideRow(footer,"✎  Edit",false,()->{d.dismiss();editSide(ref);});
  TextView copy=sideRow(footer,"Salin ke MyNote",false,()->{if(!value.trim().isEmpty())collectionAddFormatted(ref.book,value,true);});
  LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(0,-2,1);ep.rightMargin=dp(4);edit.setLayoutParams(ep);
  copy.setLayoutParams(new LinearLayout.LayoutParams(0,-2,2));
  for(TextView button:new TextView[]{edit,copy}){button.setGravity(Gravity.CENTER);button.setPadding(dp(4),dp(4),dp(4),dp(4));button.setMinHeight(dp(36));}
  if(openSource!=null){TextView source=sideRow(p,"↗  Buka Sumber",false,()->{d.dismiss();openSource.run();});source.setGravity(Gravity.CENTER);source.setMinHeight(dp(36));}
  sideShow(d);
 }
 void sideActions(SideRef ref,Runnable refresh){
  org.json.JSONObject item=sideRecord(ref);if(item==null)return;LinearLayout p=sidePanel(item.optString("title","Nota Sampingan"),"");Dialog d=sideDialog(p);
  sideRow(p,"Edit",false,()->{d.dismiss();editSide(ref);});sideRow(p,"Tukar nama",false,()->{d.dismiss();sideName(ref.book,ref.block,ref.note,ref.scope,refresh);});
  sideRow(p,item.optBoolean("pinned")?"Nyahsemat":"Semat",false,()->{d.dismiss();sideChange(ref,0,refresh);});sideRow(p,"Naik",false,()->{d.dismiss();sideChange(ref,-1,refresh);});sideRow(p,"Turun",false,()->{d.dismiss();sideChange(ref,1,refresh);});
  sideRow(p,"Padam",true,()->{d.dismiss();AlertDialog confirm=new AlertDialog.Builder(this).setMessage("Padam nota sampingan ini sahaja?").setNegativeButton("Batal",(a,b)->sideOpen(ref.book,ref.block,ref.scope,refresh)).setPositiveButton("Padam",(a,b)->sideChange(ref,2,refresh)).show();styleFloatingActionWindow(confirm.getWindow());});
  sideRow(p,"Kembali",false,()->{d.dismiss();sideOpen(ref.book,ref.block,ref.scope,refresh);});sideShow(d);
 }
 void sideChange(SideRef ref,int action,Runnable refresh){
  org.json.JSONArray a=matanEntries(ref.book);org.json.JSONObject block=a.optJSONObject(sideIndex(a,"side_block_id",ref.block));org.json.JSONArray n=sideNotes(block);int i=sideIndex(n,"id",ref.note);org.json.JSONObject item=n.optJSONObject(i);if(item==null)return;
  try{if(action==0)item.put("pinned",!item.optBoolean("pinned"));else if(action==2)n.remove(i);else{int j=i+action;while(j>=0&&j<n.length()&&n.optJSONObject(j)!=null&&(n.optJSONObject(j).optBoolean("pinned")!=item.optBoolean("pinned")||!ref.scope.equals(n.optJSONObject(j).optString("scope",""))))j+=action;if(j>=0&&j<n.length()){Object other=n.get(j);n.put(i,other);n.put(j,item);}}block.put("side_notes",n);if(sideSave(ref.book,a)){refresh.run();if(action==2)refreshSideBookIndicators(ref.book);}sideOpen(ref.book,ref.block,ref.scope,refresh);}catch(org.json.JSONException e){Toast.makeText(this,"Simpan gagal",Toast.LENGTH_SHORT).show();}
 }
 class ScrollSectionBottomPadding implements android.text.style.LineHeightSpan {
 @Override public void chooseHeight(CharSequence t,int start,int end,int sv,int v,android.graphics.Paint.FontMetricsInt fm){
 if(!(t instanceof android.text.Spanned))return;
 int at=((android.text.Spanned)t).getSpanEnd(this);
 if(start<at&&end>=at){fm.descent+=dp(2);fm.bottom=Math.max(fm.bottom,fm.descent);}
 }
 }
 void compactScrollMatanEdges(LinearLayout body){
 if(body.getChildCount()==0)return;
 View first=body.getChildAt(0),last=body.getChildAt(body.getChildCount()-1);
 for(View child:new View[]{first,last}){if(child.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams){android.view.ViewGroup.MarginLayoutParams lp=(android.view.ViewGroup.MarginLayoutParams)child.getLayoutParams();if(child==first)lp.topMargin=0;if(child==last)lp.bottomMargin=0;child.setLayoutParams(lp);}if(child instanceof TextView){TextView tv=(TextView)child;tv.setPadding(tv.getPaddingLeft(),child==first?0:tv.getPaddingTop(),tv.getPaddingRight(),child==last?0:tv.getPaddingBottom());if(child==last){CharSequence value=tv.getText();int end=value.length();while(end>0&&(value.charAt(end-1)=='\n'||value.charAt(end-1)=='\r'||value.charAt(end-1)=='\u2063'))end--;android.text.SpannableStringBuilder padded=new android.text.SpannableStringBuilder(value.subSequence(0,end));for(ReadingSectionFrame frame:padded.getSpans(0,padded.length(),ReadingSectionFrame.class)){int a=padded.getSpanStart(frame),b=padded.getSpanEnd(frame);if(b>a)padded.setSpan(new ScrollSectionBottomPadding(),b-1,b,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE | (255 << android.text.Spanned.SPAN_PRIORITY_SHIFT));}tv.setText(padded);}}}
 }
 void scrollMatanMenu(String[] labels,String[] icons,java.util.function.IntConsumer callback){LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(12),dp(12),dp(12),dp(12));AlertDialog dialog=new AlertDialog.Builder(this).setView(panel).create();LinearLayout row=null;for(int i=0;i<labels.length;i++){if(i%2==0){row=new LinearLayout(this);LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.bottomMargin=dp(6);panel.addView(row,rp);}final int choice=i;boolean danger=labels[i].equals("Padam");TextView tile=blockActionTile(icons[i],labels[i],danger?0xfffbefed:0xffedf4ef,danger?0xffd8b6b0:0xffaec8b9,danger?0xffb34b40:0xff216e4e);tile.setTextSize(12);tile.setPadding(dp(3),0,dp(3),0);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(60),1);lp.setMargins(dp(3),0,dp(3),0);row.addView(tile,lp);tile.setOnClickListener(v->{dialog.dismiss();callback.accept(choice);});}dialog.show();}
 void insertScrollMatan(String key,int position){org.json.JSONArray old=matanEntries(key),next=new org.json.JSONArray();int pos=Math.max(0,Math.min(position,old.length()));for(int i=0;i<=old.length();i++){if(i==pos)next.put(new org.json.JSONObject());if(i<old.length())next.put(old.opt(i));}if(prefs.edit().putString(key,next.toString()).commit())editScrollMatan(key,pos,false);}
 void chooseScrollMatanBoard(String key,int index){
  ArrayList<String> destinations=new ArrayList<>();destinations.add("Tanpa kategori");
  String current=prefs.getString("cat_"+key,"Kitab-Kitab");
  for(String raw:prefs.getString("categories_m","").split("\\|")){String cat=raw.trim();if(!cat.isEmpty()&&!cat.equals("Semua")&&!destinations.contains(cat))destinations.add(cat);}
  if(!destinations.contains("Kitab-Kitab"))destinations.add("Kitab-Kitab");
  new AlertDialog.Builder(this).setTitle("Pindah Kitab Interaktif ke Board").setSingleChoiceItems(destinations.toArray(new String[0]),destinations.indexOf(current),(d,w)->{
   String target=destinations.get(w);d.dismiss();if(target.equals(current))return;
   new AlertDialog.Builder(this).setMessage("Pindah keseluruhan Kitab Interaktif ke "+target+"?").setNegativeButton("Batal",null).setPositiveButton("Pindah",(a,b)->{
    if(!prefs.contains(key)||prefs.getBoolean("deleted_"+key,false))return;
    if(prefs.edit().putString("cat_"+key,target).commit()){Toast.makeText(this,"Kitab Interaktif dipindahkan ke "+target,Toast.LENGTH_SHORT).show();showMatanBook(key,index);}else Toast.makeText(this,"Gagal menyimpan pemindahan",Toast.LENGTH_LONG).show();
   }).show();
  }).setNegativeButton("Batal",null).show();
 }
 void showScrollMatan(String key,int index){
 final SideRef reopen=sideReturn!=null&&key.equals(sideReturn.book)?sideReturn:null;sideReturn=null;
 final SideRef sourceJump=globalSideJump!=null&&key.equals(globalSideJump.book)?globalSideJump:null;globalSideJump=null;
 final CrossVisit returnCross=crossRestore!=null&&key.equals(crossRestore.from)?crossRestore:null;crossRestore=null;
 final int restoreY=sideReturnY,restoreWidth=sideReturnWidth;sideBookExpanded.clear();sideBookRefreshers.clear();interactiveIndex.clear();interactiveExpand.clear();sideScopeIndexTargets.clear();if(reopen!=null)sideBookExpanded.addAll(sideReturnExpanded);if(returnCross!=null)sideBookExpanded.addAll(returnCross.expanded);sideReturnExpanded.clear();
 stopAutoReading();editor=null;selected=null;readerScroll=null;base("Maktabah");tafsirPageActive=true;tafsirPageBack=()->leaveMatanIndex();
 org.json.JSONArray entries=matanEntries(key);
 if(sourceJump!=null&&!sourceJump.scope.isEmpty()){org.json.JSONObject block=entries.optJSONObject(index);if(block!=null){org.json.JSONArray meta=sideSectionMeta(block);org.json.JSONObject section=meta.optJSONObject(sideIndex(meta,"id",sourceJump.scope));if(section!=null&&section.optBoolean("active",true)&&"detail".equals(section.optString("field")))sideBookExpanded.add(index);}}
 String savedTitle=prefs.getString("scroll_title_"+key,"").trim();
 if(savedTitle.isEmpty()||savedTitle.equals("Tajuk")||savedTitle.equals("Matan baharu")||savedTitle.equals("Kitab Interaktif baharu")){
  String existing=prefs.getString("title_"+key,"").trim();
  if(existing.isEmpty()||existing.equals("Matan baharu")||existing.equals("Kitab Interaktif baharu")||existing.equals("Tajuk")){
   org.json.JSONObject first=entries.optJSONObject(0);String candidate=first==null?"":first.optString("title").trim();
   if(!candidate.isEmpty()){prefs.edit().putString("scroll_title_"+key,candidate).putString("title_"+key,candidate).apply();savedTitle=candidate;}
  }else{prefs.edit().putString("scroll_title_"+key,existing).apply();savedTitle=existing;}
 }
 if(!savedTitle.isEmpty()&&!savedTitle.equals("Tajuk")&&!savedTitle.equals(prefs.getString("title_"+key,"")))prefs.edit().putString("title_"+key,savedTitle).apply();
 int opened=Math.max(0,Math.min(index,entries.length()-1));
 if(entries.length()>0){prefs.edit().putInt("matan_last_"+key,opened).apply();recordMatanRead(key,opened,entries.optJSONObject(opened),0);}
 LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(8),dp(4),dp(8),dp(5));root.addView(bar);
 View left=new View(this);left.setBackgroundColor(0xffb6c8bc);bar.addView(left,new LinearLayout.LayoutParams(0,dp(1),1));
 TextView heading=text(prefs.getString("scroll_title_"+key,prefs.getString("title_"+key,"Tajuk")),14);heading.setTextColor(0xff216e4e);heading.setGravity(Gravity.CENTER);heading.setPadding(dp(12),dp(5),dp(12),dp(5));heading.setBackground(rounded(0xfff6f9f3,0xffb6c8bc,8));bar.addView(heading);
 View right=new View(this);right.setBackgroundColor(0xffb6c8bc);bar.addView(right,new LinearLayout.LayoutParams(0,dp(1),1));
 TextView indexButton=text("☷",21);indexButton.setGravity(Gravity.CENTER);indexButton.setPadding(0,0,0,0);indexButton.setContentDescription("Indeks Pintar Kitab");indexButton.setBackground(floatingActionItem(false));LinearLayout.LayoutParams indexParams=new LinearLayout.LayoutParams(dp(34),dp(32));indexParams.leftMargin=dp(5);bar.addView(indexButton,indexParams);applyTouchFeedback(indexButton);indexButton.setOnClickListener(v->showInteractiveIndex(key));
 TextView crossButton=text("↔",19);crossButton.setGravity(Gravity.CENTER);crossButton.setPadding(0,0,0,0);crossButton.setContentDescription("Pautan Ilmu");crossButton.setBackground(floatingActionItem(false));LinearLayout.LayoutParams crossParams=new LinearLayout.LayoutParams(dp(34),dp(32));crossParams.leftMargin=dp(3);bar.addView(crossButton,crossParams);applyTouchFeedback(crossButton);crossButton.setOnClickListener(v->showCrossLinks(key));
 final long[] titleTap={0};heading.setOnClickListener(v->{long now=android.os.SystemClock.uptimeMillis();if(titleTap[0]>0&&now-titleTap[0]<android.view.ViewConfiguration.getDoubleTapTimeout()){titleTap[0]=0;EditText name=new EditText(this);name.setSingleLine(true);name.setText(heading.getText());new AlertDialog.Builder(this).setTitle("Tukar nama tajuk").setView(name).setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,k)->{String value=name.getText().toString().trim();prefs.edit().putString("scroll_title_"+key,value.isEmpty()?"Tajuk":value).putString("title_"+key,value.isEmpty()?"Tajuk":value).apply();showMatanBook(key,index);}).show();}else titleTap[0]=now;});
 // Fixed boundary between the kitab header and scrolling content.
 View headerDivider=new View(this);headerDivider.setBackgroundColor(0xffb6c8bc);root.addView(headerDivider,new LinearLayout.LayoutParams(-1,dp(1)));
 ScrollView scroll=new ScrollView(this);sideBookScroll=scroll;sideBookKey=key;root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout list=new LinearLayout(this);list.setOrientation(1);list.setPadding(dp(8),0,dp(8),dp(12));scroll.addView(list);
 if(entries.length()==0){action("+ Tambah matan",list,()->insertScrollMatan(key,0));return;}
 java.util.ArrayList<View> cards=new java.util.ArrayList<>();
 for(int i=0;i<entries.length();i++){final int pos=i;org.json.JSONObject item=entries.optJSONObject(i);if(item==null)continue;boolean green=i%2==0;final Runnable[] sideRefresh={()->{}};LinearLayout card=new SideSwipe(true,()->sideOpenAt(key,pos,sideRefresh[0]));card.setOrientation(1);card.setPadding(dp(5),dp(3),dp(5),dp(3));card.setBackground(homeSectionGlow(false,new int[]{0xfffcfdfa},10));cards.add(card);String indexTitle=item.optString("title").trim();if(indexTitle.isEmpty())indexTitle="Matan "+(pos+1);addInteractiveIndex(pos,indexTitle,indexTitle,false,false,card);
 LinearLayout tools=new LinearLayout(this);tools.setGravity(Gravity.CENTER_VERTICAL);tools.setPadding(dp(4),0,dp(2),0);card.addView(tools);TextView serial=text(String.format(java.util.Locale.US,"%02d",i+1),20);serial.setTypeface(serial.getTypeface(),android.graphics.Typeface.BOLD);serial.setTextColor(green?0xff47745d:0xff92743b);serial.setPadding(0,0,dp(6),0);tools.addView(serial);TextView title=text(item.optString("title").trim().isEmpty()?"+ Tajuk":item.optString("title"),12);title.setTextColor(item.optString("title").trim().isEmpty()?0xffa0aaa3:0xff748078);title.setMinHeight(dp(32));title.setGravity(Gravity.CENTER_VERTICAL);tools.addView(title,new LinearLayout.LayoutParams(0,-2,1));
 TextView sideBadge=text("",11);sideBadge.setGravity(Gravity.CENTER);sideBadge.setTextColor(0xff47745d);sideBadge.setPadding(0,0,0,0);sideBadge.setBackground(floatingActionItem(false));tools.addView(sideBadge,new LinearLayout.LayoutParams(dp(32),dp(26)));sideRefresh[0]=()->{int count=sideTotalCount(matanEntries(key).optJSONObject(pos));sideBadge.setText(count==0?"＋":"☷ "+count);sideBadge.setContentDescription("Jumlah Nota Sampingan, "+count+" catatan");};sideRefresh[0].run();sideBookRefreshers.add(sideRefresh[0]);sideBadge.setOnClickListener(v->sideOpenAt(key,pos,sideRefresh[0]));
 final long[] itemTitleTap={0};title.setOnClickListener(v->{long now=android.os.SystemClock.uptimeMillis();if(itemTitleTap[0]>0&&now-itemTitleTap[0]<android.view.ViewConfiguration.getDoubleTapTimeout()){itemTitleTap[0]=0;EditText name=new EditText(this);name.setSingleLine(true);name.setHint("Tajuk (pilihan)");name.setText(item.optString("title"));new AlertDialog.Builder(this).setTitle("Tajuk matan").setView(name).setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,k)->{org.json.JSONArray latest=matanEntries(key);org.json.JSONObject target=latest.optJSONObject(pos);if(target==null)return;try{String value=name.getText().toString().trim();target.put("title",value);if(prefs.edit().putString(key,latest.toString()).commit()){item.put("title",value);title.setText(value.isEmpty()?"+ Tajuk":value);title.setTextColor(value.isEmpty()?0xffa0aaa3:0xff748078);recordMatanRead(key,pos,target,0);}else Toast.makeText(this,"Simpan gagal",Toast.LENGTH_SHORT).show();}catch(org.json.JSONException ignored){}}).show();}else itemTitleTap[0]=now;});
 TextView mastery=text("",20);mastery.setGravity(Gravity.CENTER);mastery.setPadding(0,0,0,0);mastery.setIncludeFontPadding(false);mastery.setMinHeight(0);mastery.setTextSize(18);tools.addView(mastery,new LinearLayout.LayoutParams(dp(40),dp(33)));updateMyNoteMastery(mastery,item.optInt("mastery",0));mastery.setOnClickListener(v->{try{org.json.JSONArray latest=matanEntries(key);org.json.JSONObject target=latest.optJSONObject(pos);if(target==null)return;int next=(target.optInt("mastery",0)+1)%3;target.put("mastery",next);if(prefs.edit().putString(key,latest.toString()).commit()){item.put("mastery",next);updateMyNoteMastery(mastery,next);}}catch(org.json.JSONException ignored){}});
 View toggle=new View(this){final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);@Override protected void onDraw(android.graphics.Canvas canvas){super.onDraw(canvas);paint.setColor(0xff47745d);paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setStrokeWidth(getResources().getDisplayMetrics().density*1.7f);paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);float cx=getWidth()/2f,cy=getHeight()/2f,w=dp(5),h=dp(3);float sign=isSelected()?-1:1;android.graphics.Path path=new android.graphics.Path();path.moveTo(cx-w,cy-sign*h);path.lineTo(cx,cy+sign*h);path.lineTo(cx+w,cy-sign*h);canvas.drawPath(path,paint);}};toggle.setContentDescription("Buka huraian");tools.addView(toggle,new LinearLayout.LayoutParams(dp(30),dp(33)));
 View more=action("⋮",tools,()->scrollMatanMenu(new String[]{"Naik","Turun","Edit matan","Edit huraian","Tambah matan","Padam","Pindah ke Board"},new String[]{"↑","↓","✎","▤","+","×","↗"},w->{if(w==6){chooseScrollMatanBoard(key,pos);return;}if(w<2){org.json.JSONArray latest=matanEntries(key);int target=pos+(w==0?-1:1);if(pos>=latest.length()||target<0||target>=latest.length())return;try{Object current=latest.get(pos);latest.put(pos,latest.get(target));latest.put(target,current);if(prefs.edit().putString(key,latest.toString()).commit())showMatanBook(key,target);}catch(org.json.JSONException ignored){}return;}if(w<4){editScrollMatan(key,pos,w==3);return;}if(w==4){insertScrollMatan(key,pos+1);return;}new AlertDialog.Builder(this).setMessage("Padam matan ini bersama huraian dan Nota Sampingan?").setNegativeButton("Batal",null).setPositiveButton("Padam",(d,k)->{org.json.JSONArray latest=matanEntries(key);if(pos>=latest.length())return;latest.remove(pos);if(prefs.edit().putString(key,latest.toString()).commit())showMatanBook(key,Math.max(0,Math.min(pos,latest.length()-1)));}).show();}));more.setLayoutParams(new LinearLayout.LayoutParams(dp(32),dp(30)));myNoteFlatIcon(more,20);
 View accent=new View(this);accent.setBackgroundColor(green?0xfffd8c73:0xff00b0ff);LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,Math.max(1,Math.round(getResources().getDisplayMetrics().density*0.5f)));ap.setMargins(dp(4),0,dp(4),dp(3));card.addView(accent,ap);
 LinearLayout main=new LinearLayout(this);main.setOrientation(1);card.addView(main);collectionSource=key;renderSideSections(main,key,pos,false,scrollMatanValue(item,false),scrollMatanKey(key,pos,false));
 compactScrollMatanEdges(main);
 LinearLayout detail=new LinearLayout(this);detail.setOrientation(1);card.addView(detail);String explanation=scrollMatanValue(item,true);if(!explanation.trim().isEmpty()){detail.setPadding(0,dp(6),0,0);renderSideSections(detail,key,pos,true,explanation,scrollMatanKey(key,pos,true));compactScrollMatanEdges(detail);}boolean expanded=sideBookExpanded.contains(pos);detail.setVisibility(expanded?View.VISIBLE:View.GONE);toggle.setSelected(expanded);toggle.setContentDescription(expanded?"Tutup huraian":"Buka huraian");interactiveExpand.put(pos,()->{if(detail.getVisibility()!=View.VISIBLE)toggle.performClick();});toggle.setOnClickListener(v->{boolean open=detail.getVisibility()!=View.VISIBLE;if(open)sideBookExpanded.add(pos);else sideBookExpanded.remove(pos);detail.setVisibility(open?View.VISIBLE:View.GONE);toggle.setSelected(open);toggle.invalidate();toggle.setContentDescription(open?"Tutup huraian":"Buka huraian");});
 }
 final int[] visible={opened};scroll.setOnScrollChangeListener((v,x,y,ox,oy)->{if(cards.isEmpty())return;int pos=0;for(int n=0;n<cards.size();n++){if(matanScrollTop(cards.get(n),list)>y+dp(12))break;pos=n;}if(pos!=visible[0]){visible[0]=pos;prefs.edit().putInt("matan_last_"+key,pos).apply();recordMatanRead(key,pos,entries.optJSONObject(pos),0);}});
 final boolean[] reopened={false},sourceOpened={false};final int[] cols={0};list.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{int c=r-l>=dp(440)?2:1;if(c==cols[0])return;cols[0]=c;list.post(()->{if(!list.isAttachedToWindow())return;for(View card:cards){if(card.getParent() instanceof android.view.ViewGroup)((android.view.ViewGroup)card.getParent()).removeView(card);}list.removeAllViews();LinearLayout row=null;for(int i=0;i<cards.size();i++){View card=cards.get(i);if(c==1){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);list.addView(card,lp);}else{if(i%2==0){row=new LinearLayout(this);row.setGravity(Gravity.TOP);list.addView(row);}LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(3),0,dp(3),dp(8));row.addView(card,lp);if(i==cards.size()-1&&i%2==0)row.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));}}if(returnCross!=null&&!reopened[0]){reopened[0]=true;list.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener(){@Override public void onGlobalLayout(){if(list.getViewTreeObserver().isAlive())list.getViewTreeObserver().removeOnGlobalLayoutListener(this);if(!list.isAttachedToWindow()||sideBookScroll!=scroll)return;if(returnCross.width>0&&Math.abs(scroll.getWidth()-returnCross.width)<dp(16))scroll.scrollTo(0,returnCross.y);else if(index>=0&&index<cards.size())scroll.scrollTo(0,matanScrollTop(cards.get(index),list));}});list.requestLayout();}else if(reopen!=null&&!reopened[0]){reopened[0]=true;list.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener(){@Override public void onGlobalLayout(){if(list.getViewTreeObserver().isAlive())list.getViewTreeObserver().removeOnGlobalLayoutListener(this);if(!list.isAttachedToWindow()||sideBookScroll!=scroll||editor!=null)return;if(restoreWidth>0&&Math.abs(scroll.getWidth()-restoreWidth)<dp(16))scroll.scrollTo(0,restoreY);else if(index>=0&&index<cards.size())scroll.scrollTo(0,matanScrollTop(cards.get(index),list));scroll.post(()->{if(scroll.isAttachedToWindow()&&sideBookScroll==scroll&&editor==null&&sideRecord(reopen)!=null)sideRead(reopen,()->refreshSideBookIndicators(key));});}});list.requestLayout();}else if(sourceJump!=null&&!sourceOpened[0]){sourceOpened[0]=true;list.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener(){@Override public void onGlobalLayout(){if(list.getViewTreeObserver().isAlive())list.getViewTreeObserver().removeOnGlobalLayoutListener(this);if(!list.isAttachedToWindow()||sideBookScroll!=scroll||editor!=null)return;InteractiveIndexEntry target=sideScopeIndexTargets.get(index+"|"+sourceJump.scope);if(target==null){for(InteractiveIndexEntry e:interactiveIndex)if(e.block==index&&!e.heading){target=e;break;}if(!sourceJump.scope.isEmpty())Toast.makeText(MainActivity.this,"Subtopik diarkibkan atau tidak dijumpai. Matan asal dibuka.",Toast.LENGTH_SHORT).show();}if(target!=null)jumpInteractiveIndex(key,target);}});list.requestLayout();}else if(index>0&&index<cards.size())scroll.post(()->scroll.scrollTo(0,matanScrollTop(cards.get(index),list)));});});
 }
 
 String myNoteLocalText(String key){if(sideEditors.containsKey(key)){org.json.JSONObject n=sideRecord(sideEditors.get(key));return n==null?null:n.optString("text");}if(scrollMatanBooks.containsKey(key))return scrollMatanValue(matanEntries(scrollMatanBooks.get(key)).optJSONObject(scrollMatanPositions.get(key)),scrollMatanDetails.get(key));String id=myNoteEditGroups.get(key);Integer pos=myNoteEditPositions.get(key);if(id==null||pos==null)return null;org.json.JSONObject item=collectionItems(id).optJSONObject(pos);return item==null?null:item.optString("text");}
 boolean saveMyNoteLocal(String key,String old,String value){if(sideEditors.containsKey(key))return sideSaveText(sideEditors.get(key),old,value);if(scrollMatanBooks.containsKey(key)){String book=scrollMatanBooks.get(key);org.json.JSONArray arr=matanEntries(book);org.json.JSONObject item=arr.optJSONObject(scrollMatanPositions.get(key));boolean detail=scrollMatanDetails.get(key);if(item==null||!old.equals(scrollMatanValue(item,detail)))return false;try{item.put(detail?"scroll_detail":"scroll_main",value);syncSideSections(item,detail,value);return prefs.edit().putString(book,arr.toString()).commit();}catch(org.json.JSONException e){return false;}}String id=myNoteEditGroups.get(key);Integer pos=myNoteEditPositions.get(key);if(id==null||pos==null)return false;org.json.JSONArray items=collectionItems(id);org.json.JSONObject item=items.optJSONObject(pos);if(item==null||!old.equals(item.optString("text")))return false;try{item.put("text",value);collectionSave(id,items);return true;}catch(org.json.JSONException e){return false;}}
 void editMyNoteExcerpt(String id,int pos){String key=myNoteEditKey(id,pos);if(myNoteLocalText(key)==null)return;editContentSafely(key,-1);}
 org.json.JSONArray collectionItems(String id){try{return new org.json.JSONArray(prefs.getString("smart_collection_"+id,"[]"));}catch(Exception e){return new org.json.JSONArray();}}
 java.util.ArrayList<String> collectionIds(){java.util.ArrayList<String> ids=new java.util.ArrayList<>();for(String k:prefs.getAll().keySet())if(k.startsWith("smart_collection_name_"))ids.add(k.substring("smart_collection_name_".length()));java.util.Collections.sort(ids,(a,b)->{int pinned=Boolean.compare(prefs.getBoolean("smart_collection_pin_"+b,false),prefs.getBoolean("smart_collection_pin_"+a,false));if(pinned!=0)return pinned;int date=Long.compare(prefs.getLong("smart_collection_created_"+b,0L),prefs.getLong("smart_collection_created_"+a,0L));if(date!=0)return date;int name=prefs.getString("smart_collection_name_"+a,"").compareToIgnoreCase(prefs.getString("smart_collection_name_"+b,""));return name!=0?name:a.compareTo(b);});return ids;}
 void collectionSave(String id,org.json.JSONArray items){prefs.edit().putString("smart_collection_"+id,items.toString()).apply();}
 void collectionNew(java.util.function.Consumer<String> done){EditText name=new EditText(this);name.setSingleLine(true);name.setHint("Nama MyNote");AlertDialog d=new AlertDialog.Builder(this).setTitle("MyNote baharu").setView(name).setNegativeButton("Batal",null).setPositiveButton("Cipta",null).create();d.setOnShowListener(v->d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(w->{String n=name.getText().toString().trim();if(n.isEmpty()){name.setError("Masukkan nama");return;}String id=java.util.UUID.randomUUID().toString();prefs.edit().putString("smart_collection_name_"+id,n).putString("smart_collection_"+id,"[]").putLong("smart_collection_created_"+id,System.currentTimeMillis()).apply();d.dismiss();done.accept(id);}));d.show();}
 void collectionAdd(String source,String value){collectionAddFormatted(source,value,false);}
 void collectionAddFormatted(String source,String value,boolean formatted){if(value.trim().isEmpty())return;java.util.ArrayList<String> ids=collectionIds();String[] names=new String[ids.size()+1];names[0]="＋ MyNote baharu";for(int i=0;i<ids.size();i++)names[i+1]=prefs.getString("smart_collection_name_"+ids.get(i),"");java.util.function.Consumer<String> save=id->{org.json.JSONArray items=collectionItems(id);org.json.JSONObject item=new org.json.JSONObject();try{item.put("source",source==null?"":source);item.put("text",value);item.put("formatted",formatted);item.put("styleId",java.util.UUID.randomUUID().toString());item.put("title",source==null?"":prefs.getString("title_"+source,""));int position=items.length();items.put(item);collectionSave(id,items);if(formatted&&source!=null){String local=myNoteEditKey(id,position);java.util.regex.Matcher tables=SIMPLE_TABLE.matcher(value);android.content.SharedPreferences.Editor styles=prefs.edit();while(tables.find()){String raw=tables.group(),from=simpleTableRatioKey(source,raw),to=simpleTableRatioKey(local,raw);if(prefs.contains(from))styles.putInt(to,prefs.getInt(from,25));for(String suffix:new String[]{"_w0","_w1"})if(prefs.contains(from+suffix))styles.putInt(to+suffix,prefs.getInt(from+suffix,20));for(int col=0;col<3;col++)if(prefs.contains(from+"_bg"+col))styles.putInt(to+"_bg"+col,prefs.getInt(from+"_bg"+col,0));}styles.apply();}Toast.makeText(this,"Disalin ke MyNote",Toast.LENGTH_SHORT).show();}catch(org.json.JSONException e){Toast.makeText(this,"Simpan gagal",Toast.LENGTH_SHORT).show();}};new AlertDialog.Builder(this).setTitle("Masukkan ke MyNote").setItems(names,(d,i)->{if(i==0)collectionNew(save);else save.accept(ids.get(i-1));}).show();}
 TextView collectionTouchText;
 String collectionTouchSource;
 final java.util.WeakHashMap<View,String> collectionBlocks=new java.util.WeakHashMap<>();
 final java.util.WeakHashMap<View,String> collectionBlockSources=new java.util.WeakHashMap<>();
 View blockDown,lastBlockTap;String lastBlockRaw;long lastBlockTime;float lastBlockX,lastBlockY;
 View blockAtPoint(View v,float x,float y){
  if(v==null||v.getVisibility()!=View.VISIBLE)return null;
  android.graphics.Rect rect=new android.graphics.Rect();if(!v.getGlobalVisibleRect(rect)||!rect.contains((int)x,(int)y))return null;
  if("dinnote_vocabulary_row".equals(v.getTag())&&collectionBlocks.containsKey(v))return v;
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=g.getChildCount()-1;i>=0;i--){View found=blockAtPoint(g.getChildAt(i),x,y);if(found!=null)return found;}}
  if(v instanceof TextView&&!(v instanceof EditText)&&((TextView)v).getText() instanceof android.text.Spanned){
   TextView t=(TextView)v;android.text.Spanned sp=(android.text.Spanned)t.getText();
   int[] location=new int[2];t.getLocationOnScreen(location);
   int offset=t.getOffsetForPosition(x-location[0],y-location[1]);
   BoxBodySpan best=null;
   for(BoxBodySpan span:sp.getSpans(offset,offset,BoxBodySpan.class)){
    if(sp.getSpanStart(span)<=offset&&offset<sp.getSpanEnd(span)&&(best==null||span.depth>best.depth))best=span;
   }
   if(best!=null){
    collectionBlocks.put(t,sp.subSequence(sp.getSpanStart(best),sp.getSpanEnd(best)).toString());
    collectionBlockSources.put(t,collectionSelectable.get(t));
    return t;
   }
   ReadingSectionFrame section=null;
   for(ReadingSectionFrame frame:sp.getSpans(offset,offset,ReadingSectionFrame.class)){
    if(sp.getSpanStart(frame)<=offset&&offset<=sp.getSpanEnd(frame)&&(section==null||sp.getSpanEnd(frame)-sp.getSpanStart(frame)<sp.getSpanEnd(section)-sp.getSpanStart(section)))section=frame;
   }
   if(section!=null){
    String raw=sp.subSequence(sp.getSpanStart(section),sp.getSpanEnd(section)).toString().trim();
    if(!raw.endsWith("---TAMAT---"))raw+="\n---TAMAT---";
    collectionBlocks.put(t,raw);
    collectionBlockSources.put(t,collectionSelectable.get(t));
    return t;
   }
   collectionBlocks.remove(t);collectionBlockSources.remove(t);
  }
  return collectionBlocks.containsKey(v)?v:null;
 }
 void blockActions(View block){
  String raw=collectionBlocks.get(block),source=collectionBlockSources.get(block);if(raw==null)return;
  LinearLayout actions=new LinearLayout(this);actions.setOrientation(LinearLayout.HORIZONTAL);actions.setPadding(dp(16),dp(18),dp(16),dp(4));
  TextView copy=blockActionTile("▢","Salin",0xffeaf3ed,0xff9bbda9,0xff216e4e);
  TextView note=blockActionTile("☆","MyNote",0xfffaf3e2,0xffc5ae76,0xff806322);
  LinearLayout.LayoutParams left=new LinearLayout.LayoutParams(0,dp(82),1);left.setMargins(0,0,dp(5),0);
  LinearLayout.LayoutParams right=new LinearLayout.LayoutParams(0,dp(82),1);right.setMargins(dp(5),0,0,0);
  actions.addView(copy,left);actions.addView(note,right);
  AlertDialog dialog=new AlertDialog.Builder(this).setView(actions).setNegativeButton("Batal",null).create();
  copy.setOnClickListener(v->{dialog.dismiss();android.content.ClipboardManager c=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);c.setPrimaryClip(android.content.ClipData.newPlainText("DinNote",raw));});
  note.setOnClickListener(v->{dialog.dismiss();collectionAddFormatted(source,raw,true);});
  dialog.show();
 }
 TextView blockActionTile(String icon,String label,int fill,int border,int ink){
  TextView tile=text(icon+"\n"+label,16);tile.setGravity(Gravity.CENTER);tile.setTextColor(ink);tile.setTypeface(null,android.graphics.Typeface.BOLD);tile.setBackground(rounded(fill,border,12));tile.setContentDescription(label);return tile;
 }
 String collectionBlockAt(View v){while(v!=null){String raw=collectionBlocks.get(v);if(raw!=null)return raw;android.view.ViewParent parent=v.getParent();v=parent instanceof View?(View)parent:null;}return null;}
 void collectionChoose(TextView t,String source,String value){
  String block=collectionBlockAt(t);
  if(block==null&&t instanceof EditText){NoteBoxes.Document doc=NoteBoxes.parse(t.getText().toString());NoteBoxes.Box box=doc.at(Math.min(t.getSelectionStart(),t.getSelectionEnd()));if(box!=null)block=doc.text.substring(box.start,box.end);}
  final String complete=block;
  final String rich=t.getText() instanceof android.text.Spanned?encodeLectureEditable(new android.text.SpannableStringBuilder(t.getText().subSequence(Math.max(0,Math.min(t.getSelectionStart(),t.getSelectionEnd())),Math.max(0,Math.max(t.getSelectionStart(),t.getSelectionEnd()))))):value;
  if(complete==null){collectionAddFormatted(source,rich.isEmpty()?value:rich,true);return;}
  new AlertDialog.Builder(this).setTitle("MyNote").setItems(new String[]{"Teks terpilih","Blok lengkap bersama border"},(d,choice)->collectionAddFormatted(source,choice==0?(rich.isEmpty()?value:rich):complete,true)).setNegativeButton("Batal",null).show();
 }
 final java.util.WeakHashMap<TextView,String> collectionSelectable=new java.util.WeakHashMap<>();
 TextView collectionTextAt(View v,float x,float y){
  if(v==null||v.getVisibility()!=View.VISIBLE)return null;
  android.graphics.Rect bounds=new android.graphics.Rect();
  if(!v.getGlobalVisibleRect(bounds)||!bounds.contains((int)x,(int)y))return null;
  if(v instanceof TextView&&collectionSelectable.containsKey((TextView)v))return (TextView)v;
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int j=g.getChildCount()-1;j>=0;j--){TextView found=collectionTextAt(g.getChildAt(j),x,y);if(found!=null)return found;}}
  return null;
 }

 // Cross-card selection uses the existing selectable views; no change to card layout.
 final WeakHashMap<View,String> vocabularySelectionScopes=new WeakHashMap<>();
 final Handler vocabularyTouchHandler=new Handler(Looper.getMainLooper());
 final ArrayList<TextView> vocabularySelectionViews=new ArrayList<>();
 View vocabularyScope; TextView vocabularyPendingText;
 float vocabularyDownX,vocabularyDownY,vocabularyDragX,vocabularyDragY;
 boolean vocabularyDragging; int vocabularyDragSide=1;
 int vocabularyStartView,vocabularyStartOffset,vocabularyEndView,vocabularyEndOffset;
 android.view.ActionMode vocabularyActionMode;
 android.graphics.drawable.Drawable vocabularyHandles;
 class VocabularyHighlight extends android.text.style.BackgroundColorSpan {VocabularyHighlight(){super(0x664caa87);}}
 View vocabularyScopeFor(View v){
  View outer=null;String source=v instanceof TextView?collectionSelectable.get((TextView)v):null;
  for(View p=v;p!=null;){if(vocabularySelectionScopes.containsKey(p)&&java.util.Objects.equals(source,vocabularySelectionScopes.get(p)))outer=p;ViewParent parent=p.getParent();p=parent instanceof View?(View)parent:null;}return outer;
 }
 void vocabularyCollect(View v){
  if(v.getVisibility()!=View.VISIBLE)return;
  if(v instanceof TextView&&!(v instanceof EditText)&&collectionSelectable.containsKey(v)){
   TextView t=(TextView)v;if(t.getText().length()>0)vocabularySelectionViews.add(t);return;
  }
  if(v instanceof ViewGroup){
   ViewGroup g=(ViewGroup)v;
   // Arabic is first in the source, even though the two-column card displays it on the right.
   if("dinnote_vocabulary_row".equals(v.getTag())&&g.getChildCount()==3&&g.getChildAt(0) instanceof TextView&&g.getChildAt(2) instanceof TextView){
    vocabularyCollect(g.getChildAt(2));vocabularyCollect(g.getChildAt(0));return;
   }
   for(int i=0;i<g.getChildCount();i++)vocabularyCollect(g.getChildAt(i));
  }
 }
 int vocabularyOffset(TextView t,float x,float y){
  int[] pos=new int[2];t.getLocationOnScreen(pos);
  return Math.max(0,Math.min(t.getText().length(),t.getOffsetForPosition(x-pos[0],y-pos[1])));
 }
 android.graphics.PointF vocabularyHandlePoint(int index,int offset){
  if(index<0||index>=vocabularySelectionViews.size())return null;
  TextView t=vocabularySelectionViews.get(index);android.text.Layout l=t.getLayout();
  if(l==null||!t.isAttachedToWindow())return null;
  int at=Math.max(0,Math.min(offset,t.getText().length())),line=l.getLineForOffset(at);
  int[] xy=new int[2];t.getLocationOnScreen(xy);
  return new android.graphics.PointF(xy[0]+t.getTotalPaddingLeft()+l.getPrimaryHorizontal(at)-t.getScrollX(),xy[1]+t.getTotalPaddingTop()+l.getLineBottom(line)-t.getScrollY());
 }
 void vocabularyRemoveHighlights(){
  for(TextView t:vocabularySelectionViews)if(t.getText() instanceof android.text.Spannable){
   android.text.Spannable sp=(android.text.Spannable)t.getText();
   for(VocabularyHighlight h:sp.getSpans(0,sp.length(),VocabularyHighlight.class))sp.removeSpan(h);
  }
 }
 void vocabularyPaintSelection(){
  vocabularyRemoveHighlights();
  for(int i=vocabularyStartView;i<=vocabularyEndView&&i<vocabularySelectionViews.size();i++){
   TextView t=vocabularySelectionViews.get(i);if(!(t.getText() instanceof android.text.Spannable))t.setText(t.getText(),TextView.BufferType.SPANNABLE);
   if(!(t.getText() instanceof android.text.Spannable))continue;
   android.text.Spannable sp=(android.text.Spannable)t.getText();
   int a=i==vocabularyStartView?vocabularyStartOffset:0,b=i==vocabularyEndView?vocabularyEndOffset:sp.length();
   a=Math.max(0,Math.min(a,sp.length()));b=Math.max(a,Math.min(b,sp.length()));
   if(b>a)sp.setSpan(new VocabularyHighlight(),a,b,33);
  }
  if(vocabularyHandles!=null)vocabularyHandles.invalidateSelf();
  if(vocabularyActionMode!=null)vocabularyActionMode.invalidateContentRect();
 }
 String vocabularySelectedText(){
  StringBuilder out=new StringBuilder();
  for(int i=vocabularyStartView;i<=vocabularyEndView&&i<vocabularySelectionViews.size();i++){
   CharSequence t=vocabularySelectionViews.get(i).getText();
   int a=i==vocabularyStartView?vocabularyStartOffset:0,b=i==vocabularyEndView?vocabularyEndOffset:t.length();
   a=Math.max(0,Math.min(a,t.length()));b=Math.max(a,Math.min(b,t.length()));
   if(b>a){if(out.length()>0)out.append('\n');String prefix=numberedCopyPrefixes.get(vocabularySelectionViews.get(i));if(a==0&&prefix!=null)out.append(prefix);out.append(t,a,b);}
  }
  return cleanSelectableReadingText(out.toString());
 }
 void vocabularyClearSelection(){
  vocabularyTouchHandler.removeCallbacks(vocabularyBeginPress);vocabularyTouchHandler.removeCallbacks(vocabularyAutoScroll);
  vocabularyPendingText=null;vocabularyDragging=false;
  vocabularyRemoveHighlights();vocabularySelectionViews.clear();vocabularyScope=null;
  if(vocabularyHandles!=null){getWindow().getDecorView().getOverlay().remove(vocabularyHandles);vocabularyHandles=null;}
  android.view.ActionMode old=vocabularyActionMode;vocabularyActionMode=null;if(old!=null)old.finish();
 }
 void vocabularyShowActions(){
  if(vocabularyScope==null||vocabularyActionMode!=null)return;
  vocabularyActionMode=getWindow().getDecorView().startActionMode(new android.view.ActionMode.Callback2(){
   public boolean onCreateActionMode(android.view.ActionMode m,android.view.Menu menu){
    menu.add(0,android.R.id.copy,0,"Salin").setShowAsAction(android.view.MenuItem.SHOW_AS_ACTION_ALWAYS);
    menu.add(0,9137,1,"MyNote").setShowAsAction(android.view.MenuItem.SHOW_AS_ACTION_IF_ROOM);
    menu.add(0,android.R.id.selectAll,2,"Pilih semua");return true;
   }
   public boolean onPrepareActionMode(android.view.ActionMode m,android.view.Menu menu){return false;}
   public boolean onActionItemClicked(android.view.ActionMode m,android.view.MenuItem item){
    int id=item.getItemId();
    if(id==android.R.id.selectAll){
     vocabularyRemoveHighlights();vocabularySelectionViews.clear();vocabularyCollect(vocabularyScope);
     if(vocabularySelectionViews.isEmpty()){vocabularyClearSelection();return true;}
     vocabularyStartView=0;vocabularyStartOffset=0;vocabularyEndView=vocabularySelectionViews.size()-1;vocabularyEndOffset=vocabularySelectionViews.get(vocabularyEndView).getText().length();vocabularyPaintSelection();return true;}
    String value=vocabularySelectedText(),source=vocabularySelectionScopes.get(vocabularyScope);
    if(id==android.R.id.copy){android.content.ClipboardManager c=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);c.setPrimaryClip(android.content.ClipData.newPlainText("DinNote",value));vocabularyClearSelection();return true;}
    if(id==9137){vocabularyClearSelection();collectionAddFormatted(source,value,true);return true;}return false;
   }
   public void onDestroyActionMode(android.view.ActionMode m){if(vocabularyActionMode==m){vocabularyActionMode=null;vocabularyClearSelection();}}
   @Override public void onGetContentRect(android.view.ActionMode m,View v,android.graphics.Rect out){
    android.graphics.PointF a=vocabularyHandlePoint(vocabularyStartView,vocabularyStartOffset),b=vocabularyHandlePoint(vocabularyEndView,vocabularyEndOffset);
    if(a==null||b==null){super.onGetContentRect(m,v,out);return;}
    int[] pos=new int[2];v.getLocationOnScreen(pos);
    int x=Math.round(a.x)-pos[0],y=Math.round(a.y)-pos[1];
    out.set(x-dp(10),Math.max(0,y-dp(28)),x+dp(10),Math.max(dp(1),y));
   }
  },android.view.ActionMode.TYPE_FLOATING);
 }
 void vocabularyInstallHandles(){
  View decor=getWindow().getDecorView();
  vocabularyHandles=new android.graphics.drawable.Drawable(){
   final android.graphics.Paint pen=new android.graphics.Paint(3);
   public void draw(android.graphics.Canvas c){
    int[] pos=new int[2];decor.getLocationOnScreen(pos);pen.setColor(0xff176b47);
    ScrollView scroll=vocabularyScroller();android.graphics.Rect clip=new android.graphics.Rect();
    if(scroll!=null){int[] xy=new int[2];scroll.getLocationOnScreen(xy);clip.set(xy[0],xy[1],xy[0]+scroll.getWidth(),xy[1]+scroll.getHeight());}
    for(android.graphics.PointF p:new android.graphics.PointF[]{vocabularyHandlePoint(vocabularyStartView,vocabularyStartOffset),vocabularyHandlePoint(vocabularyEndView,vocabularyEndOffset)}){
     if(p==null||(scroll!=null&&!clip.contains(Math.round(p.x),Math.round(p.y))))continue;float x=p.x-pos[0],y=p.y-pos[1];
     c.drawRect(x-dp(1),y-dp(4),x+dp(1),y+dp(8),pen);c.drawCircle(x,y+dp(9),dp(8),pen);
    }
   }
   public void setAlpha(int a){pen.setAlpha(a);}
   public void setColorFilter(android.graphics.ColorFilter f){pen.setColorFilter(f);}
   public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
  };
  vocabularyHandles.setBounds(0,0,decor.getWidth(),decor.getHeight());decor.getOverlay().add(vocabularyHandles);
 }
 final Runnable vocabularyBeginPress=()->{
  TextView t=vocabularyPendingText;vocabularyPendingText=null;
  if(t==null||editor!=null||!t.isAttachedToWindow())return;
  View scope=vocabularyScopeFor(t);if(scope==null)return;
  t.cancelLongPress();scope.cancelLongPress();
  long now=android.os.SystemClock.uptimeMillis();
  android.view.MotionEvent cancel=android.view.MotionEvent.obtain(now,now,android.view.MotionEvent.ACTION_CANCEL,vocabularyDownX,vocabularyDownY,0);
  super.dispatchTouchEvent(cancel);cancel.recycle();
  vocabularyClearSelection();vocabularyScope=scope;vocabularyCollect(scope);
  int index=vocabularySelectionViews.indexOf(t);if(index<0){vocabularyClearSelection();return;}
  CharSequence content=t.getText();int at=vocabularyOffset(t,vocabularyDownX,vocabularyDownY);
  if(at==content.length()&&at>0)at--;
  int a=at,b=Math.min(at+1,content.length());
  while(a>0&&!Character.isWhitespace(content.charAt(a-1)))a--;
  while(b<content.length()&&!Character.isWhitespace(content.charAt(b)))b++;
  vocabularyStartView=vocabularyEndView=index;vocabularyStartOffset=a;vocabularyEndOffset=b;
  vocabularyDragSide=1;vocabularyDragging=true;vocabularyInstallHandles();vocabularyPaintSelection();
  t.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
 };
 void vocabularyMoveEndpoint(float x,float y){
  int best=-1;double distance=Double.MAX_VALUE;
  for(int i=0;i<vocabularySelectionViews.size();i++){
   android.graphics.Rect rect=new android.graphics.Rect();TextView t=vocabularySelectionViews.get(i);
   if(!t.getGlobalVisibleRect(rect))continue;
   int[] screen=new int[2],window=new int[2];t.getLocationOnScreen(screen);t.getLocationInWindow(window);rect.offset(screen[0]-window[0],screen[1]-window[1]);
   float dx=Math.max(0,Math.max(rect.left-x,x-rect.right)),dy=Math.max(0,Math.max(rect.top-y,y-rect.bottom));
   double d=dx*dx+dy*dy*4;if(d<distance){best=i;distance=d;}
  }
  if(best<0)return;
  int at=vocabularyOffset(vocabularySelectionViews.get(best),x,y);
  if(vocabularyDragSide==0){if(best>vocabularyEndView||(best==vocabularyEndView&&at>vocabularyEndOffset)){vocabularyStartView=vocabularyEndView;vocabularyStartOffset=vocabularyEndOffset;vocabularyEndView=best;vocabularyEndOffset=at;vocabularyDragSide=1;}else{vocabularyStartView=best;vocabularyStartOffset=at;}}
  else{if(best<vocabularyStartView||(best==vocabularyStartView&&at<vocabularyStartOffset)){vocabularyEndView=vocabularyStartView;vocabularyEndOffset=vocabularyStartOffset;vocabularyStartView=best;vocabularyStartOffset=at;vocabularyDragSide=0;}else{vocabularyEndView=best;vocabularyEndOffset=at;}}
  vocabularyPaintSelection();
 }
 ScrollView vocabularyScroller(){
  for(View p=vocabularyScope;p!=null;){if(p instanceof ScrollView)return (ScrollView)p;ViewParent parent=p.getParent();p=parent instanceof View?(View)parent:null;}return null;
 }
 final Runnable vocabularyAutoScroll=new Runnable(){public void run(){
  if(!vocabularyDragging||vocabularyScope==null)return;
  ScrollView scroll=vocabularyScroller();if(scroll==null)return;
  int[] pos=new int[2];scroll.getLocationOnScreen(pos);int dy=vocabularyDragY<pos[1]+dp(36)?-dp(12):vocabularyDragY>pos[1]+scroll.getHeight()-dp(36)?dp(12):0;
  if(dy!=0){scroll.scrollBy(0,dy);vocabularyMoveEndpoint(vocabularyDragX,vocabularyDragY);vocabularyTouchHandler.postDelayed(this,40);}
 }};
 boolean vocabularyTouch(android.view.MotionEvent e){
  int action=e.getActionMasked();float x=e.getRawX(),y=e.getRawY();
  if(vocabularyScope!=null&&(!vocabularyScope.isAttachedToWindow()||editor!=null))vocabularyClearSelection();
  if(action==android.view.MotionEvent.ACTION_DOWN){
   if(vocabularyScope!=null){
    android.graphics.PointF a=vocabularyHandlePoint(vocabularyStartView,vocabularyStartOffset),b=vocabularyHandlePoint(vocabularyEndView,vocabularyEndOffset);
    double da=a==null?Double.MAX_VALUE:Math.hypot(x-a.x,y-a.y-dp(9)),db=b==null?Double.MAX_VALUE:Math.hypot(x-b.x,y-b.y-dp(9));
    if(Math.min(da,db)<dp(28)){vocabularyDragging=true;vocabularyDragSide=da<db?0:1;return true;}
    vocabularyClearSelection();
   }
   if(editor==null){
    TextView t=collectionTextAt(getWindow().getDecorView(),x,y);
    if(t!=null&&!(t instanceof EditText)&&vocabularyScopeFor(t)!=null){vocabularyPendingText=t;vocabularyDownX=x;vocabularyDownY=y;vocabularyTouchHandler.postDelayed(vocabularyBeginPress,Math.max(100,android.view.ViewConfiguration.getLongPressTimeout()-50));}
   }
  }else if(vocabularyDragging&&vocabularyScope!=null){
   if(action==android.view.MotionEvent.ACTION_MOVE){vocabularyDragX=x;vocabularyDragY=y;vocabularyMoveEndpoint(x,y);vocabularyTouchHandler.removeCallbacks(vocabularyAutoScroll);vocabularyTouchHandler.postDelayed(vocabularyAutoScroll,40);return true;}
   if(action==android.view.MotionEvent.ACTION_UP||action==android.view.MotionEvent.ACTION_CANCEL){vocabularyDragging=false;vocabularyTouchHandler.removeCallbacks(vocabularyAutoScroll);vocabularyShowActions();return true;}
   return true;
  }else if(action==android.view.MotionEvent.ACTION_UP||action==android.view.MotionEvent.ACTION_CANCEL||action==android.view.MotionEvent.ACTION_POINTER_DOWN||(action==android.view.MotionEvent.ACTION_MOVE&&Math.hypot(x-vocabularyDownX,y-vocabularyDownY)>dp(8))){
   vocabularyPendingText=null;vocabularyTouchHandler.removeCallbacks(vocabularyBeginPress);
  }
  return false;
 }
 void collectionSelection(TextView t,String source){
  collectionSelectable.put(t,source==null?"":source);
  t.setLongClickable(true);
  t.setCustomSelectionActionModeCallback(new android.view.ActionMode.Callback(){
   public boolean onCreateActionMode(android.view.ActionMode mode,android.view.Menu menu){menu.add(0,9137,0,"MyNote").setShowAsAction(android.view.MenuItem.SHOW_AS_ACTION_ALWAYS);if(!(t instanceof EditText)&&source!=null&&(prefs.contains(source)||myNoteLocalText(source)!=null))menu.add(0,9138,1,"Pilih rentas kad").setShowAsAction(android.view.MenuItem.SHOW_AS_ACTION_ALWAYS);return true;}
   public boolean onPrepareActionMode(android.view.ActionMode mode,android.view.Menu menu){if(menu.findItem(9137)==null){menu.add(0,9137,0,"MyNote").setShowAsAction(android.view.MenuItem.SHOW_AS_ACTION_ALWAYS);return true;}return false;}
   public boolean onActionItemClicked(android.view.ActionMode mode,android.view.MenuItem item){if(item.getItemId()==android.R.id.copy){int a=t.getSelectionStart(),b=t.getSelectionEnd();if(a>=0&&b>=0&&a!=b){String value=cleanSelectableReadingText(t.getText().subSequence(Math.min(a,b),Math.max(a,b)).toString());android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);clipboard.setPrimaryClip(android.content.ClipData.newPlainText("DinNote",value));mode.finish();return true;}}if(item.getItemId()==9138){int a=t.getSelectionStart(),b=t.getSelectionEnd();String anchor=a>=0&&b>=0&&a!=b?t.getText().subSequence(Math.min(a,b),Math.max(a,b)).toString():"";mode.finish();selectLongReadingText(source,anchor);return true;}if(item.getItemId()!=9137)return false;int a=t.getSelectionStart(),b=t.getSelectionEnd();if(a>=0&&b>=0&&a!=b){String value=t.getText().subSequence(Math.min(a,b),Math.max(a,b)).toString();collectionChoose(t,source,value);mode.finish();}return true;}
   public void onDestroyActionMode(android.view.ActionMode mode){}
  });
 }
 void showCollectionSelectionShortcut(TextView t,String source){
  // A small explicit fallback remains usable even when the device hides its native floating toolbar.
  if(root==null||!t.hasSelection())return;
  View old=root.findViewWithTag("collection_selection_shortcut");if(old!=null)root.removeView(old);
  LinearLayout strip=new LinearLayout(this);strip.setTag("collection_selection_shortcut");strip.setGravity(Gravity.CENTER);strip.setBackgroundColor(0xfff5f8f5);
  int a=t.getSelectionStart(),b=t.getSelectionEnd();if(a<0||b<0||a==b)return;
  final String value=t.getText().subSequence(Math.min(a,b),Math.max(a,b)).toString();
  action("Salin",strip,()->{android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);clipboard.setPrimaryClip(android.content.ClipData.newPlainText("DinNote",value));root.removeView(strip);});
  action("MyNote",strip,()->{root.removeView(strip);collectionChoose(t,source,value);});
  action("×",strip,()->root.removeView(strip));
  root.addView(strip,0,new LinearLayout.LayoutParams(-1,-2));
 }
 void collectionSelectionFallback(TextView t,String source){
  if(t==null||!t.isAttachedToWindow())return;
  int a=t.getSelectionStart(),b=t.getSelectionEnd();if(a<0||b<0||a==b)return;
  String value=t.getText().subSequence(Math.min(a,b),Math.max(a,b)).toString();
  new AlertDialog.Builder(this).setTitle("Teks dipilih").setItems(new String[]{"Salin","Masukkan ke MyNote"},(d,choice)->{if(choice==0){android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);clipboard.setPrimaryClip(android.content.ClipData.newPlainText("DinNote",value));}else collectionAdd(source,value);}).setNegativeButton("Batal",null).show();
 }
 void collectionAttach(View v,String source){if(v instanceof TextView&&!(v instanceof EditText)&&((TextView)v).isTextSelectable())collectionSelection((TextView)v,source);if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++)collectionAttach(g.getChildAt(i),source);}}
 void collectionTopicMenu(String id){boolean pinned=prefs.getBoolean("smart_collection_pin_"+id,false);new AlertDialog.Builder(this).setItems(new String[]{pinned?"Nyahsemat topik":"Semat topik","Edit nama topik","Padam topik"},(d,w)->{if(w==0){prefs.edit().putBoolean("smart_collection_pin_"+id,!pinned).apply();showCollections();}else if(w==1){renameCollection(id,()->showCollections());}else{new AlertDialog.Builder(this).setMessage("Padam topik dan semua kutipan daripada MyNote sahaja?").setNegativeButton("Batal",null).setPositiveButton("Padam",(x,y)->{prefs.edit().remove("smart_collection_name_"+id).remove("smart_collection_"+id).remove("smart_collection_pin_"+id).apply();showCollections();}).show();}}).show();}
 void renameCollection(String id,Runnable done){
  EditText name=new EditText(this);name.setSingleLine(true);name.setText(prefs.getString("smart_collection_name_"+id,""));name.setSelectAllOnFocus(true);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Edit nama MyNote").setView(name).setNegativeButton("Batal",null).setPositiveButton("Simpan",null).create();
  dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b->{String value=name.getText().toString().trim();if(value.isEmpty()){name.setError("Masukkan nama");return;}prefs.edit().putString("smart_collection_name_"+id,value).apply();dialog.dismiss();done.run();}));dialog.show();
 }
 void myNoteFlatIcon(View view,int size){
  view.setBackgroundColor(Color.TRANSPARENT);view.setElevation(0);view.setStateListAnimator(null);view.setPadding(0,0,0,0);
  if(view instanceof TextView){TextView t=(TextView)view;t.setGravity(Gravity.CENTER);t.setTextColor(0xff47745d);t.setTextSize(size);}
 }
 void showCollections(){
  stopAutoReading();tafsirPageActive=false;editor=null;selected=null;readerScroll=null;base("MyNote");root.setTag("smart_collection_index");
  LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);root.addView(bar);TextView title=text("MyNote",20);bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  View addMyNote=action("＋",bar,()->collectionNew(id->showCollection(id)));addMyNote.setLayoutParams(new LinearLayout.LayoutParams(dp(36),dp(36)));myNoteFlatIcon(addMyNote,22);addMyNote.setContentDescription("MyNote baharu");
  ScrollView scroll=new ScrollView(this);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout list=new LinearLayout(this);list.setOrientation(1);list.setPadding(dp(6),dp(4),dp(6),dp(8));scroll.addView(list);
  int columns=getResources().getConfiguration().screenWidthDp>=600?2:1;LinearLayout line=null;int index=0;
  for(String id:collectionIds()){
   if(index%columns==0){line=new LinearLayout(this);list.addView(line,new LinearLayout.LayoutParams(-1,-2));}
   LinearLayout entry=new LinearLayout(this);entry.setGravity(Gravity.CENTER_VERTICAL);entry.setPadding(dp(12),dp(3),dp(4),dp(3));entry.setBackground(rounded(0xfffcfdfa,0xffcbb77e,10));applyOuterFlare(entry,10);
   LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(0,-2,1);ep.setMargins(dp(3),dp(3),dp(3),dp(3));line.addView(entry,ep);
   TextView count=text(String.format(java.util.Locale.US,"%02d",collectionItems(id).length()),20);count.setTypeface(count.getTypeface(),android.graphics.Typeface.BOLD);count.setTextColor(index%2==0?0xff47745d:0xff92743b);count.setPadding(0,0,dp(12),0);count.setContentDescription(collectionItems(id).length()+" kandungan");entry.addView(count,new LinearLayout.LayoutParams(-2,-2));LinearLayout labels=new LinearLayout(this);labels.setOrientation(1);entry.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
   TextView name=text((prefs.getBoolean("smart_collection_pin_"+id,false)?"📌  ":"")+prefs.getString("smart_collection_name_"+id,""),16);name.setTextColor(0xff174d37);labels.addView(name);
   
   entry.setOnClickListener(v->showCollection(id));labels.setOnClickListener(v->showCollection(id));
   View more=action("⋮",entry,()->collectionTopicMenu(id));more.setLayoutParams(new LinearLayout.LayoutParams(dp(32),dp(36)));myNoteFlatIcon(more,20);more.setContentDescription("Edit nama MyNote");index++;
  }
  if(columns==2&&index%2==1&&line!=null)line.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));
 }
 void openMyNoteSource(String source,String quote){
  read(source);
  final ScrollView scroll=readerScroll;
  if(scroll==null)return;
  final String needle=cleanSelectableReadingText(quote).trim();
  if(needle.isEmpty())return;
  scroll.postDelayed(()->{
   if(readerScroll!=scroll||!scroll.isAttachedToWindow())return;
   TextView target=findMyNoteSourceText(scroll,needle);
   if(target==null){Toast.makeText(this,"Petikan asal tidak ditemui",Toast.LENGTH_SHORT).show();return;}
   android.graphics.Rect rect=new android.graphics.Rect();target.getDrawingRect(rect);
   scroll.offsetDescendantRectToMyCoords(target,rect);
   scroll.smoothScrollTo(0,Math.max(0,rect.top-dp(48)));
   CharSequence original=target.getText();
   android.text.SpannableString highlighted=new android.text.SpannableString(original);
   int start=original.toString().indexOf(needle);
   if(start<0)start=0;
   int end=original.toString().contains(needle)?start+needle.length():original.length();
   if(end>start)highlighted.setSpan(new android.text.style.BackgroundColorSpan(0xffffedaa),start,end,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
   target.setText(highlighted);
   target.postDelayed(()->{if(target.isAttachedToWindow()&&target.getText().toString().equals(original.toString()))target.setText(original);},3000);
  },250);
 }
 TextView findMyNoteSourceText(View view,String needle){
  if(view instanceof TextView){TextView t=(TextView)view;String v=t.getText().toString().trim();if(!v.isEmpty()&&(v.contains(needle)||(v.length()>=20&&needle.contains(v))))return t;}
  if(view instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)view;for(int i=0;i<g.getChildCount();i++){TextView found=findMyNoteSourceText(g.getChildAt(i),needle);if(found!=null)return found;}}
  return null;
 }
 void showCollection(String id){showCollection(id,-1);}
 void showCollection(String id,int focusPosition){stopAutoReading();tafsirPageActive=false;editor=null;selected=null;readerScroll=null;base("MyNote");root.setTag("smart_collection_page");LinearLayout bar=new LinearLayout(this);root.addView(bar);bar.setGravity(Gravity.CENTER_VERTICAL);View backMyNote=action("‹",bar,()->showCollections());myNoteFlatIcon(backMyNote,22);LinearLayout.LayoutParams backParams=new LinearLayout.LayoutParams(dp(44),dp(44));backParams.leftMargin=dp(5);backParams.rightMargin=dp(3);backMyNote.setLayoutParams(backParams);backMyNote.setContentDescription("Kembali ke MyNote");TextView title=text(prefs.getString("smart_collection_name_"+id,"MyNote"),18);bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));View rename=action("⋮",bar,()->renameCollection(id,()->showCollection(id)));myNoteFlatIcon(rename,20);LinearLayout.LayoutParams renameParams=new LinearLayout.LayoutParams(dp(36),dp(36));renameParams.rightMargin=dp(10);rename.setLayoutParams(renameParams);rename.setContentDescription("Edit nama MyNote");ScrollView scroll=new ScrollView(this);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout list=new LinearLayout(this);list.setOrientation(1);list.setPadding(dp(8),0,dp(8),dp(12));scroll.addView(list);int itemCount=collectionItems(id).length();for(int j=0;j<itemCount;j++)myNoteEditKey(id,j);org.json.JSONArray items=collectionItems(id);for(int i=0;i<items.length();i++){final int pos=i;org.json.JSONObject item=items.optJSONObject(i);if(item==null)continue;String source=item.optString("source"),value=item.optString("text");LinearLayout quoteCard=new LinearLayout(this);quoteCard.setOrientation(1);quoteCard.setPadding(dp(5),dp(3),dp(5),dp(6));boolean green=i%2==0;quoteCard.setBackground(rounded(0xfffcfdfa,0xffcbb77e,10));applyOuterFlare(quoteCard,10);LinearLayout.LayoutParams quoteParams=new LinearLayout.LayoutParams(-1,-2);quoteParams.bottomMargin=dp(8);list.addView(quoteCard,quoteParams);if(pos==focusPosition){quoteCard.setBackground(rounded(0xfffff5dc,0xffcbb77e,10));scroll.post(()->scroll.smoothScrollTo(0,quoteCard.getTop()));}LinearLayout tools=new LinearLayout(this);tools.setGravity(Gravity.CENTER_VERTICAL);tools.setPadding(dp(4),0,dp(2),0);quoteCard.addView(tools,new LinearLayout.LayoutParams(-1,-2));TextView serial=text(String.format(java.util.Locale.US,"%02d",i+1),20);serial.setTypeface(serial.getTypeface(),android.graphics.Typeface.BOLD);serial.setTextColor(green?0xff47745d:0xff92743b);serial.setPadding(0,0,dp(6),0);tools.addView(serial,new LinearLayout.LayoutParams(-2,-2));TextView number=text(item.optString("title"),12);number.setTextColor(0xff748078);tools.addView(number,new LinearLayout.LayoutParams(0,-2,1));TextView mastery=text("",20);mastery.setGravity(Gravity.CENTER);mastery.setPadding(0,0,0,0);mastery.setIncludeFontPadding(false);mastery.setMinHeight(0);mastery.setTextSize(18);mastery.setBackgroundColor(android.graphics.Color.TRANSPARENT);tools.addView(mastery,new LinearLayout.LayoutParams(dp(40),dp(33)));updateMyNoteMastery(mastery,item.optInt("mastery",0));mastery.setOnClickListener(v->{int next=(Math.max(0,Math.min(2,item.optInt("mastery",0)))+1)%3;try{item.put("mastery",next);collectionSave(id,items);updateMyNoteMastery(mastery,next);}catch(org.json.JSONException ignored){}});action("⋮",tools,()->showMyNoteActionGrid(w->{if(w==5){editMyNoteExcerpt(id,pos);return;}if(w==0){collectionAddFormatted(source,value,item.optBoolean("formatted"));return;}if(w==3){if(!source.isEmpty()&&prefs.contains(source)&&!prefs.getBoolean("deleted_"+source,false))openMyNoteSource(source,value);else Toast.makeText(this,"Sumber tidak tersedia",Toast.LENGTH_SHORT).show();return;}if(w==4){new AlertDialog.Builder(this).setMessage("Padam perenggan daripada MyNote sahaja?").setNegativeButton("Batal",null).setPositiveButton("Padam",(x,y)->{items.remove(pos);collectionSave(id,items);showCollection(id);}).show();return;}int target=pos+(w==1?-1:1);if(target<0||target>=items.length())return;try{Object other=items.get(target);items.put(target,item);items.put(pos,other);collectionSave(id,items);showCollection(id);}catch(org.json.JSONException ignored){}}));View more=tools.getChildAt(tools.getChildCount()-1);more.setLayoutParams(new LinearLayout.LayoutParams(dp(32),dp(30)));myNoteFlatIcon(more,20);View accentLine=new View(this);accentLine.setBackgroundColor(green?0xfffd8c73:0xff00b0ff);LinearLayout.LayoutParams accentParams=new LinearLayout.LayoutParams(-1,Math.max(1,Math.round(getResources().getDisplayMetrics().density*0.5f)));accentParams.setMargins(dp(4),0,dp(4),dp(3));quoteCard.addView(accentLine,accentParams);if(item.optBoolean("formatted")){LinearLayout formattedBody=new LinearLayout(this);formattedBody.setOrientation(1);quoteCard.addView(formattedBody);collectionSource=source;renderBoxReading(formattedBody,value.replaceFirst("[\\s\\u00a0\\u2063]+$",""),16,myNoteEditKey(id,pos));if(formattedBody.getChildCount()>0){View first=formattedBody.getChildAt(0);if(first instanceof TextView)first.setPadding(first.getPaddingLeft(),Math.max(0,first.getPaddingTop()-dp(6)),first.getPaddingRight(),first.getPaddingBottom());View last=formattedBody.getChildAt(formattedBody.getChildCount()-1);if(last instanceof TextView)last.setPadding(last.getPaddingLeft(),last.getPaddingTop(),last.getPaddingRight(),Math.max(0,last.getPaddingBottom()-dp(8)));View firstExcerptView=formattedBody.getChildAt(0);if(firstExcerptView instanceof TextView)firstExcerptView.setPadding(firstExcerptView.getPaddingLeft(),Math.min(firstExcerptView.getPaddingTop(),dp(4)),firstExcerptView.getPaddingRight(),firstExcerptView.getPaddingBottom());}collectionAttach(formattedBody,source);}else{TextView body=text("",16);body.setText(mixedReaderDirection(readerLabelText(value)));body.setTextColor(0xff303c43);body.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);applySharedTextMetrics(body);body.setTextIsSelectable(true);collectionSelection(body,source);body.setPadding(dp(4),dp(4),dp(4),0);quoteCard.addView(body);}}}

 void showMyNoteActionGrid(java.util.function.IntConsumer callback){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(16),dp(16),dp(16),dp(16));
  AlertDialog dialog=new AlertDialog.Builder(this).setView(panel).create();
  String[] labels={"Salin ke MyNote","Buka sumber","Naik","Turun","Edit","Padam"};
  String[] icons={"▢","↗","↑","↓","✎","×"};
  int[] choices={0,3,1,2,5,4};
  for(int row=0;row<3;row++){
   LinearLayout line=new LinearLayout(this);line.setOrientation(LinearLayout.HORIZONTAL);line.setBaselineAligned(false);
   LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);if(row>0)rp.topMargin=dp(8);panel.addView(line,rp);
   for(int col=0;col<2;col++){
    int i=row*2+col;boolean danger=i==5;final int choice=choices[i];
    TextView tile=blockActionTile(icons[i],labels[i],danger?0xfffbefed:0xffedf4ef,danger?0xffd8b6b0:0xffaec8b9,danger?0xffb34b40:0xff216e4e);
    tile.setTextSize(13);tile.setPadding(dp(4),0,dp(4),0);
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(60),1);if(col==0)lp.rightMargin=dp(4);else lp.leftMargin=dp(4);line.addView(tile,lp);
    tile.setOnClickListener(v->{dialog.dismiss();callback.accept(choice);});
   }
  }
  dialog.show();
 }
 void updateMyNoteMastery(TextView view,int stage){
  int n=Math.max(0,Math.min(2,stage));
  view.setText(new String[]{"○","◉","✓"}[n]);view.setTextColor(new int[]{0xffa1a1aa,0xffb49545,0xff278454}[n]);view.setContentDescription(new String[]{"Belum dikuasai","Sedang dikuasai","Telah dikuasai"}[n]);
 }
 void showMainMenu(){
  new AlertDialog.Builder(this).setTitle("Menu DinNote")
   .setItems(new String[]{"Halaman utama","Nota","Maktabah","Tetapan","MyNote"},(dialog,which)->{
    if(which==0)home();
    else if(which==1)openSection(false);
    else if(which==2)openSection(true);
    else if(which==4)showCollections();
    else showSettings();
   }).show();
 }
 String hashPin(String pin,String salt) throws Exception{
  byte[] saltBytes=android.util.Base64.decode(salt,android.util.Base64.NO_WRAP);
  javax.crypto.spec.PBEKeySpec spec=new javax.crypto.spec.PBEKeySpec(pin.toCharArray(),saltBytes,120000,256);
  try{
   byte[] hash=javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
   return android.util.Base64.encodeToString(hash,android.util.Base64.NO_WRAP);
  }finally{spec.clearPassword();}
 }
 EditText pinField(){
  EditText input=new EditText(this);
  input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
  input.setSingleLine(true);input.setHint("PIN 4 hingga 8 digit");
  input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(8)});
  return input;
 }
 boolean validPin(String pin){return pin.matches("[0-9]{4,8}");}
 boolean verifyPin(String pin){
  try{
   String actual=hashPin(pin,prefs.getString("security_pin_salt",""));
   byte[] a=android.util.Base64.decode(actual,android.util.Base64.NO_WRAP);
   byte[] b=android.util.Base64.decode(prefs.getString("security_pin_hash",""),android.util.Base64.NO_WRAP);
   return java.security.MessageDigest.isEqual(a,b);
  }catch(Exception e){return false;}
 }
 void promptUnlock(){
  EditText input=pinField();
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("DinNote dikunci")
   .setMessage("Masukkan PIN untuk membuka Nota dan Maktabah.")
   .setView(input).setCancelable(false)
   .setPositiveButton("Buka",null)
   .setNegativeButton("Keluar",(d,w)->finish()).create();
  dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(w->{
   if(verifyPin(input.getText().toString())){dialog.dismiss();openHomeSafely();receiveBookShare();}
   else{input.setText("");input.setError("PIN tidak tepat");}
  }));
  dialog.show();
 }
 void configurePin(){
  boolean enabled=prefs.contains("security_pin_hash");
  EditText input=pinField();
  new AlertDialog.Builder(this).setTitle(enabled?"Matikan kunci PIN":"Aktifkan kunci PIN")
   .setMessage(enabled?"Masukkan PIN semasa untuk mematikan kunci.":"Tetapkan PIN 4–8 digit. Simpan PIN dengan selamat; tiada pemulihan PIN automatik.")
   .setView(input).setNegativeButton("Batal",null)
   .setPositiveButton(enabled?"Matikan":"Set PIN",(d,w)->{
    String pin=input.getText().toString();
    if(enabled){
     if(!verifyPin(pin)){Toast.makeText(this,"PIN salah; kunci masih aktif",Toast.LENGTH_LONG).show();return;}
     if(prefs.edit().remove("security_pin_hash").remove("security_pin_salt").commit())
      Toast.makeText(this,"Kunci PIN dimatikan",Toast.LENGTH_SHORT).show();
    }else{
     if(!validPin(pin)){Toast.makeText(this,"PIN mesti 4 hingga 8 digit",Toast.LENGTH_LONG).show();return;}
     try{
      byte[] salt=new byte[16];new java.security.SecureRandom().nextBytes(salt);
      String encoded=android.util.Base64.encodeToString(salt,android.util.Base64.NO_WRAP);
      if(!prefs.edit().putString("security_pin_salt",encoded).putString("security_pin_hash",hashPin(pin,encoded)).commit())
       throw new java.io.IOException("Gagal menyimpan PIN");
      Toast.makeText(this,"Kunci PIN diaktifkan",Toast.LENGTH_LONG).show();
     }catch(Exception e){Toast.makeText(this,"Gagal mengaktifkan PIN",Toast.LENGTH_LONG).show();}
    }
   }).show();
 }
 void pickHealthBackup(){
  try{Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);intent.addCategory(Intent.CATEGORY_OPENABLE);intent.setType("*/*");intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivityForResult(intent,4917);}
  catch(Exception e){Toast.makeText(this,"Pemilih fail tidak tersedia",Toast.LENGTH_SHORT).show();}
 }
 void showDataHealthCheck(){
  new AlertDialog.Builder(this).setTitle("DinNote Health Check")
   .setMessage("Semak Nota, Maktabah, Board, kotak, jadual, medan Matan dan pautan MyNote. Pemeriksaan offline tanpa mengubah data.")
   .setNeutralButton("Periksa Fail Backup",(d,w)->pickHealthBackup()).setNegativeButton("Batal",null).setPositiveButton("Mulakan Pemeriksaan",(d,w)->{
    new Thread(()->{
     final String report;
     try{report=DataHealthCheck.inspect(prefs.getAll());}
     catch(Exception e){runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())new AlertDialog.Builder(this).setTitle("Pemeriksaan tidak selesai").setMessage("Data tidak dapat diperiksa. Tiada perubahan dibuat.").setPositiveButton("Tutup",null).show();});return;}
     runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())showHealthReport(report);});
    }).start();
   }).show();
 }
 void showHealthReport(String report){
  ScrollView scroll=new ScrollView(this);LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(18),dp(8),dp(18),dp(12));scroll.addView(panel);
  String[] lines=report.split("\\n");
  for(int i=0;i<4&&i<lines.length;i+=2){LinearLayout pair=new LinearLayout(this);panel.addView(pair);for(int j=i;j<i+2&&j<lines.length;j++){TextView tile=text(lines[j].replace("Kumpulan MyNote:","MyNote:"),17);tile.setPadding(dp(10),dp(12),dp(10),dp(12));tile.setTextColor(j==3?0xff9a671b:0xff216e4e);tile.setBackground(rounded(0xffedf4ef,0xffdce5dc,8));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);lp.setMargins(dp(3),dp(3),dp(3),dp(3));pair.addView(tile,lp);}}
  java.util.HashSet<String> ordinaryTableWarnings=new java.util.HashSet<>();java.util.Map<String,?> healthSnapshot=prefs.getAll();for(String k:healthSnapshot.keySet()){if(!(k.startsWith("n_")||k.startsWith("m_"))||!(healthSnapshot.get(k) instanceof String)||Boolean.TRUE.equals(healthSnapshot.get("deleted_"+k))||"matan-v1".equals(healthSnapshot.get("book_template_"+k)))continue;StringBuilder w=new StringBuilder();DataHealthCheck.checkTables((String)healthSnapshot.get(k),String.valueOf(healthSnapshot.containsKey("title_"+k)?healthSnapshot.get("title_"+k):k),w);java.util.Collections.addAll(ordinaryTableWarnings,w.toString().split("\\n"));}
  String footer="";
  for(int i=4;i<lines.length;i++){String line=lines[i];if(line.startsWith("Pemeriksaan ini")){footer=line;continue;}if(line.trim().isEmpty()||line.contains("amaran pautan sumber tidak tersedia")||line.contains("Board tidak tersenarai:")||ordinaryTableWarnings.contains(line))continue;TextView row=text(line,13);row.setPadding(dp(8),dp(4),dp(8),dp(4));row.setTextColor(line.contains("Ralat:")?0xffa42e2e:0xff46554d);panel.addView(row);}
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Laporan Pemeriksaan Data").setView(scroll).setNeutralButton("Periksa Backup",(d,w)->pickHealthBackup()).setPositiveButton("Tutup",null).create();
  java.util.Map<String,?> boardSnapshot=prefs.getAll();
  for(String key:new java.util.TreeSet<String>(boardSnapshot.keySet())){
   if(!(key.startsWith("n_")||key.startsWith("m_"))||!(boardSnapshot.get(key) instanceof String)||Boolean.TRUE.equals(boardSnapshot.get("deleted_"+key))||"matan-v1".equals(boardSnapshot.get("book_template_"+key)))continue;
   String name=String.valueOf(boardSnapshot.containsKey("title_"+key)?boardSnapshot.get("title_"+key):key);
   StringBuilder warnings=new StringBuilder();if(DataHealthCheck.checkTables((String)boardSnapshot.get(key),name,warnings)==0)continue;
   LinearLayout group=new LinearLayout(this);group.setOrientation(1);group.setPadding(dp(10),dp(8),dp(10),dp(8));group.setBackground(rounded(0xfffcfdfa,0xffdce5dc,8));LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,-2);gp.topMargin=dp(8);panel.addView(group,gp);
   TextView heading=text("Amaran jadual",15);heading.setTextColor(0xff9a671b);group.addView(heading);group.addView(text(name,16));
   for(String warning:warnings.toString().split("\\n")){String prefix="• "+name+": ";TextView detail=text(warning.startsWith(prefix)?warning.substring(prefix.length()):warning,13);detail.setTextColor(0xff9a671b);group.addView(detail);}
   TextView open=text("↗ Buka kandungan",14);open.setPadding(0,dp(6),0,dp(6));group.addView(open);open.setOnClickListener(v->{dialog.dismiss();resumeReading(key);});
   final String tableBody=(String)boardSnapshot.get(key);
   java.util.regex.Matcher location=java.util.regex.Pattern.compile("baris (\\d+)").matcher(warnings.toString());final int warningLine=location.find()?Integer.parseInt(location.group(1)):1;
   TextView direct=text("✎ Edit jadual berkaitan",14);direct.setPadding(0,dp(6),0,dp(6));group.addView(direct);direct.setOnClickListener(v->{dialog.dismiss();if(!tableBody.equals(prefs.getString(key,""))){showDataHealthCheck();return;}int offset=healthLineOffset(tableBody,warningLine);java.util.regex.Matcher tables=SIMPLE_TABLE.matcher(tableBody);String candidate=null;while(tables.find()){if(tables.start()<=offset&&offset<=tables.end()+2){candidate=tables.group();break;}}if(candidate!=null){editSimpleTable(key,candidate);}else{openHealthLine(key,warningLine);}});
   TextView editTable=text("✎ Edit kandungan",14);editTable.setPadding(0,dp(6),0,dp(6));group.addView(editTable);editTable.setOnClickListener(v->{dialog.dismiss();editContentSafely(key,-1);});
  }

  for(String key:new java.util.TreeSet<String>(boardSnapshot.keySet())){
   if(!(key.startsWith("n_")||key.startsWith("m_"))||!(boardSnapshot.get(key) instanceof String)||Boolean.TRUE.equals(boardSnapshot.get("deleted_"+key)))continue;
   Object cat=boardSnapshot.get("cat_"+key);if(!(cat instanceof String)||DataHealthCheck.knownBoard(boardSnapshot,key,(String)cat))continue;
   String category=(String)cat;
   LinearLayout group=new LinearLayout(this);group.setOrientation(1);group.setPadding(dp(10),dp(8),dp(10),dp(8));group.setBackground(rounded(0xfffcfdfa,0xffdce5dc,8));LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,-2);gp.topMargin=dp(8);panel.addView(group,gp);
   TextView heading=text("Board tidak tersenarai",15);heading.setTextColor(0xff9a671b);group.addView(heading);
   TextView name=text(String.valueOf(boardSnapshot.containsKey("title_"+key)?boardSnapshot.get("title_"+key):key),16);group.addView(name);
   TextView path=text(category,13);path.setTextDirection(View.TEXT_DIRECTION_LTR);group.addView(path);
   TextView open=text("↗ Buka kandungan",14);open.setPadding(0,dp(12),0,dp(12));group.addView(open);open.setOnClickListener(v->{dialog.dismiss();resumeReading(key);});
   TextView fix=text("Daftar Semula Board / Pindah Board",14);fix.setPadding(0,dp(12),0,dp(12));group.addView(fix);fix.setOnClickListener(v->{dialog.dismiss();healthBoardAction(key,category);});
  }
  for(String id:collectionIds()){org.json.JSONArray items=collectionItems(id);java.util.ArrayList<Integer> positions=new java.util.ArrayList<>();
   for(int i=0;i<items.length();i++){org.json.JSONObject item=items.optJSONObject(i);if(item==null)continue;String source=item.optString("source");if((source.startsWith("n_")||source.startsWith("m_"))&&(!prefs.contains(source)||prefs.getBoolean("deleted_"+source,false)))positions.add(i);}
   if(positions.isEmpty())continue;
   LinearLayout group=new LinearLayout(this);group.setOrientation(1);group.setPadding(dp(10),dp(6),dp(10),dp(4));group.setBackground(rounded(0xfffcfdfa,0xffdce5dc,8));LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,-2);gp.topMargin=dp(8);panel.addView(group,gp);
   TextView heading=text(prefs.getString("smart_collection_name_"+id,"MyNote")+" · "+positions.size()+" amaran",15);heading.setTypeface(heading.getTypeface(),android.graphics.Typeface.BOLD);heading.setTextColor(0xff9a671b);group.addView(heading);
   for(int pos:positions){LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER_VERTICAL);group.addView(line,new LinearLayout.LayoutParams(-1,-2));TextView label=text("Petikan "+(pos+1),14);label.setTextColor(0xff9a671b);line.addView(label,new LinearLayout.LayoutParams(0,-2,1));
    TextView open=text("↗",22);open.setGravity(Gravity.CENTER);open.setContentDescription("Buka petikan "+(pos+1));line.addView(open,new LinearLayout.LayoutParams(dp(48),dp(48)));open.setOnClickListener(v->{dialog.dismiss();showCollection(id,pos);});
    TextView repair=text("⌕",24);repair.setGravity(Gravity.CENTER);repair.setContentDescription("Cari semula sumber petikan "+(pos+1));line.addView(repair,new LinearLayout.LayoutParams(dp(48),dp(48)));repair.setOnClickListener(v->{dialog.dismiss();findHealthSource(id,pos);});
   }
  }
  TextView legend=text("↗ Buka petikan     ⌕ Cari semula sumber",12);legend.setGravity(Gravity.CENTER);legend.setPadding(0,dp(10),0,0);panel.addView(legend);
  if(!footer.isEmpty()){TextView foot=text(footer,11);foot.setTextColor(0xff68746c);foot.setPadding(dp(8),dp(12),dp(8),dp(4));panel.addView(foot);}
  dialog.show();
 }
 int healthLineOffset(String body,int line){int p=0;for(int i=1;i<line;i++){int next=body.indexOf('\n',p);if(next<0)return body.length();p=next+1;}return p;}
 void openHealthLine(String key,int line){edit(key);if(editor==null||!key.equals(selected))return;final EditText target=editor;target.post(()->{if(editor!=target)return;int offset=healthLineOffset(target.getText().toString(),line);target.requestFocus();target.setSelection(Math.min(offset,target.length()));target.bringPointIntoView(offset);});}
 void healthBoardAction(String key,String category){
  String store=key.startsWith("m_")?"categories_m":"categories_n";
  new AlertDialog.Builder(this).setTitle("Pemulihan Board").setItems(new String[]{"Daftar Semula Board","Pindah Board"},(d,w)->{
   if(w==0){new AlertDialog.Builder(this).setTitle("Sahkan pendaftaran").setMessage(category).setNegativeButton("Batal",null).setPositiveButton("Daftar",(x,y)->{
    if(!prefs.contains(key)||prefs.getBoolean("deleted_"+key,false)||!category.equals(prefs.getString("cat_"+key,""))||category.contains("|"))return;
    String raw=prefs.getString(store,"");if(!DataHealthCheck.knownBoard(prefs.getAll(),key,category)){if(!prefs.edit().putString(store,raw.isEmpty()?category:raw+"|"+category).commit()){Toast.makeText(this,"Simpan gagal",Toast.LENGTH_SHORT).show();return;}}
    showDataHealthCheck();
   }).show();}else{
    java.util.ArrayList<String> choices=new java.util.ArrayList<>();choices.add("Tanpa kategori");for(String n:prefs.getString(store,"").split("\\|"))if(!n.trim().isEmpty()&&!choices.contains(n.trim()))choices.add(n.trim());
    new AlertDialog.Builder(this).setTitle("Pilih Board").setItems(choices.toArray(new String[0]),(x,y)->{String target=choices.get(y);new AlertDialog.Builder(this).setTitle("Sahkan pindah").setMessage(category+" → "+target).setNegativeButton("Batal",null).setPositiveButton("Pindah",(q,r)->{
     if(!prefs.contains(key)||prefs.getBoolean("deleted_"+key,false)||!category.equals(prefs.getString("cat_"+key,""))||!DataHealthCheck.knownBoard(prefs.getAll(),key,target))return;
     if(!prefs.edit().putString("health_board_backup_"+key,category).putString("cat_"+key,target).commit()){Toast.makeText(this,"Simpan gagal",Toast.LENGTH_SHORT).show();return;}showDataHealthCheck();
    }).show();}).setNegativeButton("Batal",null).show();
   }
  }).setNegativeButton("Batal",null).show();
 }
 String healthNormalized(String value){
  return java.text.Normalizer.normalize(value,java.text.Normalizer.Form.NFC).replaceAll("[\\p{M}\\u0640\\u200e\\u200f\\u2063]","").replaceAll("[\\s\\p{Z}]+"," ").trim();
 }
 boolean healthMatches(String body,String quote){
  if(body.contains(quote))return true;
  String needle=healthNormalized(quote);return needle.length()>=12&&healthNormalized(body).contains(needle);
 }
 void findHealthSource(String id,int pos){
  org.json.JSONObject original=collectionItems(id).optJSONObject(pos);if(original==null)return;
  String quote=cleanSelectableReadingText(original.optString("text")).trim();
  if(healthNormalized(quote).length()<12){new AlertDialog.Builder(this).setMessage("Petikan terlalu pendek untuk padanan yang selamat.").setPositiveButton("Tutup",null).show();return;}
  final String before=original.toString();final java.util.Map<String,?> snapshot=prefs.getAll();
  new Thread(()->{
   java.util.ArrayList<String> keys=new java.util.ArrayList<>(),labels=new java.util.ArrayList<>();
   for(String key:new java.util.TreeSet<String>(snapshot.keySet())){Object body=snapshot.get(key);if(!(key.startsWith("n_")||key.startsWith("m_"))||!(body instanceof String)||Boolean.TRUE.equals(snapshot.get("deleted_"+key)))continue;
    if(healthMatches((String)body,quote)){keys.add(key);labels.add(String.valueOf(snapshot.containsKey("title_"+key)?snapshot.get("title_"+key):key));}
   }
   runOnUiThread(()->{if(isFinishing()||isDestroyed())return;
    if(keys.isEmpty()){new AlertDialog.Builder(this).setTitle("Cari Semula Sumber").setMessage("Tiada padanan teks ditemui. Petikan tidak diubah.").setPositiveButton("Tutup",null).show();return;}
    new AlertDialog.Builder(this).setTitle("Pilih padanan sumber").setItems(labels.toArray(new String[0]),(d,w)->{
     String key=keys.get(w);new AlertDialog.Builder(this).setTitle("Sahkan pautan").setMessage("Pautkan petikan "+(pos+1)+" kepada "+labels.get(w)+"? Teks petikan tidak akan diubah.").setNegativeButton("Batal",null).setPositiveButton("Pautkan",(x,y)->{
      org.json.JSONArray latest=collectionItems(id);org.json.JSONObject item=latest.optJSONObject(pos);
      if(item==null||!before.equals(item.toString())||!prefs.contains(key)||prefs.getBoolean("deleted_"+key,false)||!healthMatches(prefs.getString(key,""),quote)){Toast.makeText(this,"Data berubah. Jalankan pemeriksaan semula.",Toast.LENGTH_LONG).show();return;}
      try{item.put("source",key);item.put("title",prefs.getString("title_"+key,labels.get(w)));if(!prefs.edit().putString("health_relink_backup_"+id,prefs.getString("smart_collection_"+id,"[]")).putString("smart_collection_"+id,latest.toString()).commit()){Toast.makeText(this,"Simpan gagal",Toast.LENGTH_SHORT).show();return;}showCollection(id,pos);}catch(org.json.JSONException e){Toast.makeText(this,"Pautan gagal",Toast.LENGTH_SHORT).show();}
     }).show();
    }).setNegativeButton("Batal",null).show();
   });
  }).start();
 }
 void settingsGroup(LinearLayout parent,AlertDialog dialog,String heading,String[] icons,String[] labels,String[] values,int[] ids){
  LinearLayout group=new LinearLayout(this);group.setOrientation(1);group.setPadding(dp(10),dp(6),dp(10),dp(3));group.setBackground(rounded(0xfffffefd,0xffd5dfd5,14));
  LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,-2);gp.bottomMargin=dp(9);parent.addView(group,gp);
  TextView title=text(heading,15);title.setTypeface(null,android.graphics.Typeface.BOLD);title.setTextColor(0xff176b47);title.setPadding(dp(4),dp(4),dp(4),dp(6));group.addView(title);
  for(int i=0;i<labels.length;i++){
   if(i>0){View line=new View(this);line.setBackgroundColor(0xffe7ebe4);group.addView(line,new LinearLayout.LayoutParams(-1,1));}
   LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setMinimumHeight(dp(46));row.setPadding(0,dp(3),0,dp(3));group.addView(row,new LinearLayout.LayoutParams(-1,-2));
   TextView icon=text(icons[i],19);icon.setGravity(Gravity.CENTER);icon.setPadding(0,0,0,0);icon.setBackground(rounded(0xffedf3eb,0xffedf3eb,9));row.addView(icon,new LinearLayout.LayoutParams(dp(34),dp(34)));
   TextView label=text(labels[i],14);label.setTextColor(0xff263b32);label.setTypeface(null,android.graphics.Typeface.BOLD);label.setPadding(dp(9),0,dp(5),0);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
   TextView value=text(values[i]+"  ›",12);value.setTextColor(0xff63776c);value.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);value.setPadding(0,0,dp(2),0);value.setMaxWidth(dp(125));row.addView(value,new LinearLayout.LayoutParams(-2,-2));
   final int action=ids[i];row.setContentDescription(labels[i]+", "+values[i]);row.setOnClickListener(v->{if(action==5||action==10){dialog.dismiss();runSettingsAction(action);}else runSettingsAction(action);});applyTouchFeedback(row);
  }
 }
 void showSettings(){
  showSettingsAt(0);
 }
 void showSettingsAt(int scrollY){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setBackgroundColor(0xfff6f7f2);
  LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.setPadding(dp(10),dp(5),dp(10),dp(4));
  TextView close=text("‹",28);close.setTextColor(0xff176b47);close.setGravity(Gravity.CENTER);close.setPadding(0,0,0,0);header.addView(close,new LinearLayout.LayoutParams(dp(40),dp(40)));close.setContentDescription("Kembali");
  View leftLine=new View(this);leftLine.setBackgroundColor(0xffc5a66b);header.addView(leftLine,new LinearLayout.LayoutParams(0,dp(1),1));
  TextView title=text("◇  Tetapan DinNote  ◇",17);title.setTextColor(0xff176b47);title.setTypeface(null,android.graphics.Typeface.BOLD);title.setGravity(Gravity.CENTER);title.setPadding(dp(12),dp(6),dp(12),dp(6));title.setBackground(rounded(0xfffffefd,0xffc5a66b,6));header.addView(title,new LinearLayout.LayoutParams(-2,-2));
  View rightLine=new View(this);rightLine.setBackgroundColor(0xffc5a66b);header.addView(rightLine,new LinearLayout.LayoutParams(0,dp(1),1));
  header.addView(new View(this),new LinearLayout.LayoutParams(dp(40),1));panel.addView(header);
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);LinearLayout content=new LinearLayout(this);content.setOrientation(1);content.setPadding(dp(8),dp(10),dp(8),dp(6));scroll.addView(content);panel.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  AlertDialog dialog=new AlertDialog.Builder(this).setView(panel).create();settingsScreen=dialog;settingsScroll=scroll;close.setOnClickListener(v->dialog.dismiss());dialog.setOnDismissListener(d->{if(settingsScreen==dialog){settingsScreen=null;settingsScroll=null;}});
  int[] sizes={14,16,18,22};String reader=sizes[Math.max(0,Math.min(3,prefs.getInt("reader_font_level",1)))]+" sp";String edit=sizes[Math.max(0,Math.min(3,prefs.getInt("editor_font_level",1)))]+" sp";
  String version="Tidak diketahui";try{version=getPackageManager().getPackageInfo(getPackageName(),0).versionName;}catch(Exception ignored){}
  settingsGroup(content,dialog,"Paparan & Editor",new String[]{"▤","Aa","✎","◷"},new String[]{"Paparkan petikan isi","Saiz tulisan bacaan","Saiz tulisan editor","Tempoh Skrin Hidup"},new String[]{prefs.getBoolean("show_list_preview",true)?"ON":"OFF",reader,edit,screenTimerLabels[screenTimerIndex()]},new int[]{8,0,1,11});
  settingsGroup(content,dialog,"Pengurusan Data",new String[]{"↑","↓","⇥","✓","↻","▣"},new String[]{"Backup ke fail","Restore daripada fail","Import kandungan JSON","Pemeriksaan Data","Recovery Center","Tong sampah"},new String[]{"Simpan","Pulihkan","Import","Semak","Buka","Buka"},new int[]{2,3,4,9,10,5});
  settingsGroup(content,dialog,"Keselamatan",new String[]{"◉"},new String[]{"Kunci PIN aplikasi"},new String[]{prefs.contains("security_pin_hash")?"Aktif":"Tidak aktif"},new int[]{6});
  settingsGroup(content,dialog,"Maklumat Aplikasi",new String[]{"ⓘ"},new String[]{"Versi DinNote"},new String[]{version},new int[]{7});
  dialog.show();if(dialog.getWindow()!=null){dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0xfff6f7f2));dialog.getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);dialog.getWindow().setLayout(-1,-1);}scroll.post(()->scroll.scrollTo(0,scrollY));
 }
 AlertDialog settingsScreen;
 ScrollView settingsScroll;
 void refreshSettingsScreen(){if(settingsScreen==null||!settingsScreen.isShowing())return;int y=settingsScroll==null?0:settingsScroll.getScrollY();settingsScreen.dismiss();showSettingsAt(y);}
 void runSettingsAction(int which){
    if(which==0){
     new AlertDialog.Builder(this).setTitle("Saiz tulisan Nota dan Maktabah")
      .setSingleChoiceItems(new String[]{"14 sp","16 sp","18 sp","22 sp"},
       Math.max(0,Math.min(3,prefs.getInt("reader_font_level",1))),(d,choice)->{
        prefs.edit().putInt("reader_font_level",choice).apply();
        d.dismiss();
        Toast.makeText(this,"Saiz tulisan bacaan dikemas kini",Toast.LENGTH_SHORT).show();refreshSettingsScreen();
       }).setNegativeButton("Batal",null).show();
    }else if(which==1){
     new AlertDialog.Builder(this).setTitle("Saiz tulisan editor")
      .setSingleChoiceItems(new String[]{"14 sp","16 sp","18 sp","22 sp"},
       Math.max(0,Math.min(3,prefs.getInt("reader_font_level",1))),(d,choice)->{
        prefs.edit().putInt("reader_font_level",choice).putInt("editor_font_level",choice).apply();
        d.dismiss();
        if(editor!=null)editor.setTextSize(new int[]{14,16,18,22}[choice]);
        Toast.makeText(this,"Saiz tulisan editor dikemas kini",Toast.LENGTH_SHORT).show();refreshSettingsScreen();
       }).setNegativeButton("Batal",null).show();
    }else if(which==2)startBackup();
    else if(which==3)startRestore();
    else if(which==4)startContentImport();
    else if(which==5)showTrash();
    else if(which==6)configurePin();
    else if(which==9)showDataHealthCheck();
    else if(which==10)showRecoveryCenter();
    else if(which==11){new AlertDialog.Builder(this).setTitle("Tempoh Skrin Hidup").setSingleChoiceItems(screenTimerLabels,screenTimerIndex(),(d,c)->{prefs.edit().putInt("screen_on_timer_index",c).apply();restartScreenTimer();d.dismiss();refreshSettingsScreen();}).setNegativeButton("Batal",null).show();}
    else if(which==8){new AlertDialog.Builder(this).setTitle("Paparkan petikan isi").setSingleChoiceItems(new String[]{"ON","OFF"},prefs.getBoolean("show_list_preview",true)?0:1,(d,c)->{prefs.edit().putBoolean("show_list_preview",c==0).apply();d.dismiss();home();refreshSettingsScreen();}).setNegativeButton("Batal",null).show();}
    else{
     String version="Tidak diketahui";
     try{
      version=getPackageManager().getPackageInfo(getPackageName(),0).versionName;
     }catch(Exception ignored){}
     new AlertDialog.Builder(this).setTitle("Mengenai DinNote")
      .setMessage("DinNote "+version+"\\nNota dan Maktabah\\nOCR ditangguhkan.")
      .setPositiveButton("Tutup",null).show();
    }

 }
 
  void searchNotesDialog(){
  final EditText field=new EditText(this);field.setSingleLine(true);field.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);field.setHint("Cari tajuk atau kandungan nota");field.setContentDescription("Carian tajuk dan kandungan");
  LinearLayout wrapper=new LinearLayout(this);wrapper.setPadding(dp(20),dp(6),dp(20),0);wrapper.addView(field,new LinearLayout.LayoutParams(-1,-2));
  new AlertDialog.Builder(this).setTitle("Carian DinNote").setView(wrapper)
   .setPositiveButton("Cari",(dialog,which)->{
    String query=field.getText().toString().trim();
    if(query.isEmpty())return;
    if(items==null){openSection(false);}
    if(items!=null)list(query);
   }).setNegativeButton("Batal",null).show();
 }
 
 void appendQurtubiLecture(){
 if(true){String id="m_qurtubi_fatihah_1";String existing=prefs.getString(id,"");if(!prefs.getBoolean("deleted_"+id,false)&&!existing.trim().isEmpty()&&!existing.contains("الْفَوَائِدُ — Pengajaran")){prefs.edit().putString(id,existing+"\n\n---TERJEMAHAN---\nTerjemahan Melayu: Menurut ulama yang dinukilkan, basmalah merupakan sumpah daripada Tuhan kita yang diturunkan pada permulaan setiap surah, menegaskan kebenaran kandungannya serta pemenuhan janji, kelembutan dan kebaikan-Nya. Basmalah dikurniakan kepada umat ini selepas Nabi Sulaiman عليه السلام. Sebahagian ulama menyatakan bahawa basmalah merangkumi seluruh syariat kerana menunjukkan kepada Zat dan sifat Allah; al-Qurthubi membenarkan pandangan ini.\n---SYARAHAN---\n1. Basmalah dan keyakinan: Tafsiran sumpah ini ialah pandangan ulama yang dinukilkan oleh al-Qurthubi, bukan lafaz hadis qudsi.\n2. Janji Allah: Lafaz وَعْدِي وَلُطْفِي وَبِرِّي mengingatkan kita kepada janji, kelembutan dan kebaikan Allah. Pertolongan-Nya tidak semestinya datang dalam bentuk yang kita jangkakan.\n3. Basmalah menghimpunkan asas syariat: Nama Allah menunjukkan kepada Zat-Nya, manakala al-Rahman dan al-Rahim menunjukkan sifat rahmat-Nya. Ini bukan bermaksud semua hukum terperinci terkandung secara lafaz dalam basmalah.\n---DALIL---\nوَمَنْ أَصْدَقُ مِنَ اللَّهِ حَدِيثًا\nSiapakah yang lebih benar perkataannya daripada Allah? (al-Nisa’: 87)\nإِنَّهُ مِنْ سُلَيْمَانَ وَإِنَّهُ بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ\nSesungguhnya surat itu daripada Sulaiman dan sesungguhnya ia dengan nama Allah Yang Maha Pemurah lagi Maha Penyayang. (al-Naml: 30)\n---IKTIBAR---\nالْفَوَائِدُ — Pengajaran\n1. Biasakan menyebut nama Allah sebelum melakukan pekerjaan yang baik.\n2. Jangan berputus asa daripada rahmat Allah ketika menghadapi kesusahan.\n3. Yakin kepada janji Allah walaupun hasil usaha belum kelihatan.\n4. Didik keluarga mengenal Allah melalui rahmat dan kebaikan-Nya.\n5. Usaha bersungguh-sungguh, tetapi jangan bergantung kepada usaha semata-mata.\n\nالْعِبَرُ — Iktibar\n1. Kita sering menyebut Bismillah pada lidah. Adakah hati turut mengharapkan pertolongan Allah?\n2. Ketika urusan menjadi mudah, adakah kita mengingati Allah sebagaimana ketika menghadapi kesusahan?\n3. Jangan mengukur kasih sayang Allah hanya melalui kesenangan dunia. Kesukaran juga boleh menjadi jalan mendidik jiwa.\n4. Sebelum memulakan sesuatu, tanyalah diri: adakah pekerjaan ini diredai Allah?\n---KHULASAH---\nMulakan pekerjaan dengan nama Allah, laksanakan kerana Allah dan sandarkan hasilnya kepada Allah. Jangan sekadar menyebut nama-Nya pada lidah; hadirkan pergantungan kepada-Nya dalam hati.\n---TAMAT---").apply();}}
 }
 void seedQurtubiPosts(){
 if(!prefs.getBoolean("qurtubi_basmalah_pilot_v1",false)){String id="m_qurtubi_fatihah_1";String old="بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ\n\nالنَّصُّ الْعَرَبِيُّ\nTeks tafsir asal belum diimport.\n\nTerjemahan Indonesia\nPadanan terjemahan belum diimport.";android.content.SharedPreferences.Editor p=prefs.edit();if(!prefs.getBoolean("deleted_"+id,false)&&((!prefs.contains(id)&&!prefs.getBoolean("qurtubi_posts_v1",false))||old.equals(prefs.getString(id,""))))p.putString(id,"بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ\n\nالْأُولَى: قَالَ الْعُلَمَاءُ: «بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ» قَسَمٌ مِنْ رَبِّنَا أَنْزَلَهُ عِنْدَ رَأْسِ كُلِّ سُورَةٍ، يُقْسِمُ لِعِبَادِهِ إِنَّ هَذَا الَّذِي وَضَعْتُ لَكُمْ يَا عِبَادِي فِي هَذِهِ السُّورَةِ حَقٌّ، وَإِنِّي أُوفِي لَكُمْ بِجَمِيعِ مَا ضَمَّنْتُ فِي هَذِهِ السُّورَةِ مِنْ وَعْدِي وَلُطْفِي وَبِرِّي. وَ«بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ» مِمَّا أَنْزَلَهُ اللَّهُ تَعَالَى فِي كِتَابِنَا وَعَلَى هَذِهِ الْأُمَّةِ خُصُوصًا بَعْدَ سُلَيْمَانَ عَلَيْهِ السَّلَامُ. وَقَالَ بَعْضُ الْعُلَمَاءِ: إِنَّ «بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ» تَضَمَّنَتْ جَمِيعَ الشَّرْعِ، لِأَنَّهَا تَدُلُّ عَلَى الذَّاتِ وَعَلَى الصِّفَاتِ، وَهَذَا صَحِيحٌ. || Pertama: Ulama berkata, lafaz Bismillahirrahmanirrahim adalah sumpah Tuhan kita yang Dia turunkan di awal setiap surah. Dia bersumpah kepada hamba-hamba-Nya: Wahai hamba-hamba-Ku, sesungguhnya yang Aku letakkan untuk kalian dalam surah ini adalah suatu kebenaran, dan Aku akan memenuhi semua yang Aku jamin dalam surah ini, yaitu janji, kelembutan-Ku dan kebaikan-Ku. Bismillahirrahmanirrahim adalah sesuatu yang Allah turunkan dalam kitab kita dan diberikan kepada umat ini, khususnya setelah diberikan kepada Sulaiman. Sebagian ulama berkata bahwa lafaz ini mengandung seluruh syariat, sebab ia menunjukkan kepada Zat dan sifat Allah. Ini adalah pendapat yang benar.\n\nRujukan: al-Qurthubi 1/91, https://shamela.ws/book/20855/97 ; edisi Indonesia hlm. 237 (teks dinormalisasi daripada OCR).").putString("title_"+id,"Tafsir al-Qurthubi — al-Fatihah, Ayat 1 (Masalah 1)").putString("cat_"+id,"Kitab-Kitab › Tafsir");p.putBoolean("qurtubi_basmalah_pilot_v1",true).apply();}

 appendQurtubiLecture();
 if(!prefs.getBoolean("qurtubi_intro_pilot_v1",false)){String id="m_qurtubi_fatihah_intro_1";android.content.SharedPreferences.Editor pilot=prefs.edit();if(!prefs.contains(id)&&!prefs.getBoolean("deleted_"+id,false))pilot.putString(id,"فَضَائِلُ الْفَاتِحَةِ وَأَسْمَاؤُهَا\n\nPermasalahan pertama — petikan percubaan\n\nAt-Tirmidzi meriwayatkan dari Ubay bin Ka'ab, dia berkata: Rasulullah SAW bersabda:\n\nمَا أَنْزَلَ اللَّهُ فِي التَّوْرَاةِ وَلَا فِي الْإِنْجِيلِ مِثْلَ أُمِّ الْقُرْآنِ، وَهِيَ السَّبْعُ الْمَثَانِي، وَهِيَ مَقْسُومَةٌ بَيْنِي وَبَيْنَ عَبْدِي، وَلِعَبْدِي مَا سَأَلَ.\n\nTerjemahan\nAllah tidak menurunkan seperti Ummul Qur'an (Al Faatihah) di dalam Taurat dan tidak (pula) di dalam Injil. Ia adalah As-Sab'u Al Matsani (tujuh ayat yang diulang), dia terbagi di antara Aku dan hamba-Ku, dan bagi hamba-Ku apa yang dia minta.\n\nRujukan: Tafsir al-Qurthubi, jilid 1, hlm. 280; At-Tirmidzi no. 3125 (menurut edisi terjemahan). Teks Arab belum disemak dengan naskhah asal.").putString("title_"+id,"Tafsir al-Qurthubi — Keutamaan al-Fatihah (Percubaan)").putString("cat_"+id,"Kitab-Kitab › Tafsir");pilot.putBoolean("qurtubi_intro_pilot_v1",true).apply();}

 if(prefs.getBoolean("qurtubi_posts_v1",false))return;
 String[] verses={"بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ","الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ","الرَّحْمَٰنِ الرَّحِيمِ","مَالِكِ يَوْمِ الدِّينِ","إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ","اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ","صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ"};
 android.content.SharedPreferences.Editor e=prefs.edit();
 for(int i=0;i<verses.length;i++){String id="m_qurtubi_fatihah_"+(i+1);if(!prefs.contains(id)&&!prefs.getBoolean("deleted_"+id,false))e.putString(id,verses[i]+"\n\nالنَّصُّ الْعَرَبِيُّ\nTeks tafsir asal belum diimport.\n\nTerjemahan Indonesia\nPadanan terjemahan belum diimport.").putString("title_"+id,"Tafsir al-Qurthubi — al-Fatihah, Ayat "+(i+1)).putString("cat_"+id,"Kitab-Kitab › Tafsir");}
 e.putBoolean("qurtubi_posts_v1",true).apply();
 }
 void addBoardTrailLink(LinearLayout trail,String label,String target,boolean active){
  TextView link=text(label,13);link.setTextColor(active?0xff243d32:0xff216e4e);link.setGravity(Gravity.CENTER_VERTICAL);link.setPadding(dp(3),0,dp(3),0);link.setSingleLine(true);
  if(active)link.setTypeface(null,android.graphics.Typeface.BOLD);
  trail.addView(link,new LinearLayout.LayoutParams(-2,-1));
  if(!active){link.setContentDescription("Buka "+label);link.setOnClickListener(v->{categoryFilter=target;prefs.edit().putString(maktabah?"board_last_m":"board_last_n",target).apply();if(maktabah)savedBooksScroll=0;else savedNotesScroll=0;notesPage(true);});}
 }
 void notesPage(){notesPage(false);}
 void seedMuqaddimahCollection(){
  if(prefs.getBoolean("muqaddimah_collection_v2",false))return;
  String board="MUQADDIMAH", id="m_muqaddimah_collection_v2";
  java.util.LinkedHashSet<String> cats=new java.util.LinkedHashSet<>();
  for(String c:prefs.getString("categories_m","").split("\\|"))if(!c.trim().isEmpty())cats.add(c.trim());
  android.content.SharedPreferences.Editor p=prefs.edit();
  String[] defaults={"⁣Kesyukuran\nالْحَمْدُ لِلَّهِ حَمْدًا كَثِيرًا طَيِّبًا مُبَارَكًا فِيهِ، كَمَا يُحِبُّ رَبُّنَا وَيَرْضَى.\n\nTerjemahan: Segala puji bagi Allah dengan pujian yang banyak, baik dan diberkati, sebagaimana disukai dan diredai Tuhan kita.\nSumber: Lafaz pujian umum.","⁣Selawat ringkas\nاللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى سَيِّدِنَا مُحَمَّدٍ، وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِينَ.\n\nTerjemahan: Ya Allah, limpahkan selawat dan salam kepada Nabi Muhammad, keluarga dan seluruh sahabatnya.\nSumber: Susunan selawat umum.","⁣Pembukaan khutbah hajat (petikan)\nإِنَّ الْحَمْدَ لِلَّهِ، نَسْتَعِينُهُ وَنَسْتَغْفِرُهُ، وَنَعُوذُ بِاللَّهِ مِنْ شُرُورِ أَنْفُسِنَا، مَنْ يَهْدِهِ اللَّهُ فَلَا مُضِلَّ لَهُ، وَمَنْ يُضْلِلْ فَلَا هَادِيَ لَهُ.\n\nTerjemahan: Sesungguhnya segala puji bagi Allah. Kita memohon pertolongan dan keampunan-Nya serta berlindung kepada-Nya daripada kejahatan diri. Sesiapa yang Allah beri petunjuk, tiada yang dapat menyesatkannya; sesiapa yang disesatkan-Nya, tiada yang dapat memberinya petunjuk.\nSumber: Petikan khutbah hajat; riwayat Abu Dawud, 2118.","⁣Majlis ilmu\nالْحَمْدُ لِلَّهِ الَّذِي وَفَّقَنَا لِطَلَبِ الْعِلْمِ، وَالصَّلَاةُ وَالسَّلَامُ عَلَى سَيِّدِنَا مُحَمَّدٍ، وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِينَ.\n\nTerjemahan: Segala puji bagi Allah yang memberi kita taufik untuk menuntut ilmu. Selawat dan salam ke atas Nabi Muhammad, keluarga dan seluruh sahabatnya.\nSumber: Susunan umum, bukan petikan hadis.\n\n⁣Nikmat iman dan Islam\nالْحَمْدُ لِلَّهِ الَّذِي أَنْعَمَ عَلَيْنَا بِنِعْمَةِ الْإِيمَانِ وَالْإِسْلَامِ، وَهَدَانَا إِلَى صِرَاطِهِ الْمُسْتَقِيمِ، وَالصَّلَاةُ وَالسَّلَامُ عَلَى سَيِّدِنَا مُحَمَّدٍ، وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِينَ.\n\nTerjemahan: Segala puji bagi Allah yang mengurniakan nikmat iman dan Islam serta membimbing kita ke jalan-Nya yang lurus. Selawat dan salam ke atas Nabi Muhammad, keluarga dan sahabatnya.\nSumber: Susunan umum.","⁣Doa memohon kelapangan\nرَبِّ اشْرَحْ لِي صَدْرِي، وَيَسِّرْ لِي أَمْرِي، وَاحْلُلْ عُقْدَةً مِنْ لِسَانِي، يَفْقَهُوا قَوْلِي.\n\nTerjemahan: Wahai Tuhanku, lapangkan dadaku, mudahkan urusanku dan lepaskan kekakuan lidahku agar mereka memahami perkataanku.\nSumber: Surah Taha 20:25–28.","⁣Doa kebaikan dunia dan akhirat\nرَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ.\n\nTerjemahan: Wahai Tuhan kami, berikanlah kami kebaikan di dunia dan akhirat serta peliharalah kami daripada azab neraka.\nSumber: Surah al-Baqarah 2:201."};
  StringBuilder body=new StringBuilder();
  for(int i=0;i<defaults.length;i++){
   String oldId="m_muqaddimah_v1_"+i;
   if(prefs.getBoolean("deleted_"+oldId,false))continue;
   String value=prefs.getString(oldId,defaults[i]);
   if(body.length()>0)body.append("\n\n");
   body.append(value);
   if(prefs.contains(oldId)){
    p.remove(oldId).remove("title_"+oldId).remove("cat_"+oldId);
   }
  }
  for(String c:new java.util.ArrayList<String>(cats)){
   if(!c.equals("Muqaddimah & Doa")&&!c.startsWith("Muqaddimah & Doa › "))continue;
   boolean used=false;
   for(java.util.Map.Entry<String,?> e:prefs.getAll().entrySet()){
    if(!e.getKey().startsWith("cat_m_")||!c.equals(e.getValue()))continue;
    String post=e.getKey().substring(4);
    if(!post.matches("m_muqaddimah_v1_[0-5]")&&prefs.contains(post)){used=true;break;}
   }
   if(!used)cats.remove(c);
  }
  cats.add(board);
  if(!prefs.contains(id)&&!prefs.getBoolean("deleted_"+id,false)&&body.length()>0)
   p.putString(id,body.toString()).putString("title_"+id,"Koleksi Muqaddimah Kuliah").putString("cat_"+id,board);
  p.putString("categories_m",android.text.TextUtils.join("|",cats)).putBoolean("muqaddimah_collection_v2",true).putBoolean("muqaddimah_collection_v1",true).apply();
 }
 void notesPage(boolean keepBoards){crossVisits.clear();crossRestore=null;if(maktabah){seedQurtubiPosts();seedMuqaddimahCollection();}editor=null;titleEditor=null;categoryPicker=null;selected=null;
  LinearLayout existing=keepBoards&&root!=null?root.findViewWithTag("board_list_pane"):null;
  if(existing==null)base("DinNote");
  LinearLayout listHost=root;
  if(existing!=null){listHost=existing;listHost.removeAllViews();refreshBoardSelection(root);}
  else if(homeWindowWidthDp()>=440){
   LinearLayout split=new LinearLayout(this);root.addView(split,new LinearLayout.LayoutParams(-1,0,1));
   ScrollView boards=new ScrollView(this);boards.setTag("board_split_left");split.addView(boards,new LinearLayout.LayoutParams(0,-1,1));
   LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(8),dp(8),dp(8),dp(8));boards.addView(panel);
   renderHomeBoards(panel,false);renderHomeBoards(panel,true);
   rememberBoardScroll(boards,"board_scroll_split");
   android.widget.FrameLayout divider=new android.widget.FrameLayout(this);divider.setContentDescription("Tarik untuk laras kelebaran panel");divider.setTag("board_split_divider");
   divider.setBackgroundColor(Color.TRANSPARENT);
   split.addView(divider,new LinearLayout.LayoutParams(dp(5),-1));
   listHost=new LinearLayout(this);listHost.setOrientation(1);listHost.setTag("board_list_pane");split.addView(listHost,new LinearLayout.LayoutParams(0,-1,1));
   final LinearLayout rightPane=listHost;
   float ratio=Math.max(0.30f,Math.min(0.65f,prefs.getFloat("board_split_ratio",0.5f)));
   boards.setLayoutParams(new LinearLayout.LayoutParams(0,-1,ratio));
   rightPane.setLayoutParams(new LinearLayout.LayoutParams(0,-1,1f-ratio));
   if(prefs.getBoolean("board_split_hidden",false)){boards.setVisibility(View.GONE);divider.setVisibility(View.GONE);}

   divider.setOnTouchListener(new View.OnTouchListener(){
    float startX,startRatio,currentRatio;
    public boolean onTouch(View v,android.view.MotionEvent e){
     int width=split.getWidth()-divider.getWidth();if(width<=0)return false;
     switch(e.getActionMasked()){
      case android.view.MotionEvent.ACTION_DOWN:
       startX=e.getRawX();startRatio=boards.getWidth()/(float)width;currentRatio=startRatio;v.getParent().requestDisallowInterceptTouchEvent(true);return true;
      case android.view.MotionEvent.ACTION_MOVE:
       float min=Math.min(0.5f,Math.max(0.30f,dp(145)/(float)width));
       float max=Math.max(min,Math.min(0.65f,1f-dp(220)/(float)width));
       currentRatio=Math.max(min,Math.min(max,startRatio+(e.getRawX()-startX)/width));
       boards.setLayoutParams(new LinearLayout.LayoutParams(0,-1,currentRatio));
       rightPane.setLayoutParams(new LinearLayout.LayoutParams(0,-1,1f-currentRatio));return true;
      case android.view.MotionEvent.ACTION_UP:
      case android.view.MotionEvent.ACTION_CANCEL:
       prefs.edit().putFloat("board_split_ratio",currentRatio).apply();v.getParent().requestDisallowInterceptTouchEvent(false);return true;
     }return true;
    }
   });
  }
  LinearLayout tabs=new LinearLayout(this);tabs.setPadding(dp(12),dp(3),dp(12),dp(2));tabs.setGravity(Gravity.CENTER_VERTICAL);int toolbarWidth=homeWindowWidthDp()>=440?(int)(homeWindowWidthDp()*(1f-Math.max(0.30f,Math.min(0.65f,prefs.getFloat("board_split_ratio",0.5f))))):getResources().getConfiguration().screenWidthDp;boolean narrowToolbar=toolbarWidth<370;int toolbarIconWidth=narrowToolbar?36:43;TextView notes=text(toolbarWidth<300?"✎":"✎ Nota",narrowToolbar?12:13);TextView books=text(toolbarWidth<300?"▤":"▤ Maktabah",narrowToolbar?12:13);notes.setSingleLine(true);books.setSingleLine(true);notes.setAutoSizeTextTypeUniformWithConfiguration(9,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);books.setAutoSizeTextTypeUniformWithConfiguration(9,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);notes.setGravity(Gravity.CENTER);books.setGravity(Gravity.CENTER);notes.setTypeface(null,maktabah?android.graphics.Typeface.NORMAL:android.graphics.Typeface.BOLD);books.setTypeface(null,maktabah?android.graphics.Typeface.BOLD:android.graphics.Typeface.NORMAL);notes.setPadding(dp(3),0,dp(3),0);books.setPadding(dp(3),0,dp(3),0);notes.setBackground(maktabah?homeGlossy(0,12):pageGlow(0xffdcefe4,0xffcbb77e,12));notes.setTextColor(maktabah?0xff65777b:0xff566a70);notes.setContentDescription(maktabah?"Buka Nota":"Nota, bahagian dipilih");books.setBackground(maktabah?pageGlow(0xffdcefe4,0xffcbb77e,12):homeGlossy(0,12));books.setTextColor(maktabah?0xff566a70:0xff65777b);books.setContentDescription(maktabah?"Maktabah, bahagian dipilih":"Buka Maktabah");LinearLayout.LayoutParams noteTabParams=new LinearLayout.LayoutParams(0,dp(36),1f);noteTabParams.rightMargin=dp(4);tabs.addView(notes,noteTabParams);
 LinearLayout.LayoutParams bookTabParams=new LinearLayout.LayoutParams(0,dp(36),1.25f);bookTabParams.rightMargin=dp(7);tabs.addView(books,bookTabParams);
 TextView quickSearch=new TextView(this){ final android.graphics.Paint pen=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG); @Override protected void onDraw(android.graphics.Canvas canvas){super.onDraw(canvas);pen.setColor(0xff174d37);pen.setStyle(android.graphics.Paint.Style.STROKE);pen.setStrokeWidth(dp(1.6f));pen.setStrokeCap(android.graphics.Paint.Cap.ROUND);float x=getWidth()/2f-dp(2),y=getHeight()/2f-dp(2);canvas.drawCircle(x,y,dp(5),pen);canvas.drawLine(x+dp(4),y+dp(4),x+dp(8),y+dp(8),pen);} };quickSearch.setGravity(Gravity.CENTER);quickSearch.setPadding(0,0,0,0);quickSearch.setIncludeFontPadding(false);quickSearch.setTextColor(0xff566a70);quickSearch.setBackground(homeGlossy(0,12));quickSearch.setContentDescription("Cari tajuk, isi atau kategori");applyTouchFeedback(quickSearch);LinearLayout.LayoutParams quickSearchParams=new LinearLayout.LayoutParams(dp(toolbarIconWidth),dp(36));quickSearchParams.rightMargin=dp(5);tabs.addView(quickSearch,quickSearchParams);
 TextView quickAdd=text("✚",20);quickAdd.setGravity(Gravity.CENTER);quickAdd.setPadding(0,0,0,0);quickAdd.setIncludeFontPadding(false);quickAdd.setTextColor(0xff566a70);quickAdd.setBackground(homeGlossy(0,12));quickAdd.setContentDescription(maktabah?"Kitab baharu":"Nota baharu");quickAdd.setOnClickListener(v->{if(maktabah)showHomeBookTemplates();else showNoteCreationMenu();});applyTouchFeedback(quickAdd);
 LinearLayout.LayoutParams quickParams=new LinearLayout.LayoutParams(dp(toolbarIconWidth),dp(36));quickParams.rightMargin=dp(5);tabs.addView(quickAdd,quickParams);
 TextView quickCategory=text("⚙",19);quickCategory.setGravity(Gravity.CENTER);quickCategory.setPadding(0,0,0,0);quickCategory.setIncludeFontPadding(false);quickCategory.setTextColor(0xff596e75);quickCategory.setBackground(homeGlossy(0,12));quickCategory.setContentDescription("Urus kategori");quickCategory.setOnClickListener(v->manageCategories());applyTouchFeedback(quickCategory);
 LinearLayout.LayoutParams categoryButtonParams=new LinearLayout.LayoutParams(dp(toolbarIconWidth),dp(36));categoryButtonParams.rightMargin=dp(5);tabs.addView(quickCategory,categoryButtonParams);
 sortMode=prefs.getString("posting_sort_mode","New");
 TextView sort=text("↕",20);sort.setGravity(Gravity.CENTER);sort.setPadding(0,0,0,0);sort.setIncludeFontPadding(false);sort.setTextColor(0xff566a70);sort.setPadding(0,0,0,0);sort.setBackground(homeGlossy(0,12));sort.setContentDescription("Susun: "+sortMode+". Tekan untuk ubah susunan");applyTouchFeedback(sort);tabs.addView(sort,new LinearLayout.LayoutParams(dp(toolbarIconWidth),dp(36)));applyTouchFeedback(notes);applyTouchFeedback(books);notes.setOnClickListener(v->{if(maktabah)openSection(false);});books.setOnClickListener(v->{if(!maktabah)openSection(true);});EditText search=new EditText(this);search.setSingleLine(true);search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);search.setSelectAllOnFocus(false);search.setMaxLines(1);search.setTextSize(14);search.setHint(maktabah?"Cari tajuk, isi atau kategori kitab":"Cari tajuk, isi atau kategori nota");search.setContentDescription(maktabah?"Carian kitab":"Carian nota");search.setPadding(dp(16),dp(10),dp(16),dp(10));search.setBackground(rounded(0xffffffff,0xffdce7df,12));LinearLayout.LayoutParams searchParams=new LinearLayout.LayoutParams(-1,-2);searchParams.setMargins(dp(12),dp(4),dp(12),dp(2));quickSearch.setOnClickListener(v->{
  if(maktabah){showGlobalBookSearch();return;}
  EditText popupSearch=new EditText(this);popupSearch.setSingleLine(true);popupSearch.setTextSize(16);
  popupSearch.setHint(maktabah?"Cari tajuk, isi atau kategori kitab":"Cari tajuk, isi atau kategori nota");
  popupSearch.setText(search.getText());popupSearch.setSelection(popupSearch.length());
  popupSearch.setPadding(dp(16),dp(12),dp(16),dp(12));
  popupSearch.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence text,int start,int count,int after){}public void onTextChanged(CharSequence text,int start,int before,int count){search.setText(text);}public void afterTextChanged(Editable text){}});
  LinearLayout popup=new LinearLayout(this);popup.setOrientation(LinearLayout.VERTICAL);popup.setPadding(dp(16),dp(6),dp(16),0);popup.addView(popupSearch);
  new AlertDialog.Builder(this).setTitle("Carian "+(maktabah?"Maktabah":"Nota")).setView(popup)
   .setNeutralButton("Padam carian",(dialog,which)->search.setText(""))
   .setPositiveButton("Selesai",(dialog,which)->{})
   .show();
 });LinearLayout filters=new LinearLayout(this);filters.setPadding(dp(14),0,dp(14),0);filters.setGravity(Gravity.CENTER_VERTICAL);TextView folder=text((maktabah?"▤  Maktabah":"✎  Nota")+"  /",14);folder.setPadding(dp(3),0,dp(5),0);folder.setTextColor(0xff60757b);folder.setTypeface(null,android.graphics.Typeface.BOLD);filters.addView(folder);
  if(listHost!=root){
   View boardPane=root.findViewWithTag("board_split_left"),splitDivider=root.findViewWithTag("board_split_divider");
   if(boardPane!=null&&splitDivider!=null){
    TextView toggle=text(boardPane.getVisibility()==View.VISIBLE?"‹":"›",24);toggle.setGravity(Gravity.CENTER);toggle.setPadding(0,0,0,0);toggle.setIncludeFontPadding(false);toggle.setSingleLine(true);toggle.setTextColor(0xff216e4e);toggle.setBackground(homeGlossy(0,8));
    toggle.setContentDescription(boardPane.getVisibility()==View.VISIBLE?"Sembunyikan Board":"Munculkan Board");
    LinearLayout.LayoutParams toggleParams=new LinearLayout.LayoutParams(dp(32),dp(30));toggleParams.rightMargin=dp(6);filters.addView(toggle,0,toggleParams);
    applyTouchFeedback(toggle);toggle.setOnClickListener(v->{
     boolean hide=boardPane.getVisibility()==View.VISIBLE;
     boardPane.setVisibility(hide?View.GONE:View.VISIBLE);splitDivider.setVisibility(hide?View.GONE:View.VISIBLE);
     prefs.edit().putBoolean("board_split_hidden",hide).apply();
     toggle.setText(hide?"›":"‹");toggle.setContentDescription(hide?"Munculkan Board":"Sembunyikan Board");
    });
   }
  }
  Spinner catFilter=new Spinner(this,Spinner.MODE_DROPDOWN);styleBoardDropdown(catFilter);catFilter.setContentDescription("Tapis "+(maktabah?"kitab":"nota")+" mengikut kategori");ArrayList<String> cats=new ArrayList<>();cats.add("Semua");cats.addAll(categories());if(!cats.contains(categoryFilter))cats.add(categoryFilter);catFilter.setAdapter(boardDropdownAdapter(cats));int ci=cats.indexOf(categoryFilter);catFilter.setSelection(ci<0?0:ci);catFilter.setPadding(dp(4),0,dp(4),0);filters.addView(catFilter,new LinearLayout.LayoutParams(0,dp(30),1));
  if(maktabah){TextView hawasyi=text("حواشي",13);hawasyi.setGravity(Gravity.CENTER);hawasyi.setPadding(dp(4),0,dp(4),0);hawasyi.setSingleLine(true);hawasyi.setTextColor(0xff216e4e);hawasyi.setBackground(floatingActionItem(false));hawasyi.setContentDescription("Indeks Keseluruhan Nota Sampingan");LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(dp(54),dp(30));hp.leftMargin=dp(4);filters.addView(hawasyi,hp);applyTouchFeedback(hawasyi);hawasyi.setOnClickListener(v->showGlobalSideIndex(""));}
  compactSummary=null;
  if(homeWindowWidthDp()<440&&getResources().getConfiguration().screenWidthDp>=600){
   LinearLayout.LayoutParams categoryParams=(LinearLayout.LayoutParams)catFilter.getLayoutParams();
   categoryParams.width=0;categoryParams.weight=1f;catFilter.setLayoutParams(categoryParams);
   compactSummary=new LinearLayout(this);compactSummary.setGravity(Gravity.CENTER_VERTICAL);
   filters.addView(compactSummary,new LinearLayout.LayoutParams(0,-2,2f));
  }
  LinearLayout postingFrame=new LinearLayout(this);postingFrame.setOrientation(1);
  postingFrame.setBackground(pageGlow(android.graphics.Color.TRANSPARENT,0xffcbb77e,12));
  postingFrame.setPadding(dp(2),dp(2),dp(2),dp(2));
  postingFrame.setClipToPadding(true);
  LinearLayout.LayoutParams postingFrameParams=new LinearLayout.LayoutParams(-1,0,1);
  postingFrameParams.setMargins(dp(3),dp(2),dp(3),dp(2));
  listHost.addView(postingFrame,postingFrameParams);
  postingFrame.addView(filters);
  if(!categoryFilter.equals("Semua")&&!categoryFilter.equals("Tanpa kategori")){
   HorizontalScrollView trailScroll=new HorizontalScrollView(this);trailScroll.setHorizontalScrollBarEnabled(false);
   LinearLayout trail=new LinearLayout(this);trail.setGravity(Gravity.CENTER_VERTICAL);trail.setPadding(dp(14),0,dp(14),0);trailScroll.addView(trail);
   ArrayList<String> chain=new ArrayList<>();for(String n=categoryFilter;!n.isEmpty();n=boardParent(n))chain.add(0,n);
   addBoardTrailLink(trail,maktabah?"Maktabah":"Nota","Semua",false);
   for(String node:chain){TextView sep=text(" › ",13);sep.setPadding(dp(2),0,dp(2),0);sep.setTextColor(0xff87958c);trail.addView(sep);addBoardTrailLink(trail,boardLeaf(node),node,node.equals(categoryFilter));}
   postingFrame.addView(trailScroll,new LinearLayout.LayoutParams(-1,dp(24)));trailScroll.post(()->trailScroll.fullScroll(View.FOCUS_RIGHT));
  }
  sort.setOnClickListener(v->{
   String[] choices={"New","Old","Latest Updated","Tajuk A–Z","Kerap dibuka"};
   CharSequence[] labels=new CharSequence[choices.length];
   for(int i=0;i<choices.length;i++){
    android.text.SpannableString label=new android.text.SpannableString(choices[i]+(choices[i].equals(sortMode)?"  ✓":""));
    if(choices[i].equals(sortMode))label.setSpan(new android.text.style.ForegroundColorSpan(0xff176b47),label.length()-1,label.length(),0);
    labels[i]=label;
   }
   new AlertDialog.Builder(this).setTitle("Susunan").setItems(labels,(d,i)->{sortMode=choices[i];prefs.edit().putString("posting_sort_mode",sortMode).apply();sort.setContentDescription("Susun: "+sortMode+". Tekan untuk ubah susunan");list(search.getText().toString());}).show();
  });
  View line=new View(this);line.setBackgroundColor(0xffd0d7de);postingFrame.addView(line,new LinearLayout.LayoutParams(-1,1));ScrollView sc=new ScrollView(this);listScroll=sc;sc.setOverScrollMode(View.OVER_SCROLL_NEVER);sc.setFillViewport(true);sc.setVerticalScrollBarEnabled(true);items=new LinearLayout(this);items.setOrientation(1);items.setPadding(0,0,0,dp(12));sc.addView(items);postingFrame.addView(sc,new LinearLayout.LayoutParams(-1,0,1));listHost.addView(tabs,new LinearLayout.LayoutParams(-1,-2));catFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){}public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){categoryFilter=cats.get(pos);prefs.edit().putString(maktabah?"board_last_m":"board_last_n",categoryFilter).apply();list(search.getText().toString());}});search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){list(s.toString());}public void afterTextChanged(Editable e){}});list("");
 int restoreY=maktabah?savedBooksScroll:savedNotesScroll;
 sc.post(()->sc.scrollTo(0,Math.max(0,restoreY)));
 }

 int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
 int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
 android.graphics.drawable.GradientDrawable silverGradient(int radius){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{0xffffffff,0xfffcfcfd,0xfff1f2f4});d.setCornerRadius(dp(radius));d.setStroke(dp(1),0xffe1e4e8);return d;}
 android.graphics.drawable.GradientDrawable subtleNoteBorder(int radius){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(Color.WHITE);d.setCornerRadius(dp(radius));d.setStroke(Math.max(1,dp(0.5f)),0xffd0d7de);return d;}
 TextView dashboardText(String value,int size,boolean bold){TextView t=text(value,size);t.setPadding(dp(10),dp(8),dp(10),dp(8));if(bold)t.setTypeface(null,1);return t;}
 LinearLayout dashboardCard(){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(14),dp(12),dp(14),dp(12));android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(Color.WHITE);bg.setCornerRadius(dp(17));bg.setStroke(dp(1),0xffe1e5e4);c.setBackground(bg);c.setElevation(dp(3));return c;}
 void applyTouchFeedback(View view){
  view.setClickable(true);
  view.setFocusable(true);
  android.util.TypedValue value=new android.util.TypedValue();
  if(getTheme().resolveAttribute(android.R.attr.selectableItemBackground,value,true)
     && value.resourceId!=0){
   view.setForeground(getDrawable(value.resourceId));
  }
 }
 void openSection(boolean books){sectionOpen=true;maktabah=books;categoryFilter=prefs.getString(books?"board_last_m":"board_last_n","Semua");if(!categoryFilter.equals("Semua")&&!categories().contains(categoryFilter)){boolean found=false;for(String c:categories())for(String p=boardParent(c);!p.isEmpty();p=boardParent(p))if(p.equals(categoryFilter))found=true;if(!found)categoryFilter="Semua";}notesPage();}
 String smartPasteText(String value){
  // Conservative cleanup: preserve Arabic harakat, headings, lists and paragraph breaks.
  String clean=value.replace("\r\n","\n").replace('\r','\n').replace('\u00a0',' ');
  clean=clean.replaceAll("[ \t]+(?=\n)","").replaceAll("\n{4,}","\n\n\n");
  return clean;
 }
 // One editable Maktabah posting supplies all home wisdom entries.
 // Each ---HIKMAH--- begins a separate short entry; no extra posts required.
 java.util.ArrayList<String> homeWisdomEntries(){
  final String key="m_hikmah_ringkas";
  if(!prefs.contains(key)&&!prefs.getBoolean("deleted_"+key,false)){
   prefs.edit().putString(key,
    "---HIKMAH---\\nإِنَّ مَعَ الْعُسْرِ يُسْرًا\\nسورة الشرح: ٦\\n\\n"+
    "---HIKMAH---\\nرَبِّ زِدْنِي عِلْمًا\\nسورة طه: ١١٤")
    .putString("title_"+key,"Mutiara Hikmah").putString("cat_"+key,"Kalam Hikmah").apply();
  }
  java.util.ArrayList<String> entries=new java.util.ArrayList<>();
  String source=prefs.getString(key,"");
  for(String section:source.split("---HIKMAH---")){
   String clean=section.replaceAll("(?s)<[^>]*>","").trim();
   if(clean.length()>0&&clean.length()<=280)entries.add(clean);
  }
  if(entries.isEmpty())entries.add("Tambah teks Arab melalui posting Mutiara Hikmah dalam Maktabah.");
  return entries;
 }
 void setHomeWisdomText(TextView target,String entry){
  // Home preview shows Arabic only. Keep translation and source intact in the editable Maktabah post.
  StringBuilder arabic=new StringBuilder();
  for(String line:entry.split("\\r?\\n")){
   String clean=line.trim();
   if(clean.isEmpty())continue;
   // Stop at the first non-Arabic line (Malay translation or source metadata).
   if(!clean.matches(".*[\u0600-\u06FF].*"))break;
   if(arabic.length()>0)arabic.append('\n');
   arabic.append(clean);
  }
  target.setText(arabic.length()>0?arabic.toString():entry.split("\\r?\\n",2)[0].trim());
 }
 // Original generated transparent PNG, embedded for offline use without external requests.
 class WisdomGlowFrame extends android.graphics.drawable.Drawable {
  final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
  @Override public void draw(android.graphics.Canvas canvas){
   android.graphics.Rect b=getBounds();if(b.width()<2||b.height()<2)return;
   float radius=dp(11);android.graphics.RectF rect=new android.graphics.RectF(b.left+1,b.top+1,b.right-1,b.bottom-1);
   paint.setShader(null);paint.setStyle(android.graphics.Paint.Style.FILL);paint.setColor(0xfffcf8ed);canvas.drawRoundRect(rect,radius,radius,paint);
   paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setStrokeWidth(1f);paint.setColor(0xffd8c69c);canvas.drawRoundRect(rect,radius,radius,paint);
   float phase=(android.os.SystemClock.uptimeMillis()%8500L)/8500f;
   android.graphics.Path path=new android.graphics.Path();path.addRoundRect(rect,radius,radius,android.graphics.Path.Direction.CW);
   android.graphics.PathMeasure measure=new android.graphics.PathMeasure(path,true);float length=measure.getLength();float[] pos=new float[2];
   float glowRadius=dp(62);
   for(int i=0;i<4;i++){
    float offset=((phase+i*0.25f)%1f)*length;measure.getPosTan(offset,pos,null);
    int[] colors=i%2==0?new int[]{0xff07864d,0xcc35b77b,0x0035b77b}:new int[]{0xffc58b0b,0xeef3c342,0x00f3c342};
    paint.setShader(new android.graphics.RadialGradient(pos[0],pos[1],glowRadius,colors,new float[]{0f,0.42f,1f},android.graphics.Shader.TileMode.CLAMP));
    paint.setStrokeWidth(Math.max(1.5f,dp(1)*1.15f));canvas.drawPath(path,paint);
   }
   paint.setShader(null);
   if(isVisible()&&getCallback()!=null)scheduleSelf(tick,android.os.SystemClock.uptimeMillis()+50L);
  }
  final Runnable tick=()->invalidateSelf();
  @Override public boolean setVisible(boolean visible,boolean restart){if(!visible)unscheduleSelf(tick);boolean changed=super.setVisible(visible,restart);if(visible)invalidateSelf();return changed;}
  @Override public void setAlpha(int a){paint.setAlpha(a);}
  @Override public void setColorFilter(android.graphics.ColorFilter f){paint.setColorFilter(f);}
  @Override public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
 }
 class PostingOutline extends android.graphics.drawable.Drawable {
  private final boolean book;
  private final android.graphics.Paint p=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
  PostingOutline(boolean book){this.book=book;p.setColor(0xff536a5c);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(1.35f);p.setStrokeCap(android.graphics.Paint.Cap.ROUND);p.setStrokeJoin(android.graphics.Paint.Join.ROUND);}
  @Override public void draw(android.graphics.Canvas c){android.graphics.Rect b=getBounds();c.save();c.translate(b.left,b.top);c.scale(b.width()/24f,b.height()/24f);android.graphics.Path q=new android.graphics.Path();
   if(book){q.moveTo(12,5);q.cubicTo(8,2,4,3,2,4);q.lineTo(2,19);q.cubicTo(6,17,9,18,12,20);q.cubicTo(15,18,18,17,22,19);q.lineTo(22,4);q.cubicTo(18,3,15,2,12,5);q.close();c.drawPath(q,p);c.drawLine(12,5,12,20,p);}
   else{q.moveTo(5,3);q.lineTo(14,3);q.lineTo(19,8);q.lineTo(19,12);q.moveTo(19,8);q.lineTo(14,8);q.lineTo(14,3);q.moveTo(5,3);q.lineTo(5,21);q.lineTo(12,21);c.drawPath(q,p);c.drawLine(8,10,12,10,p);c.drawLine(8,14,12,14,p);q.reset();q.moveTo(13,19);q.lineTo(14,15);q.lineTo(20,9);q.lineTo(23,12);q.lineTo(17,18);q.close();c.drawPath(q,p);}
   c.restore();}
  @Override public void setAlpha(int a){p.setAlpha(a);invalidateSelf();}
  @Override public void setColorFilter(android.graphics.ColorFilter f){p.setColorFilter(f);invalidateSelf();}
  @Override public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
 }
 class LivingGradient extends android.graphics.drawable.Drawable {
  float phase=0f;final android.graphics.Paint basePaint=new android.graphics.Paint(); {basePaint.setColor(0xfff7f8f4);} final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
  @Override public void draw(android.graphics.Canvas canvas){
   android.graphics.Rect b=getBounds();float w=b.width(),h=b.height();if(w<=0||h<=0)return;
   canvas.drawRect(b,basePaint);
   // V2: visible, slow-moving emerald and gold orbs; content remains above the background.
   float radius=Math.max(w*0.82f,h*0.48f);
   float theta=phase*(float)Math.PI*2f;
   float x=w*(0.45f+0.48f*(float)Math.sin(theta));
   float y=h*(0.28f+0.24f*(float)Math.cos(theta));
   paint.setColor(0xffffffff);paint.setShader(new android.graphics.RadialGradient(x,y,radius,new int[]{0xd973cba2,0x7875cda9,0x2275cda9,0x0075cda9},new float[]{0f,0.30f,0.68f,1f},android.graphics.Shader.TileMode.CLAMP));canvas.drawRect(b,paint);
   float goldX=w*(0.55f-0.45f*(float)Math.sin(theta));
   float goldY=h*(0.64f+0.24f*(float)Math.cos(theta));
   paint.setShader(new android.graphics.RadialGradient(goldX,goldY,radius*0.85f,new int[]{0xd9ffe59a,0x78fff2c8,0x00fff2c8},null,android.graphics.Shader.TileMode.CLAMP));canvas.drawRect(b,paint);paint.setShader(null);
   // Static, subtle mosque silhouette in the shared lower background.
   canvas.save();canvas.translate(w*0.72f,h*0.99f);float u=Math.min(w,h)*0.12f;paint.setColor(0x23619b80);canvas.drawRect(-u,-u*0.55f,u,0,paint);android.graphics.Path dome=new android.graphics.Path();dome.moveTo(-u,-u*0.55f);dome.cubicTo(-u,-u*1.12f,-u*0.32f,-u*1.12f,0,-u*1.45f);dome.cubicTo(u*0.32f,-u*1.12f,u,-u*1.12f,u,-u*0.55f);dome.close();canvas.drawPath(dome,paint);for(int side:new int[]{-1,1}){float cx=side*u*1.45f;canvas.drawRect(cx-u*0.12f,-u*1.4f,cx+u*0.12f,0,paint);android.graphics.Path tip=new android.graphics.Path();tip.moveTo(cx-u*0.17f,-u*1.4f);tip.lineTo(cx,-u*1.75f);tip.lineTo(cx+u*0.17f,-u*1.4f);tip.close();canvas.drawPath(tip,paint);}canvas.restore();
  }
  @Override public void setAlpha(int alpha){} @Override public void setColorFilter(android.graphics.ColorFilter filter){} @Override public int getOpacity(){return android.graphics.PixelFormat.OPAQUE;}
 }
 void home(){
  crossVisits.clear();crossRestore=null;
  items=null;sectionOpen=false;editor=null;titleEditor=null;categoryPicker=null;selected=null;maktabah=false;
  base("DinNote");
  // V4: extend the animated emerald aura behind the home header only.
  final View homeHeader=root.getChildAt(0);
  final LivingGradient homeBackground=new LivingGradient();
  root.setBackground(homeBackground);
  homeHeader.setBackgroundColor(Color.TRANSPARENT);
  root.getChildAt(1).setBackgroundColor(Color.TRANSPARENT);
  final boolean splitHome=homeWindowWidthDp()>=440;
  LinearLayout dashboardHost=root;
  if(splitHome){
   LinearLayout split=new LinearLayout(this);root.addView(split,new LinearLayout.LayoutParams(-1,0,1));
   ScrollView boardScroll=new ScrollView(this);split.addView(boardScroll,new LinearLayout.LayoutParams(0,-1,1));
   LinearLayout boardPanel=new LinearLayout(this);boardPanel.setOrientation(1);boardPanel.setPadding(dp(8),dp(8),dp(1),dp(8));boardScroll.addView(boardPanel);
   renderHomeBoards(boardPanel,false);renderHomeBoards(boardPanel,true);
   View separator=new View(this);separator.setBackgroundColor(Color.TRANSPARENT);split.addView(separator,new LinearLayout.LayoutParams(dp(1),-1));
   dashboardHost=new LinearLayout(this);dashboardHost.setOrientation(1);split.addView(dashboardHost,new LinearLayout.LayoutParams(0,-1,1));
  }
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.setVerticalScrollBarEnabled(false);
  scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);scroll.setSmoothScrollingEnabled(true);
  dashboardHost.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout page=new LinearLayout(this);page.setOrientation(1);
  page.setPadding(dp(splitHome?2:6),0,dp(6),dp(3));page.setBackgroundColor(Color.TRANSPARENT);page.setTag("dinnote_home");
  android.animation.ValueAnimator homeGlow=android.animation.ValueAnimator.ofFloat(0f,1f);homeGlow.setDuration(4500L);homeGlow.setRepeatCount(android.animation.ValueAnimator.INFINITE);homeGlow.setRepeatMode(android.animation.ValueAnimator.RESTART);homeGlow.setInterpolator(new android.view.animation.LinearInterpolator());homeGlow.addUpdateListener(a->{if(page.isAttachedToWindow()){float phase=(float)a.getAnimatedValue();homeBackground.phase=phase;homeBackground.invalidateSelf();}});page.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){public void onViewAttachedToWindow(View v){if(!homeGlow.isStarted())homeGlow.start();}public void onViewDetachedFromWindow(View v){homeGlow.cancel();}});
  // Use the actual measured dashboard height. Avoid scaleY, synthetic spacer
  // and fixed-height wrapper: all three created a scrollable empty tail.
  scroll.addView(page,new ScrollView.LayoutParams(-1,-2));
// Rebuild Home when the measured window crosses the Fold6 column breakpoint.
   final boolean builtWide=homeWindowWidthDp()>=440;
   root.addOnLayoutChangeListener((view,left,top,right,bottom,oldLeft,oldTop,oldRight,oldBottom)->{
    if(view!=root||root.findViewWithTag("dinnote_home")==null||isFinishing()||isDestroyed())return;
    int measuredDp=Math.round((right-left)/getResources().getDisplayMetrics().density);
    if(measuredDp<=0||(measuredDp>=440)==builtWide)return;
    final LinearLayout currentRoot=root;
    currentRoot.post(()->{
     if(root!=currentRoot||root.findViewWithTag("dinnote_home")==null||isFinishing()||isDestroyed())return;
     int actualDp=Math.round(root.getWidth()/getResources().getDisplayMetrics().density);
     if(actualDp>0&&(actualDp>=440)!=builtWide)home();
    });
   });
  // The frontpage category tiles now begin directly beneath the search controls.
  int noteCount=0,bookCount=0;
  for(String postingKey:prefs.getAll().keySet()){
   if(!(prefs.getAll().get(postingKey) instanceof String)||prefs.getBoolean("deleted_"+postingKey,false))continue;
   if(postingKey.startsWith("n_"))noteCount++;
   else if(postingKey.startsWith("m_"))bookCount++;
  }
  LinearLayout tiles=new LinearLayout(this);tiles.setGravity(Gravity.CENTER_VERTICAL);tiles.setPadding(dp(splitHome?2:6),0,dp(6),dp(3));tiles.setBackgroundColor(Color.TRANSPARENT);dashboardHost.addView(tiles,splitHome?0:1,new LinearLayout.LayoutParams(-1,dp(44)));
  for(int j=0;j<2;j++){
   final boolean isBook=j==1;
   LinearLayout tile=new LinearLayout(this);tile.setGravity(Gravity.CENTER_VERTICAL);
   tile.setPadding(dp(5),0,dp(5),0);
   tile.setBackground(homeGlossy(isBook?1:0,12));tile.setElevation(dp(1));
   TextView symbol=dashboardText(isBook?"▤":"✎",20,false);
   symbol.setTextColor(0xff174d37);symbol.setTextSize(15);symbol.setPadding(0,0,dp(3),0);tile.addView(symbol);
   TextView label=dashboardText(isBook?"Maktabah":"Nota",14,false);
    label.setTypeface(android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL));
   label.setTextColor(0xff174d37);label.setSingleLine(true);label.setAutoSizeTextTypeUniformWithConfiguration(8,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);label.setPadding(0,0,0,0);
   tile.addView(label,new LinearLayout.LayoutParams(0,-2,1));
   TextView count=dashboardText(String.valueOf(isBook?bookCount:noteCount),14,true);
   count.setTextColor(0xff52725e);count.setGravity(Gravity.CENTER);count.setPadding(dp(3),0,dp(3),0);
   count.setBackground(rounded(isBook?0xffe0e5e1:0xffd0e0d5,isBook?0xffd7ded9:0xffcbdcd0,8));
   tile.addView(count,new LinearLayout.LayoutParams(-2,dp(24)));
   LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,dp(38),1);
   tp.rightMargin=dp(4);
   tiles.addView(tile,tp);tile.setFocusable(true);
   tile.setContentDescription((isBook?"Maktabah, ":"Nota, ")+(isBook?bookCount:noteCount)+" topik");
   tile.setOnClickListener(v->openSection(isBook));applyTouchFeedback(tile);
  }
  LinearLayout utilityRow=tiles;
  // Home utilities on a separate row, preserving both actions.
  TextView recentIcon=new TextView(this){
    @Override protected void onDraw(android.graphics.Canvas canvas){
     super.onDraw(canvas);
     android.graphics.Paint pen=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
     pen.setColor(0xff174d37);pen.setStyle(android.graphics.Paint.Style.STROKE);pen.setStrokeWidth(dp(1.5f));pen.setStrokeCap(android.graphics.Paint.Cap.ROUND);
     float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(getWidth(),getHeight())*.17f;
     canvas.drawCircle(x,y,r,pen);canvas.drawLine(x,y,x,y-r*.58f,pen);canvas.drawLine(x,y,x+r*.48f,y+r*.25f,pen);
    }
   };
  recentIcon.setGravity(Gravity.CENTER);recentIcon.setTextColor(0xff174d37);
  recentIcon.setBackground(homeGlossy(2,12));
  recentIcon.setContentDescription("Baru dilihat: pilih paparan");
  LinearLayout.LayoutParams recentIconParams=new LinearLayout.LayoutParams(dp(36),dp(38));
  recentIconParams.leftMargin=dp(0);utilityRow.addView(recentIcon,recentIconParams);
  recentIcon.setOnClickListener(v->new AlertDialog.Builder(this).setItems(new String[]{"Baru dilihat","Semua nota","Maktabah"},(d,i)->{if(i==2)openSection(true);else openSection(false);}).show());
  applyTouchFeedback(recentIcon);
  TextView searchIcon=new TextView(this){
   @Override protected void onDraw(android.graphics.Canvas canvas){
    super.onDraw(canvas);
    android.graphics.Paint pen=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);pen.setColor(0xff174d37);pen.setStyle(android.graphics.Paint.Style.STROKE);pen.setStrokeWidth(dp(1));pen.setStrokeCap(android.graphics.Paint.Cap.ROUND);
    float x=getWidth()/2f-dp(1),y=getHeight()/2f-dp(1);canvas.drawCircle(x,y,dp(3),pen);canvas.drawLine(x+dp(2),y+dp(2),x+dp(5),y+dp(5),pen);
   }
  };
  searchIcon.setGravity(Gravity.CENTER);searchIcon.setTextColor(0xff174d37);
  searchIcon.setBackground(homeGlossy(2,12));
  searchIcon.setContentDescription("Cari nota atau kitab");
  LinearLayout.LayoutParams searchIconParams=new LinearLayout.LayoutParams(dp(36),dp(38));
  searchIconParams.leftMargin=dp(4);utilityRow.addView(searchIcon,searchIconParams);
  searchIcon.setOnClickListener(v->{
   LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(16),dp(12),dp(16),dp(12));panel.setBackground(rounded(0xffffffff,0xffcbd8cf,16));
   AlertDialog dialog=new AlertDialog.Builder(this).setView(panel).create();
   LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);panel.addView(header);
   TextView heading=text("Carian Pintar",17);heading.setTextColor(0xff174d37);heading.setTypeface(null,1);header.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
   TextView close=text("✕",20);close.setGravity(Gravity.CENTER);header.addView(close,new LinearLayout.LayoutParams(dp(36),dp(36)));close.setOnClickListener(w->dialog.dismiss());
   EditText queryInput=new EditText(this);queryInput.setSingleLine(true);queryInput.setTextSize(15);queryInput.setHint("Cari nota atau kitab...");queryInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT);queryInput.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);queryInput.setBackground(rounded(0xffffffff,0xffd0d7de,9));queryInput.setPadding(dp(12),0,dp(12),0);
   LinearLayout.LayoutParams fieldParams=new LinearLayout.LayoutParams(-1,dp(44));fieldParams.topMargin=dp(6);panel.addView(queryInput,fieldParams);
   TextView submit=text("Cari",15);submit.setTextColor(0xffffffff);submit.setTypeface(null,1);submit.setGravity(Gravity.CENTER);submit.setBackground(rounded(0xff176b47,0xffc9a64c,10));
   LinearLayout.LayoutParams submitParams=new LinearLayout.LayoutParams(dp(104),dp(36));submitParams.gravity=Gravity.CENTER_HORIZONTAL;submitParams.topMargin=dp(12);panel.addView(submit,submitParams);
   Runnable search=()->{String q=queryInput.getText().toString().trim();if(!q.isEmpty()){dialog.dismiss();showAllSearchResults(q);}};
   submit.setOnClickListener(w->search.run());queryInput.setOnEditorActionListener((w,id,event)->{if(id==android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH){search.run();return true;}return false;});
   dialog.show();if(dialog.getWindow()!=null){dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));dialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);}queryInput.requestFocus();
  });
  applyTouchFeedback(searchIcon);
  // Compact GitHub-style shortcuts, without changing the approved header.
  LinearLayout shortcuts=new LinearLayout(this);shortcuts.setOrientation(1);
  shortcuts.setPadding(0,0,0,0);page.addView(shortcuts);
  if(false){
   LinearLayout sectionColumns=new LinearLayout(this);
   sectionColumns.setOrientation(LinearLayout.HORIZONTAL);
   LinearLayout pinnedColumn=new LinearLayout(this);pinnedColumn.setOrientation(LinearLayout.VERTICAL);
   LinearLayout updatedColumn=new LinearLayout(this);updatedColumn.setOrientation(LinearLayout.VERTICAL);
   LinearLayout.LayoutParams pinnedParams=new LinearLayout.LayoutParams(0,-2,1);
   pinnedParams.rightMargin=dp(5);
   LinearLayout.LayoutParams updatedParams=new LinearLayout.LayoutParams(0,-2,1);
   updatedParams.leftMargin=dp(5);
   sectionColumns.addView(pinnedColumn,pinnedParams);
   sectionColumns.addView(updatedColumn,updatedParams);
   shortcuts.addView(sectionColumns,new LinearLayout.LayoutParams(-1,-2));
   dashboardSection(pinnedColumn,"Nota Disemat",dashboardKeys("pinned_",true),true);
   dashboardSection(updatedColumn,"Kemaskini Terakhir",dashboardKeys("updated_",true),false);
  }else{
   dashboardSection(shortcuts,"Nota Disemat",dashboardKeys("pinned_",true),true);
   dashboardSection(shortcuts,"Kemaskini Terakhir",dashboardKeys("updated_",true),false);
  }
  String resume=prefs.getString("last_edited_key","");
  // Resume editing is available as a compact icon between the home actions.

  // Match the neutral "Terakhir dikemaskini" section rather than the darker pinned style.
  LinearLayout latestHeader=new LinearLayout(this);
  latestHeader.setGravity(Gravity.CENTER_VERTICAL);
  android.graphics.drawable.GradientDrawable latestFill=new android.graphics.drawable.GradientDrawable();latestFill.setColor(0xffeff5f0);
  latestFill.setCornerRadius(dp(8));
  latestHeader.setBackground(latestFill);
  View latestAccent=new View(this);latestAccent.setBackgroundColor(0xffc6ad70);
  LinearLayout.LayoutParams latestAccentParams=new LinearLayout.LayoutParams(dp(1),dp(15));
  latestAccentParams.leftMargin=dp(5);latestHeader.addView(latestAccent,latestAccentParams);
  boolean latestCollapsed=prefs.getBoolean("home_latest_collapsed",false);
  TextView latestHeading=dashboardText("Terkini Dimasukkan",15,false);latestHeading.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));
  latestHeading.setTextColor(0xff365c48);
  latestHeading.setIncludeFontPadding(false);
  latestHeading.setPadding(dp(8),dp(6),dp(8),dp(homeWindowWidthDp()<440?6:8));
  ImageView latestIcon=new ImageView(this);latestIcon.setImageResource(R.drawable.home_icon_history);
  LinearLayout.LayoutParams latestIconParams=new LinearLayout.LayoutParams(dp(16),dp(16));latestIconParams.leftMargin=dp(9);latestIconParams.rightMargin=dp(2);latestHeader.addView(latestIcon,latestIconParams);
  latestHeader.addView(latestHeading,new LinearLayout.LayoutParams(0,-2,1));
  LinearLayout.LayoutParams latestHeadingParams=new LinearLayout.LayoutParams(-1,-2);
  latestHeadingParams.topMargin=dp(2);latestHeadingParams.bottomMargin=dp(2);
  LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setClipToPadding(false);
  card.setBackground(homeSectionGlow());
  card.setPadding(dp(3),0,dp(3),0);
  LinearLayout.LayoutParams latestCardParams=new LinearLayout.LayoutParams(-1,-2);latestCardParams.topMargin=dp(2);page.addView(card,latestCardParams);
  card.addView(latestHeader,latestHeadingParams);
  latestHeader.setContentDescription("Terkini Dimasukkan, ketik untuk buka atau lipat");
  latestHeader.setFocusable(true);applyTouchFeedback(latestHeader);
  latestHeader.setOnClickListener(v->{prefs.edit().putBoolean("home_latest_collapsed",!latestCollapsed).apply();home();});
  LinearLayout recentNotes=new LinearLayout(this);recentNotes.setOrientation(1);
  recentNotes.setPadding(0,0,0,0);card.addView(recentNotes);
  recentNotes.setVisibility(latestCollapsed?View.GONE:View.VISIBLE);
  android.content.SharedPreferences.Editor migration=prefs.edit();
  for(java.util.Map.Entry<String,?> e:prefs.getAll().entrySet()){
   String k=e.getKey();if((k.startsWith("n_")||k.startsWith("m_"))&&e.getValue() instanceof String&&!prefs.contains("created_"+k))migration.putLong("created_"+k,prefs.getLong("updated_"+k,0L));
  }
  migration.apply();
  ArrayList<String> keys=dashboardKeys("created_",true);
  TextView latestCount=dashboardText(Math.min(3,keys.size())+" Topik",10,true);
  latestCount.setTextColor(0xff416653);latestCount.setGravity(Gravity.CENTER);
  latestCount.setPadding(dp(5),dp(3),dp(5),dp(3));
  latestCount.setBackground(homeFlatBadge());
  LinearLayout.LayoutParams latestCountParams=new LinearLayout.LayoutParams(-2,-2);
  latestCountParams.rightMargin=dp(5);
  latestHeader.addView(latestCount,latestCountParams);
  latestCount.setOnClickListener(v->latestHeader.performClick());
  TextView latestArrow=dashboardText(latestCollapsed?"▸":"▾",12,true);latestArrow.setTextColor(0xffb29a60);latestArrow.setGravity(Gravity.CENTER);latestArrow.setPadding(0,0,dp(5),0);latestHeader.addView(latestArrow,new LinearLayout.LayoutParams(-2,-2));latestArrow.setOnClickListener(v->latestHeader.performClick());
  if(keys.isEmpty()){
   TextView create=dashboardText("＋  Cipta nota pertama",13,true);create.setGravity(Gravity.CENTER);create.setMinHeight(dp(48));create.setContentDescription("Cipta nota baharu");applyTouchFeedback(create);create.setOnClickListener(v->{maktabah=false;edit(null);});recentNotes.addView(create);
   TextView emblem=dashboardText("☪\n▤",36,true);emblem.setTextColor(0xff566a70);
   emblem.setGravity(Gravity.CENTER);recentNotes.addView(emblem);
   TextView empty=dashboardText("Belum ada nota atau kitab dimasukkan",18,true);
   empty.setGravity(Gravity.CENTER);empty.setTextColor(0xff4e6269);empty.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);empty.setPadding(dp(8),dp(8),dp(8),dp(4));recentNotes.addView(empty);
   TextView hint=dashboardText("Nota atau kitab baharu akan muncul di sini.",14,false);
   hint.setGravity(Gravity.CENTER);hint.setTextColor(0xff656d76);hint.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);hint.setTextSize(13);hint.setPadding(dp(12),dp(6),dp(12),dp(12));recentNotes.addView(hint);
  }else {
   // Two balanced columns of ten on an unfolded Fold6; one column of five on narrow screens.
   boolean wide=false;
   LinearLayout columns=null,left=null,right=null;
   if(wide){
    columns=new LinearLayout(this);columns.setOrientation(LinearLayout.HORIZONTAL);
    left=new LinearLayout(this);left.setOrientation(LinearLayout.VERTICAL);
    right=new LinearLayout(this);right.setOrientation(LinearLayout.VERTICAL);
    LinearLayout.LayoutParams leftParams=new LinearLayout.LayoutParams(0,-2,1);leftParams.rightMargin=dp(5);
    LinearLayout.LayoutParams rightParams=new LinearLayout.LayoutParams(0,-2,1);rightParams.leftMargin=dp(5);
    columns.addView(left,leftParams);columns.addView(right,rightParams);
    recentNotes.addView(columns,new LinearLayout.LayoutParams(-1,-2));
   }
   for(int i=0;i<Math.min(3,keys.size());i++){
    String k=keys.get(i);String t=plainDisplayTitle(prefs.getString("title_"+k,""));
    if(t.trim().isEmpty())t="Tanpa tajuk";
    // Light emerald list: slightly larger titles, dates consistently aligned right.
    LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(7),0,dp(7),0);
    row.setBackground(homeInsetSurface(0xffffffff,0xffffffff,0xffd4ddd7,10));row.setMinimumHeight(dp(42));
    TextView item=dashboardText(t,14,false);
    item.setTextColor(0xff303b42);item.setGravity(Gravity.CENTER_VERTICAL);
    item.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
    item.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
    item.setPadding(0,dp(4),0,dp(4));item.setIncludeFontPadding(false);
    item.setMinHeight(dp(42));
    item.setTooltipText(t);item.setContentDescription(t);
    item.setSingleLine(true);item.setEllipsize(android.text.TextUtils.TruncateAt.END);
    item.setMinWidth(0);
    android.widget.ImageView dashboardRowIcon=new android.widget.ImageView(this);
    dashboardRowIcon.setImageDrawable(new PostingOutline(k.startsWith("m_")));
    dashboardRowIcon.setColorFilter(0xff536a5c);
    dashboardRowIcon.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
    LinearLayout.LayoutParams dashboardRowIconParams=new LinearLayout.LayoutParams(dp(17),dp(17));
    dashboardRowIconParams.rightMargin=dp(9);row.addView(dashboardRowIcon,dashboardRowIconParams);addHomeNoteStatus(row,k);
    row.addView(item,new LinearLayout.LayoutParams(0,-2,1));
    item.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    long when=prefs.getLong("created_"+k,0L);
    if(when>0L){
     TextView date=dashboardText(new java.text.SimpleDateFormat("dd MMM",new java.util.Locale("ms","MY")).format(new java.util.Date(when)),9,false);
     date.setTextColor(0xff416653);date.setGravity(Gravity.CENTER);date.setSingleLine(true);date.setTextDirection(View.TEXT_DIRECTION_LTR);
     date.setBackground(homeFlatBadge());date.setTextColor(0xff174d37);date.setIncludeFontPadding(false);date.setMaxLines(1);date.setEllipsize(android.text.TextUtils.TruncateAt.END);
     date.setPadding(dp(4),dp(1),dp(4),dp(1));
     LinearLayout.LayoutParams dateParams=new LinearLayout.LayoutParams(-2,-2);
     dateParams.leftMargin=dp(4);row.addView(date,dateParams);date.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);date.setContentDescription("Dimasukkan pada "+new java.text.SimpleDateFormat("dd MMMM",new java.util.Locale("ms","MY")).format(new java.util.Date(when)));
    }
    LinearLayout.LayoutParams itemParams=new LinearLayout.LayoutParams(-1,-2);
    itemParams.bottomMargin=dp(2);
    itemParams.leftMargin=0;itemParams.rightMargin=0;
    if(wide)(i<10?left:right).addView(row,itemParams);else recentNotes.addView(row,itemParams);
    applyTouchFeedback(row);row.setFocusable(true);
    row.setContentDescription("Buka "+(k.startsWith("m_")?"kitab ":"nota ")+t);
    row.setTooltipText(t);
    View.OnClickListener openRecent=v->{maktabah=k.startsWith("m_");read(k);};
    row.setOnClickListener(openRecent);
    row.setOnLongClickListener(v->{showDashboardActions(k);return true;});
    item.setOnClickListener(openRecent);
    for(int child=0;child<row.getChildCount();child++){
     View childView=row.getChildAt(child);
     childView.setOnClickListener(openRecent);
     childView.setOnLongClickListener(v->{showDashboardActions(k);return true;});
    }
   }
  }
  dashboardMatanHistory(page);
  TextView add=dashboardText("＋  Nota baharu",15,false);add.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));add.setGravity(Gravity.CENTER);
  add.setBackground(homeGlossy(0,12));add.setTextColor(0xff174d37);
  add.setPadding(dp(12),dp(8),dp(12),dp(8));
  // Fixed home footer: keep the primary action visible above Android navigation,
  // independent of dashboard scrolling and window size.
  LinearLayout footer=new LinearLayout(this);
  footer.setOrientation(LinearLayout.VERTICAL);
  footer.setPadding(dp(splitHome?2:6),dp(3),dp(6),dp(4));
  footer.setBackgroundColor(Color.TRANSPARENT);
  footer.setElevation(0);
  dashboardHost.addView(footer,new LinearLayout.LayoutParams(-1,-2));
  LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,dp(42));
  LinearLayout actions=new LinearLayout(this);actions.setOrientation(LinearLayout.HORIZONTAL);
  // Compact Hikmah Ringkas preview: fixed above the home actions on the folded screen only.
  // Use existing sample wisdom text for layout testing; do not touch user notes.
  if(true){
   final java.util.ArrayList<String> sampleWisdom=homeWisdomEntries();
   LinearLayout wisdomCard=new LinearLayout(this);wisdomCard.setOrientation(LinearLayout.VERTICAL);
   wisdomCard.setPadding(dp(12),dp(1),dp(12),dp(4));
   wisdomCard.setBackground(homeSectionGlow(true));
   wisdomCard.setClipToOutline(false);
   wisdomCard.setClipChildren(true);
   LinearLayout.LayoutParams wisdomParams=new LinearLayout.LayoutParams(-1,dp(126));
   wisdomParams.bottomMargin=dp(5);footer.addView(wisdomCard,wisdomParams);
   TextView wisdomHeading=dashboardText("❀  Mutiara Hikmah  ❀",14,true);applyAllura(wisdomHeading,19);
   wisdomHeading.setTextColor(0xff365c48);wisdomHeading.setGravity(Gravity.CENTER);wisdomHeading.setIncludeFontPadding(false);
   wisdomCard.addView(wisdomHeading);
   TextView wisdomBody=dashboardText("",15,false);wisdomBody.setTextColor(0xff35453c);wisdomBody.setPadding(0,0,0,0);wisdomBody.setLineSpacing(0,1.0f);
   // Rotate available Android Arabic typeface styles until dedicated font assets are bundled.
   String[] wisdomFamilies={"serif","sans-serif"};
   String family=wisdomFamilies[new java.util.Random().nextInt(wisdomFamilies.length)];
   wisdomBody.setTypeface(android.graphics.Typeface.create(family,android.graphics.Typeface.NORMAL));
   wisdomBody.setGravity(Gravity.TOP|Gravity.CENTER_HORIZONTAL);wisdomBody.setIncludeFontPadding(false);wisdomBody.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
   ScrollView wisdomScroll=new ScrollView(this);
   wisdomScroll.setFillViewport(false);
   wisdomScroll.setVerticalScrollBarEnabled(false);
   wisdomScroll.setNestedScrollingEnabled(true);
   LinearLayout.LayoutParams wisdomTextParams=new LinearLayout.LayoutParams(-1,0,1);
   wisdomTextParams.topMargin=dp(0);wisdomCard.addView(wisdomScroll,wisdomTextParams);
   wisdomScroll.addView(wisdomBody,new ScrollView.LayoutParams(-1,-2));
   final int[] wisdomIndex={new java.util.Random().nextInt(sampleWisdom.size())};
   final long[] wisdomLastTap={0L};
   View.OnClickListener wisdomTap=v->{
    long now=android.os.SystemClock.uptimeMillis();
    if(now-wisdomLastTap[0]<350L){
     wisdomLastTap[0]=0L;
     maktabah=true;read("m_hikmah_ringkas");
    }else{
     wisdomLastTap[0]=now;
     wisdomIndex[0]=(wisdomIndex[0]+1)%sampleWisdom.size();
     setHomeWisdomText(wisdomBody,sampleWisdom.get(wisdomIndex[0]));
    }
   };
   android.view.GestureDetector wisdomGestures=new android.view.GestureDetector(this,new android.view.GestureDetector.SimpleOnGestureListener(){
    @Override public boolean onDown(android.view.MotionEvent e){return true;}
    @Override public boolean onSingleTapConfirmed(android.view.MotionEvent e){
     wisdomIndex[0]=(wisdomIndex[0]+1)%sampleWisdom.size();
     setHomeWisdomText(wisdomBody,sampleWisdom.get(wisdomIndex[0]));
     wisdomScroll.scrollTo(0,0);
     return true;
    }
    @Override public boolean onDoubleTap(android.view.MotionEvent e){maktabah=true;read("m_hikmah_ringkas");return true;}
    @Override public void onLongPress(android.view.MotionEvent e){maktabah=true;edit("m_hikmah_ringkas");}
   });
   wisdomScroll.setOnTouchListener((v,event)->{
    if(event.getActionMasked()==android.view.MotionEvent.ACTION_DOWN)
     v.getParent().requestDisallowInterceptTouchEvent(true);
    wisdomGestures.onTouchEvent(event);
    if(event.getActionMasked()==android.view.MotionEvent.ACTION_UP||event.getActionMasked()==android.view.MotionEvent.ACTION_CANCEL)
     v.getParent().requestDisallowInterceptTouchEvent(false);
    return false;
   });
   setHomeWisdomText(wisdomBody,sampleWisdom.get(wisdomIndex[0]));
   wisdomCard.setContentDescription("Mutiara Hikmah. Ketik untuk petikan lain. Ketik dua kali untuk buka topik. Tekan lama untuk edit posting");
   wisdomCard.setOnClickListener(wisdomTap);
   wisdomCard.setOnLongClickListener(v->{maktabah=true;edit("m_hikmah_ringkas");return true;});
   applyTouchFeedback(wisdomCard);
  }
  footer.addView(actions,new LinearLayout.LayoutParams(-1,dp(38)));
  LinearLayout.LayoutParams noteActionParams=new LinearLayout.LayoutParams(0,-1,1);noteActionParams.rightMargin=dp(4);
  actions.addView(add,noteActionParams);
  String resumeKey=prefs.getString("last_edited_key","");
  if(!resumeKey.isEmpty()&&prefs.contains(resumeKey)&&!prefs.getBoolean("deleted_"+resumeKey,false)){
   TextView resumeIcon=dashboardText("✎",19,true);
   resumeIcon.setGravity(Gravity.CENTER);
   resumeIcon.setTextColor(0xff47745d);
   resumeIcon.setBackground(homeGlossy(0,12));
   LinearLayout.LayoutParams resumeIconParams=new LinearLayout.LayoutParams(dp(38),-1);
   resumeIconParams.leftMargin=dp(3);resumeIconParams.rightMargin=dp(3);
   actions.addView(resumeIcon,resumeIconParams);
   resumeIcon.setContentDescription("Sambung menulis");
   resumeIcon.setTooltipText("Sambung menulis");
   resumeIcon.setOnClickListener(v->{maktabah=resumeKey.startsWith("m_");edit(resumeKey);});
   applyTouchFeedback(resumeIcon);
  }
  View myNoteIcon=new View(this){
   final android.graphics.Paint ink=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
   @Override protected void onDraw(android.graphics.Canvas canvas){
    super.onDraw(canvas);canvas.save();canvas.translate(getWidth()/2f,getHeight()/2f);canvas.scale(dp(22)/24f,dp(22)/24f);
    ink.setColor(0xff47745d);ink.setStyle(android.graphics.Paint.Style.STROKE);ink.setStrokeWidth(1.3f);ink.setStrokeJoin(android.graphics.Paint.Join.ROUND);ink.setStrokeCap(android.graphics.Paint.Cap.ROUND);
    android.graphics.Path path=new android.graphics.Path();path.moveTo(0,-9);path.lineTo(10,-4);path.lineTo(0,1);path.lineTo(-10,-4);path.close();canvas.drawPath(path,ink);
    for(int y=0;y<=5;y+=5){path.reset();path.moveTo(-10,y);path.lineTo(0,y+5);path.lineTo(10,y);canvas.drawPath(path,ink);}canvas.restore();
   }
  };
  myNoteIcon.setBackground(homeGlossy(0,12));myNoteIcon.setContentDescription("MyNote");myNoteIcon.setTooltipText("MyNote");myNoteIcon.setFocusable(true);myNoteIcon.setOnClickListener(v->showCollections());applyTouchFeedback(myNoteIcon);
  LinearLayout.LayoutParams myNoteParams=new LinearLayout.LayoutParams(dp(38),-1);myNoteParams.leftMargin=dp(3);myNoteParams.rightMargin=dp(3);actions.addView(myNoteIcon,myNoteParams);
  add.setPadding(dp(2),0,dp(2),0);add.setSingleLine(true);add.setAutoSizeTextTypeUniformWithConfiguration(10,15,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  TextView addBook=dashboardText("＋  Kitab baharu",15,false);addBook.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));
  addBook.setSingleLine(true);addBook.setPadding(dp(2),0,dp(2),0);addBook.setAutoSizeTextTypeUniformWithConfiguration(10,15,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  addBook.setGravity(Gravity.CENTER);addBook.setTextColor(0xff365c48);
  addBook.setBackground(homeGlossy(0,12));
  LinearLayout.LayoutParams bookActionParams=new LinearLayout.LayoutParams(0,-1,1);bookActionParams.leftMargin=dp(4);
  actions.addView(addBook,bookActionParams);
  addBook.setContentDescription("Cipta kitab baharu");addBook.setOnClickListener(v->{maktabah=true;showHomeBookTemplates();});applyTouchFeedback(addBook);
  add.setContentDescription("Cipta nota baharu");add.setFocusable(true);
  add.setOnClickListener(v->{maktabah=false;showNoteCreationMenu();});
  applyTouchFeedback(add);
 }
 void styleStatusPopup(AlertDialog dialog){
  android.view.Window window=dialog.getWindow();if(window==null)return;
  window.setBackgroundDrawable(new android.graphics.drawable.InsetDrawable(pageGlow(0xfffcfdf9,0xffcbb77e,16),dp(5)));
  window.setLayout(Math.min(getResources().getDisplayMetrics().widthPixels-dp(28),dp(340)),-2);
 }
 int postingStatusColor(int status){return new int[]{0xff9ca3af,0xff21865b,0xffb58916,0xffd45151}[Math.max(0,Math.min(3,status))];}
 android.graphics.drawable.GradientDrawable postingStatusDot(int status){
  android.graphics.drawable.GradientDrawable dot=new android.graphics.drawable.GradientDrawable();dot.setShape(android.graphics.drawable.GradientDrawable.OVAL);dot.setColor(postingStatusColor(status));return dot;
 }
 void showDashboardActions(String key){
  if(!prefs.contains(key)||prefs.getBoolean("deleted_"+key,false))return;
  boolean pinned=prefs.getBoolean("pinned_"+key,false);
  String label=plainDisplayTitle(prefs.getString("title_"+key,""));
  String[] options={"Edit","Edit Status",pinned?"Buka sematan":"Semat","Duplikasi","Alih ke Tong Sampah"};
  int[] icons={android.R.drawable.ic_menu_edit,0,android.R.drawable.ic_menu_agenda,android.R.drawable.ic_menu_add,android.R.drawable.ic_menu_delete};
  android.widget.ArrayAdapter<String> adapter=new android.widget.ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,options){
   @Override public View getView(int position,View convertView,android.view.ViewGroup parent){
    TextView row=(TextView)super.getView(position,convertView,parent);
    android.graphics.drawable.Drawable icon;
    if(position==1){icon=postingStatusDot(noteStatus(key));icon.setBounds(0,0,dp(12),dp(12));}
    else{icon=getResources().getDrawable(icons[position],getTheme()).mutate();icon.setTint(position==4?0xffb64545:0xff398264);icon.setBounds(0,0,dp(20),dp(20));}
    row.setCompoundDrawablesRelative(icon,null,null,null);
    row.setCompoundDrawablePadding(dp(12));row.setPadding(dp(16),dp(5),dp(16),dp(5));row.setMinHeight(dp(38));row.setTextSize(15);
    return row;
   }
  };
  AlertDialog menu=new AlertDialog.Builder(this).setTitle(label.isEmpty()?"Tanpa tajuk":label)
   .setAdapter(adapter,(d,i)->{
    maktabah=key.startsWith("m_");
    if(i==0)edit(key);
    else if(i==1)showPostingStatusPopup(key,()->home());
    else if(i==2){prefs.edit().putBoolean("pinned_"+key,!pinned).putLong("pinned_at_"+key,!pinned?System.currentTimeMillis():0L).apply();home();}
    else if(i==3)duplicateNote(key);
    else confirmDelete(key);
   }).show();
  styleStatusPopup(menu);
 }
 void showPostingStatusPopup(String key,Runnable refresh){
  android.widget.ArrayAdapter<String> adapter=new android.widget.ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,noteStatusLabels){
   @Override public View getView(int position,View convertView,android.view.ViewGroup parent){
    TextView row=(TextView)super.getView(position,convertView,parent);
    android.graphics.drawable.Drawable dot=postingStatusDot(position);dot.setBounds(0,0,dp(12),dp(12));
    row.setCompoundDrawablesRelative(dot,null,null,null);row.setCompoundDrawablePadding(dp(12));row.setPadding(dp(16),dp(4),dp(16),dp(4));row.setMinHeight(dp(36));row.setTextSize(15);
    row.setText(noteStatusLabels[position]+(position==noteStatus(key)?"  ✓":""));row.setTextColor(0xff365c48);
    row.setBackground(position==noteStatus(key)?rounded(0xffeaf3ed,0xffdce9df,6):null);return row;
   }
  };
  AlertDialog status=new AlertDialog.Builder(this).setTitle(key.startsWith("m_")?"Status kitab":"Status nota").setAdapter(adapter,(d,i)->{prefs.edit().putInt("note_status_"+key,i).apply();d.dismiss();refresh.run();}).setNegativeButton("Batal",null).show();
  styleStatusPopup(status);
 }
 void showAllSearchResults(String query){
  String needle=normalizeCompareText(query);if(needle.isEmpty())return;
  ArrayList<String> keys=new ArrayList<>();ArrayList<CharSequence> labels=new ArrayList<>();
  for(java.util.Map.Entry<String,?> entry:prefs.getAll().entrySet()){String k=entry.getKey();if(!(k.startsWith("n_")||k.startsWith("m_"))||!(entry.getValue() instanceof String)||prefs.getBoolean("deleted_"+k,false))continue;String title=prefs.getString("title_"+k,"Tanpa tajuk"),body=(String)entry.getValue();if(!smartSearchMatches(title+" "+body,query))continue;keys.add(k);labels.add(smartSearchLabel(k,plainDisplayTitle(title),body,query));}
  if(keys.isEmpty()){new AlertDialog.Builder(this).setTitle("Hasil carian").setMessage("Tiada padanan").setPositiveButton("Tutup",null).show();return;}
  android.widget.ListView list=new android.widget.ListView(this);
  list.setDivider(new android.graphics.drawable.ColorDrawable(0xffe5e7e5));list.setDividerHeight(dp(1));
  list.setAdapter(new android.widget.ArrayAdapter<CharSequence>(this,android.R.layout.simple_list_item_1,labels){
   @Override public View getView(int position,View convertView,android.view.ViewGroup parent){
    TextView row=(TextView)super.getView(position,convertView,parent);
    row.setTextSize(16);row.setPadding(dp(16),dp(10),dp(16),dp(10));row.setGravity(Gravity.TOP|Gravity.START);row.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);return row;
   }
  });
  AlertDialog results=new AlertDialog.Builder(this).setTitle("Hasil carian ("+keys.size()+")").setView(list).setNegativeButton("Tutup",null).create();
  list.setOnItemClickListener((parent,v,i,id)->{results.dismiss();String k=keys.get(i);maktabah=k.startsWith("m_");read(k);final LinearLayout page=root;if(page!=null)page.post(()->{if(root==page&&page.isAttachedToWindow())showInlineSearch(page,query);});});results.show();
 }

 void collectInlineSearch(View v,String needle,ArrayList<TextView> views,ArrayList<int[]> ranges,java.util.IdentityHashMap<TextView,CharSequence> originals){
  if(v instanceof TextView && !(v instanceof Button) && !(v instanceof EditText) && v.getVisibility()==View.VISIBLE){
   TextView t=(TextView)v;CharSequence original=t.getText();String source=original.toString();
   StringBuilder normalized=new StringBuilder();int[] offsets=new int[source.length()];
   for(int j=0;j<source.length();j++){char ch=normalizeSearchChar(source.charAt(j));if(ch!=0){offsets[normalized.length()]=j;normalized.append(ch);}}
   android.text.SpannableString marked=new android.text.SpannableString(original);
   for(int at=normalized.indexOf(needle);at>=0;at=normalized.indexOf(needle,at+needle.length())){
    int a=offsets[at],b=offsets[at+needle.length()-1]+1;
    while(b<source.length()&&normalizeSearchChar(source.charAt(b))==0)b++;
    marked.setSpan(new android.text.style.BackgroundColorSpan(0xffffe6a0),a,b,33);views.add(t);ranges.add(new int[]{a,b});
   }
   if(views.size()>0&&views.get(views.size()-1)==t){originals.put(t,original);t.setText(marked);}
  }else if(v instanceof android.view.ViewGroup && v.getVisibility()==View.VISIBLE){
   android.view.ViewGroup group=(android.view.ViewGroup)v;for(int j=0;j<group.getChildCount();j++)collectInlineSearch(group.getChildAt(j),needle,views,ranges,originals);
  }
 }
 void showInlineSearch(LinearLayout page,String query){
  String needle=normalizeCompareText(query);if(needle.isEmpty())return;
  ArrayList<TextView> views=new ArrayList<>();ArrayList<int[]> ranges=new ArrayList<>();
  java.util.IdentityHashMap<TextView,CharSequence> originals=new java.util.IdentityHashMap<>();
  collectInlineSearch(page,needle,views,ranges,originals);
  if(views.isEmpty()){Toast.makeText(this,"Tiada padanan pada halaman aktif",Toast.LENGTH_SHORT).show();return;}
  LinearLayout strip=new LinearLayout(this);strip.setGravity(Gravity.CENTER_VERTICAL);strip.setPadding(dp(10),0,dp(3),0);
  TextView counter=text("",13);strip.addView(counter,new LinearLayout.LayoutParams(0,-2,1));
  int[] current={0};
  android.widget.PopupWindow floating=new android.widget.PopupWindow(strip,-2,-2,false);
  floating.setBackgroundDrawable(rounded(0xfffffefd,0xffcbd8cf,18));floating.setOutsideTouchable(true);floating.setTouchable(true);floating.setElevation(dp(2));
  floating.setOnDismissListener(()->{for(java.util.Map.Entry<TextView,CharSequence> e:originals.entrySet())e.getKey().setText(e.getValue());});
  Runnable jump=()->{
   if(root!=page||!page.isAttachedToWindow())return;
   int n=current[0];counter.setText(query+"  "+(n+1)+" / "+views.size());
   TextView target=views.get(n);target.post(()->{
    if(root!=page||!target.isAttachedToWindow()||!floating.isShowing())return;
    android.text.Layout layout=target.getLayout();if(layout==null)return;
    int line=layout.getLineForOffset(ranges.get(n)[0]);int y=layout.getLineTop(line)+target.getTotalPaddingTop();
    android.graphics.Rect rect=new android.graphics.Rect(0,y,Math.max(1,target.getWidth()),y+Math.max(dp(24),layout.getLineBottom(line)-layout.getLineTop(line)));
    View ancestor=target;while(ancestor.getParent() instanceof View && !(ancestor instanceof ScrollView))ancestor=(View)ancestor.getParent();
    if(ancestor instanceof ScrollView){ScrollView sc=(ScrollView)ancestor;int[] loc=new int[2],sloc=new int[2];target.getLocationOnScreen(loc);sc.getLocationOnScreen(sloc);sc.smoothScrollTo(sc.getScrollX(),Math.max(0,sc.getScrollY()+loc[1]-sloc[1]+y-sc.getHeight()/2));}else target.requestRectangleOnScreen(rect,false);
   });
  };
  action("↑",strip,()->{current[0]=(current[0]+views.size()-1)%views.size();jump.run();});
  action("↓",strip,()->{current[0]=(current[0]+1)%views.size();jump.run();});
  action("✕",strip,()->floating.dismiss());
  counter.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));counter.setMaxWidth(dp(160));
  for(int j=1;j<strip.getChildCount();j++){View child=strip.getChildAt(j);child.setMinimumHeight(0);child.setMinimumWidth(0);child.setPadding(0,0,0,0);child.setBackgroundColor(Color.TRANSPARENT);child.setElevation(0);if(child instanceof TextView){((TextView)child).setTextColor(0xff174d37);((TextView)child).setTextSize(16);((TextView)child).setGravity(Gravity.CENTER);}child.setLayoutParams(new LinearLayout.LayoutParams(dp(32),dp(36)));}
  int[] location=new int[2];page.getLocationInWindow(location);floating.showAtLocation(page,Gravity.TOP|Gravity.RIGHT,dp(8),location[1]+dp(48));page.post(jump);
  page.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){public void onViewAttachedToWindow(View v){}public void onViewDetachedFromWindow(View v){floating.dismiss();v.removeOnAttachStateChangeListener(this);}});
 }
 CharSequence smartSearchLabel(String key,String title,String body,String query){
  android.text.SpannableStringBuilder label=new android.text.SpannableStringBuilder((key.startsWith("m_")?"▤ ":"✎ ")+title);
  label.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),0,label.length(),33);
  String source=formattedReadingText(body).toString().replace("\\r\\n"," ").replace("\\n"," ").replace("\\r"," ").replace("\\/","/").replaceAll("(?i)<\\s*/?\\s*(?:color|size|font|highlight|bg|b|i|u)(?:\\s*=[^>]*|\\s+[^>]*)?\\s*/?\\s*>","").replaceAll("(?i)(?<![\\p{L}\\p{N}])/?(?:color|size|font|highlight|bg)>","").replaceAll("\\s+"," ");
  StringBuilder normal=new StringBuilder();int[] map=new int[source.length()];
  for(int j=0;j<source.length();j++){char ch=normalizeSearchChar(source.charAt(j));if(ch!=0){map[normal.length()]=j;normal.append(ch);}}
  String term=normalizeCompareText(query).trim();int at=normal.indexOf(term);
  if(at<0){for(String word:term.split("\\s+")){if(!word.isEmpty()&&(at=normal.indexOf(word))>=0){term=word;break;}}}
  if(at<0||term.isEmpty())return label;
  int a=map[at],b=map[at+term.length()-1]+1;
  while(b<source.length()&&normalizeSearchChar(source.charAt(b))==0)b++;
  int from=Math.max(0,a-35),to=Math.min(source.length(),b+55);
  label.append("\n");int base=label.length();
  if(from>0)label.append("…");
  int offset=label.length();
  label.append(source.substring(from,to).replace('\n',' ').replace('\r',' '));
  if(to<source.length())label.append("…");
  label.setSpan(new android.text.style.RelativeSizeSpan(0.85f),base,label.length(),33);
  label.setSpan(new android.text.style.BackgroundColorSpan(0xffffe6a0),offset+a-from,offset+b-from,33);
  return label;
 }
 void showHomeSearchResults(String query){
  int hits=0;String first="";
  for(String k:prefs.getAll().keySet())if(k.startsWith("n_")||k.startsWith("m_")){
   String title=prefs.getString("title_"+k,""),body=prefs.getString(k,"");
   if(smartSearchMatches(title+" "+body,query)){hits++;first=title;}
  }
  // Results count is announced without replacing the approved home screen.
  if(hits==1)android.widget.Toast.makeText(this,"Ditemui: "+first,android.widget.Toast.LENGTH_SHORT).show();
 }
 long pinOrderTime(String key){
  long pinnedAt=prefs.getLong("pinned_at_"+key,0L);
  if(pinnedAt>0L)return pinnedAt;
  // Existing pinned notes predate pin timestamps: use last edit time as fallback.
  return prefs.getLong("updated_"+key,0L);
 }
 ArrayList<String> dashboardKeys(String field,boolean includeBooks){
  ArrayList<String> out=new ArrayList<>();
  for(String k:prefs.getAll().keySet())if((k.startsWith("n_")||(includeBooks&&k.startsWith("m_")))&&
    prefs.getAll().get(k) instanceof String&&!prefs.getBoolean("deleted_"+k,false)&&!isMatanBook(k)&&
    (field.equals("pinned_")?prefs.getBoolean(field+k,false):prefs.getLong(field+k,0L)>0))out.add(k);
  Collections.sort(out,(a,b)->{
   int comparison=field.equals("pinned_")?
    Long.compare(pinOrderTime(b),pinOrderTime(a)):
    Long.compare(prefs.getLong(field+b,0),prefs.getLong(field+a,0));
   return comparison!=0?comparison:a.compareTo(b);
  });
  return out;
 }
 android.graphics.drawable.Drawable homeSectionGlow(){return homeSectionGlow(false);}
 android.graphics.drawable.Drawable homeSectionGlow(boolean softPearlGreen){return homeSectionGlow(softPearlGreen,null,10);}
 // Reading frames share the dashboard section border and its three soft flares.
 android.graphics.drawable.Drawable homeSectionGlow(boolean softPearlGreen,int[] readerColors,int cornerDp){
  return new android.graphics.drawable.Drawable(){
   final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
   final android.graphics.Path path=new android.graphics.Path();
   final android.graphics.PathMeasure measure=new android.graphics.PathMeasure();
   final float[] pos=new float[2];
   final Runnable tick=()->invalidateSelf();
   long readerLastFrame=-1L;
   double readerPhase=0d;
   @Override public void draw(android.graphics.Canvas canvas){
    android.graphics.Rect b=getBounds();if(b.width()<4||b.height()<4)return;
    float w=Math.max(1f,getResources().getDisplayMetrics().density*0.85f),inset=w/2f+0.5f;
    android.graphics.RectF frame=new android.graphics.RectF(b.left+inset,b.top+inset,b.right-inset,b.bottom-inset);
    float radius=Math.min(dp(cornerDp),Math.min(frame.width(),frame.height())/2f);
    paint.setShader(null);paint.setStyle(android.graphics.Paint.Style.FILL);paint.setColor(readerColors==null?0xfffdfefe:readerColors[0]);
    if(readerColors!=null&&readerColors.length>1)paint.setShader(new android.graphics.LinearGradient(frame.left,frame.top,frame.left,frame.bottom,readerColors,null,android.graphics.Shader.TileMode.CLAMP));
    else if(softPearlGreen)paint.setShader(new android.graphics.LinearGradient(frame.left,frame.top,frame.left,frame.bottom,new int[]{0xfffffffc,0xfff7fcf6,0xffe6f4e4},new float[]{0f,0.5f,1f},android.graphics.Shader.TileMode.CLAMP));
    canvas.drawRoundRect(frame,radius,radius,paint);
    paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setStrokeWidth(w);
    paint.setShader(new android.graphics.LinearGradient(frame.left,frame.top,frame.right,frame.bottom,new int[]{0xff8bb8a0,0xffc4d8cb,0xffcbb075},new float[]{0f,0.52f,1f},android.graphics.Shader.TileMode.CLAMP));
    canvas.drawRoundRect(frame,radius,radius,paint);
    paint.setStrokeWidth(w*1.5f);
    float reach=dp(24);
    path.reset();path.addRoundRect(frame,radius,radius,android.graphics.Path.Direction.CW);measure.setPath(path,true);
    float length=measure.getLength();
    // A constant physical travel speed keeps expanded and collapsed cards equally gentle.
    long now=android.os.SystemClock.uptimeMillis();
    float phase;
    if(readerColors==null){phase=(now%10000L)/10000f;}
    else{
     if(readerLastFrame>=0L){double elapsed=Math.min(100L,Math.max(0L,now-readerLastFrame))/1000d;readerPhase=(readerPhase+elapsed*95d*getResources().getDisplayMetrics().density/Math.max(1f,length))%1d;}
     readerLastFrame=now;phase=(float)readerPhase;
    }
    // Dashboard stays at three lights; reading frames add lights at roughly 450dp spacing.
    int flareCount=readerColors==null?3:Math.max(3,(int)Math.ceil(length/(450f*getResources().getDisplayMetrics().density)));
    android.graphics.Rect visibleClip=new android.graphics.Rect();
    boolean drawFlares=canvas.getClipBounds(visibleClip);
    if(readerColors!=null&&getCallback() instanceof View){
     View owner=(View)getCallback();
     android.graphics.Rect visibleView=new android.graphics.Rect();
     if(owner.getLocalVisibleRect(visibleView)){
      // Background draw coordinates exclude the view's own scroll offset.
      visibleView.offset(-owner.getScrollX(),-owner.getScrollY());
      drawFlares=drawFlares&&visibleClip.intersect(visibleView);
     }else drawFlares=false;
    }
    if(drawFlares)for(int i=0;i<flareCount;i++){
     if(!measure.getPosTan((float)(((phase+(double)i/flareCount)%1d)*length),pos,null))continue;
     float x=pos[0],y=pos[1];
     // Skip gradient allocation and drawing for lights outside the visible area.
     if(readerColors!=null&&(x+reach<visibleClip.left||x-reach>visibleClip.right||y+reach<visibleClip.top||y-reach>visibleClip.bottom))continue;
     int colorIndex=i%3;
     paint.setShader(new android.graphics.RadialGradient(x,y,reach,new int[]{colorIndex==2?0xfff8fff9:0xfffefef5,colorIndex==0?0xcc39a875:colorIndex==1?0xccd6ae48:0x99d8e5df,colorIndex==0?0x0039a875:colorIndex==1?0x00d6ae48:0x00d8e5df},new float[]{0f,0.3f,1f},android.graphics.Shader.TileMode.CLAMP));
     canvas.drawRoundRect(frame,radius,radius,paint);
    }
    paint.setShader(null);
    if(isVisible()&&getCallback()!=null){unscheduleSelf(tick);scheduleSelf(tick,android.os.SystemClock.uptimeMillis()+40L);}
   }
   @Override public boolean setVisible(boolean visible,boolean restart){if(!visible)unscheduleSelf(tick);boolean changed=super.setVisible(visible,restart);if(visible)invalidateSelf();return changed;}
   @Override public void setAlpha(int alpha){paint.setAlpha(alpha);}
   @Override public void setColorFilter(android.graphics.ColorFilter filter){paint.setColorFilter(filter);}
   @Override public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
  };
 }
 android.graphics.drawable.Drawable homeInsetSurface(int top,int bottom,int border,int radius){
  android.graphics.drawable.GradientDrawable surface=isGoldBorder(border)?new GoldGlowDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{top,bottom},radius):new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{top,bottom});
  surface.setCornerRadius(dp(radius));
  surface.setStroke(Math.max(1,Math.round(0.5f*getResources().getDisplayMetrics().density)),border);
  android.graphics.drawable.GradientDrawable inner=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0x08000000,0x00000000,0x08ffffff});
  inner.setCornerRadius(dp(radius));
  android.graphics.drawable.LayerDrawable layers=new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{surface,inner});
  return layers;
 }
 // Only explicitly pinned postings receive the thin animated gold/green outline.
 android.graphics.drawable.Drawable postingPinSurface(String key,boolean opened){
  int fill=opened?0xfff2faf5:0xffffffff;
  boolean pinned=prefs.getBoolean("pinned_"+key,false);
  android.graphics.drawable.Drawable surface=homeInsetSurface(fill,fill,pinned?0xffc5ae76:opened?0xffb7d8c2:0xffd4ddd7,10);
  if(pinned&&surface instanceof android.graphics.drawable.LayerDrawable){
   android.graphics.drawable.Drawable frame=((android.graphics.drawable.LayerDrawable)surface).getDrawable(0);
   if(frame instanceof GoldGlowDrawable)((GoldGlowDrawable)frame).ultraThinHomeBorder=true;
  }
  return surface;
 }
 android.graphics.drawable.Drawable flatDashboardPinSurface(){
  android.graphics.drawable.GradientDrawable surface=new android.graphics.drawable.GradientDrawable();
  surface.setColor(0xffffffff);surface.setCornerRadius(dp(10));
  surface.setStroke(Math.max(1,Math.round(0.5f*getResources().getDisplayMetrics().density)),0xffd4ddd7);
  return surface;
 }
 android.graphics.drawable.Drawable dashboardTileSurface(boolean pearl){
  return homeInsetSurface(0xfffdfefe,0xfffdfefe,0xffc1ccc8,10);
 }
 int homeWindowWidthDp(){
  // Configuration width tracks the current Android multi-window bounds.
  // root/decor measured widths can still describe the previous full-screen
  // layout while onConfigurationChanged is rebuilding the dashboard.
  int configuredWidthDp=getResources().getConfiguration().screenWidthDp;
  if(configuredWidthDp>0)return configuredWidthDp;
  int widthPx=root!=null&&root.getWidth()>0?root.getWidth():getWindow().getDecorView().getWidth();
  return widthPx>0?Math.round(widthPx/getResources().getDisplayMetrics().density):0;
 }
 android.graphics.Typeface alluraFace;
 void applyAllura(TextView view,int size){
  if(alluraFace==null)try{alluraFace=android.graphics.Typeface.createFromAsset(getAssets(),"Allura-Regular.ttf");}catch(Exception e){alluraFace=android.graphics.Typeface.create("serif",android.graphics.Typeface.ITALIC);}
  view.setTypeface(alluraFace);view.getPaint().setFakeBoldText(false);view.setTextSize(size);view.setTextColor(0xff012619);
 }
 org.json.JSONArray matanHistory(){
  try{return new org.json.JSONArray(prefs.getString("dut_recent_reads","[]"));}catch(Exception e){return new org.json.JSONArray();}
 }
 void recordMatanRead(String key,int index,org.json.JSONObject item,int section){
  if(item==null||!isMatanBook(key)||prefs.getBoolean("deleted_"+key,false))return;
  if(item.optString("scroll_main").trim().isEmpty()&&item.optString("scroll_detail").trim().isEmpty()&&item.optString("title").trim().isEmpty()&&item.optString("arabic").trim().isEmpty()&&item.optString("translation").trim().isEmpty()&&item.optString("syarah_arab").trim().isEmpty()&&item.optString("syarah").trim().isEmpty()&&item.optString("notes").trim().isEmpty())return;
  try{
   org.json.JSONArray old=matanHistory(),next=new org.json.JSONArray();
   org.json.JSONObject entry=new org.json.JSONObject();entry.put("book",key);entry.put("index",index);entry.put("title",item.optString("title"));entry.put("section",section);entry.put("time",System.currentTimeMillis());next.put(entry);
   for(int i=0;i<old.length()&&next.length()<3;i++){org.json.JSONObject x=old.optJSONObject(i);if(x!=null&&!(key.equals(x.optString("book"))&&index==x.optInt("index",-1)))next.put(x);}
   prefs.edit().putString("dut_recent_reads",next.toString()).apply();
  }catch(org.json.JSONException ignored){}
 }
 int resolveMatanHistory(org.json.JSONObject entry,org.json.JSONArray items){
  int index=entry.optInt("index",-1);String title=entry.optString("title");
  org.json.JSONObject item=items.optJSONObject(index);
  if(item!=null&&title.equals(item.optString("title")))return index;
  if(title.isEmpty())return -1;
  int match=-1;for(int i=0;i<items.length();i++){org.json.JSONObject x=items.optJSONObject(i);if(x!=null&&title.equals(x.optString("title"))){if(match>=0)return -1;match=i;}}return match;
 }
 void dashboardMatanHistory(LinearLayout parent){
  LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(3),0,dp(3),0);card.setBackground(homeSectionGlow());
  LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.topMargin=dp(2);cp.bottomMargin=dp(1);parent.addView(card,cp);
  LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(0xffeff5f0);bg.setCornerRadius(dp(8));header.setBackground(bg);card.addView(header,new LinearLayout.LayoutParams(-1,-2));
  View accent=new View(this);accent.setBackgroundColor(0xffc6ad70);LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(dp(1),dp(15));ap.leftMargin=dp(5);header.addView(accent,ap);
  ImageView icon=new ImageView(this);icon.setImageDrawable(new PostingOutline(true));icon.setColorFilter(0xff536a5c);LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(dp(16),dp(16));ip.leftMargin=dp(9);ip.rightMargin=dp(2);header.addView(icon,ip);
  TextView title=dashboardText("Maktabah Terakhir Dibaca",15,false);title.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));title.setTextColor(0xff365c48);title.setSingleLine(true);title.setEllipsize(android.text.TextUtils.TruncateAt.END);title.setIncludeFontPadding(false);title.setPadding(dp(8),dp(6),0,dp(6));header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  boolean collapsed=prefs.getBoolean("home_matan_collapsed",false);
  LinearLayout rows=new LinearLayout(this);rows.setOrientation(1);card.addView(rows);rows.setVisibility(collapsed?View.GONE:View.VISIBLE);
  org.json.JSONArray history=matanHistory();int count=0;
  for(int i=0;i<history.length()&&count<3;i++){
   org.json.JSONObject entry=history.optJSONObject(i);if(entry==null)continue;String key=entry.optString("book");if(!isMatanBook(key)||!prefs.contains(key)||prefs.getBoolean("deleted_"+key,false))continue;
   org.json.JSONArray items=matanEntries(key);int index=resolveMatanHistory(entry,items);if(index<0)continue;org.json.JSONObject item=items.optJSONObject(index);if(item==null)continue;count++;
   String name=item.optString("title").trim();if(name.isEmpty()&&prefs.getBoolean("matan_scroll_"+key,false))name=prefs.getString("scroll_title_"+key,prefs.getString("title_"+key,"")).trim();if(name.isEmpty())name="Matan "+(index+1);
   LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(7),dp(3),dp(7),dp(3));row.setMinimumHeight(dp(homeWindowWidthDp()<440?38:42));row.setBackground(homeInsetSurface(0xffffffff,0xffffffff,0xffd4ddd7,10));LinearLayout.LayoutParams rowParams=new LinearLayout.LayoutParams(-1,-2);rowParams.bottomMargin=dp(2);rows.addView(row,rowParams);
   ImageView ri=new ImageView(this);ri.setImageDrawable(new PostingOutline(true));ri.setColorFilter(0xff536a5c);LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(dp(17),dp(17));rp.rightMargin=dp(9);row.addView(ri,rp);addHomeNoteStatus(row,key);
   TextView main=dashboardText(name,14,false);main.setTextColor(0xff303b42);main.setSingleLine(true);main.setEllipsize(android.text.TextUtils.TruncateAt.END);main.setIncludeFontPadding(false);main.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);main.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);main.setGravity(Gravity.CENTER_VERTICAL);main.setPadding(0,0,0,0);main.setMinWidth(0);row.addView(main,new LinearLayout.LayoutParams(0,-2,1));
   applyTouchFeedback(row);row.setOnClickListener(v->{maktabah=true;prefs.edit().putBoolean("matan_reading_"+key,false).putInt("matan_active_section_"+key,Math.max(0,Math.min(3,entry.optInt("section",0)))).apply();showMatanBook(key,index);});
   row.setOnLongClickListener(v->{showDashboardActions(key);return true;});
  }
  if(count==0){TextView empty=dashboardText("Belum ada topik dibaca",13,false);empty.setTextColor(0xff68756c);empty.setPadding(dp(10),dp(6),dp(10),dp(8));rows.addView(empty);}
  TextView total=dashboardText(count+" Topik",10,true);total.setTextColor(0xff416653);total.setPadding(dp(5),dp(3),dp(5),dp(3));total.setBackground(homeFlatBadge());header.addView(total);
  TextView arrow=dashboardText(collapsed?"▸":"▾",12,true);arrow.setTextColor(0xffb29a60);arrow.setPadding(dp(4),0,dp(5),0);header.addView(arrow);
  header.setOnClickListener(v->{prefs.edit().putBoolean("home_matan_collapsed",!collapsed).apply();rows.setVisibility(collapsed?View.VISIBLE:View.GONE);arrow.setText(collapsed?"▾":"▸");home();});
 }
 String plainDisplayTitle(String raw){
  String value=android.text.Html.fromHtml(raw==null?"":raw,android.text.Html.FROM_HTML_MODE_LEGACY).toString();
  return value.replaceAll("[\\u2063\\u200B]","").trim().replaceFirst("^#+\\s*","").replaceAll("\\s+"," ").trim();
 }
 void dashboardSection(LinearLayout parent,String heading,ArrayList<String> keys,boolean pin){
  LinearLayout target=new LinearLayout(this);target.setOrientation(LinearLayout.VERTICAL);
  target.setBackground(homeSectionGlow());
  target.setPadding(dp(3),0,dp(3),0);
  LinearLayout.LayoutParams outerParams=new LinearLayout.LayoutParams(-1,-2);
  outerParams.topMargin=dp(2);outerParams.bottomMargin=0;
  parent.addView(target,outerParams);
  // Keep folded rows compact; unfolded columns retain comfortable touch targets.
  boolean folded=homeWindowWidthDp()<440;
  boolean collapsed=prefs.getBoolean(pin?"home_pinned_collapsed":"home_updated_collapsed",false);
  TextView title=dashboardText(heading,15,false);title.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));
  title.setTextColor(0xff365c48);
  title.setElevation(0);title.setPadding(dp(8),dp(folded?6:8),0,dp(folded?6:8));title.setIncludeFontPadding(false);title.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);title.setSingleLine(true);title.setEllipsize(android.text.TextUtils.TruncateAt.END);title.setContentDescription(heading+", ketik untuk buka atau lipat");title.setTooltipText(heading);title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);LinearLayout.LayoutParams titleParams=new LinearLayout.LayoutParams(-1,-2);titleParams.topMargin=dp(2);titleParams.bottomMargin=dp(2);
  LinearLayout headingRow=new LinearLayout(this);headingRow.setGravity(Gravity.CENTER_VERTICAL);
  android.graphics.drawable.GradientDrawable headingFill=new android.graphics.drawable.GradientDrawable();headingFill.setColor(0xffeff5f0);
  headingFill.setCornerRadius(dp(8));headingRow.setBackground(headingFill);headingRow.setPadding(0,0,dp(5),0);
  View goldAccent=new View(this);goldAccent.setBackgroundColor(0xffc6ad70);
  LinearLayout.LayoutParams accentParams=new LinearLayout.LayoutParams(dp(1),dp(15));accentParams.leftMargin=dp(5);headingRow.addView(goldAccent,accentParams);
  ImageView sectionIcon=new ImageView(this);sectionIcon.setImageResource(pin?R.drawable.home_icon_pin:R.drawable.home_icon_clock);
  LinearLayout.LayoutParams sectionIconParams=new LinearLayout.LayoutParams(dp(16),dp(16));sectionIconParams.leftMargin=dp(9);sectionIconParams.rightMargin=dp(2);headingRow.addView(sectionIcon,sectionIconParams);
  headingRow.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  TextView topicCount=dashboardText(Math.min(3,keys.size())+" Topik",10,true);
  topicCount.setTextColor(0xff416653);topicCount.setGravity(Gravity.CENTER);topicCount.setPadding(dp(5),dp(3),dp(5),dp(3));
  topicCount.setBackground(homeFlatBadge());
  headingRow.addView(topicCount,new LinearLayout.LayoutParams(-2,-2));
  TextView sectionArrow=dashboardText(collapsed?"▸":"▾",12,true);sectionArrow.setTextColor(0xffb29a60);sectionArrow.setGravity(Gravity.CENTER);sectionArrow.setPadding(dp(4),0,dp(2),0);headingRow.addView(sectionArrow,new LinearLayout.LayoutParams(-2,-2));sectionArrow.setOnClickListener(v->title.performClick());target.addView(headingRow,titleParams);
  headingRow.setOnClickListener(v->title.performClick());topicCount.setOnClickListener(v->title.performClick());
  title.setFocusable(true);applyTouchFeedback(title);
  title.setOnClickListener(v->{prefs.edit().putBoolean(pin?"home_pinned_collapsed":"home_updated_collapsed",!collapsed).apply();home();});
  if(collapsed)return;
  if(keys.isEmpty()){
   TextView empty=dashboardText(pin?"Belum ada nota disemat":"Belum ada nota dikemaskini",13,false);
   empty.setTextColor(0xff68756c);empty.setPadding(dp(10),dp(6),dp(10),dp(8));
   empty.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
   empty.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
   empty.setIncludeFontPadding(false);
   empty.setMaxLines(2);empty.setEllipsize(android.text.TextUtils.TruncateAt.END);
   empty.setMinHeight(dp(36));empty.setGravity(Gravity.CENTER_VERTICAL);
   empty.setContentDescription(pin?"Tiada nota disemat":"Tiada nota yang dikemaskini");
   target.addView(empty);return;
  }
  for(int i=0;i<Math.min(3,keys.size());i++){
   String key=keys.get(i),label=plainDisplayTitle(prefs.getString("title_"+key,""));
   if(label.isEmpty()){
    String body=prefs.getString(key,"").trim();
    if(!body.isEmpty())label=body.split("\\n",2)[0].trim();
   }
   label=plainDisplayTitle(label);String entryTitle=label.isEmpty()?"Tanpa tajuk":label;
   TextView entry=dashboardText(entryTitle,14,false);
   entry.setTextColor(0xff303b42);entry.setGravity(Gravity.CENTER_VERTICAL);
   entry.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
   entry.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
   entry.setSingleLine(true);entry.setEllipsize(android.text.TextUtils.TruncateAt.END);
   entry.setIncludeFontPadding(false);entry.setPadding(0,0,0,0);entry.setMinWidth(0);
   LinearLayout line=new LinearLayout(this);line.setOrientation(LinearLayout.HORIZONTAL);line.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);line.setGravity(Gravity.CENTER_VERTICAL);
   line.setPadding(dp(7),dp(3),dp(7),dp(3));line.setBackground(prefs.getBoolean("pinned_"+key,false)?flatDashboardPinSurface():postingPinSurface(key,false));line.setMinimumHeight(dp(folded?38:42));
   android.widget.ImageView entryIcon=new android.widget.ImageView(this);
   entryIcon.setImageDrawable(new PostingOutline(key.startsWith("m_")));
   entryIcon.setColorFilter(pin?0xff8b6925:0xff536a5c);
   entryIcon.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
   LinearLayout.LayoutParams iconParams=new LinearLayout.LayoutParams(dp(17),dp(17));iconParams.rightMargin=dp(9);
   line.addView(entryIcon,iconParams);addHomeNoteStatus(line,key);
   if(pin)entry.setTextColor(0xff8b6925);
   line.addView(entry,new LinearLayout.LayoutParams(0,-2,1));
   Object rawStamp=prefs.getAll().get("updated_"+key);
   long stamp=rawStamp instanceof Number?((Number)rawStamp).longValue():0L;
   if(stamp>0L){
    java.util.Calendar cal=java.util.Calendar.getInstance();cal.setTimeInMillis(stamp);
    String[] months={"Jan","Feb","Mac","Apr","Mei","Jun","Jul","Ogo","Sep","Okt","Nov","Dis"};
    String date=cal.get(java.util.Calendar.DAY_OF_MONTH)+" "+months[cal.get(java.util.Calendar.MONTH)];
    if(!pin)date+=" · "+new java.text.SimpleDateFormat("HHmm",java.util.Locale.ROOT).format(new java.util.Date(stamp));
    TextView time=dashboardText(date,9,false);time.setTextColor(0xff68756c);time.setSingleLine(true);time.setTextDirection(View.TEXT_DIRECTION_LTR);time.setIncludeFontPadding(false);time.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);time.setPadding(dp(5),0,0,0);
    time.setBackground(homeFlatBadge());
    time.setTextColor(0xff174d37);time.setTypeface(android.graphics.Typeface.DEFAULT);time.setGravity(Gravity.CENTER);time.setPadding(dp(4),dp(1),dp(4),dp(1));
    LinearLayout.LayoutParams dateParams=new LinearLayout.LayoutParams(-2,-2);dateParams.leftMargin=dp(4);
    line.addView(time,dateParams);
   }
   LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(-1,dp(folded?38:42));ep.bottomMargin=dp(3);target.addView(line,ep);applyTouchFeedback(line);
   line.setFocusable(true);line.setContentDescription("Buka "+(key.startsWith("m_")?"kitab ":"nota ")+(label.isEmpty()?"Tanpa tajuk":label));line.setTooltipText(label.isEmpty()?"Tanpa tajuk":label);
   line.setOnClickListener(v->{maktabah=key.startsWith("m_");read(key);});
   line.setOnLongClickListener(v->{showDashboardActions(key);return true;});
  }
 }
 boolean isGoldBorder(int color){
  int r=Color.red(color),g=Color.green(color),b=Color.blue(color);
  return Color.alpha(color)>180&&r>=145&&r>g+5&&g>b+12;
 }
 class GoldGlowDrawable extends android.graphics.drawable.GradientDrawable {
  final int corner;boolean thinHomeBorder=false;boolean ultraThinHomeBorder=false;final android.graphics.Paint glow=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
  final android.graphics.Path path=new android.graphics.Path();final android.graphics.PathMeasure measure=new android.graphics.PathMeasure();final float[] pos=new float[2];
  final Runnable tick=()->invalidateSelf();
  GoldGlowDrawable(int radius){super();corner=radius;}
  GoldGlowDrawable(Orientation orientation,int[] colors,int radius){super(orientation,colors);corner=radius;}
  @Override public void draw(android.graphics.Canvas canvas){
   super.draw(canvas);android.graphics.Rect b=getBounds();if(b.width()<4||b.height()<4)return;
   float inset=Math.max(1f,dp(1)/2f),radius=Math.min(dp(corner),Math.min(b.width(),b.height())/2f);
   path.reset();android.graphics.RectF frame=new android.graphics.RectF(b.left+inset,b.top+inset,b.right-inset,b.bottom-inset);if(getShape()==android.graphics.drawable.GradientDrawable.OVAL)path.addOval(frame,android.graphics.Path.Direction.CW);else path.addRoundRect(frame,radius,radius,android.graphics.Path.Direction.CW);measure.setPath(path,true);
   float length=measure.getLength(),phase=(android.os.SystemClock.uptimeMillis()%8500L)/8500f;
   float reach=Math.max(dp(4),Math.min(dp(62),length*0.12f));
   glow.setStyle(android.graphics.Paint.Style.STROKE);glow.setStrokeWidth(ultraThinHomeBorder?Math.max(1,Math.round(getResources().getDisplayMetrics().density*0.5f)):thinHomeBorder?Math.max(1,Math.round(getResources().getDisplayMetrics().density*0.7f)):Math.max(1f,dp(1)*(length>dp(240)?1.15f:0.85f)));
   for(int i=0;i<4;i++){measure.getPosTan(((phase+i*0.25f)%1f)*length,pos,null);
    int[] colors=i%2==0?new int[]{0xff07864d,0xcc35b77b,0x0035b77b}:new int[]{0xffc58b0b,0xeef3c342,0x00f3c342};
    glow.setShader(new android.graphics.RadialGradient(pos[0],pos[1],reach,colors,new float[]{0f,0.42f,1f},android.graphics.Shader.TileMode.CLAMP));canvas.drawPath(path,glow);
   }
   glow.setShader(null);if(isVisible()&&getCallback()!=null)scheduleSelf(tick,android.os.SystemClock.uptimeMillis()+80L);
  }
  @Override public boolean setVisible(boolean visible,boolean restart){if(!visible)unscheduleSelf(tick);boolean changed=super.setVisible(visible,restart);if(visible)invalidateSelf();return changed;}
 }
 android.graphics.drawable.GradientDrawable homeFlatBadge(){GoldGlowDrawable d=new GoldGlowDrawable(4);d.ultraThinHomeBorder=true;d.setColor(0xffe5f0e5);d.setCornerRadius(dp(4));d.setStroke(Math.max(1,Math.round(getResources().getDisplayMetrics().density*0.5f)),0xffc5ae76);return d;}
 android.graphics.drawable.GradientDrawable homeGlossy(int index,int radius){
  GoldGlowDrawable d=new GoldGlowDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xfffffefa,0xfff3faf2,0xffdcefd9},radius);d.thinHomeBorder=true;d.setCornerRadius(dp(radius));d.setStroke(Math.max(1,Math.round(getResources().getDisplayMetrics().density*0.7f)),0xffc99a20);return d;
 }
 android.graphics.drawable.GradientDrawable rounded(int fill,int stroke,int radius){
  android.graphics.drawable.GradientDrawable d=isGoldBorder(stroke)?new GoldGlowDrawable(radius):new android.graphics.drawable.GradientDrawable();
  d.setColor(fill);d.setCornerRadius(dp(radius));int red=(stroke>>16)&255,green=(stroke>>8)&255,blue=stroke&255;boolean lightGray=(stroke>>>24)==255&&red>=175&&red<=240&&Math.max(red,Math.max(green,blue))-Math.min(red,Math.min(green,blue))<=18;d.setStroke(lightGray?Math.max(1,dp(0.5f)):dp(1),lightGray?0xffd0d7de:stroke);return d;
 }

 void showDashboardNotes(LinearLayout page,boolean important){View view=page.findViewWithTag("dashboard_notes");if(view instanceof LinearLayout)populateDashboardNotes((LinearLayout)view,important);}
 void populateDashboardNotes(LinearLayout target,boolean important){
  target.removeAllViews();
  ArrayList<String> keys=new ArrayList<>();
  for(String k:prefs.getAll().keySet())
   if(k.startsWith("n_")&&prefs.getAll().get(k) instanceof String&&!prefs.getBoolean("deleted_"+k,false))keys.add(k);
  Collections.sort(keys,(a,b)->{
   int byDate=Long.compare(prefs.getLong("updated_"+b,0L),prefs.getLong("updated_"+a,0L));
   return byDate!=0?byDate:a.compareTo(b);
  });
  int count=0;int[] colors={0xfff5f7f9,0xfff6f7f9,0xffeef3f7,0xfff7f7fa};
  for(String k:keys){
   if(important&&!prefs.getString("cat_"+k,"").equalsIgnoreCase("Penting"))continue;
   if(count>=5)break;
   String title=prefs.getString("title_"+k,"").trim();
   String content=prefs.getString(k,"");
   if(title.isEmpty())title=content.trim().isEmpty()?"Tanpa tajuk":content.split("\\n",2)[0].trim();
   if(title.isEmpty())title="Tanpa tajuk";
   LinearLayout card=dashboardCard();
   android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();
   bg.setColor(colors[count%colors.length]);bg.setCornerRadius(dp(14));card.setBackground(bg);
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(10);target.addView(card,lp);
   TextView heading=dashboardText("▤  "+title,16,true);
   heading.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
   heading.setSingleLine(true);heading.setEllipsize(android.text.TextUtils.TruncateAt.END);
   heading.setTooltipText(title);card.addView(heading);
   String preview=cleanCardPreview(content);
   
   TextView detail=dashboardText(preview,13,false);detail.setTextColor(0xff57635e);
   detail.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);detail.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_START);
   detail.setMaxLines(2);detail.setEllipsize(android.text.TextUtils.TruncateAt.END);
   card.addView(detail);
   card.setMinimumHeight(dp(48));applyTouchFeedback(card);
   card.setContentDescription("Buka nota "+title);
   card.setOnClickListener(v->{maktabah=false;read(k);});count++;
  }
  if(count==0){
   TextView empty=dashboardText(important?"Tiada nota dalam kategori Penting.":"Belum ada nota. Tekan + untuk mencipta nota.",14,false);
   empty.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);target.addView(empty);
  }
 }

 boolean matchesSearch(String content,String[] terms){String normalized=normalizeCompareText(content.replaceAll("\\s+"," "));for(String term:terms)if(!normalized.contains(term))return false;return true;}
 String cleanCardPreview(String raw){
  if(raw==null)return "";
  // Some imported samples contain escaped newline sequences rather than line breaks.
  String cleaned=raw.replace("\\r\\n","\n").replace("\\n","\n").replace("\\r","\n").replace("\\t"," ");
  // Remove entire subtopic heading lines before flattening the card preview.
  cleaned=lectureHeadingPattern().matcher(cleaned).replaceAll("");
  cleaned=cleaned.replaceAll("(?m)^[\\t ]*##(?!#)[^\\r\\n]*","");
  cleaned=cleaned.replaceAll("(?i)"+NoteBoxes.MARKER," ");
  cleaned=cleaned.replaceAll("(?i)---(?:BERKOTAK|MATAN|SYARAHAN|DALIL|TERJEMAHAN|KHULASAH|DOA|IKTIBAR|SYAFII|HANAFI|MALIKI|HANBALI|MUQARAN|TAMAT|FLOWER|GEOMETRIC|CLASSIC)---"," ");
  cleaned=cleaned.replaceAll("(?i)</?[biu]>","");
  cleaned=formattedReadingText(cleaned).toString();
  cleaned=cleaned.replaceAll("(?<!\\S)---(?!\\S)"," ").replaceAll("\\s+"," ").trim();
  // Keep logical text order; Android resolves mixed-direction text as a whole.
  return cleaned;
 }
 void chooseBulkPostings(){
  final boolean books=maktabah;
  final String prefix=books?"m_":"n_";
  ArrayList<String> keys=new ArrayList<>();
  java.util.Map<String,?> snapshot=prefs.getAll();
  for(String k:snapshot.keySet())if(k.startsWith(prefix)&&snapshot.get(k) instanceof String&&!prefs.getBoolean("deleted_"+k,false)&&(categoryFilter.equals("Semua")||categoryFilter.equals(prefs.getString("cat_"+k,"Tanpa kategori"))))keys.add(k);
  Collections.sort(keys,(a,b)->prefs.getString("title_"+a,"").compareToIgnoreCase(prefs.getString("title_"+b,"")));
  if(keys.isEmpty())return;
  String[] labels=new String[keys.size()];boolean[] checked=new boolean[keys.size()];
  for(int i=0;i<keys.size();i++){String k=keys.get(i);labels[i]=prefs.getString("title_"+k,"Tanpa tajuk")+" — "+prefs.getString("cat_"+k,"Tanpa kategori");}
  AlertDialog picker=new AlertDialog.Builder(this).setTitle("Pilih posting").setMultiChoiceItems(labels,checked,(d,i,on)->checked[i]=on).setNeutralButton("Pilih semua",null).setNegativeButton("Batal",null).setPositiveButton("Seterusnya",(d,w)->{
   ArrayList<String> chosen=new ArrayList<>();for(int i=0;i<keys.size();i++)if(checked[i])chosen.add(keys.get(i));
   if(chosen.isEmpty()){Toast.makeText(this,"Tiada posting dipilih",Toast.LENGTH_SHORT).show();return;}
   new AlertDialog.Builder(this).setTitle(chosen.size()+" posting dipilih").setItems(new String[]{"Pindah","Padam"},(action,which)->{
    if(which==1){
     new AlertDialog.Builder(this).setTitle("Alih ke Tong Sampah").setMessage("Alih "+chosen.size()+" posting ke Tong Sampah? Boleh dipulihkan melalui Tetapan > Tong sampah.").setNegativeButton("Batal",null).setPositiveButton("Padam",(confirm,button)->{
      if(maktabah!=books)return;
      android.content.SharedPreferences.Editor changes=prefs.edit();int removed=0;long now=System.currentTimeMillis();
      for(String k:chosen)if(k.startsWith(prefix)&&prefs.contains(k)&&!prefs.getBoolean("deleted_"+k,false)){changes.putBoolean("deleted_"+k,true).putLong("trashed_at_"+k,now);removed++;}
      if(!changes.commit()){Toast.makeText(this,"Gagal mengalihkan posting",Toast.LENGTH_LONG).show();return;}
      Toast.makeText(this,removed+" posting dialihkan ke Tong Sampah",Toast.LENGTH_SHORT).show();notesPage();
     }).show();return;
    }
   ArrayList<String> destinations=new ArrayList<>();destinations.add("Tanpa kategori");
   for(String cat:categories())if(!destinations.contains(cat)&&!cat.equals("Semua"))destinations.add(cat);
   new AlertDialog.Builder(this).setTitle("Pindah ke Board").setItems(destinations.toArray(new String[0]),(a,i)->{
    String target=destinations.get(i);
    new AlertDialog.Builder(this).setMessage("Pindah "+chosen.size()+" posting ke "+target+"?").setNegativeButton("Batal",null).setPositiveButton("Pindah",(b,j)->{
     if(maktabah!=books||(!target.equals("Tanpa kategori")&&!categories().contains(target)))return;
     android.content.SharedPreferences.Editor changes=prefs.edit();int moved=0;
     for(String k:chosen)if(k.startsWith(prefix)&&prefs.contains(k)&&!prefs.getBoolean("deleted_"+k,false)){changes.putString("cat_"+k,target);moved++;}
     if(!changes.commit()){Toast.makeText(this,"Gagal menyimpan pemindahan",Toast.LENGTH_LONG).show();return;}
     Toast.makeText(this,moved+" posting dipindahkan",Toast.LENGTH_SHORT).show();notesPage();
    }).show();
   }).setNegativeButton("Batal",null).show();
   }).setNegativeButton("Batal",null).show();
  }).create();
  picker.setOnShowListener(d->picker.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v->{boolean all=true;for(boolean on:checked)if(!on){all=false;break;}for(int i=0;i<checked.length;i++){checked[i]=!all;picker.getListView().setItemChecked(i,!all);}}));
  picker.show();
 }
 int postingPage=0; String postingPageContext="";
 
 org.json.JSONArray deliveryRecords(String k){try{return new org.json.JSONArray(prefs.getString("delivery_"+k,"[]"));}catch(Exception e){return new org.json.JSONArray();}}
 String deliverySearch(String k){if(maktabah)return "";StringBuilder b=new StringBuilder();org.json.JSONArray a=deliveryRecords(k);for(int i=0;i<a.length();i++){org.json.JSONObject o=a.optJSONObject(i);if(o!=null)b.append(" ").append(o.optString("place"));}return b.toString();}
 void saveDelivery(String k,org.json.JSONArray a){prefs.edit().putString("delivery_"+k,a.toString()).apply();}
 void showDelivery(String k,String filter){
  org.json.JSONArray a=deliveryRecords(k);
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(16),dp(12),dp(16),dp(12));panel.setBackground(rounded(0xfffaf8ef,0xffc5aa69,16));
  TextView heading=text(prefs.getString("title_"+k,"Tanpa tajuk"),16);heading.setTextColor(0xff176b47);heading.setGravity(Gravity.CENTER);panel.addView(heading);
  ScrollView scroll=new ScrollView(this);LinearLayout rows=new LinearLayout(this);rows.setOrientation(LinearLayout.VERTICAL);scroll.addView(rows);panel.addView(scroll,new LinearLayout.LayoutParams(-1,dp(Math.min(320,Math.max(60,a.length()*76)))));
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Rekod Penyampaian").setView(panel).setPositiveButton("Tutup",null).create();
  if(a.length()==0){TextView empty=text("Belum ada rekod penyampaian",14);empty.setPadding(0,dp(12),0,dp(12));rows.addView(empty);}
  for(int i=0;i<a.length();i++){final int index=i;org.json.JSONObject o=a.optJSONObject(i);if(o==null)continue;
   LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(10),dp(8),dp(8),dp(8));row.setBackground(rounded(0xfffafcf8,0xffd8c69a,12));
   TextView label=text(o.optString("place")+"\n"+o.optString("date"),14);label.setTextColor(0xff176b47);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
   TextView edit=text("✎",22);edit.setPadding(dp(12),dp(8),dp(12),dp(8));edit.setContentDescription("Edit rekod");row.addView(edit);edit.setOnClickListener(v->{dialog.dismiss();editDelivery(k,filter,index);});
   TextView del=text("×",24);del.setPadding(dp(12),dp(8),dp(12),dp(8));del.setContentDescription("Padam rekod");row.addView(del);del.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("Padam rekod penyampaian ini?").setPositiveButton("Padam",(d,w)->{a.remove(index);saveDelivery(k,a);dialog.dismiss();listPage(filter,false);showDelivery(k,filter);}).setNegativeButton("Batal",null).show());
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(6);rows.addView(row,lp);
  }
  Button add=new Button(this);add.setText("+ Tambah rekod");add.setTextColor(0xffffffff);add.setBackground(rounded(0xff176b47,0xffc5aa69,12));panel.addView(add);add.setOnClickListener(v->{dialog.dismiss();editDelivery(k,filter,-1);});dialog.show();
 }
 void editDelivery(String k,String filter,int index){
  org.json.JSONArray a=deliveryRecords(k);org.json.JSONObject old=index<0?null:a.optJSONObject(index);
  LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(20),dp(8),dp(20),dp(8));
  android.widget.AutoCompleteTextView place=new android.widget.AutoCompleteTextView(this);place.setHint("Nama masjid / surau");place.setSingleLine(true);place.setThreshold(1);
  java.util.TreeSet<String> names=new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);for(String key:prefs.getAll().keySet())if(key.startsWith("delivery_n_")){org.json.JSONArray records=deliveryRecords(key.substring(9));for(int i=0;i<records.length();i++){org.json.JSONObject o=records.optJSONObject(i);if(o!=null&&!o.optString("place").isEmpty())names.add(o.optString("place"));}}
  place.setAdapter(new android.widget.ArrayAdapter<String>(this,android.R.layout.simple_dropdown_item_1line,new ArrayList<String>(names)));form.addView(place);if(old!=null)place.setText(old.optString("place"));
  java.text.SimpleDateFormat fmt=new java.text.SimpleDateFormat("dd/MM/yyyy",java.util.Locale.ROOT);fmt.setLenient(false);java.util.Calendar cal=java.util.Calendar.getInstance();if(old!=null)try{cal.setTime(fmt.parse(old.optString("date")));}catch(Exception ignored){}
  Button date=new Button(this);date.setText(fmt.format(cal.getTime()));form.addView(date);date.setOnClickListener(v->new android.app.DatePickerDialog(this,(p,y,m,d)->{cal.set(y,m,d);date.setText(fmt.format(cal.getTime()));},cal.get(java.util.Calendar.YEAR),cal.get(java.util.Calendar.MONTH),cal.get(java.util.Calendar.DAY_OF_MONTH)).show());
  AlertDialog editor=new AlertDialog.Builder(this).setTitle(index<0?"Tambah rekod":"Edit rekod").setView(form).setPositiveButton("Simpan",null).setNegativeButton("Batal",(d,w)->showDelivery(k,filter)).create();
  editor.setOnShowListener(d->editor.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{String name=place.getText().toString().trim();if(name.isEmpty()){place.setError("Masukkan nama tempat");return;}try{org.json.JSONObject o=new org.json.JSONObject();o.put("place",name);o.put("date",fmt.format(cal.getTime()));if(index<0)a.put(o);else a.put(index,o);saveDelivery(k,a);editor.dismiss();listPage(filter,false);showDelivery(k,filter);}catch(Exception e){Toast.makeText(this,"Rekod tidak dapat disimpan",Toast.LENGTH_SHORT).show();}}));editor.show();
 }
 void addHomeNoteStatus(LinearLayout row,String key){
  if(key==null||!(key.startsWith("n_")||key.startsWith("m_")))return;
  int status=noteStatus(key);
  View dot=new View(this);
  android.graphics.drawable.GradientDrawable circle=new android.graphics.drawable.GradientDrawable();
  circle.setShape(android.graphics.drawable.GradientDrawable.OVAL);
  circle.setColor(new int[]{0xff9ca3af,0xff21865b,0xffb58916,0xffd45151}[status]);
  dot.setBackground(circle);dot.setContentDescription(noteStatusLabels[status]);
  LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(dp(8),dp(8));params.rightMargin=dp(5);
  row.addView(dot,params);
 }
 int noteStatusFilter=0,bookStatusFilter=0;
 int activeStatusFilter(){return maktabah?bookStatusFilter:noteStatusFilter;}
 final String[] noteStatusLabels={"Tanpa status","Sedia disampaikan","Dalam penyediaan","Belum lengkap"};
 int noteStatus(String k){return Math.max(0,Math.min(3,prefs.getInt("note_status_"+k,0)));}
 boolean matchesNoteStatus(String k){int f=activeStatusFilter();return f==0||noteStatus(k)==(f==4?0:f);}
 void chooseNoteStatus(String k,String filter){showPostingStatusPopup(k,()->listPage(filter,false));}
 void chooseNoteStatusFilter(String filter){new AlertDialog.Builder(this).setTitle(maktabah?"Tapis status kitab":"Tapis status nota").setSingleChoiceItems(new String[]{"Semua status","Sedia disampaikan","Dalam penyediaan","Belum lengkap","Tanpa status"},activeStatusFilter(),(d,i)->{if(maktabah)bookStatusFilter=i;else noteStatusFilter=i;d.dismiss();listPage(filter,true);}).setNegativeButton("Batal",null).show();}
 void list(String filter){listPage(filter,false);}
 void listPage(String filter,boolean pageNavigation){filter=filter.trim();String context=maktabah+"|"+categoryFilter+"|"+sortMode+"|"+filter+"|"+activeStatusFilter();if(!context.equals(postingPageContext)){postingPage=0;postingPageContext=context;}final String pageFilter=filter;final boolean showPreview=prefs.getBoolean("show_list_preview",true);String query=normalizeCompareText(filter.replaceAll("\\s+"," "));String[] terms=query.isEmpty()?new String[0]:query.split(" ");items.removeAllViews();ArrayList<String> keys=new ArrayList<>();java.util.Map<String,?> listSnapshot=prefs.getAll();for(String k:listSnapshot.keySet())if(k.startsWith(maktabah?"m_":"n_")&&listSnapshot.get(k) instanceof String&&!prefs.getBoolean("deleted_"+k,false))keys.add(k);Collections.sort(keys,(a,b)->{
   boolean pinA=prefs.getBoolean("pinned_"+a,false),pinB=prefs.getBoolean("pinned_"+b,false);
   if(pinA!=pinB)return pinA?-1:1;
   boolean matanA=isMatanBook(a),matanB=isMatanBook(b);
   if(!pinA&&matanA!=matanB)return matanA?-1:1;
   if(maktabah&&prefs.getBoolean("book_manual_order",false)&&!"New".equals(sortMode)&&!"Old".equals(sortMode)&&!"Latest Updated".equals(sortMode)){int rank=Integer.compare(prefs.getInt("book_rank_"+a,Integer.MAX_VALUE),prefs.getInt("book_rank_"+b,Integer.MAX_VALUE));if(rank!=0)return rank;}
   if("Tajuk A–Z".equals(sortMode)){int byTitle=prefs.getString("title_"+a,"").trim().compareToIgnoreCase(prefs.getString("title_"+b,"").trim());if(byTitle!=0)return byTitle;}
   if("Kerap dibuka".equals(sortMode)){int byViews=Long.compare(prefs.getLong("viewed_"+b,0),prefs.getLong("viewed_"+a,0));if(byViews!=0)return byViews;}
   String datePrefix="Latest Updated".equals(sortMode)?"updated_":"created_";long ta=prefs.getLong(datePrefix+a,0),tb=prefs.getLong(datePrefix+b,0);
   int byDate="Old".equals(sortMode)?Long.compare(ta,tb):Long.compare(tb,ta);return byDate!=0?byDate:a.compareTo(b);
  });int matches=0;for(String k:keys){String v=prefs.getString(k,"");String heading=prefs.getString("title_"+k,"");if(!matchesSearch(heading+" "+v+" "+prefs.getString("cat_"+k,"Tanpa kategori")+deliverySearch(k),terms))continue;if(!categoryFilter.equals("Semua")&&!categoryFilter.equals(prefs.getString("cat_"+k,"Tanpa kategori")))continue;if(!matchesNoteStatus(k))continue;matches++;}if(matches>0||activeStatusFilter()!=0){
 LinearLayout countRow=new LinearLayout(this);countRow.setOrientation(LinearLayout.HORIZONTAL);countRow.setGravity(Gravity.CENTER_VERTICAL);countRow.setPadding(dp(16),0,dp(12),0);
 TextView countLabel=text(matches+" "+(maktabah?"kitab":"nota"),12);countLabel.setPadding(0,0,0,0);countLabel.setTextColor(0xff687078);countRow.addView(countLabel,new LinearLayout.LayoutParams(0,-2,1));
 TextView bulk=text("☑",19);bulk.setPadding(0,0,0,0);bulk.setTextColor(0xff216e4e);bulk.setGravity(Gravity.CENTER);bulk.setContentDescription("Pilih posting untuk pindah atau padam");countRow.addView(bulk,new LinearLayout.LayoutParams(dp(36),dp(30)));bulk.setOnClickListener(v->chooseBulkPostings());
 {TextView statusFilter=text(activeStatusFilter()==0?"☷":"☷ •",19);statusFilter.setPadding(0,0,0,0);statusFilter.setTextColor(0xff216e4e);statusFilter.setGravity(Gravity.CENTER);statusFilter.setContentDescription(maktabah?"Tapis status kitab":"Tapis status nota");countRow.addView(statusFilter,new LinearLayout.LayoutParams(dp(36),dp(30)));statusFilter.setOnClickListener(v->chooseNoteStatusFilter(pageFilter));}
 String resumeKey=prefs.getString(maktabah?"reading_last_m":"reading_last_n","");
 if(query.isEmpty()&&resumeKey.startsWith(maktabah?"m_":"n_")&&prefs.contains(resumeKey)&&!prefs.getBoolean("deleted_"+resumeKey,false)){
  String resumeTitle=prefs.getString("title_"+resumeKey,"Tanpa tajuk").trim();
  TextView resume=text("Sambung: "+resumeTitle+"  →",12);
  resume.setTypeface(null,android.graphics.Typeface.BOLD);resume.setTextColor(0xff566a70);
  resume.setSingleLine(true);resume.setEllipsize(android.text.TextUtils.TruncateAt.END);
  resume.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
  resume.setContentDescription("Sambung bacaan "+resumeTitle);resume.setPadding(dp(6),dp(2),0,dp(2));
  applyTouchFeedback(resume);resume.setOnClickListener(v->resumeReading(resumeKey));
  countRow.addView(resume,new LinearLayout.LayoutParams(0,-2,2));
 }
 if(compactSummary!=null){compactSummary.removeAllViews();compactSummary.addView(countRow,new LinearLayout.LayoutParams(-1,-2));}else items.addView(countRow);
}else if(compactSummary!=null)compactSummary.removeAllViews();if(matches==0){TextView empty=text(keys.isEmpty()?(maktabah?"▤  Belum ada kitab\nTekan + Kitab baharu untuk bermula":"✎  Belum ada nota\nTekan + Nota baharu untuk mula mencatat"):"Tiada hasil carian yang sepadan",17);empty.setGravity(Gravity.CENTER);empty.setTextColor(0xff727985);empty.setPadding(dp(20),dp(56),dp(20),dp(56));items.addView(empty);if(keys.isEmpty()&&query.isEmpty()){empty.setContentDescription(maktabah?"Tambah kitab baharu":"Tambah nota baharu");applyTouchFeedback(empty);empty.setOnClickListener(v->edit(null));}else{empty.setText(query.isEmpty()?(maktabah?"Tiada kitab dalam kategori ini":"Tiada nota dalam kategori ini"):"Tiada hasil carian yang sepadan");}if(!query.isEmpty())empty.setText("Tiada hasil untuk: "+(filter.length()>60?filter.substring(0,60)+"…":filter));}boolean twoColumnList=root.findViewWithTag("board_list_pane")==null&&getResources().getConfiguration().screenWidthDp>=600;
 LinearLayout cardRow=null;int visibleCards=0;
 // In unfolded mode show each group of ten as five cards per column.
 ArrayList<String> visibleKeys=new ArrayList<>();
 for(String candidate:keys){
  String body=prefs.getString(candidate,"");
  String heading=prefs.getString("title_"+candidate,"");
  if(!matchesSearch(heading+" "+body+" "+prefs.getString("cat_"+candidate,"Tanpa kategori")+deliverySearch(candidate),terms))continue;
  if(!categoryFilter.equals("Semua")&&!categoryFilter.equals(prefs.getString("cat_"+candidate,"Tanpa kategori")))continue;
  if(!matchesNoteStatus(candidate))continue;
  visibleKeys.add(candidate);
 }
 final int pageCount=Math.max(1,(visibleKeys.size()+19)/20);postingPage=Math.max(0,Math.min(postingPage,pageCount-1));
 visibleKeys=new ArrayList<>(visibleKeys.subList(postingPage*20,Math.min(visibleKeys.size(),postingPage*20+20)));
 ArrayList<String> displayKeys=new ArrayList<>();
 if(twoColumnList){
  for(int start=0;start<visibleKeys.size();start+=10){
   int groupSize=Math.min(10,visibleKeys.size()-start);
   int leftCount=Math.min(5,groupSize);
   for(int row=0;row<leftCount;row++){
    displayKeys.add(visibleKeys.get(start+row));
    if(row+leftCount<groupSize)displayKeys.add(visibleKeys.get(start+row+leftCount));
   }
  }
 }else displayKeys.addAll(visibleKeys);
 for(String k:displayKeys){String v=prefs.getString(k,"");String heading=prefs.getString("title_"+k,"");String shown=(heading.trim().isEmpty()?(cleanCardPreview(v).isEmpty()?"Tanpa tajuk":cleanCardPreview(v)):heading.trim());shown=plainDisplayTitle(shown);if(shown.length()>70)shown=shown.substring(0,70)+"…";if(shown.trim().isEmpty())shown="Tanpa tajuk";if(!matchesSearch(heading+" "+v+" "+prefs.getString("cat_"+k,"Tanpa kategori")+deliverySearch(k),terms))continue;if(!categoryFilter.equals("Semua")&&!categoryFilter.equals(prefs.getString("cat_"+k,"Tanpa kategori")))continue;String preview=cleanCardPreview(v);if(preview.isEmpty())preview="Belum ada kandungan";String cat=prefs.getString("cat_"+k,"Tanpa kategori").trim();if(cat.isEmpty())cat="Tanpa kategori";long stamp=prefs.getLong("updated_"+k,0);String date=stamp>0?new java.text.SimpleDateFormat("dd/MM/yyyy",java.util.Locale.getDefault()).format(new java.util.Date(stamp)):"Belum dikemas kini";String previewText=preview;
 String cardTitle=(prefs.getBoolean("pinned_"+k,false)?"📌  ":"")+shown;
 LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);
 card.setBackground(postingPinSurface(k,k.equals(lastOpenedCard)));
 card.setElevation(0);card.setPadding(dp(twoColumnList?12:16),dp(showPreview?3:2),dp(twoColumnList?12:16),dp(showPreview?3:2));
 TextView headingView=dashboardText(cardTitle,14,false);headingView.setTypeface(null,android.graphics.Typeface.NORMAL);
 headingView.setIncludeFontPadding(false);headingView.setSingleLine(true);headingView.setEllipsize(android.text.TextUtils.TruncateAt.END);headingView.setTextColor(0xff30343b);
 LinearLayout titleRow=new LinearLayout(this);titleRow.setOrientation(LinearLayout.HORIZONTAL);titleRow.setGravity(Gravity.CENTER_VERTICAL);
 int status=noteStatus(k);
 {View dot=new View(this);android.graphics.drawable.GradientDrawable circle=new android.graphics.drawable.GradientDrawable();circle.setShape(android.graphics.drawable.GradientDrawable.OVAL);circle.setColor(new int[]{0xff9ca3af,0xff21865b,0xffb58916,0xffd45151}[status]);dot.setBackground(circle);dot.setContentDescription(noteStatusLabels[status]);LinearLayout.LayoutParams dotParams=new LinearLayout.LayoutParams(dp(8),dp(8));dotParams.leftMargin=dp(2);dotParams.rightMargin=dp(4);titleRow.addView(dot,dotParams);}
 card.setPadding(dp(6),dp(showPreview?3:2),dp(6),dp(showPreview?3:2));
 android.widget.ImageView listIcon=new android.widget.ImageView(this);listIcon.setImageDrawable(new PostingOutline(maktabah));listIcon.setColorFilter(prefs.getBoolean("pinned_"+k,false)?0xff8b6925:0xff536a5c);listIcon.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);LinearLayout.LayoutParams listIconParams=new LinearLayout.LayoutParams(dp(17),dp(17));listIconParams.rightMargin=dp(9);titleRow.addView(listIcon,listIconParams);headingView.setPadding(0,0,dp(4),0);headingView.setGravity(Gravity.CENTER_VERTICAL);titleRow.setMinimumHeight(dp(38));titleRow.addView(headingView,new LinearLayout.LayoutParams(0,-2,1f));
 if(!showPreview&&stamp>0){java.util.Calendar cal=java.util.Calendar.getInstance();int currentYear=cal.get(java.util.Calendar.YEAR);cal.setTimeInMillis(stamp);String[] months={"Jan","Feb","Mac","Apr","Mei","Jun","Jul","Ogo","Sep","Okt","Nov","Dis"};String shortDate=cal.get(java.util.Calendar.YEAR)==currentYear?String.format(java.util.Locale.ROOT,"%02d %s",cal.get(java.util.Calendar.DAY_OF_MONTH),months[cal.get(java.util.Calendar.MONTH)]):new java.text.SimpleDateFormat("dd.MM.yy",java.util.Locale.ROOT).format(new java.util.Date(stamp));TextView sideDate=dashboardText(shortDate,9,false);sideDate.setSingleLine(true);sideDate.setIncludeFontPadding(false);sideDate.setTextColor(0xff174d37);sideDate.setGravity(Gravity.CENTER);sideDate.setPadding(dp(4),dp(1),dp(4),dp(1));android.graphics.drawable.GradientDrawable dateFrame=homeGlossy(0,20);dateFrame.setStroke(Math.max(1,Math.round(getResources().getDisplayMetrics().density*0.7f)),0xffc5ae76);sideDate.setBackground(dateFrame);titleRow.addView(sideDate,new LinearLayout.LayoutParams(-2,-2));}
 LinearLayout.LayoutParams compactTitleParams=new LinearLayout.LayoutParams(-1,-2);compactTitleParams.bottomMargin=showPreview?-dp(8):0;card.addView(titleRow,compactTitleParams);
 TextView previewView=text(previewText,15);previewView.setTextColor(0xff30343b);
 previewView.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);previewView.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_START);
 previewView.setIncludeFontPadding(false);previewView.setMaxLines(2);previewView.setMinLines(twoColumnList?2:1);previewView.setEllipsize(android.text.TextUtils.TruncateAt.END);
 previewView.setLineSpacing(dp(1),1.0f);if(showPreview)card.addView(previewView,new LinearLayout.LayoutParams(-1,-2));
 LinearLayout meta=new LinearLayout(this);meta.setGravity(Gravity.CENTER_VERTICAL);
 TextView categoryView=text(cat,12);categoryView.setIncludeFontPadding(false);categoryView.setTextColor(0xff687078);categoryView.setSingleLine(true);
 categoryView.setEllipsize(android.text.TextUtils.TruncateAt.END);
 if(showPreview)meta.addView(categoryView,new LinearLayout.LayoutParams(0,-2,1f));else meta.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
 TextView dateView=text(date,12);dateView.setIncludeFontPadding(false);dateView.setTextColor(0xff687078);dateView.setGravity(Gravity.END);
 dateView.setSingleLine(true);dateView.setEllipsize(android.text.TextUtils.TruncateAt.END);
 meta.addView(dateView,new LinearLayout.LayoutParams(-2,-2));
 LinearLayout.LayoutParams compactMetaParams=new LinearLayout.LayoutParams(-1,-2);compactMetaParams.topMargin=-dp(8);if(showPreview)card.addView(meta,compactMetaParams);
 LinearLayout.LayoutParams noteCardParams=new LinearLayout.LayoutParams(twoColumnList?0:-1,-2,twoColumnList?1f:0f);noteCardParams.setMargins(dp(twoColumnList?4:12),dp(2),dp(twoColumnList?4:12),dp(2));card.setContentDescription((prefs.getBoolean("pinned_"+k,false)?"Disemat. ":"")+(maktabah?"Buka kitab: ":"Buka nota: ")+shown+", kategori "+cat+", "+date);applyTouchFeedback(card);card.setFocusable(true);
 if(twoColumnList){
  if(visibleCards%2==0){cardRow=new LinearLayout(this);cardRow.setOrientation(LinearLayout.HORIZONTAL);cardRow.setPadding(dp(8),0,dp(8),0);items.addView(cardRow,new LinearLayout.LayoutParams(-1,-2));}
  cardRow.addView(card,noteCardParams);
 }else items.addView(card,noteCardParams);
 visibleCards++;View line=new View(this);line.setBackgroundColor(0xffe5e9e5);--matches;
 card.setOnLongClickListener(w->{
  if(listScroll!=null){if(maktabah)savedBooksScroll=listScroll.getScrollY();else savedNotesScroll=listScroll.getScrollY();}
  String label=prefs.getString("title_"+k,"").trim();
  boolean pinned=prefs.getBoolean("pinned_"+k,false);
  String pinAction=pinned?"Nyahsemat":"Semat (Pin)";
  new AlertDialog.Builder(this).setTitle(label.isEmpty()?"Tanpa tajuk":label)
   .setItems(maktabah?new String[]{pinAction,"Status kitab","Padam / Alih ke Tong Sampah"}:new String[]{pinAction,"Status nota","Rekod penyampaian ("+deliveryRecords(k).length()+")","Padam / Alih ke Tong Sampah"},(d,i)->{
    if(i==0){prefs.edit().putBoolean("pinned_"+k,!pinned).putLong("pinned_at_"+k,!pinned?System.currentTimeMillis():0L).apply();postingPage=0;listPage(pageFilter,true);}
    else if(i==1)chooseNoteStatus(k,pageFilter);else if(!maktabah&&i==2)showDelivery(k,pageFilter);else confirmDelete(k);
   }).setNegativeButton("Batal",null).show();
  return true;
 });
 card.setOnClickListener(w->{
  if(listScroll!=null){if(maktabah)savedBooksScroll=listScroll.getScrollY();else savedNotesScroll=listScroll.getScrollY();}
  lastOpenedCard=k;read(k);
 });}
 if(pageCount>1){
  LinearLayout pagination=new LinearLayout(this);pagination.setOrientation(LinearLayout.VERTICAL);pagination.setGravity(Gravity.CENTER);pagination.setBackground(pageGlow(0xfffcfdf9,0xffcbb77e,12));pagination.setElevation(dp(5));items.setClipChildren(false);items.setClipToPadding(false);if(android.os.Build.VERSION.SDK_INT>=28){pagination.setOutlineAmbientShadowColor(0xffa8a49a);pagination.setOutlineSpotShadowColor(0xff9f9b92);}pagination.setPadding(dp(6),dp(7),dp(6),dp(8));
  LinearLayout pages=new LinearLayout(this);pages.setGravity(Gravity.CENTER);
  TextView prev=paginationChip("‹",false,true,postingPage>0);prev.setContentDescription("Halaman sebelumnya");pages.addView(prev,paginationParams());prev.setOnClickListener(v->{if(postingPage>0){postingPage--;listPage(pageFilter,true);}});prev.setEnabled(postingPage>0);
  for(int i=0;i<pageCount;i++){
   final int target=i;
   if(pageCount>5&&i!=0&&i!=pageCount-1&&Math.abs(i-postingPage)>1){if(i==1||i==postingPage+2){TextView dots=paginationChip("…",false,false,false);pages.addView(dots,paginationParams());}continue;}
   TextView number=paginationChip(String.valueOf(i+1),i==postingPage,false,true);number.setContentDescription("Halaman "+(i+1));number.setSelected(i==postingPage);pages.addView(number,paginationParams());number.setOnClickListener(v->{if(postingPage!=target){postingPage=target;listPage(pageFilter,true);}});
  }
  TextView next=paginationChip("›",false,true,postingPage+1<pageCount);next.setContentDescription("Halaman seterusnya");pages.addView(next,paginationParams());next.setOnClickListener(v->{if(postingPage+1<pageCount){postingPage++;listPage(pageFilter,true);}});next.setEnabled(postingPage+1<pageCount);
  pagination.addView(pages);
  TextView indicator=text("Halaman "+(postingPage+1)+" daripada "+pageCount,11);indicator.setTextColor(0xff66756c);indicator.setGravity(Gravity.CENTER);indicator.setPadding(0,dp(6),0,0);pagination.addView(indicator);LinearLayout.LayoutParams pagerFrame=new LinearLayout.LayoutParams(-1,-2);pagerFrame.setMargins(dp(12),dp(8),dp(12),dp(16));items.addView(pagination,pagerFrame);
 }
 if(pageNavigation&&listScroll!=null)listScroll.post(()->{if(listScroll!=null)listScroll.scrollTo(0,0);});
 }

 LinearLayout.LayoutParams paginationParams(){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(36),dp(36));lp.setMargins(dp(3),0,dp(3),0);return lp;}
 TextView paginationChip(String label,boolean active,boolean arrow,boolean enabled){
  TextView chip=text(label,arrow?22:14);chip.setGravity(Gravity.CENTER);chip.setPadding(0,0,0,0);chip.setTextColor(active?0xffffffff:enabled?0xff216e4e:0xffb7bdb5);
  android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setCornerRadius(dp(9));bg.setColor(active?0xff216e4e:0x00000000);if(arrow)bg.setStroke(dp(1),enabled?0xffb9cfc3:0xffdedfd6);chip.setBackground(bg);return chip;
 }
 android.view.ScaleGestureDetector lectureScale;
 View lectureHighlighted;
 int readerBuiltWidthPx=0;
 void enableLectureZoom(String key){
  final View activeRoot=root;
  lectureScale=new android.view.ScaleGestureDetector(this,new android.view.ScaleGestureDetector.SimpleOnScaleGestureListener(){
   float scale=1f;
   @Override public boolean onScaleBegin(android.view.ScaleGestureDetector d){scale=1f;return true;}
   @Override public boolean onScale(android.view.ScaleGestureDetector d){scale*=d.getScaleFactor();return true;}
   @Override public void onScaleEnd(android.view.ScaleGestureDetector d){
    int old=prefs.getInt("reader_font_level",1);
    int next=Math.max(0,Math.min(3,old+(scale>1.12f?1:scale<0.89f?-1:0)));
    if(next!=old)activeRoot.post(()->{if(root==activeRoot&&key.equals(selected)){saveReaderPosition(key);prefs.edit().putInt("reader_font_level",next).apply();read(key);}});
   }
  });
 }
 void markLectureParagraph(View paragraph){
  if(lectureHighlighted!=null)lectureHighlighted.setBackgroundColor(lectureDark()?0xff202824:Color.TRANSPARENT);
  if(lectureHighlighted==paragraph){lectureHighlighted=null;return;}
  lectureHighlighted=paragraph;paragraph.setBackgroundColor(lectureDark()?0xff365746:0xffe3f2e7);
 }

 // Shared quiet pearl shade for secondary screens; home retains its animated aura.
 android.graphics.drawable.GradientDrawable pageShade(){
  return new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{0xffe6f2e9,0xfffdfdf9,0xfffff5d9});
 }
 class PageGlowDrawable extends android.graphics.drawable.GradientDrawable {
  final int radius;final android.graphics.Paint glow=new android.graphics.Paint(3);
  final android.graphics.Path path=new android.graphics.Path();final android.graphics.PathMeasure measure=new android.graphics.PathMeasure();final float[] pos=new float[2];
  final Runnable tick=()->invalidateSelf();
  PageGlowDrawable(int radius){this.radius=radius;}
  PageGlowDrawable(Orientation orientation,int[] colors,int radius){super(orientation,colors);this.radius=radius;}
  @Override public void draw(android.graphics.Canvas canvas){
   super.draw(canvas);android.graphics.Rect b=getBounds();if(b.width()<4||b.height()<4)return;
   float w=Math.max(1f,getResources().getDisplayMetrics().density*0.85f),inset=w/2f+0.5f;
   android.graphics.RectF frame=new android.graphics.RectF(b.left+inset,b.top+inset,b.right-inset,b.bottom-inset);
   float rad=Math.min(dp(radius),Math.min(frame.width(),frame.height())/2f);
   path.reset();path.addRoundRect(frame,rad,rad,android.graphics.Path.Direction.CW);measure.setPath(path,true);
   float length=measure.getLength(),phase=(android.os.SystemClock.uptimeMillis()%15000L)/15000f;
   glow.setStyle(android.graphics.Paint.Style.STROKE);glow.setStrokeWidth(w*1.5f);
   for(int i=0;i<6;i++){
    int colorIndex=i%3;
    measure.getPosTan(((phase+i/6f)%1f)*length,pos,null);
    glow.setShader(new android.graphics.RadialGradient(pos[0],pos[1],dp(24),new int[]{colorIndex==2?0xfff8fff9:0xfffefef5,colorIndex==0?0xcc39a875:colorIndex==1?0xccd6ae48:0x99d8e5df,colorIndex==0?0x0039a875:colorIndex==1?0x00d6ae48:0x00d8e5df},new float[]{0f,0.3f,1f},android.graphics.Shader.TileMode.CLAMP));
    canvas.drawPath(path,glow);
   }
   glow.setShader(null);
   if(isVisible()&&getCallback()!=null){unscheduleSelf(tick);scheduleSelf(tick,android.os.SystemClock.uptimeMillis()+40L);}
  }
  @Override public boolean setVisible(boolean visible,boolean restart){if(!visible)unscheduleSelf(tick);boolean changed=super.setVisible(visible,restart);if(visible)invalidateSelf();return changed;}
 }
 android.graphics.drawable.GradientDrawable pageGlow(int fill,int stroke,int radius){
  PageGlowDrawable d=new PageGlowDrawable(radius);d.setColor(fill);d.setCornerRadius(dp(radius));d.setStroke(dp(1),stroke);return d;
 }
 void applyOuterFlare(View view,int radius){
  android.graphics.drawable.Drawable flare=pageGlow(android.graphics.Color.TRANSPARENT,0xffcbb77e,radius);
  android.graphics.drawable.Drawable existing=view.getForeground();
  view.setForeground(existing==null?flare:new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{existing,flare}));
 }
 android.graphics.drawable.GradientDrawable editorPaperBackground(boolean focused){
  int border=0xffcbb77e;
  return pageGlow(android.graphics.Color.TRANSPARENT,border,12);
 }
 void cleanBase(){
  cancelVocabularyHeadingTap();
  if(vocabularyScope!=null)vocabularyClearSelection();
  readerDetector=null;lectureScale=null;lectureHighlighted=null;root=new LinearLayout(this);root.setOrientation(1);root.setBackground(pageShade());
  final LinearLayout activeRoot=root;
  final int[] lastWidth={0};
  activeRoot.addOnLayoutChangeListener((v,left,top,right,bottom,oldLeft,oldTop,oldRight,oldBottom)->{
   int width=right-left;
   if(width<=0)return;
   int previous=lastWidth[0];lastWidth[0]=width;
   // Split-screen resizing may change window width without folding or recreating Activity.
   if(previous>0&&Math.abs(width-previous)>=dp(16)&&editor!=null){
    // Reflow the active editor in place when the split-screen divider moves.
    // Avoid rebuilding the editor: that would disrupt cursor, undo and autosave.
    final EditText activeEditor=editor;
    activeRoot.post(()->{
     if(root==activeRoot&&editor==activeEditor&&activeEditor.getParent()!=null){
      activeEditor.requestLayout();
      activeEditor.invalidate();
      if(titleEditor!=null){titleEditor.requestLayout();titleEditor.invalidate();}
     }
    });
   }
   // First layout can reveal a different width than the previous window/decor
   // measurement used to build the reader (common on Fold6 multi-window).
   boolean firstReaderWidthMismatch=previous==0&&editor==null&&selected!=null
     &&readerBuiltWidthPx>0&&Math.abs(width-readerBuiltWidthPx)>=dp(16);
   if((firstReaderWidthMismatch||(previous>0&&Math.abs(width-previous)>=dp(16)))&&editor==null&&selected!=null&&!"hafazan_reader".equals(activeRoot.getTag())){
    final String readingKey=selected;
    activeRoot.post(()->{
     if(root==activeRoot&&!isFinishing()&&!isDestroyed()&&editor==null
       &&readingKey.equals(selected)&&prefs.contains(readingKey)){
      saveReaderPosition(readingKey);
      read(readingKey);
     }
    });
   }
  });
  setContentView(root);applySystemBarInsets(root);
 }
 Button action(String label,LinearLayout bar,Runnable callback){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextSize(13);b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(0);b.setMinimumHeight(0);b.setPadding(dp(12),dp(8),dp(12),dp(8));b.setBackground(rounded(0xfff6f8fa,0xffe1e7e3,12));LinearLayout.LayoutParams buttonParams=new LinearLayout.LayoutParams(-2,dp("reader_toolbar".equals(bar.getTag())?34:"editor_format_toolbar".equals(bar.getTag())||"editor_top_toolbar".equals(bar.getTag())?34:42));buttonParams.setMargins(dp(3),dp("reader_toolbar".equals(bar.getTag())||"editor_format_toolbar".equals(bar.getTag())||"editor_top_toolbar".equals(bar.getTag())?3:5),dp(3),dp("reader_toolbar".equals(bar.getTag())||"editor_format_toolbar".equals(bar.getTag())||"editor_top_toolbar".equals(bar.getTag())?3:5));bar.addView(b,buttonParams);if("editor_format_toolbar".equals(bar.getTag())){b.setBackground(rounded(0xfff6f8fa,0xffd0d7de,7));b.setElevation(0);b.setTextColor(0xff344054);b.setPadding(dp(10),dp(3),dp(10),dp(3));}if("editor_top_toolbar".equals(bar.getTag())){android.graphics.drawable.GradientDrawable pearl=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xffffffff,0xffedf7f0});pearl.setCornerRadius(dp(16));pearl.setStroke(dp(1),0xffb6cdbd);b.setBackground(rounded(0xfff6f8fa,0xffd0d7de,8));b.setTextColor(0xff344054);b.setElevation(0);b.setTypeface(android.graphics.Typeface.DEFAULT,android.graphics.Typeface.NORMAL);b.setPadding(dp(9),dp(3),dp(9),dp(3));}if("reader_toolbar".equals(bar.getTag())){android.graphics.drawable.GradientDrawable emerald=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xffffffff,0xffedf7f0});emerald.setCornerRadius(dp(7));emerald.setStroke(dp(1),0xffb6cdbd);b.setBackground(emerald);b.setGravity(Gravity.CENTER);b.setIncludeFontPadding(false);b.setPadding(0,0,0,0);b.setTextColor(0xff216e4e);b.setElevation(0);b.setStateListAnimator(null);b.setSingleLine(true);buttonParams.width=dp(30);buttonParams.height=dp(30);buttonParams.setMargins(dp(2),dp(2),dp(2),dp(2));b.setLayoutParams(buttonParams);b.setTypeface(android.graphics.Typeface.DEFAULT,android.graphics.Typeface.BOLD);}if("editor_format_toolbar".equals(bar.getTag())||"editor_top_toolbar".equals(bar.getTag())){b.setBackground(rounded(0xffffffff,0xffd7dedb,9));b.setElevation(0);b.setTextColor(0xff3c5051);b.setPadding(dp(8),dp(2),dp(8),dp(2));}b.setOnClickListener(v->callback.run());return b;}
 void returnFromReader(){if(crossBack(selected))return;if(isTafsirVerseKey(selected)){String book=tafsirParentKey(selected);stopAutoReading();selected=null;readerScroll=null;showTafsirIndex(book);return;}stopAutoReading();lectureStarted=0;lectureTimerKey=null;if(selected!=null)saveReaderPosition(selected);restartScreenTimer();prefs.edit().putBoolean("reader_clean_mode",false).apply();selected=null;if(sectionOpen)notesPage();else home();}


 long lectureStarted=0;
 String lectureTimerKey=null;
 void startLectureTimer(String key){
  if(!key.equals(lectureTimerKey)||lectureStarted==0){lectureTimerKey=key;lectureStarted=android.os.SystemClock.elapsedRealtime();}
 }
 TextView lectureClock(){
  TextView t=text("",13);t.setGravity(Gravity.CENTER);t.setTextColor(0xff254c39);t.setBackground(rounded(0xfff3f7f3,0xffbed2c5,20));t.setElevation(dp(5));return t;
 }
 void revealLectureClock(FrameLayout frame,TextView clock){
  long sec=Math.max(0,(android.os.SystemClock.elapsedRealtime()-lectureStarted)/1000);
  clock.setText(String.format(java.util.Locale.ROOT,"%02d:%02d:%02d",sec/3600,(sec/60)%60,sec%60));
  if(clock.getParent()==null){FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(dp(100),dp(32),Gravity.CENTER);p.bottomMargin=dp(130);frame.addView(clock,p);}
 }
 int lecturePaper(){return new int[]{0xffffffff,0xfffffefd,0xfff8eed8,0xff202824}[Math.max(0,Math.min(3,prefs.getInt("lecture_paper",0)))];}
 boolean lectureDark(){return prefs.getInt("lecture_paper",0)==3;}
 void applyLectureDark(View v){
  if(v instanceof TextView){TextView t=(TextView)v;t.setTextColor(0xffe5ece7);t.setBackgroundColor(0xff202824);if(t instanceof EditText)t.setHintTextColor(0xffaebdb3);}
  else if(v instanceof android.view.ViewGroup){v.setBackgroundColor(0xff202824);android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++)applyLectureDark(g.getChildAt(i));}
 }
 void choosePostingBackground(String key){
  String[] names={"Pearl–Gold (asal)","Hijau lembut","Biru lembut","Kelabu lembut","Krim lembut","Ungu lembut"};
  new AlertDialog.Builder(this).setTitle("Warna Background").setSingleChoiceItems(names,Math.max(0,Math.min(names.length-1,prefs.getInt("posting_bg_tone",0))),(d,choice)->{saveReaderPosition(key);prefs.edit().putInt("posting_bg_tone",choice).putBoolean("posting_background",true).apply();d.dismiss();read(key);}).setNegativeButton("Batal",null).show();
 }
 android.graphics.drawable.Drawable readerPaperDrawable(int fill,int radius){return homeSectionGlow(false,new int[]{fill},radius);}
 android.graphics.drawable.Drawable postingToneDrawable(int radius){
  int[][] tones={{0xffe9f3eb,0xfffdfdfa,0xfffff6dd},{0xffe0f0e4,0xfffbfdfb,0xffe9f3e2},{0xffe4effa,0xfffcfdff,0xffe9f1fa},{0xffeaedf0,0xfffdfdfd,0xffebeef1},{0xfff6ebd9,0xfffffdf9,0xfffaefdb},{0xfff0e8f6,0xfffdfbff,0xfff2eaf9}};int tone=Math.max(0,Math.min(tones.length-1,prefs.getInt("posting_bg_tone",0)));
  return homeSectionGlow(false,tones[tone],radius);
 }
 void chooseLecturePaper(String key){
  new AlertDialog.Builder(this).setTitle("Warna kertas").setSingleChoiceItems(new String[]{"Putih","Mutiara","Krim","Gelap"},Math.max(0,Math.min(3,prefs.getInt("lecture_paper",0))),(d,w)->{saveReaderPosition(key);prefs.edit().putInt("lecture_paper",w).apply();d.dismiss();read(key);}).setNegativeButton("Tutup",null).show();
 }
 Button lectureSettingsButton(){
  Button b=new Button(this);b.setText("⚙");b.setTextSize(22);b.setPadding(0,0,0,0);b.setMinWidth(0);b.setMinHeight(0);b.setBackground(rounded(0xfff3f7f3,0xffbed2c5,50));b.setElevation(dp(5));b.setContentDescription("Kawalan kuliah");return b;
 }
 FrameLayout.LayoutParams lectureSettingsParams(){
  FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(dp(44),dp(44),Gravity.CENTER);p.topMargin=dp(140);return p;
 }
 void switchLectureView(String key,int mode){
  prefs.edit().putInt("lecture_view_"+key,mode).apply();
  try{readContentSafely(key);}catch(Exception failure){showReaderRecovery(key,failure);}
 }
 void addLectureModeBar(LinearLayout parent,String key,int mode,boolean editing){
  LinearLayout menu=new LinearLayout(this);menu.setTag("lecture_bottom_modes");menu.setGravity(Gravity.CENTER_VERTICAL);menu.setBaselineAligned(false);parent.addView(menu,new LinearLayout.LayoutParams(-1,-2));menu.setPadding(dp(4),0,dp(4),0);
  boolean template=isLectureTemplate(editing?prefs.getString(key,""):selectedReadingText(key));
  String[] labels=template?new String[]{"▤ Paparan Siap","✎ Editor","☷ Expand"}:new String[]{"▤ Paparan Siap","✎ Editor"};
  for(int i=0;i<labels.length;i++){
   final int choice=i;TextView item=text(labels[i],12);item.setGravity(Gravity.CENTER);item.setSingleLine(true);item.setAutoSizeTextTypeUniformWithConfiguration(9,12,1,android.util.TypedValue.COMPLEX_UNIT_SP);item.setTextColor(0xff216e4e);boolean active=editing?i==1:(!template||mode==2?i==0:i==2);item.setTypeface(android.graphics.Typeface.create(active?"sans-serif-medium":"sans-serif",android.graphics.Typeface.NORMAL));item.setIncludeFontPadding(false);item.setPadding(dp(2),0,dp(2),0);item.setBackground(active?pageGlow(0xffdcefe4,0xffcbb77e,12):homeGlossy(0,12));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(30),1);lp.setMargins(dp(2),dp(2),dp(2),dp(2));menu.addView(item,lp);
   item.setOnClickListener(v->{if(editing){if(choice==1)return;finishEditingSafely(choice==0?2:0);return;}if(choice==0){if(template&&mode!=2)switchLectureView(key,2);}else if(choice==1)edit(key);else if(choice==2)switchLectureView(key,0);});
  }
 }
 void addPageBoundaryButtons(LinearLayout parent,Runnable top,Runnable bottom){
  LinearLayout footer=parent.findViewWithTag("lecture_bottom_modes");
  if(footer==null){footer=new LinearLayout(this);footer.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);footer.setPadding(dp(4),0,dp(4),0);parent.addView(footer,new LinearLayout.LayoutParams(-1,-2));}
  for(int i=0;i<2;i++){final boolean first=i==0;TextView arrow=text(first?"⤒":"⤓",16);arrow.setGravity(Gravity.CENTER);arrow.setIncludeFontPadding(false);arrow.setTextColor(0xff216e4e);arrow.setBackground(homeGlossy(0,12));arrow.setContentDescription(first?"Ke awal kandungan":"Ke akhir kandungan");arrow.setFocusable(true);LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(dp(30),dp(30));ap.setMargins(dp(2),dp(2),dp(2),dp(2));footer.addView(arrow,ap);arrow.setOnClickListener(v->{if(first)top.run();else bottom.run();});applyTouchFeedback(arrow);}
 }
 void showPagedReader(String key){
  enableLectureZoom(key);startLectureTimer(key);
  final String rawPagedText=selectedReadingText(key);
  final android.text.SpannableStringBuilder source=readerLabelText(rawPagedText);
  if(isLectureTemplate(rawPagedText)){
   java.util.regex.Matcher headings=lectureHeadingPattern().matcher(source.toString());
   while(headings.find()){
    int start=headings.start(),end=headings.end();
    if(source.getSpans(start,end,PagedLectureHeadingSpan.class).length>0)continue;
    source.setSpan(new PagedLectureHeadingSpan(headings.group(1).trim()),start,end,33);
    source.setSpan(new HeadingDividerSpan(),start,end,33);
    source.setSpan(new android.text.style.AlignmentSpan.Standard(android.text.Layout.Alignment.ALIGN_CENTER),start,end,33);
   }
  }
  final int availableWidthDp=Math.round(readerBuiltWidthPx/getResources().getDisplayMetrics().density);
  final boolean spread=availableWidthDp>=500&&prefs.getBoolean("reader_two_columns",true);
  final int fontLevel=Math.max(0,Math.min(3,prefs.getInt("reader_font_level",1)));
  final int fontSize=new int[]{14,16,18,22}[fontLevel];
  final int paper=lecturePaper();
  final Runnable[] pageIndex={()->Toast.makeText(this,"Indeks sedang disediakan",Toast.LENGTH_SHORT).show()};
  final String heading=prefs.getString("title_"+key,"");
  TextView headingView=text(heading,17);headingView.setGravity(Gravity.CENTER);headingView.setTypeface(null,android.graphics.Typeface.BOLD);headingView.setMaxLines(2);
  headingView.setEllipsize(android.text.TextUtils.TruncateAt.END);
  headingView.setPadding(dp(16),dp(8),dp(16),dp(8));
  headingView.setTextColor(0xff4d6068);headingView.setBackground(rounded(0xfffffefd,0xffb8c2ca,12));headingView.setElevation(dp(1));
  LinearLayout.LayoutParams titleParams=new LinearLayout.LayoutParams(-1,-2);
  titleParams.setMargins(dp(10),dp(6),dp(10),dp(4));root.addView(headingView,titleParams);
  LinearLayout pageRow=new LinearLayout(this);pageRow.setOrientation(LinearLayout.HORIZONTAL);
  pageRow.setPadding(dp(8),dp(1),dp(8),dp(1));
  FrameLayout readingFrame=new FrameLayout(this);
  root.addView(readingFrame,new LinearLayout.LayoutParams(-1,0,1));
  readingFrame.addView(pageRow,new FrameLayout.LayoutParams(-1,-1));
  if(!prefs.getBoolean("reader_clean_mode",false))addLectureModeBar(root,key,2,false);
  // The divider belongs to the fixed reading frame, never to the changing page views.
  if(spread){
   FrameLayout fixedDivider=new FrameLayout(this);
   fixedDivider.setClickable(false);
   android.graphics.drawable.GradientDrawable line=new android.graphics.drawable.GradientDrawable(
    android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
    new int[]{0xffdce7e0,0xffa4bfb0,0xffcbdcd2,0xffa4bfb0,0xffdce7e0});
   line.setCornerRadius(dp(1));
   View centralLine=new View(this);centralLine.setBackground(line);
   fixedDivider.addView(centralLine,new FrameLayout.LayoutParams(dp(1),-1,Gravity.CENTER));
   android.widget.ImageView motif=new android.widget.ImageView(this);
   motif.setImageResource(com.dinkolami.dinnote.R.drawable.reader_center_ornament);
   motif.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
   fixedDivider.addView(motif,new FrameLayout.LayoutParams(dp(28),dp(64),Gravity.CENTER));
   FrameLayout.LayoutParams dividerParams=new FrameLayout.LayoutParams(dp(24),-1,Gravity.CENTER_HORIZONTAL|Gravity.TOP);
   readingFrame.addView(fixedDivider,dividerParams);
  }
  // Minimal reader controls: bookmark and progress only; swipe changes pages.
  LinearLayout navigation=new LinearLayout(this);navigation.setGravity(Gravity.CENTER_VERTICAL);
  navigation.setPadding(dp(8),dp(1),dp(8),dp(1));
  Button bookmark=new Button(this);bookmark.setText("♧");bookmark.setContentDescription("Simpan penanda halaman; tekan lama untuk pergi ke penanda");
  TextView indicator=text("",11);indicator.setGravity(Gravity.CENTER);indicator.setPadding(dp(2),0,dp(2),0);
  indicator.setContentDescription("Kemajuan bacaan; tekan untuk pergi ke halaman");
  for(Button control:new Button[]{bookmark}){
   control.setAllCaps(false);control.setTextSize(16);
   control.setMinWidth(0);control.setMinimumWidth(0);control.setMinHeight(0);control.setMinimumHeight(0);
   control.setPadding(0,0,0,0);
   control.setTextColor(0xff566a70);
   control.setBackground(rounded(0xffeff8f0,0xffb8d9c2,9));
  }
  LinearLayout.LayoutParams controlParams;
  // Bookmark remains in the upper reader toolbar; omit duplicate lower control.
  // Progress label sits on the lower reading-frame border, not in the toolbar.
  indicator.setTextColor(0xff566a70);
  indicator.setBackground(rounded(0xfffffefd,0xffb8c2ca,10));
  indicator.setPadding(dp(9),0,dp(9),0);
  FrameLayout.LayoutParams progressParams=new FrameLayout.LayoutParams(-2,dp(22),Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
  progressParams.bottomMargin=dp(1);
  readingFrame.addView(indicator,progressParams);
  indicator.bringToFront();
  final boolean lecturePages=prefs.getBoolean("reader_clean_mode",false);
  Button pageBack=new Button(this);
  pageBack.setText("‹");pageBack.setTextSize(48);pageBack.setAllCaps(false);
  pageBack.setPadding(0,0,0,0);pageBack.setMinWidth(0);pageBack.setMinHeight(0);
  pageBack.setBackground(rounded(0xfff3f7f3,0xffbed2c5,50));
  pageBack.setAlpha(0.95f);pageBack.setElevation(dp(5));
  pageBack.setContentDescription("Kembali ke paparan bacaan biasa");
  pageBack.setOnClickListener(v->{
   if(lecturePages){prefs.edit().putBoolean("reader_clean_mode",false).apply();read(key);}
   else returnFromReader();
  });
  Button pageSettings=lectureSettingsButton();
  pageSettings.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Kawalan kuliah").setItems(new String[]{"Bacaan scroll dan syarahan","Saiz tulisan","Warna kertas","Indeks kuliah"},(d,w)->{
   if(w==3){pageIndex[0].run();return;}
   if(w==2){chooseLecturePaper(key);return;}
   if(w==0){prefs.edit().putBoolean("reader_swipe_mode",false).putBoolean("reader_clean_mode",true).apply();read(key);}
   else new AlertDialog.Builder(this).setTitle("Saiz tulisan").setItems(new String[]{"14 sp","16 sp","18 sp","22 sp"},(dialog,size)->{prefs.edit().putInt("reader_font_level",size).apply();read(key);}).show();
  }).show());
  final TextView pageClock=lectureClock();
  final Runnable hidePageBack=()->{readingFrame.removeView(pageBack);readingFrame.removeView(pageSettings);readingFrame.removeView(pageClock);};
  readerDetector=new android.view.GestureDetector(this,new android.view.GestureDetector.SimpleOnGestureListener(){
   @Override public boolean onDown(android.view.MotionEvent e){return true;}
   @Override public boolean onDoubleTap(android.view.MotionEvent e){
    readingFrame.removeCallbacks(hidePageBack);
    if(pageBack.getParent()==null)readingFrame.addView(pageBack,new FrameLayout.LayoutParams(dp(76),dp(76),Gravity.CENTER));
    pageBack.bringToFront();
    if(pageSettings.getParent()==null)readingFrame.addView(pageSettings,lectureSettingsParams());
    revealLectureClock(readingFrame,pageClock);
    readingFrame.postDelayed(hidePageBack,3000);
    return true;
   }
  });

  LinearLayout.LayoutParams navigationParams=new LinearLayout.LayoutParams(-1,-2);
  navigationParams.bottomMargin=dp(5); // Small gap above Android system navigation.
  root.addView(navigation,navigationParams);
  Button jump=new Button(this); // Dialog action retained without a second navigation row.
  // Paginate after the view has been measured. Avoid repeated layout passes and
  // view-tree changes while Android is measuring the page content.
  // Display saved content immediately, even before pagination is calculated.
  TextView loading=text("",Math.max(12,fontSize));loading.setText(source);loading.setTextColor(0xff303c43);loading.setPadding(dp(12),dp(12),dp(12),dp(12));pageRow.addView(loading,new LinearLayout.LayoutParams(-1,-1));
  pageRow.post(()->{
   if(isFinishing()||isDestroyed()||pageRow.getParent()==null||root==null||!key.equals(selected)||!pageRow.isAttachedToWindow())return;
   try{
    // Measure actual rendered lines, not an estimated character count.
    // Keep a small bottom reserve so the final line is never clipped.
    int width=Math.max(dp(80),(pageRow.getWidth()-dp(16)-(spread?dp(8):0))/(spread?2:1));
    int textWidth=Math.max(dp(40),width-dp(32)); // Measure narrower than the actual page to avoid unexpected wraps.
    int usableHeight=Math.max(dp(40),pageRow.getHeight()-dp(20)-dp(96)); // Reserve an extra full text line and font-descent safety margin.
    // Use identical line spacing in the measuring layout and visible pages.
    final boolean arabic=java.util.regex.Pattern.compile("[\\u0600-\\u06FF]").matcher(source).find();
    final int extraLine=readerLineExtra();
    final float lineMultiplier=readerLineMultiplier();
    TextView probe=text("",fontSize);
    
    probe.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE);
    probe.setHyphenationFrequency(android.text.Layout.HYPHENATION_FREQUENCY_NONE);
    probe.setLineSpacing(extraLine,lineMultiplier);
    probe.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
    android.text.TextPaint paint=probe.getPaint();
    ArrayList<CharSequence> parts=new ArrayList<>();
    ArrayList<Integer> starts=new ArrayList<>();

    int cursor=0;
    while(cursor<source.length()){
     // Limit the candidate for speed; a full page cannot contain this many
     // characters at the configured text size.
     int candidateEnd=Math.min(source.length(),cursor+6000);
     CharSequence candidate=source.subSequence(cursor,candidateEnd);
     android.text.StaticLayout layout=android.text.StaticLayout.Builder
      .obtain(candidate,0,candidate.length(),paint,textWidth)
      .setAlignment(android.text.Layout.Alignment.ALIGN_NORMAL)
      .setTextDirection(android.text.TextDirectionHeuristics.FIRSTSTRONG_LTR)
      .setLineSpacing(extraLine,lineMultiplier)
      .setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE)
      .setHyphenationFrequency(android.text.Layout.HYPHENATION_FREQUENCY_NONE)
      .setIncludePad(true).build();
     int lastLine=0;
     for(int line=0;line<layout.getLineCount();line++){
      if(layout.getLineBottom(line)>usableHeight)break;
      lastLine=line+1;
     }
     int chars=lastLine>0?layout.getLineEnd(lastLine-1):Math.min(candidate.length(),1);

     int stop=Math.min(source.length(),cursor+Math.max(1,chars));
     // Do not append a partly visible line: the following page will render it in full.
     // Never split a surrogate pair, and preserve every character in order.
     if(stop<source.length()&&stop>cursor&&Character.isHighSurrogate(source.charAt(stop-1))&&Character.isLowSurrogate(source.charAt(stop)))stop--;
     if(stop<=cursor)stop=cursor+1;
     starts.add(cursor);parts.add(source.subSequence(cursor,stop));

     cursor=stop;

    }
    if(parts.isEmpty()){starts.add(0);parts.add("");}
    final int total=parts.size();
    final int[] position={Math.min(total-1,Math.max(0,prefs.getInt("reading_page_"+key,0)))};
    int savedOffset=prefs.getInt("reading_page_offset_"+key,-1);
    if(savedOffset>=0){for(int j=0;j<starts.size();j++){if(starts.get(j)>savedOffset)break;position[0]=j;}}
    if(spread)position[0]=position[0]/2*2;
    final Runnable[] render={null};
    render[0]=()->{
     pageRow.removeAllViews();
     for(int i=0;i<(spread?2:1);i++){
      int pageNumber=position[0]+i;
      TextView page=text("",fontSize);page.setText(pageNumber<total?parts.get(pageNumber):"");

      page.setTextColor(lectureDark()?0xffe5ece7:0xff303c43);page.setGravity(Gravity.TOP);
      page.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
      
      page.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE);
      page.setHyphenationFrequency(android.text.Layout.HYPHENATION_FREQUENCY_NONE);
      page.setIncludeFontPadding(true);
      page.setLineSpacing(extraLine,lineMultiplier);
      page.setPadding(dp(12),dp(10),dp(12),dp(10));
      page.setBackground(!lecturePages&&prefs.getBoolean("posting_background",true)?postingToneDrawable(5):readerPaperDrawable(paper,5));page.setElevation(0);
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);
      if(i>0)lp.leftMargin=dp(8);
      pageRow.addView(page,lp);
      page.setOnTouchListener(new View.OnTouchListener(){
       float x,y;
       public boolean onTouch(View v,android.view.MotionEvent event){
        if(event.getAction()==android.view.MotionEvent.ACTION_DOWN){x=event.getX();y=event.getY();return true;}
        if(event.getAction()==android.view.MotionEvent.ACTION_UP){
         float dx=event.getX()-x;
         if(Math.abs(dx)>dp(65)&&Math.abs(dx)>Math.abs(event.getY()-y)*1.5f){
          position[0]=Math.max(0,Math.min(total-1,position[0]+(dx<0?(spread?2:1):-(spread?2:1))));
          if(spread)position[0]=position[0]/2*2;
          render[0].run();
         }
         return true;
        }
        return true;
       }
      });
     }
     indicator.setText((position[0]+1)+(spread&&position[0]+1<total?"–"+(position[0]+2):"")+" / "+total+" · "+Math.min(100,Math.round((position[0]+(spread?2:1))*100f/total))+"%");
     prefs.edit().putInt("reading_page_"+key,position[0]).putInt("reading_page_offset_"+key,starts.get(position[0])).apply();
    };
    pageIndex[0]=()->{
     ArrayList<String> titles=new ArrayList<>();
     ArrayList<Integer> targets=new ArrayList<>();
     java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?m)^[ \\t]*(?:[0-9٠-٩۰-۹]+[.)،:–-]|[0-9]\\uFE0F?\\u20E3|[①-⑳]|(?:Bab|Fasal|باب|فصل)\\s+)[^\\r\\n]*").matcher(source);
     while(m.find()){
      int target=0;
      for(int j=0;j<starts.size();j++){if(starts.get(j)>m.start())break;target=j;}
      titles.add(m.group().trim());targets.add(target);
     }
     if(titles.isEmpty()){Toast.makeText(this,"Tiada tajuk bernombor",Toast.LENGTH_SHORT).show();return;}
     new AlertDialog.Builder(this).setTitle("Indeks kuliah").setItems(titles.toArray(new String[0]),(d,w)->{int target=targets.get(w);position[0]=spread?target/2*2:target;render[0].run();}).setNegativeButton("Tutup",null).show();
    };
    bookmark.setOnClickListener(v->{prefs.edit().putInt("bookmark_page_"+key,position[0]).apply();Toast.makeText(this,"Penanda disimpan",Toast.LENGTH_SHORT).show();});
    jump.setOnClickListener(v->{
     EditText field=new EditText(this);field.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);field.setHint("1 – "+total);
     new AlertDialog.Builder(this).setTitle("Pergi ke halaman").setView(field).setPositiveButton("Pergi",(d,w)->{
      try{int target=Integer.parseInt(field.getText().toString())-1;if(target>=0&&target<total){position[0]=spread?target/2*2:target;render[0].run();}}
      catch(NumberFormatException ignored){}
     }).setNeutralButton("Penanda",(d,w)->{position[0]=Math.max(0,Math.min(total-1,prefs.getInt("bookmark_page_"+key,0)));if(spread)position[0]=position[0]/2*2;render[0].run();}).setNegativeButton("Batal",null).show();
    });
    indicator.setOnClickListener(v->jump.performClick());
    bookmark.setOnLongClickListener(v->{position[0]=Math.max(0,Math.min(total-1,prefs.getInt("bookmark_page_"+key,0)));if(spread)position[0]=position[0]/2*2;render[0].run();return true;});
    render[0].run();
   }catch(Exception error){
    android.util.Log.e("DinNote","Paged reader error",error);
    prefs.edit().putBoolean("reader_safe_scroll_"+key,true).apply();
    if(key.equals(selected))read(key);
   }
  });
 }

 void searchInsideReader(String key){searchInsideReader(key,"");}
 void searchInsideReader(String key,String preset){
  EditText field=new EditText(this);field.setSingleLine(true);field.setHint("Cari perkataan Arab atau Rumi");field.setText(preset);
  new AlertDialog.Builder(this).setTitle("Cari dalam nota / kitab").setView(field)
   .setPositiveButton("Cari",(d,w)->{
    String term=field.getText().toString().trim();
    if(term.isEmpty())return;
    String source=prefs.getString(key,"");
    String needle=normalizeCompareText(term);if(needle.isEmpty())return;
    StringBuilder haystack=new StringBuilder();int[] offsets=new int[source.length()];int count=0;
    for(int j=0;j<source.length();j++){String c=normalizeCompareText(source.substring(j,j+1));if(c.isEmpty())continue;haystack.append(c.charAt(0));offsets[count++]=j;}
    java.util.ArrayList<int[]> matches=new java.util.ArrayList<>();
    int index=0;
    while((index=haystack.indexOf(needle,index))>=0){int end=offsets[index+needle.length()-1]+1;while(end<source.length()&&normalizeCompareText(source.substring(end,end+1)).isEmpty())end++;matches.add(new int[]{offsets[index],end});index+=needle.length();}
    if(matches.isEmpty()){Toast.makeText(this,"Tiada padanan",Toast.LENGTH_SHORT).show();return;}
    showReaderSearchResult(source,term,matches,0);
   }).setNegativeButton("Batal",null).show();
 }
 void showReaderSearchResult(String source,String term,java.util.ArrayList<int[]> matches,int selectedMatch){
  int index=matches.get(selectedMatch)[0],end=matches.get(selectedMatch)[1],from=Math.max(0,index-90),to=Math.min(source.length(),end+120);
  String excerpt=(from>0?"…":"")+source.substring(from,to)+(to<source.length()?"…":"");
  int prefix=from>0?1:0;
  android.text.SpannableString marked=new android.text.SpannableString(excerpt);
  int begin=index-from+prefix;
  marked.setSpan(new android.text.style.BackgroundColorSpan(0xffffe6a0),begin,Math.min(marked.length(),begin+end-index),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
  marked.setSpan(new android.text.style.UnderlineSpan(),begin,Math.min(marked.length(),begin+end-index),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
  new AlertDialog.Builder(this).setTitle("Padanan "+(selectedMatch+1)+" / "+matches.size())
   .setMessage(marked)
   .setNegativeButton("Sebelumnya",(d,w)->showReaderSearchResult(source,term,matches,(selectedMatch+matches.size()-1)%matches.size()))
   .setNeutralButton("Tutup",null)
   .setPositiveButton("Seterusnya",(d,w)->showReaderSearchResult(source,term,matches,(selectedMatch+1)%matches.size())).show();
 }
 void copyReaderWithReference(String key){
  String source=prefs.getString(key,"");
  String clean=NoteBoxes.removeMarkers(normalizeStructuralMarkers(source));
  clean=clean.replaceAll("(?m)^---(?:FLOWER|GEOMETRIC|CLASSIC)---[ \\t]*$","").trim();
  android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
  if(clipboard!=null){
   clipboard.setPrimaryClip(android.content.ClipData.newPlainText("DinNote",clean));
   Toast.makeText(this,"Semua kandungan disalin tanpa tajuk kotak",Toast.LENGTH_SHORT).show();
  }
 }
 android.text.SpannableStringBuilder formattedReadingText(String source){
  android.text.SpannableStringBuilder out=new android.text.SpannableStringBuilder(source==null?"":source);
  String[] patterns={"\\*\\*(.+?)\\*\\*","(?<!\\*)\\*(?!\\*)([^*]+?)\\*(?!\\*)","<u>(.*?)</u>","<b>(.*?)</b>","<i>(.*?)</i>"};
  for(int k=0;k<patterns.length;k++){
   java.util.regex.Matcher m=java.util.regex.Pattern.compile(patterns[k],java.util.regex.Pattern.DOTALL).matcher(out.toString());
   java.util.ArrayList<int[]> ranges=new java.util.ArrayList<>();
   while(m.find())ranges.add(new int[]{m.start(),m.start(1),m.end(1),m.end()});
   for(int i=ranges.size()-1;i>=0;i--){
    int[] p=ranges.get(i);out.delete(p[2],p[3]);out.delete(p[0],p[1]);int end=p[0]+p[2]-p[1];
    if(end>p[0])out.setSpan(k==2?new android.text.style.UnderlineSpan():new android.text.style.StyleSpan(k==0||k==3?1:2),p[0],end,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
   }
  }
  java.util.regex.Matcher colors=java.util.regex.Pattern.compile("<color=#([0-9a-fA-F]{6})>(.*?)</color>",java.util.regex.Pattern.DOTALL).matcher(out.toString());
  java.util.ArrayList<int[]> cr=new java.util.ArrayList<>();
  while(colors.find())cr.add(new int[]{colors.start(),colors.start(2),colors.end(2),colors.end(),(int)(0xff000000L|Long.parseLong(colors.group(1),16))});
  for(int j=cr.size()-1;j>=0;j--){int[] p=cr.get(j);out.delete(p[2],p[3]);out.delete(p[0],p[1]);if(p[2]>p[1])out.setSpan(new UserFontColorSpan(p[4]),p[0],p[0]+p[2]-p[1],33);}
  java.util.regex.Matcher sizes=java.util.regex.Pattern.compile("<fsize=(14|16|18|22)>(.*?)</fsize>",java.util.regex.Pattern.DOTALL).matcher(out.toString());
  java.util.ArrayList<int[]> sr=new java.util.ArrayList<>();
  while(sizes.find())sr.add(new int[]{sizes.start(),sizes.start(2),sizes.end(2),sizes.end(),Integer.parseInt(sizes.group(1))});
  for(int j=sr.size()-1;j>=0;j--){int[] v=sr.get(j);out.delete(v[2],v[3]);out.delete(v[0],v[1]);if(v[2]>v[1])out.setSpan(new UserFontSizeSpan(v[4]),v[0],v[0]+v[2]-v[1],33);}
  java.util.regex.Matcher align=java.util.regex.Pattern.compile("(?m)^<align=([012])>").matcher(out.toString());
  java.util.ArrayList<int[]> alignments=new java.util.ArrayList<>();
  while(align.find())alignments.add(new int[]{align.start(),align.end(),Integer.parseInt(align.group(1))});
  for(int j=alignments.size()-1;j>=0;j--){
   int[] v=alignments.get(j);out.delete(v[0],v[1]);int end=v[0];while(end<out.length()&&out.charAt(end)!='\n')end++;
   if(end>v[0])out.setSpan(new UserParagraphAlignment(v[2],out,v[0],end),v[0],end<out.length()?end+1:end,android.text.Spanned.SPAN_PARAGRAPH);
  }
  return out;
 }
 class UserFontColorSpan extends android.text.style.ForegroundColorSpan {UserFontColorSpan(int color){super(color);}}
 class SectionIndentSpan extends android.text.style.LeadingMarginSpan.Standard {
  SectionIndentSpan(){super(dp(24),0);}
 }
 class SectionGapSpan implements android.text.style.LineHeightSpan {
  @Override public void chooseHeight(CharSequence text,int start,int end,int spanstartv,int v,android.graphics.Paint.FontMetricsInt fm){
   if(start>=end)return;
   for(int i=start;i<end&&i<text.length();i++)if(!Character.isWhitespace(text.charAt(i)))return;
   if(text instanceof android.text.Spanned){android.text.Spanned sp=(android.text.Spanned)text;if(start<sp.getSpanStart(this)||end>sp.getSpanEnd(this))return;}
   fm.ascent=-dp(3);fm.descent=dp(3);
   fm.top=fm.ascent;fm.bottom=fm.descent;
  }
 }
 void applySectionIndent(android.text.Spannable value){
  for(SectionIndentSpan span:value.getSpans(0,value.length(),SectionIndentSpan.class))value.removeSpan(span);
  for(SectionGapSpan span:value.getSpans(0,value.length(),SectionGapSpan.class))value.removeSpan(span);
  String raw=value.toString();boolean active=false,paragraphStart=false;int box=0;
  for(int start=0;start<raw.length();){
   int end=raw.indexOf('\n',start);if(end<0)end=raw.length();
   String line=raw.substring(start,end),trim=line.trim();
   if(trim.matches("---(?:BERKOTAK|MATAN|SYARAHAN|DALIL|TERJEMAHAN|KHULASAH|DOA|IKTIBAR|SYAFII|HANAFI|MALIKI|HANBALI|MUQARAN)---")){active=true;paragraphStart=true;}
   else if(trim.equals("---TAMAT---")){active=false;paragraphStart=false;}
   else if(trim.equals(NoteBoxes.END))box=Math.max(0,box-1);
   else if(trim.startsWith(NoteBoxes.PREFIX)&&NoteBoxes.LINE.matcher(trim).matches())box++;
   else if(trim.isEmpty()){paragraphStart=true;}
   else if(active&&paragraphStart&&box==0&&!arabicReadingParagraph(line)&&!trim.isEmpty()&&!Character.isWhitespace(line.charAt(0))&&!Character.isSpaceChar(line.charAt(0))&&!trim.startsWith("---")&&!trim.matches("^(?:\\p{Nd}+[.)]|[-•●◦▪☐☑✓*#]|@#).*")){
    value.setSpan(new SectionIndentSpan(),start,end<raw.length()?end+1:end,android.text.Spanned.SPAN_PARAGRAPH);
   }
   if(!trim.isEmpty()&&!trim.startsWith("---"))paragraphStart=false;
   start=end+1;
  }
 }
 boolean arabicReadingParagraph(String line){
  boolean arabic=false;
  for(int i=0;i<line.length();){int cp=line.codePointAt(i);i+=Character.charCount(cp);if(Character.isLetter(cp)){Character.UnicodeScript script=Character.UnicodeScript.of(cp);if(script==Character.UnicodeScript.LATIN)return false;if(script==Character.UnicodeScript.ARABIC)arabic=true;}}
  return arabic;
 }
 class ArabicReadingGapSpan implements android.text.style.LineHeightSpan {
  final boolean before,after;
  ArabicReadingGapSpan(boolean before,boolean after){this.before=before;this.after=after;}
  @Override public void chooseHeight(CharSequence text,int start,int end,int spanstartv,int v,android.graphics.Paint.FontMetricsInt fm){
   if(!(text instanceof android.text.Spanned))return;
   android.text.Spanned sp=(android.text.Spanned)text;int a=sp.getSpanStart(this),b=sp.getSpanEnd(this);
   if(a<0||b<=a||start>=end)return;
   if(before&&start<=a&&end>a){fm.ascent-=dp(4);fm.top=Math.min(fm.top,fm.ascent);}
   if(after&&start<b&&end>=b){fm.descent+=dp(3);fm.bottom=Math.max(fm.bottom,fm.descent);}
  }
 }
 void applyArabicReadingGaps(android.text.Spannable value){
  String raw=value.toString();String[] lines=raw.split("\\n",-1);int offset=0;
  for(int i=0;i<lines.length;i++){String line=lines[i];int end=offset+line.length();
   if(arabicReadingParagraph(line)){
    boolean before=i>0&&!lines[i-1].trim().isEmpty()&&!arabicReadingParagraph(lines[i-1]);
    boolean after=i+1<lines.length&&!lines[i+1].trim().isEmpty()&&!arabicReadingParagraph(lines[i+1]);
    if(before||after)value.setSpan(new ArabicReadingGapSpan(before,after),offset,end,33);
   }
   offset=end+1;
  }
 }
 class CompactLatinReadingSpan implements android.text.style.LineHeightSpan {
  final boolean keepLastLineDescent;
  CompactLatinReadingSpan(boolean keepLastLineDescent){this.keepLastLineDescent=keepLastLineDescent;}
  @Override public void chooseHeight(CharSequence text,int start,int end,int spanstartv,int v,android.graphics.Paint.FontMetricsInt fm){
   // Box fragments end at the final line's descent when font padding is disabled.
   if(keepLastLineDescent&&end>=text.length())return;
   boolean latin=false;
   for(int i=start;i<end&&i<text.length();i++){
    char c=text.charAt(i);
    if(c>=0x0600&&c<=0x08ff)return;
    if((c>='A'&&c<='Z')||(c>='a'&&c<='z'))latin=true;
   }
   if(!latin)return;
   int reduction=Math.round((fm.descent-fm.ascent)*0.10f);
   fm.descent=Math.max(1,fm.descent-reduction);
  }
 }

 class QuranFlowerSpan extends android.text.style.ReplacementSpan {
  @Override public int getSize(android.graphics.Paint p,CharSequence t,int a,int b,android.graphics.Paint.FontMetricsInt fm){return Math.max(1,Math.round(p.getTextSize()*0.85f));}
  @Override public void draw(android.graphics.Canvas c,CharSequence t,int a,int b,float x,int top,int y,int bottom,android.graphics.Paint p){
   android.graphics.Paint flower=new android.graphics.Paint(p);flower.setColor(0xffb39855);flower.setStyle(android.graphics.Paint.Style.STROKE);flower.setStrokeWidth(Math.max(0.8f,p.getTextSize()*0.045f));
   float size=p.getTextSize(),cx=x+size*0.425f,cy=y+(p.ascent()+p.descent())/2f;
   c.save();c.translate(cx,cy);
   for(int i=0;i<8;i++){c.save();c.rotate(i*45f);c.drawOval(-size*.075f,-size*.30f,size*.075f,-size*.065f,flower);c.restore();}
   c.drawCircle(0,0,size*.065f,flower);c.restore();
  }
 }
 void applyQuranOrnaments(android.text.Spannable value){
  // Explicit Quran delimiters only; ordinary parentheses are never guessed to be Quran.
  java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?:[﴿﴾][^﴿﴾\\n]+[﴿﴾]|[❴❵][^❴❵\\n]+[❴❵])").matcher(value);
  while(m.find()){
   if(!java.util.regex.Pattern.compile("\\p{IsArabic}").matcher(m.group()).find())continue;
   value.setSpan(new QuranFlowerSpan(),m.start(),m.start()+1,33);
   value.setSpan(new QuranFlowerSpan(),m.end()-1,m.end(),33);
  }
 }
 // Display-only paragraph direction: Malay prose containing Arabic stays LTR.
 android.text.SpannableStringBuilder mixedReaderDirection(android.text.SpannableStringBuilder value){
  java.util.ArrayList<Integer> starts=new java.util.ArrayList<>();
  for(int start=0;start<value.length();){
   int end=start;boolean arabic=false,latin=false;
   while(end<value.length()&&value.charAt(end)!='\n'){
    int cp=Character.codePointAt(value,end);
    if(Character.isLetter(cp)){Character.UnicodeScript script=Character.UnicodeScript.of(cp);if(script==Character.UnicodeScript.ARABIC)arabic=true;else if(script==Character.UnicodeScript.LATIN)latin=true;}
    end+=Character.charCount(cp);
   }
   if(arabic&&latin&&android.text.TextDirectionHeuristics.FIRSTSTRONG_LTR.isRtl(value,start,end-start))starts.add(start);
   start=end+1;
  }
  for(int i=starts.size()-1;i>=0;i--)value.insert(starts.get(i),"\u200E");
  return value;
 }
 android.text.SpannableStringBuilder readerLabelText(String source){
  return readerLabelText(source,false);
 }
 android.text.SpannableStringBuilder readerLabelText(String source,boolean keepLastLineDescent){
  android.text.SpannableStringBuilder out=formattedReadingText(source);
  // Text-only fallback (pagination/selection): display the title, not its control markers.
  java.util.regex.Matcher vocabularyMarkers=java.util.regex.Pattern.compile("(?im)^[ \\t]*---(SYARAHKALIMAH|HURAIAN|HURAIANTAMAT|TAMATSYARAHKALIMAH)---[ \\t]*(?:\\r?\\n|$)").matcher(out.toString());
  java.util.ArrayList<int[]> vocabularyRanges=new java.util.ArrayList<>();
  while(vocabularyMarkers.find())vocabularyRanges.add(new int[]{vocabularyMarkers.start(),vocabularyMarkers.end(),vocabularyMarkers.group(1).equalsIgnoreCase("SYARAHKALIMAH")?1:vocabularyMarkers.group(1).equalsIgnoreCase("HURAIAN")?2:0});
  for(int j=vocabularyRanges.size()-1;j>=0;j--){int[] range=vocabularyRanges.get(j);out.replace(range[0],range[1],range[2]==1?"##Syarah Kalimah\n":range[2]==2?"##Huraian\n":"");}
  java.util.regex.Matcher photoMarkers=java.util.regex.Pattern.compile("DINPHOTO:([A-Za-z0-9_-]+)").matcher(out.toString());
  while(photoMarkers.find())out.setSpan(new DinPhotoPreviewSpan(photoMarkers.group()),photoMarkers.start(),photoMarkers.end(),33);
  applyQuranOrnaments(out);
  applyReaderAmiri(out);
  java.util.regex.Matcher pages=java.util.regex.Pattern.compile("(?m)^---MSASAL:([0-9]{1,7})---[ \\t]*$").matcher(out.toString());
  while(pages.find()){
   out.setSpan(new OriginalPageSpan("❖ Muka Surat "+pages.group(1)+" ❖"),pages.start(),pages.end(),33);
   out.setSpan(new android.text.style.AlignmentSpan.Standard(android.text.Layout.Alignment.ALIGN_CENTER),pages.start(),pages.end(),33);
  }
  java.util.regex.Matcher marks=java.util.regex.Pattern.compile("(?m)^---(BERKOTAK|MATAN|SYARAHAN|DALIL|TERJEMAHAN|KHULASAH|DOA|IKTIBAR|SYAFII|HANAFI|MALIKI|HANBALI|MUQARAN|TAMAT)---[ \\t]*$").matcher(out.toString());
  while(marks.find()){
   String k=marks.group(1);
   String label=k.equals("MATAN")?"المتن · Matan":k.equals("SYARAHAN")?"الشرح · Syarahan":k.equals("DALIL")?"الدليل · Dalil":k.equals("TERJEMAHAN")?"الترجمة · Terjemahan":k.equals("SYAFII")?"الشَّافِعِيُّ · Syafi‘i":k.equals("HANAFI")?"الْحَنَفِيُّ · Hanafi":k.equals("MALIKI")?"الْمَالِكِيُّ · Maliki":k.equals("HANBALI")?"الْحَنْبَلِيُّ · Hanbali":k.equals("MUQARAN")?"الْفِقْهُ الْمُقَارَنُ · Fiqh Muqaran":k.equals("DOA")?"الدُّعَاءُ · Do'a":k.equals("KHULASAH")?"الخُلَاصَةُ · Khulasah":"الدُّرُوسُ وَالْعِبَرُ · Pengajaran & Iktibar";
   out.setSpan(new BoxMarkerSpan((k.equals("TAMAT")||k.equals("BERKOTAK"))?"":label,0xff176b47,false),marks.start(),marks.end(),33);
  }
  // Blank lines around ornament markers are presentation spacing, not content.
  // Collapse them only in the reading copy; the saved editor text stays intact.
  java.util.regex.Matcher ornamentGaps=java.util.regex.Pattern.compile("(?m)(?:^[ \\t]*\\n)*^[ \\t]*---(FLOWER|GEOMETRIC|CLASSIC)---[ \\t]*(?:\\n[ \\t]*(?=\\n))*").matcher(out.toString());
  java.util.ArrayList<int[]> ornamentTrim=new java.util.ArrayList<>();
  while(ornamentGaps.find()){
   int marker=out.toString().indexOf("---"+ornamentGaps.group(1)+"---",ornamentGaps.start());
   ornamentTrim.add(new int[]{ornamentGaps.start(),marker,marker+ornamentGaps.group(1).length()+6,ornamentGaps.end()});
  }
  for(int j=ornamentTrim.size()-1;j>=0;j--){int[] v=ornamentTrim.get(j);out.delete(v[2],v[3]);out.delete(v[0],v[1]);}
  // Use a visible ornament in text-only readers; do not depend on a replacement span
  // surviving pagination, line-height adjustments or selection.
  java.util.regex.Matcher dividers=java.util.regex.Pattern.compile("(?m)^[ \\t]*---(FLOWER|GEOMETRIC|CLASSIC)---[ \\t]*$").matcher(out.toString());
  java.util.ArrayList<int[]> dividerRanges=new java.util.ArrayList<>();
  while(dividers.find())dividerRanges.add(new int[]{dividers.start(),dividers.end(),dividers.group(1).equals("FLOWER")?0:dividers.group(1).equals("GEOMETRIC")?1:2});
  for(int i=dividerRanges.size()-1;i>=0;i--){
   int[] range=dividerRanges.get(i);
   String ornament="──────  "+new String[]{"✿","❖","❧"}[range[2]]+"  ──────";
   out.replace(range[0],range[1],ornament);
   int finish=range[0]+ornament.length();
   out.setSpan(new android.text.style.ForegroundColorSpan(0xff176b47),range[0],finish,33);
   out.setSpan(new ReaderOrnamentSpan(new String[]{"FLOWER","GEOMETRIC","CLASSIC"}[range[2]]),range[0],finish,33);
   out.setSpan(new android.text.style.AlignmentSpan.Standard(android.text.Layout.Alignment.ALIGN_CENTER),range[0],finish,33);
  }
  // Closing markers are structural only; remove their entire line from the display copy.
  java.util.regex.Matcher closingLines=java.util.regex.Pattern.compile("(?m)^---TAMAT---[ \\t]*(?:\\n|$)").matcher(out.toString());
  java.util.ArrayList<int[]> closingRanges=new java.util.ArrayList<>();
  while(closingLines.find())closingRanges.add(new int[]{closingLines.start(),closingLines.end()});
  applySectionIndent(out);
  java.util.regex.Matcher frames=java.util.regex.Pattern.compile("(?m)^---(BERKOTAK|MATAN|SYARAHAN|DALIL|TERJEMAHAN|KHULASAH|DOA|IKTIBAR|SYAFII|HANAFI|MALIKI|HANBALI|MUQARAN|TAMAT)---[ \\t]*$").matcher(out.toString());
  int sectionStart=-1;
  while(frames.find()){
   if(sectionStart>=0&&frames.group(1).equals("TAMAT")&&frames.start()>sectionStart)applyReadingSectionFrame(out,sectionStart,frames.start());
   sectionStart=frames.group(1).equals("TAMAT")?-1:frames.start();
  }
  // Unclosed sections must never frame the remainder of a note.
  for(int i=closingRanges.size()-1;i>=0;i--){int[] range=closingRanges.get(i);out.delete(range[0],range[1]);}
  applyBoxSpans(out);
  applyReaderBoxExitGaps(out);
  // Display-only capsules for standalone hash headings, including copied plain text.
  java.util.regex.Matcher hashHeadings=java.util.regex.Pattern.compile("(?m)^[ \\t]*(?:##(?!#)|\\u2063#?)([ \\t]*[^#\\r\\n]+)$").matcher(out.toString());
  while(hashHeadings.find()){
   int a=hashHeadings.start(),b=hashHeadings.end(),first=hashHeadings.start(1);
   while(first<b&&Character.isWhitespace(out.charAt(first)))first++;
   int last=b;while(last>first&&Character.isWhitespace(out.charAt(last-1)))last--;
   if(first>=last)continue;
   // A capsule must occupy one uniform metric run, including the hash marker.
   // Otherwise Android may draw the same ReplacementSpan once per bold/plain run.
   for(android.text.style.MetricAffectingSpan style:out.getSpans(a,b,android.text.style.MetricAffectingSpan.class)){
    int sa=out.getSpanStart(style),sb=out.getSpanEnd(style),flags=out.getSpanFlags(style);
    if(sa>=b||sb<=a)continue;
    out.removeSpan(style);
    // Preserve formatting outside the capsule; its own paint handles the entire title.
    if(sa<a)out.setSpan(android.text.style.CharacterStyle.wrap(style),sa,a,flags);
    if(sb>b)out.setSpan(android.text.style.CharacterStyle.wrap(style),b,sb,flags);
   }
   out.setSpan(new PagedLectureHeadingSpan(out.subSequence(first,last).toString()),a,b,33);
   out.setSpan(new HeadingDividerSpan(),a,b,33);
   out.setSpan(new android.text.style.AlignmentSpan.Standard(android.text.Layout.Alignment.ALIGN_CENTER),a,b,33);
  }
  if(out.length()>0&&readerSpacingMode()==0)out.setSpan(new CompactLatinReadingSpan(keepLastLineDescent),0,out.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
  applyArabicReadingGaps(out);
  return out;
 }
 int richMask(android.text.Spanned value,int a,int b){
  int mask=0;
  for(android.text.style.StyleSpan span:value.getSpans(a,b,android.text.style.StyleSpan.class))if(value.getSpanStart(span)<=a&&value.getSpanEnd(span)>=b)mask|=span.getStyle()&3;
  for(android.text.style.UnderlineSpan span:value.getSpans(a,b,android.text.style.UnderlineSpan.class))if(value.getSpanStart(span)<=a&&value.getSpanEnd(span)>=b)mask|=4;
  return mask;
 }
 String encodedEditorText(){
  if(editor==null)return "";
  return encodeLectureEditable(editor.getText());
 }
 String encodeLectureEditable(android.text.Editable e){StringBuilder out=new StringBuilder();int i=0;
  // Compute formatting once per span boundary rather than querying spans for every character.
  int[] changes=new int[e.length()+1];
  int[] bold=new int[e.length()+1],italic=new int[e.length()+1],underline=new int[e.length()+1];
  for(android.text.style.StyleSpan span:e.getSpans(0,e.length(),android.text.style.StyleSpan.class)){
   int a=e.getSpanStart(span),b=e.getSpanEnd(span);if(a<0||b<=a)continue;
   if((span.getStyle()&1)!=0){bold[a]++;bold[b]--;}
   if((span.getStyle()&2)!=0){italic[a]++;italic[b]--;}
  }
  for(android.text.style.UnderlineSpan span:e.getSpans(0,e.length(),android.text.style.UnderlineSpan.class)){
   int a=e.getSpanStart(span),b=e.getSpanEnd(span);if(a<0||b<=a)continue;underline[a]++;underline[b]--;
  }
  int[] sizes=new int[e.length()];
  for(UserFontSizeSpan span:e.getSpans(0,e.length(),UserFontSizeSpan.class)){int a=e.getSpanStart(span),b=e.getSpanEnd(span);if(a>=0&&b>a)java.util.Arrays.fill(sizes,a,b,span.getSize());}
  int[] colors=new int[e.length()];
  for(UserFontColorSpan span:e.getSpans(0,e.length(),UserFontColorSpan.class)){int a=e.getSpanStart(span),b=e.getSpanEnd(span);if(a>=0&&b>a)java.util.Arrays.fill(colors,a,b,span.getForegroundColor());}
  int bc=0,ic=0,uc=0;
  for(int j=0;j<e.length();j++){bc+=bold[j];ic+=italic[j];uc+=underline[j];changes[j]=(bc>0?1:0)|(ic>0?2:0)|(uc>0?4:0);}
  int[] alignment=new int[e.length()];
  for(UserParagraphAlignment span:e.getSpans(0,e.length(),UserParagraphAlignment.class)){
   int start=e.getSpanStart(span);if(start>=0&&start<e.length())alignment[start]=span.mode+1;
  }
  while(i<e.length()){
   if(alignment[i]>0)out.append("<align=").append(alignment[i]-1).append(">");
   if(e.charAt(i)=='\n'||e.charAt(i)=='\u2063'){out.append(e.charAt(i));i++;continue;}
   int mask=changes[i],end=i+1;
   while(end<e.length()&&e.charAt(end)!='\n'&&e.charAt(end)!='\u2063'&&changes[end]==mask&&colors[end]==colors[i]&&sizes[end]==sizes[i])end++;
   if(sizes[i]>0)out.append("<fsize=").append(sizes[i]).append(">");
   if(colors[i]!=0)out.append(String.format(java.util.Locale.ROOT,"<color=#%06X>",colors[i]&0xffffff));
   if((mask&4)!=0)out.append("<u>");if((mask&1)!=0)out.append("<b>");if((mask&2)!=0)out.append("<i>");
   out.append(e,i,end);
   if((mask&2)!=0)out.append("</i>");if((mask&1)!=0)out.append("</b>");if((mask&4)!=0)out.append("</u>");if(colors[i]!=0)out.append("</color>");if(sizes[i]>0)out.append("</fsize>");i=end;
  }return normalizeStructuralMarkers(out.toString());
 }
 class UserParagraphAlignment extends android.text.style.AlignmentSpan.Standard {
  final int mode;
  UserParagraphAlignment(int mode,CharSequence text,int start,int end){
   super(mode==1?android.text.Layout.Alignment.ALIGN_CENTER:
    (android.text.TextDirectionHeuristics.FIRSTSTRONG_LTR.isRtl(text,start,end-start)==(mode==2)?android.text.Layout.Alignment.ALIGN_NORMAL:android.text.Layout.Alignment.ALIGN_OPPOSITE));
   this.mode=mode;
  }
 }
 void applyParagraphAlignment(int mode){
  if(editor==null)return;
  android.text.Editable e=editor.getText();
  int a=Math.min(editor.getSelectionStart(),editor.getSelectionEnd()),b=Math.max(editor.getSelectionStart(),editor.getSelectionEnd());
  if(a<0)return;
  int start=a;while(start>0&&e.charAt(start-1)!='\n')start--;
  int limit=b>a?b-1:b;
  for(int x=start;x<e.length()&&x<=limit;){
   int y=x;while(y<e.length()&&e.charAt(y)!='\n')y++;
   int end=y<e.length()?y+1:y;
   if(y>x&&!e.subSequence(x,y).toString().startsWith("---")){
    for(UserParagraphAlignment span:e.getSpans(x,end,UserParagraphAlignment.class))if(e.getSpanStart(span)<end&&e.getSpanEnd(span)>x)e.removeSpan(span);
    e.setSpan(new UserParagraphAlignment(mode,e,x,y),x,end,android.text.Spanned.SPAN_PARAGRAPH);
   }
   x=end;
  }
  editor.requestLayout();editor.invalidate();save();
 }
 class UserFontSizeSpan extends android.text.style.AbsoluteSizeSpan {
  UserFontSizeSpan(int size){super(size,true);}
  @Override public void updateDrawState(TextPaint p){p.setTextSize(android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,getSize(),getResources().getDisplayMetrics()));}
  @Override public void updateMeasureState(TextPaint p){updateDrawState(p);}
 }
 void showSelectedFontSize(){
  if(editor==null)return;
  final EditText target=editor;
  final int a=Math.min(target.getSelectionStart(),target.getSelectionEnd()),b=Math.max(target.getSelectionStart(),target.getSelectionEnd());
  if(a<0||a==b){Toast.makeText(this,"Pilih teks dahulu",Toast.LENGTH_SHORT).show();return;}
  new AlertDialog.Builder(this).setTitle("Saiz tulisan terpilih").setItems(new String[]{"14 sp","16 sp","18 sp","20 sp","22 sp","Saiz asal"},(d,i)->{
   if(editor!=target||b>target.length())return;
   android.text.Editable e=target.getText();
   for(UserFontSizeSpan span:e.getSpans(a,b,UserFontSizeSpan.class)){
    int x=e.getSpanStart(span),y=e.getSpanEnd(span),size=span.getSize();
    if(x>=b||y<=a)continue;e.removeSpan(span);
    if(x<a)e.setSpan(new UserFontSizeSpan(size),x,a,33);
    if(y>b)e.setSpan(new UserFontSizeSpan(size),b,y,33);
   }
   if(i<5)e.setSpan(new UserFontSizeSpan(new int[]{14,16,18,20,22}[i]),a,b,33);
   target.setSelection(a,b);target.requestLayout();target.invalidate();save();
  }).show();
 }
 void applyLiveStyle(int kind){
  if(editor==null)return;int a=Math.min(editor.getSelectionStart(),editor.getSelectionEnd()),b=Math.max(editor.getSelectionStart(),editor.getSelectionEnd());
  if(a<0)return;android.text.Editable e=editor.getText();
  boolean remove=(richMask(e,a,b)&kind)!=0;
  if(a==b){
   if(remove){
    for(android.text.style.CharacterStyle span:e.getSpans(a,a,android.text.style.CharacterStyle.class)){
     boolean match=kind==4?span instanceof android.text.style.UnderlineSpan:span instanceof android.text.style.StyleSpan&&((android.text.style.StyleSpan)span).getStyle()==kind;
     if(!match)continue;
     int x=e.getSpanStart(span),y=e.getSpanEnd(span);e.removeSpan(span);
     if(x<a)e.setSpan(copyLiveStyle(span),x,a,33);
     if(y>a)e.setSpan(copyLiveStyle(span),a,y,33);
    }
    save();return;
   }
   if(kind==4)e.setSpan(new android.text.style.UnderlineSpan(),a,b,android.text.Spanned.SPAN_INCLUSIVE_INCLUSIVE);
   else e.setSpan(new android.text.style.StyleSpan(kind),a,b,android.text.Spanned.SPAN_INCLUSIVE_INCLUSIVE);
  }else{
   if(remove){
    for(android.text.style.CharacterStyle span:e.getSpans(a,b,android.text.style.CharacterStyle.class)){
     boolean match=kind==4?span instanceof android.text.style.UnderlineSpan:span instanceof android.text.style.StyleSpan&&((android.text.style.StyleSpan)span).getStyle()==kind;
     if(!match)continue;int x=e.getSpanStart(span),y=e.getSpanEnd(span);e.removeSpan(span);
     if(x<a)e.setSpan(kind==4?new android.text.style.UnderlineSpan():new android.text.style.StyleSpan(kind),x,a,33);
     if(y>b)e.setSpan(kind==4?new android.text.style.UnderlineSpan():new android.text.style.StyleSpan(kind),b,y,33);
    }
   }else e.setSpan(kind==4?new android.text.style.UnderlineSpan():new android.text.style.StyleSpan(kind),a,b,33);
  }save();
 }
 int readerSpacingMode(){return Math.max(0,Math.min(2,prefs.getInt("reader_spacing_mode",1)));}
 int readerLineExtra(){return dp(3+readerSpacingMode());}
 float readerLineMultiplier(){int mode=readerSpacingMode();return mode==2?1.15f:mode==1?1.075f:1.0f;}
 void showReaderSettings(String key){
  ScrollView scroll=new ScrollView(this);
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);
  panel.setPadding(dp(16),dp(6),dp(16),dp(12));scroll.addView(panel);
  final AlertDialog[] popup=new AlertDialog[1];
  String[] headings={"SAIZ TULISAN","JARAK BARIS","TULISAN ARAB"};
  String[][] options={{"14 sp","16 sp","18 sp","22 sp"},{"Biasa","Sederhana","Luas"},{"Font asal","Amiri"}};
  int font=Math.max(0,Math.min(3,prefs.getInt("reader_font_level",1)));
  int[] selected={font,readerSpacingMode(),prefs.getBoolean("reader_arabic_clear_font",false)?1:0};
  for(int group=0;group<3;group++){
   final int g=group;
   TextView heading=text(headings[group],12);heading.setTypeface(null,android.graphics.Typeface.BOLD);
   heading.setTextColor(0xff566a70);heading.setPadding(dp(4),dp(group==0?10:16),dp(4),dp(8));panel.addView(heading);
   LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);
   row.setPadding(dp(3),dp(3),dp(3),dp(3));
   row.setBackground(rounded(0xfff7faf8,0xffdce5df,12));panel.addView(row,new LinearLayout.LayoutParams(-1,dp(48)));
   for(int index=0;index<options[group].length;index++){
    final int choice=index;boolean active=selected[group]==index;
    TextView chip=text(options[group][index],group==0?12:(group==1&&index==1?11:13));
    if(group==1&&index==1)chip.setPadding(0,0,0,0);
    chip.setGravity(Gravity.CENTER);chip.setSingleLine(true);
    chip.setTextColor(active?0xff566a70:0xff56665d);
    if(active)chip.setTypeface(null,android.graphics.Typeface.BOLD);
    chip.setBackground(rounded(active?0xffe0f2e8:0xfff7faf8,active?0xffb5d7c2:0xfff7faf8,9));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1f);lp.setMargins(dp(2),0,dp(2),0);
    row.addView(chip,lp);applyTouchFeedback(chip);
    chip.setContentDescription(options[group][index]+(active?", dipilih":""));
    chip.setOnClickListener(v->{
     if(g==0)prefs.edit().putInt("reader_font_level",choice).apply();
     else if(g==1)prefs.edit().putInt("reader_spacing_mode",choice).putBoolean("reader_wide_spacing",choice==2).apply();
     else prefs.edit().putBoolean("reader_arabic_clear_font",choice==1).apply();
     popup[0].dismiss();read(key);
    });
   }
  }
  popup[0]=new AlertDialog.Builder(this).setTitle("Tetapan bacaan")
   .setView(scroll).setNegativeButton("Tutup",null).create();
  popup[0].show();
 }
 void showAutomaticContents(String key){
  String[] codes={"MATAN","SYARAHAN","DALIL","TERJEMAHAN","KHULASAH","IKTIBAR","SYAFII","HANAFI","MALIKI","HANBALI","MUQARAN","DOA"};
  String[] names={"Matan","Syarahan","Dalil","Terjemahan","Khulasah","Pengajaran & Iktibar","Syafi‘i","Hanafi","Maliki","Hanbali","Fiqh Muqaran","Do'a"};
  java.util.ArrayList<String> labels=new java.util.ArrayList<>(),terms=new java.util.ArrayList<>();
  java.util.HashMap<String,Integer> counts=new java.util.HashMap<>();
  for(String raw:prefs.getString(key,"").split("\\n")){
   String line=raw.trim();
   for(int i=0;i<codes.length;i++)if(line.equals("---"+codes[i]+"---")){
    int n=counts.containsKey(line)?counts.get(line)+1:1;counts.put(line,n);
    labels.add(names[i]+(n>1?" ("+n+")":""));terms.add(line);break;
   }
  }
  if(labels.isEmpty()){new AlertDialog.Builder(this).setTitle("Isi Kandungan").setMessage("Belum ada label bahagian dalam posting ini.").setPositiveButton("Tutup",null).show();return;}
  ScrollView list=new ScrollView(this);
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(12),dp(4),dp(12),dp(6));list.addView(panel);
  int[] colors={0xff386b55,0xff42698b,0xff92732f,0xff795a90,0xff976b42,0xffa2556c,0xff386b55,0xff42698b,0xff92732f,0xff795a90,0xff386b55,0xff347d75};
  final AlertDialog[] dialog=new AlertDialog[1];
  for(int j=0;j<labels.size();j++){
   final int which=j;int color=0xff386b55;
   for(int k=0;k<codes.length;k++)if(terms.get(j).equals("---"+codes[k]+"---")){color=colors[k];break;}
   int bg=android.graphics.Color.rgb((android.graphics.Color.red(color)+255*9)/10,(android.graphics.Color.green(color)+255*9)/10,(android.graphics.Color.blue(color)+255*9)/10);
   int edge=android.graphics.Color.rgb((android.graphics.Color.red(color)+255*2)/3,(android.graphics.Color.green(color)+255*2)/3,(android.graphics.Color.blue(color)+255*2)/3);
   LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(10),dp(7),dp(10),dp(7));row.setBackground(rounded(bg,edge,10));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(4);panel.addView(row,lp);
   TextView icon=text("◎",16);icon.setTextColor(color);row.addView(icon,new LinearLayout.LayoutParams(dp(28),-2));
   TextView label=text(labels.get(j),14);label.setTextColor(color);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
   TextView arrow=text("›",20);arrow.setTextColor(color);row.addView(arrow);
   applyTouchFeedback(row);row.setOnClickListener(v->{dialog[0].dismiss();
   String term=terms.get(which);int occurrence=0;for(int i=0;i<which;i++)if(terms.get(i).equals(term))occurrence++;
   final int wanted=occurrence;
   if(readerScroll==null){Toast.makeText(this,"Gunakan mod bacaan skrol",Toast.LENGTH_SHORT).show();return;}
   final ScrollView scroll=readerScroll;
   scroll.post(()->{if(!jumpToContents(scroll,scroll,term,wanted,new int[]{0}))Toast.makeText(this,"Bahagian tidak ditemui dalam paparan ini",Toast.LENGTH_SHORT).show();});
   });
  }
  dialog[0]=new AlertDialog.Builder(this).setTitle("Isi Kandungan").setView(list).setNegativeButton("Tutup",null).create();dialog[0].show();
 }
 boolean jumpToContents(ScrollView scroll,View node,String term,int wanted,int[] seen){
  if(node instanceof TextView){
   TextView tv=(TextView)node;String raw=tv.getText().toString();int offset=0;
   while((offset=raw.indexOf(term,offset))>=0){
    if(seen[0]++==wanted&&tv.getLayout()!=null){
     int y=tv.getTotalPaddingTop()+tv.getLayout().getLineTop(tv.getLayout().getLineForOffset(offset));
     android.graphics.Rect rect=new android.graphics.Rect(0,y,1,y+1);
     scroll.offsetDescendantRectToMyCoords(tv,rect);scroll.smoothScrollTo(0,Math.max(0,rect.top-dp(16)));return true;
    }offset+=term.length();
   }
  }
  if(node instanceof android.view.ViewGroup){android.view.ViewGroup group=(android.view.ViewGroup)node;for(int i=0;i<group.getChildCount();i++)if(jumpToContents(scroll,group.getChildAt(i),term,wanted,seen))return true;}
  return false;
 }
 void showBookIndex(String key){
  String content=prefs.getString(key,"");
  String[] lines=content.split("\\n");
  java.util.ArrayList<String> headings=new java.util.ArrayList<>();
  java.util.ArrayList<String> terms=new java.util.ArrayList<>();
  for(String raw:lines){
   String line=raw.trim();
   if(line.isEmpty()||line.length()>110)continue;
   String lower=line.toLowerCase(java.util.Locale.ROOT);
   boolean chapter=lower.matches("^(bab|fasal|chapter|section|juz)(\\s+.*)?")||line.matches("^(باب|فصل|جزء)(\\s+.*)?");
   boolean marked=line.matches("^@#\\s+.+");
   boolean numbered=line.matches("^[0-9]{1,3}[.)]\\s+.{3,100}");
   if(chapter||marked||numbered){
    String label=marked?line.substring(2).trim():line;
    boolean isBab=lower.matches("^(bab|chapter|juz)(\\s+.*)?")||line.matches("^(باب|جزء)(\\s+.*)?");
    boolean isFasal=lower.matches("^(fasal|section)(\\s+.*)?")||line.matches("^فصل(\\s+.*)?");
    headings.add((isBab?"":isFasal?"    ├  ":"        •  ")+label);
    terms.add(line);
    if(headings.size()>=100)break;
   }
  }
  if(headings.isEmpty()){
   new AlertDialog.Builder(this).setTitle("Indeks Kitab")
    .setMessage("Belum ada subtopik. Gunakan Bab, Fasal, باب, فصل, @# Tajuk atau 1. Tajuk.")
    .setPositiveButton("Tutup",null).show();return;
  }
  new AlertDialog.Builder(this).setTitle("Indeks Kitab ("+headings.size()+")")
   .setItems(headings.toArray(new String[0]),(d,which)->{
    if(readerScroll==null){Toast.makeText(this,"Buka kitab dalam mod bacaan skrol untuk melompat ke tajuk",Toast.LENGTH_LONG).show();return;}
    String chosen=terms.get(which);
    int occurrence=0;
    for(int i=0;i<which;i++)if(terms.get(i).equals(chosen))occurrence++;
    final int targetOccurrence=occurrence;
    readerScroll.post(()->{
     View target=findIndexHeadingView(readerScroll,chosen,targetOccurrence,new int[]{0});
     if(target==null){Toast.makeText(this,"Tajuk tidak ditemui pada paparan bacaan",Toast.LENGTH_SHORT).show();return;}
     android.graphics.Rect rect=new android.graphics.Rect(0,0,target.getWidth(),target.getHeight());
     readerScroll.offsetDescendantRectToMyCoords(target,rect);
     readerScroll.smoothScrollTo(0,Math.max(0,readerScroll.getScrollY()+rect.top-dp(48)));
     int original=0xff303c43;
     if(target instanceof TextView){
      TextView label=(TextView)target;
      original=label.getCurrentTextColor();
      label.setTextColor(0xff176b47);
      final int oldColor=original;
      label.postDelayed(()->{if(label.getParent()!=null)label.setTextColor(oldColor);},1400);
     }
    });
   }).setNeutralButton("Petaminda", (d,w)->showBookMindmap(key,headings))
    .setNegativeButton("Tutup",null).show();
 }
 void showBookMindmap(String key,java.util.ArrayList<String> headings){
  String title=prefs.getString("title_"+key,"Kitab");
  ScrollView scroll=new ScrollView(this);
  LinearLayout tree=new LinearLayout(this);tree.setOrientation(LinearLayout.VERTICAL);
  tree.setPadding(dp(12),dp(12),dp(12),dp(14));scroll.addView(tree);
  TextView rootNode=text(title.trim().isEmpty()?"Kitab":title,16);
  rootNode.setTypeface(null,android.graphics.Typeface.BOLD);
  rootNode.setTextColor(0xff16543b);rootNode.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
  rootNode.setPadding(dp(13),dp(11),dp(13),dp(11));
  rootNode.setCompoundDrawablesWithIntrinsicBounds(android.R.drawable.ic_menu_agenda,0,0,0);
  rootNode.setCompoundDrawablePadding(dp(10));
  rootNode.setBackground(rounded(0xffe6f2e9,0xffb6d3bf,12));
  tree.addView(rootNode,new LinearLayout.LayoutParams(-1,-2));
  final java.util.ArrayList<LinearLayout> branchRows=new java.util.ArrayList<>();
  final java.util.ArrayList<Integer> branchDepths=new java.util.ArrayList<>();
  final java.util.ArrayList<Boolean> expanded=new java.util.ArrayList<>();
  final java.util.ArrayList<TextView> branchNodes=new java.util.ArrayList<>();
  final java.util.ArrayList<String> branchLabels=new java.util.ArrayList<>();
  final java.util.ArrayList<Boolean> branchHasChildren=new java.util.ArrayList<>();
  for(String heading:headings){
   int depth=heading.startsWith("        ")?2:heading.startsWith("    ")?1:0;
   String label=heading.trim().replaceFirst("^[├•]\\s*","").trim();
   LinearLayout branch=new LinearLayout(this);branch.setOrientation(LinearLayout.HORIZONTAL);
   branch.setGravity(Gravity.CENTER_VERTICAL);
   LinearLayout.LayoutParams branchParams=new LinearLayout.LayoutParams(-1,-2);
   branchParams.topMargin=dp(depth==0?9:5);branchParams.leftMargin=dp(9+depth*14);
   tree.addView(branch,branchParams);
   TextView connector=text(depth==0?"▣":depth==1?"◆":"•",13);
   connector.setTextColor(0xff8a9f8d);connector.setGravity(Gravity.CENTER);
   branch.addView(connector,new LinearLayout.LayoutParams(dp(22),-2));
   TextView node=text(label,14);
   node.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
   node.setTextColor(depth==0?0xff205b42:0xff384a41);
   node.setPadding(dp(11),dp(depth==0?10:8),dp(11),dp(depth==0?10:8));
   node.setBackground(rounded(depth==0?0xffedf6ee:depth==1?0xfff5f8f3:0xfffdfcf8,0xffd3dfd4,9));
   if(depth==0)node.setTypeface(null,android.graphics.Typeface.BOLD);
   branch.addView(node,new LinearLayout.LayoutParams(0,-2,1));
   final int branchIndex=branchRows.size();
   branchRows.add(branch);branchDepths.add(depth);expanded.add(true);branchNodes.add(node);branchLabels.add(label);
   boolean hasChildren=branchIndex+1<headings.size()&&(headings.get(branchIndex+1).startsWith("        ")?2:headings.get(branchIndex+1).startsWith("    ")?1:0)>depth;
   branchHasChildren.add(hasChildren);
   if(hasChildren){
    node.setText("▾  "+label);
    node.setContentDescription("Buka atau tutup cabang "+label);
    node.setOnClickListener(v->{
     expanded.set(branchIndex,!expanded.get(branchIndex));
     branchNodes.get(branchIndex).setText((expanded.get(branchIndex)?"▾  ":"▸  ")+label);
     refreshMindmapBranches(branchRows,branchDepths,expanded,branchNodes,branchLabels,branchHasChildren);
    });
   }
  }
  rootNode.setContentDescription("Tekan untuk buka atau tutup semua cabang");
  rootNode.setOnClickListener(v->{
   boolean anyCollapsed=false;
   for(int i=0;i<expanded.size();i++)if(branchHasChildren.get(i)&&!expanded.get(i)){anyCollapsed=true;break;}
   for(int i=0;i<expanded.size();i++)if(branchHasChildren.get(i))expanded.set(i,anyCollapsed);
   refreshMindmapBranches(branchRows,branchDepths,expanded,branchNodes,branchLabels,branchHasChildren);
  });
  new AlertDialog.Builder(this).setTitle("Petaminda Subtopik ("+headings.size()+")")
   .setView(scroll).setPositiveButton("Tutup",null).show();
 }
 void refreshMindmapBranches(java.util.ArrayList<LinearLayout> rows,java.util.ArrayList<Integer> depths,
  java.util.ArrayList<Boolean> expanded,java.util.ArrayList<TextView> nodes,
  java.util.ArrayList<String> labels,java.util.ArrayList<Boolean> hasChildren){
  for(int i=0;i<rows.size();i++){
   int depth=depths.get(i);
   boolean visible=true;
   for(int j=i-1;j>=0;j--){
    if(depths.get(j)<depth){
     if(!expanded.get(j)){visible=false;break;}
     depth=depths.get(j);
     if(depth==0)break;
    }
   }
   rows.get(i).setVisibility(visible?View.VISIBLE:View.GONE);
   if(hasChildren.get(i))nodes.get(i).setText((expanded.get(i)?"▾  ":"▸  ")+labels.get(i));
  }
 }
 View findIndexHeadingView(View node,String term,int occurrence,int[] seen){
  if(node instanceof TextView){
   String shown=((TextView)node).getText().toString().trim();
   String target=term.replaceFirst("^@#\\s*","").replaceFirst("^[0-9]{1,3}[.)]\\s+","").trim();
   if(shown.equals(term)||shown.equals(target)){
    if(seen[0]++==occurrence)return node;
   }
  }
  if(node instanceof android.view.ViewGroup){
   android.view.ViewGroup group=(android.view.ViewGroup)node;
   for(int i=0;i<group.getChildCount();i++){
    View match=findIndexHeadingView(group.getChildAt(i),term,occurrence,seen);
    if(match!=null)return match;
   }
  }
  return null;
 }
 void showBookMarginNote(String key){
  if(!key.startsWith("m_"))return;
  EditText input=new EditText(this);
  input.setMinLines(4);input.setGravity(Gravity.TOP);
  input.setHint("Catatan peribadi untuk kitab ini");
  input.setText(prefs.getString("margin_note_"+key,""));
  LinearLayout wrapper=new LinearLayout(this);
  wrapper.setPadding(dp(20),dp(8),dp(20),dp(4));
  wrapper.addView(input,new LinearLayout.LayoutParams(-1,-2));
  new AlertDialog.Builder(this).setTitle("Nota Tepi Kitab")
   .setMessage("Catatan disimpan berasingan dan tidak mengubah teks asal kitab.")
   .setView(wrapper).setNegativeButton("Batal",null)
   .setPositiveButton("Simpan",(d,w)->{
    boolean ok=prefs.edit().putString("margin_note_"+key,input.getText().toString()).commit();
    Toast.makeText(this,ok?"Nota tepi disimpan":"Nota tepi gagal disimpan",Toast.LENGTH_SHORT).show();
   }).show();
 }
 void printReaderAsPdf(String key){
  String title=prefs.getString("title_"+key,"DinNote");
  String content=prefs.getString(key,"");
  String safeTitle=android.text.TextUtils.htmlEncode(title);
  String safeBody=android.text.TextUtils.htmlEncode(content).replace("\\n","<br>");
  String html="<!doctype html><html><head><meta charset='utf-8'><style>"+
   "@page{margin:18mm}body{font-family:serif;color:#26372e;font-size:13pt;line-height:1.65;overflow-wrap:anywhere}"+
   "h1{color:#176b47;font-size:19pt;border-bottom:1px solid #c5a66b;padding-bottom:8px}"+
   "</style></head><body><h1>"+safeTitle+"</h1><div dir='auto'>"+safeBody+"</div></body></html>";
  android.webkit.WebView web=new android.webkit.WebView(this);
  web.getSettings().setDefaultTextEncodingName("UTF-8");
  web.setWebViewClient(new android.webkit.WebViewClient(){
   boolean started=false;
   @Override public void onPageFinished(android.webkit.WebView view,String url){
    if(started)return;started=true;
    android.print.PrintManager manager=(android.print.PrintManager)getSystemService(PRINT_SERVICE);
    if(manager==null){Toast.makeText(MainActivity.this,"Perkhidmatan cetak tidak tersedia",Toast.LENGTH_LONG).show();return;}
    manager.print("DinNote - "+title,view.createPrintDocumentAdapter("DinNote"),
     new android.print.PrintAttributes.Builder().setMediaSize(android.print.PrintAttributes.MediaSize.ISO_A4).build());
   }
  });
  web.loadDataWithBaseURL(null,html,"text/html","UTF-8",null);
 }
 org.json.JSONArray loadBookFootnotes(String key){
  try{return new org.json.JSONArray(prefs.getString("footnotes_"+key,"[]"));}catch(Exception e){return new org.json.JSONArray();}
 }
 void showBookFootnotes(String key){
  org.json.JSONArray notes=loadBookFootnotes(key);
  String[] rows=new String[notes.length()+1];rows[0]="+ Tambah catatan kaki";
  for(int i=0;i<notes.length();i++){org.json.JSONObject item=notes.optJSONObject(i);String anchor=item==null?"":item.optString("anchor");rows[i+1]=(i+1)+". "+anchor.substring(0,Math.min(100,anchor.length()));}
  new AlertDialog.Builder(this).setTitle("الحواشي · "+prefs.getString("title_"+key,"Kitab")).setItems(rows,(d,i)->editBookFootnote(key,i-1)).setNegativeButton("Tutup",null).show();
 }
 void editBookFootnote(String key,int index){
  org.json.JSONArray notes=loadBookFootnotes(key);
  org.json.JSONObject old=index<0?null:notes.optJSONObject(index);
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(16),dp(8),dp(16),dp(8));
  EditText anchor=new EditText(this);anchor.setHint("Petikan teks asal / halaman");anchor.setMaxLines(3);panel.addView(anchor);
  EditText detail=new EditText(this);detail.setHint("Huraian / hasyiah");detail.setMinLines(3);detail.setMaxLines(6);panel.addView(detail);
  EditText ref=new EditText(this);ref.setHint("Nama kitab, jilid, halaman");ref.setMaxLines(2);panel.addView(ref);
  if(old!=null){anchor.setText(old.optString("anchor"));detail.setText(old.optString("detail"));ref.setText(old.optString("reference"));}
  ScrollView scroll=new ScrollView(this);scroll.addView(panel);
  AlertDialog.Builder builder=new AlertDialog.Builder(this).setTitle(index<0?"Tambah catatan kaki":"Catatan kaki "+(index+1)).setView(scroll).setNegativeButton("Batal",(d,w)->showBookFootnotes(key)).setPositiveButton("Simpan",null);
  if(index>=0)builder.setNeutralButton("Padam",(d,w)->new AlertDialog.Builder(this).setMessage("Padam catatan kaki ini sahaja?").setNegativeButton("Batal",(dd,ww)->showBookFootnotes(key)).setPositiveButton("Padam",(dd,ww)->{notes.remove(index);prefs.edit().putString("footnotes_"+key,notes.toString()).apply();showBookFootnotes(key);}).show());
  AlertDialog dialog=builder.create();
  dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(w->{
   String a=anchor.getText().toString().trim(),b=detail.getText().toString().trim();
   if(a.isEmpty()){anchor.setError("Masukkan petikan atau halaman");return;}if(b.isEmpty()){detail.setError("Masukkan catatan");return;}
   try{
    org.json.JSONObject item=new org.json.JSONObject();item.put("anchor",a);item.put("detail",b);item.put("reference",ref.getText().toString().trim());
    if(index<0)notes.put(item);else notes.put(index,item);
    if(!prefs.edit().putString("footnotes_"+key,notes.toString()).commit())throw new java.io.IOException();
    dialog.dismiss();showBookFootnotes(key);
   }catch(Exception e){Toast.makeText(this,"Simpan gagal",Toast.LENGTH_SHORT).show();}
  }));dialog.show();
 }
 void insertReadingTag(String code){
  if(editor==null)return;
  int start=Math.min(editor.getSelectionStart(),editor.getSelectionEnd()),end=Math.max(editor.getSelectionStart(),editor.getSelectionEnd());
  if(start<0||end>editor.length())return;
  android.text.Editable value=editor.getText();
  if(start!=end&&value.subSequence(start,end).toString().matches("(?s).*---(?:BERKOTAK|MATAN|SYARAHAN|DALIL|TERJEMAHAN|KHULASAH|DOA|IKTIBAR|SYAFII|HANAFI|MALIKI|HANBALI|MUQARAN|TAMAT)---.*")){Toast.makeText(this,"Pilih teks tanpa tanda bacaan sedia ada",Toast.LENGTH_SHORT).show();return;}
  // At a collapsed caret before existing prose, label that paragraph instead of inserting an empty section.
  if(start==end&&start<value.length()&&(start==0||value.charAt(start-1)=='\n')){
   int p=start;
   while(p<value.length()&&(value.charAt(p)=='\n'||value.charAt(p)==' '||value.charAt(p)=='\t'))p++;
   if(p<value.length()&&!value.subSequence(p,value.length()).toString().startsWith("---")){
    int stop=p;
    while(stop<value.length()){
     if(value.charAt(stop)=='\n'&&(stop+1==value.length()||value.charAt(stop+1)=='\n'||value.subSequence(stop+1,value.length()).toString().startsWith("---")))break;
     stop++;
    }
    String prefix="---"+code+"---\n";
    android.text.SpannableStringBuilder section=new android.text.SpannableStringBuilder(prefix);
    section.append(value.subSequence(p,stop));section.append("\n---TAMAT---");
    if(stop==value.length())section.append("\n");
    value.replace(start,stop,section);
    editor.setSelection(Math.min(value.length(),start+prefix.length()));
    refreshEditorBoxes(value);
    return;
   }
  }
  String opening=(start>0&&value.charAt(start-1)!='\n'?"\n":"")+"---"+code+"---\n";
  String closing="\n---TAMAT---\n";
  android.text.SpannableStringBuilder block=new android.text.SpannableStringBuilder(opening);
  if(code.equals("BERKOTAK")&&!value.subSequence(start,end).toString().trim().startsWith("##"))block.append("## Tajuk\n");
  block.append(value.subSequence(start,end));block.append(closing);
  value.replace(start,end,block);
  editor.setSelection(Math.min(value.length(),start+opening.length()+(end-start)));
    refreshEditorBoxes(value);
 }
 String selectedReadingText(String key,int mode){return selectedReadingText(key,mode,false);}
 boolean matchesReadingMode(int mode,int type){return mode==0||mode==type||(mode==15&&(type==3||type==12||type==13||type==14));}
 String selectedReadingText(String key,int mode,boolean labels){
  String raw=prefs.getString(key,"");
  if(mode==0&&labels)return raw.trim();
  raw=NoteBoxes.repair(normalizeStructuralMarkers(raw));
  java.util.ArrayDeque<Integer> enclosingModes=new java.util.ArrayDeque<>();
  java.util.ArrayDeque<Integer> boxModes=new java.util.ArrayDeque<>();
  StringBuilder out=new StringBuilder();int type=0;
  for(String line:raw.split("\\r?\\n",-1)){
   String marker=line.trim();
   if(marker.equals("---MATAN---")){type=1;if(labels&&(matchesReadingMode(mode,type)))out.append(marker).append('\n');continue;}
   if(marker.equals("---SYARAHAN---")){type=2;if(labels&&(matchesReadingMode(mode,type)))out.append(marker).append('\n');continue;}
   if(marker.equals("---BERKOTAK---")){if(labels&&mode==0)out.append(marker).append('\n');continue;}
   if(marker.equals("---DALIL---")){type=3;if(labels&&(matchesReadingMode(mode,type)))out.append(marker).append('\n');continue;}
   if(marker.equals("---TERJEMAHAN---")){type=4;if(labels&&(matchesReadingMode(mode,type)))out.append(marker).append('\n');continue;}
   if(marker.equals("---DOA---")){type=16;if(labels&&(matchesReadingMode(mode,type)))out.append(marker).append('\n');continue;}
   if(marker.equals("---KHULASAH---")){type=5;if(labels&&(matchesReadingMode(mode,type)))out.append(marker).append('\n');continue;}
   if(marker.equals("---IKTIBAR---")){type=6;if(labels&&(matchesReadingMode(mode,type)))out.append(marker).append('\n');continue;}
   if(marker.equals("---SYAFII---")){type=7;if(labels&&(matchesReadingMode(mode,type)))out.append(marker).append('\n');continue;}
   if(marker.equals("---HANAFI---")){type=8;if(labels&&(matchesReadingMode(mode,type)))out.append(marker).append('\n');continue;}
   if(marker.equals("---MALIKI---")){type=9;if(labels&&(matchesReadingMode(mode,type)))out.append(marker).append('\n');continue;}
   if(marker.equals("---HANBALI---")){type=10;if(labels&&(matchesReadingMode(mode,type)))out.append(marker).append('\n');continue;}
   if(marker.equals("---MUQARAN---")){type=11;if(labels&&(matchesReadingMode(mode,type)))out.append(marker).append('\n');continue;}
   if(marker.equals("---TAMAT---")){if(labels&&type!=0&&(matchesReadingMode(mode,type)))out.append(marker).append('\n');type=0;continue;}
   if(marker.startsWith(NoteBoxes.PREFIX)){
    java.util.regex.Matcher box=NoteBoxes.LINE.matcher(marker);
    if(box.matches()){
     if(box.group(2).equals("TAMAT")){
      if(!boxModes.isEmpty()){
       if(matchesReadingMode(mode,boxModes.pop()))out.append(line).append('\n');
       type=enclosingModes.pop();
      }
     }else{
      enclosingModes.push(type);
      type=NoteBoxes.Kind.valueOf(box.group(2)).readingMode;
      boxModes.push(type);
      if(matchesReadingMode(mode,type))out.append(line).append('\n');
     }
     continue;
    }
   }
   if(matchesReadingMode(mode,type))out.append(line).append('\n');
  }
  return out.toString().trim();
 }
 String selectedReadingText(String key){
  int mode=prefs.getInt("reading_filter_"+key,0);
  String filtered=selectedReadingText(key,mode);
  if(mode!=0&&filtered.isEmpty()){prefs.edit().remove("reading_filter_"+key).apply();return selectedReadingText(key,0,true);}
  return selectedReadingText(key,mode,true);
 }
 void showSelectedReading(String key){
  String[] names={"Teks lengkap","Matan sahaja","Syarahan sahaja","Dalil sahaja","Kata Sahabat sahaja","Kata Tabiin sahaja","Kalam Ulama & Hikmah sahaja","Dalil & Hikmah","Terjemahan sahaja","Khulasah sahaja","Pengajaran & Iktibar sahaja","Syafi‘i sahaja","Hanafi sahaja","Maliki sahaja","Hanbali sahaja","Fiqh Muqaran sahaja","Do'a sahaja"};
  final int[] modes={0,1,2,3,12,13,14,15,4,5,6,7,8,9,10,11,16};
  int checked=0;for(int j=0;j<modes.length;j++)if(modes[j]==prefs.getInt("reading_filter_"+key,0))checked=j;
  android.widget.ArrayAdapter<String> compactAdapter=new android.widget.ArrayAdapter<String>(this,android.R.layout.simple_list_item_single_choice,names){
   @Override public View getView(int position,View convertView,android.view.ViewGroup parent){
    android.widget.CheckedTextView row=(android.widget.CheckedTextView)super.getView(position,convertView,parent);
    row.setTextSize(14);row.setMinHeight(dp(40));row.setMinimumHeight(dp(40));row.setPadding(dp(12),dp(4),dp(12),dp(4));
    row.setLayoutParams(new android.widget.AbsListView.LayoutParams(-1,-2));
    return row;
   }
  };
  AlertDialog compactDialog=new AlertDialog.Builder(this).setTitle("Mod Bacaan Terpilih").setSingleChoiceItems(compactAdapter,checked,(d,index)->{
   int i=modes[index];
   if(i>0&&selectedReadingText(key,i).isEmpty()){Toast.makeText(this,"Tiada teks bertanda untuk pilihan ini",Toast.LENGTH_LONG).show();return;}
   prefs.edit().putInt("reading_filter_"+key,i).apply();d.dismiss();read(key);
  }).setNeutralButton("Panduan tanda",(d,w)->new AlertDialog.Builder(this).setTitle("Penandaan dalam editor").setMessage("Letakkan tanda pada baris berasingan sebelum teks: ---MATAN---, ---SYARAHAN---, ---DALIL--- atau ---TERJEMAHAN--- atau ---KHULASAH--- atau ---IKTIBAR--- atau ---DOA---. Akhiri bahagian dengan ---TAMAT---. Untuk Kata Sahabat, Kata Tabiin, Kalam Ulama dan Hikmah, gunakan kotak yang sepadan dalam editor. Dalil & Hikmah menghimpunkan kotak tersebut bersama Firman, Sabda dan Dalil. Teks tanpa tanda kekal dalam mod lengkap.").setPositiveButton("OK",null).show()).setNegativeButton("Batal",null).create();
  compactDialog.show();
  compactDialog.getListView().setDividerHeight(0);
  compactDialog.getButton(AlertDialog.BUTTON_NEUTRAL).setTextSize(12);
  compactDialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextSize(12);
 }
 void showLayeredCommentary(String key){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(12),dp(8),dp(12),dp(12));
  ScrollView scroll=new ScrollView(this);scroll.addView(panel);
  String raw=prefs.getString(key,"");
  java.util.regex.Matcher blocks=java.util.regex.Pattern.compile("(?m)^---(BERKOTAK|MATAN|SYARAHAN|DALIL|TERJEMAHAN|KHULASAH|DOA|IKTIBAR|SYAFII|HANAFI|MALIKI|HANBALI|MUQARAN|TAMAT)---[ \\t]*$").matcher(raw);
  int start=0;String kind="";LinearLayout group=panel;int count=0;
  while(blocks.find()){
   String chunk=raw.substring(start,blocks.start()).trim();
   if(!chunk.isEmpty())group=appendLayeredBlock(panel,group,kind,chunk);
   kind=blocks.group(1);if(kind.equals("MATAN"))count++;
   start=blocks.end();
  }
  String tail=raw.substring(start).trim();if(!tail.isEmpty())appendLayeredBlock(panel,group,kind,tail);
  if(count==0){Toast.makeText(this,"Tandakan matan dan syarahan dalam editor untuk bacaan bertingkat",Toast.LENGTH_LONG).show();return;}
  if(key.startsWith("m_")){Button foot=new Button(this);foot.setText("الحواشي · Catatan kaki kitab");panel.addView(foot);foot.setOnClickListener(v->showBookFootnotes(key));}
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("الشرح والحاشية · "+prefs.getString("title_"+key,"")).setView(scroll).setNegativeButton("Tutup",null).create();dialog.show();
  if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,(int)(getResources().getDisplayMetrics().heightPixels*.85f));
 }
 LinearLayout appendLayeredBlock(LinearLayout panel,LinearLayout group,String kind,String chunk){
  TextView value=text("",15);value.setText(readerLabelText(chunk));applySharedTextMetrics(value);value.setTextIsSelectable(true);value.setPadding(dp(10),dp(8),dp(10),dp(8));value.setTextColor(0xff303c43);
  if(kind.equals("MATAN")){
   LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(5),dp(5),dp(5),dp(5));card.setBackground(rounded(0xfff9fcf8,0xffc6b582,10));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);panel.addView(card,lp);
   value.setTypeface(null,android.graphics.Typeface.BOLD);card.addView(value);return card;
  }
  if(kind.equals("SYARAHAN")){
   TextView toggle=text("▸  الشرح · Buka syarahan",13);toggle.setTextColor(0xff176b47);toggle.setPadding(dp(10),dp(12),dp(10),dp(12));group.addView(toggle);group.addView(value);value.setVisibility(View.GONE);
   toggle.setOnClickListener(v->{boolean open=value.getVisibility()!=View.VISIBLE;value.setVisibility(open?View.VISIBLE:View.GONE);toggle.setText(open?"▾  الشرح · Tutup syarahan":"▸  الشرح · Buka syarahan");});
  }else group.addView(value);
  return group;
 }
 int autoReadingToken=0;
 boolean autoReadingActive=false;
 ScrollView autoReadingTouchTarget=null;
 ScrollView tapAutoTarget=null;
 Button tapAutoButton=null;
 boolean tapAutoPaused=false;
 boolean tapAutoMoved=false;
 void stopAutoReading(){autoReadingActive=false;autoReadingToken++;tapAutoTarget=null;tapAutoPaused=false;tapAutoButton=null;}
 void showAutoReading(String key){
  if(readerScroll==null){Toast.makeText(this,"Auto scroll tersedia dalam mod bacaan scroll",Toast.LENGTH_LONG).show();return;}
  if(autoReadingActive){stopAutoReading();Toast.makeText(this,"Auto scroll dihentikan",Toast.LENGTH_SHORT).show();return;}
  String[] speeds={"Perlahan","Sederhana","Laju"};
  new AlertDialog.Builder(this).setTitle("Auto Scroll Pintar").setSingleChoiceItems(speeds,Math.max(0,Math.min(2,prefs.getInt("auto_read_speed",0))),(d,i)->{
   prefs.edit().putInt("auto_read_speed",i).apply();d.dismiss();startAutoReading(key,i);
  }).setNegativeButton("Batal",null).show();
 }
 void startAutoReading(String key,int speed){
  stopAutoReading();final int token=autoReadingToken;final ScrollView target=readerScroll;
  if(target==null)return;autoReadingActive=true;tapAutoTarget=target;
  Toast.makeText(this,"Auto scroll bermula · tap untuk jeda atau sambung",Toast.LENGTH_LONG).show();
  target.postDelayed(new Runnable(){public void run(){
   if(token!=autoReadingToken)return;
   if(!key.equals(selected)||readerScroll!=target||!target.isAttachedToWindow()||editor!=null||!hasWindowFocus()){stopAutoReading();return;}
   if(autoReadingTouchTarget==target||tapAutoPaused){target.postDelayed(this,40);return;}
   if(!target.canScrollVertically(1)){stopAutoReading();return;}
   target.scrollBy(0,Math.max(1,dp(speed+1)));target.postDelayed(this,40);
  }},500);
 }
 void showNamedStops(String key){
  stopAutoReading();
  final ScrollView target=readerScroll;
  if(target==null||!target.isAttachedToWindow()){Toast.makeText(this,"Gunakan mod bacaan scroll",Toast.LENGTH_SHORT).show();return;}
  final String storage="named_stops_"+key;
  org.json.JSONArray loaded;
  try{loaded=new org.json.JSONArray(prefs.getString(storage,"[]"));}catch(Exception ex){loaded=new org.json.JSONArray();}
  final org.json.JSONArray marks=loaded;
  String[] names=new String[marks.length()+1];names[0]="+ Simpan tempat semasa";
  for(int i=0;i<marks.length();i++){org.json.JSONObject m=marks.optJSONObject(i);names[i+1]=m==null?"Penanda":m.optString("name");}
  new AlertDialog.Builder(this).setTitle("علامة الوقف · Penanda kitab").setItems(names,(dlg,index)->{
   if(index==0){
    if(marks.length()>=100){Toast.makeText(this,"Had 100 penanda setiap kitab",Toast.LENGTH_SHORT).show();return;}
    final int y=target.getScrollY(),range=Math.max(1,target.getChildAt(0).getHeight()-target.getHeight());
    EditText name=new EditText(this);name.setSingleLine(true);name.setHint("Contoh: Kuliah hari Ahad");
    new AlertDialog.Builder(this).setTitle("Nama penanda").setView(name).setPositiveButton("Simpan",(nd,w)->{
     String label=name.getText().toString().trim();if(label.isEmpty())return;
     try{org.json.JSONObject m=new org.json.JSONObject();m.put("name",label);m.put("fraction",Math.min(1.0,(double)y/range));m.put("filter",prefs.getInt("reading_filter_"+key,0));marks.put(m);prefs.edit().putString(storage,marks.toString()).apply();Toast.makeText(this,"Penanda disimpan",Toast.LENGTH_SHORT).show();}catch(Exception ex){Toast.makeText(this,"Penanda gagal disimpan",Toast.LENGTH_SHORT).show();}
    }).setNegativeButton("Batal",null).show();return;
   }
   int pos=index-1;org.json.JSONObject mark=marks.optJSONObject(pos);if(mark==null)return;
   new AlertDialog.Builder(this).setTitle(mark.optString("name")).setItems(new String[]{"Pergi ke penanda","Padam penanda"},(md,choice)->{
    if(choice==0){
     prefs.edit().putInt("reading_filter_"+key,mark.optInt("filter",0)).apply();read(key);
     ScrollView next=readerScroll;if(next!=null)next.post(()->{if(next.isAttachedToWindow()&&key.equals(selected)&&next.getChildCount()>0)next.scrollTo(0,(int)(Math.max(0,next.getChildAt(0).getHeight()-next.getHeight())*mark.optDouble("fraction",0)));});
    }else new AlertDialog.Builder(this).setTitle("Padam penanda ini?").setPositiveButton("Padam",(dd,w)->{marks.remove(pos);prefs.edit().putString(storage,marks.toString()).apply();}).setNegativeButton("Batal",null).show();
   }).show();
  }).setNegativeButton("Tutup",null).show();
 }
 String hafazanEditKey;
 int hafazanEditScroll;

 void showHafazan(String key){
  showHafazan(key,0,false);
 }
 void showHafazan(String key,int scrollY,boolean returningFromEdit){
  NoteBoxes.Document boxes=NoteBoxes.parse(normalizeStructuralMarkers(prefs.getString(key,"")));
  if(boxes.boxes.isEmpty()&&!returningFromEdit){
   Toast.makeText(this,"Tiada kotak untuk ulangan dan hafazan",Toast.LENGTH_LONG).show();return;
  }
  stopAutoReading();
  if(!returningFromEdit)saveReaderPosition(key);
  readerScroll=null;
  selected=key;
  cleanBase();root.setTag("hafazan_reader");
  LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);root.addView(bar);
  action("‹",bar,()->resumeReading(key)).setContentDescription("Kembali ke posting asal");
  TextView title=text("Indeks Hafazan",18);title.setTextColor(0xff176b47);bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  TextView info=text(prefs.getString("title_"+key,"")+" · "+boxes.boxes.size()+" kotak",13);
  info.setPadding(dp(12),dp(4),dp(12),dp(8));root.addView(info);
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout body=new LinearLayout(this);body.setOrientation(1);body.setPadding(dp(12),dp(4),dp(12),dp(16));scroll.addView(body);
  int level=Math.max(0,Math.min(3,prefs.getInt("reader_font_level",1)));
  int size=new int[]{14,16,18,22}[level];
  for(NoteBoxes.Box box:boxes.roots)renderNoteBox(body,boxes.text,box,size,index->{
   int position=scroll.getScrollY();
   edit(key,index);
   if(editor!=null&&key.equals(selected)){hafazanEditKey=key;hafazanEditScroll=position;}
  });
  if(scrollY>0)scroll.post(()->scroll.scrollTo(0,scrollY));
 }
 // Floating menu uses the same outer frame as the Board dropdown, without dimming the host.
 void styleFloatingActionWindow(Window window){
  if(window==null)return;
  window.setDimAmount(0f);window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
  window.setBackgroundDrawable(new android.graphics.drawable.InsetDrawable(pageGlow(0xfffcfdf9,0xffcbb77e,12),dp(3)));
  View decor=window.getDecorView();decor.setOutlineProvider(android.view.ViewOutlineProvider.BACKGROUND);decor.setElevation(dp(8));
 }
 android.graphics.drawable.GradientDrawable floatingActionItem(boolean danger){
  android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();
  bg.setColor(danger?0xfffff1f0:0xfff9fbf9);bg.setCornerRadius(dp(8));
  bg.setStroke(Math.max(1,Math.round(0.5f*getResources().getDisplayMetrics().density)),danger?0xffe8bcb8:0xffcbdcd2);return bg;
 }
 void showReaderActions(String key,boolean compact){
  boolean book=key.startsWith("m_");
  String noun=book?"kitab":"nota";
  String[] labels=compact?new String[]{"Edit","Semat / Buka sematan","Duplikasi","Cari dalam teks","Salin semua teks","Mod swipe halaman","Tukar satu / dua kolum","Padam"}:new String[]{"Edit","Semat / Buka sematan","Duplikasi","Cari dalam teks","Salin semua teks","Padam"};
  String[] icons=compact?new String[]{"✎","♧","▢","⌕","▤","⇆","▥","⌫"}:new String[]{"✎","♧","▢","⌕","▤","⌫"};
  String[] descriptions=compact?new String[]{"Sunting kandungan","Kekalkan di bahagian atas","Buat salinan "+noun,"Cari perkataan","Salin kandungan semua kotak tanpa tajuk hiasan","Ubah cara menukar halaman","Pilih susunan bacaan","Padam "+noun+" ini"}:new String[]{"Sunting kandungan","Kekalkan di bahagian atas","Buat salinan "+noun,"Cari perkataan","Salin kandungan semua kotak tanpa tajuk hiasan","Padam "+noun+" ini"};
  if(book){
   int n=labels.length;
   labels=java.util.Arrays.copyOf(labels,n+1);icons=java.util.Arrays.copyOf(icons,n+1);descriptions=java.util.Arrays.copyOf(descriptions,n+1);
   labels[n]=labels[n-1];icons[n]=icons[n-1];descriptions[n]=descriptions[n-1];
   labels[n-1]="Nota Tepi Kitab";icons[n-1]="✎";descriptions[n-1]="Catatan peribadi tanpa mengubah teks kitab";
   labels=java.util.Arrays.copyOf(labels,n+2);icons=java.util.Arrays.copyOf(icons,n+2);descriptions=java.util.Arrays.copyOf(descriptions,n+2);
   labels[n+1]=labels[n];icons[n+1]=icons[n];descriptions[n+1]=descriptions[n];
   labels[n]="Indeks Kitab";icons[n]="☷";descriptions[n]="Senarai bab dan fasal yang dikesan";
  }
  if(book){
   int n=labels.length;
   labels=java.util.Arrays.copyOf(labels,n+1);icons=java.util.Arrays.copyOf(icons,n+1);descriptions=java.util.Arrays.copyOf(descriptions,n+1);
   labels[n]=labels[n-1];icons[n]=icons[n-1];descriptions[n]=descriptions[n-1];
   labels[n-1]="Arab–Melayu bersebelahan";icons[n-1]="▥";
   descriptions[n-1]="Baris Arab || Melayu pada skrin terbuka";
  }
  if(book){
   int n=labels.length;
   labels=java.util.Arrays.copyOf(labels,n+1);icons=java.util.Arrays.copyOf(icons,n+1);descriptions=java.util.Arrays.copyOf(descriptions,n+1);
   labels[n]=labels[n-1];icons[n]=icons[n-1];descriptions[n]=descriptions[n-1];
   labels[n-1]="Catatan Kaki (الحواشي)";icons[n-1]="¹";descriptions[n-1]="Catatan bernombor dan rujukan kitab";
  }
  {
   int n=labels.length;
   labels=java.util.Arrays.copyOf(labels,n+1);icons=java.util.Arrays.copyOf(icons,n+1);descriptions=java.util.Arrays.copyOf(descriptions,n+1);
   labels[n]=labels[n-1];icons[n]=icons[n-1];descriptions[n]=descriptions[n-1];
   labels[n-1]="Mod Bacaan Terpilih";icons[n-1]="▤";descriptions[n-1]="Lengkap, matan, syarahan, dalil atau terjemahan";
  }
  {
   int n=labels.length;
   labels=java.util.Arrays.copyOf(labels,n+1);icons=java.util.Arrays.copyOf(icons,n+1);descriptions=java.util.Arrays.copyOf(descriptions,n+1);
   labels[n]=labels[n-1];icons[n]=icons[n-1];descriptions[n]=descriptions[n-1];
   labels[n-1]="Syarahan Bertingkat";icons[n-1]="▾";descriptions[n-1]="Buka atau tutup syarahan dan hasyiah";
  }
  {
   int n=labels.length;
   labels=java.util.Arrays.copyOf(labels,n+1);icons=java.util.Arrays.copyOf(icons,n+1);descriptions=java.util.Arrays.copyOf(descriptions,n+1);
   labels[n]=labels[n-1];icons[n]=icons[n-1];descriptions[n]=descriptions[n-1];
   labels[n-1]="Auto Scroll Pintar";icons[n-1]="↓";descriptions[n-1]="Mula, berhenti dan laraskan kelajuan bacaan";
  }
  if(book){
   int n=labels.length;labels=java.util.Arrays.copyOf(labels,n+1);icons=java.util.Arrays.copyOf(icons,n+1);descriptions=java.util.Arrays.copyOf(descriptions,n+1);
   labels[n]=labels[n-1];icons[n]=icons[n-1];descriptions[n]=descriptions[n-1];
   labels[n-1]="Penanda Tempat Berhenti";icons[n-1]="♧";descriptions[n-1]="Simpan beberapa lokasi bacaan bernama";
  }
  int beforePdf=labels.length;
  labels=java.util.Arrays.copyOf(labels,beforePdf+1);icons=java.util.Arrays.copyOf(icons,beforePdf+1);descriptions=java.util.Arrays.copyOf(descriptions,beforePdf+1);
  labels[beforePdf]=labels[beforePdf-1];icons[beforePdf]=icons[beforePdf-1];descriptions[beforePdf]=descriptions[beforePdf-1];
  labels[beforePdf-1]="Eksport PDF";icons[beforePdf-1]="▤";descriptions[beforePdf-1]="Cetak atau simpan sebagai PDF melalui Android";
  int contentsIndex=labels.length-1;
  labels=java.util.Arrays.copyOf(labels,labels.length+1);icons=java.util.Arrays.copyOf(icons,icons.length+1);descriptions=java.util.Arrays.copyOf(descriptions,descriptions.length+1);
  labels[contentsIndex+1]=labels[contentsIndex];icons[contentsIndex+1]=icons[contentsIndex];descriptions[contentsIndex+1]=descriptions[contentsIndex];
  labels[contentsIndex]="Isi Kandungan";icons[contentsIndex]="☷";descriptions[contentsIndex]="Lompat ke label bahagian dalam posting";
  final int restartIndex=labels.length-1;
  labels=java.util.Arrays.copyOf(labels,labels.length+1);icons=java.util.Arrays.copyOf(icons,icons.length+1);descriptions=java.util.Arrays.copyOf(descriptions,descriptions.length+1);
  labels[restartIndex+1]=labels[restartIndex];icons[restartIndex+1]=icons[restartIndex];descriptions[restartIndex+1]=descriptions[restartIndex];
  labels[restartIndex]="Kembali ke awal bacaan";icons[restartIndex]="↑";descriptions[restartIndex]="Mulakan semula bacaan nota atau kitab ini";
  final int hafazanIndex=labels.length-1;
  labels=java.util.Arrays.copyOf(labels,labels.length+1);icons=java.util.Arrays.copyOf(icons,icons.length+1);descriptions=java.util.Arrays.copyOf(descriptions,descriptions.length+1);
  labels[hafazanIndex+1]=labels[hafazanIndex];icons[hafazanIndex+1]=icons[hafazanIndex];descriptions[hafazanIndex+1]=descriptions[hafazanIndex];
  labels[hafazanIndex]="Indeks Hafazan";icons[hafazanIndex]="❖";descriptions[hafazanIndex]="Ulang kaji semua kotak dalam posting ini";
  final int transferIndex=labels.length-1;
  labels=java.util.Arrays.copyOf(labels,labels.length+2);icons=java.util.Arrays.copyOf(icons,icons.length+2);descriptions=java.util.Arrays.copyOf(descriptions,descriptions.length+2);
  labels[transferIndex+2]=labels[transferIndex];icons[transferIndex+2]=icons[transferIndex];descriptions[transferIndex+2]=descriptions[transferIndex];
  labels[transferIndex]="Pindah ke "+(book?"Nota":"Maktabah");icons[transferIndex]="⇄";descriptions[transferIndex]="Pindahkan posting ke board destinasi";
  labels[transferIndex+1]="Salin ke "+(book?"Nota":"Maktabah");icons[transferIndex+1]="▢";descriptions[transferIndex+1]="Kekalkan posting asal";
  final int backgroundIndex=labels.length-1;
  labels=java.util.Arrays.copyOf(labels,labels.length+1);icons=java.util.Arrays.copyOf(icons,icons.length+1);descriptions=java.util.Arrays.copyOf(descriptions,descriptions.length+1);
  labels[backgroundIndex+1]=labels[backgroundIndex];icons[backgroundIndex+1]=icons[backgroundIndex];descriptions[backgroundIndex+1]=descriptions[backgroundIndex];
  final boolean noteBackground=true;
  final String[] bgNames={"Pearl–Gold (asal)","Hijau lembut","Biru lembut","Kelabu lembut","Krim lembut","Ungu lembut"};
  labels[backgroundIndex]="Background Posting: "+(prefs.getBoolean("posting_background",true)?"ON":"OFF");icons[backgroundIndex]="◐";descriptions[backgroundIndex]="Hidup atau matikan latar";
  final int bgColorIndex=noteBackground?backgroundIndex+1:-1;
  if(noteBackground){
   int last=labels.length-1;
   labels=java.util.Arrays.copyOf(labels,last+2);icons=java.util.Arrays.copyOf(icons,last+2);descriptions=java.util.Arrays.copyOf(descriptions,last+2);
   labels[last+1]=labels[last];icons[last+1]=icons[last];descriptions[last+1]=descriptions[last];
   labels[bgColorIndex]="Warna Background";icons[bgColorIndex]="◉";descriptions[bgColorIndex]=bgNames[Math.max(0,Math.min(5,prefs.getInt("posting_bg_tone",0)))];
  }
  final int crossIndex=labels.length-1;
  labels=java.util.Arrays.copyOf(labels,labels.length+1);icons=java.util.Arrays.copyOf(icons,icons.length+1);descriptions=java.util.Arrays.copyOf(descriptions,descriptions.length+1);
  labels[crossIndex+1]=labels[crossIndex];icons[crossIndex+1]=icons[crossIndex];descriptions[crossIndex+1]=descriptions[crossIndex];labels[crossIndex]="Pautan Ilmu";icons[crossIndex]="↔";descriptions[crossIndex]="Pautan dua hala Nota dan Kitab";
  final int vocabularyIndex=labels.length-1;
  labels=java.util.Arrays.copyOf(labels,labels.length+1);icons=java.util.Arrays.copyOf(icons,icons.length+1);descriptions=java.util.Arrays.copyOf(descriptions,descriptions.length+1);
  labels[vocabularyIndex+1]=labels[vocabularyIndex];icons[vocabularyIndex+1]=icons[vocabularyIndex];descriptions[vocabularyIndex+1]=descriptions[vocabularyIndex];
  labels[vocabularyIndex]="Huraian";icons[vocabularyIndex]="▥";descriptions[vocabularyIndex]="Dua kolum atau kad";
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);
  panel.setPadding(dp(12),dp(8),dp(12),dp(10));scroll.addView(panel);
  TextView header=text(book?"▤  Tindakan Maktabah":"▤  Tindakan Nota",18);
  header.setTypeface(null,android.graphics.Typeface.BOLD);header.setTextColor(0xff566a70);
  header.setPadding(dp(12),dp(10),dp(12),dp(14));panel.addView(header);
  final AlertDialog[] dialog=new AlertDialog[1];
  final View[] actionRows=new View[labels.length];
  // Preserve existing action handlers while grouping the visible menu.
  for(int i=0;i<labels.length;i++){
   final int option=i==0?0:(i==1?labels.length-1:i-1);
   boolean danger=option==labels.length-1;
   LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
   row.setPadding(dp(12),dp(5),dp(12),dp(5));
   row.setBackground(floatingActionItem(danger));
   LinearLayout.LayoutParams rowParams=new LinearLayout.LayoutParams(-1,dp(46));
   rowParams.bottomMargin=dp(3);actionRows[option]=row;
   TextView symbol=text(icons[option],17);symbol.setGravity(Gravity.CENTER);
   symbol.setTextColor(danger?0xffa42e2e:0xff566a70);
   symbol.setBackground(rounded(danger?0xffffdfdc:0xffe2f1e7,danger?0xffffdfdc:0xffe2f1e7,9));
   row.addView(symbol,new LinearLayout.LayoutParams(dp(30),dp(30)));
   LinearLayout words=new LinearLayout(this);words.setOrientation(LinearLayout.VERTICAL);
   words.setPadding(dp(12),0,dp(4),0);row.addView(words,new LinearLayout.LayoutParams(0,-2,1));
   TextView label=text(labels[option],14);label.setTypeface(null,android.graphics.Typeface.BOLD);
   label.setTextColor(danger?0xffa42e2e:0xff25372d);words.addView(label);
   if(option==backgroundIndex||option==bgColorIndex){TextView detail=text(descriptions[option],11);detail.setTextColor(0xff68766d);words.addView(detail);}
   TextView arrow=text("›",22);arrow.setTextColor(danger?0xffa42e2e:0xff566a70);row.addView(arrow);
   applyTouchFeedback(row);
   row.setOnClickListener(v->{
    dialog[0].dismiss();
    if(option==crossIndex){showCrossLinks(key);}
    else if(option==vocabularyIndex){new AlertDialog.Builder(this).setTitle("Huraian").setItems(new String[]{"Dua Kolum","Kad"},(d,choice)->{prefs.edit().putBoolean("vocabulary_card_layout",choice==1).apply();readContentSafely(key);}).setNegativeButton("Batal",null).show();}
    else if(option==transferIndex||option==transferIndex+1)transferPosting(key,option==transferIndex);
    else if(option==backgroundIndex){prefs.edit().putBoolean("posting_background",!prefs.getBoolean("posting_background",true)).apply();readContentSafely(key);}
    else if(option==bgColorIndex){int current=Math.max(0,Math.min(5,prefs.getInt("posting_bg_tone",0)));new AlertDialog.Builder(this).setTitle("Warna Background").setSingleChoiceItems(bgNames,current,(d,bgChoice)->{prefs.edit().putInt("posting_bg_tone",bgChoice).putBoolean("posting_background",true).apply();d.dismiss();readContentSafely(key);}).setNegativeButton("Batal",null).show();}
    else if(option==hafazanIndex)showHafazan(key);
    else if(option==restartIndex){stopAutoReading();if(readerScroll!=null&&key.equals(selected)){readerScroll.scrollTo(0,0);prefs.edit().putInt("reading_scroll_"+key,0).putInt("reading_progress_permille_"+key,0).apply();}}
    else if(option==contentsIndex)showAutomaticContents(key);
    else if(option==0)edit(key);
    else if(option==1){boolean pinned=prefs.getBoolean("pinned_"+key,false);prefs.edit().putBoolean("pinned_"+key,!pinned).putLong("pinned_at_"+key,!pinned?System.currentTimeMillis():0L).apply();Toast.makeText(this,pinned?"Sematan dibuang":"Disemat",Toast.LENGTH_SHORT).show();read(key);}
    else if(option==2)duplicateNote(key);
    else if(option==3)searchInsideReader(key);
    else if(option==4)copyReaderWithReference(key);
    else if(compact&&option==5){boolean next=!prefs.getBoolean("reader_swipe_mode",false);prefs.edit().putBoolean("reader_swipe_mode",next).apply();read(key);}
    else if(compact&&option==6){boolean now=prefs.getBoolean("reader_two_columns",true);prefs.edit().putBoolean("reader_two_columns",!now).apply();read(key);}
    else if(book&&option==(compact?7:5))showBookMarginNote(key);
    else if(book&&option==(compact?8:6))showBookIndex(key);
    else if(book&&option==(compact?9:7)){
     boolean next=!prefs.getBoolean("reader_bilingual_columns",false);
     prefs.edit().putBoolean("reader_bilingual_columns",next).apply();
     Toast.makeText(this,next?"Paparan Arab–Melayu diaktifkan":"Paparan Arab–Melayu dimatikan",Toast.LENGTH_SHORT).show();read(key);
    }
    else if(book&&option==(compact?10:8))showBookFootnotes(key);
    else if(option==(book?(compact?11:9):(compact?7:5)))showSelectedReading(key);
    else if(option==(book?(compact?12:10):(compact?8:6)))showLayeredCommentary(key);
    else if(option==(book?(compact?13:11):(compact?9:7)))showAutoReading(key);
    else if(book&&option==(compact?14:12))showNamedStops(key);
    else if(option==(book?(compact?15:13):(compact?10:8)))printReaderAsPdf(key);
    else confirmDelete(key);
   });
  }
  panel.addView(actionRows[0],new LinearLayout.LayoutParams(-1,dp(42)));
  LinearLayout.LayoutParams pinRowParams=new LinearLayout.LayoutParams(-1,dp(42));pinRowParams.topMargin=dp(2);panel.addView(actionRows[1],pinRowParams);
  String[] groupNames={"Tetapan Bacaan","Carian & Indeks","Catatan & Hafazan","Paparan & Background","Salin & Duplikasi","Pindah & Eksport"};
  String[] groupIcons={"▤","⌕","❖","◐","▢","⇄"};
  java.util.ArrayList<java.util.ArrayList<Integer>> groups=new java.util.ArrayList<>();
  for(int g=0;g<groupNames.length;g++)groups.add(new java.util.ArrayList<Integer>());
  for(int j=2;j<labels.length-1;j++){
   String name=labels[j];int group=0;
   if(j==vocabularyIndex||j==backgroundIndex||j==bgColorIndex||name.contains("kolum")||name.startsWith("Arab–Melayu"))group=3;
   else if(j==3||j==contentsIndex||name.equals("Indeks Kitab"))group=1;
   else if(j==hafazanIndex||name.startsWith("Nota Tepi")||name.startsWith("Catatan Kaki")||name.startsWith("Penanda"))group=2;
   else if(j==2||j==4)group=4;
   else if(j==transferIndex||j==transferIndex+1||name.equals("Eksport PDF"))group=5;
   groups.get(group).add(j);
  }
  final String[] actionLabels=labels;
  for(int g=0;g<groupNames.length;g++){
   final int group=g;final java.util.ArrayList<Integer> ids=groups.get(g);if(ids.isEmpty())continue;
   LinearLayout groupRow=new LinearLayout(this);groupRow.setGravity(Gravity.CENTER_VERTICAL);groupRow.setPadding(dp(12),0,dp(12),0);
   groupRow.setBackground(floatingActionItem(false));
   TextView groupIcon=text(groupIcons[g],17);groupIcon.setGravity(Gravity.CENTER);groupRow.addView(groupIcon,new LinearLayout.LayoutParams(dp(30),dp(30)));
   TextView groupLabel=text(groupNames[g],14);groupLabel.setPadding(dp(12),0,0,0);groupRow.addView(groupLabel,new LinearLayout.LayoutParams(0,-2,1));groupRow.addView(text("›",20));
   LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,dp(42));gp.topMargin=dp(2);panel.addView(groupRow,gp);
   applyTouchFeedback(groupRow);
   groupRow.setOnClickListener(v->{String[] choices=new String[ids.size()];for(int k=0;k<choices.length;k++)choices[k]=actionLabels[ids.get(k)];new AlertDialog.Builder(this).setTitle(groupNames[group]).setItems(choices,(sub,choice)->{sub.dismiss();actionRows[ids.get(choice)].performClick();}).setNegativeButton("Kembali",null).show();});
  }
  LinearLayout.LayoutParams deleteRowParams=new LinearLayout.LayoutParams(-1,dp(42));deleteRowParams.topMargin=dp(2);panel.addView(actionRows[labels.length-1],deleteRowParams);
  dialog[0]=new AlertDialog.Builder(this).setView(scroll).setNegativeButton("Tutup",null).create();
  dialog[0].show();
  android.view.Window window=dialog[0].getWindow();
  if(window!=null){
   styleFloatingActionWindow(window);
   window.setLayout(Math.min(getResources().getDisplayMetrics().widthPixels-dp(32),dp(430)),-2);
  }
 }
 void applySharedTextMetrics(android.widget.TextView view){
  // GitHub-like reading typography: lightweight sans-serif for prose, with Android font fallback for Arabic.
  view.setTypeface(android.graphics.Typeface.create("sans-serif",android.graphics.Typeface.NORMAL));
  int level=Math.max(0,Math.min(3,prefs.getInt("reader_font_level",1)));
  view.setTextSize(new int[]{14,16,18,22}[level]);
  view.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
  view.setTextAlignment(View.TEXT_ALIGNMENT_GRAVITY);
  view.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE);
  view.setHyphenationFrequency(android.text.Layout.HYPHENATION_FREQUENCY_NONE);
  view.setLineSpacing(readerLineExtra(),
   readerLineMultiplier());
  view.setIncludeFontPadding(true);
 }
 String cleanSelectableReadingText(String raw){
  return NoteBoxes.removeMarkers(normalizeStructuralMarkers(raw)).replaceAll("(?im)^[ \\t]*(?:---)?(?:BERKOTAK|MATAN|SYARAHAN|DALIL|TERJEMAHAN|KHULASAH|DOA|IKTIBAR|SYAFII|HANAFI|MALIKI|HANBALI|MUQARAN|TAMAT|SYARAHKALIMAH|HURAIAN|HURAIANTAMAT|TAMATSYARAHKALIMAH|FLOWER|GEOMETRIC|CLASSIC|KOTAK[A-Z]+)---[ \\t]*(?:\\r?\\n|$)","").replaceAll("(?m)^[ \\t]*---[ \\t]*(?:\\r?\\n|$)","").replace("\u2063","");
 }
 void selectLongReadingText(String key){selectLongReadingText(key,"");}
 void selectLongReadingText(String key,String anchor){
  String local=key==null?null:myNoteLocalText(key);
  selectLongReadingSource(local!=null?local:key==null?"":prefs.getString(key,""),anchor);
 }
 void selectLongReadingSource(String raw){selectLongReadingSource(raw,"");}
 void selectLongReadingSource(String raw,String anchor){
  // Hide decorative control markers in the continuous selection view and clipboard.
  String cleanText=cleanSelectableReadingText(raw.replaceAll("(?im)^---SYARAHKALIMAH---[ \\t]*$","Syarah Kalimah").replaceAll("(?im)^---HURAIAN---[ \\t]*$","Huraian"));
  ScrollView selectionScroll=new ScrollView(this);
  selectionScroll.setFillViewport(false);
  selectionScroll.setPadding(dp(12),dp(8),dp(12),dp(8));
  TextView selectable=text("",Math.max(12,new int[]{14,16,18,22}[Math.max(0,Math.min(3,prefs.getInt("reader_font_level",1)))]));
  selectable.setText(formattedReadingText(cleanText),TextView.BufferType.SPANNABLE);
  applySharedTextMetrics(selectable);
  selectable.setTextColor(0xff303c43);
  selectable.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
  selectable.setTextIsSelectable(true);
  selectable.setPadding(dp(8),dp(8),dp(8),dp(24));
  selectionScroll.addView(selectable,new ScrollView.LayoutParams(-1,-2));
  AlertDialog dialog=new AlertDialog.Builder(this)
   .setTitle("Pilih teks panjang")
   .setView(selectionScroll)
   .setNeutralButton("Salin semua",(d,w)->{
    android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("DinNote",selectable.getText().toString()));
    Toast.makeText(this,"Semua teks disalin",Toast.LENGTH_SHORT).show();
   })
   .setNegativeButton("Tutup",null).create();
  dialog.show();
  if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,(int)(getResources().getDisplayMetrics().heightPixels*0.82f));
  if(anchor!=null&&!anchor.isEmpty())selectable.post(()->{int at=selectable.getText().toString().indexOf(anchor);if(at>=0&&selectable.getText() instanceof android.text.Spannable){selectable.requestFocus();android.text.Selection.setSelection((android.text.Spannable)selectable.getText(),at,at+anchor.length());android.text.Layout layout=selectable.getLayout();if(layout!=null)selectionScroll.scrollTo(0,Math.max(0,layout.getLineTop(layout.getLineForOffset(at))-dp(24)));}});
 }
 boolean resumeNextReading=false;
 void resumeReading(String key){resumeNextReading=true;read(key);}
 void read(String key){
  try{if(key!=null&&prefs.contains(key)&&isLectureTemplate(prefs.getString(key,"")))prefs.edit().putInt("lecture_view_"+key,2).apply();readContentSafely(key);}
  catch(Exception failure){
   android.util.Log.e("DinNote","Reader failed for "+key,failure);
   showReaderRecovery(key,failure);
  }
 }
 void showReaderRecovery(String key,Exception failure){
  editor=null;titleEditor=null;readerScroll=null;selected=null;
  LinearLayout recovery=new LinearLayout(this);recovery.setOrientation(1);recovery.setPadding(dp(20),dp(24),dp(20),dp(16));
  setContentView(recovery);recovery.setBackgroundColor(0xfffafbf7);
  TextView heading=text("DinNote · Pemulihan Bacaan",20);heading.setTextColor(0xff176b47);recovery.addView(heading);
  TextView msg=text("Posting tidak dapat dipaparkan. Kandungan asal tidak dipadam. Sila buat backup sebelum mengubah data.",15);recovery.addView(msg);
  Button backup=new Button(this);backup.setText("Backup data");recovery.addView(backup);backup.setOnClickListener(v->startBackup());
  Button back=new Button(this);back.setText("Kembali ke halaman depan");recovery.addView(back);back.setOnClickListener(v->openHomeSafely());
  TextView details=text("Ralat: "+failure.getClass().getSimpleName()+": "+String.valueOf(failure.getMessage()),12);details.setTextIsSelectable(true);recovery.addView(details);
 }
 boolean isLectureTemplate(String source){return lectureHeadingPattern().matcher(source).find();}
 java.util.regex.Pattern lectureHeadingPattern(){return java.util.regex.Pattern.compile("(?m)^(?=\\u2063|(?:Muqaddimah|Pra Topik|Isi Pertama|Isi Kedua|Isi Ketiga|Pengajaran|Iktibar|Khulasah|Penutup)[ \\t]*$)\\u2063?(?:<b>)?(?:#{1,2}(?!#)[ \\t]*)?([^\\r\\n]+?)(?:</b>)?[ \\t]*$");}
 java.util.regex.Pattern lectureHeadingPattern(CharSequence source){
  if(!lectureHeadingPattern().matcher(source).find())return lectureHeadingPattern();
  return java.util.regex.Pattern.compile("(?m)^(?=\\u2063|[ \\t]*(?:<b>)?##(?!#)|(?:Muqaddimah|Pra Topik|Isi Pertama|Isi Kedua|Isi Ketiga|Pengajaran|Iktibar|Khulasah|Penutup)[ \\t]*$)[ \\t]*\\u2063?(?:<b>)?(?:#{1,2}(?!#)[ \\t]*)?(?:<b>)?([^\\r\\n]+?)(?:</b>)?[ \\t]*$");
 }
 void moveLectureSection(String key,int index,int delta){
  String raw=prefs.getString(key,"");java.util.regex.Matcher m=lectureHeadingPattern(raw).matcher(raw);ArrayList<Integer> starts=new ArrayList<>();while(m.find())starts.add(m.start());
  int other=index+delta;if(index<0||index>=starts.size()||other<0||other>=starts.size())return;
  int low=Math.min(index,other),high=low+1;int a=starts.get(low),b=starts.get(high),c=high+1<starts.size()?starts.get(high+1):raw.length();
  String first=raw.substring(a,b),second=raw.substring(b,c);if(!second.endsWith("\n"))second+="\n";
  String updated=raw.substring(0,a)+second+first+raw.substring(c);
  snapshotBeforeAutosave(key,raw,prefs.getString("title_"+key,""),prefs.getString("cat_"+key,"Tanpa kategori"));
  prefs.edit().putString(key,updated).putLong("updated_"+key,System.currentTimeMillis()).apply();
  try{readContentSafely(key);}catch(Exception failure){showReaderRecovery(key,failure);}
 }
 TextView copyLectureColumnText(TextView original,CharSequence value){
  TextView copy=text("",15);
  copy.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,original.getTextSize());
  copy.setTypeface(original.getTypeface());copy.setTextColor(original.getCurrentTextColor());
  copy.setText(value);copy.setTextDirection(original.getTextDirection());copy.setGravity(original.getGravity());
  copy.setTextAlignment(original.getTextAlignment());copy.setTextIsSelectable(true);
  copy.setIncludeFontPadding(original.getIncludeFontPadding());
  copy.setLineSpacing(original.getLineSpacingExtra(),original.getLineSpacingMultiplier());
  copy.setPadding(original.getPaddingLeft(),original.getPaddingTop(),original.getPaddingRight(),original.getPaddingBottom());
  if(original.getLayoutParams() instanceof LinearLayout.LayoutParams)
   copy.setLayoutParams(new LinearLayout.LayoutParams((LinearLayout.LayoutParams)original.getLayoutParams()));
  return copy;
 }
 void showLectureMindMap(String key,int size){switchLectureView(key,3);}
 void renderLectureMindMap(String key,int size){
  String raw=prefs.getString(key,"");ArrayList<String> names=new ArrayList<>();ArrayList<Integer> starts=new ArrayList<>(),ends=new ArrayList<>();
  java.util.regex.Matcher m=lectureHeadingPattern(raw).matcher(raw);while(m.find()){names.add(m.group(1));starts.add(m.start());ends.add(m.end());}
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(8),dp(4),dp(8),dp(3));
  TextView title=text(prefs.getString("title_"+key,"Peta Minda"),16);title.setGravity(Gravity.CENTER);title.setPadding(dp(6),dp(3),dp(6),dp(3));title.setBackground(homeGlossy(0,12));root.addView(title);
  LinearLayout columns=new LinearLayout(this);boolean wide=getResources().getConfiguration().screenWidthDp>=600;columns.setOrientation(wide?0:1);LinearLayout.LayoutParams columnsLp=new LinearLayout.LayoutParams(-1,0,1);columnsLp.topMargin=dp(4);columnsLp.bottomMargin=dp(4);root.addView(columns,columnsLp);
  ScrollView treeScroll=new ScrollView(this),contentScroll=new ScrollView(this);
  columns.addView(treeScroll,wide?new LinearLayout.LayoutParams(0,-1,0.8f):new LinearLayout.LayoutParams(-1,0,1));
  if(wide){View divider=new View(this);divider.setBackgroundColor(0xffc99a20);LinearLayout.LayoutParams line=new LinearLayout.LayoutParams(dp(1),-1);line.setMargins(dp(6),dp(5),dp(6),dp(5));columns.addView(divider,line);}
  columns.addView(contentScroll,wide?new LinearLayout.LayoutParams(0,-1,2):new LinearLayout.LayoutParams(-1,0,2));
  LinearLayout tree=new LinearLayout(this),detail=new LinearLayout(this);tree.setOrientation(1);detail.setOrientation(1);detail.setTag(0x7f0f7ffd,Boolean.TRUE);detail.setPadding(dp(8),dp(8),dp(8),dp(8));treeScroll.addView(tree);contentScroll.addView(detail);
  TextView hint=text("Pilih subtopik untuk membaca kandungan.",14);detail.addView(hint);
  final int[] zoom={size};final int[] chosen={-1};
  Runnable refresh=()->{if(chosen[0]<0)return;int i=chosen[0];detail.removeAllViews();TextView h=text(names.get(i),zoom[0]+2);h.setTextColor(0xff174d37);detail.addView(h);renderBoxReading(detail,raw.substring(ends.get(i),i+1<starts.size()?starts.get(i+1):raw.length()).trim(),zoom[0],key);contentScroll.post(()->contentScroll.scrollTo(0,0));};
  ArrayList<TextView> nodes=new ArrayList<>();
  for(int i=0;i<names.size();i++){final int index=i;View connector=new View(this);connector.setBackgroundColor(0xffb58b29);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(dp(2),dp(4));cp.gravity=Gravity.CENTER_HORIZONTAL;tree.addView(connector,cp);TextView node=text(names.get(i),13);node.setGravity(Gravity.CENTER);node.setTextColor(0xff174d37);node.setIncludeFontPadding(false);node.setPadding(dp(5),dp(3),dp(5),dp(3));node.setMinHeight(dp(26));node.setBackground(homeGlossy(0,9));tree.addView(node);nodes.add(node);node.setOnClickListener(v->{chosen[0]=index;for(TextView n:nodes){boolean active=n==node;n.setBackground(active?rounded(0xff176b47,0xffc99a20,9):homeGlossy(0,9));n.setTextColor(active?Color.WHITE:0xff174d37);}refresh.run();});}
  LinearLayout controls=new LinearLayout(this);root.addView(controls);for(String label:new String[]{"A−","A+","⇅"}){TextView b=text(label,14);b.setGravity(Gravity.CENTER);b.setBackground(homeGlossy(0,10));controls.addView(b,new LinearLayout.LayoutParams(0,dp(32),1));b.setContentDescription(label.equals("⇅")?"Lipat atau kembang subtopik":label);b.setOnClickListener(v->{if(label.equals("A−")){zoom[0]=Math.max(12,zoom[0]-1);refresh.run();}else if(label.equals("A+")){zoom[0]=Math.min(32,zoom[0]+1);refresh.run();}else treeScroll.setVisibility(treeScroll.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE);});}
  this.root.addView(root,new LinearLayout.LayoutParams(-1,0,1));
 }
 int lectureGroup(String name){
  for(String known:new String[]{"Muqaddimah","Maqasid Kuliah","Pra Topik","Ayat al-Quran","Hadis Nabawi","Kupasan Kalimah","Nukilan Ulama","Kalam Hikmah","Kisah Renungan","Kefaqihan","Perbahasan Hukum","Kaedah Fiqh","Realiti Semasa","Muhasabah","Persoalan Muhasabah","Tuntutan Amalan","Khulasah","Penutup","Penutup dan Doa"})if(known.equalsIgnoreCase(name.trim())){name=known;break;}
  switch(name){
   case "Muqaddimah":
   case "Maqasid Kuliah":
   case "Pra Topik": return 0;
   case "Ayat al-Quran":
   case "Hadis Nabawi":
   case "Kupasan Kalimah":
   case "Nukilan Ulama": return 1;
   case "Kalam Hikmah":
   case "Kisah Renungan": return 2;
   case "Kefaqihan":
   case "Perbahasan Hukum":
   case "Kaedah Fiqh":
   case "Realiti Semasa": return 3;
   case "Muhasabah":
   case "Persoalan Muhasabah":
   case "Tuntutan Amalan":
   case "Khulasah":
   case "Penutup":
   case "Penutup dan Doa": return 4;
   default:return -1;
  }
 }
 boolean groupedLecture(java.util.List<String> names){for(String n:names)if(n.equals("Maqasid Kuliah")||n.equals("Hadis Nabawi")||n.equals("Tuntutan Amalan"))return true;return false;}
 int lectureGroupColor(int g){return new int[]{0xff397e58,0xff5279ad,0xff98702f,0xff8963ad,0xff43877e}[g];}
 void lectureGroupLabel(LinearLayout parent,int g){
  LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER_VERTICAL);View stripe=new View(this);stripe.setBackgroundColor(lectureGroupColor(g));line.addView(stripe,new LinearLayout.LayoutParams(dp(2),dp(17)));TextView label=text(new String[]{"Pembukaan","Pengisian Ilmiah","Pendidikan Hati","Pengukuhan Ilmu","Penghayatan"}[g],13);label.setTextColor(lectureGroupColor(g));label.setPadding(dp(8),dp(5),0,dp(5));line.addView(label);parent.addView(line);
 }
 void copyLectureSectionToNote(String key,int index){
  String raw=prefs.getString(key,"");java.util.regex.Matcher m=lectureHeadingPattern(raw).matcher(raw);
  ArrayList<Integer> offsets=new ArrayList<>();while(m.find())offsets.add(m.start());
  if(index<0||index>=offsets.size())return;
  final String section=raw.substring(offsets.get(index),index+1<offsets.size()?offsets.get(index+1):raw.length());
  ArrayList<String> keys=new ArrayList<>();for(java.util.Map.Entry<String,?> e:prefs.getAll().entrySet()){String k=e.getKey();if(k.startsWith("n_")&&!k.equals(key)&&e.getValue() instanceof String&&!prefs.getBoolean("deleted_"+k,false)&&lectureHeadingPattern().matcher((String)e.getValue()).find())keys.add(k);}
  keys.sort((a,b)->prefs.getString("title_"+a,"").compareToIgnoreCase(prefs.getString("title_"+b,"")));
  if(keys.isEmpty()){Toast.makeText(this,"Tiada nota kuliah lain",Toast.LENGTH_SHORT).show();return;}
  String[] labels=new String[keys.size()];for(int i=0;i<keys.size();i++)labels[i]=prefs.getString("title_"+keys.get(i),"Tanpa tajuk");
  new AlertDialog.Builder(this).setTitle("Salin subtopik ke nota").setItems(labels,(d,i)->{
   String dest=keys.get(i);
    if(prefs.getBoolean("deleted_"+dest,false)||!prefs.contains(dest))return;
    String before=prefs.getString(dest,"");snapshotBeforeAutosave(dest,before,prefs.getString("title_"+dest,""),prefs.getString("cat_"+dest,"Tanpa kategori"));
    prefs.edit().putString(dest,before+(before.endsWith("\n")?"\n":"\n\n")+section).putLong("updated_"+dest,System.currentTimeMillis()).apply();
    Toast.makeText(this,"Subtopik disalin",Toast.LENGTH_SHORT).show();
    maktabah=false;read(dest);
  }).setNegativeButton("Batal",null).show();
 }
 void changeLectureSection(String key,int index,String added){
  String raw=prefs.getString(key,"");java.util.regex.Matcher m=lectureHeadingPattern(raw).matcher(raw);ArrayList<Integer> offsets=new ArrayList<>();while(m.find())offsets.add(m.start());if(index<0||index>=offsets.size())return;int start=offsets.get(index),end=index+1<offsets.size()?offsets.get(index+1):raw.length();String updated=added==null?raw.substring(0,start)+raw.substring(end):raw.substring(0,end)+(end>0&&raw.charAt(end-1)!='\n'?"\n":"")+"\u2063#"+added+"\n\n\n"+raw.substring(end);snapshotBeforeAutosave(key,raw,prefs.getString("title_"+key,""),prefs.getString("cat_"+key,"Tanpa kategori"));prefs.edit().putString(key,updated).putLong("updated_"+key,System.currentTimeMillis()).apply();try{readContentSafely(key);}catch(Exception failure){showReaderRecovery(key,failure);}
 }
 void renderLectureTemplate(LinearLayout body,String source,int size,String key){
  java.util.regex.Matcher m=lectureHeadingPattern(source).matcher(source);
  ArrayList<String> names=new ArrayList<>();ArrayList<Integer> starts=new ArrayList<>();ArrayList<Integer> ends=new ArrayList<>();
  while(m.find()){names.add(m.group(1));starts.add(m.start());ends.add(m.end());}
  if(starts.isEmpty())return;
  if(prefs.getInt("lecture_view_"+key,0)!=2&&starts.get(0)>0){TextView prefix=text("",size);prefix.setText(mixedReaderDirection(readerLabelText(source.substring(0,starts.get(0)))));prefix.setTextColor(0xff303c43);prefix.setGravity(Gravity.TOP);prefix.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);prefix.setTextIsSelectable(true);prefix.setPadding(dp(4),dp(3),dp(4),dp(6));applySharedTextMetrics(prefix);collectionSelection(prefix,key);body.addView(prefix); }
  ArrayList<View> panels=new ArrayList<>();ArrayList<TextView> headers=new ArrayList<>();
  int mode=prefs.getInt("lecture_view_"+key,0);

  if(mode==2){
   if(VOCABULARY_HEADING.matcher(source).find()){
    // Preserve the author's blank lines around vocabulary sections in finished mode.
    StringBuilder preserved=new StringBuilder(source);
    for(int i=starts.size()-1;i>=0;i--)preserved.replace(starts.get(i),ends.get(i),"##"+names.get(i).trim());
    renderBoxReading(body,preserved.toString(),size,key);return;
   }
   StringBuilder combined=new StringBuilder(source.substring(0,starts.get(0)).trim());
   for(int i=0;i<starts.size();i++){
    String content=source.substring(ends.get(i),i+1<starts.size()?starts.get(i+1):source.length()).trim();
    if(content.isEmpty())continue;
    if(combined.length()>0)combined.append("\n\n");
    combined.append("##<b>").append(names.get(i).trim()).append("</b>\n").append(content);
   }
   renderBoxReading(body,combined.toString(),size,key);
   return;
  }
  final Runnable[] finishActive={null};
  ArrayList<String> groupNames=new ArrayList<>(java.util.Arrays.asList("Pembukaan","Pengisian Ilmiah","Pendidikan Hati","Pengukuhan Ilmu","Penghayatan")); boolean categorized=groupedLecture(names)||prefs.getBoolean("custom_groups_"+key,false);boolean grouped=true;int previousGroup=-1;LinearLayout groupBody=body;final boolean[] manage={false};ArrayList<View> management=new ArrayList<>();if(grouped){TextView manageButton=text("☷  Urus subtopik",12);manageButton.setTextColor(0xff397e58);body.addView(manageButton);TextView saveTemplate=text("◇ Simpan Sebagai Template",12);saveTemplate.setTextColor(0xff397e58);body.addView(saveTemplate);management.add(saveTemplate);saveTemplate.setVisibility(View.GONE);saveTemplate.setOnClickListener(v->{if(finishActive[0]!=null)finishActive[0].run();saveLectureTemplate(key,new ArrayList<>(names));});TextView addCategory=text("＋ Tambah Kategori",12);addCategory.setTextColor(0xff397e58);body.addView(addCategory);management.add(addCategory);addCategory.setVisibility(View.GONE);addCategory.setOnClickListener(v->{if(finishActive[0]!=null)finishActive[0].run();LinearLayout fields=new LinearLayout(this);fields.setOrientation(1);EditText category=new EditText(this);category.setHint("Nama kategori");category.setSingleLine(true);fields.addView(category);EditText topic=new EditText(this);topic.setHint("Nama subtopik pertama");topic.setSingleLine(true);fields.addView(topic);new AlertDialog.Builder(this).setTitle("Tambah Kategori").setView(fields).setNegativeButton("Batal",null).setPositiveButton("Tambah",(d,w)->{String cat=category.getText().toString().trim(),sub=topic.getText().toString().trim();if(cat.isEmpty()||sub.isEmpty()||names.contains(sub)){Toast.makeText(this,"Isi nama kategori dan subtopik baharu",Toast.LENGTH_SHORT).show();return;}prefs.edit().putBoolean("custom_groups_"+key,true).putString("lecture_group_"+key+"_"+sub,cat).apply();changeLectureSection(key,names.size()-1,sub);}).show();});manageButton.setOnClickListener(v->{manage[0]=!manage[0];for(View control:management)control.setVisibility(manage[0]?View.VISIBLE:View.GONE);});}
  for(int i=0;i<names.size();i++){
   int sectionGroup=categorized?lectureGroup(names.get(i)):-1;
   String customGroup=prefs.getString("lecture_group_"+key+"_"+names.get(i),"");if(grouped&&!customGroup.isEmpty()){if(!groupNames.contains(customGroup))groupNames.add(customGroup);sectionGroup=groupNames.indexOf(customGroup);}
   if(categorized&&sectionGroup<0)sectionGroup=previousGroup>=0?previousGroup:0;
   if(grouped&&sectionGroup!=previousGroup||grouped&&i==0){groupBody=body;if(sectionGroup>=0){LinearLayout band=new LinearLayout(this);band.setGravity(Gravity.TOP);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2);bp.setMargins(0,dp(6),0,dp(6));body.addView(band,bp);View stripe=new View(this);stripe.setBackground(rounded(lectureGroupColor(sectionGroup%5),lectureGroupColor(sectionGroup%5),3));band.addView(stripe,new LinearLayout.LayoutParams(dp(3),-1));groupBody=new LinearLayout(this);groupBody.setOrientation(1);groupBody.setPadding(dp(8),0,0,0);band.addView(groupBody,new LinearLayout.LayoutParams(0,-2,1));TextView label=text(groupNames.get(sectionGroup),13);label.setTextColor(lectureGroupColor(sectionGroup%5));groupBody.addView(label);}}
   previousGroup=sectionGroup;
   String value=source.substring(ends.get(i),i+1<starts.size()?starts.get(i+1):source.length()).trim();
   if(value.isEmpty()&&mode==2)continue;
   final String name=names.get(i);
   LinearLayout group=new LinearLayout(this);group.setOrientation(1);
   if(grouped){groupBody.addView(group,new LinearLayout.LayoutParams(-1,-2));}else if(mode!=2){group.setBackground(rounded(0xfffffefd,0xffdce5df,8));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(sectionGroup>=0?2:3),0,dp(sectionGroup>=0?2:3));body.addView(group,lp);}else body.addView(group);
   TextView h=text("",Math.max(18,size));h.setText(formattedReadingText(name));h.setTextColor(0xff216e4e);h.setTypeface(android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL));h.setPadding(dp(12),dp(6),dp(12),dp(4));h.setMinHeight(dp(36));if(grouped){h.setTextColor(0xff303633);h.setTypeface(android.graphics.Typeface.DEFAULT);h.setTextSize(Math.max(14,size-1));h.setPadding(dp(10),dp(4),dp(10),dp(4));h.setMinHeight(dp(34));}LinearLayout headerRow=new LinearLayout(this);headerRow.setGravity(Gravity.CENTER_VERTICAL);group.addView(headerRow);TextView arrow=text(mode==1?"▾":(grouped?"›":"▾"),14);arrow.setTextColor(0xff216e4e);arrow.setPadding(dp(8),0,dp(12),0);final int moveIndex=i;if(grouped)headerRow.addView(arrow);headerRow.addView(h,new LinearLayout.LayoutParams(0,-2,1));
   for(int direction:new int[]{-1,1}){
    final int delta=direction;TextView move=text(delta<0?"↑":"↓",14);move.setGravity(Gravity.CENTER);move.setTextColor(0xff216e4e);headerRow.addView(move,new LinearLayout.LayoutParams(dp(26),dp(36)));if(grouped){management.add(move);move.setVisibility(View.GONE);}move.setEnabled(moveIndex+delta>=0&&moveIndex+delta<names.size());move.setAlpha(move.isEnabled()?1f:0.3f);move.setContentDescription(delta<0?"Pindah ke atas":"Pindah ke bawah");move.setOnClickListener(v->{if(finishActive[0]!=null)finishActive[0].run();moveLectureSection(key,moveIndex,delta);});
   }
   if(!grouped)headerRow.addView(arrow);else{for(String symbol:new String[]{"+","⧉","×"}){TextView control=text(symbol,14);control.setGravity(Gravity.CENTER);control.setTextColor(0xff397e58);headerRow.addView(control,new LinearLayout.LayoutParams(dp(26),dp(36)));management.add(control);control.setVisibility(View.GONE);control.setContentDescription(symbol.equals("+")?"Tambah subtopik":symbol.equals("⧉")?"Salin subtopik ke nota lain":"Buang subtopik");control.setOnClickListener(v->{if(finishActive[0]!=null)finishActive[0].run();if(symbol.equals("⧉")){copyLectureSectionToNote(key,moveIndex);return;}if(symbol.equals("+")){EditText input=new EditText(this);input.setSingleLine(true);new AlertDialog.Builder(this).setTitle("Tambah subtopik selepas "+name).setView(input).setNegativeButton("Batal",null).setPositiveButton("Tambah",(d,w)->{String title=input.getText().toString().trim();if(!title.isEmpty()){if(names.contains(title)){Toast.makeText(this,"Subtopik sudah wujud",Toast.LENGTH_SHORT).show();return;}String category=prefs.getString("lecture_group_"+key+"_"+name,"");if(category.isEmpty()){int g=lectureGroup(name);if(g>=0&&g<groupNames.size())category=groupNames.get(g);}prefs.edit().putString("lecture_group_"+key+"_"+title,category).apply();changeLectureSection(key,moveIndex,title);}}).show();}else new AlertDialog.Builder(this).setTitle("Buang "+name+"?").setMessage("Kandungan subtopik ini juga akan dibuang.").setNegativeButton("Batal",null).setPositiveButton("Buang",(d,w)->changeLectureSection(key,moveIndex,null)).show();});}}
   final boolean[] sectionFilled={lectureSectionHasContent(value)};
   View sectionStatus=new View(this){
    final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    @Override protected void onDraw(android.graphics.Canvas canvas){
     super.onDraw(canvas);
     float cx=getWidth()/2f,cy=getHeight()/2f,radius=Math.min(cx,cy)*0.82f;
     paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setStrokeWidth(Math.max(1f,getResources().getDisplayMetrics().density*0.9f));
     paint.setColor(sectionFilled[0]?0xff34845f:0xffb9bdb8);
     canvas.drawCircle(cx,cy,radius,paint);
     if(sectionFilled[0]){paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);canvas.drawLine(cx-radius*0.48f,cy,cx-radius*0.12f,cy+radius*0.34f,paint);canvas.drawLine(cx-radius*0.12f,cy+radius*0.34f,cx+radius*0.5f,cy-radius*0.38f,paint);}
    }
   };
   sectionStatus.setContentDescription(sectionFilled[0]?"Ada isi":"Belum diisi");
   LinearLayout.LayoutParams statusParams=new LinearLayout.LayoutParams(dp(12),dp(12));statusParams.setMargins(dp(4),0,dp(8),0);headerRow.addView(sectionStatus,statusParams);
   LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(8),0,dp(8),dp(6));group.addView(panel);
   if(value.isEmpty()){
    TextView empty=text("Tiada kandungan",Math.max(13,size-2));empty.setTextColor(0xff718078);empty.setPadding(dp(4),dp(8),dp(4),dp(8));panel.addView(empty);
   }else renderBoxReading(panel,value,size,key);
   final int sectionIndex=i;
   TextView quick=text("✎  Edit pantas",13);quick.setTextColor(0xff216e4e);quick.setPadding(dp(4),dp(8),dp(4),dp(4));panel.addView(quick);
   quick.setOnClickListener(v->{
    if(finishActive[0]!=null)finishActive[0].run();
    for(int j=0;j<panels.size();j++){
     if(panels.get(j)==panel)continue;
     panels.get(j).setVisibility(View.GONE);
     headers.get(j).setText("▾");
    }
    panel.setVisibility(View.VISIBLE);
    arrow.setText("▴");
    String raw=prefs.getString(key,"");
    java.util.regex.Matcher matcher=lectureHeadingPattern(raw).matcher(raw);
    ArrayList<Integer> ss=new ArrayList<>(),ee=new ArrayList<>();
    while(matcher.find()){ss.add(matcher.start());ee.add(matcher.end());}
    if(sectionIndex>=ee.size())return;
    int start=ee.get(sectionIndex),end=sectionIndex+1<ss.size()?ss.get(sectionIndex+1):raw.length();
    EditText input=new EditText(this);collectionSelection(input,key);input.setTextSize(size);input.setGravity(Gravity.TOP);input.setMinLines(3);
    input.setText(formattedReadingText(raw.substring(start,end).trim()));
    panel.removeAllViews();panel.addView(input);
    input.setTypeface(android.graphics.Typeface.create("sans-serif",android.graphics.Typeface.NORMAL));
    refreshEditorBoxes(input.getText());
    final String[] expected={raw};
    final int[] boundary={end};
    final String[] last={encodeLectureEditable(input.getText())};
    final boolean[] backedUp={false};
    Runnable persist=()->{
     String edited=encodeLectureEditable(input.getText());
     if(edited.equals(last[0]))return;
     if(!expected[0].equals(prefs.getString(key,""))){Toast.makeText(this,"Nota telah berubah. Buka semula.",Toast.LENGTH_SHORT).show();return;}
     String replacement="\n"+edited+"\n";
     String updated=expected[0].substring(0,start)+replacement+expected[0].substring(boundary[0]);
     if(!backedUp[0]){
      snapshotBeforeAutosave(key,raw,prefs.getString("title_"+key,""),prefs.getString("cat_"+key,"Tanpa kategori"));backedUp[0]=true;
     }
     prefs.edit().putString(key,updated).putLong("updated_"+key,System.currentTimeMillis()).apply();
     expected[0]=updated;boundary[0]=start+replacement.length();last[0]=edited;
     sectionFilled[0]=lectureSectionHasContent(edited);sectionStatus.setContentDescription(sectionFilled[0]?"Ada isi":"Belum diisi");sectionStatus.invalidate();
    };
    input.addTextChangedListener(new TextWatcher(){
     public void beforeTextChanged(CharSequence t,int st,int c,int after){}
     public void onTextChanged(CharSequence t,int st,int before,int c){}
     public void afterTextChanged(Editable e){
      persist.run();
      if(android.view.inputmethod.BaseInputConnection.getComposingSpanStart(e)<0)refreshEditorBoxes(e);
     }
    });
    Runnable finish=()->{
     persist.run();finishActive[0]=null;
     panel.removeAllViews();renderBoxReading(panel,encodeLectureEditable(input.getText()),size,key);panel.addView(quick);
     panel.setVisibility(View.GONE);arrow.setText(grouped?"›":"▾");
    };
    finishActive[0]=finish;
    input.requestFocus();
   });
   panels.add(panel);headers.add(arrow);
   panel.setVisibility(mode==0?View.GONE:View.VISIBLE);
   if(mode!=2)headerRow.setOnClickListener(v->{boolean open=panel.getVisibility()!=View.VISIBLE;if(finishActive[0]!=null)finishActive[0].run();panel.setVisibility(open?View.VISIBLE:View.GONE);arrow.setText(open?"▾":(grouped?"›":"▾"));});
  }
 }
 boolean lectureSectionHasContent(String value){
  if(value==null)return false;
  for(int i=0;i<value.length();){int cp=value.codePointAt(i);i+=Character.charCount(cp);if(!Character.isWhitespace(cp)&&!Character.isSpaceChar(cp)&&Character.getType(cp)!=Character.FORMAT)return true;}
  return false;
 }
 void readContentSafely(String key){
  collectionSource=key;
  if(isMatanBook(key)){openMatanLastRead(key);return;}
  if(isTafsirBook(key)){showTafsirIndex(key);return;}
  final boolean restoreReading=resumeNextReading||(key!=null&&key.equals(selected)&&readerScroll!=null&&editor==null);resumeNextReading=false;
  if("m_qurtubi_fatihah_1".equals(key))appendQurtubiLecture();
  if(key!=null&&prefs.contains("pdf_original_"+key)){showOriginalPdf(key);return;}
  stopAutoReading();
  // Use the actual DinNote window width: Fold6 split-screen may be narrower than the display.
  int windowWidthPx=root!=null&&root.getWidth()>0?root.getWidth():getWindow().getDecorView().getWidth();
  final int availableReaderWidthDp=windowWidthPx>0?Math.round(windowWidthPx/getResources().getDisplayMetrics().density):getResources().getConfiguration().screenWidthDp;
  readerBuiltWidthPx=windowWidthPx;
  if(key==null||!prefs.contains(key)){
   selected=null;readerScroll=null;editor=null;titleEditor=null;
   Toast.makeText(this,"Nota atau kitab tidak ditemui",Toast.LENGTH_LONG).show();
   if(sectionOpen)notesPage();else home();
   return;
  }
  readerScroll=null;
  lectureBackReveal=null;
  editor=null;titleEditor=null;saveIndicator=null;selected=key;prefs.edit().putLong("viewed_"+key,System.currentTimeMillis()).putString(key.startsWith("m_")?"reading_last_m":"reading_last_n",key).apply();cleanBase();
  LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(5),dp(1),dp(5),dp(1));bar.setBackground(rounded(0xfffffefd,0xffcbd8cf,9));bar.setTag("reader_toolbar");bar.setBaselineAligned(false);root.addView(bar);
  
  boolean cleanReading=prefs.getBoolean("reader_clean_mode",false);
  if(cleanReading)enableLectureZoom(key);
  final ArrayList<View> lecturePanels=new ArrayList<>();
  final ArrayList<TextView> lectureArrows=new ArrayList<>();
  final ArrayList<View> lectureHeadings=new ArrayList<>();
  final ArrayList<CharSequence> lectureTitles=new ArrayList<>();

  Button readerBack=action("‹",bar,()->{
   if(cleanReading){saveReaderPosition(key);prefs.edit().putBoolean("reader_clean_mode",false).apply();read(key);}
   else returnFromReader();
  });
  readerBack.setContentDescription(cleanReading?"Keluar mod kuliah":(key.startsWith("m_")?"Kembali ke senarai kitab":"Kembali ke senarai nota"));
  TextView spacer=text("",12);bar.addView(spacer,new LinearLayout.LayoutParams(0,1,1));
  if(cleanReading){
   // The Back control is placed as an overlay on the reading surface below.
   root.removeView(bar);
   // Lecture mode: the normal back control is the only visible toolbar action.
   // Keep the same ScrollView and its touch scrolling, including Fold6 reflow.
   if(root.getChildCount()>0)root.getChildAt(0).setVisibility(View.GONE);
   restartScreenTimer();
   if(android.os.Build.VERSION.SDK_INT>=30){
    android.view.WindowInsetsController controller=getWindow().getInsetsController();
    if(controller!=null)controller.hide(android.view.WindowInsets.Type.statusBars()|android.view.WindowInsets.Type.navigationBars());
   }else getWindow().getDecorView().setSystemUiVisibility(5894);
  }else restartScreenTimer();
  if(!cleanReading){
  if(availableReaderWidthDp<500||!prefs.getBoolean("reader_swipe_mode",false)){
   final Button[] autoButton={null};
   final boolean[] autoRunning={false};
   final float[] remainder={0f};
   final long[] lastFrame={0L};
   final ScrollView[] autoTarget={null};
   final Runnable[] autoTick={null};
   autoTick[0]=()->{
    ScrollView target=autoTarget[0];
    if(!autoRunning[0]||target==null||target!=readerScroll||!target.isAttachedToWindow()||!autoButton[0].isAttachedToWindow()||!key.equals(selected)||target.getChildCount()==0){autoRunning[0]=false;autoButton[0].setText("▷");return;}
    long now=android.os.SystemClock.uptimeMillis();
    if(autoReadingTouchTarget==target||tapAutoPaused){lastFrame[0]=now;target.postDelayed(autoTick[0],16);return;}
    float elapsed=Math.min(100L,Math.max(0L,now-lastFrame[0]))/1000f;lastFrame[0]=now;
    float speed=Math.max(6,Math.min(100,prefs.getInt("reader_auto_speed",6)))*getResources().getDisplayMetrics().density;
    remainder[0]+=elapsed*speed;
    int step=(int)remainder[0];remainder[0]-=step;
    if(step>0){int before=target.getScrollY();target.scrollBy(0,step);if(target.getScrollY()==before){if(tapAutoTarget==target){tapAutoTarget=null;tapAutoButton=null;tapAutoPaused=false;}autoRunning[0]=false;autoButton[0].setText("▷");return;}}
    target.postDelayed(autoTick[0],16);
   };
   autoButton[0]=action("▷",bar,()->{
    if(autoRunning[0]){if(tapAutoPaused){tapAutoPaused=false;autoButton[0].setText("Ⅱ");return;}tapAutoTarget=null;tapAutoButton=null;autoRunning[0]=false;if(autoTarget[0]!=null)autoTarget[0].removeCallbacks(autoTick[0]);autoButton[0].setText("▷");return;}
    if(readerScroll==null)return;stopAutoReading();autoTarget[0]=readerScroll;tapAutoTarget=readerScroll;tapAutoButton=autoButton[0];autoRunning[0]=true;remainder[0]=0;lastFrame[0]=android.os.SystemClock.uptimeMillis();autoButton[0].setText("Ⅱ");readerScroll.post(autoTick[0]);
   });
   autoButton[0].setContentDescription("Auto Scroll — tekan lama untuk kelajuan");autoButton[0].setMinWidth(dp(30));autoButton[0].setMinimumWidth(dp(30));autoButton[0].setPadding(dp(3),0,dp(3),0);
   autoButton[0].setOnLongClickListener(v->{
    LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(20),dp(12),dp(20),dp(12));
    TextView value=text("",14);panel.addView(value);SeekBar speedBar=new SeekBar(this);speedBar.setMax(94);speedBar.setProgress(Math.max(0,Math.min(94,prefs.getInt("reader_auto_speed",6)-6)));value.setText((speedBar.getProgress()+6)+" dp/s");panel.addView(speedBar);
    speedBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int p,boolean user){value.setText((p+6)+" dp/s");prefs.edit().putInt("reader_auto_speed",p+6).apply();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});
    new AlertDialog.Builder(this).setTitle("Kelajuan Auto Scroll").setView(panel).setPositiveButton("Selesai",null).show();return true;
   });

  }
  Button selectTextButton=action("▤",bar,()->selectLongReadingText(key));
  selectTextButton.setContentDescription("Pilih dan salin teks merentasi perenggan");
  Button cleanToggle=action(cleanReading?"▣":"▢",bar,()->{saveReaderPosition(key);prefs.edit().putBoolean("reader_clean_mode",true).apply();read(key);});
  cleanToggle.setContentDescription("Aktifkan mod kuliah skrin penuh");
  } // End normal reading toolbar; lecture mode retains Back only.
  if(!cleanReading){
  
  if(isLectureTemplate(selectedReadingText(key))){
   Button lectureMode=action("☷",bar,()->new AlertDialog.Builder(this).setTitle("Paparan Nota Kuliah").setItems(new String[]{"Collapse All","Expand All","Normal View"},(d,i)->{prefs.edit().putInt("lecture_view_"+key,i).apply();try{readContentSafely(key);}catch(Exception failure){showReaderRecovery(key,failure);}}).show());
   lectureMode.setContentDescription("Paparan Nota Kuliah");
  }
  Button readerFont=action("Aa",bar,()->showReaderSettings(key));readerFont.setContentDescription("Ubah saiz tulisan Nota dan Maktabah");
  Button bgShortcut=action("◉",bar,()->choosePostingBackground(key));bgShortcut.setTextSize(21);bgShortcut.setContentDescription("Pilihan warna background");
  Button bookmarkButton=action("♧",bar,()->{int pos=prefs.getInt("reading_scroll_"+key,0);new AlertDialog.Builder(this).setTitle("Penanda bacaan").setMessage("Kedudukan terakhir: "+pos+" px").setPositiveButton("Simpan penanda",(d,w)->{prefs.edit().putInt("bookmark_scroll_"+key,prefs.getInt("reading_scroll_"+key,0)).apply();Toast.makeText(this,"Penanda disimpan",Toast.LENGTH_SHORT).show();}).setNeutralButton("Pergi ke penanda",(d,w)->{int target=prefs.getInt("bookmark_scroll_"+key,-1);if(target>=0){read(key);root.post(()->{ScrollView currentScroll=(ScrollView)root.getChildAt(root.getChildCount()-2);currentScroll.post(()->currentScroll.scrollTo(0,target));});}else Toast.makeText(this,"Tiada penanda",Toast.LENGTH_SHORT).show();}).setNegativeButton("Tutup",null).show();});bookmarkButton.setContentDescription("Penanda bacaan");Button readerEdit=action("✎",bar,()->{});readerEdit.setOnClickListener(v->{if(!readerEdit.isEnabled())return;readerEdit.setEnabled(false);readerEdit.setText("…");readerEdit.setContentDescription("Sedang membuka editor");readerEdit.postDelayed(()->{if(!readerEdit.isAttachedToWindow())return;try{edit(key);}finally{readerEdit.setEnabled(true);readerEdit.setText("✎");}},100);});readerEdit.setContentDescription(key.startsWith("m_")?"Sunting kandungan kitab":"Sunting kandungan nota");
  boolean compactReaderToolbar=availableReaderWidthDp<500;
  if(compactReaderToolbar){bookmarkButton.setText("⋮");bookmarkButton.setContentDescription("Menu tindakan Nota dan Maktabah, termasuk Salin Semua Teks");bookmarkButton.setOnClickListener(v->showReaderActions(key,true));bookmarkButton.setOnLongClickListener(v->{new AlertDialog.Builder(this).setTitle("Penanda bacaan").setItems(new String[]{"Simpan penanda","Pergi ke penanda"},(d,which)->{if(which==0){prefs.edit().putInt("bookmark_scroll_"+key,prefs.getInt("reading_scroll_"+key,0)).apply();Toast.makeText(this,"Penanda disimpan",Toast.LENGTH_SHORT).show();}else{int target=prefs.getInt("bookmark_scroll_"+key,-1);if(target>=0&&readerScroll!=null)readerScroll.post(()->readerScroll.scrollTo(0,target));else Toast.makeText(this,"Tiada penanda",Toast.LENGTH_SHORT).show();}}).show();return true;});}

  if(!compactReaderToolbar){
  Button swipeMode=action(prefs.getBoolean("reader_swipe_mode",false)?"⇆ ✓":"⇆",bar,()->{boolean next=!prefs.getBoolean("reader_swipe_mode",false);prefs.edit().putBoolean("reader_swipe_mode",next).apply();read(key);});swipeMode.setContentDescription("Mod swipe halaman untuk skrin terbuka; ulang baris akhir halaman sebelumnya");
  if(availableReaderWidthDp>=500){
   Button verticalScroll=action(prefs.getBoolean("reader_swipe_mode",false)?"↕":"↕ ✓",bar,()->{
    prefs.edit().putBoolean("reader_swipe_mode",false).apply();
    read(key);
   });
   verticalScroll.setContentDescription("Mod skrol menegak untuk Fold6 dibuka: baca dua kolum dengan skrol atas bawah");
   verticalScroll.setTextColor(0xff216e4e);
  }
  }
  if(!compactReaderToolbar){
  Button layoutButton=action("▥",bar,()->{boolean now=prefs.getBoolean("reader_two_columns",availableReaderWidthDp>=600);prefs.edit().putBoolean("reader_two_columns",!now).apply();read(key);});layoutButton.setContentDescription("Tukar paparan satu atau dua kolum");layoutButton.setTextColor(0xff216e4e); Button readerOptions=action("⋮",bar,()->showReaderActions(key,compactReaderToolbar));readerOptions.setContentDescription(key.startsWith("m_")?"Menu tindakan kitab":"Menu tindakan nota");
  }
  }
  if(isLectureTemplate(selectedReadingText(key))&&prefs.getInt("lecture_view_"+key,0)==3){prefs.edit().putInt("lecture_view_"+key,0).apply();}
  // Page-by-page reader for long Nota and Maktabah content.
  if(selectedReadingText(key).length()>=100 && availableReaderWidthDp>=500 && prefs.getBoolean("reader_swipe_mode",false) && (!isLectureTemplate(selectedReadingText(key)) || prefs.getInt("lecture_view_"+key,0)==2)){ // Optional unfolded swipe reader.
   try{showPagedReader(key);return;}
   catch(RuntimeException problem){
    android.util.Log.e("DinNote","Paged reader failed; using safe scrolling",problem);
    // Do not recursively call read(): that can overflow the stack and close the app.
    prefs.edit().putBoolean("reader_safe_scroll_"+key,true).apply();
    cleanBase();
   }
  }
  String heading=prefs.getString("title_"+key,"");
  String readingCategory=prefs.getString("cat_"+key,"Tanpa kategori");
  if(readingCategory.trim().isEmpty())readingCategory="Tanpa kategori";
  String fullReadingText=selectedReadingText(key);
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
  readerScroll=scroll;
  LinearLayout body=new LinearLayout(this);body.setOrientation(1);
  int paperColor=0xfffffefd;boolean bgEnabled=prefs.getBoolean("posting_background",true);if(bgEnabled){// Anchor both Nota and Maktabah gradients to the visible viewport.
   scroll.setBackground(postingToneDrawable(12));body.setBackgroundColor(Color.TRANSPARENT);
  }else {scroll.setBackground(readerPaperDrawable(paperColor,12));body.setBackgroundColor(Color.TRANSPARENT);}
  body.setPadding(dp(8),dp(2),dp(8),dp(8));body.setClipChildren(true);body.setClipToPadding(true);
  LinearLayout.LayoutParams readingFrame=new LinearLayout.LayoutParams(-1,-2);
  readingFrame.setMargins(dp(4),dp(4),dp(4),dp(2));scroll.addView(body,readingFrame);
  LinearLayout metaRow=new LinearLayout(this);metaRow.setOrientation(LinearLayout.HORIZONTAL);
  metaRow.setGravity(Gravity.CENTER_VERTICAL);metaRow.setPadding(dp(16),dp(1),dp(16),dp(4));
  TextView sectionLabel=text(key.startsWith("m_")?"▤  Maktabah":"✎  Nota",12);
  sectionLabel.setTextColor(0xff5b7077);sectionLabel.setSingleLine(true);
  sectionLabel.setIncludeFontPadding(false);
  metaRow.addView(sectionLabel,new LinearLayout.LayoutParams(0,-2,1));
  TextView categoryLine=text("⌑  "+readingCategory,12);
  categoryLine.setTextColor(0xff73838a);categoryLine.setSingleLine(true);
  categoryLine.setEllipsize(android.text.TextUtils.TruncateAt.END);
  categoryLine.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
  categoryLine.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_END);
  categoryLine.setIncludeFontPadding(false);
  metaRow.addView(categoryLine,new LinearLayout.LayoutParams(0,-2,1));
  // Lift the two metadata labels visibly without changing the title or reading boxes.
  sectionLabel.setTranslationY(-dp(7));
  categoryLine.setTranslationY(-dp(7));

  TextView title=text(heading,20);title.setMaxLines(Integer.MAX_VALUE);
  // Preserve complete long titles, including multi-line Arabic, without clipping.
  title.setEllipsize(null);title.setLineSpacing(dp(2),1.05f);
  // Minimal heading with inset divider and three centered diamonds.
  title.setBackgroundColor(Color.TRANSPARENT);
  title.setTextColor(0xff344054);title.setTypeface(null,android.graphics.Typeface.BOLD);
  title.setPadding(dp(10),dp(5),dp(10),dp(5));
  title.setGravity(Gravity.CENTER);title.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);title.setTextIsSelectable(true);
  title.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);title.setIncludeFontPadding(true);
  LinearLayout deferredLectureTitle=null;
  if(!cleanReading&&!heading.isEmpty()){
   LinearLayout titleRow=new LinearLayout(this){
    final android.graphics.Paint titleRulePaint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    @Override protected void dispatchDraw(android.graphics.Canvas canvas){
     super.dispatchDraw(canvas);
     drawTitleDiamonds(canvas,titleRulePaint,getPaddingLeft(),getWidth()-getPaddingRight(),getHeight()-6*getResources().getDisplayMetrics().density);
    }
   };titleRow.setOrientation(LinearLayout.HORIZONTAL);
   titleRow.setGravity(Gravity.CENTER_VERTICAL);
   titleRow.setPadding(dp(12),dp(3),dp(8),dp(12));
   titleRow.addView(title,new LinearLayout.LayoutParams(0,-2,1));
   if(isLectureTemplate(fullReadingText)&&!fullReadingText.contains(" || ")){deferredLectureTitle=titleRow;titleRow.setPadding(dp(12),0,dp(8),dp(12));title.setPadding(dp(12),dp(2),dp(8),dp(2));}else body.addView(titleRow);
  }
  String firstReadingLine=fullReadingText.split("\\R",2)[0].trim();
  if(!cleanReading&&firstReadingLine.matches("(?i)^(bab|الفصل|باب)\\b.*")&&firstReadingLine.length()<110){
   TextView chapterLabel=text(firstReadingLine,16);
   chapterLabel.setTextColor(0xff566a70);chapterLabel.setTypeface(null,android.graphics.Typeface.BOLD);
   chapterLabel.setPadding(dp(20),dp(8),dp(20),dp(8));body.addView(chapterLabel);
  }
  int fontLevel=Math.max(0,Math.min(3,prefs.getInt("reader_font_level",1)));
  int[] readingSizes=new int[]{14,16,18,22}; // Match editor for both Nota and Maktabah.
  TextView content=text("",readingSizes[fontLevel]);content.setText(mixedReaderDirection(readerLabelText(fullReadingText)));boolean containsArabic=java.util.regex.Pattern.compile("[\\u0600-\\u06FF]").matcher(fullReadingText).find();
  content.setTextColor(0xff303c43);content.setGravity(Gravity.TOP);content.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE);content.setHyphenationFrequency(android.text.Layout.HYPHENATION_FREQUENCY_NONE);content.setTextIsSelectable(true);collectionSelection(content,key);content.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);int readingSide=dp(4); // 12dp frame + 8dp body + 4dp content = 24dp editor inset.
  content.setPadding(readingSide,dp(10),readingSide,dp(12));content.setLineSpacing(readerLineExtra(),readerLineMultiplier());content.setIncludeFontPadding(true);applySharedTextMetrics(content);
  // Display list rows with subtle mint dividers; preserve the original stored text.
  String[] displayLines=fullReadingText.split("\\n",-1);
  boolean hasBoxes=!NoteBoxes.parse(normalizeStructuralMarkers(fullReadingText)).boxes.isEmpty()||MERMAID_FENCE.matcher(fullReadingText).find()||SIMPLE_TABLE.matcher(fullReadingText).find()||VOCABULARY_HEADING.matcher(fullReadingText).find();
  if(hasBoxes||isLectureTemplate(fullReadingText))vocabularySelectionScopes.put(body,key);
  boolean hasLists=hasBoxes;
  for(String line:displayLines)if(line.trim().matches("---(?:FLOWER|GEOMETRIC|CLASSIC)?---|---")){hasLists=true;break;}
  for(String line:displayLines)if(line.matches("^\\s*(?:[•☐☑✓]\\s+|@#(?:\\s+|$)).*")){hasLists=true;break;}
  // Optional aligned bilingual reading. Each paired line uses Arabic || Malay.
  boolean qurtubiPair=key.equals("m_qurtubi_fatihah_1")&&fullReadingText.contains(" || ");
  boolean bilingualReading=qurtubiPair||(key.startsWith("m_")&&availableReaderWidthDp>=500
   &&prefs.getBoolean("reader_bilingual_columns",false)&&fullReadingText.contains(" || "));
  if(bilingualReading){
   LinearLayout bilingual=new LinearLayout(this);bilingual.setOrientation(LinearLayout.VERTICAL);
   for(String line:displayLines){
    int divider=line.indexOf(" || ");
    if(divider<0){if(qurtubiPair&&line.trim().equals("---TAMAT---"))continue;TextView plain=text(line,readingSizes[fontLevel]);plain.setText(readerLabelText(line));plain.setTextColor(0xff303c43);bilingual.addView(plain);continue;}
    LinearLayout pair=new LinearLayout(this);pair.setOrientation(LinearLayout.HORIZONTAL);
    TextView arabic=text(line.substring(0,divider),readingSizes[fontLevel]);
    arabic.setTextDirection(View.TEXT_DIRECTION_RTL);arabic.setGravity(Gravity.RIGHT|Gravity.TOP);
    arabic.setTextIsSelectable(true);collectionSelection(arabic,key);arabic.setPadding(dp(8),dp(6),dp(8),dp(6));
    TextView malay=text(line.substring(divider+4),readingSizes[fontLevel]);
    malay.setTextDirection(View.TEXT_DIRECTION_LTR);malay.setGravity(Gravity.LEFT|Gravity.TOP);
    malay.setTextIsSelectable(true);collectionSelection(malay,key);malay.setPadding(dp(8),dp(6),dp(8),dp(6));
    if(qurtubiPair){pair.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);if(availableReaderWidthDp<500){pair.setOrientation(LinearLayout.VERTICAL);pair.addView(arabic,new LinearLayout.LayoutParams(-1,-2));pair.addView(malay,new LinearLayout.LayoutParams(-1,-2));}else{pair.addView(malay,new LinearLayout.LayoutParams(0,-2,1));View separator=new View(this);separator.setBackgroundColor(0xffb7c1c9);pair.addView(separator,new LinearLayout.LayoutParams(dp(1),-1));pair.addView(arabic,new LinearLayout.LayoutParams(0,-2,1));}bilingual.addView(pair);continue;}
    pair.addView(arabic,new LinearLayout.LayoutParams(0,-2,1));
    View rule=new View(this);rule.setBackgroundColor(0xffb7c1c9);
    pair.addView(rule,new LinearLayout.LayoutParams(dp(1),-1));
    pair.addView(malay,new LinearLayout.LayoutParams(0,-2,1));
    bilingual.addView(pair);
   }
   body.addView(bilingual);
  }
  boolean twoColumnReading=availableReaderWidthDp>=500&&prefs.getBoolean("reader_two_columns",true)&&fullReadingText.length()>=100;
  if(isLectureTemplate(fullReadingText)&&!bilingualReading){
   int lectureStart=body.getChildCount();
   renderLectureTemplate(body,fullReadingText,readingSizes[fontLevel],key);
   if(deferredLectureTitle!=null){
    int menuIndex=lectureStart;
    java.util.regex.Matcher headingMatcher=lectureHeadingPattern(fullReadingText).matcher(fullReadingText);
    if(prefs.getInt("lecture_view_"+key,0)!=2&&headingMatcher.find()&&headingMatcher.start()>0)menuIndex++;
    body.addView(deferredLectureTitle,menuIndex);lectureStart++;
   }
   if(twoColumnReading){
    int first=lectureStart;
    if(prefs.getInt("lecture_view_"+key,0)!=2 && lectureHeadingPattern(fullReadingText).matcher(fullReadingText).find()){
     java.util.regex.Matcher firstHeading=lectureHeadingPattern(fullReadingText).matcher(fullReadingText);
     if(firstHeading.find()&&firstHeading.start()>0)first++;
    }
    // Lecture controls now live above the scrolling content.
    int count=body.getChildCount()-first;
    if(count>1){
     LinearLayout columns=new LinearLayout(this);columns.setOrientation(LinearLayout.HORIZONTAL);
     LinearLayout left=new LinearLayout(this);left.setOrientation(LinearLayout.VERTICAL);
     LinearLayout right=new LinearLayout(this);right.setOrientation(LinearLayout.VERTICAL);
     columns.addView(left,new LinearLayout.LayoutParams(0,-2,1));
     android.widget.ImageView ornament=new android.widget.ImageView(this);
     ornament.setImageResource(R.drawable.reader_center_ornament);
     ornament.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
     FrameLayout lectureDivider=new FrameLayout(this);
     View dividerLine=new View(this);dividerLine.setBackgroundColor(0xffd4e2da);
     lectureDivider.addView(dividerLine,new FrameLayout.LayoutParams(dp(1),-1,Gravity.CENTER));
     lectureDivider.addView(ornament,new FrameLayout.LayoutParams(dp(16),dp(40),Gravity.CENTER));
     columns.addView(lectureDivider,new LinearLayout.LayoutParams(dp(24),-1));
     columns.addView(right,new LinearLayout.LayoutParams(0,-2,1));
     // Measure rendered blocks at column width, preserving rich spans and whole boxes.
     ArrayList<View> blocks=new ArrayList<>();
     for(int i=0;i<count;i++){
      View child=body.getChildAt(first);body.removeViewAt(first);
      if(prefs.getInt("lecture_view_"+key,0)==2 && child instanceof TextView){
       TextView original=(TextView)child;
       CharSequence rich=original.getText();
       java.util.regex.Matcher breaks=java.util.regex.Pattern.compile("\\n[ \\t]*\\n+").matcher(rich);
       int start=0;
       while(breaks.find()){
        int end=breaks.end();
        blocks.add(copyLectureColumnText(original,rich.subSequence(start,end)));start=end;
       }
       if(start<rich.length())blocks.add(copyLectureColumnText(original,rich.subSequence(start,rich.length())));
      }else blocks.add(child);
     }
     int columnWidth=Math.max(dp(80),(readerBuiltWidthPx-dp(72))/2);
     int totalHeight=0;
     int[] heights=new int[blocks.size()];
     for(int i=0;i<blocks.size();i++){
      View child=blocks.get(i);
      ViewGroup.LayoutParams params=child.getLayoutParams();
      int horizontal=0,vertical=0;
      if(params instanceof ViewGroup.MarginLayoutParams){
       ViewGroup.MarginLayoutParams margins=(ViewGroup.MarginLayoutParams)params;
       horizontal=margins.leftMargin+margins.rightMargin;vertical=margins.topMargin+margins.bottomMargin;
      }
      child.measure(View.MeasureSpec.makeMeasureSpec(Math.max(1,columnWidth-horizontal),View.MeasureSpec.EXACTLY),
       params!=null&&params.height>=0?View.MeasureSpec.makeMeasureSpec(params.height,View.MeasureSpec.EXACTLY):View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
      heights[i]=child.getMeasuredHeight()+vertical;totalHeight+=heights[i];
     }
     int midpoint=blocks.size(),used=0,best=Integer.MAX_VALUE;
     for(int i=1;i<blocks.size();i++){
      used+=heights[i-1];int difference=Math.abs(totalHeight-2*used);
      if(difference<best){best=difference;midpoint=i;}
     }
     // Allow a prose paragraph to continue across the gutter at a measured line boundary.
     int prefixHeight=0;
     for(int i=0;i<blocks.size();i++){
      View child=blocks.get(i);
      if(prefs.getInt("lecture_view_"+key,0)==2 && child instanceof TextView
       && prefixHeight<totalHeight/2 && prefixHeight+heights[i]>totalHeight/2){
       TextView paragraph=(TextView)child;
       android.text.Layout layout=paragraph.getLayout();
       if(layout!=null && layout.getLineCount()>1){
        int target=totalHeight/2-prefixHeight-paragraph.getPaddingTop();
        int line=0;
        while(line+1<layout.getLineCount() && layout.getLineBottom(line)<=target)line++;
        int offset=layout.getLineStart(line);
        CharSequence rich=paragraph.getText();
        if(offset>0 && offset<rich.length()){
         left.addView(copyLectureColumnText(paragraph,rich.subSequence(0,offset)));
         right.addView(copyLectureColumnText(paragraph,rich.subSequence(offset,rich.length())));
         for(int j=i+1;j<blocks.size();j++)right.addView(blocks.get(j));
         break;
        }
       }
      }
      (i<midpoint?left:right).addView(child);
      prefixHeight+=heights[i];
     }
     body.addView(columns);
    }
   }
  }
  else if(hasBoxes){
   if(bilingualReading){body.removeViewAt(body.getChildCount()-1);}
   renderBoxReading(body,fullReadingText,readingSizes[fontLevel],key);
  }
  else if(bilingualReading){}
  else if(!twoColumnReading&&(!hasLists||(!cleanReading&&isTafsirVerseKey(key)&&!isLectureTemplate(fullReadingText))))body.addView(content,new LinearLayout.LayoutParams(-1,-2));
  else if(twoColumnReading){
   // Split at a word boundary for balanced side-by-side reading on unfolded devices.
   int middle=fullReadingText.length()/2;
   int split=fullReadingText.indexOf('\n',middle);
   if(split<0)split=fullReadingText.indexOf(' ',middle);
   if(split<0){int next=middle;while(next<fullReadingText.length()&&!Character.isWhitespace(fullReadingText.charAt(next)))next++;split=next<fullReadingText.length()?next:middle;}
   LinearLayout columns=new LinearLayout(this);columns.setOrientation(LinearLayout.HORIZONTAL);
   columns.setPadding(dp(4),dp(8),dp(4),dp(12));
   // Preserve every original character, including newlines and whitespace at the split.
    android.text.SpannableStringBuilder formatted=mixedReaderDirection(readerLabelText(fullReadingText));
    int visibleMiddle=formatted.length()/2;
    int visibleSplit=formatted.toString().indexOf('\n',visibleMiddle);
    if(visibleSplit<0)visibleSplit=formatted.toString().indexOf(' ',visibleMiddle);
    if(visibleSplit<0)visibleSplit=visibleMiddle;
    if(visibleSplit>0&&visibleSplit<formatted.length()&&Character.isLowSurrogate(formatted.charAt(visibleSplit)))visibleSplit--;
    CharSequence[] halves={formatted.subSequence(0,visibleSplit),formatted.subSequence(visibleSplit,formatted.length())};
   for(int i=0;i<2;i++){
    TextView page=text("",readingSizes[fontLevel]);page.setText(halves[i]);applySharedTextMetrics(page);page.setTextColor(0xff303c43);
    page.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);page.setTextIsSelectable(true);collectionSelection(page,key);
    page.setGravity(Gravity.TOP);page.setPadding(dp(10),dp(8),dp(10),dp(8));
    page.setLineSpacing(readerLineExtra(),readerLineMultiplier());
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
    if(i==1)lp.leftMargin=dp(4);
    columns.addView(page,lp);
    if(i==0){android.widget.ImageView islamicDivider=new android.widget.ImageView(this);islamicDivider.setImageResource(R.drawable.reader_center_ornament);islamicDivider.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);islamicDivider.setPadding(dp(1),dp(8),dp(1),dp(8));columns.addView(islamicDivider,new LinearLayout.LayoutParams(dp(24),-1));}
   }
   body.addView(columns);
  }
  else{
   LinearLayout readingRows=new LinearLayout(this);readingRows.setOrientation(1);
   readingRows.setPadding(readingSide,dp(8),readingSide,dp(12));
   body.addView(readingRows);
   if(java.util.regex.Pattern.compile("(?m)^[ \\t]*\\d+\\)\\s+").matcher(fullReadingText).find())vocabularySelectionScopes.put(readingRows,key);
   for(int rowIndex=0;rowIndex<displayLines.length;rowIndex++){
    String line=displayLines[rowIndex];
    if(line.trim().isEmpty()){
     int before=rowIndex-1,after=rowIndex+1;
     while(before>=0&&displayLines[before].trim().isEmpty())before--;
     while(after<displayLines.length&&displayLines[after].trim().isEmpty())after++;
     if((before>=0&&displayLines[before].trim().matches("---(?:FLOWER|GEOMETRIC|CLASSIC)?---"))||
        (after<displayLines.length&&displayLines[after].trim().matches("---(?:FLOWER|GEOMETRIC|CLASSIC)?---")))continue;

    }
    java.util.regex.Matcher numbered=java.util.regex.Pattern.compile("^\\s*(\\d+)\\)\\s+(.*)$").matcher(line);
    java.util.regex.Matcher marked=java.util.regex.Pattern.compile("^\\s*([•☐☑✓])\\s+(.*)$").matcher(line);
    boolean isNumber=false,isMarked=marked.matches();
    java.util.regex.Matcher iconHeading=java.util.regex.Pattern.compile("^\\s*@#(?:\\s+(.+))?$").matcher(line);
    boolean isIconHeading=!isNumber&&iconHeading.matches();
    if(line.trim().equals("---")||line.trim().equals("---FLOWER---")||line.trim().equals("---GEOMETRIC---")||line.trim().equals("---CLASSIC---")){
     readingRows.addView(islamicOrnamentView(line.trim().equals("---")?"GEOMETRIC":line.trim().replace("---","")),new LinearLayout.LayoutParams(-1,dp(34)));
    }else if(isNumber||isMarked||isIconHeading){
     LinearLayout itemRow=new LinearLayout(this);itemRow.setOrientation(LinearLayout.HORIZONTAL);
     itemRow.setGravity(isNumber?Gravity.CENTER_VERTICAL:Gravity.TOP);itemRow.setPadding(dp(isNumber?8:6),dp(2),dp(isNumber?8:6),dp(2));
     if(isNumber){itemRow.setBackground(compactNumberDivider());itemRow.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);collectionBlocks.put(itemRow,line);collectionBlockSources.put(itemRow,key);}
     String marker=isNumber?numbered.group(1):(isIconHeading?"❖":marked.group(1));
     String value=isNumber?numbered.group(2):(isIconHeading?(iconHeading.group(1)==null?"Huraian":iconHeading.group(1)):marked.group(2));
     boolean arabicHeading=android.text.TextDirectionHeuristics.FIRSTSTRONG_LTR.isRtl(value,0,value.length());
     // Pearl-and-gold medallion; Arabic headings put the number on the right.
     String displayMarker=marker;
     if(isNumber&&arabicHeading){
      StringBuilder digits=new StringBuilder();
      for(int j=0;j<marker.length();j++){
       char digit=marker.charAt(j);
       digits.append(digit>='0'&&digit<='9'?(char)('٠'+digit-'0'):digit);
      }
      displayMarker=digits.toString();
     }
     TextView markerView=isIconHeading?centeredDiamondMarker(14):text(displayMarker,isNumber?12:14);
     markerView.setGravity(Gravity.CENTER);
     markerView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
     markerView.setIncludeFontPadding(false);
     markerView.setPadding(0,0,0,0);
     markerView.setSingleLine(true);
     markerView.setTextColor(marker.equals("•")?0xffc9b478:0xff176b47);if(marker.equals("•")){markerView.setText("●");markerView.setTextSize(14); }
     // Arabic-Indic digits sit optically low in some Android fonts.
     // Centre the glyph within the two rings without changing the 17sp size.
     if(arabicHeading&&isNumber){
      markerView.setTypeface(android.graphics.Typeface.create("serif",android.graphics.Typeface.NORMAL));
      markerView.setTranslationY(0);
     }
     android.graphics.drawable.GradientDrawable medal=new GoldGlowDrawable(0);
     medal.setShape(android.graphics.drawable.GradientDrawable.OVAL);
     medal.setColor(0xfffcf8ed);
     medal.setStroke(dp(1),0xffc3a35a);
     // Two concentric circles: a subtle outer gold ring and a brighter pearl centre.
     FrameLayout medallion=new FrameLayout(this);
     android.graphics.drawable.GradientDrawable outerCircle=new GoldGlowDrawable(0);
     outerCircle.setShape(android.graphics.drawable.GradientDrawable.OVAL);
     outerCircle.setColor(0xfff3ecd9);
     outerCircle.setStroke(dp(1),0xffc3a35a);
     medallion.setBackground(outerCircle);
     medal.setColor(0xfffffff9);
     medal.setStroke(dp(1),0xffdfc98d);
     markerView.setBackground(medal);
     FrameLayout.LayoutParams innerCircleParams=new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER);
     innerCircleParams.setMargins(dp(1),dp(1),dp(1),dp(1));
     medallion.addView(markerView,innerCircleParams);
     LinearLayout.LayoutParams medalParams=new LinearLayout.LayoutParams(dp(isNumber?18:20),dp(isNumber?18:20));
     medalParams.topMargin=isNumber?0:dp(4);
     if(isNumber)medalParams.gravity=Gravity.CENTER_VERTICAL;
     if(arabicHeading)medalParams.leftMargin=dp(isNumber?6:2);else medalParams.rightMargin=dp(isNumber?6:1);
     if(marker.equals("•")){
      android.graphics.drawable.GradientDrawable bulletRing=new android.graphics.drawable.GradientDrawable();
      bulletRing.setShape(android.graphics.drawable.GradientDrawable.OVAL);bulletRing.setColor(android.graphics.Color.TRANSPARENT);bulletRing.setStroke(dp(1),0xff397c60);medallion.setBackground(bulletRing);
      medallion.removeAllViews();View dot=new View(this);android.graphics.drawable.GradientDrawable dotBg=new android.graphics.drawable.GradientDrawable();dotBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);dotBg.setColor(0xffb89a49);dot.setBackground(dotBg);medallion.addView(dot,new FrameLayout.LayoutParams(dp(4),dp(4),Gravity.CENTER));
      medalParams.width=dp(10);medalParams.height=dp(10);medalParams.topMargin=Math.max(0,((int)android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,readingSizes[fontLevel],getResources().getDisplayMetrics())-dp(10))/2);
      if(arabicHeading)medalParams.leftMargin=dp(4);else medalParams.rightMargin=dp(4);
     }
     if(!arabicHeading)itemRow.addView(medallion,medalParams);
     TextView valueView=text("",readingSizes[fontLevel]);valueView.setText(readerLabelText(value));applySharedTextMetrics(valueView);valueView.setTextColor(0xff303c43);
     valueView.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);valueView.setTextIsSelectable(true);collectionSelection(valueView,key);
     valueView.setGravity((arabicHeading?Gravity.RIGHT:Gravity.LEFT)|Gravity.CENTER_VERTICAL);
     valueView.setPadding(dp(1),0,dp(1),0);
     valueView.setLineSpacing(readerLineExtra(),readerLineMultiplier());
     if(isNumber){compactNumberText(valueView);numberedCopyPrefixes.put(valueView,marker+") ");}
     itemRow.addView(valueView,new LinearLayout.LayoutParams(0,-2,1));
     if(arabicHeading)itemRow.addView(medallion,medalParams);
     if(marker.equals("•")){ final TextView bulletText=valueView; bulletText.addOnLayoutChangeListener((view,l,t,r,bottom,ol,ot,or,ob)->{android.text.Layout layout=bulletText.getLayout();if(layout==null||layout.getLineCount()==0)return;float center=bulletText.getTop()+bulletText.getTotalPaddingTop()+(layout.getLineTop(0)+layout.getLineBottom(layout.getLineCount()-1))/2f;medallion.setTranslationY(center-medallion.getTop()-medallion.getHeight()/2f-(arabicHeading?dp(8):0));}); }
     // Expandable commentary stored separately from the source note.
     if(isIconHeading||isNumber){
      final String commentaryKey="syarahan_"+key+"_"+rowIndex;
      LinearLayout commentaryPanel=new LinearLayout(this);
      commentaryPanel.setOrientation(LinearLayout.VERTICAL);
      commentaryPanel.setPadding(dp(10),dp(6),dp(10),dp(8));
      commentaryPanel.setBackground(rounded(0xfff8faf5,0xffd9e4d6,10));
      TextView commentaryLabel=text("Syarahan / Huraian",13);
      commentaryLabel.setTextColor(0xff176b47);
      commentaryLabel.setPadding(dp(4),0,dp(4),dp(5));
      commentaryPanel.addView(commentaryLabel);
      EditText commentaryEditor=new EditText(this);collectionSelection(commentaryEditor,key);
      commentaryEditor.setText(prefs.getString(commentaryKey,""));
      commentaryEditor.setHint("Tulis syarahan di sini…");
      commentaryEditor.setTextSize(15);
      commentaryEditor.setTextColor(0xff303c43);
      // Compact empty commentary fields; keep populated commentary at its original size.
      if(commentaryEditor.length()==0){commentaryEditor.setMinLines(1);commentaryEditor.setPadding(dp(4),0,dp(4),dp(2));}
      else commentaryEditor.setMinLines(2);
      commentaryEditor.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
      // Commentary may mix Arabic and Rumi in one line: keep the paragraph
      // anchored to the left while Android still shapes Arabic glyphs correctly.
      commentaryEditor.setGravity(Gravity.TOP|Gravity.LEFT);
      commentaryEditor.setTextDirection(View.TEXT_DIRECTION_LTR);
      // Arabic-only paragraphs align right; Latin and mixed paragraphs align left.
      final boolean[] adjustingCommentary={false};
      TextWatcher commentaryAlignment=new TextWatcher(){
       public void beforeTextChanged(CharSequence t,int st,int count,int after){}
       public void onTextChanged(CharSequence t,int st,int before,int count){}
       public void afterTextChanged(Editable e){
        if(adjustingCommentary[0])return;
        adjustingCommentary[0]=true;
        try{
         android.text.style.AlignmentSpan[] spans=e.getSpans(0,e.length(),android.text.style.AlignmentSpan.class);
         for(android.text.style.AlignmentSpan span:spans)e.removeSpan(span);
         String content=e.toString();
         int start=0;
         while(start<content.length()){
          int end=content.indexOf('\n',start);
          if(end<0)end=content.length();
          String paragraph=content.substring(start,end);
          boolean arabic=java.util.regex.Pattern.compile("[\\u0600-\\u06FF]").matcher(paragraph).find();
          boolean latin=java.util.regex.Pattern.compile("[A-Za-z]").matcher(paragraph).find();
          if(arabic&&!latin&&end>start)e.setSpan(new android.text.style.AlignmentSpan.Standard(android.text.Layout.Alignment.ALIGN_OPPOSITE),start,end,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
          start=end+1;
         }
        }finally{adjustingCommentary[0]=false;}
       }
      };
      commentaryEditor.addTextChangedListener(commentaryAlignment);
      commentaryAlignment.afterTextChanged(commentaryEditor.getText());
      commentaryEditor.addTextChangedListener(new TextWatcher(){
       public void beforeTextChanged(CharSequence t,int st,int count,int after){}
       public void onTextChanged(CharSequence t,int st,int before,int count){
        prefs.edit().putString(commentaryKey,t.toString()).apply();
       }
       public void afterTextChanged(Editable e){}
      });
      commentaryPanel.addView(commentaryEditor,new LinearLayout.LayoutParams(-1,-2));
      LinearLayout.LayoutParams commentaryParams=new LinearLayout.LayoutParams(-1,-2);
      commentaryParams.setMargins(dp(5),dp(2),dp(5),dp(5));
      commentaryPanel.setVisibility(isIconHeading?View.GONE:(commentaryEditor.length()>0?View.VISIBLE:View.GONE));
      View.OnClickListener toggleCommentary=v->{
       boolean opening=commentaryPanel.getVisibility()!=View.VISIBLE;
       commentaryPanel.setVisibility(opening?View.VISIBLE:View.GONE);

      };
      if(isIconHeading){lecturePanels.add(commentaryPanel);lectureArrows.add(markerView);
      lectureHeadings.add(itemRow);lectureTitles.add(readerLabelText(value));
      medallion.setOnClickListener(toggleCommentary);
      medallion.setContentDescription(isIconHeading?"Buka atau tutup huraian":("Buka atau tutup syarahan nombor "+marker));
      }
      if(isNumber)readingRows.addView(itemRow,compactNumberParams());else readingRows.addView(itemRow);
      if(isIconHeading||commentaryEditor.length()>0)readingRows.addView(commentaryPanel,commentaryParams);
     }else readingRows.addView(itemRow);

    }else{
     if(line.trim().isEmpty()){View paragraphGap=new View(this);readingRows.addView(paragraphGap,new LinearLayout.LayoutParams(-1,dp(8)));continue;}
     TextView paragraph=text("",readingSizes[fontLevel]);paragraph.setText(mixedReaderDirection(readerLabelText(line)));applySharedTextMetrics(paragraph);
     paragraph.setTextColor(0xff303c43);paragraph.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
     paragraph.setTextIsSelectable(!cleanReading);if(!cleanReading)collectionSelection(paragraph,key);if(cleanReading)paragraph.setOnClickListener(v->markLectureParagraph(paragraph));paragraph.setIncludeFontPadding(false);paragraph.setPadding(dp(4),0,dp(4),readerLineExtra());
     paragraph.setLineSpacing(readerLineExtra(),readerLineMultiplier());readingRows.addView(paragraph);
    }
   }
  }
  String readingText=prefs.getString(key,"").trim();
  String countable=NoteBoxes.removeMarkers(normalizeStructuralMarkers(readingText)).replaceAll("(?m)^---(?:FLOWER|GEOMETRIC|CLASSIC)---[ \\t]*$","").replaceAll("</?[biu]>","").trim();
  int wordCount=0;java.util.regex.Matcher words=java.util.regex.Pattern.compile("[\\p{L}\\p{N}][\\p{L}\\p{M}\\p{N}]*").matcher(countable);while(words.find())wordCount++;
  if(!cleanReading)appendInfoFooter(body,key,wordCount+" perkataan");
  if(cleanReading){
   startLectureTimer(key);
   body.setBackgroundColor(lecturePaper());
   if(lectureDark())applyLectureDark(body);
   body.setPadding(dp(3),dp(4),dp(3),dp(3));
   readingFrame.setMargins(0,0,0,0);
   FrameLayout lectureSurface=new FrameLayout(this);
   lectureSurface.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
   Button floatingBack=new Button(this);
   floatingBack.setText("‹");floatingBack.setTextSize(48);floatingBack.setAllCaps(false);
   floatingBack.setPadding(0,0,0,0);floatingBack.setMinWidth(0);floatingBack.setMinHeight(0);
   floatingBack.setBackground(rounded(0xfff3f7f3,0xffbed2c5,50));
   floatingBack.setContentDescription("Kembali ke paparan bacaan biasa");
   floatingBack.setElevation(dp(5));
   floatingBack.setOnClickListener(v->{saveReaderPosition(key);prefs.edit().putBoolean("reader_clean_mode",false).apply();read(key);});
   floatingBack.setAlpha(0.95f);
   FrameLayout.LayoutParams floatingParams=new FrameLayout.LayoutParams(dp(76),dp(76),Gravity.CENTER);
   floatingBack.setOnLongClickListener(v->{
    new AlertDialog.Builder(this).setTitle("Kawalan kuliah").setItems(new String[]{"Buka semua syarahan","Tutup semua syarahan","Indeks kuliah","Warna kertas"},(d,which)->{
     if(which==3){chooseLecturePaper(key);return;}
     if(which<2){
      for(int j=0;j<lecturePanels.size();j++){
       lecturePanels.get(j).setVisibility(which==0?View.VISIBLE:View.GONE);

      }
     }else if(lectureTitles.isEmpty())Toast.makeText(this,"Tiada tajuk bernombor",Toast.LENGTH_SHORT).show();
     else new AlertDialog.Builder(this).setTitle("Indeks kuliah").setItems(lectureTitles.toArray(new CharSequence[0]),(dialog,index)->{
      android.graphics.Rect rect=new android.graphics.Rect();
      lectureHeadings.get(index).getDrawingRect(rect);
      scroll.offsetDescendantRectToMyCoords(lectureHeadings.get(index),rect);
      scroll.smoothScrollTo(0,rect.top);
     }).show();
    }).show();
    return true;
   });
   // Do not attach the Back control until a deliberate double tap.
   Button settings=lectureSettingsButton();
   settings.setOnClickListener(v->floatingBack.performLongClick());
   final TextView scrollClock=lectureClock();
   final Runnable hideLectureBack=()->{lectureSurface.removeView(floatingBack);lectureSurface.removeView(settings);lectureSurface.removeView(scrollClock);};
   lectureBackReveal=()->{
    lectureSurface.removeCallbacks(hideLectureBack);
    if(floatingBack.getParent()==null)lectureSurface.addView(floatingBack,floatingParams);
    if(settings.getParent()==null)lectureSurface.addView(settings,lectureSettingsParams());
    revealLectureClock(lectureSurface,scrollClock);
    lectureSurface.postDelayed(hideLectureBack,3000);
   };
   root.addView(lectureSurface,new LinearLayout.LayoutParams(-1,0,1));
  }
   FrameLayout normalReaderSurface=new FrameLayout(this);
   if(!cleanReading){
    normalReaderSurface.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
    root.addView(normalReaderSurface,new LinearLayout.LayoutParams(-1,0,1));
    addLectureModeBar(root,key,prefs.getInt("lecture_view_"+key,0),false);
    addPageBoundaryButtons(root,()->{if(readerScroll!=null)readerScroll.smoothScrollTo(0,0);},()->{if(readerScroll!=null&&readerScroll.getChildCount()>0)readerScroll.smoothScrollTo(0,readerScroll.getChildAt(0).getHeight());});
   }
   // Overlay progress without reserving a separate bottom row.
   FrameLayout progressFrame=new FrameLayout(this);
   progressFrame.setBackgroundColor(0xfff8faf8);
   ProgressBar readingProgress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
   readingProgress.setMax(100);
   readingProgress.setProgressTintList(android.content.res.ColorStateList.valueOf(0xff566a70));
   readingProgress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xfff0f3f6));
   FrameLayout.LayoutParams trackParams=new FrameLayout.LayoutParams(-1,dp(2),Gravity.BOTTOM);
   progressFrame.addView(readingProgress,trackParams);
   TextView readingPercent=text("0%",10);
   readingPercent.setTextColor(0xff73838a);
   readingPercent.setGravity(Gravity.CENTER);
   readingPercent.setPadding(dp(5),0,dp(5),0);
   readingPercent.setBackgroundColor(0xfff8faf8);
   FrameLayout.LayoutParams percentParams=new FrameLayout.LayoutParams(-2,dp(18),Gravity.TOP|Gravity.RIGHT);
   percentParams.rightMargin=dp(8);
   progressFrame.addView(readingPercent,percentParams);
   if(!cleanReading){
    progressFrame.setBackgroundColor(android.graphics.Color.TRANSPARENT);
    progressFrame.setClickable(false);
    FrameLayout.LayoutParams overlayParams=new FrameLayout.LayoutParams(-1,dp(12),Gravity.BOTTOM);
    normalReaderSurface.addView(progressFrame,overlayParams);
    percentParams.height=dp(12);percentParams.gravity=Gravity.BOTTOM|Gravity.RIGHT;readingPercent.setLayoutParams(percentParams);
    // Keep the last line clear of the overlay when scrolled to the end.
    scroll.setPadding(scroll.getPaddingLeft(),scroll.getPaddingTop(),scroll.getPaddingRight(),dp(12));
    scroll.setClipToPadding(false);
   }
   Runnable updateReadingProgress=()->{
    if(scroll.getChildCount()==0)return;
    int maxScroll=Math.max(0,scroll.getChildAt(0).getHeight()-scroll.getHeight());
    int progress=maxScroll==0?100:Math.max(0,Math.min(100,Math.round(scroll.getScrollY()*100f/maxScroll)));
    readingProgress.setProgress(progress);
    readingPercent.setText(progress+"%");
   };
   final boolean[] positionRestored={false};
   scroll.getViewTreeObserver().addOnScrollChangedListener(()->{updateReadingProgress.run();if(positionRestored[0]&&readerScroll==scroll&&key.equals(selected)&&editor==null)saveReaderPosition(key);});
   scroll.post(()->{
    int maxScroll=Math.max(0,scroll.getChildAt(0).getHeight()-scroll.getHeight());
    int savedFraction=prefs.getInt("reading_progress_permille_"+key,-1);
    int target=!restoreReading?0:(savedFraction>=0?Math.round(maxScroll*Math.max(0,Math.min(1000,savedFraction))/1000f):prefs.getInt("reading_scroll_"+key,0));
    scroll.scrollTo(0,Math.max(0,Math.min(maxScroll,target)));
    positionRestored[0]=true;
    updateReadingProgress.run();
   });
   scroll.setOnTouchListener((v,e)->{
    if(e.getAction()==android.view.MotionEvent.ACTION_UP||e.getAction()==android.view.MotionEvent.ACTION_CANCEL)
     scroll.postDelayed(()->{
      if(selected==null||!selected.equals(key)||readerScroll!=scroll||!positionRestored[0]||scroll.getChildCount()==0)return;
      int maxScroll=Math.max(0,scroll.getChildAt(0).getHeight()-scroll.getHeight());
      int permille=maxScroll==0?0:Math.max(0,Math.min(1000,Math.round(scroll.getScrollY()*1000f/maxScroll)));
      prefs.edit().putInt("reading_scroll_"+key,scroll.getScrollY()).putInt("reading_progress_permille_"+key,permille).apply();
     },200);
    return false;
   });
  readerDetector=new android.view.GestureDetector(this,new android.view.GestureDetector.SimpleOnGestureListener(){
   @Override public boolean onDown(android.view.MotionEvent e){return true;}
   @Override public boolean onDoubleTap(android.view.MotionEvent e){if(cleanReading){if(lectureBackReveal!=null)lectureBackReveal.run();}else bar.setVisibility(bar.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE);return true;}
  });
  // Touch events are observed once in dispatchTouchEvent, including selectable text.
  // Long press is a reliable alternative when double tap is intercepted by text selection.
  body.setOnLongClickListener(null);
  scroll.setOnLongClickListener(null);
  bar.setVisibility(View.VISIBLE);
 }
 float photoDownX,photoDownY;
 DinPhotoPreviewSpan photoAt(View view,float x,float y){
  if(view==null||view.getVisibility()!=View.VISIBLE)return null;
  int[] loc=new int[2];view.getLocationOnScreen(loc);
  android.graphics.Rect visible=new android.graphics.Rect();if(!view.getGlobalVisibleRect(visible)||!visible.contains((int)x,(int)y))return null;
  if(view instanceof TextView && !(view instanceof EditText)){
   TextView tv=(TextView)view;CharSequence value=tv.getText();android.text.Layout layout=tv.getLayout();
   if(value instanceof android.text.Spanned&&layout!=null){
    android.text.Spanned sp=(android.text.Spanned)value;
    float lx=x-loc[0]-tv.getTotalPaddingLeft()+tv.getScrollX(),ly=y-loc[1]-tv.getTotalPaddingTop()+tv.getScrollY();
    if(ly>=0&&ly<layout.getHeight()){
     int line=layout.getLineForVertical((int)ly);
     for(DinPhotoPreviewSpan photo:sp.getSpans(layout.getLineStart(line),layout.getLineEnd(line),DinPhotoPreviewSpan.class)){
      int start=sp.getSpanStart(photo);if(layout.getLineForOffset(start)!=line)continue;
      float left=layout.getPrimaryHorizontal(start),right=layout.getPrimaryHorizontal(sp.getSpanEnd(photo));
      if(lx>=Math.min(left,right)-dp(4)&&lx<=Math.max(left,right)+dp(4))return photo;
     }
    }
   }
  }
  if(view instanceof android.view.ViewGroup){android.view.ViewGroup group=(android.view.ViewGroup)view;for(int i=group.getChildCount()-1;i>=0;i--){DinPhotoPreviewSpan found=photoAt(group.getChildAt(i),x,y);if(found!=null)return found;}}
  return null;
 }
 boolean tableTouchSequence;
 boolean tableAt(View view,float x,float y){
  if(view==null||view.getVisibility()!=View.VISIBLE)return false;
  android.graphics.Rect bounds=new android.graphics.Rect();if(!view.getGlobalVisibleRect(bounds)||!bounds.contains((int)x,(int)y))return false;
  if("dinnote_simple_table".equals(view.getTag()))return true;
  if(view instanceof android.view.ViewGroup){android.view.ViewGroup group=(android.view.ViewGroup)view;for(int i=group.getChildCount()-1;i>=0;i--)if(tableAt(group.getChildAt(i),x,y))return true;}
  return false;
 }
 final WeakHashMap<View,Runnable> vocabularyHeadingActions=new WeakHashMap<>();
 final WeakHashMap<View,Runnable> vocabularyHeadingRenames=new WeakHashMap<>();
 View pendingVocabularyHeading;Runnable pendingVocabularyHeadingAction;
 long pendingVocabularyHeadingTime;
 void cancelVocabularyHeadingTap(){if(pendingVocabularyHeadingAction!=null)vocabularyTouchHandler.removeCallbacks(pendingVocabularyHeadingAction);pendingVocabularyHeadingAction=null;pendingVocabularyHeading=null;}
 void queueVocabularyHeadingTap(View v,long when){
  if(pendingVocabularyHeading==v&&when-pendingVocabularyHeadingTime<=350){cancelVocabularyHeadingTap();Runnable rename=vocabularyHeadingRenames.get(v);if(rename!=null)rename.run();return;}
  cancelVocabularyHeadingTap();pendingVocabularyHeading=v;pendingVocabularyHeadingTime=when;
  pendingVocabularyHeadingAction=()->{Runnable action=vocabularyHeadingActions.get(v);cancelVocabularyHeadingTap();if(v.isAttachedToWindow()&&editor==null&&vocabularyScope==null&&action!=null)action.run();};
  vocabularyTouchHandler.postDelayed(pendingVocabularyHeadingAction,350);
 }
 View vocabularyHeadingDown;
 float vocabularyHeadingX,vocabularyHeadingY;
 View vocabularyHeadingAt(float x,float y){
  for(View v:new ArrayList<>(vocabularyHeadingActions.keySet())){
   if(v==null||!v.isShown()||!v.isAttachedToWindow())continue;
   int[] screen=new int[2];v.getLocationOnScreen(screen);
   if(x>=screen[0]&&x<screen[0]+v.getWidth()&&y>=screen[1]&&y<screen[1]+v.getHeight()&&v.getLocalVisibleRect(new android.graphics.Rect()))return v;
  }
  return null;
 }
 boolean vocabularyHeadingTap(android.view.MotionEvent event){
  int action=event.getActionMasked();float x=event.getRawX(),y=event.getRawY();
  if(action==android.view.MotionEvent.ACTION_DOWN){vocabularyHeadingDown=editor==null&&vocabularyScope==null?vocabularyHeadingAt(x,y):null;vocabularyHeadingX=x;vocabularyHeadingY=y;if(pendingVocabularyHeading!=vocabularyHeadingDown)cancelVocabularyHeadingTap();}
  else if(action==android.view.MotionEvent.ACTION_CANCEL||action==android.view.MotionEvent.ACTION_POINTER_DOWN||(action==android.view.MotionEvent.ACTION_MOVE&&Math.hypot(x-vocabularyHeadingX,y-vocabularyHeadingY)>dp(8)))vocabularyHeadingDown=null;
  else if(action==android.view.MotionEvent.ACTION_UP){
   View v=vocabularyHeadingDown;vocabularyHeadingDown=null;
   if(v!=null&&vocabularyScope==null&&event.getEventTime()-event.getDownTime()<350&&vocabularyHeadingAt(x,y)==v){
    Runnable run=vocabularyHeadingActions.get(v);if(run==null)return false;
    vocabularyPendingText=null;vocabularyTouchHandler.removeCallbacks(vocabularyBeginPress);
    android.view.MotionEvent cancel=android.view.MotionEvent.obtain(event);cancel.setAction(android.view.MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();queueVocabularyHeadingTap(v,event.getEventTime());return true;
   }
  }
  return false;
 }
 @Override public boolean dispatchTouchEvent(android.view.MotionEvent event){
  if(vocabularyHeadingTap(event))return true;
  if(vocabularyTouch(event))return true;
  int touchAction=event.getActionMasked();
  if(touchAction==android.view.MotionEvent.ACTION_DOWN){
   blockDown=editor==null?blockAtPoint(getWindow().getDecorView(),event.getRawX(),event.getRawY()):null;
   collectionTouchText=collectionTextAt(getWindow().getDecorView(),event.getRawX(),event.getRawY());
   collectionTouchSource=collectionTouchText==null?null:collectionSelectable.get(collectionTouchText);
   tableTouchSequence=editor==null&&tableAt(getWindow().getDecorView(),event.getRawX(),event.getRawY());
   autoReadingTouchTarget=null;tapAutoMoved=false;
   if(editor==null&&readerScroll!=null){android.graphics.Rect bounds=new android.graphics.Rect();if(readerScroll.getGlobalVisibleRect(bounds)&&bounds.contains((int)event.getRawX(),(int)event.getRawY()))autoReadingTouchTarget=readerScroll;}
  }else if(touchAction==android.view.MotionEvent.ACTION_MOVE||touchAction==android.view.MotionEvent.ACTION_POINTER_DOWN){if(event.getPointerCount()>1||Math.abs(event.getRawX()-photoDownX)>dp(10)||Math.abs(event.getRawY()-photoDownY)>dp(10))tapAutoMoved=true;}
  else if(touchAction==android.view.MotionEvent.ACTION_UP||touchAction==android.view.MotionEvent.ACTION_CANCEL){
   boolean toggle=touchAction==android.view.MotionEvent.ACTION_UP&&autoReadingTouchTarget!=null&&autoReadingTouchTarget==tapAutoTarget&&tapAutoTarget==readerScroll&&!tapAutoMoved&&!tableTouchSequence&&event.getEventTime()-event.getDownTime()<350&&Math.abs(event.getRawX()-photoDownX)<dp(10)&&Math.abs(event.getRawY()-photoDownY)<dp(10)&&photoAt(getWindow().getDecorView(),event.getRawX(),event.getRawY())==null;
   autoReadingTouchTarget=null;
   if(toggle){tapAutoPaused=!tapAutoPaused;if(tapAutoButton!=null)tapAutoButton.setText(tapAutoPaused?"▷":"Ⅱ");android.view.MotionEvent cancel=android.view.MotionEvent.obtain(event);cancel.setAction(android.view.MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();return true;}
  }
  if(event.getActionMasked()==android.view.MotionEvent.ACTION_DOWN){photoDownX=event.getRawX();photoDownY=event.getRawY();}
  if(editor==null&&event.getActionMasked()==android.view.MotionEvent.ACTION_UP&&event.getEventTime()-event.getDownTime()<350&&Math.abs(event.getRawX()-photoDownX)<dp(10)&&Math.abs(event.getRawY()-photoDownY)<dp(10)){
   DinPhotoPreviewSpan photo=photoAt(getWindow().getDecorView(),event.getRawX(),event.getRawY());
   if(photo!=null){android.view.MotionEvent cancel=android.view.MotionEvent.obtain(event);cancel.setAction(android.view.MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();showDinPhoto(photo.marker,false);return true;}
  }

  if(touchAction==android.view.MotionEvent.ACTION_UP&&blockDown!=null&&!tapAutoMoved&&event.getEventTime()-event.getDownTime()<350&&Math.abs(event.getRawX()-photoDownX)<dp(10)&&Math.abs(event.getRawY()-photoDownY)<dp(10)){
   View block=blockDown;blockDown=null;long now=event.getEventTime();
   if(lastBlockTap==block&&java.util.Objects.equals(lastBlockRaw,collectionBlocks.get(block))&&now-lastBlockTime>=350&&now-lastBlockTime<=900&&Math.abs(event.getRawX()-lastBlockX)<dp(40)&&Math.abs(event.getRawY()-lastBlockY)<dp(40)){
    lastBlockTap=null;android.view.MotionEvent cancel=android.view.MotionEvent.obtain(event);cancel.setAction(android.view.MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();blockActions(block);return true;
   }
   lastBlockTap=block;lastBlockRaw=collectionBlocks.get(block);lastBlockTime=now;lastBlockX=event.getRawX();lastBlockY=event.getRawY();
  }else if(touchAction==android.view.MotionEvent.ACTION_UP||touchAction==android.view.MotionEvent.ACTION_CANCEL){lastBlockTap=null;blockDown=null;}
  boolean selecting=collectionTouchText!=null&&(collectionTouchText.hasSelection()||event.getEventTime()-event.getDownTime()>=android.view.ViewConfiguration.getLongPressTimeout());
  if(!selecting&&lectureScale!=null){lectureScale.onTouchEvent(event);if(lectureScale.isInProgress()||event.getPointerCount()>1)return true;}
  if(!selecting&&readerDetector!=null&&!tableTouchSequence&&blockDown==null&&!(touchAction==android.view.MotionEvent.ACTION_UP&&lastBlockTap!=null))readerDetector.onTouchEvent(event);
  boolean handled=super.dispatchTouchEvent(event);
  if(touchAction==android.view.MotionEvent.ACTION_UP&&collectionTouchText!=null){
   final TextView target=collectionTouchText;final String source=collectionTouchSource;

   collectionTouchText=null;
  }
  return handled;
 }
 void transferPosting(String sourceKey,boolean move){
  if(sourceKey==null||!prefs.contains(sourceKey))return;
  boolean toBook=!sourceKey.startsWith("m_");
  ArrayList<String> choices=new ArrayList<>();choices.add("Tanpa kategori");
  for(String cat:prefs.getString(toBook?"categories_m":"categories_n","").split("\\|"))if(!cat.trim().isEmpty()&&!choices.contains(cat.trim()))choices.add(cat.trim());
  String destination=toBook?"Maktabah":"Nota";
  new AlertDialog.Builder(this).setTitle((move?"Pindah ke ":"Salin ke ")+destination).setItems(choices.toArray(new String[0]),(dialog,index)->{
   String category=choices.get(index);
   new AlertDialog.Builder(this).setTitle(move?"Sahkan pindah":"Sahkan salin").setMessage(destination+" / "+category).setNegativeButton("Batal",null).setPositiveButton(move?"Pindah":"Salin",(confirm,w)->{
    if(!prefs.contains(sourceKey))return;
    stopAutoReading();
    String target=(toBook?"m_":"n_")+java.util.UUID.randomUUID().toString();
    android.content.SharedPreferences.Editor change=prefs.edit();
    change.putString(target,prefs.getString(sourceKey,""));
    for(java.util.Map.Entry<String,?> entry:prefs.getAll().entrySet()){
     String k=entry.getKey();if(!k.endsWith("_"+sourceKey)||k.startsWith("deleted_")||k.startsWith("trashed_at_"))continue;
     String dest=k.substring(0,k.length()-sourceKey.length())+target;Object val=entry.getValue();
     if(val instanceof String)change.putString(dest,(String)val);else if(val instanceof Long)change.putLong(dest,(Long)val);else if(val instanceof Integer)change.putInt(dest,(Integer)val);else if(val instanceof Boolean)change.putBoolean(dest,(Boolean)val);else if(val instanceof Float)change.putFloat(dest,(Float)val);
    }
    change.putString("cat_"+target,category).putLong("updated_"+target,System.currentTimeMillis()).putLong("created_"+target,move?prefs.getLong("created_"+sourceKey,prefs.getLong("updated_"+sourceKey,0L)):System.currentTimeMillis());
    if(move){change.putBoolean("deleted_"+sourceKey,true).putLong("trashed_at_"+sourceKey,System.currentTimeMillis());if(sourceKey.equals(prefs.getString("last_edited_key","")))change.putString("last_edited_key",target);}
    if(change.commit()){Toast.makeText(this,move?"Posting dipindahkan":"Posting disalin",Toast.LENGTH_SHORT).show();read(target);}else Toast.makeText(this,"Gagal menyimpan posting",Toast.LENGTH_LONG).show();
   }).show();
  }).setNegativeButton("Batal",null).show();
 }
 void duplicateNote(String sourceKey){
  if(sourceKey==null||!prefs.contains(sourceKey))return;
  String copyKey=(sourceKey.startsWith("m_")?"m_":"n_")+java.util.UUID.randomUUID().toString();
  String sourceTitle=prefs.getString("title_"+sourceKey,"");
  String copyTitle=(sourceTitle.isEmpty()?"Tanpa tajuk":sourceTitle)+" (Salinan)";
  boolean saved=prefs.edit().putString(copyKey,prefs.getString(sourceKey,""))
   .putString("title_"+copyKey,copyTitle)
   .putString("cat_"+copyKey,prefs.getString("cat_"+sourceKey,"Tanpa kategori"))
   .putLong("created_"+copyKey,System.currentTimeMillis()).putLong("updated_"+copyKey,System.currentTimeMillis()).commit();
  if(saved){android.widget.Toast.makeText(this,"Salinan berjaya dibuat",android.widget.Toast.LENGTH_SHORT).show();read(copyKey);}
  else android.widget.Toast.makeText(this,"Gagal membuat salinan",android.widget.Toast.LENGTH_LONG).show();
 }
 void confirmDelete(String key){
  new AlertDialog.Builder(this).setTitle("Alih ke Tong Sampah")
   .setMessage(isMatanBook(key)?("Kitab \""+prefs.getString("title_"+key,"Tanpa tajuk")+"\" bersama semua halaman akan dialihkan ke Tong Sampah. Semua rekod bacaan kitab ini akan dibuang. Kitab boleh dipulihkan melalui Tetapan > Tong sampah."):isTafsirBook(key)?"Kitab tafsir ini bersama kandungan semua ayatnya akan disembunyikan daripada Maktabah dan Compare. Boleh dipulihkan melalui Tetapan > Tong sampah.":"Nota atau kitab ini boleh dipulihkan semula melalui Tetapan > Tong sampah.")
   .setPositiveButton("Alih",(d,w)->{
    if(editor!=null&&key.equals(selected))save();
    android.content.SharedPreferences.Editor trashTx=prefs.edit().putBoolean("deleted_"+key,true).putLong("trashed_at_"+key,System.currentTimeMillis());
    if(isMatanBook(key)){org.json.JSONArray old=matanHistory(),next=new org.json.JSONArray();for(int i=0;i<old.length();i++){org.json.JSONObject item=old.optJSONObject(i);if(item!=null&&!key.equals(item.optString("book")))next.put(item);}trashTx.putString("dut_recent_reads",next.toString());}
    if(!trashTx.commit()){
     Toast.makeText(this,"Gagal mengalihkan nota",Toast.LENGTH_LONG).show();return;
    }
    editor=null;titleEditor=null;categoryPicker=null;saveIndicator=null;selected=null;
    if(sectionOpen)notesPage();else home();
   }).setNegativeButton("Batal",null).show();
 }
 void showTrash(){
  ArrayList<String> trash=new ArrayList<>();
  for(String k:prefs.getAll().keySet())
   if((k.startsWith("n_")||k.startsWith("m_"))&&prefs.getAll().get(k) instanceof String&&prefs.getBoolean("deleted_"+k,false))
    trash.add(k);
  Collections.sort(trash,(a,b)->Long.compare(prefs.getLong("trashed_at_"+b,0),prefs.getLong("trashed_at_"+a,0)));
  if(trash.isEmpty()){
   new AlertDialog.Builder(this).setTitle("Tong sampah").setMessage("Tiada nota atau kitab dipadam.")
    .setPositiveButton("Tutup",null).show();return;
  }
  String[] labels=new String[trash.size()];
  for(int i=0;i<trash.size();i++){
   String k=trash.get(i),title=prefs.getString("title_"+k,"").trim();
   labels[i]=(k.startsWith("m_")?"Kitab: ":"Nota: ")+(title.isEmpty()?"Tanpa tajuk":title);
  }
  new AlertDialog.Builder(this).setTitle("Tong sampah").setItems(labels,(dialog,index)->{
   String k=trash.get(index);
   new AlertDialog.Builder(this).setTitle(labels[index])
    .setItems(new String[]{"Pulihkan","Padam kekal"},(d,choice)->{
     if(choice==0){
      if(prefs.edit().remove("deleted_"+k).remove("trashed_at_"+k).commit()){
       Toast.makeText(this,"Nota berjaya dipulihkan",Toast.LENGTH_SHORT).show();
       if(sectionOpen)notesPage();
      }else Toast.makeText(this,"Pemulihan gagal",Toast.LENGTH_LONG).show();
      showTrash();
     }else{
      new AlertDialog.Builder(this).setTitle("Padam kekal?")
       .setMessage("Tindakan ini tidak boleh dibatalkan.")
       .setPositiveButton("Padam kekal",(a,b)->{
        android.content.SharedPreferences.Editor tx=prefs.edit().remove(k).remove("title_"+k)
         .remove("cat_"+k).remove("viewed_"+k).remove("updated_"+k).remove("pinned_"+k)
         .remove("trashed_at_"+k).remove("pdf_original_"+k).remove("pdf_page_"+k);
        if(!k.contains("_sample_"))tx.remove("deleted_"+k);
        if(tx.commit())Toast.makeText(this,"Dipadam kekal",Toast.LENGTH_SHORT).show();
        else Toast.makeText(this,"Gagal memadam",Toast.LENGTH_LONG).show();
        showTrash();
       }).setNegativeButton("Batal",null).show();
     }
    }).show();
  }).setNegativeButton("Tutup",null).show();
 }
 void finishEditingSafely(){finishEditingSafely(2);}
 private boolean flushEditorBeforeExit(){
  save();
  if(myNoteLocalText(selected)!=null||sideEditors.containsKey(selected)){return encodedEditorText().equals(myNoteLocalText(selected))&&prefs.edit().commit();}
  // Include the latest history snapshot in the same durable flush as the note.
  if(!saveHistoryVersion(false)){
   editorRevision++;
   if(saveIndicator!=null)saveIndicator.setText("⚠ Sejarah gagal");
   Toast.makeText(this,"Sejarah suntingan gagal disimpan. Editor dikekalkan.",Toast.LENGTH_LONG).show();
   return false;
  }
  // Persist queued autosave writes before leaving the editor.
  // If storage fails, retain the editor instead of presenting an unsaved reader.
  if(!prefs.edit().commit()){
   editorRevision++;
   android.util.Log.e("DinNote","Failed to persist note before leaving editor");
   if(saveIndicator!=null)saveIndicator.setText("⚠ Simpan gagal");
   Toast.makeText(this,"Simpanan gagal. Cuba tekan Selesai sekali lagi.",Toast.LENGTH_LONG).show();
   return false;
  }
  return true;
 }
 void finishEditingSafely(int targetMode){
  if(editor==null||!flushEditorBeforeExit())return;
  final long checkpoint=editorRevision;
  final EditText oldEditor=editor;
  final EditText oldTitle=titleEditor;
  // Disconnect the IME from editable views before replacing the activity content.
  android.view.inputmethod.InputMethodManager imm=(android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
  if(imm!=null){android.os.IBinder token=oldEditor.getWindowToken();if(token!=null)imm.hideSoftInputFromWindow(token,0);}
  oldEditor.clearFocus();
  if(oldTitle!=null)oldTitle.clearFocus();
  oldEditor.setOnFocusChangeListener(null);
  readerDetector=null;
  // Let the keyboard and selection controller finish their current event.
  oldEditor.postDelayed(()->{
   if(isFinishing()||isDestroyed()||editor!=oldEditor)return;
   if(editorRevision!=checkpoint&&!flushEditorBeforeExit())return;
   final String finishedKey=selected;
   editor=null;titleEditor=null;saveIndicator=null;categoryPicker=null;
   if(myNoteLocalText(finishedKey)!=null){selected=null;returnLocalEditor(finishedKey);}
   else if(finishedKey!=null&&finishedKey.equals(hafazanEditKey)){
    hafazanEditKey=null;
    showHafazan(finishedKey,hafazanEditScroll,true);
   }else if(isTafsirVerseKey(finishedKey)){
    openSharedTafsirVerse(finishedKey,false);
   }else if(finishedKey!=null){prefs.edit().putBoolean("reader_safe_scroll_"+finishedKey,true).apply();if(isLectureTemplate(prefs.getString(finishedKey,""))){switchLectureView(finishedKey,targetMode==0?0:targetMode==3?3:2);}else read(finishedKey);}
   else if(sectionOpen)notesPage();else home();
  },180);
 }
 static final java.util.regex.Pattern NUMBERED_COMMENTARY_ITEM=java.util.regex.Pattern.compile("^\\s*(\\p{Nd}+)\\)\\s+(.*)$");
 boolean numberedCommentaryBoundary(String line){
  String plain=formattedReadingText(line).toString().trim();
  return plain.startsWith("##")||plain.startsWith("\u2063")||plain.matches("(?i)---[A-Z]+---")||lectureHeadingPattern().matcher(plain).matches();
 }
 int commentaryLineAt(CharSequence source,int offset){
  int line=0;for(int i=0;i<Math.min(source.length(),Math.max(0,offset));i++)if(source.charAt(i)=='\n')line++;return line;
 }
 void editNumberedCommentaries(){
  if(editor==null)return;
  editNumberedCommentaries(editor,editor.getSelectionStart(),editor.getSelectionEnd(),false);
 }
 void editNumberedCommentaries(EditText target,int selectionStart,int selectionEnd,boolean requireSelection){
  if(target==null||editor!=target)return;
  CharSequence current=target.getText();
  int lo=Math.min(selectionStart,selectionEnd),hi=Math.max(selectionStart,selectionEnd);
  if(lo<0||hi>current.length())return;
  boolean chosen=hi>lo;
  if(requireSelection&&!chosen){Toast.makeText(this,"Pilih teks Huraian Bernombor dahulu.",Toast.LENGTH_SHORT).show();return;}
  int firstLine=commentaryLineAt(current,lo),lastLine=commentaryLineAt(current,chosen?hi-1:lo);
  save();final String key=selected;
  if(key==null)return;
  String[] lines=encodedEditorText().split("\\n",-1);
  firstLine=Math.min(firstLine,lines.length-1);lastLine=Math.min(lastLine,lines.length-1);
  int from=firstLine,to=lastLine+1;
  if(!chosen){
   while(from>0&&!numberedCommentaryBoundary(lines[from]))from--;
   if(numberedCommentaryBoundary(lines[from]))from++;
   to=from;while(to<lines.length&&!numberedCommentaryBoundary(lines[to]))to++;
  }else{
   // A selected title can introduce the list; never cross a second topic boundary.
   while(from<to&&(lines[from].trim().isEmpty()||numberedCommentaryBoundary(lines[from])))from++;
   for(int i=from;i<to;i++)if(numberedCommentaryBoundary(lines[i])){to=i;break;}
  }
  ArrayList<Integer> positions=new ArrayList<>();ArrayList<String> labels=new ArrayList<>();
  for(int i=from;i<to;i++){
   String plain=formattedReadingText(lines[i]).toString();
   java.util.regex.Matcher m=NUMBERED_COMMENTARY_ITEM.matcher(plain);
   if(m.matches()){positions.add(i);labels.add(m.group(1)+") "+m.group(2));}
  }
  if(positions.isEmpty()){new AlertDialog.Builder(this).setTitle("Huraian Bernombor").setMessage("Tiada senarai bernombor dalam bahagian ini. Pilih teks seperti 1) Pertama, 2) Kedua dan seterusnya.").setPositiveButton("Faham",null).show();return;}
  new AlertDialog.Builder(this).setTitle("Huraian Bernombor").setItems(labels.toArray(new String[0]),(d,which)->{
   // Retain the existing absolute line keys so previous commentaries are not deleted.
   String commentaryKey="syarahan_"+key+"_"+positions.get(which);
   EditText detail=new EditText(this);detail.setMinLines(4);detail.setMaxLines(12);detail.setGravity(Gravity.TOP);detail.setHint("Tulis huraian…");detail.setText(prefs.getString(commentaryKey,""));
   new AlertDialog.Builder(this).setTitle(labels.get(which)).setView(detail).setPositiveButton("Simpan",(dd,w)->{prefs.edit().putString(commentaryKey,detail.getText().toString()).apply();Toast.makeText(this,"Huraian disimpan",Toast.LENGTH_SHORT).show();}).setNegativeButton("Batal",null).show();
  }).setNegativeButton("Tutup",null).show();
 }
 void showNoteCreationMenu(){
  showNewNoteTree();
 }
 void saveLectureTemplate(String key,ArrayList<String> names){
  EditText input=new EditText(this);input.setSingleLine(true);input.setHint("Nama template");
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Simpan Sebagai Template").setView(input).setNegativeButton("Batal",null).setPositiveButton("Simpan",null).create();
  dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(w->{
   String name=input.getText().toString().trim();if(name.isEmpty()){input.setError("Masukkan nama template");return;}
   StringBuilder structure=new StringBuilder();org.json.JSONObject groups=new org.json.JSONObject();
   for(String sub:names){structure.append("\u2063#").append(sub).append("\n\n\n");String cat=prefs.getString("lecture_group_"+key+"_"+sub,"");if(!cat.isEmpty())try{groups.put(sub,cat);}catch(org.json.JSONException ignored){}}
   if(structure.length()==0){input.setError("Tiada subtopik untuk disimpan");return;}
   boolean saved=prefs.edit().putString("lecture_template_body_"+name,structure.toString()).putString("lecture_template_groups_"+name,groups.toString()).commit();
   if(saved){dialog.dismiss();Toast.makeText(this,"Template disimpan: "+name,Toast.LENGTH_LONG).show();}else input.setError("Simpan gagal. Cuba lagi.");
  }));dialog.show();
 }
 void showNewNoteTree(){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(12),dp(8),dp(12),dp(4));
  TextView heading=text("◇  Nota Baharu",17);heading.setTextColor(0xff216e4e);heading.setTypeface(null,android.graphics.Typeface.BOLD);panel.addView(heading);
  ScrollView scroll=new ScrollView(this);LinearLayout tree=new LinearLayout(this);tree.setOrientation(1);scroll.addView(tree);panel.addView(scroll,new LinearLayout.LayoutParams(-1,-2));
  AlertDialog dialog=new AlertDialog.Builder(this).setView(panel).setNegativeButton("Batal",null).create();
  LinearLayout general=newNoteTreeBox(tree);addNewNoteTreeRow(general,"","Nota Umum",0,()->{dialog.dismiss();edit(null);},null);
  LinearLayout lectureBox=newNoteTreeBox(tree);LinearLayout lecture=new LinearLayout(this);lecture.setOrientation(1);
  TextView lectureLabel=addNewNoteTreeRow(lectureBox,"","▾ Nota Kuliah",0,()->{},null);
  lectureBox.addView(lecture);lectureLabel.setOnClickListener(v->{boolean open=lecture.getVisibility()!=View.VISIBLE;lecture.setVisibility(open?View.VISIBLE:View.GONE);lectureLabel.setText((open?"▾ ":"▸ ")+"Nota Kuliah");});
  addNewNoteTreeRow(lecture,"├─","Template Asal",1,()->{dialog.dismiss();createLectureTemplateWith(null,false);},()->{dialog.dismiss();manageOriginalTemplate();});
  LinearLayout personal=new LinearLayout(this);personal.setOrientation(1);
  TextView personalLabel=addNewNoteTreeRow(lecture,"├─","▾ Template Saya",1,()->{},null);
  lecture.addView(personal);personalLabel.setOnClickListener(v->{boolean open=personal.getVisibility()!=View.VISIBLE;personal.setVisibility(open?View.VISIBLE:View.GONE);personalLabel.setText((open?"▾ ":"▸ ")+"Template Saya");});
  ArrayList<String> names=new ArrayList<>();for(String k:prefs.getAll().keySet())if(k.startsWith("lecture_template_body_"))names.add(k.substring("lecture_template_body_".length()));java.util.Collections.sort(names);
  for(String name:names)addNewNoteTreeRow(personal,"├─",name,2,()->{dialog.dismiss();createLectureTemplateWith(name,false);},()->{dialog.dismiss();managePersonalTemplate(name);});
  addNewNoteTreeRow(personal,"└─","＋ Tambah Template",2,()->{dialog.dismiss();addPersonalTemplate();},null);
  addNewNoteTreeRow(lecture,"└─","Template Kosong",1,()->{dialog.dismiss();createLectureTemplateWith(null,true);},null);
  LinearLayout smart=newNoteTreeBox(panel);addNewNoteTreeRow(smart,"","Smart Import",0,()->{dialog.dismiss();showAutoLectureImport();},null);
  dialog.show();android.view.Window window=dialog.getWindow();if(window!=null){android.graphics.drawable.GradientDrawable frame=pageGlow(0xfff8faf7,0xffcbb77e,14);window.setBackgroundDrawable(frame);window.setLayout(Math.min(getResources().getDisplayMetrics().widthPixels-dp(32),dp(340)),-2);}
  scroll.getLayoutParams().height=Math.min(dp(360),dp(32)*(6+names.size())+dp(16));scroll.requestLayout();
 }
 TextView addNewNoteTreeRow(LinearLayout parent,String branch,String name,int depth,Runnable action,Runnable manage){
  LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(4+depth*18),0,dp(4),0);parent.addView(row,new LinearLayout.LayoutParams(-1,dp(32)));
  TextView line=text(branch,14);line.setPadding(0,0,0,0);line.setTypeface(android.graphics.Typeface.MONOSPACE);line.setTextColor(0xffb59a55);row.addView(line,new LinearLayout.LayoutParams(dp(branch.isEmpty()?4:24),-2));
  TextView label=text(name,14);label.setPadding(0,0,0,0);label.setSingleLine(true);label.setEllipsize(android.text.TextUtils.TruncateAt.END);label.setTextColor(0xff216e4e);label.setGravity(Gravity.CENTER_VERTICAL);row.addView(label,new LinearLayout.LayoutParams(0,-1,1f));label.setOnClickListener(v->action.run());line.setOnClickListener(v->label.performClick());
  if(manage!=null){TextView options=text("⋮",19);options.setPadding(0,0,0,0);options.setGravity(Gravity.CENTER);options.setTextColor(0xff719384);row.addView(options,new LinearLayout.LayoutParams(dp(32),-1));options.setContentDescription("Urus template "+name);options.setOnClickListener(v->manage.run());}
  return label;
 }
 LinearLayout newNoteTreeBox(LinearLayout parent){
  LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(4),dp(2),dp(4),dp(2));box.setBackground(rounded(0xfffdfcf8,0xffc7b47e,8));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(4);parent.addView(box,lp);return box;
 }
 void createLectureTemplate(){
  showCreationChoices("Template Nota Kuliah",new ArrayList<>(java.util.Arrays.asList("Template Asal","Template Saya","Template Kosong","Auto Import Nota Kuliah")),i->{
   if(i==0)createLectureTemplateWith(null,false);
   else if(i==2)createLectureTemplateWith(null,true);
   else if(i==3)showAutoLectureImport();
   else{ArrayList<String> templates=new ArrayList<>();for(String k:prefs.getAll().keySet())if(k.startsWith("lecture_template_body_"))templates.add(k.substring("lecture_template_body_".length()));java.util.Collections.sort(templates);showPersonalTemplates(templates);}
  });
 }
 void showPersonalTemplates(ArrayList<String> templates){
  ArrayList<String> choices=new ArrayList<>(templates);choices.add("＋ Tambah Template");
  showCreationChoices("Template Saya",choices,i->{if(i==templates.size())addPersonalTemplate();else createLectureTemplateWith(templates.get(i),false);},i->{if(i<templates.size())managePersonalTemplate(templates.get(i));});
 }
 void managePersonalTemplate(String name){
  new AlertDialog.Builder(this).setTitle(name).setItems(new String[]{"Edit Template","Tukar Nama","Padam Template"},(d,i)->{
   if(i==0){editPersonalTemplate(name);return;}
   if(i==1){EditText input=new EditText(this);input.setSingleLine(true);input.setText(name);new AlertDialog.Builder(this).setTitle("Tukar Nama Template").setView(input).setNegativeButton("Batal",null).setPositiveButton("Simpan",(dd,w)->{
    String next=input.getText().toString().trim();if(next.isEmpty()||next.equals(name))return;if(prefs.contains("lecture_template_body_"+next)){Toast.makeText(this,"Nama template sudah digunakan",Toast.LENGTH_SHORT).show();return;}
    boolean ok=prefs.edit().putString("lecture_template_body_"+next,prefs.getString("lecture_template_body_"+name,"")).putString("lecture_template_groups_"+next,prefs.getString("lecture_template_groups_"+name,"{}")).remove("lecture_template_body_"+name).remove("lecture_template_groups_"+name).commit();Toast.makeText(this,ok?"Nama ditukar":"Simpan gagal",Toast.LENGTH_SHORT).show();openPersonalTemplateList();
   }).show();}else new AlertDialog.Builder(this).setTitle("Padam Template?").setMessage(name+" — Nota kuliah sedia ada tidak dipadam.").setNegativeButton("Batal",null).setPositiveButton("Padam",(dd,w)->{boolean ok=prefs.edit().remove("lecture_template_body_"+name).remove("lecture_template_groups_"+name).commit();Toast.makeText(this,ok?"Template dipadam":"Padam gagal",Toast.LENGTH_SHORT).show();openPersonalTemplateList();}).show();
  }).setNegativeButton("Batal",null).show();
 }
 void addPersonalTemplate(){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(16),dp(8),dp(16),dp(8));
  EditText nameInput=new EditText(this);nameInput.setSingleLine(true);nameInput.setHint("Nama template");panel.addView(nameInput);
  TextView hint=text("Satu subtopik setiap baris. # Nama kategori untuk kumpulan. Paste kod template di bawah.",13);panel.addView(hint);
  EditText input=new EditText(this);input.setGravity(Gravity.TOP);input.setHint("Struktur template");input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);panel.addView(input,new LinearLayout.LayoutParams(-1,dp(200)));
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Tambah Template").setView(panel).setNegativeButton("Batal",(d,w)->openPersonalTemplateList()).setPositiveButton("Simpan",null).create();
  dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(w->{
   String name=nameInput.getText().toString().trim();if(name.isEmpty()){nameInput.setError("Masukkan nama template");return;}if(prefs.contains("lecture_template_body_"+name)){nameInput.setError("Nama template sudah digunakan");return;}
   StringBuilder body=new StringBuilder();org.json.JSONObject groups=new org.json.JSONObject();java.util.HashSet<String> seen=new java.util.HashSet<>();String category="";
   for(String line:input.getText().toString().split("\\r?\\n")){String sub=line.trim();if(sub.isEmpty())continue;if(sub.equals("#")||sub.startsWith("# ")){category=sub.substring(1).trim();continue;}sub=sub.replaceFirst("^#{1,2}[ \\t]*","").trim();if(sub.isEmpty()||sub.indexOf('\u2063')>=0||!seen.add(sub)){input.setError("Tajuk tidak sah atau berulang: "+sub);return;}body.append("\u2063#").append(sub).append("\n\n\n");if(!category.isEmpty())try{groups.put(sub,category);}catch(org.json.JSONException e){input.setError("Kategori tidak sah");return;}}
   if(seen.isEmpty()){input.setError("Masukkan sekurang-kurangnya satu subtopik");return;}
   boolean ok=prefs.edit().putString("lecture_template_body_"+name,body.toString()).putString("lecture_template_groups_"+name,groups.toString()).commit();
   if(!ok){input.setError("Simpan gagal");return;}dialog.dismiss();Toast.makeText(this,"Template disimpan",Toast.LENGTH_SHORT).show();openPersonalTemplateList();
  }));dialog.show();
 }
 String originalLectureBody(){return "\u2063#Muqaddimah\n\n\n\u2063#Ayat al-Quran\n\n\n\u2063#Hadis Nabawi\n\n\n\u2063#Nukilan Ulama\n\n\n\u2063#Kisah Renungan\n\n\n\u2063#Kefaqihan\n\n\n\u2063#Muhasabah\n\n\n\u2063#Penutup\n\n\n";}
 String originalLectureGroups(){return "{\"Muqaddimah\":\"Pembukaan\",\"Ayat al-Quran\":\"Pengisian Ilmiah\",\"Hadis Nabawi\":\"Pengisian Ilmiah\",\"Nukilan Ulama\":\"Pengisian Ilmiah\",\"Kisah Renungan\":\"Pendidikan Hati\",\"Kefaqihan\":\"Pengukuhan Ilmu\",\"Muhasabah\":\"Penghayatan\",\"Penutup\":\"Penghayatan\"}";}
 void manageOriginalTemplate(){new AlertDialog.Builder(this).setTitle("Template Asal").setItems(new String[]{"Edit Template Asal","Pulihkan Template Asal"},(d,w)->{if(w==0)editPersonalTemplate(null);else new AlertDialog.Builder(this).setMessage("Pulihkan struktur asal 8 subtopik? Nota sedia ada tidak berubah.").setNegativeButton("Batal",(x,y)->showNewNoteTree()).setPositiveButton("Pulihkan",(x,y)->{prefs.edit().remove("lecture_original_body").remove("lecture_original_groups").apply();showNewNoteTree();}).show();}).setNegativeButton("Batal",(d,w)->showNewNoteTree()).show();}
 void editPersonalTemplate(String name){
  boolean asal=name==null;String bodyKey=asal?"lecture_original_body":"lecture_template_body_"+name;String groupKey=asal?"lecture_original_groups":"lecture_template_groups_"+name;String defaultBody=asal?originalLectureBody():"";String defaultGroups=asal?originalLectureGroups():"{}";String original=prefs.getString(bodyKey,defaultBody);
  String originalGroups=prefs.getString(groupKey,defaultGroups);
  org.json.JSONObject oldGroups;try{oldGroups=new org.json.JSONObject(originalGroups);}catch(org.json.JSONException e){oldGroups=new org.json.JSONObject();}
  StringBuilder initial=new StringBuilder();String previous="";
  java.util.regex.Matcher matcher=lectureHeadingPattern(original).matcher(original);
  while(matcher.find()){String sub=matcher.group(1).trim();String cat=oldGroups.optString(sub,"");if(!cat.equals(previous)){initial.append("# ").append(cat).append("\n");previous=cat;}initial.append(sub).append("\n");}
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(16),dp(8),dp(16),dp(8));
  TextView hint=text("Satu subtopik setiap baris. Gunakan # Nama kategori untuk kumpulan; # sahaja untuk tanpa kategori. Tambah, padam atau susun semula baris. Nota lama tidak berubah.",13);panel.addView(hint);
  EditText input=new EditText(this);input.setGravity(Gravity.TOP);input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);input.setText(initial.toString());panel.addView(input,new LinearLayout.LayoutParams(-1,dp(240)));
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Edit Template: "+(asal?"Template Asal":name)).setView(panel).setNegativeButton("Batal",(d,w)->{if(asal)showNewNoteTree();else openPersonalTemplateList();}).setPositiveButton("Simpan",null).create();
  dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(w->{
   StringBuilder body=new StringBuilder();org.json.JSONObject groups=new org.json.JSONObject();java.util.HashSet<String> seen=new java.util.HashSet<>();String category="";
   for(String line:input.getText().toString().split("\\r?\\n")){String sub=line.trim();if(sub.isEmpty())continue;if(sub.equals("#")||sub.startsWith("# ")){category=sub.substring(1).trim();continue;}sub=sub.replaceFirst("^#{1,2}[ \\t]*","").trim();if(sub.isEmpty()||sub.indexOf('\u2063')>=0||!seen.add(sub)){input.setError("Tajuk tidak sah atau berulang: "+sub);return;}body.append("\u2063#").append(sub).append("\n\n\n");if(!category.isEmpty())try{groups.put(sub,category);}catch(org.json.JSONException e){input.setError("Kategori tidak sah");return;}}
   if(seen.isEmpty()){input.setError("Masukkan sekurang-kurangnya satu subtopik");return;}
   if(!original.equals(prefs.getString(bodyKey,defaultBody))||!originalGroups.equals(prefs.getString(groupKey,defaultGroups))){input.setError("Template telah berubah. Buka semula.");return;}
   boolean ok=prefs.edit().putString(bodyKey,body.toString()).putString(groupKey,groups.toString()).commit();
   if(!ok){input.setError("Simpan gagal");return;}dialog.dismiss();Toast.makeText(this,"Template dikemas kini",Toast.LENGTH_SHORT).show();if(asal)showNewNoteTree();else openPersonalTemplateList();
  }));dialog.show();
 }
 void openPersonalTemplateList(){ArrayList<String> names=new ArrayList<>();for(String k:prefs.getAll().keySet())if(k.startsWith("lecture_template_body_"))names.add(k.substring("lecture_template_body_".length()));java.util.Collections.sort(names);showPersonalTemplates(names);}
 void showCreationChoices(String title,ArrayList<String> templates,java.util.function.IntConsumer choice){showCreationChoices(title,templates,choice,null);}
 void showCreationChoices(String title,ArrayList<String> templates,java.util.function.IntConsumer choice,java.util.function.IntConsumer manage){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(14),dp(12),dp(14),dp(8));
  TextView heading=text("◇  "+title,17);heading.setTextColor(0xff216e4e);heading.setTypeface(null,android.graphics.Typeface.BOLD);heading.setPadding(dp(4),0,0,dp(10));panel.addView(heading);
  AlertDialog dialog=new AlertDialog.Builder(this).setView(panel).create();
  ScrollView scroll=new ScrollView(this);LinearLayout list=new LinearLayout(this);list.setOrientation(1);scroll.addView(list);panel.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(dp(320),(dp(44)+dp(2))*templates.size())));
  for(int i=0;i<templates.size();i++){final int index=i;String name=templates.get(i);
   LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setMinimumHeight(dp(44));row.setPadding(dp(10),0,dp(8),0);row.setBackground(floatingActionItem(false));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(44));lp.bottomMargin=dp(2);list.addView(row,lp);
   TextView mark=text("❖",15);mark.setTextColor(0xffb59a55);row.addView(mark);
   TextView label=text(name,15);label.setTextColor(0xff216e4e);label.setPadding(dp(9),0,0,0);row.addView(label,new LinearLayout.LayoutParams(0,-2,1f));
   if(manage!=null&&index<templates.size()-1){TextView options=text("⋮",20);options.setTextColor(0xff719384);options.setGravity(Gravity.CENTER);options.setContentDescription("Urus template "+name);row.addView(options,new LinearLayout.LayoutParams(dp(40),-1));options.setOnClickListener(v->{dialog.dismiss();manage.accept(index);});}
   TextView arrow=text("›",19);arrow.setTextColor(0xff719384);arrow.setGravity(Gravity.CENTER);arrow.setPadding(0,0,0,0);row.addView(arrow,new LinearLayout.LayoutParams(dp(24),-1));applyTouchFeedback(row);row.setOnClickListener(v->{dialog.dismiss();choice.accept(index);});if(manage!=null)row.setOnLongClickListener(v->{if(index==templates.size()-1)return false;dialog.dismiss();manage.accept(index);return true;});
  }
  TextView cancel=text("Batal",14);cancel.setTextColor(0xff216e4e);cancel.setGravity(Gravity.RIGHT);cancel.setPadding(dp(8),dp(8),dp(4),dp(6));panel.addView(cancel);cancel.setOnClickListener(v->dialog.dismiss());
  dialog.show();android.view.Window window=dialog.getWindow();if(window!=null){styleFloatingActionWindow(window);window.setLayout(Math.min(getResources().getDisplayMetrics().widthPixels-dp(32),dp(340)),-2);}
 }
 void showAutoLectureImport(){
  ArrayList<String> choices=new ArrayList<>();choices.add("Template Asal");ArrayList<String> personal=new ArrayList<>();for(String k:prefs.getAll().keySet())if(k.startsWith("lecture_template_body_"))personal.add(k.substring("lecture_template_body_".length()));java.util.Collections.sort(personal);choices.addAll(personal);
  showCreationChoices("Pilih Template Import",choices,i->showAutoLectureImport(i==0?null:personal.get(i-1)));
 }
 void showAutoLectureImport(String template){
  final String[] defaults={"Muqaddimah","Ayat al-Quran","Hadis Nabawi","Nukilan Ulama","Kisah Renungan","Kefaqihan","Muhasabah","Penutup"};
  ArrayList<String> selected=new ArrayList<>();if(template!=null){java.util.regex.Matcher m=lectureHeadingPattern(prefs.getString("lecture_template_body_"+template,"")).matcher(prefs.getString("lecture_template_body_"+template,""));while(m.find())selected.add(m.group(1).trim());}else selected.addAll(java.util.Arrays.asList(defaults));
  if(selected.isEmpty()){Toast.makeText(this,"Template kosong",Toast.LENGTH_SHORT).show();return;}
  final String[] names=selected.toArray(new String[0]);final org.json.JSONObject groups;try{groups=new org.json.JSONObject(template==null?"{}":prefs.getString("lecture_template_groups_"+template,"{}"));}catch(org.json.JSONException e){Toast.makeText(this,"Kategori template tidak sah",Toast.LENGTH_SHORT).show();return;}
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(16),dp(8),dp(16),dp(8));
  EditText title=new EditText(this);title.setSingleLine(true);title.setHint("Tajuk kuliah");panel.addView(title);
  EditText source=new EditText(this);source.setGravity(Gravity.TOP);source.setHint("Paste keseluruhan nota kuliah di sini");source.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);panel.addView(source,new LinearLayout.LayoutParams(-1,dp(180)));
  AlertDialog input=new AlertDialog.Builder(this).setTitle("Auto Import Nota Kuliah").setView(panel).setNegativeButton("Batal",null).setPositiveButton("Pratonton",null).create();
  input.setOnShowListener(v->input.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x->{
   String name=title.getText().toString().trim();if(name.isEmpty()){title.setError("Masukkan tajuk");return;}
   StringBuilder[] parts=new StringBuilder[names.length];for(int i=0;i<parts.length;i++)parts[i]=new StringBuilder();
   int current=-1;boolean[] seen=new boolean[names.length];StringBuilder unmatched=new StringBuilder();
   for(String line:source.getText().toString().replace("\r\n","\n").replace('\r','\n').split("\n",-1)){
    String h=line.trim().replaceFirst("^[#\\s]+","").replaceFirst("^\\*\\*","").replaceFirst("\\*\\*$","").trim();
    int found=-1;for(int i=0;i<names.length;i++)if(h.equalsIgnoreCase(names[i])||(names[i].equalsIgnoreCase("Matan Hadith")&&h.equalsIgnoreCase("Hadith Hukum"))||(names[i].equalsIgnoreCase("Huraian Hadith")&&h.equalsIgnoreCase("Huraian"))){found=i;break;}
    if(found>=0){current=found;seen[found]=true;continue;}
    boolean category=false;java.util.Iterator<String> cats=groups.keys();while(cats.hasNext())if(h.equalsIgnoreCase(groups.optString(cats.next())))category=true;
    if(category||(template==null&&h.matches("(?i)Pembukaan|Pengisian Ilmiah|Pendidikan Hati|Pengukuhan Ilmu|Penghayatan")))continue;
    if(current<0)unmatched.append(line).append('\n');else parts[current].append(line).append('\n');
   }
   int count=0;for(boolean b:seen)if(b)count++;
   if(count==0){source.setError("Tiada tajuk subtopik dikenali");return;}
   StringBuilder body=new StringBuilder();StringBuilder preview=new StringBuilder();
   if(unmatched.toString().trim().length()>0)parts[0].insert(0,unmatched.toString()+"\n");
   for(int i=0;i<names.length;i++){String content=parts[i].toString().trim().replaceAll("\\n[\\t ]*\\n(?:[\\t ]*\\n)*","\n");body.append("\u2063#").append(names[i]).append("\n\n").append(content).append("\n\n");preview.append(names[i]).append(content.isEmpty()?" — kosong":" — "+content.length()+" aksara").append("\n");}
   TextView detail=text(count+"/"+names.length+" tajuk dikesan\n\n"+preview+"\nTeks sebelum tajuk pertama disimpan dalam Muqaddimah. Nota baharu akan dicipta.",14);detail.setPadding(dp(16),dp(8),dp(16),dp(8));ScrollView scroll=new ScrollView(this);scroll.addView(detail);
   new AlertDialog.Builder(this).setTitle("Pratonton Import").setView(scroll).setNegativeButton("Semak semula",null).setPositiveButton("Import",(d,w)->{
    String key="n_"+java.util.UUID.randomUUID().toString();
    android.content.SharedPreferences.Editor changes=prefs.edit();if(template!=null){changes.putBoolean("custom_groups_"+key,true);for(String sub:names)changes.putString("lecture_group_"+key+"_"+sub,groups.optString(sub,""));}
    boolean ok=changes.putString(key,body.toString()).putString("title_"+key,name).putString("cat_"+key,"Tanpa kategori").putLong("created_"+key,System.currentTimeMillis()).putLong("updated_"+key,System.currentTimeMillis()).commit();
    if(ok){input.dismiss();maktabah=false;try{readContentSafely(key);}catch(Exception failure){showReaderRecovery(key,failure);}}else Toast.makeText(this,"Simpan gagal",Toast.LENGTH_SHORT).show();
   }).show();
  }));input.show();
 }
 void createLectureTemplateWith(String template,boolean blank){
  EditText title=new EditText(this);title.setSingleLine(true);title.setHint("Tajuk kuliah");
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Nota Kuliah").setView(title).setNegativeButton("Batal",null).setPositiveButton("Cipta",null).create();
  dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x->{
   String name=title.getText().toString().trim();if(name.isEmpty()){title.setError("Masukkan tajuk");return;}
   String key="n_"+java.util.UUID.randomUUID().toString();
   String body="\u2063#Muqaddimah\n\n\n\u2063#Ayat al-Quran\n\n\n\u2063#Hadis Nabawi\n\n\n\u2063#Nukilan Ulama\n\n\n\u2063#Kisah Renungan\n\n\n\u2063#Kefaqihan\n\n\n\u2063#Muhasabah\n\n\n\u2063#Penutup\n\n\n";
   if(blank)body="\u2063#Subtopik 1\n\n\n";else if(template!=null)body=prefs.getString("lecture_template_body_"+template,body);
   android.content.SharedPreferences.Editor changes=prefs.edit();
   boolean customOriginal=!blank&&template==null&&prefs.contains("lecture_original_body");if(customOriginal)body=prefs.getString("lecture_original_body",body);if(blank||template!=null||customOriginal)changes.putBoolean("custom_groups_"+key,true);
   if(template!=null||customOriginal)try{org.json.JSONObject groups=new org.json.JSONObject(customOriginal?prefs.getString("lecture_original_groups",originalLectureGroups()):prefs.getString("lecture_template_groups_"+template,"{}"));java.util.Iterator<String> it=groups.keys();while(it.hasNext()){String sub=it.next();changes.putString("lecture_group_"+key+"_"+sub,groups.getString(sub));}}catch(org.json.JSONException ignored){}
   body=standardizeNewLectureHeadings(body);
   boolean ok=changes.putString(key,body).putString("title_"+key,name).putString("cat_"+key,"Tanpa kategori").putLong("created_"+key,System.currentTimeMillis()).putLong("updated_"+key,System.currentTimeMillis()).commit();
   if(ok){dialog.dismiss();maktabah=false;try{readContentSafely(key);}catch(Exception failure){showReaderRecovery(key,failure);}}else Toast.makeText(this,"Simpan gagal",Toast.LENGTH_SHORT).show();
  }));dialog.show();
 }
 void edit(String key){edit(key,-1);}
 void edit(String key,int boxIndex){
  hafazanEditKey=null;
  if(isMatanBook(key)){openMatanLastRead(key);return;}
  if(isTafsirBook(key)){showTafsirIndex(key);return;}
  try{editContentSafely(key,boxIndex);}
  catch(Exception failure){
   android.util.Log.e("DinNote","Editor failed to open "+key,failure);
   // Do not delete or rewrite a damaged note. Offer recovery and backup.
   showReaderRecovery(key,failure);
  }
 }
 String standardizeNewLectureHeadings(String source){
  java.util.regex.Matcher m=lectureHeadingPattern(source).matcher(source);
  StringBuffer out=new StringBuffer();
  while(m.find())m.appendReplacement(out,java.util.regex.Matcher.quoteReplacement("\u2063#"+m.group(1).trim()));
  m.appendTail(out);return out.toString();
 }
 String markLectureHeadings(String source){
  java.util.regex.Matcher m=lectureHeadingPattern(source).matcher(source);
  StringBuffer out=new StringBuffer();
  while(m.find()){String original=m.group();boolean explicitHash=original.replace("\u2063","").replace("<b>","").trim().startsWith("#");m.appendReplacement(out,java.util.regex.Matcher.quoteReplacement(explicitHash?original:"\u2063"+m.group(1)));}
  m.appendTail(out);return out.toString();
 }
 void preserveLectureHeading(EditText active){
  android.text.InputFilter guard=(source,start,end,dest,dstart,dend)->{
   if(dstart>=dend)return null;
   String removed=dest.subSequence(dstart,dend).toString();
   if(removed.indexOf('\u2063')<0)return null;
   String replacement=source.subSequence(start,end).toString();
   if(replacement.indexOf('\u2063')>=0)return null;
   if(replacement.isEmpty())return null;
   if(removed.indexOf('\n')>=0)return null;
   return "\u2063"+replacement;
  };
  android.text.InputFilter[] old=active.getFilters();
  android.text.InputFilter[] next=java.util.Arrays.copyOf(old,old.length+1);next[old.length]=guard;active.setFilters(next);
 }
 void compactFormatButtons(LinearLayout formatBar,boolean compact){
  formatBar.setPadding(dp(compact?1:5),dp(2),dp(compact?1:5),dp(2));
  for(int i=0;i<formatBar.getChildCount();i++){
   View child=formatBar.getChildAt(i);
   if(!(child instanceof Button)||!(child.getLayoutParams() instanceof LinearLayout.LayoutParams))continue;
   LinearLayout.LayoutParams p=(LinearLayout.LayoutParams)child.getLayoutParams();
   p.setMargins(dp(compact?2:3),dp(3),dp(compact?2:3),dp(3));
   child.setLayoutParams(p);child.setPadding(dp(compact?7:8),dp(2),dp(compact?7:8),dp(2));
  }
 }
 void chooseStudyReference(){
  if(editor==null)return;
  if(homeWindowWidthDp()<600){Toast.makeText(this,"Buka skrin Unfold untuk Dual View",Toast.LENGTH_SHORT).show();return;}
  if(editor.getParent() instanceof LinearLayout && "study_split".equals(((View)editor.getParent()).getTag())){closeStudyReference();return;}
  ArrayList<String> keys=new ArrayList<>(),labels=new ArrayList<>();
  for(String k:prefs.getAll().keySet())if(k.startsWith("m_")&&prefs.getAll().get(k) instanceof String&&!prefs.getBoolean("deleted_"+k,false)){keys.add(k);labels.add(prefs.getString("title_"+k,"Tanpa tajuk"));}
  if(keys.isEmpty()){Toast.makeText(this,"Tiada kitab dalam Maktabah",Toast.LENGTH_SHORT).show();return;}
  final EditText active=editor;
  new AlertDialog.Builder(this).setTitle("Pilih kitab rujukan").setItems(labels.toArray(new String[0]),(d,i)->{if(editor==active)openStudyReference(keys.get(i));}).setNegativeButton("Batal",null).show();
 }
 void closeStudyReference(){
  if(editor==null||!(editor.getParent() instanceof LinearLayout))return;
  LinearLayout split=(LinearLayout)editor.getParent();
  if(!"study_split".equals(split.getTag())||split.getParent()!=root)return;
  int index=root.indexOfChild(split);split.removeView(editor);root.removeView(split);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,0,1);p.setMargins(dp(4),0,dp(4),0);root.addView(editor,index,p);
  final EditText active=editor;active.post(()->revealEditorCursor(active));
 }
 void openStudyReference(String key){
  if(editor==null||editor.getParent()!=root||homeWindowWidthDp()<600)return;
  final EditText active=editor;int index=root.indexOfChild(active);
  LinearLayout split=new LinearLayout(this);split.setOrientation(LinearLayout.HORIZONTAL);split.setTag("study_split");
  LinearLayout left=new LinearLayout(this);left.setOrientation(LinearLayout.VERTICAL);left.setBackgroundColor(0xfff5faf6);
  LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);left.addView(header);
  TextView title=text(prefs.getString("title_"+key,"Kitab"),14);title.setTextColor(0xff216e4e);header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  action("×",header,()->closeStudyReference());
  ScrollView scroll=new ScrollView(this);TextView body=text("",15);body.setText(formattedReadingText(cleanSelectableReadingText(prefs.getString(key,""))));body.setTextIsSelectable(true);body.setTextColor(0xff30343b);body.setGravity(Gravity.TOP|Gravity.START);body.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_START);body.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);body.setPadding(dp(10),dp(8),dp(10),dp(12));scroll.addView(body);left.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  View handle=new View(this);handle.setBackgroundColor(0xffc6ad70);
  root.removeView(active);root.addView(split,index,new LinearLayout.LayoutParams(-1,0,1));
  split.addView(left,new LinearLayout.LayoutParams(0,-1,1));split.addView(handle,new LinearLayout.LayoutParams(dp(3),-1));split.addView(active,new LinearLayout.LayoutParams(0,-1,1));
  handle.setOnTouchListener((v,event)->{if(event.getActionMasked()==android.view.MotionEvent.ACTION_DOWN)return true;if(event.getActionMasked()==android.view.MotionEvent.ACTION_MOVE){int[] xy=new int[2];split.getLocationOnScreen(xy);float f=Math.max(.30f,Math.min(.70f,(event.getRawX()-xy[0])/Math.max(1,split.getWidth())));left.setLayoutParams(new LinearLayout.LayoutParams(0,-1,f));active.setLayoutParams(new LinearLayout.LayoutParams(0,-1,1-f));return true;}return true;});
  active.post(()->revealEditorCursor(active));
 }
 int countLectureHeadingsBefore(CharSequence value,int offset){int count=0;java.util.regex.Matcher m=lectureHeadingPattern(value).matcher(value);while(m.find()&&m.start()<offset)count++;return count;}
 int[] lectureQuickBounds(CharSequence value,int index){java.util.regex.Matcher m=lectureHeadingPattern(value).matcher(value);int i=0,start=-1;while(m.find()){if(i==index){start=m.end();if(start<value.length()&&value.charAt(start)=='\n')start++;}else if(i==index+1)return new int[]{start,m.start()};i++;}return start<0?null:new int[]{start,value.length()};}
 void attachLectureEditorPanel(final EditText active){
  active.setTransformationMethod(new LectureHeadingTransformation());
  // Subtopic management is centralized in Expand; keep the full editor visible.
  active.setVisibility(View.VISIBLE);
 }
 void showLectureEditorIndex(){
  if(editor==null)return;
  final EditText active=editor;
  java.util.regex.Matcher m=lectureHeadingPattern(active.getText()).matcher(active.getText());
  ArrayList<String> names=new ArrayList<>();ArrayList<Integer> offsets=new ArrayList<>();
  while(m.find()){names.add(m.group(1));offsets.add(m.end());}
  new AlertDialog.Builder(this).setTitle("Indeks Nota Kuliah").setItems(names.toArray(new String[0]),(d,i)->{
   if(editor!=active)return;
   int p=Math.min(offsets.get(i),active.length());
   if(p<active.length()&&active.getText().charAt(p)=='\n')p++;
   active.requestFocus();active.setSelection(p);active.post(()->revealEditorCursor(active));
  }).setNegativeButton("Tutup",null).show();
 }
 // Named menu actions avoid index drift whenever an option is added or removed.
 void showEditorOverflowMenu(String key){
  java.util.LinkedHashMap<String,Runnable> actions=new java.util.LinkedHashMap<>();
  actions.put("Masukkan tarikh",()->insertCurrentDateTime(0));
  actions.put("Masukkan masa",()->insertCurrentDateTime(1));
  actions.put("Masukkan tarikh dan masa",()->insertCurrentDateTime(2));
  if(myNoteLocalText(key)==null){
   actions.put("Simpan versi",()->saveHistoryVersion());
   actions.put("Sejarah suntingan",()->showHistoryVersions());
   if(!isTafsirVerseKey(key)){
    actions.put("Eksport PDF",()->startPdfExport());
    actions.put("Padam",()->{if(selected!=null&&java.util.Objects.equals(selected,key))confirmDelete(selected);});
    actions.put("Background Editor: "+(prefs.getBoolean("editor_background",true)?"ON":"OFF"),()->{
     prefs.edit().putBoolean("editor_background",!prefs.getBoolean("editor_background",true)).apply();
     if(editor!=null)editor.setBackground(editorPaperBackground(editor.hasFocus()));
    });
   }
  }
  final Dialog popup=new Dialog(this);
  popup.requestWindowFeature(Window.FEATURE_NO_TITLE);
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(12),dp(8),dp(12),dp(8));scroll.addView(panel,new ScrollView.LayoutParams(-1,-2));
  scroll.setClipToPadding(false);
  for(java.util.Map.Entry<String,Runnable> entry:actions.entrySet()){
   final Runnable run=entry.getValue();
   boolean danger="Padam".equals(entry.getKey());
   TextView row=text(entry.getKey(),16);row.setTextColor(danger?0xffa42e2e:0xff303633);row.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
   row.setBackground(floatingActionItem(danger));row.setPadding(dp(14),dp(5),dp(14),dp(5));row.setMinHeight(dp(42));
   LinearLayout.LayoutParams rowParams=new LinearLayout.LayoutParams(-1,-2);rowParams.bottomMargin=dp(2);panel.addView(row,rowParams);applyTouchFeedback(row);
   row.setOnClickListener(v->{popup.dismiss();run.run();});
  }
  popup.setContentView(scroll);popup.setCanceledOnTouchOutside(true);popup.show();
  Window window=popup.getWindow();if(window!=null){
   styleFloatingActionWindow(window);
   android.util.DisplayMetrics metrics=getResources().getDisplayMetrics();
   int width=Math.min(dp(440),Math.round(metrics.widthPixels*0.87f));
   int height=Math.min(dp(22+44*actions.size()),Math.round(metrics.heightPixels*0.82f));
   window.setLayout(width,height);
  }
 }
 boolean restoringEditorCursor=false;
 void editContentSafely(String key,int boxIndex){
  if(editor!=null&&pendingAutosaveEditor==editor)save();
  readerDetector=null;restoringEditorCursor=false;final int savedCursor=key==null?0:prefs.getInt("edit_cursor_"+key,0);if(key!=null){
  if(!prefs.contains(key)&&myNoteLocalText(key)==null){
   Toast.makeText(this,"Nota tidak ditemui atau telah dipadam",Toast.LENGTH_LONG).show();
   selected=null;editor=null;titleEditor=null;categoryPicker=null;
   if(sectionOpen)notesPage();else home();
   return;
  }
  maktabah=key.startsWith("m_")||isTafsirVerseKey(key);if(myNoteLocalText(key)==null)prefs.edit().putString("last_edited_key",isTafsirVerseKey(key)?tafsirParentKey(key):key).apply();}editor=null;saveIndicator=null;selected=key;cleanBase();LinearLayout bar=new LinearLayout(this);bar.setTag("editor_top_toolbar");bar.setGravity(Gravity.CENTER_VERTICAL);root.addView(bar);Button editorBack=action("←",bar,()->finishEditingSafely());editorBack.setTextSize(23);editorBack.setTextColor(0xff176b47);editorBack.setGravity(Gravity.CENTER);editorBack.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);editorBack.setIncludeFontPadding(false);editorBack.setPadding(0,0,0,0);editorBack.setMinWidth(dp(34));editorBack.setTranslationY(-dp(1));editorBack.setContentDescription("Kembali dan simpan");saveIndicator=text("✓ Disimpan",11);saveIndicator.setTextColor(0xff566a70);saveIndicator.setTypeface(null,android.graphics.Typeface.BOLD);saveIndicator.setGravity(Gravity.CENTER);saveIndicator.setPadding(dp(9),dp(3),dp(9),dp(3));saveIndicator.setBackground(rounded(0xfff6f8fa,0xffd0d7de,8));saveIndicator.setMinHeight(dp(34));saveIndicator.setElevation(0);LinearLayout.LayoutParams savedBadgeParams=new LinearLayout.LayoutParams(-2,-2);savedBadgeParams.leftMargin=dp(5);bar.addView(saveIndicator,savedBadgeParams);TextView spacer=text("",12);bar.addView(spacer,new LinearLayout.LayoutParams(0,1,1));final java.util.ArrayDeque<EditorSnapshot> undoHistory=new java.util.ArrayDeque<>();final java.util.ArrayDeque<EditorSnapshot> redoHistory=new java.util.ArrayDeque<>();final boolean[] restoring={false};final TextView[] historyButtons=new TextView[2];historyButtons[0]=action("↶",bar,()->{if(editor==null||undoHistory.isEmpty())return;restoring[0]=true;EditorSnapshot current=new EditorSnapshot(editor);EditorSnapshot previous=undoHistory.removeLast();redoHistory.addLast(current);previous.restore(editor);revealEditorCursor(editor);restoring[0]=false;save();historyButtons[0].setAlpha(undoHistory.isEmpty()?0.35f:1f);historyButtons[1].setAlpha(1f);});historyButtons[1]=action("↷",bar,()->{if(editor==null||redoHistory.isEmpty())return;restoring[0]=true;EditorSnapshot current=new EditorSnapshot(editor);EditorSnapshot next=redoHistory.removeLast();undoHistory.addLast(current);next.restore(editor);revealEditorCursor(editor);restoring[0]=false;save();historyButtons[0].setAlpha(1f);historyButtons[1].setAlpha(redoHistory.isEmpty()?0.35f:1f);});historyButtons[0].setContentDescription("Undo perubahan teks");historyButtons[1].setContentDescription("Redo perubahan teks");for(TextView historyButton:historyButtons){historyButton.setTextSize(23);historyButton.setTextColor(0xff146b45);historyButton.setBackground(rounded(0xfff6f8fa,0xffd0d7de,8));historyButton.setPadding(dp(9),dp(4),dp(9),dp(4));}historyButtons[0].setAlpha(0.45f);historyButtons[1].setAlpha(0.45f);Button doneButton=action("✓ Selesai",bar,()->finishEditingSafely());doneButton.setTextColor(Color.WHITE);doneButton.setTypeface(null,android.graphics.Typeface.BOLD);doneButton.setBackground(rounded(0xff216e4e,0xff216e4e,8));doneButton.setContentDescription("Selesai menyunting dan simpan nota");action("⋮",bar,()->showEditorOverflowMenu(key));categoryPicker=new Spinner(this,Spinner.MODE_DROPDOWN);styleBoardDropdown(categoryPicker);categoryPicker.setContentDescription(maktabah?"Kategori kitab":"Kategori nota");ArrayList<String> choices=new ArrayList<>();choices.add("Tanpa kategori");choices.addAll(categories());categoryPicker.setAdapter(boardDropdownAdapter(choices));String savedCat=key==null?(sectionOpen&&homeWindowWidthDp()>=440&&choices.contains(categoryFilter)?categoryFilter:"Tanpa kategori"):prefs.getString("cat_"+key,"Tanpa kategori");
  // Preserve an existing note category even if it is missing from the category list.
  if(!choices.contains(savedCat)){
   choices.add(savedCat);
   categoryPicker.setAdapter(boardDropdownAdapter(choices));
  }
  int pos=choices.indexOf(savedCat);categoryPicker.setSelection(pos<0?0:pos);root.addView(categoryPicker);titleEditor=new EditText(this);titleEditor.setSingleLine(true);titleEditor.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_NEXT);titleEditor.setTextSize(20);titleEditor.setHint(maktabah?"Tajuk kitab":"Tajuk nota");titleEditor.setContentDescription(maktabah?"Tajuk kitab":"Tajuk nota");titleEditor.setPadding(dp(24),dp(12),dp(24),dp(12));titleEditor.setBackground(rounded(0xfffdfefe,0xffd8c68a,12));titleEditor.setTextColor(0xff154f36);titleEditor.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);LinearLayout.LayoutParams editTitleFrame=new LinearLayout.LayoutParams(-1,-2);editTitleFrame.setMargins(dp(4),0,dp(4),0);root.addView(titleEditor,editTitleFrame);if(key!=null)titleEditor.setText(prefs.getString("title_"+key,""));final Spinner metadataCategory=categoryPicker;final EditText metadataTitle=titleEditor;
  final boolean[] metadataExpanded={key==null};
  final Button metadataToggle=action(metadataExpanded[0]?"⌃":"⌄",bar,()->{});
  metadataToggle.setContentDescription(metadataExpanded[0]?"Sembunyikan kategori dan tajuk":"Buka kategori dan tajuk");
  metadataCategory.setVisibility(metadataExpanded[0]?View.VISIBLE:View.GONE);metadataTitle.setVisibility(metadataExpanded[0]?View.VISIBLE:View.GONE);
  if(isTafsirVerseKey(key)||myNoteLocalText(key)!=null){metadataToggle.setVisibility(View.GONE);}
  metadataToggle.setOnClickListener(v->{
   metadataExpanded[0]=!metadataExpanded[0];
   if(!metadataExpanded[0]&&metadataTitle.hasFocus()&&editor!=null)editor.requestFocus();
   metadataCategory.setVisibility(metadataExpanded[0]?View.VISIBLE:View.GONE);
   metadataTitle.setVisibility(metadataExpanded[0]?View.VISIBLE:View.GONE);
   metadataToggle.setText(metadataExpanded[0]?"⌃":"⌄");
   metadataToggle.setContentDescription(metadataExpanded[0]?"Sembunyikan kategori dan tajuk":"Buka kategori dan tajuk");
  });final Runnable[] formatRefresh={null};final android.widget.OverScroller editorMomentum=new android.widget.OverScroller(this);
  // A little more friction keeps editor flings smooth without excessive travel.
  editorMomentum.setFriction(android.view.ViewConfiguration.getScrollFriction()*0.85f);
  final boolean tafsirEditor=isTafsirVerseKey(key);
  class NoteEditText extends EditText{
   private boolean revealAfterResize;
   private final android.graphics.Paint caretPaint=new android.graphics.Paint(3);
   private final Runnable refreshCursorUi=()->{
    if(editor!=this)return;
    if(hasSelection()){revealAfterResize=false;invalidate();return;}
    if(revealAfterResize||(!tafsirEditor&&hasFocus()))revealEditorCursor(this);
    revealAfterResize=false;
    if(formatRefresh[0]!=null)formatRefresh[0].run();
    invalidate();
   };
   private final Runnable refreshDecorations=()->{
    if(editor!=this||android.view.inputmethod.BaseInputConnection.getComposingSpanStart(getText())>=0)return;
    refreshEditorBoxes(getText());
    scheduleCursorUi();
   };
   NoteEditText(){
    super(MainActivity.this);
    caretPaint.setColor(0xff087b4c);caretPaint.setStrokeWidth(dp(3));
   }
   @Override protected void onDraw(android.graphics.Canvas c){
    boolean previous=drawingPaddedBoxFrames;
    drawingPaddedBoxFrames=drawPaddedBoxFrames(this,c);
    try{super.onDraw(c);}finally{drawingPaddedBoxFrames=previous;}
   }
   void scheduleCursorUi(){
    removeCallbacks(refreshCursorUi);
    postOnAnimation(refreshCursorUi);
   }
   void scheduleDecorations(){
    if(tafsirEditor)return;
    removeCallbacks(refreshDecorations);
    postDelayed(refreshDecorations,90);
   }
   private boolean deleteStructuredDivider(){
    if(tafsirEditor||getSelectionStart()!=getSelectionEnd()||getSelectionStart()<0)return false;
    Editable e=getText();int cursor=getSelectionStart();
    // A caret on the first blank line can remove that line without touching a hidden box marker.
    if(cursor==0){
     int end=0;while(end<e.length()&&(e.charAt(end)==' '||e.charAt(end)=='\t'||e.charAt(end)=='\r'))end++;
     if(end<e.length()&&e.charAt(end)=='\n'){e.delete(0,end+1);setSelection(0);return true;}
     return false;
    }
    java.util.regex.Matcher sectionMarker=java.util.regex.Pattern.compile("(?m)^---(?:BERKOTAK|MATAN|SYARAHAN|DALIL|TERJEMAHAN|KHULASAH|DOA|IKTIBAR|SYAFII|HANAFI|MALIKI|HANBALI|MUQARAN|TAMAT)---[ \\t]*$").matcher(e);
    java.util.regex.Matcher emptySection=java.util.regex.Pattern.compile("(?m)^---(?:BERKOTAK|MATAN|SYARAHAN|DALIL|TERJEMAHAN|KHULASAH|DOA|IKTIBAR|SYAFII|HANAFI|MALIKI|HANBALI|MUQARAN)---[ \\t]*(?:\\n[ \\t]*)+---TAMAT---[ \\t]*(?:\\n|$)").matcher(e);
    while(emptySection.find()){
     if(cursor>emptySection.start()&&cursor<=emptySection.end()){
      int pos=emptySection.start();e.delete(pos,emptySection.end());setSelection(Math.min(pos,e.length()));return true;
     }
    }
    while(sectionMarker.find()){
     int a=sectionMarker.start(),b=sectionMarker.end();
     if(cursor==b+1&&cursor<e.length()&&e.charAt(cursor)=='\n'&&e.charAt(b)=='\n'){
      e.delete(cursor,cursor+1);setSelection(cursor);return true;
     }
     if(e.subSequence(a,b).toString().trim().equals("---TAMAT---")&&cursor>=a&&cursor<=b+1){
      int inside=a;
      if(inside>0&&e.charAt(inside-1)=='\n')inside--;
      if(inside>0&&e.charAt(inside-1)=='\r')inside--;
      // Remove the enclosing section markers, not its contents.
      java.util.regex.Matcher opening=java.util.regex.Pattern.compile("(?m)^---(?:BERKOTAK|MATAN|SYARAHAN|DALIL|TERJEMAHAN|KHULASAH|DOA|IKTIBAR|SYAFII|HANAFI|MALIKI|HANBALI|MUQARAN|TAMAT)---[ \\t]*$").matcher(e);
      int head=-1,body=-1;
      while(opening.find()&&opening.start()<a){
       if(opening.group().trim().equals("---TAMAT---")){head=-1;body=-1;}
       else {head=opening.start();body=opening.end();if(body<a&&e.charAt(body)=='\n')body++;}
      }
      if(head>=0&&body<=inside){
       int tail=b;if(tail<e.length()&&e.charAt(tail)=='\n')tail++;
       CharSequence content=new android.text.SpannableString(e.subSequence(body,a));
       int target=head+inside-body;
       e.replace(head,tail,content);
       setSelection(Math.max(head,Math.min(target,e.length())));return true;
      }
      setSelection(inside);return true;
     }
     if(cursor>a&&cursor<=b+1){setSelection(a);return true;}
     if(cursor==a&&a>0){int previous=a-1;if(e.charAt(previous)=='\n'&&e.subSequence(0,previous).toString().trim().isEmpty()){e.delete(previous,a);setSelection(previous);return true;}setSelection(previous);return true;}
     if(cursor==b&&b>a){setSelection(a);return true;}
    }

    // Backspace removes a summary card as one atomic editable block.
    java.util.regex.Matcher cards=SIMPLE_TABLE.matcher(e);
    while(cards.find()){
     int a=cards.start(),b=cards.end();
     if(!isSummaryTable(cards.group().split("\\r?\\n"))&&!isDspKhulasah(cards.group()))continue;
     int outside=b;
     if(outside<e.length()&&e.charAt(outside)=='\r')outside++;
     if(outside<e.length()&&e.charAt(outside)=='\n')outside++;
     if(cursor>a&&cursor<=outside){
      // One editable mutation preserves the entire card for undo.
      e.delete(a,outside);
      setSelection(Math.min(a,e.length()));return true;
     }
    }
    for(NoteBoxes.Box box:NoteBoxes.parse(e.toString()).boxes){
     if(box.closed&&cursor>=box.bodyEnd&&cursor<=box.end){
      int inside=box.bodyEnd;
      if(inside>box.bodyStart&&e.charAt(inside-1)=='\n')inside--;
      if(inside>box.bodyStart&&e.charAt(inside-1)=='\r')inside--;
      // Unwrap only this box, retaining its body and nested boxes.
      CharSequence body=new android.text.SpannableString(e.subSequence(box.bodyStart,box.bodyEnd));
      int target=box.start+inside-box.bodyStart;
      e.replace(box.start,box.end,body);
      setSelection(Math.max(box.start,Math.min(target,e.length())));return true;
     }
    }
    java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?m)^[ \\t]*---(?:FLOWER|GEOMETRIC|CLASSIC)---[ \\t]*$").matcher(e);
    while(m.find()){
     int end=m.end();
     if(cursor>=m.start()&&cursor<=end+1&&cursor>m.start()){
      e.delete(m.start(),end<e.length()&&e.charAt(end)=='\n'?end+1:end);
      setSelection(Math.min(m.start(),e.length()));return true;
     }
    }
    return false;
   }
   @Override public boolean onKeyDown(int code,KeyEvent event){
    if(code==KeyEvent.KEYCODE_DEL&&deleteStructuredDivider())return true;
    return super.onKeyDown(code,event);
   }
   @Override public android.view.inputmethod.InputConnection onCreateInputConnection(android.view.inputmethod.EditorInfo info){
    android.view.inputmethod.InputConnection base=super.onCreateInputConnection(info);
    if(base==null)return null;
    return new android.view.inputmethod.InputConnectionWrapper(base,false){
     @Override public boolean deleteSurroundingText(int before,int after){if(before==1&&after==0&&deleteStructuredDivider())return true;return super.deleteSurroundingText(before,after);}
     @Override public boolean deleteSurroundingTextInCodePoints(int before,int after){if(before==1&&after==0&&deleteStructuredDivider())return true;return super.deleteSurroundingTextInCodePoints(before,after);}
    };
   }
   @Override public void computeScroll(){super.computeScroll();if(editorMomentum.computeScrollOffset()){scrollTo(getScrollX(),editorMomentum.getCurrY());postInvalidateOnAnimation();}}
   @Override public boolean onTextContextMenuItem(int id){
    if(id==android.R.id.copy&&getSelectionStart()>=0&&getSelectionEnd()>=0&&getSelectionStart()!=getSelectionEnd()){
     int a=Math.min(getSelectionStart(),getSelectionEnd()),b=Math.max(getSelectionStart(),getSelectionEnd());
     String selected=getText().subSequence(a,b).toString();
     String clean=NoteBoxes.removeMarkers(selected);
     android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
     if(clipboard!=null){clipboard.setPrimaryClip(android.content.ClipData.newPlainText("DinNote",clean));return true;}
    }
    if(id==android.R.id.paste||id==android.R.id.pasteAsPlainText){
     android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
     if(clipboard!=null&&clipboard.hasPrimaryClip()){
      android.content.ClipData clip=clipboard.getPrimaryClip();
      if(clip!=null&&clip.getItemCount()>0){
       CharSequence source=clip.getItemAt(0).coerceToText(MainActivity.this);
       if(source!=null){
        String clean=id==android.R.id.pasteAsPlainText?source.toString():smartPasteText(source.toString());
        int start=Math.max(0,Math.min(getSelectionStart(),getSelectionEnd()));
        int end=Math.max(start,Math.max(getSelectionStart(),getSelectionEnd()));
        start=Math.min(start,length());end=Math.min(end,length());
        getText().replace(start,end,clean);
        setSelection(Math.max(0,Math.min(length(),start+clean.length())));
        if(!tafsirEditor){post(()->{if(editor==this&&android.view.inputmethod.BaseInputConnection.getComposingSpanStart(getText())<0){refreshEditorBoxes(getText());requestLayout();invalidate();}});}
        return true;
       }
      }
     }
    }
    return super.onTextContextMenuItem(id);
   }

   // Keep the native Samsung insertion handle, but draw a visible caret above text.
   // Foreground drawing avoids the text/background clipping that hid prior attempts.
   @Override public void onDrawForeground(android.graphics.Canvas canvas){
    super.onDrawForeground(canvas);
    if(!hasFocus()||getSelectionStart()<0||getSelectionStart()!=getSelectionEnd())return;
    android.text.Layout layout=getLayout();if(layout==null)return;
    int offset=Math.min(getSelectionStart(),length());
    int line=layout.getLineForOffset(offset);
    // onDrawForeground's canvas is already in the view's scrolled content coordinates.
    // Subtracting scroll offsets here displaced the caret from Samsung's insertion handle.
    float x=getTotalPaddingLeft()+layout.getPrimaryHorizontal(offset);
    float top=getTotalPaddingTop()+layout.getLineTop(line);
    float bottom=getTotalPaddingTop()+layout.getLineBottom(line);
    int sx=getScrollX(),sy=getScrollY();
    if(x<sx||x>sx+getWidth()||bottom<sy||top>sy+getHeight())return;
    top=Math.max(sy,top);bottom=Math.min(sy+getHeight(),bottom);
    if(getText().getSpans(offset,offset,EditorTableRowSpan.class).length>0||getText().getSpans(offset,offset,EditorSummarySpan.class).length>0)top=Math.max(top,bottom-dp(20));
    if(bottom-top<dp(3))return;
    canvas.drawLine(x,top+dp(1),x,bottom-dp(1),caretPaint);
   }
   @Override public boolean onTouchEvent(android.view.MotionEvent event){
    boolean handled=super.onTouchEvent(event);
    if(!tafsirEditor&&event.getActionMasked()==android.view.MotionEvent.ACTION_UP&&getSelectionStart()==getSelectionEnd()){
     android.text.Layout layout=getLayout();
     if(layout!=null){
      Editable value=getText();
      int y=(int)(event.getY()-getTotalPaddingTop()+getScrollY());
      for(BoxMarkerSpan marker:value.getSpans(0,value.length(),BoxMarkerSpan.class)){
       int a=value.getSpanStart(marker),b=value.getSpanEnd(marker);
       if(a<0||b<a||!(NoteBoxes.END.contentEquals(value.subSequence(a,b))||value.subSequence(a,b).toString().trim().equals("---TAMAT---")))continue;
       int line=layout.getLineForOffset(a);
       if(y>=layout.getLineTop(line)&&y<layout.getLineBottom(line)){
        int outside=b;
        if(outside<value.length()&&value.charAt(outside)=='\r')outside++;
        if(outside<value.length()&&value.charAt(outside)=='\n')outside++;
        else if(outside==value.length()){value.append('\n');outside++;}
        setSelection(outside);break;
       }
      }
     }
    }
    return handled;
   }
   @Override protected void onSelectionChanged(int start,int end){
    super.onSelectionChanged(start,end);
    if(editor!=this||start<0||end<0)return;
    // The invisible closing marker is not an editable paragraph. A tap on
    // its visual blank line must land after the marker, not before it.
    if(!tafsirEditor&&start==end){
     Editable value=getText();
     if(value!=null){
      java.util.regex.Matcher summaryMatch=SIMPLE_TABLE.matcher(value);
      while(summaryMatch.find()){
       int a=summaryMatch.start(),b=summaryMatch.end();
       if(start<=a||start>b||(!isSummaryTable(summaryMatch.group().split("\\r?\\n"))&&!isDspKhulasah(summaryMatch.group())))continue;
       int outside=b;
       if(outside<value.length()&&value.charAt(outside)=='\r')outside++;
       if(outside<value.length()&&value.charAt(outside)=='\n')outside++;
       else if(outside==value.length()){
        final int boundary=b;
        post(()->{
         if(editor!=this||getText()!=value||value.length()!=boundary)return;
         int cursor=getSelectionStart();
         if(cursor<a||cursor>boundary||cursor!=getSelectionEnd())return;
         value.append('\n');
         setSelection(value.length());
        });
        break;
       }
       if(outside!=start){setSelection(outside);return;}
      }
      for(BoxMarkerSpan marker:value.getSpans(start,start,BoxMarkerSpan.class)){
       int a=value.getSpanStart(marker),b=value.getSpanEnd(marker);
       if(a>=0&&b>=a&&start>=a&&start<=b&&(NoteBoxes.END.contentEquals(value.subSequence(a,b))||value.subSequence(a,b).toString().trim().equals("---TAMAT---"))){
        int outside=b;
        if(outside<value.length()&&value.charAt(outside)=='\r')outside++;
        if(outside<value.length()&&value.charAt(outside)=='\n')outside++;
        if(outside==value.length()&&b==outside){
         final int boundary=b;
         post(()->{if(editor==this&&getText()==value&&value.length()==boundary&&getSelectionStart()==getSelectionEnd()&&getSelectionStart()==boundary){value.append('\n');setSelection(value.length());}});
        }
        if(outside!=start){setSelection(outside);return;}
       }
      }
     }
    }
    if(start!=end){removeCallbacks(refreshCursorUi);removeCallbacks(refreshDecorations);invalidate();return;}
    scheduleEditorPosition(this);
    scheduleCursorUi();
   }
   @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){
    super.onSizeChanged(w,h,oldw,oldh);
    if(editor==this){revealAfterResize=true;scheduleCursorUi();}
   }
  }
  final NoteEditText activeBody=new NoteEditText();
  editor=activeBody;
  collectionSelection(activeBody,key);
  final int[] boxTouchOffset={-1};
  editor.setOnTouchListener((v,event)->{if(event.getActionMasked()==android.view.MotionEvent.ACTION_DOWN){boxTouchOffset[0]=((EditText)v).getOffsetForPosition(event.getX(),event.getY());}return false;});
  editor.setOnLongClickListener(v->{
   int offset=boxTouchOffset[0];if(offset<0||editor!=v)return false;
   NoteBoxes.Box box=NoteBoxes.parse(editor.getText().toString()).at(offset);
   if(box!=null&&offset<=box.headEnd){editor.setSelection(box.headEnd);return manageCurrentBox();}
   return false;
  });
  editor.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_START);editor.setGravity(Gravity.TOP|Gravity.START);editor.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);editor.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE);editor.setHyphenationFrequency(android.text.Layout.HYPHENATION_FREQUENCY_NONE);editor.setTextSize(new int[]{14,16,18,22}[Math.max(0,Math.min(3,prefs.getInt("reader_font_level",1)))]);editor.setTextColor(0xff30343b);editor.setCursorVisible(true);
  // Preserve the system caret drawable; custom GradientDrawable cursors were invisible on device.
  editor.setPadding(dp(16),dp(10),dp(16),dp(12));editor.setLineSpacing(readerLineExtra(),readerLineMultiplier());editor.setIncludeFontPadding(true);applySharedTextMetrics(editor);editor.setHint(maktabah?"Tulis kandungan kitab di sini…":"Tulis nota di sini…");editor.setContentDescription(maktabah?"Kandungan kitab":"Kandungan nota");editor.setBackground(editorPaperBackground(editor.hasFocus()));editor.setOnFocusChangeListener((v,focused)->v.setBackground(editorPaperBackground(focused)));editor.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);LinearLayout formatBar=new LinearLayout(this);
  formatBar.setTag("editor_format_toolbar");
  formatBar.setGravity(Gravity.CENTER_VERTICAL);
  formatBar.setPadding(dp(5),dp(2),dp(5),dp(2));
  formatBar.setHorizontalScrollBarEnabled(false);
  formatBar.setBackground(rounded(0xffffffff,0xffd0d7de,8));
  HorizontalScrollView formatScroll=new HorizontalScrollView(this);
  formatScroll.setHorizontalScrollBarEnabled(false);
  formatScroll.setFillViewport(false);
  root.addView(formatScroll);
  formatScroll.addView(formatBar);
  final LinearLayout editorRoot=root;

  if(key!=null&&!isTafsirVerseKey(key)&&isLectureTemplate(prefs.getString(key,""))){
   Button lectureIndex=action("☷",formatBar,()->showLectureEditorIndex());
   lectureIndex.setContentDescription("Indeks subtopik Nota Kuliah");
  }
  Button boldButton=action("B",formatBar,()->wrapEditorSelection("**","**"));
  boldButton.setTypeface(null,android.graphics.Typeface.BOLD);boldButton.setContentDescription("Tebal: tandakan teks terpilih");
  Button italicButton=action("I",formatBar,()->wrapEditorSelection("*","*"));
  italicButton.setTypeface(null,android.graphics.Typeface.ITALIC);italicButton.setContentDescription("Condong: tandakan teks terpilih");
  // Keep underline next to bold and italic, visible before horizontally scrolled list tools.
  Button underlineButton=action("U̲",formatBar,()->applyLiveStyle(4));
  Button alignmentButton=action("≡",formatBar,()->new AlertDialog.Builder(this).setTitle("Penjajaran teks").setItems(new String[]{"Kiri","Tengah","Kanan"},(d,i)->{
   if(editor==null)return;
   applyParagraphAlignment(i);
  }).show());
  alignmentButton.setContentDescription("Penjajaran teks: kiri, tengah, kanan");
  Button colorButton=action("A̲",formatBar,()->showFontColorPicker());colorButton.setTextColor(0xffa42e2e);colorButton.setContentDescription("Warna tulisan");
  Button dividerButton=action("✿",formatBar,()->showDividerPicker());
  dividerButton.setTextColor(0xff176b47);dividerButton.setContentDescription("Pilih pemisah perenggan Islamik");
  Button fontButton=action("Aa",formatBar,()->showSelectedFontSize());
  fontButton.setContentDescription("Saiz tulisan terpilih");
  Button tableButton=action("▦",formatBar,()->showColumnPicker());tableButton.setContentDescription("Column: dua kolum, tiga kolum, kesimpulan dan Huraian");
  Button boxButton=action("▣",formatBar,()->showTextBoxPicker());
  boxButton.setOnLongClickListener(v->{if(!manageCurrentBox(true))showTextBoxPicker();return true;});boxButton.setTextColor(0xff176b47);boxButton.setContentDescription("Format kotak atau tulisan biasa");
  Button bulletButton=action("☷",formatBar,()->new AlertDialog.Builder(this).setTitle("List").setItems(new String[]{"●  Bullet Pearl Gold","1.  Nombor biasa","1)  Nombor bulat","❖  Lambang dropdown","☐  Checklist"},(d,i)->{if(i==0)insertEditorText("• ");else if(i==1)insertEditorText("1. ");else if(i==2)insertNumberedList();else if(i==3)insertEditorText("@# ");else insertEditorText("☐ ");}).show());
  bulletButton.setContentDescription("Masukkan senarai");
  Button numberedButton=action("1)",formatBar,()->insertNumberedList());numberedButton.setVisibility(View.GONE);
  numberedButton.setTextColor(0xff17814a);numberedButton.setContentDescription("Senarai bernombor automatik");
  Button checklistButton=action("☑",formatBar,()->insertEditorText("☐ "));checklistButton.setVisibility(View.GONE);
  checklistButton.setContentDescription("Masukkan kotak semak");
    underlineButton.setContentDescription("Garis bawah teks terpilih");
  Button pageMarkerButton=action("▤",formatBar,()->insertOriginalPageMarker());pageMarkerButton.setContentDescription("Muka Surat Asal Kitab");
  // Uniform compact emerald buttons; formatting is highlighted while the caret is inside markup.
  // One shared editor toolbar for Nota and Maktabah: identical actions, order and sizing.
  Button[] formatButtons={boldButton,italicButton,bulletButton,numberedButton,checklistButton,underlineButton,dividerButton,fontButton};
  for(Button button:formatButtons){
   button.setTextColor(0xff566a70);
   button.setBackground(rounded(0xfffbfdfb,0xffd2dbe2,10));
  }
  final Runnable refreshFormatting=()->{
   if(editor==null)return;
   int a=Math.min(editor.getSelectionStart(),editor.getSelectionEnd()),b=Math.max(editor.getSelectionStart(),editor.getSelectionEnd());
   int mask=a<0?0:richMask(editor.getText(),a,b);
   Button[] buttons={boldButton,italicButton,underlineButton};
   for(int i=0;i<buttons.length;i++){
    boolean active=(mask&(1<<i))!=0;
    buttons[i].setBackground(rounded(active?0xff176b47:0xfffbfdfb,active?0xffb8d5c2:0xffd2dbe2,10));
    buttons[i].setTextColor(active?Color.WHITE:0xff566a70);
    buttons[i].setSelected(active);
   }
  };
  formatRefresh[0]=refreshFormatting;
  boldButton.setOnClickListener(v->{applyLiveStyle(1);refreshFormatting.run();});
  italicButton.setOnClickListener(v->{applyLiveStyle(2);refreshFormatting.run();});
  underlineButton.setOnClickListener(v->{applyLiveStyle(4);refreshFormatting.run();});
  editor.setOnClickListener(v->refreshFormatting.run());
  Button toolsButton=action("⌕",formatBar,()->new AlertDialog.Builder(this).setTitle("Alat penyuntingan")
   .setItems(isTafsirVerseKey(key)?new String[]{"Cari dan ganti","Buang format terpilih"}:new String[]{"Cari dan ganti","Buang format terpilih","Preset format"},(d,i)->{
    if(i==0)showEditorFindReplace();else if(i==1){clearSelectedFormatting();refreshFormatting.run();}else showEditorFormatPresets();
   }).show());
  toolsButton.setContentDescription("Alat penyuntingan tambahan");
  if(!maktabah){Button photoButton=action("📷",formatBar,()->showPhotoLinks(true));photoButton.setContentDescription("Catatan bergambar");}
  Button referenceButton=action("▥",formatBar,()->chooseStudyReference());referenceButton.setContentDescription("Dual View Maktabah");
  if(isTafsirVerseKey(key)){for(Button extra:new Button[]{checklistButton,dividerButton,boxButton})extra.setVisibility(View.GONE);bulletButton.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Senarai").setItems(new String[]{"Bullet","Nombor biasa"},(d,i)->insertEditorText(i==0?"• ":"1. ")).show());}
  editorRoot.addOnLayoutChangeListener((v,l,t,rr,b,ol,ot,orr,ob)->{boolean wide=rr-l>=dp(600);if(wide&&formatScroll.getParent()==editorRoot){formatBar.removeView(toolsButton);bar.addView(toolsButton,bar.indexOfChild(historyButtons[0]));compactFormatButtons(formatBar,true);editorRoot.removeView(formatScroll);spacer.setVisibility(View.GONE);bar.addView(formatScroll,bar.indexOfChild(spacer),new LinearLayout.LayoutParams(0,-2,1));formatScroll.post(()->formatScroll.scrollTo(0,0));}else if(!wide&&formatScroll.getParent()==bar){bar.removeView(toolsButton);formatBar.addView(toolsButton,formatBar.indexOfChild(referenceButton));compactFormatButtons(formatBar,false);bar.removeView(formatScroll);spacer.setVisibility(View.VISIBLE);editorRoot.addView(formatScroll,editorRoot.indexOfChild(metadataTitle)+1,new LinearLayout.LayoutParams(-1,-2));}});

  LinearLayout.LayoutParams editBodyFrame=new LinearLayout.LayoutParams(-1,0,1);editBodyFrame.setMargins(dp(4),0,dp(4),0);root.addView(editor,editBodyFrame);


  // Keep normal Android double-tap text selection while editing.
  // Never navigate away while EditText is handling touch/selection events.
  // Let EditText handle selection and cursor gestures; observe swipes for inertial scrolling.
  final android.view.GestureDetector editorSwipe=new android.view.GestureDetector(this,new android.view.GestureDetector.SimpleOnGestureListener(){
   @Override public boolean onDown(android.view.MotionEvent e){editorMomentum.forceFinished(true);return false;}
   @Override public boolean onFling(android.view.MotionEvent start,android.view.MotionEvent end,float vx,float vy){
    if(start==null||end==null||Math.abs(end.getY()-start.getY())<dp(28)||Math.abs(vy)<dp(280)||Math.abs(vy)<Math.abs(vx))return false;
    android.text.Layout layout=editor.getLayout();if(layout==null)return false;
    int viewport=editor.getHeight()-editor.getTotalPaddingTop()-editor.getTotalPaddingBottom();
    int maxY=Math.max(0,layout.getHeight()-Math.max(1,viewport));if(maxY==0)return false;
    editorMomentum.fling(0,editor.getScrollY(),0,-Math.round(vy*0.48f),0,0,0,maxY);
    editor.postInvalidateOnAnimation();return false;
   }
  });
  final long[] tableTapTime={0};final int[] tableTapStart={-1};final float[] tableDown={0,0};
  editor.setOnTouchListener((v,event)->{
   if(activeBody.hasSelection()){editorMomentum.forceFinished(true);return false;}
   editorSwipe.onTouchEvent(event);
   if(event.getActionMasked()==android.view.MotionEvent.ACTION_DOWN){tableDown[0]=event.getX();tableDown[1]=event.getY();}
   if(event.getActionMasked()==android.view.MotionEvent.ACTION_UP&&Math.abs(event.getX()-tableDown[0])<dp(12)&&Math.abs(event.getY()-tableDown[1])<dp(12)){
    int at=activeBody.getOffsetForPosition(event.getX(),event.getY());
    java.util.regex.Matcher tables=SIMPLE_TABLE.matcher(activeBody.getText());
    while(tables.find())if(at>=tables.start()&&at<=tables.end()){
     long now=android.os.SystemClock.uptimeMillis();int start=tables.start();
     if(tableTapStart[0]==start&&now-tableTapTime[0]<550){tableTapTime[0]=0;editSimpleTable(selected,tables.group(),activeBody,start,tables.end());return true;}
     tableTapStart[0]=start;tableTapTime[0]=now;break;
    }
   }
   return false;
  });
  restoringEditorCursor=true;
  if(key!=null){int remembered=savedCursor;String local=myNoteLocalText(key);String initial=repairBoxStructure(normalizeStructuralMarkers(local!=null?local:isLectureTemplate(prefs.getString(key,""))?markLectureHeadings(prefs.getString(key,"")):prefs.getString(key,"")));
   if(!tafsirEditor&&initial.endsWith(NoteBoxes.END))initial+="\n";
   editor.setText(formattedReadingText(initial));editor.setSelection(Math.max(0,Math.min(remembered,editor.length())));}
  if(key!=null&&!isTafsirVerseKey(key)&&isLectureTemplate(prefs.getString(key,""))){attachLectureEditorPanel(editor);preserveLectureHeading(editor);}
  if(key!=null&&!isTafsirVerseKey(key)&&myNoteLocalText(key)==null)addLectureModeBar(root,key,0,true);
  addPageBoundaryButtons(root,()->jumpEditorBoundary(false,editorMomentum),()->jumpEditorBoundary(true,editorMomentum));
  int cursor=savedCursor;
  if(boxIndex>=0){
   java.util.List<NoteBoxes.Box> boxes=NoteBoxes.parse(activeBody.getText().toString()).boxes;
   if(boxIndex<boxes.size())cursor=boxes.get(boxIndex).bodyStart;
  }
  final int resumeCursor=Math.max(0,Math.min(cursor,activeBody.length()));
  activeBody.post(()->{if(editor!=activeBody||activeBody.getParent()==null)return;activeBody.requestFocus();activeBody.setSelection(Math.min(resumeCursor,activeBody.length()));restoringEditorCursor=false;persistEditorPosition();revealEditorCursor(activeBody);});
  titleEditor.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence s,int start,int count,int after){}
   public void onTextChanged(CharSequence s,int start,int before,int count){scheduleEditorSave(activeBody);}
   public void afterTextChanged(Editable e){}
  });
  activeBody.addTextChangedListener(new TextWatcher(){
   EditorSnapshot snapshot;
   int changeStart,changeCount;
   public void beforeTextChanged(CharSequence s,int start,int count,int after){
    if(!restoring[0])snapshot=new EditorSnapshot(activeBody);
   }
   public void onTextChanged(CharSequence s,int start,int before,int count){
    changeStart=start;changeCount=count;
   }
   public void afterTextChanged(Editable e){
    if(editor!=activeBody)return;
    // Preserve Samsung IME composition and keep the existing undo boundaries.
    boolean composing=android.view.inputmethod.BaseInputConnection.getComposingSpanStart(e)>=0;
    if(!restoring[0]&&!composing){
     if(snapshot!=null&&!TextUtils.equals(snapshot.value,e)){
      undoHistory.addLast(snapshot);
      if(undoHistory.size()>(tafsirEditor&&e.length()>30000?12:100))undoHistory.removeFirst();
      redoHistory.clear();historyButtons[0].setAlpha(1f);historyButtons[1].setAlpha(0.35f);
     }
     if(!tafsirEditor)repairTypedBoxMarkers(e,restoring,changeStart,changeCount);
    }
    activeBody.scheduleDecorations();
    activeBody.scheduleCursorUi();
    scheduleEditorSave(activeBody);
   }
  });
  if(tafsirEditor)refreshEditorArabicFont(activeBody.getText());else refreshEditorBoxes(activeBody.getText());
  activeBody.addOnLayoutChangeListener((v,l,t,r,b,oldL,oldT,oldR,oldB)->{
   if(!tafsirEditor&&r-l!=oldR-oldL&&editor==activeBody)activeBody.scheduleDecorations();
  });
  categoryPicker.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
   public void onNothingSelected(android.widget.AdapterView<?> parent){}
   public void onItemSelected(android.widget.AdapterView<?> parent,View view,int position,long id){scheduleEditorSave(activeBody);}
  });
 }

 
 void drawSacredBoxIcon(android.graphics.Canvas canvas,boolean book,int ink){
      android.graphics.Paint p=new android.graphics.Paint(3);p.setColor(ink);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(1.7f);p.setStrokeCap(android.graphics.Paint.Cap.ROUND);p.setStrokeJoin(android.graphics.Paint.Join.ROUND);
      android.graphics.Path trace=new android.graphics.Path();
      if(book){
       trace.moveTo(16,8);trace.quadTo(9,3,2,6);trace.lineTo(2,25);trace.quadTo(9,22,16,27);trace.quadTo(23,22,30,25);trace.lineTo(30,6);trace.quadTo(23,3,16,8);trace.lineTo(16,27);
       for(int y=10;y<=18;y+=4){trace.moveTo(5,y);trace.quadTo(10,y-1,13,y+2);trace.moveTo(19,y+2);trace.quadTo(23,y-1,27,y);}
      }else{
       trace.moveTo(7,4);trace.lineTo(25,4);trace.quadTo(29,4,29,8);trace.lineTo(29,21);trace.quadTo(29,25,25,25);trace.lineTo(13,25);trace.lineTo(13,29);trace.quadTo(9,28,7,25);trace.quadTo(3,25,3,21);trace.lineTo(3,8);trace.quadTo(3,4,7,4);trace.close();
       trace.moveTo(8,11);trace.lineTo(24,11);trace.moveTo(8,15);trace.lineTo(24,15);trace.moveTo(8,19);trace.lineTo(19,19);
      }
      canvas.drawPath(trace,p);
 }
 class HeadingDividerSpan implements android.text.style.LineBackgroundSpan {
  @Override public void drawBackground(android.graphics.Canvas canvas,android.graphics.Paint paint,int left,int right,int top,int baseline,int bottom,CharSequence text,int start,int end,int lineNumber){
   if(text instanceof android.text.Spanned){
    android.text.Spanned sp=(android.text.Spanned)text;
    int a=sp.getSpanStart(this),b=sp.getSpanEnd(this);
    if(a<0||start>=b||end<=a)return;
   }
   android.graphics.Paint rule=new android.graphics.Paint(paint);
   rule.setAntiAlias(true);rule.setColor(0xff9bbda9);rule.setStyle(android.graphics.Paint.Style.STROKE);
   rule.setStrokeWidth(Math.max(1f,getResources().getDisplayMetrics().density*0.5f));
   android.graphics.Paint heading=new android.graphics.Paint(paint);heading.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);heading.setTextSize(15*getResources().getDisplayMetrics().scaledDensity);
   float center=baseline+(heading.ascent()+heading.descent())/2f;
   float halfStep=getResources().getDisplayMetrics().density*0.5f;
   canvas.drawLine(left,center-halfStep,right,center-halfStep,rule);
   rule.setColor(0xCCFFFFFF);
   canvas.drawLine(left,center+halfStep,right,center+halfStep,rule);
  }
 }
 class PagedLectureHeadingSpan extends android.text.style.ReplacementSpan {
  final String title;
  PagedLectureHeadingSpan(String title){this.title=title;}
  android.graphics.Paint headingPaint(android.graphics.Paint p){android.graphics.Paint q=new android.graphics.Paint(p);q.setAntiAlias(true);q.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);q.setTextSize(15*getResources().getDisplayMetrics().scaledDensity);return q;}
  @Override public int getSize(android.graphics.Paint p,CharSequence t,int a,int b,android.graphics.Paint.FontMetricsInt fm){
   android.graphics.Paint q=headingPaint(p);
   if(fm!=null){fm.ascent=(int)Math.floor(q.ascent())-dp(2);fm.descent=(int)Math.ceil(q.descent())+dp(2);fm.top=fm.ascent;fm.bottom=fm.descent;}
   return (int)Math.ceil(q.measureText(title))+dp(18);
  }
  @Override public void draw(android.graphics.Canvas c,CharSequence t,int a,int b,float x,int top,int y,int bottom,android.graphics.Paint p){
   android.graphics.Paint q=headingPaint(p);float right=x+getSize(p,t,a,b,null)-dp(1);
   float upper=y+q.ascent()-dp(2),lower=y+q.descent()+dp(2);
   // Reuse the template's actual gold/green glow drawable for inline headings.
   android.graphics.drawable.GradientDrawable frame=new android.graphics.drawable.GradientDrawable();
   frame.setColor(0xffeaf3ed);
   frame.setCornerRadius(dp(6));
   frame.setStroke(Math.max(1,Math.round(getResources().getDisplayMetrics().density*0.5f)),0xff9bbda9);
   frame.setBounds(Math.round(x+dp(1)),Math.round(upper),Math.round(right),Math.round(lower));
   frame.draw(c);
   q.setStyle(android.graphics.Paint.Style.FILL);q.setColor(0xff216e4e);q.setTextAlign(android.graphics.Paint.Align.CENTER);c.drawText(title,(x+right)/2,y,q);
  }
 }
 void applyReadingSectionFrame(android.text.Spannable out,int start,int end){
  while(end>start&&Character.isWhitespace(out.charAt(end-1)))end--;
  if(end<=start)return;
  out.setSpan(new ReadingSectionFrame(false),start,end,33);
  out.setSpan(new ReadingSectionInset(),start,end,33);
  applySectionContentStyle(out,start,end);
  for(SectionIndentSpan indent:out.getSpans(start,end,SectionIndentSpan.class))out.removeSpan(indent);
 }
 void applySectionContentStyle(android.text.Spannable value,int start,int end){
  String raw=value.subSequence(start,end).toString();
  int head=raw.indexOf('\n');
  if(head<0)return;
  String marker=raw.substring(0,head).trim();
  boolean split=marker.matches("---(?:BERKOTAK|MATAN|DALIL|DOA|SYARAHAN|TERJEMAHAN|KHULASAH|IKTIBAR|SYAFII|HANAFI|MALIKI|HANBALI|MUQARAN)---");
  if(!split)return;
  int pos=head+1;boolean arabicSeen=false,divided=false;
  while(pos<raw.length()){
   int next=raw.indexOf('\n',pos);if(next<0)next=raw.length();
   String line=raw.substring(pos,next).trim();
   if(isStandaloneReference(line)){
    value.setSpan(new QuoteSourceStyle(),start+pos,start+next,33);
    value.setSpan(new QuoteSourceAlignment(),start+pos,start+next,33);
    if(start+next>start+pos&&value.getSpans(start+next-1,start+next,QuoteSourceInset.class).length==0)value.setSpan(new QuoteSourceInset(),start+next-1,start+next,33);
   }else if(!line.isEmpty()){
    int ar=0,latin=0;
    for(int j=0;j<line.length();j++){char ch=line.charAt(j);if(Character.isLetter(ch)){if(Character.UnicodeScript.of(ch)==Character.UnicodeScript.ARABIC)ar++;else latin++;}}
    if(ar>latin&&ar>0)arabicSeen=true;
    else if(arabicSeen&&!divided&&latin>ar){
     if(!line.startsWith("##")&&!line.startsWith("\u2063"))value.setSpan(new QuoteDividerSpan(0,false),start+pos,start+next,33);divided=true;
    }
   }
   pos=next+1;
  }
 }
 // Layout spans reserve only a leading margin. Draw frames in the
 // view padding to provide clearance on both sides of wrapped text.
 private boolean drawingPaddedBoxFrames;
 boolean hasPaddedBoxFrames(CharSequence t){
  if(!(t instanceof Spanned))return false;
  Spanned sp=(Spanned)t;
  return sp.getSpans(0,sp.length(),ReadingSectionFrame.class).length>0
   ||sp.getSpans(0,sp.length(),EditorSectionFrame.class).length>0
   ||sp.getSpans(0,sp.length(),BoxBodySpan.class).length>0;
 }
 class BoxFrameTextView extends TextView {
  BoxFrameTextView(){super(MainActivity.this);}
  @Override protected void onMeasure(int w,int h){
   if(hasPaddedBoxFrames(getText())&&(getPaddingLeft()<dp(12)||getPaddingRight()<dp(12)))
    setPadding(Math.max(getPaddingLeft(),dp(12)),getPaddingTop(),Math.max(getPaddingRight(),dp(12)),getPaddingBottom());
   super.onMeasure(w,h);
  }
  @Override protected void onDraw(android.graphics.Canvas c){
   boolean previous=drawingPaddedBoxFrames;
   drawingPaddedBoxFrames=drawPaddedBoxFrames(this,c);
   try{super.onDraw(c);}finally{drawingPaddedBoxFrames=previous;}
  }
 }
 boolean drawPaddedBoxFrames(TextView view,android.graphics.Canvas c){
  android.text.Layout layout=view.getLayout();
  if(layout==null||!hasPaddedBoxFrames(layout.getText()))return false;
  int leftRoom=Math.min(dp(8),Math.max(0,view.getCompoundPaddingLeft()-dp(1)));
  int rightRoom=Math.min(dp(8),Math.max(0,view.getCompoundPaddingRight()-dp(1)));
  if(leftRoom==0||rightRoom==0)return false;
  Spanned sp=(Spanned)layout.getText();
  int save=c.save();
  c.translate(view.getCompoundPaddingLeft(),view.getTotalPaddingTop());
  android.graphics.Rect clip=c.getClipBounds();
  int first=layout.getLineForVertical(clip.top),last=layout.getLineForVertical(clip.bottom);
  for(int line=first;line<=last;line++){
   int a=layout.getLineStart(line),b=layout.getLineEnd(line);
   if(a>=b)continue;
   int top=layout.getLineTop(line),base=layout.getLineBaseline(line),bottom=layout.getLineBottom(line);
   for(ReadingSectionFrame f:sp.getSpans(a,b,ReadingSectionFrame.class))f.drawBackground(c,view.getPaint(),-leftRoom,layout.getWidth()+rightRoom,top,base,bottom,sp,a,b,line);
   for(EditorSectionFrame f:sp.getSpans(a,b,EditorSectionFrame.class))f.drawBackground(c,view.getPaint(),-leftRoom,layout.getWidth()+rightRoom,top,base,bottom,sp,a,b,line);
   for(BoxBodySpan f:sp.getSpans(a,b,BoxBodySpan.class))f.drawBackground(c,view.getPaint(),-leftRoom,layout.getWidth()+rightRoom,top,base,bottom,sp,a,b,line);
  }
  c.restoreToCount(save);
  return true;
 }
 class ReadingSectionInset extends android.text.style.LeadingMarginSpan.Standard {
  ReadingSectionInset(){super(dp(4));}
 }
 class EditorSectionFrame implements android.text.style.LineBackgroundSpan {
  final ReadingSectionFrame painter=new ReadingSectionFrame(true);
  @Override public void drawBackground(android.graphics.Canvas c,android.graphics.Paint p,int left,int right,int top,int baseline,int bottom,CharSequence t,int start,int end,int line){
   if(!drawingPaddedBoxFrames)painter.drawFrame(this,c,p,left,right,top,baseline,bottom,t,start,end,line);
  }
 }
 class ReadingSectionFrame implements android.text.style.LineBackgroundSpan, android.text.style.LineHeightSpan {
  final boolean editing;
  ReadingSectionFrame(boolean editing){this.editing=editing;}
  @Override public void chooseHeight(CharSequence t,int start,int end,int sv,int v,android.graphics.Paint.FontMetricsInt fm){
   if(editing||!(t instanceof android.text.Spanned))return;
   android.text.Spanned sp=(android.text.Spanned)t;
   if(start<=sp.getSpanStart(this)&&!t.subSequence(start,Math.min(t.length(),start+14)).toString().startsWith("---BERKOTAK---")){fm.ascent-=dp(2);fm.top=Math.min(fm.top,fm.ascent);fm.descent+=dp(4);fm.bottom=Math.max(fm.bottom,fm.descent);}
   if(end>=sp.getSpanEnd(this)){fm.descent+=dp(4);fm.bottom=Math.max(fm.bottom,fm.descent);}
  }
  final android.graphics.Paint pen=new android.graphics.Paint(3);
  @Override public void drawBackground(android.graphics.Canvas c,android.graphics.Paint p,int left,int right,int top,int baseline,int bottom,CharSequence t,int start,int end,int line){
   if(drawingPaddedBoxFrames||!(t instanceof android.text.Spanned))return;
   drawFrame(this,c,p,left,right,top,baseline,bottom,t,start,end,line);
  }
  void drawFrame(Object owner,android.graphics.Canvas c,android.graphics.Paint p,int left,int right,int top,int baseline,int bottom,CharSequence t,int start,int end,int line){
   if(!(t instanceof android.text.Spanned))return;
   android.text.Spanned sp=(android.text.Spanned)t;int a=sp.getSpanStart(owner),b=sp.getSpanEnd(owner);
   if(a<0||end<=a||start>=b)return;
   boolean head=start<=a,tail=end>=b;
   boolean custom=sp.subSequence(a,Math.min(b,a+14)).toString().startsWith("---BERKOTAK---");
   if(custom&&head)return;
   if(custom&&start>a){int firstBreak=t.toString().indexOf('\n',a);if(start==firstBreak+1){head=true;boolean heading=sp.getSpans(start,end,PagedLectureHeadingSpan.class).length>0;if(heading){android.graphics.Paint hp=new android.graphics.Paint(p);hp.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);hp.setTextSize(15*getResources().getDisplayMetrics().scaledDensity);top=Math.round(baseline+(hp.ascent()+hp.descent())/2f-getResources().getDisplayMetrics().density*0.5f);}else top+=dp(1);}}
   if(head&&!custom)top+=dp(2);if(tail){bottom-=dp(2);if(t instanceof android.text.Spanned){for(BoxMarkerSpan marker:((android.text.Spanned)t).getSpans(start,end,BoxMarkerSpan.class)){if(marker.exitGap>0)bottom-=dp(marker.exitGap);}}}if(bottom<=top)return;
   float l=left+dp(1),r=right-dp(1),rad=Math.min(dp(custom?8:5),Math.min((bottom-top)/2f,(r-l)/2f));
   pen.setColor(0xffd0d7d2);pen.setStyle(android.graphics.Paint.Style.STROKE);pen.setStrokeWidth(Math.max(1f,dp(1)*0.6f));
   android.graphics.Path path=new android.graphics.Path();
   path.moveTo(l,head?top+rad:top);
   if(head){path.quadTo(l,top,l+rad,top);path.lineTo(r-rad,top);path.quadTo(r,top,r,top+rad);}else path.moveTo(r,top);
   path.lineTo(r,tail?bottom-rad:bottom);
   if(tail){path.quadTo(r,bottom,r-rad,bottom);path.lineTo(l+rad,bottom);path.quadTo(l,bottom,l,bottom-rad);}else path.moveTo(l,bottom);
   path.lineTo(l,head?top+rad:top);if(head&&tail)path.close();c.drawPath(path,pen);
   if(head&&!tail&&!custom)c.drawLine(l+dp(6),bottom-dp(3),r-dp(6),bottom-dp(3),pen);
  }
 }
 class BoxMarkerSpan extends android.text.style.ReplacementSpan implements android.text.style.LineHeightSpan {
  @Override public void chooseHeight(CharSequence t,int start,int end,int sv,int v,android.graphics.Paint.FontMetricsInt fm){
   if(!title.isEmpty()||!(t instanceof android.text.Spanned))return;
   android.text.Spanned sp=(android.text.Spanned)t;
   int a=sp.getSpanStart(this),b=sp.getSpanEnd(this);
   if(start!=a||end>b+2)return;
   fm.ascent=t.subSequence(a,b).toString().equals("---BERKOTAK---")?0:-dp(4+exitGap);fm.top=fm.ascent;fm.descent=0;fm.bottom=0;fm.leading=0;
  }
  final int exitGap;
  final String title;final int ink;final boolean quote;
  BoxMarkerSpan(String t,int i,boolean plainLabel){this(t,i,plainLabel,0);}
  BoxMarkerSpan(String t,int i,boolean plainLabel,int gap){exitGap=gap;title=t;quote=plainLabel;ink=t.contains(" · Do'a")?0xff347d75:t.contains(" · Syafi‘i")?0xff246447:t.contains(" · Hanafi")?0xff345d8c:t.contains(" · Maliki")?0xff94701d:t.contains(" · Hanbali")?0xff78558f:t.contains(" · Fiqh Muqaran")?0xff287e80:t.contains(" · Matan")?0xff246447:t.contains(" · Syarahan")?0xff345d8c:t.contains(" · Dalil")?0xff94701d:t.contains(" · Terjemahan")?0xff78558f:t.contains(" · Khulasah")?0xffa15e29:t.contains(" · Pengajaran & Iktibar")?0xff9d4960:i;}
  String displayTitle(){int split=title.indexOf(" · ");String label=split<0?title:title.substring(split+3);return label.equals("Do'a")?"Doa":label;}
  @Override public int getSize(android.graphics.Paint p,CharSequence t,int a,int b,android.graphics.Paint.FontMetricsInt fm){
   if(fm!=null){int h=dp(title.isEmpty()?4+exitGap:20);fm.ascent=-h;fm.top=-h;fm.descent=title.isEmpty()?0:dp(4);fm.bottom=fm.descent;}
   android.graphics.Paint q=new android.graphics.Paint(p);q.setTypeface(android.graphics.Typeface.DEFAULT);q.setTextSize(dp(13));
   return title.isEmpty()?1:Math.round(q.measureText(displayTitle()))+dp(38);
  }
  @Override public void draw(android.graphics.Canvas c,CharSequence t,int a,int b,float x,int top,int y,int bottom,android.graphics.Paint p){
   if(title.isEmpty())return;
   android.graphics.Paint q=new android.graphics.Paint(p);q.setColor(ink);q.setTextSize(dp(13));q.setTypeface(android.graphics.Typeface.DEFAULT);q.setTextAlign(android.graphics.Paint.Align.LEFT);
   float cy=(top+bottom)/2f-(q.ascent()+q.descent())/2;
   c.drawText("❖",x+dp(3),cy,q);c.drawText(displayTitle(),x+dp(20),cy,q);
  }
 }
 class BoxBodySpan implements android.text.style.LineBackgroundSpan {
  final int bg,ink,first,last,depth;final boolean quote;
  final android.graphics.Paint reusablePaint=new android.graphics.Paint(3);
  BoxBodySpan(NoteBoxes.Box box,int b,int i,int z){bg=b;ink=i;first=box.start;last=z;depth=box.depth;quote=box.quote||box.kind==NoteBoxes.Kind.HIKMAH;}
  @Override public void drawBackground(android.graphics.Canvas c,android.graphics.Paint p,int left,int right,int top,int baseline,int bottom,CharSequence t,int start,int end,int line){
   if(drawingPaddedBoxFrames)return;
   // Span offsets are rebased when a paginated reader takes a subsequence.
   int actualFirst=first,actualLast=last;
   if(t instanceof android.text.Spanned){android.text.Spanned sp=(android.text.Spanned)t;actualFirst=sp.getSpanStart(this);actualLast=sp.getSpanEnd(this);}
   boolean head=start<=actualFirst,tail=end>=actualLast;
   if(head)top+=dp(2);if(tail){bottom-=dp(2);if(t instanceof android.text.Spanned){for(BoxMarkerSpan marker:((android.text.Spanned)t).getSpans(start,end,BoxMarkerSpan.class)){if(marker.exitGap>0)bottom-=Math.min(dp(marker.exitGap),Math.max(0,bottom-top-dp(2)));}}}if(bottom<=top)return;
   float inset=Math.min(dp(1+depth*9),Math.max(0,(right-left-dp(8))/2f));
   float l=left+inset,r=right-inset;
   android.graphics.Paint q=reusablePaint;q.reset();q.setAntiAlias(true);
   q.setColor(0xffd0d7d2);q.setStyle(android.graphics.Paint.Style.STROKE);q.setStrokeWidth(Math.max(1f,dp(1)*0.6f));
   float rad=Math.min(dp(5),(bottom-top)/2f);
   android.graphics.Path frame=new android.graphics.Path();
   frame.moveTo(l,head?top+rad:top);
   if(head){frame.quadTo(l,top,l+rad,top);frame.lineTo(r-rad,top);frame.quadTo(r,top,r,top+rad);}else frame.moveTo(r,top);
   frame.lineTo(r,tail?bottom-rad:bottom);
   if(tail){frame.quadTo(r,bottom,r-rad,bottom);frame.lineTo(l+rad,bottom);frame.quadTo(l,bottom,l,bottom-rad);}else frame.moveTo(l,bottom);
   frame.lineTo(l,head?top+rad:top);c.drawPath(frame,q);
   if(head&&!tail)c.drawLine(l+dp(6),bottom-dp(3),r-dp(6),bottom-dp(3),q);
  }
 }
 class BoxExitGapSpan implements android.text.style.LineHeightSpan {
  @Override public void chooseHeight(CharSequence t,int start,int end,int sv,int v,android.graphics.Paint.FontMetricsInt fm){
   fm.ascent=-dp(5);fm.top=fm.ascent;fm.descent=0;fm.bottom=0;fm.leading=0;
  }
 }
 class BoxFollowingTextGap implements android.text.style.LineHeightSpan {
  @Override public void chooseHeight(CharSequence t,int start,int end,int sv,int v,android.graphics.Paint.FontMetricsInt fm){
   if(!(t instanceof android.text.Spanned))return;
   int a=((android.text.Spanned)t).getSpanStart(this);
   if(a>=start&&a<end){fm.top=Math.min(fm.top,fm.ascent-dp(8));}
  }
 }
 void applyReaderBoxExitGaps(android.text.SpannableStringBuilder value){
  java.util.TreeSet<Integer> ends=new java.util.TreeSet<>();
  for(ReadingSectionFrame frame:value.getSpans(0,value.length(),ReadingSectionFrame.class)){
   int end=value.getSpanEnd(frame);
   if(end>=0&&end<value.length()&&value.charAt(end)=='\n')end++;
   ends.add(end);
  }
  for(int end:ends.descendingSet()){
   if(end<=0||end>=value.length()||value.charAt(end-1)!='\n'||Character.isWhitespace(value.charAt(end))||value.charAt(end)=='-')continue;
   value.insert(end,"\n");
   value.setSpan(new BoxExitGapSpan(),end,end+1,33);
  }
 }
 class BoxInsetSpan extends android.text.style.LeadingMarginSpan.Standard {
  BoxInsetSpan(){super(dp(8));}
 }
 static final int QUOTE_BORDER=0xffbcbcbc;
 static final int QUOTE_LABEL=0xff626262;
 static final NoteBoxes.Kind[] QUOTE_KINDS={NoteBoxes.Kind.FIRMAN,NoteBoxes.Kind.SABDA,NoteBoxes.Kind.SAHABAT,NoteBoxes.Kind.ULAMA};

 int legacyBoxBackground(NoteBoxes.Kind kind){
  return kind==NoteBoxes.Kind.FIRMAN?0xfffaf8f0:kind==NoteBoxes.Kind.SABDA?0xfff0f8f2:kind==NoteBoxes.Kind.HIKMAH?0xfff6f8fa:0xfff3f3f2;
 }
 int legacyBoxInk(NoteBoxes.Kind kind){
  return kind==NoteBoxes.Kind.FIRMAN?0xff96783e:kind==NoteBoxes.Kind.SABDA?0xff176b47:0xff666b68;
 }
 String boxLabel(NoteBoxes.Box box){
  return box.kind.label+(box.kind.sacred()&&!box.quote?":":"");
 }
 class QuoteSourceStyle extends android.text.style.MetricAffectingSpan {
  @Override public void updateDrawState(TextPaint paint){apply(paint);}
  @Override public void updateMeasureState(TextPaint paint){apply(paint);}
  private void apply(TextPaint paint){
   android.graphics.Typeface font=paint.getTypeface();
   int style=font==null?0:font.getStyle();
   paint.setTypeface(android.graphics.Typeface.create(font,style|android.graphics.Typeface.ITALIC));
   paint.setTextSize(paint.getTextSize()*0.78f);
  }
 }
 class QuoteSourceAlignment extends android.text.style.AlignmentSpan.Standard implements android.text.style.LineHeightSpan.WithDensity {
  QuoteSourceAlignment(){super(android.text.Layout.Alignment.ALIGN_OPPOSITE);}
  @Override public void chooseHeight(CharSequence t,int start,int end,int sv,int v,android.graphics.Paint.FontMetricsInt fm){
   if(!(t instanceof android.text.Spanned))return;
   android.text.Spanned sp=(android.text.Spanned)t;
   int a=sp.getSpanStart(this),b=sp.getSpanEnd(this);
   if(a<0||b<=a||end<=a||start>=b)return;
   compactReferenceLine(t,start,end,a,b,fm,null);
   }
   @Override public void chooseHeight(CharSequence t,int start,int end,int sv,int v,android.graphics.Paint.FontMetricsInt fm,TextPaint paint){
    if(!(t instanceof Spanned))return;
    Spanned sp=(Spanned)t;int a=sp.getSpanStart(this),b=sp.getSpanEnd(this);
    if(a<0||b<=a||end<=a||start>=b)return;
    compactReferenceLine(t,start,end,a,b,fm,paint);
   }
   private void compactReferenceLine(CharSequence t,int start,int end,int a,int b,android.graphics.Paint.FontMetricsInt fm,TextPaint paint){
    boolean arabic=false;
    for(int i=Math.max(a,start);i<Math.min(b,end);i++)if(Character.UnicodeScript.of(t.charAt(i))==Character.UnicodeScript.ARABIC){arabic=true;break;}
    if(paint!=null&&!arabic){
     android.graphics.Paint ref=new android.graphics.Paint(paint);
     ref.setTypeface(android.graphics.Typeface.create("sans-serif",android.graphics.Typeface.ITALIC));
     ref.setTextSize(paint.getTextSize()*0.78f);
     android.graphics.Paint.FontMetricsInt normal=ref.getFontMetricsInt();
     int natural=normal.descent-normal.ascent;
     int target=Math.max(natural,Math.round((ref.getTextSize()*1.3f-readerLineExtra())/readerLineMultiplier()));
     fm.ascent=normal.ascent-(target-natural);fm.descent=normal.descent;
     fm.top=fm.ascent;fm.bottom=fm.descent;fm.leading=0;
    }
    if(start<=a){fm.ascent-=dp(3);fm.top=Math.min(fm.top,fm.ascent);}
    if(end>=b){fm.descent+=dp(3);fm.bottom=Math.max(fm.bottom,fm.descent);}
  }
 }
 class QuoteSourceInset extends android.text.style.ReplacementSpan {
  @Override public int getSize(android.graphics.Paint p,CharSequence t,int a,int b,android.graphics.Paint.FontMetricsInt fm){return (int)Math.ceil(p.measureText(t,a,b))+dp(12);}
  @Override public void draw(android.graphics.Canvas c,CharSequence t,int a,int b,float x,int top,int y,int bottom,android.graphics.Paint p){c.drawText(t,a,b,x,y,p);}
 }
 class QuoteDividerSpan implements android.text.style.LineBackgroundSpan,android.text.style.LineHeightSpan {
  final int depth;final boolean explicit;
  QuoteDividerSpan(int depth,boolean explicit){this.depth=depth;this.explicit=explicit;}
  @Override public void chooseHeight(CharSequence t,int start,int end,int spanstartv,int v,android.graphics.Paint.FontMetricsInt fm){
   if(!explicit&&t instanceof Spanned){
    // Keep Malay translation at normal sans-serif metrics even when a salawat glyph uses Arabic fallback.
    android.graphics.Paint prose=new android.graphics.Paint();prose.setTypeface(android.graphics.Typeface.create("sans-serif",0));prose.setTextSize(android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,new int[]{14,16,18,22}[Math.max(0,Math.min(3,prefs.getInt("reader_font_level",1)))],getResources().getDisplayMetrics()));
    android.graphics.Paint.FontMetricsInt normal=prose.getFontMetricsInt();
    String line=t.subSequence(start,Math.min(end,t.length())).toString();
    if(line.matches("(?s).*[A-Za-z].*")){fm.ascent=Math.max(fm.ascent,normal.ascent);fm.descent=Math.min(fm.descent,normal.descent);fm.top=fm.ascent;fm.bottom=fm.descent;}
    if(start<=((Spanned)t).getSpanStart(this)){fm.ascent-=dp(t instanceof android.text.Editable?2:30);fm.top=Math.min(fm.top,fm.ascent);}
   }
  }
  @Override public void drawBackground(android.graphics.Canvas c,android.graphics.Paint p,int left,int right,int top,int baseline,int bottom,CharSequence t,int start,int end,int line){
   if(!explicit&&t instanceof Spanned&&start>((Spanned)t).getSpanStart(this))return;
   float inset=dp(10+depth*9);
   if(right-left<=2*inset)return;
   android.graphics.Paint rule=new android.graphics.Paint(p);rule.setColor(QUOTE_BORDER);rule.setStrokeWidth(1);
   float y=explicit?(top+bottom)/2f:top+dp(1);
   if(!explicit&&!(t instanceof android.text.Editable)){
    drawAutomaticTranslation(c,p,left+inset,right-inset,top+dp(14));
   }else c.drawLine(left+inset,y,right-inset,y,rule);
  }
 }
 void drawAutomaticTranslation(android.graphics.Canvas c,android.graphics.Paint p,float left,float right,float center){
  PagedLectureHeadingSpan heading=new PagedLectureHeadingSpan("Terjemahan");
  android.graphics.Paint q=heading.headingPaint(p);
  float width=heading.getSize(p,"Terjemahan",0,10,null);
  float x=(left+right-width)/2f;
  android.graphics.Paint rule=new android.graphics.Paint(p);rule.setColor(0xffafc1b6);float density=getResources().getDisplayMetrics().density;rule.setStrokeWidth(density);
  c.drawLine(left,center,right,center,rule);rule.setColor(0xffffffff);c.drawLine(left,center+density,right,center+density,rule);
  int baseline=Math.round(center-(q.ascent()+q.descent())/2f);
  heading.draw(c,"Terjemahan",0,10,x,0,baseline,0,p);
 }
 View automaticTranslationView(){
  return new View(this){final android.graphics.Paint p=new android.graphics.Paint(3);@Override protected void onDraw(android.graphics.Canvas c){super.onDraw(c);drawAutomaticTranslation(c,p,0,getWidth(),getHeight()/2f);}};
 }
 void applyBoxSpans(android.text.Spannable value){
  NoteBoxes.Document document=NoteBoxes.parse(value.toString());
  for(NoteBoxes.Box box:document.boxes){
   int tail=box.closed?box.closeEnd:box.bodyEnd;

   boolean plainFrame=box.quote||box.kind==NoteBoxes.Kind.HIKMAH;
   int ink=legacyBoxInk(box.kind);
   String label=boxLabel(box);
   value.setSpan(new BoxMarkerSpan(label,ink,plainFrame),box.start,box.headEnd,33);
   if(box.closed){
    boolean gap=box.end<value.length()&&!Character.isWhitespace(value.charAt(box.end))&&value.charAt(box.end)!='-';
    value.setSpan(new BoxMarkerSpan("",ink,plainFrame,gap?5:0),box.bodyEnd,box.closeEnd,33);
   }
   if(tail>box.start)value.setSpan(new BoxBodySpan(box,legacyBoxBackground(box.kind),ink,tail),box.start,tail,33);
   int insetStart=box.start;
   if(insetStart<box.bodyEnd)value.setSpan(new BoxInsetSpan(),insetStart,box.bodyEnd,33);
   int from=box.bodyStart;
   for(NoteBoxes.Box child:box.children){
    applyBoxTextSpans(value,document.text,from,child.start,box,false);
    from=child.end;
   }
   applyBoxTextSpans(value,document.text,from,box.bodyEnd,box,true);
  }
  for(int[] orphan:document.orphanEnds){
   int end=orphan[1];
   while(end>orphan[0]&&(value.charAt(end-1)=='\n'||value.charAt(end-1)=='\r'))end--;
   value.setSpan(new BoxMarkerSpan("",QUOTE_LABEL,true),orphan[0],end,33);
  }
 }
 boolean isStandaloneReference(String line){
  return line.trim().matches("(?i)^(?:(?:Sumber|Rujukan)\\s*:\\s*.+|(?:Surah|Riwayat)\\s+.{1,140})$");
 }
 void styleStandaloneReferences(android.text.Spannable value,int start,int end){
  String raw=value.subSequence(start,end).toString();
  for(int p=0;p<raw.length();){
   int q=raw.indexOf('\n',p);if(q<0)q=raw.length();
   if(isStandaloneReference(raw.substring(p,q))&&value.getSpans(start+p,start+q,QuoteSourceStyle.class).length==0){
    value.setSpan(new QuoteSourceStyle(),start+p,start+q,33);
    value.setSpan(new QuoteSourceAlignment(),start+p,start+q,33);
    if(start+q>start+p&&value.getSpans(start+q-1,start+q,QuoteSourceInset.class).length==0)value.setSpan(new QuoteSourceInset(),start+q-1,start+q,33);
   }
   p=q+1;
  }
 }
 void applyBoxTextSpans(android.text.Spannable value,String text,int start,int end,NoteBoxes.Box box,boolean lastPart){
  if(start>=end||(!lastPart&&!box.quote&&!box.kind.sacred()))return;
  String content=text.substring(start,end);
  NoteBoxes.SourceParagraph source=NoteBoxes.sourceParagraph(content,lastPart);
  if(box.quote){
   NoteBoxes.QuoteParts parts=new NoteBoxes.QuoteParts(content,source.start);
   enlargeSacredArabic(value,start,start+parts.arabicEnd);
   if(parts.explicitDivider){
    int from=start+parts.arabicEnd,to=start+parts.translationStart;
    while(to>from&&(text.charAt(to-1)=='\n'||text.charAt(to-1)=='\r'))to--;
    if(to>from){
     value.setSpan(new BoxMarkerSpan("",QUOTE_LABEL,true),from,to,33);
     value.setSpan(new QuoteDividerSpan(box.depth,true),from,to,33);
    }
   }else if(parts.translationStart<parts.translationEnd){
    int translation=start+parts.translationStart;
    int lineEnd=text.indexOf('\n',translation);
    if(lineEnd<0||lineEnd>start+parts.translationEnd)lineEnd=start+parts.translationEnd;
    String firstLine=text.substring(translation,lineEnd).trim();
    // A hash heading already owns its divider in the reader. Do not attach
    // a second automatic quote divider to the editable translation paragraph.
    if(!firstLine.startsWith("##")&&!firstLine.startsWith("\u2063"))
     value.setSpan(new QuoteDividerSpan(box.depth,false),translation,start+parts.translationEnd,33);
   }
  }else if(box.kind.sacred()){
   enlargeSacredArabic(value,start,start+source.start);
  }
  styleStandaloneReferences(value,start,end);
  if(source.end>source.start){
   if(value.getSpans(start+source.start,start+source.end,QuoteSourceStyle.class).length==0){
    value.setSpan(new QuoteSourceStyle(),start+source.start,start+source.end,33);
    value.setSpan(new QuoteSourceAlignment(),start+source.start,start+source.end,33);
   }
    if(start+source.end>start+source.start&&value.getSpans(start+source.end-1,start+source.end,QuoteSourceInset.class).length==0)value.setSpan(new QuoteSourceInset(),start+source.end-1,start+source.end,33);
  }
 }
 View islamicOrnamentView(final String kind){
  View v=new View(this){
   @Override protected void onDraw(android.graphics.Canvas c){super.onDraw(c);float w=Math.min(dp(270),getWidth()*0.90f);if(w>0)drawIslamicOrnament(c,(getWidth()-w)/2f,getHeight()/2f,w,kind);}
  };v.setContentDescription("Pemisah "+kind);return v;
 }
 void drawIslamicOrnament(android.graphics.Canvas c,float x,float y,float w,String kind){
  if(w<=0)return;c.save();c.translate(x+w/2f,y);
  float scale=Math.min(w/270f,(float)dp(1));c.scale(scale,scale);
  android.graphics.Paint p=new android.graphics.Paint(3);p.setColor(0xffb3a16a);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(0.8f);
  c.drawLine(-135,0,-15,0,p);c.drawLine(15,0,135,0,p);
  if("FLOWER".equals(kind)){
   for(int i=0;i<8;i++){c.save();c.rotate(i*45f);c.drawOval(-2.5f,-10f,2.5f,-3f,p);c.restore();}c.drawCircle(0,0,2.5f,p);
  }else if("CLASSIC".equals(kind)){
   for(int side:new int[]{-1,1}){c.save();c.scale(side,1);android.graphics.Path leaf=new android.graphics.Path();leaf.moveTo(0,0);leaf.cubicTo(3,-9,13,-9,12,-2);leaf.cubicTo(10,3,5,3,0,0);c.drawPath(leaf,p);c.restore();}c.drawCircle(0,0,2,p);
  }else{
  for(int d:new int[]{8,4}){android.graphics.Path diamond=new android.graphics.Path();diamond.moveTo(0,-d);diamond.lineTo(d,0);diamond.lineTo(0,d);diamond.lineTo(-d,0);diamond.close();c.drawPath(diamond,p);}
  }
  c.restore();
 }
 class ReaderOrnamentSpan extends android.text.style.ReplacementSpan {
  final String kind;ReaderOrnamentSpan(String k){kind=k;}
  int width(android.graphics.Paint p){return dp(270);}
  @Override public int getSize(android.graphics.Paint p,CharSequence t,int a,int b,android.graphics.Paint.FontMetricsInt fm){if(fm!=null){fm.ascent=-dp(17);fm.top=fm.ascent;fm.descent=dp(17);fm.bottom=fm.descent;}return width(p);}
  @Override public void draw(android.graphics.Canvas c,CharSequence t,int a,int b,float x,int top,int y,int bottom,android.graphics.Paint p){drawIslamicOrnament(c,x,(top+bottom)/2f,width(p),kind);}
 }
 class DividerCenterSpan extends android.text.style.AlignmentSpan.Standard {DividerCenterSpan(){super(android.text.Layout.Alignment.ALIGN_CENTER);}}
 class EditorDividerSpan extends ReaderOrnamentSpan {
  EditorDividerSpan(String kind){super(kind);}
  @Override int width(android.graphics.Paint p){return editor==null?dp(270):Math.max(dp(24),Math.min(dp(270),editor.getWidth()-editor.getCompoundPaddingLeft()-editor.getCompoundPaddingRight()-dp(22)));}
 }
 // Keep user text out of structural marker lines: a broken marker would expose raw tags.
 private static final java.util.regex.Pattern TYPED_BOX_MARKER=
  java.util.regex.Pattern.compile("(?m)^("+NoteBoxes.MARKER+")([^\\r\\n]+)");
 void repairTypedBoxMarkers(android.text.Editable e,boolean[] restoring,int changeStart,int changeCount){
  int from=changeStart,to=Math.min(e.length(),changeStart+changeCount);
  while(from>0&&e.charAt(from-1)!='\n'&&e.charAt(from-1)!='\r')from--;
  while(to<e.length()&&e.charAt(to)!='\n'&&e.charAt(to)!='\r')to++;
  java.util.regex.Matcher m=TYPED_BOX_MARKER.matcher(e).region(from,to);
  if(!m.find())return;
  ArrayList<Integer> breaks=new ArrayList<>();
  do{breaks.add(m.start(4));}while(m.find());
  restoring[0]=true;
  try{
   for(int i=breaks.size()-1;i>=0;i--)e.insert(breaks.get(i),"\n");
  }finally{restoring[0]=false;}
 }
 // Length-preserving display only: editing and persistence keep the original characters.
 static class LectureHeadingDisplay implements android.text.Spanned, android.text.GetChars {
  final android.text.Spanned source;
  LectureHeadingDisplay(android.text.Spanned source){this.source=source;}
  public int length(){return source.length();}
  public char charAt(int i){
   char c=source.charAt(i);
   if(c=='\n'||c=='\r')return c;
   int start=i;while(start>0&&source.charAt(start-1)!='\n'&&source.charAt(start-1)!='\r')start--;
   if(source.charAt(start)!='\u2063')return c;
   return i==start?'#':Character.toUpperCase(c);
  }
  public void getChars(int start,int end,char[] dest,int off){
   android.text.TextUtils.getChars(source,start,end,dest,off);
   if(start==end)return;
   int lineStart=start;
   while(lineStart>0&&source.charAt(lineStart-1)!='\n'&&source.charAt(lineStart-1)!='\r')lineStart--;
   boolean heading=source.charAt(lineStart)=='\u2063';
   for(int i=start;i<end;i++){
    int index=off+i-start;
    char c=dest[index];
    if(c=='\n'||c=='\r'){
     lineStart=i+1;
     heading=lineStart<end&&source.charAt(lineStart)=='\u2063';
    }else if(heading){
     dest[index]=i==lineStart?'#':Character.toUpperCase(c);
    }
   }
  }
  public CharSequence subSequence(int start,int end){
   char[] chars=new char[end-start];getChars(start,end,chars,0);
   android.text.SpannableString result=new android.text.SpannableString(new String(chars));
   android.text.TextUtils.copySpansFrom(source,start,end,Object.class,result,0);return result;
  }
  public String toString(){char[] chars=new char[length()];getChars(0,length(),chars,0);return new String(chars);}
  public <T>T[] getSpans(int a,int b,Class<T> type){return source.getSpans(a,b,type);}
  public int getSpanStart(Object o){return source.getSpanStart(o);}
  public int getSpanEnd(Object o){return source.getSpanEnd(o);}
  public int getSpanFlags(Object o){return source.getSpanFlags(o);}
  public int nextSpanTransition(int a,int b,Class type){return source.nextSpanTransition(a,b,type);}
 }
 static class LectureHeadingTransformation implements android.text.method.TransformationMethod {
  public CharSequence getTransformation(CharSequence source,View view){return source instanceof android.text.Spanned?new LectureHeadingDisplay((android.text.Spanned)source):source;}
  public void onFocusChanged(View view,CharSequence source,boolean focused,int direction,android.graphics.Rect previous){}
 }
 static class LectureHeadingVisualSpan extends android.text.style.MetricAffectingSpan {
  private void apply(android.text.TextPaint p){android.graphics.Typeface old=p.getTypeface();int style=old==null?0:old.getStyle();p.setTypeface(android.graphics.Typeface.create(old,style|android.graphics.Typeface.BOLD));}
  @Override public void updateDrawState(android.text.TextPaint p){apply(p);}
  @Override public void updateMeasureState(android.text.TextPaint p){apply(p);}
 }
 class EditorNumberIndent extends android.text.style.LeadingMarginSpan.Standard {
  EditorNumberIndent(int width){super(0,width);}
 }
 class EditorNumberSpace extends android.text.style.ReplacementSpan {
  @Override public int getSize(android.graphics.Paint p,CharSequence t,int a,int b,android.graphics.Paint.FontMetricsInt fm){return dp(5);}
  @Override public void draw(android.graphics.Canvas c,CharSequence t,int a,int b,float x,int top,int y,int bottom,android.graphics.Paint p){}
 }
 void refreshEditorNumberIndent(android.text.Editable e){
  for(EditorNumberIndent span:e.getSpans(0,e.length(),EditorNumberIndent.class))e.removeSpan(span);
  for(EditorNumberSpace span:e.getSpans(0,e.length(),EditorNumberSpace.class))e.removeSpan(span);
  if(editor==null||editor.getText()!=e)return;
  java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?m)^([0-9]+\\))([ \\t]+)(?=\\S)[^\\n]*").matcher(e.toString());
  while(m.find()){
   int width=(int)Math.ceil(editor.getPaint().measureText(m.group(1)))+dp(5);
   int end=m.end();if(end<e.length()&&e.charAt(end)=='\n')end++;
   e.setSpan(new EditorNumberIndent(width),m.start(),end,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
   e.setSpan(new EditorNumberSpace(),m.start(2),m.end(2),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
  }
 }
 // A size or font span must cover the joining characters inside Quranic words.
 private static final java.util.regex.Pattern ARABIC_TEXT_RUNS=java.util.regex.Pattern.compile(
  "[\\p{IsArabic}\\p{M}\\u200C\\u200D\\u0640]+(?:[ \\t]+[\\p{IsArabic}\\p{M}\\u200C\\u200D\\u0640]+)*");
 android.graphics.Typeface amiriFace;
 android.graphics.Typeface getAmiriFace(){
  if(amiriFace==null)try{amiriFace=android.graphics.Typeface.createFromAsset(getAssets(),"amiri/Amiri-Regular.ttf");}catch(Exception e){amiriFace=android.graphics.Typeface.create("serif",0);}
  return amiriFace;
 }
 void applyReaderAmiri(android.text.Spannable value){
  if(!prefs.getBoolean("reader_arabic_clear_font",false))return;
  java.util.regex.Matcher m=ARABIC_TEXT_RUNS.matcher(value);
  while(m.find())value.setSpan(new EditorArabicFontSpan(),m.start(),m.end(),33);
 }
 class EditorArabicFontSpan extends android.text.style.MetricAffectingSpan {
  private void apply(android.text.TextPaint p){android.graphics.Typeface old=p.getTypeface();p.setTypeface(android.graphics.Typeface.create(getAmiriFace(),old==null?0:old.getStyle()));}
  @Override public void updateDrawState(android.text.TextPaint p){apply(p);}
  @Override public void updateMeasureState(android.text.TextPaint p){apply(p);}
 }
 void refreshEditorArabicFont(android.text.Editable e){
  for(EditorArabicFontSpan span:e.getSpans(0,e.length(),EditorArabicFontSpan.class))e.removeSpan(span);
  if(!prefs.getBoolean("reader_arabic_clear_font",false))return;
  java.util.regex.Matcher m=ARABIC_TEXT_RUNS.matcher(e);
  while(m.find())e.setSpan(new EditorArabicFontSpan(),m.start(),m.end(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
 }
 class SacredArabicSizeSpan extends android.text.style.MetricAffectingSpan {
  private void apply(android.text.TextPaint p){p.setTextSize(p.getTextSize()+android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,2,getResources().getDisplayMetrics()));}
  @Override public void updateDrawState(android.text.TextPaint p){apply(p);}
  @Override public void updateMeasureState(android.text.TextPaint p){apply(p);}
 }
 void enlargeSacredArabic(android.text.Spannable value,int start,int end){
  if(start<0||end<=start)return;
  java.util.regex.Matcher m=ARABIC_TEXT_RUNS.matcher(value);
  m.region(start,end);
  while(m.find())value.setSpan(new SacredArabicSizeSpan(),m.start(),m.end(),33);
 }
 // Table cell direction is independent of the surrounding paragraph.
 int tableCellDirection(String value){
  boolean rtl=false,ltr=false,digit=false;
  for(int i=0;i<value.length();){int cp=value.codePointAt(i);i+=Character.charCount(cp);byte d=Character.getDirectionality(cp);
   if(d==Character.DIRECTIONALITY_RIGHT_TO_LEFT||d==Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC)rtl=true;
   else if(d==Character.DIRECTIONALITY_LEFT_TO_RIGHT)ltr=true;
   if(Character.isDigit(cp))digit=true;
  }
  return ltr?0:rtl?1:digit?2:0;
 }
 class EditorTableRowSpan extends android.text.style.ReplacementSpan {
  final String[] cells;final boolean header,separator;final int ratio;final int[] bg;final int[] widths;
  EditorTableRowSpan(String line,boolean h,boolean sep,int r,int[] colors,int[] w){cells=simpleTableCells(line);header=h;separator=sep;ratio=r;bg=colors;widths=w;}
  int width(){return Math.max(dp(80),editor==null?dp(240):editor.getWidth()-editor.getTotalPaddingLeft()-editor.getTotalPaddingRight());}
  android.text.StaticLayout cellLayout(android.graphics.Paint p,int i,int w){
   android.text.TextPaint q=new android.text.TextPaint(p);q.setColor(0xff24292f);q.setTypeface(header?android.graphics.Typeface.DEFAULT_BOLD:android.graphics.Typeface.DEFAULT);
   String value=cells[i].trim();int dir=tableCellDirection(value);
   return android.text.StaticLayout.Builder.obtain(value,0,value.length(),q,Math.max(1,w-dp(8))).setTextDirection(dir==1?android.text.TextDirectionHeuristics.RTL:android.text.TextDirectionHeuristics.LTR).setAlignment(dir==2?android.text.Layout.Alignment.ALIGN_CENTER:android.text.Layout.Alignment.ALIGN_NORMAL).setIncludePad(false).build();
  }
  int cellWidth(int i){return cells.length==2?(i==0?width()*ratio/100:width()-width()*ratio/100):cells.length==3?(i==2?width()-width()*widths[0]/100-width()*widths[1]/100:width()*widths[i]/100):width()/cells.length;} int height(android.graphics.Paint p){if(separator)return 1;int h=0;for(int i=0;i<cells.length;i++)h=Math.max(h,cellLayout(p,i,cellWidth(i)).getHeight());return h+dp(4);}
  @Override public int getSize(android.graphics.Paint p,CharSequence t,int a,int b,android.graphics.Paint.FontMetricsInt fm){if(t instanceof android.text.Spanned&&a!=((android.text.Spanned)t).getSpanStart(this))return 0;if(fm!=null){fm.ascent=-height(p);fm.top=fm.ascent;fm.descent=0;fm.bottom=0;}return width();}
  @Override public void draw(android.graphics.Canvas c,CharSequence t,int a,int b,float x,int top,int y,int bottom,android.graphics.Paint p){
   // Android may split a replacement span into multiple bidi or styled runs.
   // Render the complete table row only for its first logical run.
   if(t instanceof android.text.Spanned&&a!=((android.text.Spanned)t).getSpanStart(this))return;
   int w=width(),left=w*ratio/100;android.graphics.Paint rule=new android.graphics.Paint();rule.setColor(0xffd0d7d2);
   if(!separator){int pos=0;for(int i=0;i<cells.length;i++){int cw=cellWidth(i);android.graphics.Paint fill=new android.graphics.Paint();fill.setColor(i<bg.length?bg[i]:0);c.drawRect(x+pos,y-height(p),x+pos+cw,y,fill);c.save();c.translate(x+pos+dp(4),y-height(p)+dp(2));cellLayout(p,i,cw).draw(c);c.restore();pos+=cw;}}
   c.drawLine(x,y-1,x+w,y-1,rule);
  }
 }
 boolean isDspKhulasah(String raw){String[] h=simpleTableCells(raw.split("\\r?\\n")[0]);return h.length==3&&h[0].trim().equals("DSP-KHULASAH")&&h[1].trim().equals("Huraian")&&h[2].trim().equals("Rujukan");}
 class EditorDspSpan extends EditorSummarySpan {
  EditorDspSpan(String raw,String key){super(raw,key);}
  android.text.StaticLayout part(android.graphics.Paint p,String v,int kind){android.text.TextPaint q=new android.text.TextPaint(p);q.setTypeface(android.graphics.Typeface.DEFAULT);q.setColor(kind==0?0xff176b47:kind==1?0xff202124:0xff748078);q.setTextSize(Math.max(dp(11),p.getTextSize()+(kind==0?dp(2):kind==2?-dp(3):0)));return android.text.StaticLayout.Builder.obtain(v,0,v.length(),q,Math.max(1,width()-dp(76))).setTextDirection(kind==0?android.text.TextDirectionHeuristics.RTL:android.text.TextDirectionHeuristics.LTR).setAlignment(kind==1?android.text.Layout.Alignment.ALIGN_NORMAL:kind==0?android.text.Layout.Alignment.ALIGN_NORMAL:android.text.Layout.Alignment.ALIGN_OPPOSITE).setIncludePad(false).build();}
  @Override int height(android.graphics.Paint p){int h=dp(12);for(int i=2;i<lines.length;i++){h+=dp(18);for(int j=0;j<3;j++)h+=part(p,cell(i,j),j).getHeight();}return h;}
  @Override public void draw(android.graphics.Canvas c,CharSequence t,int a,int b,float x,int top,int y,int bottom,android.graphics.Paint p){float yy=y-height(p);android.graphics.Paint q=new android.graphics.Paint(3);android.graphics.RectF rect=new android.graphics.RectF(x+1,yy+1,x+width()-1,y-1);q.setColor(0xfffdfefa);c.drawRoundRect(rect,dp(12),dp(12),q);q.setStyle(android.graphics.Paint.Style.STROKE);q.setColor(0xffd8ded9);c.drawRoundRect(rect,dp(12),dp(12),q);q.setStyle(android.graphics.Paint.Style.FILL);yy+=dp(6);for(int i=2;i<lines.length;i++){if(i>2){q.setColor(0xffd8ded9);c.drawLine(x+dp(10),yy,x+width()-dp(10),yy,q);}yy+=dp(7);q.setColor(i%2==0?0xff47745d:0xff92743b);q.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);q.setTextSize(p.getTextSize()+dp(6));c.drawText(String.format(java.util.Locale.US,"%02d",i-1),x+dp(10),yy-q.ascent(),q);for(int j=0;j<3;j++){android.text.StaticLayout l=part(p,cell(i,j),j);c.save();c.translate(x+dp(64),yy);l.draw(c);c.restore();yy+=l.getHeight();}yy+=dp(11);}}
 }
 class EditorSummarySpan extends android.text.style.ReplacementSpan {
  final String[] lines; final String raw; final String key;
  EditorSummarySpan(String raw,String key){this.raw=raw;this.key=key;lines=raw.split("\\r?\\n");}
  int width(){return Math.max(dp(80),editor==null?dp(240):editor.getWidth()-editor.getTotalPaddingLeft()-editor.getTotalPaddingRight());}
  String cell(int row,int col){String[] cells=simpleTableCells(lines[row]);return col<cells.length?cells[col].trim():"";}
  android.text.StaticLayout layout(android.graphics.Paint p,String value,int kind,int w){
   android.text.TextPaint q=new android.text.TextPaint(p);q.setColor(kind==0?0xff666b68:0xff176b47);q.setTypeface(kind==1?android.graphics.Typeface.DEFAULT_BOLD:android.graphics.Typeface.DEFAULT);q.setTextSize(Math.max(dp(10),p.getTextSize()+(kind==1?dp(10):kind==0?-dp(3):0)));
   return android.text.StaticLayout.Builder.obtain(value,0,value.length(),q,Math.max(1,w-dp(24))).setAlignment(android.text.Layout.Alignment.ALIGN_CENTER).setIncludePad(true).build();
  }
  int cardHeight(android.graphics.Paint p,int row,int col,int w){int label=row==0?0:(lines.length==7?4:3);String detail=lines.length==7?cell(row==0?3:6,col):"";return dp(31)+layout(p,cell(label,col),0,w).getHeight()+layout(p,cell(label==0?2:label+1,col),1,w).getHeight()+(detail.isEmpty()?0:dp(4)+layout(p,detail,2,w).getHeight());}
  int rowHeight(android.graphics.Paint p,int row){int w=width()/2-dp(6);return Math.max(cardHeight(p,row,0,w),cardHeight(p,row,1,w));}
  int height(android.graphics.Paint p){return rowHeight(p,0)+rowHeight(p,1)+dp(12);}
  @Override public int getSize(android.graphics.Paint p,CharSequence t,int a,int b,android.graphics.Paint.FontMetricsInt fm){if(fm!=null){fm.ascent=-height(p);fm.top=fm.ascent;fm.descent=0;fm.bottom=0;}return width();}
  @Override public void draw(android.graphics.Canvas c,CharSequence t,int a,int b,float x,int top,int y,int bottom,android.graphics.Paint p){
   int w=width()/2-dp(6);float yy=y-height(p)+dp(3);android.graphics.Paint fill=new android.graphics.Paint(3);
   for(int row=0;row<2;row++){int h=rowHeight(p,row),label=row==0?0:(lines.length==7?4:3);for(int col=0;col<2;col++){float xx=x+col*width()/2+dp(3);android.graphics.RectF rect=new android.graphics.RectF(xx,yy,xx+w,yy+h);fill.setStyle(android.graphics.Paint.Style.FILL);fill.setColor(summaryCardBg(key,raw,col));c.drawRoundRect(rect,dp(12),dp(12),fill);fill.setStyle(android.graphics.Paint.Style.STROKE);fill.setStrokeWidth(dp(1));fill.setColor(0xffd8ded9);c.drawRoundRect(rect,dp(12),dp(12),fill);
    float ty=yy+dp(10);String[] values={cell(label,col),cell(label==0?2:label+1,col),lines.length==7?cell(row==0?3:6,col):""};for(int k=0;k<3;k++){if(k==2&&values[k].isEmpty())continue;android.text.StaticLayout l=layout(p,values[k],k,w);c.save();c.translate(xx+dp(12),ty);l.draw(c);c.restore();ty+=l.getHeight()+dp(5);}
   }yy+=h+dp(6);}
  }
 }
 class EditorSummaryHiddenSpan extends android.text.style.ReplacementSpan implements android.text.style.LineHeightSpan {
  @Override public void chooseHeight(CharSequence text,int start,int end,int spanstartv,int v,android.graphics.Paint.FontMetricsInt fm){
   if(!(text instanceof android.text.Spanned)||start>=end)return;
   android.text.Spanned sp=(android.text.Spanned)text;
   int a=sp.getSpanStart(this),b=sp.getSpanEnd(this);
   if(start<a||start>=b||end>b+1)return;
   int extra=editor==null?0:Math.round(editor.getLineSpacingExtra());
   fm.top=-1;fm.ascent=-1;fm.descent=-extra;fm.bottom=fm.descent;fm.leading=0;
  }
  @Override public int getSize(android.graphics.Paint p,CharSequence t,int a,int b,android.graphics.Paint.FontMetricsInt fm){if(fm!=null){fm.ascent=0;fm.top=0;fm.descent=0;fm.bottom=0;}return 0;}
  @Override public void draw(android.graphics.Canvas c,CharSequence t,int a,int b,float x,int top,int y,int bottom,android.graphics.Paint p){}
 }
 void refreshEditorTables(android.text.Editable e){
  for(EditorSummaryHiddenSpan span:e.getSpans(0,e.length(),EditorSummaryHiddenSpan.class))e.removeSpan(span);
  for(EditorSummarySpan span:e.getSpans(0,e.length(),EditorSummarySpan.class))e.removeSpan(span);
  for(EditorTableRowSpan span:e.getSpans(0,e.length(),EditorTableRowSpan.class))e.removeSpan(span);
  java.util.regex.Matcher m=SIMPLE_TABLE.matcher(e);
  while(m.find()){String raw=m.group();if(isSummaryTable(raw.split("\\r?\\n"))||isDspKhulasah(raw)){int pos=m.start(),row=0;while(pos<m.end()){int end=pos;while(end<m.end()&&e.charAt(end)!='\n')end++;if(end>pos){if(row==0)e.setSpan(isDspKhulasah(raw)?new EditorDspSpan(raw,selected):new EditorSummarySpan(raw,selected),pos,end,33);else e.setSpan(new EditorSummaryHiddenSpan(),pos,end,33);}pos=end+1;row++;}continue;}int ratio=prefs.getInt(simpleTableRatioKey(selected,raw),25);int start=m.start(),row=0;
   while(start<m.end()){int end=start;while(end<m.end()&&e.charAt(end)!='\n')end++;if(end>start)e.setSpan(new EditorTableRowSpan(e.subSequence(start,end).toString(),row==0,row==1,ratio,new int[]{TABLE_BG[tableBgIndex(selected,raw,0)],TABLE_BG[tableBgIndex(selected,raw,1)],TABLE_BG[tableBgIndex(selected,raw,2)]},tableWidths(selected,raw,simpleTableCells(raw.split("\\r?\\n")[0]).length)),start,end,33);start=end+1;row++;}
  }
 }
 void refreshEditorBoxes(android.text.Editable e){
  for(SacredArabicSizeSpan span:e.getSpans(0,e.length(),SacredArabicSizeSpan.class))e.removeSpan(span);
  refreshEditorArabicFont(e);
  for(LectureHeadingVisualSpan span:e.getSpans(0,e.length(),LectureHeadingVisualSpan.class))e.removeSpan(span);
  java.util.regex.Matcher heading=lectureHeadingPattern(e.toString()).matcher(e.toString());
  while(heading.find())if(heading.start()<heading.end()&&e.charAt(heading.start())=='\u2063')e.setSpan(new LectureHeadingVisualSpan(),heading.start(),heading.end(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
  for(OriginalPageSpan span:e.getSpans(0,e.length(),OriginalPageSpan.class))e.removeSpan(span);
  java.util.regex.Matcher pageMarks=java.util.regex.Pattern.compile("(?m)^---MSASAL:([0-9]{1,7})---[ \\t]*$").matcher(e.toString());
  while(pageMarks.find())e.setSpan(new OriginalPageSpan("❖ Muka Surat "+pageMarks.group(1)+" ❖"),pageMarks.start(),pageMarks.end(),33);
  // Match the unindented reader section paragraphs without changing stored text.
  for(SectionIndentSpan span:e.getSpans(0,e.length(),SectionIndentSpan.class))e.removeSpan(span);
  for(SectionGapSpan span:e.getSpans(0,e.length(),SectionGapSpan.class))e.removeSpan(span);
  refreshEditorNumberIndent(e);
  refreshEditorTables(e);
  for(DividerCenterSpan span:e.getSpans(0,e.length(),DividerCenterSpan.class))e.removeSpan(span);
  for(EditorDividerSpan span:e.getSpans(0,e.length(),EditorDividerSpan.class))e.removeSpan(span);
  java.util.regex.Matcher div=java.util.regex.Pattern.compile("(?m)^---(FLOWER|GEOMETRIC|CLASSIC)---$").matcher(e.toString());
  while(div.find()){e.setSpan(new EditorDividerSpan(div.group(1)),div.start(),div.end(),33);e.setSpan(new DividerCenterSpan(),div.start(),div.end(),33);}

  for(BoxMarkerSpan span:e.getSpans(0,e.length(),BoxMarkerSpan.class))e.removeSpan(span);
  for(BoxFollowingTextGap span:e.getSpans(0,e.length(),BoxFollowingTextGap.class))e.removeSpan(span);
  java.util.regex.Matcher readingMarks=java.util.regex.Pattern.compile("(?m)^---(BERKOTAK|MATAN|SYARAHAN|DALIL|TERJEMAHAN|KHULASAH|DOA|IKTIBAR|SYAFII|HANAFI|MALIKI|HANBALI|MUQARAN|TAMAT)---$").matcher(e.toString());
  for(ReadingSectionFrame f:e.getSpans(0,e.length(),ReadingSectionFrame.class))e.removeSpan(f);
  for(ReadingSectionInset f:e.getSpans(0,e.length(),ReadingSectionInset.class))e.removeSpan(f);
  for(EditorSectionFrame f:e.getSpans(0,e.length(),EditorSectionFrame.class))e.removeSpan(f);
  int boundedSectionStart=-1;
  while(readingMarks.find()){
   String k=readingMarks.group(1);
   String label=k.equals("MATAN")?"المتن · Matan":k.equals("SYARAHAN")?"الشرح · Syarahan":k.equals("DALIL")?"الدليل · Dalil":k.equals("TERJEMAHAN")?"الترجمة · Terjemahan":k.equals("SYAFII")?"الشَّافِعِيُّ · Syafi‘i":k.equals("HANAFI")?"الْحَنَفِيُّ · Hanafi":k.equals("MALIKI")?"الْمَالِكِيُّ · Maliki":k.equals("HANBALI")?"الْحَنْبَلِيُّ · Hanbali":k.equals("MUQARAN")?"الْفِقْهُ الْمُقَارَنُ · Fiqh Muqaran":k.equals("DOA")?"الدُّعَاءُ · Do'a":k.equals("KHULASAH")?"الخُلَاصَةُ · Khulasah":k.equals("IKTIBAR")?"الدُّرُوسُ وَالْعِبَرُ · Pengajaran & Iktibar":"";
   e.setSpan(new BoxMarkerSpan(k.equals("BERKOTAK")?"":label,0xff176b47,false),readingMarks.start(),readingMarks.end(),33);
   if(k.equals("TAMAT")){
    if(boundedSectionStart>=0){
     int finish=readingMarks.start();
     while(finish>boundedSectionStart&&Character.isWhitespace(e.charAt(finish-1)))finish--;
     if(finish>boundedSectionStart){
      e.setSpan(new EditorSectionFrame(),boundedSectionStart,finish,33);
      e.setSpan(new ReadingSectionInset(),boundedSectionStart,finish,33);
     }
    }
    boundedSectionStart=-1;
   }else boundedSectionStart=readingMarks.start();
  }
  // Never extend a missing closing marker across the editable document.
  for(BoxBodySpan span:e.getSpans(0,e.length(),BoxBodySpan.class))e.removeSpan(span);
  for(BoxInsetSpan span:e.getSpans(0,e.length(),BoxInsetSpan.class))e.removeSpan(span);
  for(QuoteSourceStyle span:e.getSpans(0,e.length(),QuoteSourceStyle.class))e.removeSpan(span);
  for(QuoteSourceAlignment span:e.getSpans(0,e.length(),QuoteSourceAlignment.class))e.removeSpan(span);
  for(QuoteSourceInset span:e.getSpans(0,e.length(),QuoteSourceInset.class))e.removeSpan(span);
  for(QuoteDividerSpan span:e.getSpans(0,e.length(),QuoteDividerSpan.class))e.removeSpan(span);
  applyBoxSpans(e);
 }
 void clearSelectedFormatting(){
  if(editor==null)return;
  int a=Math.min(editor.getSelectionStart(),editor.getSelectionEnd()),b=Math.max(editor.getSelectionStart(),editor.getSelectionEnd());
  if(a<0||a==b){Toast.makeText(this,"Pilih teks dahulu",Toast.LENGTH_SHORT).show();return;}
  android.text.Editable e=editor.getText();
  for(android.text.style.CharacterStyle span:e.getSpans(a,b,android.text.style.CharacterStyle.class)){
   if(!(span instanceof android.text.style.StyleSpan)&&!(span instanceof android.text.style.UnderlineSpan))continue;
   int x=e.getSpanStart(span),y=e.getSpanEnd(span);
   if(x>=b||y<=a)continue;
   e.removeSpan(span);
   if(x<a)e.setSpan(copyLiveStyle(span),x,a,33);
   if(y>b)e.setSpan(copyLiveStyle(span),b,y,33);
  }
  save();
 }
 android.text.style.CharacterStyle copyLiveStyle(android.text.style.CharacterStyle span){
  return span instanceof android.text.style.UnderlineSpan?new android.text.style.UnderlineSpan():new android.text.style.StyleSpan(((android.text.style.StyleSpan)span).getStyle());
 }
 org.json.JSONArray personalFormatPresets(){
  try{return new org.json.JSONArray(prefs.getString("personal_format_presets","[]"));}catch(Exception e){return new org.json.JSONArray();}
 }
 void showEditorFormatPresets(){
  if(editor==null)return;
  final String[] names={"Tajuk kitab","Dalil al-Quran","Kalam ulama","Fasal dan subtopik","Catatan penting","Tebal","Condong","Garis bawah"};
  final org.json.JSONArray own=personalFormatPresets();
  java.util.ArrayList<String> labels=new java.util.ArrayList<>(java.util.Arrays.asList(names));
  for(int i=0;i<own.length();i++){org.json.JSONObject p=own.optJSONObject(i);labels.add(p==null?"Preset":p.optString("name","Preset"));}
  labels.add("+ Cipta preset sendiri");labels.add("Urus preset sendiri");
  new AlertDialog.Builder(this).setTitle("Preset Format 2.0").setItems(labels.toArray(new String[0]),(d,i)->{
   if(i==labels.size()-2){editPersonalFormatPreset(-1);return;}
   if(i==labels.size()-1){managePersonalFormatPresets();return;}
   if(i<names.length){previewFormatPreset(names[i],i);return;}
   org.json.JSONObject p=own.optJSONObject(i-names.length);if(p!=null)previewFormatPreset(p.optString("name"),p.optInt("style",0));
  }).show();
 }
 void previewFormatPreset(String name,int style){
  final int kind=Math.max(0,Math.min(7,style));
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(20),dp(12),dp(20),dp(12));
  String[] examples={"كِتَابُ الطَّهَارَةِ","إِنَّ اللَّهَ مَعَ الصَّابِرِينَ","الْعِلْمُ نُورٌ","فَصْلٌ — Fasal Pertama","Perkara ini perlu difahami","Contoh tulisan tebal","Contoh tulisan condong","Contoh garis bawah"};
  int start=Math.min(editor.getSelectionStart(),editor.getSelectionEnd()),end=Math.max(editor.getSelectionStart(),editor.getSelectionEnd());
  String chosen=start>=0&&end>start?editor.getText().subSequence(start,end).toString():examples[kind];
  TextView sample=text(chosen,kind<=2?20:16);
  sample.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
  sample.setTextColor(kind==1?0xff927337:0xff176b47);sample.setGravity(kind<=2?Gravity.CENTER:Gravity.START);
  sample.setTypeface(null,kind==6?android.graphics.Typeface.ITALIC:kind==7?android.graphics.Typeface.NORMAL:android.graphics.Typeface.BOLD);
  if(kind==7)sample.setPaintFlags(sample.getPaintFlags()|android.graphics.Paint.UNDERLINE_TEXT_FLAG);
  sample.setPadding(dp(12),dp(12),dp(12),dp(12));
  sample.setBackground(rounded(kind==1||kind==4?0xfffff9e9:0xffeff6f0,kind==1||kind==4?0xffd8c68a:0xffb8cdbd,10));panel.addView(sample);
  if(kind==3){TextView line=text("────── ✿ ──────",14);line.setGravity(Gravity.CENTER);line.setTextColor(0xff927337);panel.addView(line);}
  TextView info=text("Pratonton gaya • "+(start>=0&&end>start?"Teks terpilih":"Contoh tulisan"),12);info.setPadding(0,dp(8),0,0);panel.addView(info);
  new AlertDialog.Builder(this).setTitle(name).setView(panel).setPositiveButton("Gunakan",(d,w)->applyFormatPreset(kind)).setNegativeButton("Batal",null).show();
 }
 void applyFormatPreset(int kind){
  if(editor==null)return;
  if(kind==1||kind==2||kind==4){
   NoteBoxes.Kind type=kind==1?NoteBoxes.Kind.DALIL:kind==2?NoteBoxes.Kind.HIKMAH:NoteBoxes.Kind.CATATAN;
   int first=editor.getSelectionStart(),last=editor.getSelectionEnd();
   int from=first<0||last<0?editor.length():Math.min(first,last);
   int to=first<0||last<0?from:Math.max(first,last);
   insertBox(editor,NoteBoxes.parse(editor.getText().toString()),from,to,type,false);
  }else if(kind==3)wrapEditorSelection("**","**\n---FLOWER---\n");
  else if(kind==6)wrapEditorSelection("*","*");
  else if(kind==7)wrapEditorSelection("<u>","</u>");
  else wrapEditorSelection("**","**");
 }
 void editPersonalFormatPreset(int index){
  org.json.JSONArray items=personalFormatPresets();org.json.JSONObject old=index<0?null:items.optJSONObject(index);
  LinearLayout fields=new LinearLayout(this);fields.setOrientation(LinearLayout.VERTICAL);fields.setPadding(dp(20),dp(10),dp(20),dp(10));
  EditText name=new EditText(this);name.setSingleLine(true);name.setHint("Nama preset");if(old!=null)name.setText(old.optString("name"));fields.addView(name);
  Spinner styles=new Spinner(this);styles.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Tajuk kitab","Dalil al-Quran","Kalam ulama","Fasal dan subtopik","Catatan penting","Tebal","Condong","Garis bawah"}));if(old!=null)styles.setSelection(Math.max(0,Math.min(7,old.optInt("style"))));fields.addView(styles);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle(index<0?"Cipta preset":"Edit preset").setView(fields).setPositiveButton("Simpan",null).setNegativeButton("Batal",null).create();
  dialog.setOnShowListener(d->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
   String label=name.getText().toString().trim();if(label.isEmpty()){name.setError("Masukkan nama");return;}
   try{org.json.JSONObject p=new org.json.JSONObject();p.put("name",label);p.put("style",styles.getSelectedItemPosition());if(index<0)items.put(p);else items.put(index,p);prefs.edit().putString("personal_format_presets",items.toString()).apply();dialog.dismiss();showEditorFormatPresets();}catch(Exception e){Toast.makeText(this,"Preset tidak dapat disimpan",Toast.LENGTH_SHORT).show();}
  }));dialog.show();
 }
 void managePersonalFormatPresets(){
  org.json.JSONArray items=personalFormatPresets();if(items.length()==0){Toast.makeText(this,"Belum ada preset sendiri",Toast.LENGTH_SHORT).show();return;}
  String[] names=new String[items.length()];for(int i=0;i<names.length;i++){org.json.JSONObject p=items.optJSONObject(i);names[i]=p==null?"Preset":p.optString("name");}
  new AlertDialog.Builder(this).setTitle("Urus preset").setItems(names,(d,i)->new AlertDialog.Builder(this).setTitle(names[i]).setItems(new String[]{"Edit nama dan gaya","Padam"},(x,j)->{
   if(j==0)editPersonalFormatPreset(i);else new AlertDialog.Builder(this).setMessage("Padam preset ini?").setNegativeButton("Batal",null).setPositiveButton("Padam",(y,z)->{items.remove(i);prefs.edit().putString("personal_format_presets",items.toString()).apply();}).show();
  }).show()).show();
 }
 void showEditorFindReplace(){
  if(editor==null)return;
  final EditText active=editor;
  LinearLayout fields=new LinearLayout(this);fields.setOrientation(LinearLayout.VERTICAL);fields.setPadding(dp(20),dp(8),dp(20),dp(8));
  EditText query=new EditText(this);query.setSingleLine(true);query.setHint("Cari perkataan");fields.addView(query);
  EditText replacement=new EditText(this);replacement.setSingleLine(true);replacement.setHint("Ganti dengan");fields.addView(replacement);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Cari dan ganti").setView(fields)
   .setPositiveButton("Ganti semua",null).setNeutralButton("Cari seterusnya",null).setNegativeButton("Tutup",null).create();
  dialog.setOnShowListener(v->{
   dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(w->{
    if(editor!=active)return;String q=query.getText().toString();if(q.isEmpty()){query.setError("Masukkan carian");return;}
    String content=active.getText().toString();int at=content.indexOf(q,Math.max(0,active.getSelectionEnd()));if(at<0)at=content.indexOf(q);
    if(at<0){query.setError("Tidak dijumpai");return;}active.setSelection(at,at+q.length());dialog.dismiss();active.requestFocus();revealEditorCursor(active);
   });
   dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(w->{
    if(editor!=active)return;String q=query.getText().toString();if(q.isEmpty()){query.setError("Masukkan carian");return;}
    String content=active.getText().toString();if(!content.contains(q)){query.setError("Tidak dijumpai");return;}
    String result=content.replace(q,replacement.getText().toString());
    active.getText().replace(0,active.length(),result);dialog.dismiss();
   });
  });dialog.show();
 }
 TextView centeredDiamondMarker(int size){
  TextView marker=text("❖",size);
  marker.setGravity(Gravity.CENTER);
  marker.setIncludeFontPadding(false);
  marker.setTextColor(0xff176b47);
  return marker;
 }
 void insertNumberedList(){
  if(editor==null)return;
  int cursor=Math.max(0,Math.min(editor.getSelectionStart(),editor.getSelectionEnd()));
  int selectionEnd=Math.max(cursor,Math.max(editor.getSelectionStart(),editor.getSelectionEnd()));
  String content=editor.getText().toString();
  int lineStart=content.lastIndexOf('\n',cursor-1)+1;
  int lineEnd=content.indexOf('\n',lineStart);if(lineEnd<0)lineEnd=content.length();
  if(content.substring(lineStart,lineEnd).matches("\\s*\\d+\\)\\s*.*"))return;
  int number=1;
  if(lineStart>0){
   int previousStart=content.lastIndexOf('\n',lineStart-2)+1;
   java.util.regex.Matcher matcher=java.util.regex.Pattern.compile("^\\s*(\\d+)\\)\\s+.*$").matcher(content.substring(previousStart,lineStart-1));
   if(matcher.matches()){try{number=Integer.parseInt(matcher.group(1))+1;}catch(NumberFormatException ignored){}}
  }
  String prefix=number+") ";
  editor.getText().insert(lineStart,prefix);
  editor.setSelection(cursor+prefix.length(),selectionEnd+prefix.length());
 }
 String normalizeStructuralMarkers(String source){
  if(!source.contains("---"))return source;
  String[] lines=source.split("\\n",-1);
  for(int i=0;i<lines.length;i++){
   if(lines[i].contains(NoteBoxes.PREFIX))lines[i]=NoteBoxes.normalizeMarker(lines[i]);
   else if(lines[i].contains("---")){
    String plain=lines[i].replaceAll("</?[biu]>|\\*","").trim();
    if(plain.matches("(?i)---(?:FLOWER|GEOMETRIC|CLASSIC|TAMAT|SYARAHKALIMAH|HURAIAN|HURAIANTAMAT|TAMATSYARAHKALIMAH)---"))lines[i]=plain.toUpperCase(java.util.Locale.ROOT);
   }
  }
  return String.join("\n",lines);
 }
 String repairBoxStructure(String source){
  return NoteBoxes.repair(source);
 }
 static final java.util.regex.Pattern MERMAID_FENCE=java.util.regex.Pattern.compile("(?ms)^\\x60\\x60\\x60mermaid[ \\t]*\\r?\\n(.*?)^\\x60\\x60\\x60[ \\t]*(?:\\r?\\n|$)");
 void renderBoxReading(LinearLayout body,String source,int fontSize,String key){
  if(key!=null)vocabularySelectionScopes.put(body,key);
  NoteBoxes.Document document=NoteBoxes.parse(repairBoxStructure(normalizeStructuralMarkers(source)));
  String text=document.text;
  if(!MERMAID_FENCE.matcher(text).find()&&!text.contains("DINPHOTO:")){
   java.util.regex.Matcher tables=SIMPLE_TABLE.matcher(text);
   int start=0;
   while(tables.find()){
    addContinuousBoxReading(body,text.substring(start,tables.start()).replaceFirst("\\r?\\n$",""),fontSize,key,start>0,true);
    addSimpleTable(body,tables.group(),fontSize,key);
    start=tables.end();
    if(start<text.length()&&text.charAt(start)=='\r')start++;
    if(start<text.length()&&text.charAt(start)=='\n')start++;
    // Consume one additional structural blank line after a table.
    if(start<text.length()&&text.charAt(start)=='\r'&&start+1<text.length()&&text.charAt(start+1)=='\n')start+=2;
    else if(start<text.length()&&text.charAt(start)=='\n')start++;
   }
   addContinuousBoxReading(body,text.substring(start),fontSize,key,start>0,false);
   return;
  }
  int previous=0,line=0;
  for(NoteBoxes.Box box:document.roots){
   addBoxDocumentText(body,text.substring(previous,box.start),fontSize,key,line);
   renderNoteBox(body,text,box,fontSize,null);
   line+=newlines(text,previous,box.end);
   previous=box.end;
  }
  addBoxDocumentText(body,text.substring(previous),fontSize,key,line);
 }
 void addContinuousBoxReading(LinearLayout body,String text,int fontSize,String key){
  addContinuousBoxReading(body,text,fontSize,key,false,false);
 }
 void addContinuousBoxReading(LinearLayout body,String text,int fontSize,String key,boolean afterTable,boolean beforeTable){
   if(text.trim().isEmpty())return;
   if(addVocabularySections(body,text,fontSize,key,afterTable,beforeTable))return;
   TextView continuous=text("",fontSize);
   android.text.SpannableStringBuilder rendered=readerLabelText(text);
   // Section closing markers are removed by readerLabelText, leaving a final empty layout line.
   // Trim that display-only line for MyNote, after spans have been constructed.
   if(key!=null&&key.startsWith("mynote_local_")){while(rendered.length()>0&&(rendered.charAt(rendered.length()-1)=='\n'||rendered.charAt(rendered.length()-1)=='\r'))rendered.delete(rendered.length()-1,rendered.length());}
   continuous.setText(mixedReaderDirection(rendered));
   continuous.setTextColor(0xff303c43);
   continuous.setGravity(Gravity.TOP);
   continuous.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
   continuous.setTextIsSelectable(true);
   continuous.setPadding(dp(4),dp(afterTable?0:3),dp(4),dp(beforeTable?0:6));
   applySharedTextMetrics(continuous);
   collectionSelection(continuous,key);
   body.addView(continuous,new LinearLayout.LayoutParams(-1,-2));
 }
 static final String VOCABULARY_START="---HURAIAN---",VOCABULARY_END="---HURAIANTAMAT---";
 static final java.util.regex.Pattern VOCABULARY_HEADING=java.util.regex.Pattern.compile("(?im)^[ \\t]*(?:---(?:SYARAHKALIMAH|HURAIAN)---|(?:##(?!#)|\\u2063#?)[ \\t]*(?:<b>)?[ \\t]*(?:Syarah[ \\t]+Kalima[ht](?:[ \\t]+(?:Hadis|Ayat))?|شرح الكلمات|شرح المفردات)(?:</b>)?)[ \\t]*\\r?$");
 static final java.util.regex.Pattern VOCABULARY_BOUNDARY=java.util.regex.Pattern.compile("(?im)^[ \\t]*(?:##(?!#)|\\u2063|---[A-Z]+---)");
 java.util.ArrayList<String[]> parseVocabularyItems(String section){return parseVocabularyItems(section,true);}
 java.util.ArrayList<String[]> parseVocabularyItems(String section,boolean universal){
  java.util.regex.Matcher item=java.util.regex.Pattern.compile("(?m)^[ \\t\\u200e\\u200f]*(\\p{Nd}+)[.)][ \\t]+([^\\r\\n]+)(?:\\r?\\n|$)").matcher(section);
  java.util.ArrayList<String[]> pairs=new java.util.ArrayList<>();
  int previous=-1;String word=null,number=null;
  while(item.find()){
   if(previous<0&&!section.substring(0,item.start()).trim().isEmpty())return null;
   if(previous>=0){
    String meaning=section.substring(previous,item.start()).trim();
    if(meaning.isEmpty()&&!universal)return null;
    pairs.add(meaning.isEmpty()?new String[]{number,"",word}:new String[]{number,word,meaning});
   }
   word=item.group(2).trim();number=item.group(1);previous=item.end();
   String plain=formattedReadingText(word).toString();
   if(!universal&&(!plain.matches("(?s).*\\p{InArabic}.*")||plain.matches("(?s).*[A-Za-z].*")))return null;
   if(plain.trim().isEmpty()||plain.contains("DINPHOTO:"))return null;
  }
  if(previous<0)return null;
  String meaning=section.substring(previous).trim();
  if(meaning.isEmpty()&&!universal)return null;
  pairs.add(meaning.isEmpty()?new String[]{number,"",word}:new String[]{number,word,meaning});
  for(String[] pair:pairs)if((!universal&&!pair[2].matches("(?s).*[A-Za-z].*"))||pair[2].contains("DINPHOTO:")||pair[2].contains("\u2063"))return null;
  return pairs;
 }
 boolean addVocabularySections(LinearLayout body,String raw,int size,String key,boolean afterTable,boolean beforeTable){
  java.util.regex.Matcher heading=VOCABULARY_HEADING.matcher(raw);
  if(!heading.find())return false;
  int start=heading.start(),end=raw.length(),after=end;
  java.util.regex.Matcher next=VOCABULARY_BOUNDARY.matcher(raw);
  if(next.find(heading.end()))end=next.start();
  after=end;
  java.util.regex.Matcher close=java.util.regex.Pattern.compile("(?im)^[ \\t]*---(?:HURAIANTAMAT|TAMATSYARAHKALIMAH|TAMAT)---[ \\t]*(?:\\r?\\n|$)").matcher(raw);
  if(close.find(end)&&close.start()==end)after=close.end();
  String section=raw.substring(heading.end(),end).trim();
  java.util.ArrayList<String[]> pairs=parseVocabularyItems(section,heading.group().trim().equalsIgnoreCase(VOCABULARY_START)||heading.group().trim().equalsIgnoreCase("---SYARAHKALIMAH---"));
  if(pairs==null)return false;
  vocabularySelectionScopes.put(body,key);
  String prefix=raw.substring(0,start);
  int beforeLines=trailingVocabularyBlankLines(prefix);
  addContinuousBoxReading(body,prefix.replaceFirst("\\s+$",""),size,key,afterTable,true);
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(4),0,dp(4),0);
  LinearLayout.LayoutParams panelParams=new LinearLayout.LayoutParams(-1,-2);
  panelParams.topMargin=vocabularyBlankHeight(beforeLines,size);
  body.addView(panel,panelParams);
  String caption=heading.group().trim().equalsIgnoreCase(VOCABULARY_START)?"##huraian":heading.group().trim().equalsIgnoreCase("---SYARAHKALIMAH---")?"##syarah kalimah":raw.substring(start,heading.end()).replace("<b>","").replace("</b>","").toLowerCase(java.util.Locale.ROOT);
  java.util.regex.Matcher initials=java.util.regex.Pattern.compile("[a-z]+").matcher(caption);
  StringBuffer titleCase=new StringBuffer();while(initials.find()){String w=initials.group();initials.appendReplacement(titleCase,w.substring(0,1).toUpperCase(java.util.Locale.ROOT)+w.substring(1));}initials.appendTail(titleCase);
  final String defaultTitle=titleCase.toString().replaceFirst("^(?:##|\u2063#?)[ \\t]*","").trim();
  final String sectionIdentity=java.util.UUID.nameUUIDFromBytes((caption+"\n"+section).getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString();
  final String titlePreference="vocabulary_title_section_"+key+"_"+sectionIdentity;
  final String[] displayTitle={prefs.getString(titlePreference,defaultTitle)};
  addContinuousBoxReading(panel,"##"+displayTitle[0],size,key,true,true);

  LinearLayout rows=new LinearLayout(this);rows.setOrientation(1);panel.addView(rows,new LinearLayout.LayoutParams(-1,-2));
  boolean hasArabicExplanation=false;for(String[] pair:pairs)if(pair[2].matches("(?s).*\\p{InArabic}.*"))hasArabicExplanation=true;final boolean defaultCards=hasArabicExplanation;
  // Each vocabulary section remembers its own display choice. Existing global choice is the fallback.
  String preference="vocabulary_card_layout_section_"+key+"_"+sectionIdentity;
  Runnable draw=()->{boolean cards=prefs.getBoolean(preference,prefs.getBoolean("vocabulary_card_layout",defaultCards));rows.removeAllViews();
   for(String[] pair:pairs){
    LinearLayout row=new LinearLayout(this);row.setOrientation(cards?1:0);row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(9),dp(4),dp(9),dp(4));GoldGlowDrawable vocabularyFrame=new GoldGlowDrawable(9);vocabularyFrame.ultraThinHomeBorder=true;vocabularyFrame.setColor(Color.TRANSPARENT);vocabularyFrame.setCornerRadius(dp(9));vocabularyFrame.setStroke(Math.max(1,Math.round(getResources().getDisplayMetrics().density*0.6f)),0xffb9d0c1);row.setBackground(vocabularyFrame);LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.bottomMargin=dp(4);rows.addView(row,rp);
    boolean single=pair[1].isEmpty();
    row.setTag("dinnote_vocabulary_row");collectionBlocks.put(row,pair[0]+". "+(single?pair[2]:pair[1]+"\n"+pair[2]));collectionBlockSources.put(row,key);
    boolean titleRtl=android.text.TextDirectionHeuristics.FIRSTSTRONG_LTR.isRtl(pair[1],0,pair[1].length());TextView arabic=text("",size+2);arabic.setText(mixedReaderDirection(readerLabelText(single?pair[0]+".":cards||titleRtl?pair[1]:pair[0]+". "+pair[1])));arabic.setTextColor(0xff216e4e);arabic.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);arabic.setTextDirection(View.TEXT_DIRECTION_RTL);arabic.setTextIsSelectable(true);applySharedTextMetrics(arabic);arabic.setPadding(dp(2),0,dp(2),0);arabic.setIncludeFontPadding(false);arabic.setTextDirection(titleRtl?View.TEXT_DIRECTION_RTL:View.TEXT_DIRECTION_LTR);arabic.setGravity((single?Gravity.CENTER_HORIZONTAL:titleRtl?Gravity.RIGHT:Gravity.LEFT)|Gravity.CENTER_VERTICAL);collectionSelection(arabic,key);
    TextView explanation=text("",size);android.text.SpannableStringBuilder explanationText=mixedReaderDirection(readerLabelText(pair[2]));
    int offset=0;while(offset<explanationText.length()){int stop=explanationText.toString().indexOf('\n',offset);if(stop<0)stop=explanationText.length();int spanEnd=Math.min(stop+1,explanationText.length());if(stop>offset){boolean rtl=android.text.TextDirectionHeuristics.FIRSTSTRONG_LTR.isRtl(explanationText,offset,stop-offset);explanationText.setSpan(new android.text.style.AlignmentSpan.Standard(android.text.Layout.Alignment.ALIGN_NORMAL),offset,spanEnd,33);}offset=spanEnd;}explanation.setText(explanationText);explanation.setTextColor(0xff303c43);explanation.setGravity(Gravity.TOP);explanation.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);explanation.setTextIsSelectable(true);applySharedTextMetrics(explanation);explanation.setPadding(dp(2),dp(2),dp(2),dp(2));collectionSelection(explanation,key);
    View rule=new View(this);rule.setBackgroundColor(0xffd5e1d8);
    if(cards&&single){LinearLayout header=new LinearLayout(this);header.setOrientation(0);header.setGravity(Gravity.CENTER_VERTICAL);header.addView(arabic,new LinearLayout.LayoutParams(-2,-2));header.addView(explanation,new LinearLayout.LayoutParams(0,-2,1));row.addView(header,new LinearLayout.LayoutParams(-1,-2));}
    else if(cards){LinearLayout header=new LinearLayout(this);header.setOrientation(0);header.setGravity(Gravity.CENTER_VERTICAL);TextView serial=text(pair[0]+".",size);serial.setTextColor(0xff216e4e);serial.setTypeface(null,android.graphics.Typeface.BOLD);serial.setPadding(dp(3),0,dp(6),0);collectionSelectable.put(serial,key==null?"":key);header.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);serial.setTextDirection(View.TEXT_DIRECTION_LTR);if(titleRtl){header.addView(arabic,new LinearLayout.LayoutParams(0,-2,1));header.addView(serial,new LinearLayout.LayoutParams(-2,-2));}else{header.addView(serial,new LinearLayout.LayoutParams(-2,-2));header.addView(arabic,new LinearLayout.LayoutParams(0,-2,1));}row.addView(header,new LinearLayout.LayoutParams(-1,-2));LinearLayout.LayoutParams line=new LinearLayout.LayoutParams(-1,dp(1));line.topMargin=dp(2);line.bottomMargin=dp(3);row.addView(rule,line);row.addView(explanation,new LinearLayout.LayoutParams(-1,-2));}
    else{row.addView(explanation,new LinearLayout.LayoutParams(0,-2,single?9:7));LinearLayout.LayoutParams line=new LinearLayout.LayoutParams(dp(1),-1);line.leftMargin=dp(8);line.rightMargin=dp(8);row.addView(rule,line);if(titleRtl&&!single){LinearLayout term=new LinearLayout(this);term.setOrientation(0);term.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);term.setGravity(Gravity.CENTER_VERTICAL);TextView serial=text(pair[0]+".",size+2);serial.setTextColor(0xff216e4e);serial.setTextDirection(View.TEXT_DIRECTION_LTR);serial.setIncludeFontPadding(false);serial.setPadding(dp(2),0,0,0);applySharedTextMetrics(serial);term.addView(arabic,new LinearLayout.LayoutParams(0,-2,1));term.addView(serial,new LinearLayout.LayoutParams(-2,-2));row.addView(term,new LinearLayout.LayoutParams(0,-2,3));}else row.addView(arabic,new LinearLayout.LayoutParams(0,-2,single?1:3));}
   }
  };draw.run();
  if(panel.getChildCount()>0){
   View titleView=panel.getChildAt(0);
   Runnable chooseLayout=()->{boolean currentCards=prefs.getBoolean(preference,prefs.getBoolean("vocabulary_card_layout",defaultCards));new AlertDialog.Builder(this).setTitle(displayTitle[0]).setSingleChoiceItems(new String[]{"Dua Kolum","Kad"},currentCards?1:0,(d,choice)->{d.dismiss();vocabularyClearSelection();prefs.edit().putBoolean(preference,choice==1).apply();draw.run();}).setNegativeButton("Batal",null).show();};
   Runnable rename=()->{EditText field=new EditText(this);field.setSingleLine(true);field.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);field.setText(displayTitle[0]);field.selectAll();
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Tukar nama tajuk").setView(field).setNegativeButton("Batal",null).setPositiveButton("Simpan",null).create();
    dialog.setOnShowListener(d->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{String name=field.getText().toString().trim();if(name.isEmpty()||name.contains("---")||name.startsWith("#")){field.setError("Masukkan tajuk biasa.");return;}displayTitle[0]=name;prefs.edit().putString(titlePreference,name).apply();if(titleView instanceof TextView)((TextView)titleView).setText(mixedReaderDirection(readerLabelText("##"+name)));titleView.setContentDescription(name+" · Klik sekali untuk paparan, dua kali untuk tukar nama");dialog.dismiss();}));dialog.show();
   };
   vocabularyHeadingActions.put(titleView,chooseLayout);vocabularyHeadingRenames.put(titleView,rename);titleView.setOnClickListener(v->chooseLayout.run());titleView.setContentDescription(displayTitle[0]+" · Klik sekali untuk paparan, dua kali untuk tukar nama");
  }
  if(after<raw.length()){
   String suffix=raw.substring(after);
   java.util.regex.Matcher blank=java.util.regex.Pattern.compile("^(?:[ \\t]*\\r?\\n)*").matcher(suffix);blank.find();
   int blankEnd=blank.end();
   int afterLines=trailingVocabularyBlankLines(raw.substring(heading.end(),end))+newlines(suffix,0,blankEnd);
   if(afterLines>0){View gap=new View(this);body.addView(gap,new LinearLayout.LayoutParams(-1,vocabularyBlankHeight(afterLines,size)));}
   addContinuousBoxReading(body,suffix.substring(blankEnd),size,key,true,beforeTable);
  }
  return true;
 }
 boolean addCompactNumberSections(LinearLayout body,String raw,int size,String key,boolean afterTable,boolean beforeTable){
  // Keep structured quote and other special boxes intact.
  if(!NoteBoxes.parse(raw).boxes.isEmpty()||raw.contains("DINPHOTO:")||MERMAID_FENCE.matcher(raw).find())return false;
  java.util.regex.Matcher items=java.util.regex.Pattern.compile("(?m)^[ \\t]*(\\d+)\\)[ \\t]+([^\\r\\n]+)").matcher(raw);
  if(!items.find())return false;
  vocabularySelectionScopes.put(body,key);
  int previous=0;
  do{
   String between=raw.substring(previous,items.start());
   if(!between.trim().isEmpty())addContinuousBoxReading(body,between.replaceFirst("[ \\t\\r\\n]+$",""),size,key,previous>0||afterTable,true);
   String number=items.group(1),value=items.group(2);
   boolean rtl=android.text.TextDirectionHeuristics.FIRSTSTRONG_LTR.isRtl(value,0,value.length());
   LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setBackground(compactNumberDivider());
   LinearLayout row=new LinearLayout(this);row.setOrientation(0);row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(8),dp(2),dp(8),dp(2));
   card.addView(row,new LinearLayout.LayoutParams(-1,-2));
   TextView title=text("",size);title.setText(readerLabelText(value));applySharedTextMetrics(title);compactNumberText(title);title.setTextColor(0xff303c43);title.setGravity((rtl?Gravity.RIGHT:Gravity.LEFT)|Gravity.CENTER_VERTICAL);title.setTextIsSelectable(true);collectionSelection(title,key);numberedCopyPrefixes.put(title,number+") ");
   StringBuilder digits=new StringBuilder();for(char c:number.toCharArray())digits.append(rtl&&c>='0'&&c<='9'?(char)('٠'+c-'0'):c);
   TextView badge=text(digits.toString(),12);badge.setGravity(Gravity.CENTER);badge.setTextColor(0xff176b47);badge.setIncludeFontPadding(false);badge.setPadding(0,0,0,0);
   android.graphics.drawable.GradientDrawable ring=new GoldGlowDrawable(0);ring.setShape(android.graphics.drawable.GradientDrawable.OVAL);ring.setColor(0xfffcf8ed);ring.setStroke(dp(1),0xffc3a35a);badge.setBackground(ring);
   LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(18),dp(18));bp.gravity=Gravity.CENTER_VERTICAL;bp.setMargins(rtl?dp(6):0,0,rtl?0:dp(6),0);
   if(!rtl)row.addView(badge,bp);row.addView(title,new LinearLayout.LayoutParams(0,-2,1));if(rtl)row.addView(badge,bp);
   collectionBlocks.put(card,items.group());collectionBlockSources.put(card,key);body.addView(card,compactNumberParams());
   String original=key==null?"":myNoteLocalText(key);if(original==null)original=prefs.getString(key,"");
   int index=-1;String[] sourceLines=original.split("\\n",-1);
   for(int j=0;j<sourceLines.length;j++)if(sourceLines[j].trim().equals(items.group().trim())){if(index>=0){index=-1;break;}index=j;}
   if(index>=0){String stored=prefs.getString("syarahan_"+key+"_"+index,"");if(!stored.isEmpty()){TextView explanation=text("",size);explanation.setText(mixedReaderDirection(readerLabelText(stored)));applySharedTextMetrics(explanation);explanation.setTextColor(0xff303c43);explanation.setTextIsSelectable(true);collectionSelection(explanation,key);explanation.setPadding(dp(8),dp(2),dp(8),dp(4));card.addView(explanation,new LinearLayout.LayoutParams(-1,-2));}}
   previous=items.end();
  }while(items.find());
  if(previous<raw.length()){String rest=raw.substring(previous);if(!rest.trim().isEmpty())addContinuousBoxReading(body,rest.replaceFirst("^\\r?\\n",""),size,key,true,beforeTable);}
  return true;
 }
 int trailingVocabularyBlankLines(String value){
  int lines=0;for(int i=value.length()-1;i>=0&&Character.isWhitespace(value.charAt(i));i--)if(value.charAt(i)=='\n')lines++;
  return Math.max(0,lines-1);
 }
 int vocabularyBlankHeight(int lines,int size){
  return Math.round(lines*(android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,size,getResources().getDisplayMetrics())*readerLineMultiplier()+readerLineExtra()));
 }
 int newlines(String text,int from,int to){
  int count=0;
  for(int i=from;i<to;i++)if(text.charAt(i)=='\n')count++;
  return count;
 }

 static final java.util.regex.Pattern SIMPLE_TABLE=java.util.regex.Pattern.compile("(?m)^\\|(?:[^|\\r\\n]*\\|){2,3}[ \\t]*\\r?\\n\\|(?:[ \\t]*:?-{3,}:?[ \\t]*\\|){2,3}[ \\t]*(?:\\r?\\n\\|(?:[^|\\r\\n]*\\|){2,3}[ \\t]*)*");
 String[] simpleTableCells(String line){String v=line.trim();return v.substring(1,v.length()-1).split("\\|",-1);}
 String simpleTableRatioKey(String key,String raw){return "simple_table_ratio_v2_"+key+"_"+java.util.UUID.nameUUIDFromBytes(raw.getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString();}
 static final int[] TABLE_BG={0x00000000,0xffe5f2e6,0xfffff4d8,0xffe7eff8,0xfff1e8f5,0xffeeeeee,0xffffffff};
 int tableBgIndex(String key,String raw,int col){return Math.max(0,Math.min(TABLE_BG.length-1,prefs.getInt(simpleTableRatioKey(key,raw)+"_bg"+col,0)));}
 int summaryCardBg(String key,String raw,int col){int index=tableBgIndex(key,raw,col);return index==0?0xfffdfefa:TABLE_BG[index];}
 boolean isSummaryTable(String[] lines){
  if(lines.length!=5&&lines.length!=7)return false;
  for(String line:lines)if(simpleTableCells(line).length!=2)return false;
  String[] h=simpleTableCells(lines[0]), marker=simpleTableCells(lines[1]);
  return (marker[0].trim().equals(":---:")&&marker[1].trim().equals(":---:"))
      ||(h[0].trim().startsWith("Bilangan")&&h[1].trim().startsWith("Bilangan"));
 }
 int[] tableWidths(String key,String raw,int count){
  String k=simpleTableRatioKey(key,raw);
  if(count==3){int a=Math.max(15,Math.min(70,prefs.getInt(k+"_w0",20)));int b=Math.max(15,Math.min(85-a,prefs.getInt(k+"_w1",60)));return new int[]{a,b,100-a-b};}
  int a=prefs.getInt(k,25);return new int[]{a,100-a};
 }
 void registerReadingTableText(View view,String key){
  if(view instanceof TextView&&!(view instanceof EditText)){collectionSelectable.put((TextView)view,key==null?"":key);return;}
  if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++)registerReadingTableText(group.getChildAt(i),key);}
 }
 void addSimpleTable(LinearLayout body,String raw,int size,String key){
  if(key!=null)vocabularySelectionScopes.put(body,key);
  LinearLayout table=new LinearLayout(this);table.setOrientation(1);table.setTag("dinnote_simple_table");collectionBlocks.put(table,raw);collectionBlockSources.put(table,key);
  String[] lines=raw.split("\\r?\\n");
  int ratio=prefs.getInt(simpleTableRatioKey(key,raw),25);
  String[] headings=simpleTableCells(lines[0]);
  if(headings.length==3&&headings[0].trim().equals("DSP-KHULASAH")&&headings[1].trim().equals("Huraian")&&headings[2].trim().equals("Rujukan")){
   table.setBackground(rounded(0xfffdfefa,0xffd8ded9,12));applyOuterFlare(table,12);table.setPadding(dp(12),dp(6),dp(12),dp(6));
   View.OnClickListener open=new View.OnClickListener(){long last=0;public void onClick(View v){long now=android.os.SystemClock.uptimeMillis();if(last!=0&&now-last<350){last=0;editSimpleTable(key,raw);}else last=now;}};
   int index=0;
   for(int i=2;i<lines.length;i++){
    String[] cells=simpleTableCells(lines[i]);if(cells.length!=3)continue;
    if(index>0){View rule=new View(this);rule.setBackgroundColor(0xffd8ded9);table.addView(rule,new LinearLayout.LayoutParams(-1,dp(1)));}
    LinearLayout row=new LinearLayout(this);row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);row.setGravity(Gravity.TOP);row.setPadding(0,dp(7),0,dp(7));table.addView(row,new LinearLayout.LayoutParams(-1,-2));
    TextView number=text(String.format(java.util.Locale.US,"%02d",++index),size+6);number.setSingleLine(true);number.setPadding(0,0,0,0);number.setTextColor(index%2==1?0xff47745d:0xff92743b);number.setTypeface(null,android.graphics.Typeface.BOLD);number.setGravity(Gravity.CENTER);row.addView(number,new LinearLayout.LayoutParams(dp(48),-2));
    LinearLayout content=new LinearLayout(this);content.setOrientation(1);content.setPadding(dp(8),0,0,0);row.addView(content,new LinearLayout.LayoutParams(0,-2,1));
    TextView arabic=text(cells[0].trim(),size+2);arabic.setTextDirection(View.TEXT_DIRECTION_RTL);arabic.setGravity(Gravity.RIGHT);arabic.setPadding(0,0,0,0);content.addView(arabic,new LinearLayout.LayoutParams(-1,-2));
    TextView meaning=text(cells[1].trim(),size);meaning.setTextColor(0xff202124);meaning.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);meaning.setGravity(Gravity.LEFT);meaning.setPadding(0,dp(2),0,dp(2));content.addView(meaning,new LinearLayout.LayoutParams(-1,-2));
    TextView ref=text(cells[2].trim(),Math.max(11,size-3));ref.setTextColor(0xff748078);ref.setGravity(Gravity.RIGHT);ref.setPadding(0,0,0,0);content.addView(ref,new LinearLayout.LayoutParams(-1,-2));
    row.setOnClickListener(open);number.setOnClickListener(open);arabic.setOnClickListener(open);meaning.setOnClickListener(open);ref.setOnClickListener(open);
   }
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(8),0,dp(4));body.addView(table,lp);registerReadingTableText(table,key);return;
  }
  boolean summary=isSummaryTable(lines);
  boolean numbered=headings.length==2&&headings[0].trim().equalsIgnoreCase("No.")&&headings[1].trim().equalsIgnoreCase("Huraian");
  if(summary||numbered){
   View.OnClickListener open=new View.OnClickListener(){long last=0;public void onClick(View v){long now=android.os.SystemClock.uptimeMillis();if(last!=0&&now-last<350){last=0;editSimpleTable(key,raw);}else last=now;}};
   if(summary){
    for(int r=0;r<2;r++){
     int labelRow=r==0?0:(lines.length==7?4:3); String[] labels=simpleTableCells(lines[labelRow]),values=simpleTableCells(lines[labelRow==0?2:labelRow+1]); String[] details=lines.length==7?simpleTableCells(lines[r==0?3:6]):new String[]{"",""};
     if(labels.length!=2||values.length!=2)break;
     LinearLayout row=new LinearLayout(this);table.addView(row,new LinearLayout.LayoutParams(-1,-2));
     for(int j=0;j<2;j++){
      LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(12),dp(10),dp(12),dp(12));card.setBackground(rounded(summaryCardBg(key,raw,j),0xffd8ded9,12));applyOuterFlare(card,12);
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);lp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(card,lp);
      TextView label=text(labels[j].trim(),Math.max(11,size-3));label.setTextColor(0xff666b68);label.setGravity(Gravity.CENTER);card.addView(label);
      TextView value=text(values[j].trim(),size+10);value.setTextColor(0xff176b47);value.setGravity(Gravity.CENTER);value.setTypeface(null,android.graphics.Typeface.BOLD);value.setPadding(0,dp(5),0,dp(4));card.addView(value);
      card.setOnClickListener(open);label.setOnClickListener(open);value.setOnClickListener(open);if(j<details.length&&!details[j].trim().isEmpty()){TextView detail=text(details[j].trim(),size);detail.setGravity(Gravity.CENTER);card.addView(detail);detail.setOnClickListener(open);}
     }
    }
   }else{
    table.setBackground(rounded(0xfffdfefa,0xffd8ded9,12));applyOuterFlare(table,12);table.setPadding(dp(10),dp(4),dp(10),dp(4));
    for(int i=2;i<lines.length;i++){
     String[] cells=simpleTableCells(lines[i]);if(cells.length!=2)continue;
     if(i>2){View rule=new View(this);rule.setBackgroundColor(0xffd8ded9);table.addView(rule,new LinearLayout.LayoutParams(-1,dp(1)));}
     LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(0,dp(10),0,dp(10));table.addView(row);
     TextView number=text(cells[0].trim(),size+2);number.setTypeface(null,android.graphics.Typeface.BOLD);number.setGravity(Gravity.CENTER);number.setBackground(rounded(0xffeef1ee,0xffeef1ee,8));row.addView(number,new LinearLayout.LayoutParams(dp(44),dp(44)));
     TextView detail=text("",size);detail.setText(formattedReadingText(cells[1].trim()));detail.setPadding(dp(10),0,0,0);row.addView(detail,new LinearLayout.LayoutParams(0,-2,1));
     row.setOnClickListener(open);number.setOnClickListener(open);detail.setOnClickListener(open);
    }
   }
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(8),0,dp(2));body.addView(table,lp);registerReadingTableText(table,key);return;
  }
  for(int i=0;i<lines.length;i++){
   if(i==1)continue;
   if(i>0){View rule=new View(this);rule.setBackgroundColor(0xffd0d7d2);table.addView(rule,new LinearLayout.LayoutParams(-1,Math.max(1,Math.round(getResources().getDisplayMetrics().density*0.5f))));}
   LinearLayout row=new LinearLayout(this);row.setOrientation(0);row.setGravity(Gravity.TOP);
   String[] cells=simpleTableCells(lines[i]);
   for(int j=0;j<cells.length;j++){TextView cell=text("",Math.max(10,size-2));cell.setText(formattedReadingText(cells[j].trim()));cell.setTextColor(0xff24292f);cell.setBackgroundColor(TABLE_BG[tableBgIndex(key,raw,j)]);int dir=tableCellDirection(cells[j].trim());cell.setTextDirection(dir==1?View.TEXT_DIRECTION_RTL:View.TEXT_DIRECTION_LTR);cell.setTextAlignment(View.TEXT_ALIGNMENT_GRAVITY);cell.setGravity(Gravity.TOP|(dir==2?Gravity.CENTER_HORIZONTAL:dir==1?Gravity.RIGHT:Gravity.LEFT));cell.setPadding(dp(4),dp(5),dp(4),dp(5));if(i==0)cell.setTypeface(cell.getTypeface(),android.graphics.Typeface.BOLD);row.addView(cell,new LinearLayout.LayoutParams(0,-1,cells.length==3?tableWidths(key,raw,3)[j]:cells.length==2?(j==0?ratio:100-ratio):1));}
   table.addView(row,new LinearLayout.LayoutParams(-1,-2));
  }
  View.OnClickListener open=new View.OnClickListener(){long last=0;public void onClick(View v){long now=android.os.SystemClock.uptimeMillis();if(last!=0&&now-last<350){last=0;editSimpleTable(key,raw);}else last=now;}};
  table.setOnClickListener(open);
  for(int i=0;i<table.getChildCount();i++){View child=table.getChildAt(i);child.setOnClickListener(open);if(child instanceof LinearLayout){LinearLayout row=(LinearLayout)child;for(int j=0;j<row.getChildCount();j++)row.getChildAt(j).setOnClickListener(open);}}
  LinearLayout.LayoutParams tableParams=new LinearLayout.LayoutParams(-1,-2);tableParams.setMargins(0,dp(4),0,dp(4));body.addView(table,tableParams);applyOuterFlare(table,8);registerReadingTableText(table,key);
 }
 void editSimpleTable(String key,String raw){
  editSimpleTable(key,raw,null);
 }
 void showColumnPicker(){
  if(editor==null)return;
  final EditText target=editor;
  final int start=target.getSelectionStart(),end=target.getSelectionEnd();
  new AlertDialog.Builder(this).setTitle("Column").setItems(new String[]{"Dua kolum","Tiga kolum","Kad Kesimpulan","Kolum bernombor dengan huraian","Huraian"},(d,i)->{
   if(editor!=target)return;
   if(i==4){formatSelectedVocabulary(target,start,end);return;}
   if(i==0)insertSimpleTable();
   else if(i==1)editSimpleTable(selected,"| Ayat | Kalimah bertasydid | Jumlah |\n|---|---|---|\n|  |  |  |",editor);
   else if(i==2)editSimpleTable(selected,"| Bilangan ayat | Bilangan perkataan |\n|---|---|\n| 7 | 29 |\n| آيَاتٍ | كَلِمَةً |\n| Bilangan huruf | Bilangan tasydid |\n| 156 | 14 |\n| حَرْفًا | تَشْدِيدَةً |",editor);
   else editSimpleTable(selected,"| No. | Huraian |\n|---|---|\n| 01 |  |\n| 02 |  |",editor);
  }).show();
 }
 void formatSelectedVocabulary(EditText target,int start,int end){
  if(target!=editor||start<0||end<0||start==end){Toast.makeText(this,"Pilih teks Huraian dahulu.",Toast.LENGTH_SHORT).show();return;}
  android.text.Editable value=target.getText();
  int lo=Math.min(start,end),hi=Math.max(start,end);
  if(hi>value.length())return;
  while(lo<hi&&Character.isWhitespace(value.charAt(lo)))lo++;
  while(hi>lo&&Character.isWhitespace(value.charAt(hi-1)))hi--;
  if(lo>=hi)return;
  String chosen=value.subSequence(lo,hi).toString();
  java.util.regex.Pattern selectedHeading=java.util.regex.Pattern.compile("(?im)^[ \\t]*(?:##(?!#)|\\u2063#?)[ \\t]*(?:<b>)?[ \\t]*Huraian(?:</b>)?[ \\t]*\\r?$");
  java.util.regex.Matcher title=VOCABULARY_HEADING.matcher(chosen);
  java.util.regex.Matcher genericTitle=selectedHeading.matcher(chosen);
  int contentStart=lo;
  if((title.find()&&title.start()==0)||(genericTitle.find()&&genericTitle.start()==0)){
   java.util.regex.Matcher explicitTitle=selectedHeading.matcher(chosen);contentStart=lo+(explicitTitle.find()&&explicitTitle.start()==0?explicitTitle.end():title.end());
   while(contentStart<hi&&Character.isWhitespace(value.charAt(contentStart)))contentStart++;
  }else{
   // Reuse a legacy title immediately above the selection instead of duplicating it.
   String prefix=value.subSequence(0,lo).toString();
   java.util.regex.Matcher prior=VOCABULARY_HEADING.matcher(prefix);
   while(prior.find())if(prefix.substring(prior.end()).trim().isEmpty())lo=prior.start();
   java.util.regex.Matcher priorGeneric=selectedHeading.matcher(prefix);while(priorGeneric.find())if(prefix.substring(priorGeneric.end()).trim().isEmpty())lo=priorGeneric.start();
  }
  if(contentStart>=hi||parseVocabularyItems(value.subSequence(contentStart,hi).toString())==null){
   Toast.makeText(this,"Pilih senarai bernombor seperti 1) Isi pertama atau tajuk diikuti huraian.",Toast.LENGTH_LONG).show();return;
  }
  String before=lo>0&&value.charAt(lo-1)!='\n'?"\n":"";
  String after=hi<value.length()&&value.charAt(hi)!='\n'?"\n":"";
  // Insert around the selection rather than replacing its rich text spans.
  value.insert(hi,"\n"+VOCABULARY_END+after);
  value.replace(lo,contentStart,before+VOCABULARY_START+"\n");
  int cursor=hi+(before+VOCABULARY_START+"\n").length()-(contentStart-lo)+1+VOCABULARY_END.length()+after.length();
  target.setSelection(Math.min(value.length(),cursor));
  refreshEditorBoxes(value);save();
  Toast.makeText(this,"Huraian diformat.",Toast.LENGTH_SHORT).show();
 }
 void insertSimpleTable(){if(editor==null)return;editSimpleTable(selected,"|  |  |\n|---|---|\n|  |  |",editor);}
 void editSimpleTable(String key,String raw,EditText target){
  editSimpleTable(key,raw,target,target==null?0:target.getSelectionStart(),target==null?0:target.getSelectionEnd());
 }
 void editSimpleTable(String key,String raw,EditText target,int rangeStart,int rangeEnd){
  final boolean inserting=target!=null;
  final boolean local=!inserting&&myNoteEditGroups.containsKey(key);
  if(!inserting&&!local&&(key==null||!prefs.contains(key)))return;
  String source=inserting?"":local?myNoteLocalText(key):prefs.getString(key,"");if(source==null)return;int offset=source.indexOf(raw);
  final int start=inserting?Math.max(0,rangeStart):0,end=inserting?Math.max(0,rangeEnd):0;
  if(!inserting&&(offset<0||source.indexOf(raw,offset+raw.length())>=0)){Toast.makeText(this,"Jadual tidak unik. Gunakan Edit Penuh.",Toast.LENGTH_SHORT).show();return;}
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(12),dp(8),dp(12),dp(8));
  LinearLayout tableHeader=new LinearLayout(this);tableHeader.setGravity(Gravity.CENTER_VERTICAL);tableHeader.setPadding(0,dp(4),0,dp(2));
  TextView tableIcon=text("▦",22);tableIcon.setTextColor(0xff216e4e);tableIcon.setContentDescription("Edit jadual");tableHeader.addView(tableIcon,new LinearLayout.LayoutParams(0,-2,1));
  TextView label=text("Lebar kolum",13);label.setTextColor(0xff216e4e);tableHeader.addView(label);panel.addView(tableHeader);
  SeekBar ratio=new SeekBar(this);ratio.setMax(60);ratio.setProgress(prefs.getInt(simpleTableRatioKey(key,raw),25)-20);panel.addView(ratio);
  LinearLayout rows=new LinearLayout(this);rows.setOrientation(1);panel.addView(rows);
  java.util.ArrayList<EditText[]> fields=new java.util.ArrayList<>();
  final int count=simpleTableCells(raw.split("\\r?\\n")[0]).length;int[] bgChoice=new int[count];for(int j=0;j<count;j++)bgChoice[j]=tableBgIndex(key,raw,j);
  SeekBar ratio2=new SeekBar(this);ratio2.setMax(55);
  if(count==3){int[] w=tableWidths(key,raw,3);ratio.setMax(55);ratio.setProgress(w[0]-15);ratio2.setProgress(w[1]-15);panel.addView(ratio2,panel.indexOfChild(rows));}
  LinearLayout bgRow=new LinearLayout(this);panel.addView(bgRow,panel.indexOfChild(rows));
  String[] bgNames={"Tiada warna (Default)","Hijau lembut","Emas lembut","Biru lembut","Ungu lembut","Kelabu lembut","Putih"};
  for(int j=0;j<count;j++){final int col=j;LinearLayout group=new LinearLayout(this);group.setOrientation(1);group.addView(text("BG Kolum "+(j+1),12));android.widget.Spinner picker=new android.widget.Spinner(this);android.widget.ArrayAdapter<String> adapter=new android.widget.ArrayAdapter<>(this,android.R.layout.simple_spinner_item,bgNames);adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);picker.setAdapter(adapter);picker.setSelection(bgChoice[j]);group.addView(picker);bgRow.addView(group,new LinearLayout.LayoutParams(0,-2,1));picker.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(android.widget.AdapterView<?> parent,View v,int pos,long id){bgChoice[col]=pos;for(EditText[] pair:fields)pair[col].setBackground(rounded(TABLE_BG[pos],0xffd0d7d2,4));}public void onNothingSelected(android.widget.AdapterView<?> parent){}});}

  java.util.function.Consumer<String[]> add=cells->{LinearLayout row=new LinearLayout(this);row.setOrientation(0);EditText[] pair=new EditText[count];for(int j=0;j<count;j++){EditText e=new EditText(this);e.setText(j<cells.length&&cells[j]!=null?cells[j].trim():"");e.setTextSize(15);e.setGravity(Gravity.TOP);e.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);e.setBackground(rounded(TABLE_BG[bgChoice[j]],0xffd0d7d2,4));e.setPadding(dp(5),dp(5),dp(5),dp(5));pair[j]=e;row.addView(e,new LinearLayout.LayoutParams(0,-1,count==2?(j==0?25:75):1));}fields.add(pair);rows.addView(row,new LinearLayout.LayoutParams(-1,-2));};
  String[] lines=raw.split("\\r?\\n");boolean summaryEdit=isSummaryTable(lines);for(int i=0;i<lines.length;i++)if(i!=1){add.accept(simpleTableCells(lines[i]));if(summaryEdit&&lines.length==5&&(i==2||i==4))add.accept(new String[count]);}if(summaryEdit){tableHeader.setVisibility(View.GONE);ratio.setVisibility(View.GONE);for(int i=0;i<fields.size();i++){for(EditText field:fields.get(i)){field.setGravity(Gravity.CENTER);field.setHint(i%3==2?"Keterangan (pilihan)":i%3==0?"Tajuk":"Nilai");field.setTextColor(i%3==1?0xff176b47:0xff24292f);}}}
  Runnable resize=()->{int w=20+ratio.getProgress();int a=15+ratio.getProgress(),b=Math.min(85-a,15+ratio2.getProgress());if(count==3){ratio2.setMax(Math.max(0,70-a));label.setText("Lebar kolum "+a+":"+b+":"+(100-a-b));}else label.setText("Lebar kolum "+w+":"+(100-w));for(EditText[] pair:fields)for(int j=0;j<count;j++)pair[j].setLayoutParams(new LinearLayout.LayoutParams(0,-1,count==3?(j==0?a:j==1?b:100-a-b):count==2?(summaryEdit?1:(j==0?w:100-w)):1));};
  ratio2.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar bar,int p,boolean u){resize.run();}public void onStartTrackingTouch(SeekBar bar){}public void onStopTrackingTouch(SeekBar bar){}});
  ratio.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int p,boolean u){resize.run();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});
  LinearLayout controls=new LinearLayout(this);controls.setOrientation(1);
  LinearLayout rowActions=new LinearLayout(this),finishActions=new LinearLayout(this);
  controls.addView(rowActions);controls.addView(finishActions);panel.addView(controls);
  Button plus=tableDialogIcon(rowActions,"+","Tambah baris",false);
  Button minus=tableDialogIcon(rowActions,"−","Buang baris terakhir",false);
  Button cancel=tableDialogIcon(finishActions,"×","Batal",false);
  Button confirm=tableDialogIcon(finishActions,"✓","Simpan",true);
  plus.setVisibility(summaryEdit?View.GONE:View.VISIBLE);minus.setVisibility(summaryEdit?View.GONE:View.VISIBLE);plus.setOnClickListener(v->{add.accept(new String[count]);resize.run();});
  minus.setOnClickListener(v->{if(!summaryEdit&&fields.size()>1){fields.remove(fields.size()-1);rows.removeViewAt(rows.getChildCount()-1);}});resize.run();
  ScrollView scroll=new ScrollView(this);scroll.addView(panel);
  AlertDialog dialog=new AlertDialog.Builder(this).setView(scroll).create();
  cancel.setOnClickListener(v->dialog.dismiss());
  confirm.setOnClickListener(v->{StringBuilder out=new StringBuilder();for(int i=0;i<fields.size();i++){EditText[] pair=fields.get(i);if(i>0)out.append('\n');out.append("|");for(EditText field:pair){String cell=field.getText().toString();if(cell.contains("|")||cell.contains("\n")){Toast.makeText(this,"Gunakan teks satu perenggan tanpa tanda |.",Toast.LENGTH_SHORT).show();return;}out.append(" ").append(cell).append(" |");}if(i==0){out.append("\n|");for(int j=0;j<count;j++)out.append(summaryEdit?":---:|":"---|");}}if(inserting){if(editor!=target){dialog.dismiss();return;}int lo=Math.min(Math.min(start,end),target.length()),hi=Math.min(Math.max(start,end),target.length());target.getText().replace(lo,hi,(lo<hi&&target.getText().subSequence(lo,hi).toString().equals(raw))?out.toString():"\n"+out.toString()+"\n");save();if(selected!=null){String k=simpleTableRatioKey(selected,out.toString());saveTableWidths(k,count,ratio,ratio2,bgChoice);refreshEditorTables(target.getText());target.invalidate();}dialog.dismiss();return;}if(local){String replacement=source.substring(0,offset)+out+source.substring(offset+raw.length());if(saveMyNoteLocal(key,source,replacement)){String k=simpleTableRatioKey(key,out.toString());saveTableWidths(k,count,ratio,ratio2,bgChoice);dialog.dismiss();returnLocalEditor(key);}else dialog.dismiss();return;}if(!source.equals(prefs.getString(key,""))){dialog.dismiss();return;}snapshotBeforeAutosave(key,source,prefs.getString("title_"+key,""),prefs.getString("cat_"+key,"Tanpa kategori"));prefs.edit().putString(key,source.substring(0,offset)+out+source.substring(offset+raw.length())).putLong("updated_"+key,System.currentTimeMillis()).apply();saveTableWidths(simpleTableRatioKey(key,out.toString()),count,ratio,ratio2,bgChoice);dialog.dismiss();read(key);});
  dialog.show();
  if(dialog.getWindow()!=null){int width=getResources().getDisplayMetrics().widthPixels;dialog.getWindow().setLayout(Math.min(width-dp(16),dp(720)),-2); }
 }
 void saveTableWidths(String k,int count,SeekBar ratio,SeekBar ratio2,int[] bg){
  android.content.SharedPreferences.Editor settings=prefs.edit();
  if(count==3){int a=15+ratio.getProgress();settings.putInt(k+"_w0",a).putInt(k+"_w1",Math.min(85-a,15+ratio2.getProgress()));}else settings.putInt(k,20+ratio.getProgress());
  for(int j=0;j<count;j++)settings.putInt(k+"_bg"+j,bg[j]);settings.apply();
 }
 Button tableDialogIcon(LinearLayout row,String symbol,String description,boolean primary){
  Button button=new Button(this);button.setText(symbol);button.setContentDescription(description);button.setTooltipText(description);
  button.setTextSize(20);button.setTextColor(0xff216e4e);button.setAllCaps(false);button.setMinHeight(0);button.setMinimumHeight(0);button.setPadding(0,0,0,0);button.setElevation(0);button.setStateListAnimator(null);
  android.graphics.drawable.GradientDrawable frame=rounded(primary?0xffe6f1e8:0xfffdfefa,0xffb5c8b8,8);frame.setStroke(Math.max(1,Math.round(getResources().getDisplayMetrics().density*0.5f)),0xffb5c8b8);button.setBackground(frame);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(40),1);lp.setMargins(dp(3),dp(4),dp(3),dp(2));row.addView(button,lp);return button;
 }
 void addTableAwareParagraph(LinearLayout body,String source,int size,String key,int firstLine){
  java.util.regex.Matcher m=SIMPLE_TABLE.matcher(source);int previous=0,line=firstLine;
  while(m.find()){addBoxParagraph(body,source.substring(previous,m.start()),size,key,line);addSimpleTable(body,m.group(),size,key);line+=newlines(source,previous,m.end());previous=m.end();if(previous<source.length()&&source.charAt(previous)=='\r'&&previous+1<source.length()&&source.charAt(previous+1)=='\n')previous++;if(previous<source.length()&&source.charAt(previous)=='\n'){previous++;line++;}}
  addBoxParagraph(body,source.substring(previous),size,key,line);
 }
 void addBoxDocumentText(LinearLayout body,String source,int size,String key,int firstLine){
  java.util.regex.Matcher diagrams=MERMAID_FENCE.matcher(source);
  int previous=0,line=firstLine;
  while(diagrams.find()){
   addTableAwareParagraph(body,source.substring(previous,diagrams.start()),size,key,line);
   // Mermaid rendering disabled; retain original source in saved notes.
   line+=newlines(source,previous,diagrams.end());
   previous=diagrams.end();
  }
  addTableAwareParagraph(body,source.substring(previous),size,key,line);
 }
 void addInlineMermaid(LinearLayout body,String diagram,int fontSize){
  FrameLayout preview=new FrameLayout(this);
  preview.setBackground(rounded(0xfff8faf5,0xffc5ae76,8));
  android.webkit.WebView inline=createMermaidView(diagram,true);
  if(inline==null){TextView fallback=text("◇ Carta Ilmu — buka carta",fontSize);preview.addView(fallback);}
  else{
   preview.addView(inline,new FrameLayout.LayoutParams(-1,-1));
   inline.setWebChromeClient(new android.webkit.WebChromeClient(){
    @Override public void onReceivedTitle(android.webkit.WebView view,String title){
     if(title==null||!title.startsWith("DINHEIGHT:"))return;
     try{int height=Math.max(80,Math.min(420,Integer.parseInt(title.substring(10))+8));
      ViewGroup.LayoutParams lp=preview.getLayoutParams();if(lp!=null&&lp.height!=dp(height)){lp.height=dp(height);preview.setLayoutParams(lp);}
     }catch(NumberFormatException ignored){}
    }
   });
   View tap=new View(this);tap.setContentDescription("Besarkan Carta Ilmu");preview.addView(tap,new FrameLayout.LayoutParams(-1,-1));
   tap.setOnClickListener(v->showMermaidDiagram(diagram));
  }
  body.addView(preview,new LinearLayout.LayoutParams(-1,dp(150)));
  preview.setOnClickListener(v->showMermaidDiagram(diagram));
 }
 android.webkit.WebView createMermaidView(String source,boolean inline){
  android.webkit.WebView chart=new android.webkit.WebView(this);
  android.webkit.WebSettings settings=chart.getSettings();
  settings.setJavaScriptEnabled(true);settings.setAllowFileAccess(false);
  settings.setAllowContentAccess(false);settings.setBlockNetworkLoads(true);
  settings.setBuiltInZoomControls(!inline);settings.setDisplayZoomControls(false);
  settings.setUseWideViewPort(true);settings.setLoadWithOverviewMode(true);
  chart.setWebViewClient(new android.webkit.WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(android.webkit.WebView v,android.webkit.WebResourceRequest request){return true;}
  });
  String engine;
  try(java.io.InputStream in=getAssets().open("mermaid/mermaid.min.js")){
   java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();
   byte[] buffer=new byte[8192];int n;while((n=in.read(buffer))!=-1)bytes.write(buffer,0,n);
   engine=bytes.toString("UTF-8");
  }catch(java.io.IOException e){chart.destroy();Toast.makeText(this,"Enjin Mermaid tidak tersedia",Toast.LENGTH_LONG).show();return null;}
  String encoded=android.util.Base64.encodeToString(source.getBytes(java.nio.charset.StandardCharsets.UTF_8),android.util.Base64.NO_WRAP);
  String html="<!doctype html><html><head><meta name='viewport' content='width=device-width,initial-scale=1'><meta http-equiv='Content-Security-Policy' content=\"default-src 'none'; script-src 'unsafe-inline' 'unsafe-eval'; style-src 'unsafe-inline'; img-src data:;\"><style>body{background:#fffdf4;color:#174d37;margin:12px;font-family:sans-serif}#chart>svg{display:block;max-width:100%;height:auto;margin-left:auto;margin-right:auto}pre{white-space:pre-wrap}</style></head><body><div id='chart'>Memuatkan carta...</div><script>"+engine.replace("</script","<\\/script")+"</script><script>(async()=>{const el=document.getElementById('chart');try{const src=new TextDecoder().decode(Uint8Array.from(atob('"+encoded+"'),c=>c.charCodeAt(0)));mermaid.initialize({startOnLoad:false,securityLevel:'strict',theme:'base',themeVariables:{primaryColor:'#edf4eb',primaryBorderColor:'#b89a49',primaryTextColor:'#174d37',lineColor:'#397c60'}});const result=await mermaid.render('dinchart',src);el.innerHTML=result.svg;}catch(e){el.textContent='Carta tidak dapat dipaparkan: '+e.message;}const resize=()=>{document.title='DINHEIGHT:'+Math.ceil(el.getBoundingClientRect().height+24);};resize();if(typeof ResizeObserver!=='undefined')new ResizeObserver(resize).observe(el);})();</script></body></html>";
  chart.post(()->chart.loadDataWithBaseURL(null,html,"text/html","UTF-8",null));
  return chart;
 }
 void showMermaidDiagram(String source){
  android.webkit.WebView chart=createMermaidView(source,false);
  if(chart==null)return;
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Carta Ilmu").setView(chart).setPositiveButton("Tutup",null).create();
  dialog.setOnDismissListener(d->{chart.stopLoading();chart.destroy();});
  dialog.show();
 }
 void renderNoteBox(LinearLayout body,String source,NoteBoxes.Box box,int fontSize,java.util.function.IntConsumer editBox){
  boolean plainFrame=box.quote||box.kind==NoteBoxes.Kind.HIKMAH;
  LinearLayout panel=plainFrame?new LinearLayout(this):new LinearLayout(this){
   final android.graphics.Paint glow=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
   @Override protected void dispatchDraw(android.graphics.Canvas canvas){
    super.dispatchDraw(canvas);
    float height=getHeight();if(height<=0)return;
    boolean green=box.kind==NoteBoxes.Kind.SABDA;
    int dark=!box.kind.sacred()?0xff737976:green?0xff438b65:0xffb49a5d;
    int light=!box.kind.sacred()?0xfff5f6f5:green?0xffa5f5bb:0xffffe49a;
    float phase=(android.os.SystemClock.uptimeMillis()%8500L)/8500f;
    float center=(phase*1.8f-0.4f)*height;
    glow.setShader(new android.graphics.LinearGradient(0,center-height*0.4f,0,center+height*0.4f,new int[]{dark,light,dark},null,android.graphics.Shader.TileMode.CLAMP));
    canvas.drawRect(0,0,dp(3),height,glow);
    if(!box.kind.sacred()){
     glow.setShader(null);glow.setColor(0xffaeb4b2);glow.setStyle(android.graphics.Paint.Style.STROKE);
     float w=Math.max(1f,getResources().getDisplayMetrics().density*0.5f),h=w/2f;
     glow.setStrokeWidth(w);canvas.drawRoundRect(h,h,getWidth()-h,height-h,dp(box.kind==NoteBoxes.Kind.HIKMAH?12:4),dp(box.kind==NoteBoxes.Kind.HIKMAH?12:4),glow);
     glow.setStyle(android.graphics.Paint.Style.FILL);
    }
    if(isShown())postInvalidateDelayed(80);
   }
  };
  panel.setOrientation(LinearLayout.VERTICAL);
  final String rawBlock=source.substring(box.start,box.end);collectionBlocks.put(panel,rawBlock);collectionBlockSources.put(panel,collectionSource);
  if(plainFrame){
   android.graphics.drawable.GradientDrawable border=new android.graphics.drawable.GradientDrawable();
   border.setColor(Color.TRANSPARENT);
   border.setCornerRadius(dp(4));
   border.setStroke(Math.max(1,Math.round(0.5f*getResources().getDisplayMetrics().density)),QUOTE_BORDER);
   panel.setBackground(border);panel.setPadding(dp(14),dp(6),dp(14),dp(6));
  }else{
   android.graphics.drawable.GradientDrawable fill=new android.graphics.drawable.GradientDrawable();
   fill.setColor(legacyBoxBackground(box.kind));fill.setCornerRadius(dp(box.kind==NoteBoxes.Kind.HIKMAH?12:2));
   android.graphics.drawable.GradientDrawable stripe=new android.graphics.drawable.GradientDrawable();
   stripe.setColor(box.kind==NoteBoxes.Kind.FIRMAN?0xffbba66e:box.kind==NoteBoxes.Kind.SABDA?0xff83a98e:0xff737976);
   android.graphics.drawable.LayerDrawable layers=new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{stripe,fill});
   layers.setLayerInset(1,dp(3),0,0,0);
   if(box.kind==NoteBoxes.Kind.HIKMAH){fill.setStroke(Math.max(1,Math.round(getResources().getDisplayMetrics().density*0.5f)),0xffc3cad1);panel.setBackground(fill);panel.setClipToOutline(true);}else panel.setBackground(layers);panel.setPadding(dp(14),dp(3),dp(14),dp(3));
  }

  TextView label=text((plainFrame?"":"❖  ")+boxLabel(box),11);
  label.setTextColor(plainFrame?QUOTE_LABEL:legacyBoxInk(box.kind));
  label.setIncludeFontPadding(false);label.setPadding(0,0,0,dp(box.kind==NoteBoxes.Kind.HIKMAH?10:4));
  if(editBox==null)panel.addView(label,new LinearLayout.LayoutParams(-1,-2));
  else{
   LinearLayout heading=new LinearLayout(this);heading.setGravity(Gravity.CENTER_VERTICAL);
   heading.addView(label,new LinearLayout.LayoutParams(0,-2,1));
   action("Edit",heading,()->editBox.accept(box.index)).setContentDescription("Edit kotak "+box.kind.label);
   panel.addView(heading,new LinearLayout.LayoutParams(-1,-2));
  }

  int previous=box.bodyStart;
  for(NoteBoxes.Box child:box.children){
   addNoteBoxText(panel,source.substring(previous,child.start),box,fontSize,false);
   renderNoteBox(panel,source,child,fontSize,editBox);
   previous=child.end;
  }
  addNoteBoxText(panel,source.substring(previous,box.bodyEnd),box,fontSize,true);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
  lp.setMargins(dp(2),dp(3),dp(2),dp(3));body.addView(panel,lp);
 }
 void addNoteBoxText(LinearLayout panel,String content,NoteBoxes.Box box,int fontSize,boolean lastPart){
  java.util.regex.Matcher diagrams=MERMAID_FENCE.matcher(content);
  int previous=0;
  while(diagrams.find()){
   addNoteBoxTextPart(panel,content.substring(previous,diagrams.start()),box,fontSize,false);
   // Mermaid rendering disabled; retain original source in saved notes.
   previous=diagrams.end();
  }
  addNoteBoxTextPart(panel,content.substring(previous),box,fontSize,lastPart);
 }
 void addNoteBoxTextPart(LinearLayout panel,String content,NoteBoxes.Box box,int fontSize,boolean lastPart){
  if(content.trim().isEmpty())return;
  NoteBoxes.SourceParagraph source=NoteBoxes.sourceParagraph(content,lastPart);
  if(box.quote){
   NoteBoxes.QuoteParts parts=new NoteBoxes.QuoteParts(content,source.start);
   String arabic=content.substring(0,parts.arabicEnd).trim();
   String translation=content.substring(parts.translationStart,parts.translationEnd).trim();
   addNoteBoxTextView(panel,arabic,fontSize,true,false);
   String translationPlain=formattedReadingText(translation).toString().trim();
   if(!arabic.isEmpty()&&!translation.isEmpty()&&(parts.explicitDivider||(!translationPlain.startsWith("##")&&!translationPlain.startsWith("\u2063")))){
    View rule=parts.explicitDivider?new View(this):automaticTranslationView();
    if(parts.explicitDivider)rule.setBackgroundColor(QUOTE_BORDER);
    LinearLayout.LayoutParams divider=new LinearLayout.LayoutParams(-1,parts.explicitDivider?Math.max(1,Math.round(0.5f*getResources().getDisplayMetrics().density)):dp(30));
    divider.setMargins(0,dp(5),0,dp(5));panel.addView(rule,divider);
   }
   addNoteBoxTextView(panel,translation,fontSize,false,false);
  }else{
   String prose=content.substring(0,source.start);
   prose=prose.replaceFirst(source.start<content.length()?"(?:\\r?\\n[ \\t]*)+\\z":"\\r?\\n$","");
   addNoteBoxTextView(panel,prose,fontSize,box.kind.sacred(),false);
  }
  if(source.hasText)addNoteBoxTextView(panel,content.substring(source.start,source.end).trim(),Math.max(10,fontSize-3),false,true);
 }
 void addNoteBoxTextView(LinearLayout panel,String content,int size,boolean enlargeArabic,boolean source){
  if(content.trim().isEmpty())return;
  if(source)content=content.replaceFirst("(?i)^\\s*Sumber\\s*:\\s*","");
  if(content.trim().isEmpty())return;
  android.text.SpannableStringBuilder rich=readerLabelText(content,true);
  if(enlargeArabic)enlargeSacredArabic(rich,0,rich.length());
  if(!source)styleStandaloneReferences(rich,0,rich.length());
  TextView value=text("",size);value.setText(mixedReaderDirection(rich));applySharedTextMetrics(value);value.setTextSize(size);
  value.setTextColor(source?QUOTE_LABEL:0xff303c43);
  value.setPadding(0,source?dp(5):0,0,0);value.setIncludeFontPadding(false);
  if(!enlargeArabic&&!source&&android.os.Build.VERSION.SDK_INT>=28)value.setFallbackLineSpacing(false);
  value.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);value.setTextIsSelectable(true);collectionSelection(value,collectionSource);
  value.setGravity(source?Gravity.RIGHT:Gravity.START);
  value.setTextAlignment(source?View.TEXT_ALIGNMENT_VIEW_END:View.TEXT_ALIGNMENT_TEXT_START);
  if(source){
   value.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
   value.setTypeface(value.getTypeface(),android.graphics.Typeface.ITALIC);
    value.setLineSpacing(0,1.3f);
  }
  panel.addView(value,new LinearLayout.LayoutParams(-1,-2));
 }
 void addBoxParagraph(LinearLayout body,String value,int fontSize,String key,int baseLine){
  java.util.regex.Matcher ornaments=java.util.regex.Pattern.compile("(?m)^[ \\t]*\\*{0,2}---(FLOWER|GEOMETRIC|CLASSIC)---\\*{0,2}[ \\t]*$").matcher(value);
  int start=0;
  while(ornaments.find()){
   addPlainBoxParagraph(body,value.substring(start,ornaments.start()).replaceFirst("[ \\t\\r\\n]+$",""),fontSize,key,baseLine+value.substring(0,start).split("\\n",-1).length-1);
   body.addView(islamicOrnamentView(ornaments.group(1)),new LinearLayout.LayoutParams(-1,dp(34)));
   start=ornaments.end();
   while(start<value.length()&&(value.charAt(start)=='\n'||value.charAt(start)=='\r'||value.charAt(start)==' '||value.charAt(start)=='\t'))start++;
  }
  addPlainBoxParagraph(body,value.substring(start),fontSize,key,baseLine+value.substring(0,start).split("\\n",-1).length-1);
 }
 // Numbered commentary returns to a plain list: a single mint rule, no card frame.
 android.graphics.drawable.Drawable compactNumberDivider(){
  return new android.graphics.drawable.Drawable(){
   final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
   {paint.setColor(0xffc5dfcf);paint.setStrokeWidth(Math.max(1f,getResources().getDisplayMetrics().density*0.6f));}
   @Override public void draw(android.graphics.Canvas canvas){
    android.graphics.Rect b=getBounds();float y=b.bottom-paint.getStrokeWidth()/2f;
    canvas.drawLine(b.left+dp(2),y,b.right-dp(2),y,paint);
   }
   @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
   @Override public void setColorFilter(android.graphics.ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
   @Override public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
  };
 }
 LinearLayout.LayoutParams compactNumberParams(){
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(2);return lp;
 }
 void compactNumberText(TextView value){
  value.setIncludeFontPadding(false);value.setPadding(dp(2),0,dp(2),0);
  value.setLineSpacing(0,Math.max(1f,readerLineMultiplier()));
 }
 final WeakHashMap<TextView,String> numberedCopyPrefixes=new WeakHashMap<>();
 void addNumberSeparator(LinearLayout body){View divider=new View(this);divider.setBackgroundColor(0xffc5e7cb);body.addView(divider,new LinearLayout.LayoutParams(-1,dp(1)));}
 void addPlainBoxParagraph(LinearLayout body,String value,int fontSize,String key,int baseLine){
  // Mixed numbered headings and decorative boxes must retain expandable
  // per-heading commentary, rather than flattening every paragraph to a TextView.
  String[] lines=value.split("\\n",-1);StringBuilder paragraph=new StringBuilder();
  LinearLayout bulletGroup=null;
  for(int i=0;i<lines.length;i++){
   String line=lines[i];
   java.util.regex.Matcher numbered=java.util.regex.Pattern.compile("^\\s*(\\d+)\\)\\s+(.*)$").matcher(line);
   java.util.regex.Matcher iconHeading=java.util.regex.Pattern.compile("^\\s*@#(?:\\s+(.+))?$").matcher(line);
   boolean isIconHeading=!numbered.matches()&&iconHeading.matches();
   boolean isBullet=line.trim().startsWith("• ");
   boolean isNumbered=false;
   boolean isPlainNumber=false;
   if(!isBullet&&!isNumbered&&!isPlainNumber)bulletGroup=null;
   if(isPlainNumber){
    addPlainBoxText(body,paragraph.toString(),fontSize);paragraph.setLength(0);
    if(bulletGroup==null){bulletGroup=new LinearLayout(this);bulletGroup.setOrientation(1);bulletGroup.setPadding(dp(5),dp(4),dp(5),dp(4));bulletGroup.setBackground(rounded(Color.TRANSPARENT,QUOTE_BORDER,4));body.addView(bulletGroup,new LinearLayout.LayoutParams(-1,-2));}
    String previous=collectionBlocks.get(bulletGroup);collectionBlocks.put(bulletGroup,previous==null?line:previous+"\n"+line);collectionBlockSources.put(bulletGroup,key);addPlainBoxText(bulletGroup,line,fontSize);continue;
   }
   if(isNumbered||isIconHeading||isBullet){
    addPlainBoxText(body,paragraph.toString(),fontSize);paragraph.setLength(0);
    if(!isBullet&&!isIconHeading&&!isNumbered){if(Boolean.TRUE.equals(body.getTag(0x7f0f7ffe)))addNumberSeparator(body);body.setTag(0x7f0f7ffe,Boolean.TRUE);}
    final String commentaryKey="syarahan_"+key+"_"+(baseLine+i);
    LinearLayout wrapper=new LinearLayout(this);wrapper.setOrientation(1);
    LinearLayout heading=new LinearLayout(this);heading.setOrientation(0);heading.setGravity(isNumbered?Gravity.CENTER_VERTICAL:Gravity.TOP);
    if(isNumbered){wrapper.setBackground(compactNumberDivider());heading.setPadding(dp(8),dp(2),dp(8),dp(2));heading.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);vocabularySelectionScopes.put(body,key);}
    // Match the original pearl-and-gold numbered medallion in the normal reader.
    FrameLayout medallion=new FrameLayout(this);
    android.graphics.drawable.GradientDrawable ring=new GoldGlowDrawable(0);
    ring.setShape(android.graphics.drawable.GradientDrawable.OVAL);ring.setColor(0xfffcf8ed);ring.setStroke(dp(1),0xffc3a35a);
    medallion.setBackground(ring);
    TextView numeral=isIconHeading?centeredDiamondMarker(13):new TextView(this);numeral.setText(isBullet?"●":isIconHeading?"❖":numbered.group(1));numeral.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP,isBullet?14:isIconHeading?10:10);numeral.setTypeface(android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL));numeral.setGravity(Gravity.CENTER);numeral.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);numeral.setTextColor(isBullet?0xffc9b478:0xff176b47);numeral.setIncludeFontPadding(false);numeral.setPadding(0,0,0,0);numeral.setSingleLine(true);numeral.setMinHeight(0);numeral.setMinimumHeight(0);numeral.setMinWidth(0);numeral.setMinimumWidth(0);
    FrameLayout.LayoutParams numeralParams=new FrameLayout.LayoutParams(-1,-1);medallion.addView(numeral,numeralParams);
    LinearLayout.LayoutParams medalParams=new LinearLayout.LayoutParams(dp(!isBullet&&!isIconHeading?16:18),dp(!isBullet&&!isIconHeading?16:18));medalParams.setMargins(dp(4),!isBullet&&!isIconHeading?dp(6):dp(4),dp(1),0);heading.addView(medallion,medalParams);
    if(isBullet){
     android.graphics.drawable.GradientDrawable bulletRing=new android.graphics.drawable.GradientDrawable();
     bulletRing.setShape(android.graphics.drawable.GradientDrawable.OVAL);bulletRing.setColor(android.graphics.Color.TRANSPARENT);bulletRing.setStroke(dp(1),0xff397c60);medallion.setBackground(bulletRing);
     medallion.removeAllViews();View dot=new View(this);android.graphics.drawable.GradientDrawable dotBg=new android.graphics.drawable.GradientDrawable();dotBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);dotBg.setColor(0xffb89a49);dot.setBackground(dotBg);medallion.addView(dot,new FrameLayout.LayoutParams(dp(4),dp(4),Gravity.CENTER));
     medalParams.width=dp(10);medalParams.height=dp(10);medalParams.setMargins(dp(4),dp(2)+Math.max(0,((int)android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,fontSize,getResources().getDisplayMetrics())-dp(10))/2),dp(4),0);medallion.setLayoutParams(medalParams);
    }
    TextView title=text("",fontSize);title.setText(formattedReadingText(isBullet?line.trim().substring(2):isIconHeading?(iconHeading.group(1)==null?"Huraian":iconHeading.group(1)):numbered.group(2)));title.setTextColor(0xff303c43);title.setPadding(0,dp(2),dp(3),dp(2));heading.addView(title,new LinearLayout.LayoutParams(0,-2,1));
    if(isNumbered){
     applySharedTextMetrics(title);compactNumberText(title);title.setTextIsSelectable(true);collectionSelection(title,key);numberedCopyPrefixes.put(title,numbered.group(1)+") ");
     boolean rtl=android.text.TextDirectionHeuristics.FIRSTSTRONG_LTR.isRtl(numbered.group(2),0,numbered.group(2).length());
     title.setGravity((rtl?Gravity.RIGHT:Gravity.LEFT)|Gravity.CENTER_VERTICAL);
     medalParams.width=dp(18);medalParams.height=dp(18);medalParams.gravity=Gravity.CENTER_VERTICAL;medalParams.setMargins(rtl?dp(6):0,0,rtl?0:dp(6),0);medallion.setLayoutParams(medalParams);
     if(rtl){StringBuilder digits=new StringBuilder();for(char c:numbered.group(1).toCharArray())digits.append(c>='0'&&c<='9'?(char)('٠'+c-'0'):c);numeral.setText(digits);heading.removeView(medallion);heading.addView(medallion,medalParams);}
    }
    if(isBullet){ final TextView bulletText=title; bulletText.addOnLayoutChangeListener((view,l,t,r,bottom,ol,ot,or,ob)->{android.text.Layout layout=bulletText.getLayout();if(layout==null||layout.getLineCount()==0)return;float center=bulletText.getTop()+bulletText.getTotalPaddingTop()+(layout.getLineTop(0)+layout.getLineBottom(layout.getLineCount()-1))/2f;medallion.setTranslationY(center-medallion.getTop()-medallion.getHeight()/2f);}); }
    if(isIconHeading)medallion.setContentDescription("Buka atau tutup huraian");
    wrapper.addView(heading);
    LinearLayout details=new LinearLayout(this);details.setOrientation(1);details.setPadding(dp(10),dp(4),dp(10),dp(6));details.setBackground(rounded(0xfff8faf5,0xffd9e4d6,10));details.setVisibility(View.GONE);
    TextView label=text("Syarahan / Huraian",13);label.setTextColor(0xff176b47);details.addView(label);
    EditText note=new EditText(this);note.setTextSize(15);note.setHint("Tulis huraian di sini…");note.setMinLines(2);note.setText(prefs.getString(commentaryKey,""));details.addView(note);
    note.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence t,int a,int c,int f){}public void onTextChanged(CharSequence t,int a,int b,int c){prefs.edit().putString(commentaryKey,t.toString()).apply();}public void afterTextChanged(Editable e){}});
    if(isIconHeading||(!isBullet&&note.length()>0)){wrapper.addView(details);if(!isIconHeading)details.setVisibility(View.VISIBLE);}
    View.OnClickListener toggle=v->{boolean open=details.getVisibility()!=View.VISIBLE;details.setVisibility(open?View.VISIBLE:View.GONE);};
    if(isIconHeading){heading.setOnClickListener(toggle);medallion.setOnClickListener(toggle);}
    if(isNumbered){
     bulletGroup=null;collectionBlocks.put(wrapper,line);collectionBlockSources.put(wrapper,key);body.addView(wrapper,compactNumberParams());
    }else if(isBullet){
     if(bulletGroup==null){
      bulletGroup=new LinearLayout(this);bulletGroup.setOrientation(1);
      android.graphics.drawable.GradientDrawable frame=new android.graphics.drawable.GradientDrawable();frame.setColor(Color.TRANSPARENT);frame.setCornerRadius(dp(4));frame.setStroke(Math.max(1,Math.round(getResources().getDisplayMetrics().density*0.5f)),QUOTE_BORDER);bulletGroup.setBackground(frame);bulletGroup.setPadding(dp(5),dp(4),dp(5),dp(4));body.addView(bulletGroup,new LinearLayout.LayoutParams(-1,-2));
     }else{
      View rule=new View(this);rule.setBackgroundColor(QUOTE_BORDER);LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,Math.max(1,Math.round(getResources().getDisplayMetrics().density*0.5f)));rp.setMargins(dp(4),dp(2),dp(4),dp(2));bulletGroup.addView(rule,rp);
     }
     String oldBlock=collectionBlocks.get(bulletGroup);collectionBlocks.put(bulletGroup,oldBlock==null?line:oldBlock+"\n"+line);collectionBlockSources.put(bulletGroup,key);
     bulletGroup.addView(wrapper,new LinearLayout.LayoutParams(-1,-2));
    }else body.addView(wrapper);
   }else{paragraph.append(line);if(i<lines.length-1)paragraph.append('\n');}
  }
  addPlainBoxText(body,paragraph.toString(),fontSize);
 }
 void addPlainBoxText(LinearLayout body,String value,int fontSize){
  value=value.replaceAll("(?m)^[ \\t]*\\*{1,2}[ \\t]*$","");
  if(value.trim().isEmpty())return;
  // Compact only the displayed lecture prose; retain stored text and source line indices.
  // Preserve explicit blank lines in lecture reading as well.
  // A structural newline separates blocks; other readers retain additional blank lines.
  if(value.endsWith("\n"))value=value.substring(0,value.length()-1);
  if(value.isEmpty())return;
  TextView t=text("",fontSize);
  android.text.SpannableStringBuilder compact=readerLabelText(value);
  // Preserve user-entered blank lines in both reading column modes.
  for(SectionGapSpan gap:compact.getSpans(0,compact.length(),SectionGapSpan.class))compact.removeSpan(gap);
  t.setText(mixedReaderDirection(compact));applySharedTextMetrics(t);
  // Give mixed Arabic/Malay paragraphs comfortable baseline clearance.
  t.setTextColor(0xff24292f);t.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);t.setTextIsSelectable(true);collectionSelection(t,collectionSource);t.setPadding(dp(2),dp(2),dp(2),dp(2));
  LinearLayout.LayoutParams paragraphParams=new LinearLayout.LayoutParams(-1,-2);
  // Keep Arabic paragraphs spacious; tighten Malay-only prose slightly.
  boolean containsArabic=value.codePoints().anyMatch(cp->cp>=0x0600&&cp<=0x06ff);
  paragraphParams.setMargins(0,dp(containsArabic?3:2),0,dp(containsArabic?3:2));body.addView(t,paragraphParams);
 }
 int[] readingSectionAt(EditText target,int cursor){
  String raw=target.getText().toString();
  java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?m)^---(BERKOTAK|MATAN|SYARAHAN|DALIL|TERJEMAHAN|KHULASAH|DOA|IKTIBAR|SYAFII|HANAFI|MALIKI|HANBALI|MUQARAN|TAMAT)---[ \\t]*$").matcher(raw);
  int start=-1,body=-1;
  while(m.find()){
   if(m.group(1).equals("TAMAT")){
    if(start>=0&&cursor>=start&&cursor<=m.end())return new int[]{start,body,m.start(),m.end()};
    start=-1;
   }else{start=m.start();body=m.end();if(body<raw.length()&&raw.charAt(body)=='\n')body++;}
  }
  return null;
 }
 void removeReadingSection(EditText target,int[] range){
  android.text.Editable e=target.getText();
  int end=range[3];if(end<e.length()&&e.charAt(end)=='\n')end++;
  e.delete(range[2],end);
  e.delete(range[0],range[1]);
  target.setSelection(Math.min(e.length(),range[0]));
  refreshEditorBoxes(e);target.requestLayout();target.invalidate();save();
 }
 boolean manageCurrentBox(){return manageCurrentBox(false);}
 boolean manageCurrentBox(boolean choose){
  if(editor==null)return false;
  final EditText target=editor;
  NoteBoxes.Document document=NoteBoxes.parse(target.getText().toString());
  int[] section=readingSectionAt(target,target.getSelectionStart());
  if(section!=null&&document.at(target.getSelectionStart())==null){
   new AlertDialog.Builder(this).setTitle("Pengurusan kotak").setItems(new String[]{"Buang Kotak"},(d,i)->{if(editor==target&&document.text.contentEquals(target.getText()))removeReadingSection(target,section);}).show();
   return true;
  }
  if(document.boxes.isEmpty())return false;
  if(choose){
   String[] labels=new String[document.boxes.size()];
   for(NoteBoxes.Box box:document.boxes)labels[box.index]=box.kind.label;
   new AlertDialog.Builder(this).setTitle("Pilih kotak untuk diurus").setItems(labels,(d,i)->{
    if(editor==target&&document.text.contentEquals(target.getText()))showBoxActions(target,document,document.boxes.get(i));
   }).show();
   return true;
  }
  NoteBoxes.Box box=document.at(target.getSelectionStart());
  if(box==null)return false;
  showBoxActions(target,document,box);
  return true;
 }
 void showBoxActions(EditText target,NoteBoxes.Document document,NoteBoxes.Box box){
  String[] actions={"Tukar jenis kotak","Buang Kotak","Gandakan kotak","Tambah kotak di atas","Tambah kotak di bawah"};
  new AlertDialog.Builder(this).setTitle(box.kind.label).setItems(actions,(d,choice)->{
   if(editor!=target||!document.text.contentEquals(target.getText()))return;
   if(choice==1){unwrapBox(target,box);return;}
   if(choice==2){
    android.text.SpannableStringBuilder duplicate=new android.text.SpannableStringBuilder();
    if(box.end>0&&document.text.charAt(box.end-1)!='\n')duplicate.append('\n');
    duplicate.append(target.getText(),box.start,box.end);
    if(!box.closed){
     if(duplicate.charAt(duplicate.length()-1)!='\n')duplicate.append('\n');
     duplicate.append(NoteBoxes.END);
    }
    if(duplicate.charAt(duplicate.length()-1)!='\n')duplicate.append('\n');
    target.getText().insert(box.end,duplicate);
    target.setSelection(Math.min(target.length(),box.end+duplicate.length()));
    return;
   }
   NoteBoxes.Kind[] kinds=box.quote?QUOTE_KINDS:NoteBoxes.Kind.values();
   String[] labels=new String[kinds.length];
   for(int i=0;i<kinds.length;i++)labels[i]=kinds[i].label;
   new AlertDialog.Builder(this).setTitle("Pilih jenis kotak").setItems(labels,(dialog,i)->{
    if(editor!=target||!document.text.contentEquals(target.getText()))return;
    if(choice==0){
     String opening=kinds[i].opening(box.quote);
     target.getText().replace(box.start,box.headEnd,opening);
     target.setSelection(Math.min(target.length(),box.bodyStart+opening.length()-(box.headEnd-box.start)));
    }else{
     int at=choice==3?box.start:box.end;
     insertBox(target,document,at,at,kinds[i],box.quote);
    }
   }).show();
  }).show();
 }
 void unwrapBox(EditText target,NoteBoxes.Box box){
  android.text.Editable text=target.getText();
  android.text.SpannableString content=new android.text.SpannableString(text.subSequence(box.bodyStart,box.bodyEnd));
  text.replace(box.start,box.end,content);
  target.setSelection(Math.min(target.length(),box.start+content.length()));
  refreshEditorBoxes(text);target.requestLayout();target.invalidate();
 }
 void showTextBoxPicker(){
  if(editor==null)return;
  final EditText target=editor;
  int first=target.getSelectionStart(),last=target.getSelectionEnd();
  int from=first<0||last<0?target.length():Math.min(first,last);
  int to=first<0||last<0?from:Math.max(first,last);
  NoteBoxes.Document document=NoteBoxes.parse(target.getText().toString());
  String[] tags={"MATAN","SYARAHAN","DALIL","TERJEMAHAN","KHULASAH","IKTIBAR","DOA"};
  String[] names={"Matan","Syarahan","Dalil","Terjemahan","Khulasah","Pengajaran & Iktibar","Doa"};
  java.util.ArrayList<String> labels=new java.util.ArrayList<>();
  for(NoteBoxes.Kind kind:QUOTE_KINDS)labels.add(kind.label);
  labels.add(NoteBoxes.Kind.HIKMAH.label);
  java.util.Collections.addAll(labels,names);
  labels.add("Mazhab");labels.add("Berkotak");
  final int[] section=readingSectionAt(target,from);
  if(section!=null||document.at(from)!=null)labels.add("Buang Kotak");
  java.util.function.IntConsumer chooseFormat=i->{
   if(editor!=target||!document.text.contentEquals(target.getText()))return;
   int base=QUOTE_KINDS.length+1;
   if(i<QUOTE_KINDS.length)insertBox(target,document,from,to,QUOTE_KINDS[i],true);
   else if(i==QUOTE_KINDS.length)insertBox(target,document,from,to,NoteBoxes.Kind.HIKMAH,false);
   else if(i<base+tags.length)insertReadingTag(tags[i-base]);
   else if(i==base+tags.length)new AlertDialog.Builder(this).setTitle("Mazhab").setItems(new String[]{"Syafi‘i","Hanafi","Maliki","Hanbali","Fiqh Muqaran"},(dd,j)->insertReadingTag(new String[]{"SYAFII","HANAFI","MALIKI","HANBALI","MUQARAN"}[j])).show();
   else if(i==base+tags.length+1)insertReadingTag("BERKOTAK");
   else if(section!=null&&document.at(from)==null)removeReadingSection(target,section);
   else {NoteBoxes.Box box=document.at(from);if(box!=null)unwrapBox(target,box);}
  };
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(16),dp(8),dp(16),dp(4));
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.addView(panel);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Format Kotak").setView(scroll).setNegativeButton("Batal",null).create();
  LinearLayout row=null;int count=0;
  for(int i=0;i<labels.size();i++){
   final int choice=i;String label=labels.get(i);boolean remove=label.equals("Buang Kotak");
   if(remove||count%2==0){row=new LinearLayout(this);row.setOrientation(0);panel.addView(row,new LinearLayout.LayoutParams(-1,-2));}
   TextView tile=text(label,13);tile.setGravity(Gravity.CENTER);tile.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);tile.setTextColor(remove?0xff59665e:0xff246447);tile.setPadding(dp(6),dp(5),dp(6),dp(5));tile.setMinHeight(dp(42));tile.setBackground(rounded(remove?0xfffafbf9:0xffedf4ef,0xffb6c8bc,8));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(48),1f);lp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(tile,lp);
   tile.setOnClickListener(v->{dialog.dismiss();chooseFormat.accept(choice);});
   if(!remove){count++;if(count%2==1&&(i+1==labels.size()||labels.get(i+1).equals("Buang Kotak"))){View spacer=new View(this);row.addView(spacer,new LinearLayout.LayoutParams(0,1,1f));}}
  }
  dialog.show();
 }
 void insertBox(EditText target,NoteBoxes.Document document,int from,int to,NoteBoxes.Kind kind,boolean quote){
  if(!document.canWrap(from,to)){
   Toast.makeText(this,"Pilih teks dalam kotak atau pilih kotak yang lengkap",Toast.LENGTH_SHORT).show();return;
  }
  android.text.Editable text=target.getText();
  String opening=(from==0||text.charAt(from-1)=='\n'?"":"\n")+kind.opening(quote)+"\n";
  android.text.SpannableStringBuilder block=new android.text.SpannableStringBuilder(opening);
  block.append(text,from,to);
  if(from==to&&quote)block.append("\n---\n\nSumber: ");
  if(block.charAt(block.length()-1)!='\n'||(from==to&&!quote))block.append('\n');
  block.append(NoteBoxes.END);
  if(to==text.length()||(text.charAt(to)!='\n'&&text.charAt(to)!='\r'))block.append('\n');
  text.replace(from,to,block);
  int cursor=from+opening.length();
  target.setSelection(Math.min(target.length(),cursor),Math.min(target.length(),cursor+to-from));
  refreshEditorBoxes(text);target.requestLayout();target.invalidate();
 }
 void showFontColorPicker(){
  if(editor==null)return;final EditText target=editor;
  final int a=Math.min(target.getSelectionStart(),target.getSelectionEnd()),b=Math.max(target.getSelectionStart(),target.getSelectionEnd());
  if(a<0||a==b){Toast.makeText(this,"Pilih teks dahulu",Toast.LENGTH_SHORT).show();return;}
  final int[] colors={0xff171717,0xffc62828,0xff1565c0,0xff087443,0xffb8860b,0xff7b1fa2,0xffe65100,0xff757575,0};
  new AlertDialog.Builder(this).setTitle("Warna tulisan").setItems(new String[]{"Hitam","Merah","Biru","Hijau","Emas","Ungu","Jingga","Kelabu","Warna asal"},(d,i)->{
   if(editor!=target||b>target.length())return;android.text.Editable e=target.getText();
   for(UserFontColorSpan span:e.getSpans(a,b,UserFontColorSpan.class)){int x=e.getSpanStart(span),y=e.getSpanEnd(span),color=span.getForegroundColor();if(x>=b||y<=a)continue;e.removeSpan(span);if(x<a)e.setSpan(new UserFontColorSpan(color),x,a,33);if(y>b)e.setSpan(new UserFontColorSpan(color),b,y,33);}
   if(colors[i]!=0)e.setSpan(new UserFontColorSpan(colors[i]),a,b,33);target.setSelection(a,b);save();
  }).show();
 }
 void showDividerPicker(){
  final String[] labels={"Bunga","Simpulan","Hiasan"};
  final String[] kinds={"FLOWER","GEOMETRIC","CLASSIC"};
  LinearLayout choices=new LinearLayout(this);choices.setOrientation(1);choices.setPadding(dp(16),dp(8),dp(16),dp(8));
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Pemisah Perenggan (Divider)").setView(choices).setNegativeButton("Batal",null).create();
  for(int i=0;i<kinds.length;i++){
   final String kind=kinds[i];LinearLayout item=new LinearLayout(this);item.setOrientation(1);
   TextView label=text(labels[i],14);label.setGravity(Gravity.CENTER);item.addView(label);
   item.addView(islamicOrnamentView(kind),new LinearLayout.LayoutParams(-1,dp(42)));
   choices.addView(item,new LinearLayout.LayoutParams(-1,-2));
   item.setOnClickListener(v->{dialog.dismiss();insertEditorText("\n---"+kind+"---\n");});
  }
  dialog.show();
 }
 void insertEditorText(String value){
  if(editor==null)return;
  int start=Math.max(0,editor.getSelectionStart());
  editor.getText().insert(start,value);
  editor.setSelection(start+value.length());
 }
 void wrapEditorSelection(String before,String after){
  if(editor==null)return;
  if(before.equals("**")&&after.equals("**")){applyLiveStyle(1);return;}
  if(before.equals("*")&&after.equals("*")){applyLiveStyle(2);return;}
  if(before.equals("<u>")&&after.equals("</u>")){applyLiveStyle(4);return;}
  int a=Math.max(0,Math.min(editor.getSelectionStart(),editor.getSelectionEnd()));
  int b=Math.max(0,Math.max(editor.getSelectionStart(),editor.getSelectionEnd()));
  String selectedText=editor.getText().subSequence(a,b).toString();
  editor.getText().replace(a,b,before+selectedText+after);
  editor.setSelection(a+before.length(),a+before.length()+selectedText.length());
 }
 void jumpEditorBoundary(boolean bottom,android.widget.OverScroller momentum){
  if(editor==null)return;
  final EditText target=editor;
  momentum.forceFinished(true);
  android.text.Layout layout=target.getLayout();if(layout==null)return;
  int viewport=Math.max(1,target.getHeight()-target.getTotalPaddingTop()-target.getTotalPaddingBottom());
  int end=bottom?Math.max(0,layout.getHeight()-viewport):0;
  int start=target.getScrollY();
  momentum.startScroll(0,start,0,end-start,350);
  target.postInvalidateOnAnimation();
 }
 void insertOriginalPageMarker(){
  if(editor==null)return;
  final EditText target=editor;final int cursor=Math.max(0,target.getSelectionStart());
  final EditText number=new EditText(this);number.setSingleLine(true);number.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);number.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(7)});number.setHint("Contoh: 25");
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Muka Surat Asal Kitab").setView(number).setNegativeButton("Batal",null).setPositiveButton("Masukkan",null).create();
  dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(w->{
   String n=number.getText().toString().trim();if(!n.matches("[0-9]{1,7}")||Long.parseLong(n)==0){number.setError("Masukkan nombor muka surat");return;}
   if(editor!=target){dialog.dismiss();return;}
   int at=Math.min(cursor,target.length());String marker=(at>0&&target.getText().charAt(at-1)!='\n'?"\n":"")+"---MSASAL:"+n+"---"+(at<target.length()&&target.getText().charAt(at)=='\n'?"":"\n");
   target.getText().insert(at,marker);target.setSelection(at+marker.length());save();dialog.dismiss();
  }));dialog.show();
 }
 class DinPhotoPreviewSpan extends android.text.style.ReplacementSpan {
  final String marker;
  android.graphics.Bitmap preview;
  boolean loaded=false;
  DinPhotoPreviewSpan(String marker){this.marker=marker;}
  void load(){
   if(loaded)return;loaded=true;
   try{
    String address=new String(android.util.Base64.decode(marker.substring(9),android.util.Base64.URL_SAFE),java.nio.charset.StandardCharsets.UTF_8);
    android.net.Uri uri=android.net.Uri.parse(address);
    if(!"content".equals(uri.getScheme()))return;
    android.graphics.BitmapFactory.Options opt=new android.graphics.BitmapFactory.Options();opt.inJustDecodeBounds=true;
    try(java.io.InputStream in=getContentResolver().openInputStream(uri)){android.graphics.BitmapFactory.decodeStream(in,null,opt);}
    if(opt.outWidth<=0||opt.outHeight<=0)return;
    opt.inSampleSize=1;while(Math.max(opt.outWidth,opt.outHeight)/opt.inSampleSize>320)opt.inSampleSize*=2;
    opt.inJustDecodeBounds=false;
    try(java.io.InputStream in=getContentResolver().openInputStream(uri)){preview=android.graphics.BitmapFactory.decodeStream(in,null,opt);}
   }catch(Exception ignored){}
  }
  @Override public int getSize(android.graphics.Paint p,CharSequence t,int a,int b,android.graphics.Paint.FontMetricsInt fm){
   if(fm!=null){fm.ascent=-dp(152);fm.top=fm.ascent;fm.descent=dp(8);fm.bottom=fm.descent;}return dp(190);
  }
  @Override public void draw(android.graphics.Canvas c,CharSequence t,int a,int b,float x,int top,int y,int bottom,android.graphics.Paint p){
   load();android.graphics.Paint q=new android.graphics.Paint(p);q.setAntiAlias(true);q.setFilterBitmap(true);q.setColor(0xffedf4eb);
   c.drawRoundRect(x,y-dp(150),x+dp(190),y+dp(5),dp(8),dp(8),q);
   if(preview!=null){float scale=Math.min(dp(178)/(float)preview.getWidth(),dp(127)/(float)preview.getHeight());float w=preview.getWidth()*scale,h=preview.getHeight()*scale;float left=x+(dp(190)-w)/2f;c.drawBitmap(preview,null,new android.graphics.RectF(left,y-dp(147),left+w,y-dp(147)+h),q);}
   q.setColor(0xff216e4e);q.setTypeface(android.graphics.Typeface.DEFAULT);q.setTextSize(dp(11));q.setTextAlign(android.graphics.Paint.Align.CENTER);
   c.drawText(preview==null?"Gambar tidak ditemui":"Tekan untuk besarkan",x+dp(95),y-dp(5),q);
  }
 }
 class OriginalPageSpan extends android.text.style.ReplacementSpan {
  final String label;OriginalPageSpan(String label){this.label=label;}
  android.graphics.Paint pagePaint(android.graphics.Paint p){android.graphics.Paint q=new android.graphics.Paint(p);q.setAntiAlias(true);q.setTextSize(dp(12));q.setTypeface(android.graphics.Typeface.DEFAULT);return q;}
  @Override public int getSize(android.graphics.Paint p,CharSequence t,int a,int b,android.graphics.Paint.FontMetricsInt fm){if(fm!=null){fm.ascent=-dp(19);fm.top=fm.ascent;fm.descent=dp(7);fm.bottom=fm.descent;}return (int)Math.ceil(pagePaint(p).measureText(label))+dp(20);}
  @Override public void draw(android.graphics.Canvas c,CharSequence t,int a,int b,float x,int top,int y,int bottom,android.graphics.Paint p){android.graphics.Paint q=pagePaint(p);float right=x+getSize(p,t,a,b,null);float upper=y-dp(15),lower=y+dp(5);q.setColor(0xffedf4eb);c.drawRoundRect(x,upper,right,lower,dp(8),dp(8),q);q.setColor(0xffc5ae76);q.setStyle(android.graphics.Paint.Style.STROKE);q.setStrokeWidth(dp(1)*0.7f);c.drawRoundRect(x,upper,right,lower,dp(8),dp(8),q);q.setStyle(android.graphics.Paint.Style.FILL);q.setColor(0xff216e4e);q.setTextAlign(android.graphics.Paint.Align.CENTER);c.drawText(label,(x+right)/2,y,q);}
 }
 void insertCurrentDateTime(int mode){
  if(editor==null)return;
  java.util.Date now=new java.util.Date();
  String pattern=mode==0?"dd/MM/yyyy":mode==1?"HH:mm":"dd/MM/yyyy HH:mm";
  java.text.SimpleDateFormat format=new java.text.SimpleDateFormat(pattern,java.util.Locale.getDefault());
  String value=format.format(now);
  int start=Math.max(0,editor.getSelectionStart());
  int end=Math.max(0,editor.getSelectionEnd());
  editor.getText().replace(Math.min(start,end),Math.max(start,end),value);
  save();
 }
 void saveHistoryVersion(){saveHistoryVersion(true);}
 boolean saveHistoryVersion(boolean notify){
  if(editor==null)return false;
  save();
  // An untouched new note has no persistent key or history to save.
  // Allow Selesai to return safely without falsely reporting a storage failure.
  if(selected==null)return true;
  try{
   org.json.JSONArray versions=new org.json.JSONArray(prefs.getString("history_"+selected,"[]"));
   org.json.JSONObject entry=new org.json.JSONObject();
   entry.put("time",System.currentTimeMillis());
   entry.put("source","manual");
   entry.put("title",titleEditor==null?"":titleEditor.getText().toString());
   entry.put("body",encodedEditorText());
   String category=categoryPicker==null||categoryPicker.getSelectedItem()==null?"Tanpa kategori":categoryPicker.getSelectedItem().toString();
   entry.put("category",category);
   if(versions.length()>0){
    org.json.JSONObject last=versions.getJSONObject(versions.length()-1);
    if(entry.getString("title").equals(last.optString("title"))&&entry.getString("body").equals(last.optString("body"))&&entry.getString("category").equals(last.optString("category"))){
     if(notify)Toast.makeText(this,"Versi ini sudah disimpan",Toast.LENGTH_SHORT).show();return true;
    }
   }
   org.json.JSONArray kept=new org.json.JSONArray();
   for(int i=Math.max(0,versions.length()-9);i<versions.length();i++)kept.put(versions.getJSONObject(i));
   kept.put(entry);
   if(!prefs.edit().putString("history_"+selected,kept.toString()).commit())
    throw new java.io.IOException("Gagal menyimpan sejarah");
   if(notify)Toast.makeText(this,"Versi disimpan dalam sejarah",Toast.LENGTH_SHORT).show();
   return true;
  }catch(Exception e){android.util.Log.e("DinNote","Sejarah gagal disimpan",e);if(notify)Toast.makeText(this,"Sejarah gagal disimpan: "+e.getMessage(),Toast.LENGTH_LONG).show();return false;}
 }
 void showHistoryVersions(){
  if(selected==null)return;
  try{
   org.json.JSONArray versions=new org.json.JSONArray(prefs.getString("history_"+selected,"[]"));
   if(versions.length()==0){
    new AlertDialog.Builder(this).setTitle("Sejarah suntingan").setMessage("Belum ada versi terdahulu. DinNote menyimpan sandaran automatik sebelum perubahan, dan anda juga boleh memilih Simpan versi.")
     .setPositiveButton("OK",null).show();return;
   }
   String[] labels=new String[versions.length()];
   for(int i=0;i<versions.length();i++){
    org.json.JSONObject item=versions.getJSONObject(versions.length()-1-i);
    labels[i]=(item.optString("source","manual").equals("auto")?"⏱ Automatik  ·  ":"✎ Disimpan  ·  ")+new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm",java.util.Locale.getDefault()).format(new java.util.Date(item.optLong("time",0)))+" — "+item.optString("title","Tanpa tajuk");
   }
   new AlertDialog.Builder(this).setTitle("Sejarah suntingan").setItems(labels,(d,index)->{
    try{
     org.json.JSONObject item=versions.getJSONObject(versions.length()-1-index);
     String oldBody=item.optString("body","");
     String snippet=oldBody.replaceAll("(?m)^---[A-Z][A-Z0-9_ -]*---\\s*$","").trim();
     if(snippet.length()>350)snippet=snippet.substring(0,350)+"…";
     String versionTime=new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm",java.util.Locale.getDefault()).format(new java.util.Date(item.optLong("time",0)));
     String versionType="auto".equals(item.optString("source","manual"))?"Automatik":"Disimpan";
     String preview="Jenis: "+versionType+"\nTarikh: "+versionTime+"\nTajuk: "+item.optString("title","Tanpa tajuk")+"\nKategori: "+item.optString("category","Tanpa kategori")+"\n\n"+(snippet.isEmpty()?"(Tiada kandungan)":snippet)+"\n\nMemulihkan versi ini akan menggantikan kandungan editor semasa. Versi semasa akan disandarkan terlebih dahulu.";
     new AlertDialog.Builder(this).setTitle("Pratonton versi terdahulu")
      .setMessage(preview)
      .setPositiveButton("Pulihkan",(a,b)->{
       if(editor==null||titleEditor==null)return;
       if(!saveHistoryVersion(false)){
        Toast.makeText(this,"Gagal menyimpan versi semasa; pemulihan dibatalkan",Toast.LENGTH_LONG).show();
        return;
       }
       titleEditor.setText(item.optString("title",""));
       editor.setText(item.optString("body",""));
       if(categoryPicker!=null){
        String category=item.optString("category","Tanpa kategori");
        int categoryPosition=-1;
        for(int i=0;i<categoryPicker.getCount();i++)
         if(category.equals(categoryPicker.getItemAtPosition(i).toString())){categoryPosition=i;break;}
        if(categoryPosition<0&&categoryPicker.getAdapter() instanceof android.widget.ArrayAdapter){
         @SuppressWarnings("unchecked") android.widget.ArrayAdapter<String> adapter=(android.widget.ArrayAdapter<String>)categoryPicker.getAdapter();
         adapter.add(category);
         categoryPosition=adapter.getPosition(category);
        }
        if(categoryPosition>=0)categoryPicker.setSelection(categoryPosition);
       }
       save();
       Toast.makeText(this,"Versi dipulihkan",Toast.LENGTH_SHORT).show();
      }).setNegativeButton("Batal",null).show();
    }catch(Exception e){Toast.makeText(this,"Gagal membaca versi",Toast.LENGTH_LONG).show();}
   }).setNegativeButton("Tutup",null).show();
  }catch(Exception e){Toast.makeText(this,"Sejarah tidak dapat dibuka",Toast.LENGTH_LONG).show();}
 }
 void persistEditorPosition(){
  if(restoringEditorCursor||editor==null||selected==null||editor.getSelectionEnd()<0)return;
  editorWork.removeCallbacks(writeEditorPosition);
  pendingCursorEditor=null;
  String key="edit_cursor_"+selected;
  int position=editor.getSelectionEnd();
  if(prefs.getInt(key,-1)!=position)prefs.edit().putInt(key,position).apply();
 }
 static class EditorSnapshot{
 final CharSequence value;final int start,end;
 EditorSnapshot(EditText e){value=new android.text.SpannableString(e.getText());start=e.getSelectionStart();end=e.getSelectionEnd();}
 void restore(EditText e){e.setText(value);e.setSelection(Math.max(0,Math.min(start,e.length())),Math.max(0,Math.min(end,e.length())));}
 }
 void revealEditorCursor(EditText active){
  if(active==null||active!=editor||active.hasSelection()||active.getLayout()==null||active.getHeight()<=0)return;
  int caret=active.getSelectionEnd();if(caret<0)return;
  active.bringPointIntoView(Math.min(caret,active.length()));
  android.text.Layout layout=active.getLayout();int line=layout.getLineForOffset(Math.min(caret,active.length()));
  int viewport=active.getHeight()-active.getTotalPaddingTop()-active.getTotalPaddingBottom();if(viewport<=0)return;
  int y=active.getScrollY(),top=layout.getLineTop(line),bottom=layout.getLineBottom(line);
  if(top<y)y=top;else if(bottom>y+viewport)y=bottom-viewport;
  y=Math.max(0,Math.min(y,Math.max(0,layout.getHeight()-viewport)));
  if(y!=active.getScrollY())active.scrollTo(active.getScrollX(),y);
 }
 private static final java.util.concurrent.ExecutorService autosaveFlush=java.util.concurrent.Executors.newSingleThreadExecutor();
 private static final long EDITOR_SAVE_IDLE_MS=160;
 private static final long EDITOR_SAVE_MAX_MS=650;
 private final Handler editorWork=new Handler(Looper.getMainLooper());
 private EditText pendingAutosaveEditor,pendingCursorEditor;
 private long autosaveStarted,editorRevision;
 private final Runnable writeEditorPosition=()->{
  EditText pending=pendingCursorEditor;pendingCursorEditor=null;
  if(pending!=null&&pending==editor)persistEditorPosition();
 };
 private final Runnable runEditorAutosave=()->{
  EditText pending=pendingAutosaveEditor;pendingAutosaveEditor=null;
  if(pending!=null&&pending==editor)save();
 };

 void scheduleEditorPosition(EditText active){
  if(restoringEditorCursor||selected==null||active!=editor)return;
  pendingCursorEditor=active;
  editorWork.removeCallbacks(writeEditorPosition);
  editorWork.postDelayed(writeEditorPosition,240);
 }

 void scheduleEditorSave(EditText active){
  if(active==null||active!=editor)return;
  long now=SystemClock.uptimeMillis();
  if(pendingAutosaveEditor!=active)autosaveStarted=now;
  pendingAutosaveEditor=active;
  editorRevision++;
  markEditorSaving();
  editorWork.removeCallbacks(runEditorAutosave);
  // Cap the wait as well as combining closely spaced edits.
  editorWork.postAtTime(runEditorAutosave,Math.min(now+EDITOR_SAVE_IDLE_MS,autosaveStarted+EDITOR_SAVE_MAX_MS));
 }

 private void markEditorSaving(){
  if(saveIndicator==null||"Menyimpan…".contentEquals(saveIndicator.getText()))return;
  saveIndicator.setText("Menyimpan…");
  saveIndicator.setTextColor(0xff68756c);
 }

 private void confirmEditorSave(long revision){
  final TextView indicator=saveIndicator;
  final EditText active=editor;
  if(indicator==null)return;
  markEditorSaving();
  final android.content.SharedPreferences store=prefs;
  autosaveFlush.execute(()->{
   boolean ok=store.edit().commit();
   runOnUiThread(()->{
    if(saveIndicator!=indicator||editor!=active||revision!=editorRevision)return;
    indicator.setText(ok?"✓ Disimpan":"⚠ Simpan gagal");
    indicator.setTextColor(ok?0xff246b43:0xffb64545);
   });
  });
 }
 void snapshotBeforeAutosave(String key,String oldBody,String oldTitle,String oldCategory){
  // Preserve the previous content once per editing window, never on every keystroke.
  try{
   if(oldBody.isEmpty()&&oldTitle.isEmpty())return;
   long now=System.currentTimeMillis();
   long last=prefs.getLong("auto_history_at_"+key,0L);
   if(last>0&&now-last<30L*60L*1000L)return;
   org.json.JSONArray versions=new org.json.JSONArray(prefs.getString("history_"+key,"[]"));
   if(versions.length()>0){
    org.json.JSONObject previous=versions.getJSONObject(versions.length()-1);
    if(oldBody.equals(previous.optString("body"))&&oldTitle.equals(previous.optString("title"))&&oldCategory.equals(previous.optString("category"))){
     prefs.edit().putLong("auto_history_at_"+key,now).apply();return;
    }
   }
   org.json.JSONObject entry=new org.json.JSONObject();
   entry.put("time",now);entry.put("title",oldTitle);entry.put("body",oldBody);entry.put("category",oldCategory);entry.put("source","auto");
   org.json.JSONArray kept=new org.json.JSONArray();
   for(int i=Math.max(0,versions.length()-9);i<versions.length();i++)kept.put(versions.getJSONObject(i));
   kept.put(entry);
   if(!prefs.edit().putString("history_"+key,kept.toString()).putLong("auto_history_at_"+key,now).commit())
    android.util.Log.w("DinNote","Gagal menyimpan sandaran automatik sebelum suntingan");
  }catch(Exception e){android.util.Log.e("DinNote","Sandaran sejarah automatik gagal",e);}
 }
 void save(){
  if(editor==null)return;
  editorWork.removeCallbacks(runEditorAutosave);
  pendingAutosaveEditor=null;
  long revision=++editorRevision;
  String value=encodedEditorText();
  String local=myNoteLocalText(selected);if(local==null&&sideEditors.containsKey(selected)){if(saveIndicator!=null)saveIndicator.setText("⚠ Simpan gagal");return;}if(local!=null){if(local.equals(value)||saveMyNoteLocal(selected,local,value)){persistEditorPosition();confirmEditorSave(revision);}else if(saveIndicator!=null)saveIndicator.setText("⚠ Simpan gagal");return;}
  if(isTafsirVerseKey(selected)){
   if(!value.equals(prefs.getString(selected,""))){String parent=tafsirParentKey(selected);prefs.edit().putString(selected,value).putLong("updated_"+parent,System.currentTimeMillis()).putString("last_edited_key",parent).apply();}
   persistEditorPosition();confirmEditorSave(revision);return;
  }
  String title=titleEditor==null?"":titleEditor.getText().toString();
  if(selected==null&&value.trim().isEmpty()&&title.trim().isEmpty()){
   if(saveIndicator!=null){saveIndicator.setText("✓ Disimpan");saveIndicator.setTextColor(0xff246b43);}
   return;
  }
  String category=categoryPicker==null||categoryPicker.getSelectedItem()==null?
   "Tanpa kategori":categoryPicker.getSelectedItem().toString();
  boolean isNew=selected==null;
  if(isNew)selected=(maktabah?"m_":"n_")+java.util.UUID.randomUUID().toString();
  boolean changed=isNew||!prefs.contains(selected)||
   !value.equals(prefs.getString(selected,""))||
   !title.equals(prefs.getString("title_"+selected,""))||
   !category.equals(prefs.getString("cat_"+selected,"Tanpa kategori"));
  if(changed){
   if(!isNew&&prefs.contains(selected))snapshotBeforeAutosave(selected,prefs.getString(selected,""),prefs.getString("title_"+selected,""),prefs.getString("cat_"+selected,"Tanpa kategori"));
   android.content.SharedPreferences.Editor saveChange=prefs.edit();
   if(!prefs.contains("created_"+selected))saveChange.putLong("created_"+selected,isNew?System.currentTimeMillis():prefs.getLong("updated_"+selected,0L));
   saveChange.putString(selected,value).putString("title_"+selected,title)
    .putString("cat_"+selected,category).putLong("updated_"+selected,System.currentTimeMillis())
    .putString("last_edited_key",selected).apply();
  }
  persistEditorPosition();
  confirmEditorSave(revision);
 }

 void seedSampleArticles(){
  // Only seed once per category; never overwrite user-created notes.
  String[] noteCats={"Nota Umum","Kuliah","Tazkirah","Catatan Peribadi","Senarai Semak"};
  String[] noteTitles={"Selamat datang ke DinNote","Rangka Kuliah: Adab Menuntut Ilmu","Tazkirah: Mensyukuri Nikmat","Catatan Harian","Senarai Semak Harian"};
  String[] noteBodies={
   "DinNote ialah ruang mencatat idea, ilmu dan perkara penting. Anda boleh mengubah atau memadam artikel contoh ini.",
   "Tajuk: Adab Menuntut Ilmu\\n1. Betulkan niat.\\n2. Hormati guru dan rakan.\\n3. Catat isi penting.\\n4. Amalkan ilmu yang dipelajari.",
   "Syukur bukan sekadar ucapan. Ia turut ditunjukkan dengan menggunakan nikmat pada perkara yang baik.\\nRenungan: Apakah satu nikmat yang patut saya syukuri hari ini?",
   "Tarikh: __________\\nPerkara penting hari ini:\\nPengajaran:\\nPerancangan esok:",
   "☐ Semak tugasan\\n☐ Baca dan ulang kaji\\n☐ Kemas kini nota\\n☐ Buat sandaran data"
  };
  for(int i=0;i<noteCats.length;i++)seedSample(false,noteCats[i],noteTitles[i],noteBodies[i]);
  String[] bookCats={
   "Kalimah Tayyibah","Kalimah Tayyibah › Zikir","Kalimah Tayyibah › Doa","Kalimah Tayyibah › Istighfar","Kalimah Tayyibah › Selawat",
   "Kalam Hikmah","Kalam Hikmah › Hikmah Ulama","Kalam Hikmah › Nasihat","Kalam Hikmah › Tazkiyah","Kalam Hikmah › Tasawuf",
   "Kitab-Kitab","Kitab-Kitab › Tafsir","Kitab-Kitab › Hadis","Kitab-Kitab › Tauhid","Kitab-Kitab › Fiqh","Kitab-Kitab › Tasawuf","Kitab-Kitab › Akhlak","Kitab-Kitab › Tajwid","Kitab-Kitab › Bahasa Arab"};
  String[] bookTitles={
   "Kalimah Tauhid","Zikir: Subhanallah","Doa Memohon Ilmu","Istighfar","Selawat ke Atas Nabi",
   "Hikmah: Nilai Masa","Hikmah Tentang Ilmu","Nasihat: Menjaga Lidah","Muhasabah Diri","Pengenalan Tazkiyah",
   "Panduan Membaca Kitab","Tafsir Surah al-Ikhlas","Hadis Tentang Niat","Tauhid: Allah Maha Esa","Fiqh: Kepentingan Bersuci",
   "Tasawuf: Ikhlas","Akhlak: Amanah","Tajwid: Mad Asli","Bahasa Arab: Isim, Fiil dan Harf"};
  String[] bookBodies={
   "لَا إِلَٰهَ إِلَّا اللَّهُ\\nTiada tuhan yang berhak disembah melainkan Allah.\\nRujukan: Maksud kalimah tauhid.",
   "سُبْحَانَ اللَّهِ\\nMaha Suci Allah.\\nZikir ringkas untuk mengingati Allah.",
   "رَبِّ زِدْنِي عِلْمًا\\nWahai Tuhanku, tambahkanlah ilmuku.\\nRujukan: Surah Taha, 20:114.",
   "أَسْتَغْفِرُ اللَّهَ\\nAku memohon keampunan daripada Allah.",
   "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ\\nYa Allah, limpahkanlah selawat kepada Muhammad.",
   "Masa ialah amanah. Susunlah waktu untuk ilmu, ibadah dan tanggungjawab.\\nNota renungan; bukan petikan khusus daripada kitab.",
   "Ilmu menjadi lebih bermanfaat apabila dipelajari dengan adab dan diamalkan.\\nNota renungan; bukan petikan khusus daripada ulama tertentu.",
   "Berfikir sebelum berkata membantu mengelakkan kata-kata yang menyakiti orang lain.\\nLatihan: Diam seketika sebelum menjawab ketika marah.",
   "Soalan muhasabah:\\n1. Apakah niat saya hari ini?\\n2. Apakah kesilapan yang perlu diperbaiki?\\n3. Apakah kebaikan yang boleh diteruskan?",
   "Tazkiyah al-nafs bermaksud usaha membersihkan jiwa daripada sifat tercela dan memupuk sifat terpuji. Antara latihannya ialah muhasabah, taubat dan ikhlas.",
   "Catat nama kitab, pengarang, bab, halaman dan sumber edisi. Bezakan petikan asal daripada ringkasan sendiri.",
   "قُلْ هُوَ اللَّهُ أَحَدٌ\\nKatakanlah: Dialah Allah Yang Maha Esa.\\nRujukan: Surah al-Ikhlas, 112:1. Ini terjemahan makna ringkas.",
   "إِنَّمَا الْأَعْمَالُ بِالنِّيَّاتِ\\nSesungguhnya amalan itu bergantung pada niat.\\nRujukan: Sahih al-Bukhari, hadis pertama; Sahih Muslim, hadis 1907.",
   "قُلْ هُوَ اللَّهُ أَحَدٌ\\nAllah Maha Esa.\\nRujukan: Surah al-Ikhlas, 112:1.",
   "Bersuci merupakan antara syarat sah solat. Pelajari cara berwuduk dan mengenali perkara yang membatalkannya melalui rujukan fiqh yang muktabar.",
   "Ikhlas ialah melakukan kebaikan kerana Allah, bukan semata-mata mengharapkan pujian manusia. Renungkan niat sebelum dan selepas beramal.",
   "Amanah bermaksud menjaga kepercayaan dan menunaikan tanggungjawab. Contohnya, memulangkan barang pinjaman dan menepati janji.",
   "Mad asli dibaca sepanjang dua harakat apabila terdapat huruf mad tanpa sebab tambahan seperti hamzah atau sukun. Contoh: قَالَ.",
   "Dalam nahu Arab, perkataan dibahagi kepada tiga: اِسْمٌ (kata nama), فِعْلٌ (kata kerja) dan حَرْفٌ (partikel)."
  };
  for(int i=0;i<bookCats.length;i++)seedSample(true,bookCats[i],bookTitles[i],bookBodies[i]);
  String[] extraTitles=new String[]{"Fiqh: Air Mutlak","Kuliah: Rukun Wuduk","Tazkirah: Solat","Catatan Pengajian","Semak Sebelum Solat","Makna Syahadah","Zikir Tahmid","Doa Kebaikan","Taubat","Selawat Ringkas","Hikmah Istiqamah","Adab Ilmu","Menjaga Lidah","Muhasabah","Sabar dan Syukur","Catatan Kitab","Tafsir al-Asr","Hadis Nasihat","Tauhid Qidam","Fiqh: Syarat Sah Solat","Tasawuf Muraqabah","Akhlak Jiran","Tajwid Nun Sakinah","Nahu Arab"};
  String[] extraBodies=new String[]{"Air mutlak boleh digunakan untuk bersuci, seperti air hujan dan air sungai. Ringkasan pengenalan fiqh Syafi‘i.","Rukun wuduk: niat, basuh muka, basuh tangan hingga siku, sapu sebahagian kepala, basuh kaki hingga buku lali dan tertib.","Menjaga solat lima waktu ialah kewajipan Muslim mukalaf.","Tajuk: ____\\nRujukan kitab: ____\\nCatatan: ____","☐ Masuk waktu\\n☐ Bersuci\\n☐ Menutup aurat\\n☐ Menghadap kiblat","أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ\\nAku bersaksi bahawa tiada tuhan yang berhak disembah melainkan Allah.","الْحَمْدُ لِلَّهِ\\nSegala puji bagi Allah.","رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ\\nRujukan: al-Baqarah 2:201.","Taubat menuntut meninggalkan dosa, menyesal dan berazam tidak mengulanginya.","اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ\\nYa Allah, limpahkanlah selawat kepada Muhammad.","Amalan kecil yang dilakukan berterusan membantu mendidik jiwa. Nota renungan.","Belajar dengan ikhlas, menghormati guru dan menyemak sumber ilmu.","Berfikir sebelum berkata dan elakkan menyakiti orang lain.","Renungkan kebaikan dan kesilapan hari ini serta niat untuk memperbaikinya.","Sabar ketika diuji dan syukur ketika menerima nikmat.","Catat judul, pengarang, jilid, halaman dan edisi bagi setiap petikan.","Surah al-Asr mengingatkan tentang iman, amal soleh, kebenaran dan kesabaran. Rujukan: al-Asr 103:1–3.","الدِّينُ النَّصِيحَةُ\\nAgama itu nasihat. Rujukan: Sahih Muslim, hadis 55.","Qidam bermaksud Allah tidak mempunyai permulaan.","Antara syarat sah solat ialah suci daripada hadas, bersih daripada najis, menutup aurat, masuk waktu dan menghadap kiblat.","Muraqabah ialah kesedaran bahawa Allah sentiasa mengetahui keadaan hamba-Nya.","Jangan mengganggu jiran, bantu ketika perlu dan pelihara pertuturan.","Hukum nun sakinah dan tanwin termasuk izhar, idgham, iqlab dan ikhfa.","الْعِلْمُ نَافِعٌ\\nIlmu itu bermanfaat. Contoh jumlah ismiyyah."};
  for(int i=0;i<extraTitles.length;i++){
   boolean book=i>=noteCats.length;
   String cat=book?bookCats[i-noteCats.length]:noteCats[i];
   String id=(book?"m_":"n_")+"sample_extra_"+Integer.toHexString(cat.hashCode());
   if(!prefs.contains(id)&&!prefs.getBoolean("deleted_"+id,false))prefs.edit().putString(id,extraBodies[i]).putString("title_"+id,extraTitles[i]).putString("cat_"+id,cat).apply();
  }
 }
 void seedSample(boolean book,String category,String title,String body){
  String id=(book?"m_":"n_")+"sample_"+Integer.toHexString(category.hashCode());
  if(prefs.contains(id)||prefs.getBoolean("deleted_"+id,false))return;
  prefs.edit().putString(id,body).putString("title_"+id,title).putString("cat_"+id,category).apply();
 }
 void seedDefaultCategories(){seedOne("categories_n",new String[]{"Nota Umum","Kuliah","Tazkirah","Catatan Peribadi","Senarai Semak"});seedOne("categories_m",new String[]{"Kalimah Tayyibah","Kalimah Tayyibah › Zikir","Kalimah Tayyibah › Doa","Kalimah Tayyibah › Istighfar","Kalimah Tayyibah › Selawat","Kalam Hikmah","Kalam Hikmah › Hikmah Ulama","Kalam Hikmah › Nasihat","Kalam Hikmah › Tazkiyah","Kalam Hikmah › Tasawuf","Kitab-Kitab","Kitab-Kitab › Tafsir","Kitab-Kitab › Hadis","Kitab-Kitab › Tauhid","Kitab-Kitab › Fiqh","Kitab-Kitab › Tasawuf","Kitab-Kitab › Akhlak","Kitab-Kitab › Tajwid","Kitab-Kitab › Bahasa Arab"});}
 void seedOne(String key,String[] defaults){if(prefs.contains(key))return;prefs.edit().putString(key,android.text.TextUtils.join("|",defaults)).apply();}
 ArrayList<String> categories(){String raw=prefs.getString(maktabah?"categories_m":"categories_n","");ArrayList<String> out=new ArrayList<>();for(String x:raw.split("\\|"))if(!x.trim().isEmpty())out.add(x.trim());return out;}
 void storeCategories(ArrayList<String> c){prefs.edit().putString(maktabah?"categories_m":"categories_n",android.text.TextUtils.join("|",c)).apply();}
 java.util.Map<String,Integer> boardPostingCounts(boolean books){
  java.util.Map<String,Integer> counts=new java.util.HashMap<>();
  java.util.Map<String,?> snapshot=prefs.getAll();
  for(String key:snapshot.keySet()){
   if(!key.startsWith(books?"m_":"n_")||!(snapshot.get(key) instanceof String)||prefs.getBoolean("deleted_"+key,false))continue;
   String category=prefs.getString("cat_"+key,"Tanpa kategori");
   counts.put(category,counts.getOrDefault(category,0)+1);
  }
  return counts;
 }
 void addBoardPostingCount(LinearLayout row,int count){
  TextView number=text(String.valueOf(count),12);number.setTextColor(0xff687b70);number.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);number.setPadding(dp(4),0,dp(8),0);number.setContentDescription(count+" posting");row.addView(number,new LinearLayout.LayoutParams(-2,dp(38)));
 }
 void rememberBoardScroll(ScrollView scroll,String key){
  final int saved=prefs.getInt(key,0);
  scroll.post(()->{scroll.scrollTo(0,saved);scroll.setOnScrollChangeListener((v,x,y,oldX,oldY)->prefs.edit().putInt(key,y).apply());});
 }
 void restoreBoardBranch(TextView arrow,LinearLayout nested,String key){
  nested.setTag("board_branch_children");
  arrow.setTag("board_branch_arrow");
  nested.setTag(0x7f0f00fe,key);
  boolean expanded=prefs.getBoolean(key,true);
  nested.setVisibility(expanded?View.VISIBLE:View.GONE);arrow.setText(expanded?"▾":"▸");
 }
 void saveBoardBranch(View nested,boolean expanded){
  Object key=nested.getTag(0x7f0f00fe);
  if(key instanceof String)prefs.edit().putBoolean((String)key,expanded).apply();
 }
 void setAllBoardBranches(View view,boolean expand){
  if(view instanceof TextView&&"board_branch_arrow".equals(view.getTag())){
   View parent=(View)view.getParent();
   if(parent instanceof android.view.ViewGroup){
    android.view.ViewGroup group=(android.view.ViewGroup)parent.getParent();
    int index=group.indexOfChild(parent);
    for(int i=index+1;i<group.getChildCount();i++){
     View child=group.getChildAt(i);
     if("board_branch_children".equals(child.getTag())){
      child.setVisibility(expand?View.VISIBLE:View.GONE);saveBoardBranch(child,expand);
      ((TextView)view).setText(expand?"▾":"▸");break;
     }
     if(child instanceof LinearLayout)break;
    }
   }
  }
  if(view instanceof android.view.ViewGroup){android.view.ViewGroup group=(android.view.ViewGroup)view;for(int i=0;i<group.getChildCount();i++)setAllBoardBranches(group.getChildAt(i),expand);}
 }
 void addBoardExpandControls(LinearLayout panel){
  LinearLayout controls=new LinearLayout(this);controls.setGravity(Gravity.END);panel.addView(controls);
  for(boolean expand:new boolean[]{true,false}){
   TextView action=dashboardText(expand?"▾ Kembang semua":"▸ Lipat semua",11,false);
   action.setTextColor(0xff216e4e);action.setGravity(Gravity.CENTER);action.setPadding(dp(2),dp(5),dp(2),dp(5));
   controls.addView(action,new LinearLayout.LayoutParams(0,-2,1));action.setOnClickListener(v->setAllBoardBranches(panel,expand));
  }
 }
 void showBoardSearch(boolean books){
  LinkedHashSet<String> nodes=new LinkedHashSet<>();
  for(String name:prefs.getString(books?"categories_m":"categories_n","").split("\\|")){ArrayList<String> chain=new ArrayList<>();for(String n=name.trim();!n.isEmpty();n=boardParent(n))chain.add(0,n);nodes.addAll(chain);}
  LinearLayout content=new LinearLayout(this);content.setOrientation(1);content.setPadding(dp(12),dp(6),dp(12),0);
  EditText field=new EditText(this);field.setSingleLine(true);field.setHint("Cari Board atau Sub-board");content.addView(field);
  android.widget.ListView results=new android.widget.ListView(this);content.addView(results,new LinearLayout.LayoutParams(-1,dp(280)));
  ArrayList<String> matches=new ArrayList<>();
  ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,matches);results.setAdapter(adapter);
  Runnable refresh=()->{matches.clear();String q=field.getText().toString().trim().toLowerCase(java.util.Locale.ROOT);for(String n:nodes)if(n.toLowerCase(java.util.Locale.ROOT).contains(q))matches.add(n);adapter.notifyDataSetChanged();};
  field.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int b,int c){refresh.run();}public void afterTextChanged(Editable e){}});
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Cari Board "+(books?"Maktabah":"Nota")).setView(content).setNegativeButton("Tutup",null).create();
  results.setOnItemClickListener((p,v,i,id)->{
   String target=matches.get(i);dialog.dismiss();sectionOpen=true;maktabah=books;categoryFilter=target;
   android.content.SharedPreferences.Editor changes=prefs.edit();changes.putString(books?"board_last_m":"board_last_n",target);
   for(String parent=boardParent(target);!parent.isEmpty();parent=boardParent(parent))changes.putBoolean("board_expand_"+(books?"m:":"n:")+parent,true);
   changes.apply();if(books)savedBooksScroll=0;else savedNotesScroll=0;notesPage();
   View row=root.findViewWithTag("board_row:"+(books?"m:":"n:")+target);
   if(row!=null)row.post(()->row.requestRectangleOnScreen(new android.graphics.Rect(0,0,row.getWidth(),row.getHeight()),true));
  });refresh.run();dialog.show();
 }
 void renderHomeBoards(LinearLayout outer,boolean books){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(2),dp(2),dp(2),dp(2));panel.setBackground(pageGlow(0xfffdfefe,0xffcbb77e,8));
  LinearLayout.LayoutParams boxParams=new LinearLayout.LayoutParams(-1,-2);boxParams.bottomMargin=dp(8);outer.addView(panel,boxParams);
  TextView heading=dashboardText(books?"▤  Maktabah":"✎  Nota",16,true);heading.setTextColor(0xff216e4e);heading.setPadding(dp(8),dp(7),dp(5),dp(7));heading.setBackground(rounded(0xffe3eee7,0xffdce7df,5));LinearLayout boardHeader=new LinearLayout(this);boardHeader.setGravity(Gravity.CENTER_VERTICAL);boardHeader.setBackground(rounded(0xffe3eee7,0xffdce7df,5));panel.addView(boardHeader);boardHeader.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
  TextView boardSearch=text("⌕",22);boardSearch.setGravity(Gravity.CENTER);boardSearch.setTextColor(0xff216e4e);boardSearch.setContentDescription("Cari Board "+(books?"Maktabah":"Nota"));boardHeader.addView(boardSearch,new LinearLayout.LayoutParams(dp(36),dp(38)));boardSearch.setOnClickListener(v->showBoardSearch(books));
  heading.setOnClickListener(v->openSection(books));
  addBoardExpandControls(panel);
  LinkedHashSet<String> nodes=new LinkedHashSet<>();
  for(String name:prefs.getString(books?"categories_m":"categories_n","").split("\\|")){ArrayList<String> chain=new ArrayList<>();for(String n=name.trim();!n.isEmpty();n=boardParent(n))chain.add(0,n);nodes.addAll(chain);}
  renderHomeBoardRows(panel,nodes,"",0,books,boardPostingCounts(books));
  TextView manage=dashboardText("+ Tambah / Urus Board",13,true);manage.setTextColor(0xff216e4e);manage.setPadding(dp(5),dp(8),dp(5),dp(8));panel.addView(manage);manage.setOnClickListener(v->{maktabah=books;manageCategories();});
 }
 void refreshBoardSelection(View view){
  Object tag=view.getTag();
  if(tag instanceof String&&((String)tag).startsWith("board_row:")){
   boolean active=sectionOpen&&tag.equals("board_row:"+(maktabah?"m:":"n:")+categoryFilter);
   view.setBackground(active?rounded(0xffe3eee7,0xffc9dfd0,5):null);
  }
  if(view instanceof android.view.ViewGroup){android.view.ViewGroup group=(android.view.ViewGroup)view;for(int i=0;i<group.getChildCount();i++)refreshBoardSelection(group.getChildAt(i));}
 }
 void renderHomeBoardRows(LinearLayout panel,LinkedHashSet<String> nodes,String parent,int depth,boolean books,java.util.Map<String,Integer> counts){
  for(String name:nodes){if(!boardParent(name).equals(parent))continue;
   LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(Math.min(depth,8)*14),0,0,0);panel.addView(row);
   boolean children=false;for(String n:nodes)if(boardParent(n).equals(name)){children=true;break;}
   TextView arrow=dashboardText(children?"▾":" ",15,true);arrow.setGravity(Gravity.CENTER);row.addView(arrow,new LinearLayout.LayoutParams(dp(24),dp(38)));
   TextView label=dashboardText((depth==0?"▣  ":"↳  ")+boardLeaf(name),14,depth==0);label.setTextColor(0xff365c48);label.setGravity(Gravity.CENTER_VERTICAL);row.addView(label,new LinearLayout.LayoutParams(0,dp(38),1));
   addBoardPostingCount(row,counts.getOrDefault(name,0));
   row.setTag("board_row:"+(books?"m:":"n:")+name);
   if(sectionOpen&&maktabah==books&&name.equals(categoryFilter))row.setBackground(rounded(0xffe3eee7,0xffc9dfd0,5));
   label.setOnClickListener(v->{sectionOpen=true;maktabah=books;categoryFilter=name;prefs.edit().putString(books?"board_last_m":"board_last_n",name).apply();if(books)savedBooksScroll=0;else savedNotesScroll=0;notesPage(true);});
   View rule=new View(this);rule.setBackgroundColor(0xffe5eae6);panel.addView(rule,new LinearLayout.LayoutParams(-1,dp(1)));
   if(children){LinearLayout nested=new LinearLayout(this);nested.setOrientation(1);restoreBoardBranch(arrow,nested,"board_expand_"+(books?"m:":"n:")+name);panel.addView(nested);renderHomeBoardRows(nested,nodes,name,depth+1,books,counts);arrow.setOnClickListener(v->{boolean show=nested.getVisibility()!=View.VISIBLE;nested.setVisibility(show?View.VISIBLE:View.GONE);saveBoardBranch(nested,show);arrow.setText(show?"▾":"▸");});}
  }
 }
 void styleBoardDropdown(Spinner spinner){
  android.graphics.drawable.GradientDrawable frame=pageGlow(0xfffcfdf9,0xffcbb77e,12);
  android.graphics.drawable.InsetDrawable inset=new android.graphics.drawable.InsetDrawable(frame,dp(3));
  spinner.setPopupBackgroundDrawable(inset);
 }
 ArrayAdapter<String> boardDropdownAdapter(ArrayList<String> names){
  return new ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,names){
   @Override public View getView(int position,View convertView,android.view.ViewGroup parent){
    TextView label=new TextView(MainActivity.this);
    label.setText(getItem(position));label.setTextSize(14);label.setTextColor(0xff365c48);
    label.setGravity(Gravity.CENTER_VERTICAL);label.setPadding(dp(8),dp(3),dp(4),dp(3));
    label.setMinHeight(dp(34));label.setMaxLines(1);label.setEllipsize(android.text.TextUtils.TruncateAt.END);
    return label;
   }
   @Override public View getDropDownView(int position,View convertView,android.view.ViewGroup parent){
    String name=getItem(position);if(name==null)name="";
    int depth=0;for(String node=boardParent(name);!node.isEmpty();node=boardParent(node))depth++;
    boolean top=depth==0;
    LinearLayout row=new LinearLayout(MainActivity.this);row.setPadding(dp(5),position==0?dp(5):0,dp(5),position==getCount()-1?dp(5):0);
    TextView label=new TextView(MainActivity.this);
    label.setText((top?"▣  ":"↳  ")+boardLeaf(name));label.setContentDescription(name);
    label.setTextSize(14);label.setGravity(Gravity.CENTER_VERTICAL);label.setMinHeight(dp(top?30:28));
    label.setPadding(dp(10+Math.min(depth,4)*12),dp(1),dp(8),dp(1));
    label.setTextColor(top?0xff216e4e:0xff34483e);
    if(top){label.setTypeface(null,android.graphics.Typeface.BOLD);label.setBackground(rounded(0xffeaf3ed,0xffdce9df,6));}
    row.addView(label,new LinearLayout.LayoutParams(-1,-2));return row;
   }
  };
 }
 String boardParent(String name){int i=Math.max(name.lastIndexOf(" / "),name.lastIndexOf(" › "));return i<0?"":name.substring(0,i);}
 String boardLeaf(String name){int i=Math.max(name.lastIndexOf(" / "),name.lastIndexOf(" › "));return i<0?name:name.substring(i+3);}
 void manageCategories(){
  ArrayList<String> all=categories();LinkedHashSet<String> nodes=new LinkedHashSet<>();
  for(String name:all){ArrayList<String> chain=new ArrayList<>();for(String n=name;!n.isEmpty();n=boardParent(n))chain.add(0,n);nodes.addAll(chain);}
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(3),dp(3),dp(3),dp(3));
  editor=null;titleEditor=null;categoryPicker=null;selected=null;sectionOpen=true;
  base("DinNote");root.setTag("board_management");
  LinearLayout tabs=new LinearLayout(this);tabs.setGravity(Gravity.CENTER_VERTICAL);tabs.setPadding(dp(8),dp(3),dp(8),dp(2));
  
  Button notes=new Button(this);notes.setText("Nota");styleBoardButton(notes,!maktabah);tabs.addView(notes,new LinearLayout.LayoutParams(0,dp(36),1));notes.setBackground(!maktabah?pageGlow(0xffdcefe4,0xffcbb77e,12):homeGlossy(0,12));notes.setEnabled(maktabah);notes.setOnClickListener(v->{maktabah=false;manageCategories();});
  Button books=new Button(this);books.setText("Maktabah");styleBoardButton(books,maktabah);tabs.addView(books,new LinearLayout.LayoutParams(0,dp(36),1));books.setBackground(maktabah?pageGlow(0xffdcefe4,0xffcbb77e,12):homeGlossy(0,12));books.setEnabled(!maktabah);books.setOnClickListener(v->{maktabah=true;manageCategories();});
  Button back=new Button(this);back.setText("›");styleBoardButton(back,false);tabs.addView(back,new LinearLayout.LayoutParams(dp(40),dp(36)));back.setBackground(homeGlossy(0,12));back.setContentDescription("Kembali ke senarai posting");back.setOnClickListener(v->openSection(maktabah));
  TextView heading=text("Board Tree",15);heading.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);heading.setTextColor(0xff216e4e);heading.setPadding(dp(9),0,dp(9),0);heading.setSingleLine(true);heading.setIncludeFontPadding(false);heading.setGravity(Gravity.CENTER);android.graphics.drawable.GradientDrawable headingFrame=new android.graphics.drawable.GradientDrawable();headingFrame.setColor(0xffeaf3ed);headingFrame.setCornerRadius(dp(6));headingFrame.setStroke(Math.max(1,Math.round(getResources().getDisplayMetrics().density*0.5f)),0xff9bbda9);heading.setBackground(headingFrame);
  LinearLayout boardTitle=new LinearLayout(this);boardTitle.setGravity(Gravity.CENTER_VERTICAL);boardTitle.setPadding(dp(4),dp(2),dp(8),dp(2));root.addView(boardTitle);boardTitle.addView(heading,new LinearLayout.LayoutParams(-2,dp(28)));View headingRule=new View(this){@Override protected void onDraw(android.graphics.Canvas c){super.onDraw(c);android.graphics.Paint p=new android.graphics.Paint(3);p.setStrokeWidth(Math.max(1f,getResources().getDisplayMetrics().density*0.5f));p.setColor(0xff9bbda9);float y=getHeight()/2f;float d=getResources().getDisplayMetrics().density*0.5f;c.drawLine(0,y-d,getWidth(),y-d,p);p.setColor(0xCCFFFFFF);c.drawLine(0,y+d,getWidth(),y+d,p);}};boardTitle.addView(headingRule,new LinearLayout.LayoutParams(0,dp(28),1));
  addBoardToolbarIcon(boardTitle,0,"Cari Board",()->showBoardSearch(maktabah));
  addBoardToolbarIcon(boardTitle,1,"Tambah Board",()->categoryDialog(null));
  addBoardToolbarIcon(boardTitle,2,"Lipat semua",()->setAllBoardBranches(panel,false));
  addBoardToolbarIcon(boardTitle,3,"Kembang semua",()->setAllBoardBranches(panel,true));
  ScrollView scroll=new ScrollView(this);scroll.addView(panel);scroll.setBackground(pageGlow(android.graphics.Color.TRANSPARENT,0xffcbb77e,12));scroll.setPadding(dp(2),dp(2),dp(2),dp(2));scroll.setClipToPadding(true);LinearLayout.LayoutParams frameParams=new LinearLayout.LayoutParams(-1,0,1);frameParams.setMargins(dp(3),dp(2),dp(3),dp(2));root.addView(scroll,frameParams);root.addView(tabs,new LinearLayout.LayoutParams(-1,-2));
  renderBoardRows(panel,null,nodes,"",0,boardPostingCounts(maktabah));
  rememberBoardScroll(scroll,maktabah?"board_scroll_manage_m":"board_scroll_manage_n");
 }
 void addBoardToolbarIcon(LinearLayout row,int kind,String label,Runnable action){
  View icon=new View(this){
   @Override protected void onDraw(android.graphics.Canvas c){
    super.onDraw(c);c.save();c.translate(getWidth()/2f,getHeight()/2f);float scale=dp(17)/20f;c.scale(scale,scale);
    android.graphics.Paint p=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);p.setColor(0xff216e4e);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(1.8f);p.setStrokeCap(android.graphics.Paint.Cap.ROUND);p.setStrokeJoin(android.graphics.Paint.Join.ROUND);
    if(kind==0){c.drawCircle(-2,-2,5.5f,p);c.drawLine(2,2,7,7,p);}
    else if(kind==1){c.drawLine(-6,0,6,0,p);c.drawLine(0,-6,0,6,p);}
    else {float y=kind==2?1:-1; c.drawLine(-5,3*y,0,-3*y,p);c.drawLine(0,-3*y,5,3*y,p);}
    c.restore();
   }
  };
  icon.setContentDescription(label);icon.setFocusable(true);icon.setBackground(homeGlossy(0,8));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(28),dp(28));lp.leftMargin=kind==0?0:dp(3);row.addView(icon,lp);applyTouchFeedback(icon);icon.setOnClickListener(v->action.run());
 }
 void appendOrderedBoardCategories(LinkedHashSet<String> nodes,java.util.Set<String> actual,String parent,ArrayList<String> ordered){
  for(String node:nodes)if(boardParent(node).equals(parent)){
   if(actual.contains(node))ordered.add(node);
   appendOrderedBoardCategories(nodes,actual,node,ordered);
  }
 }
 void moveBoardWithinLevel(String source,String target,boolean after){
  if(source.equals(target)||!boardParent(source).equals(boardParent(target)))return;
  ArrayList<String> original=categories();
  LinkedHashSet<String> nodes=new LinkedHashSet<>();
  for(String name:original){ArrayList<String> chain=new ArrayList<>();for(String n=name;!n.isEmpty();n=boardParent(n))chain.add(0,n);nodes.addAll(chain);}
  if(!nodes.contains(source)||!nodes.contains(target))return;
  LinkedHashSet<String> reordered=new LinkedHashSet<>();
  for(String node:nodes){
   if(node.equals(source))continue;
   if(node.equals(target)&&!after)reordered.add(source);
   reordered.add(node);
   if(node.equals(target)&&after)reordered.add(source);
  }
  ArrayList<String> ordered=new ArrayList<>();
  appendOrderedBoardCategories(reordered,new LinkedHashSet<>(original),"",ordered);
  if(ordered.size()!=original.size()||!new LinkedHashSet<>(ordered).equals(new LinkedHashSet<>(original)))return;
  storeCategories(ordered);manageCategories();
 }
 void renderBoardRows(LinearLayout panel,AlertDialog dialog,LinkedHashSet<String> nodes,String parent,int depth,java.util.Map<String,Integer> counts){
  for(String name:nodes){if(!boardParent(name).equals(parent))continue;
   LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(Math.min(depth,8)*14),0,dp(3),0);row.setBackground(homeInsetSurface(0xffffffff,0xffffffff,0xffe0e7e2,7));panel.addView(row);
   boolean children=false;for(String n:nodes)if(boardParent(n).equals(name)){children=true;break;}
   final boolean hasChildren=children;
   TextView arrow=text(children?"▾":"",15);arrow.setGravity(Gravity.CENTER);arrow.setPadding(0,0,0,0);arrow.setIncludeFontPadding(false);arrow.setTextColor(0xff216e4e);row.addView(arrow,new LinearLayout.LayoutParams(dp(28),dp(32)));TextView label=text((depth==0?"▣  ":"↳  ")+boardLeaf(name),15);label.setTextColor(0xff216e4e);label.setMinHeight(dp(32));label.setPadding(dp(3),0,dp(3),0);label.setIncludeFontPadding(false);label.setGravity(Gravity.CENTER_VERTICAL);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
   addBoardPostingCount(row,counts.getOrDefault(name,0));View countView=row.getChildAt(row.getChildCount()-1);countView.getLayoutParams().height=dp(32);
   TextView grip=text("≡",18);grip.setGravity(Gravity.CENTER);grip.setPadding(0,0,0,0);grip.setIncludeFontPadding(false);grip.setTextColor(0xff687b70);grip.setContentDescription("Tekan lama untuk susun "+boardLeaf(name));row.addView(grip,new LinearLayout.LayoutParams(dp(28),dp(32)));
   grip.setOnLongClickListener(v->v.startDragAndDrop(android.content.ClipData.newPlainText("board",name),new View.DragShadowBuilder(row),name,0));
   row.setOnDragListener((v,event)->{
    Object local=event.getLocalState();
    if(!(local instanceof String)||local.equals(name)||!boardParent((String)local).equals(parent))return false;
    switch(event.getAction()){
     case android.view.DragEvent.ACTION_DRAG_STARTED:return true;
     case android.view.DragEvent.ACTION_DRAG_ENTERED:v.setBackground(rounded(0xffe3eee7,0xff216e4e,7));return true;
     case android.view.DragEvent.ACTION_DRAG_EXITED:
     case android.view.DragEvent.ACTION_DRAG_ENDED:v.setBackground(rounded(0xfffdfefe,0xffe0e7e2,7));return true;
     case android.view.DragEvent.ACTION_DROP:moveBoardWithinLevel((String)local,name,event.getY()>v.getHeight()/2f);return true;
     default:return true;
    }
   });
   Button more=new Button(this);more.setText("⋮");styleBoardButton(more,false);row.addView(more,new LinearLayout.LayoutParams(dp(38),dp(32)));
   more.setOnClickListener(v->{if(dialog!=null)dialog.dismiss();new AlertDialog.Builder(this).setTitle(name).setItems(new String[]{"Tambah Sub-board","Pindah Board","Urus kategori"},(d,w)->{if(w==0)addBoardChild(name);else if(w==1)chooseBoardDestination(name);else categoryActions(name);}).setNegativeButton("Batal",null).show();});
   LinearLayout nested=new LinearLayout(this);nested.setOrientation(1);panel.addView(nested);
   label.setOnClickListener(v->{if(dialog!=null)dialog.dismiss();sectionOpen=true;categoryFilter=name;prefs.edit().putString(maktabah?"board_last_m":"board_last_n",name).apply();if(maktabah)savedBooksScroll=0;else savedNotesScroll=0;notesPage();});
   if(hasChildren){restoreBoardBranch(arrow,nested,"board_expand_"+(maktabah?"m:":"n:")+name);renderBoardRows(nested,dialog,nodes,name,depth+1,counts);arrow.setContentDescription("Kembang atau lipat "+boardLeaf(name));arrow.setOnClickListener(v->{boolean show=nested.getVisibility()!=View.VISIBLE;nested.setVisibility(show?View.VISIBLE:View.GONE);saveBoardBranch(nested,show);arrow.setText(show?"▾":"▸");});}
  }
 }
 void styleBoardButton(Button button,boolean active){button.setAllCaps(false);button.setMinHeight(0);button.setMinimumHeight(0);button.setMinWidth(0);button.setMinimumWidth(0);button.setIncludeFontPadding(false);button.setTextColor(0xff216e4e);button.setTextSize(14);button.setElevation(0);button.setStateListAnimator(null);button.setBackground(rounded(active?0xffe3eee7:0xfff8faf8,0xffd4dfd7,8));button.setPadding(dp(6),0,dp(6),0);}
 void addBookSubcategory(){manageCategories();}
 boolean isBoardBelow(String name,String parent){
  return name.startsWith(parent+" / ")||name.startsWith(parent+" › ");
 }
 void chooseBoardDestination(String source){
  ArrayList<String> destinations=new ArrayList<>();destinations.add("");
  LinkedHashSet<String> nodes=new LinkedHashSet<>();
  for(String name:categories()){ArrayList<String> chain=new ArrayList<>();for(String n=name;!n.isEmpty();n=boardParent(n))chain.add(0,n);nodes.addAll(chain);}
  for(String node:nodes)if(!node.equals(source)&&!isBoardBelow(node,source))destinations.add(node);
  String[] labels=new String[destinations.size()];
  for(int i=0;i<labels.length;i++)labels[i]=i==0?"Peringkat utama":destinations.get(i);
  new AlertDialog.Builder(this).setTitle("Pindah "+boardLeaf(source)+" ke").setItems(labels,(d,w)->{
   String target=destinations.get(w);
   new AlertDialog.Builder(this).setMessage("Pindah Board bersama semua posting dan Sub-board ke "+labels[w]+"?").setPositiveButton("Pindah",(a,b)->moveBoardToParent(source,target)).setNegativeButton("Batal",null).show();
  }).setNegativeButton("Batal",null).show();
 }
 void moveBoardToParent(String source,String parent){
  if(source.equals(parent)||isBoardBelow(parent,source)||boardParent(source).equals(parent))return;
  String target=parent.isEmpty()?boardLeaf(source):parent+" / "+boardLeaf(source);
  ArrayList<String> original=categories(),updated=new ArrayList<>();
  LinkedHashSet<String> existing=new LinkedHashSet<>();
  for(String cat:original)for(String n=cat;!n.isEmpty();n=boardParent(n))existing.add(n);
  for(String n:existing)if(!n.equals(source)&&!isBoardBelow(n,source)&&boardParent(n).equals(parent)&&boardLeaf(n).equals(boardLeaf(source))){
   Toast.makeText(this,"Nama Board sudah wujud",Toast.LENGTH_LONG).show();return;
  }
  for(String cat:original){
   String next=cat.equals(source)?target:isBoardBelow(cat,source)?target+cat.substring(source.length()):cat;
   if(updated.contains(next)){Toast.makeText(this,"Nama Board bertindih",Toast.LENGTH_LONG).show();return;}
   updated.add(next);
  }
  android.content.SharedPreferences.Editor changes=prefs.edit();
  String prefix=maktabah?"m_":"n_";
  for(String key:prefs.getAll().keySet())if(key.startsWith(prefix)&&prefs.getAll().get(key) instanceof String){
   String cat=prefs.getString("cat_"+key,"");
   if(cat.equals(source)||isBoardBelow(cat,source))changes.putString("cat_"+key,target+cat.substring(source.length()));
  }
  String lastKey=maktabah?"board_last_m":"board_last_n";
  String last=prefs.getString(lastKey,"Semua");
  if(last.equals(source)||isBoardBelow(last,source))changes.putString(lastKey,target+last.substring(source.length()));
  String statePrefix="board_expand_"+(maktabah?"m:":"n:");
  for(String key:prefs.getAll().keySet())if(key.startsWith(statePrefix)){
   String cat=key.substring(statePrefix.length());
   if(cat.equals(source)||isBoardBelow(cat,source)){changes.putBoolean(statePrefix+target+cat.substring(source.length()),prefs.getBoolean(key,true));changes.remove(key);}
  }
  changes.putString(maktabah?"categories_m":"categories_n",android.text.TextUtils.join("|",updated));
  if(!changes.commit()){Toast.makeText(this,"Gagal menyimpan pemindahan",Toast.LENGTH_LONG).show();return;}
  if(categoryFilter.equals(source)||isBoardBelow(categoryFilter,source))categoryFilter=target+categoryFilter.substring(source.length());
  manageCategories();
 }
 void addBoardChild(String parent){
  EditText field=new EditText(this);field.setSingleLine(true);field.setHint("Nama Sub-board");
  new AlertDialog.Builder(this).setTitle("Sub-board dalam "+parent).setView(field).setPositiveButton("Simpan",(d,w)->{
   String child=field.getText().toString().trim().replace("|","").replace("/","").trim();
   if(child.isEmpty()||child.equals("Semua")||child.equals("Tanpa kategori"))return;
   ArrayList<String> all=categories();String full=parent+" / "+child;
   if(!all.contains(parent))all.add(parent);
   if(!all.contains(full)){all.add(full);storeCategories(all);}
   categoryFilter="Semua";openSection(maktabah);manageCategories();
  }).setNegativeButton("Batal",null).show();
 }
 void categoryActions(String old){new AlertDialog.Builder(this).setTitle(old).setItems(new String[]{"Ubah nama","Padam kategori"},(d,which)->{if(which==0)categoryDialog(old);else new AlertDialog.Builder(this).setMessage("Padam kategori? Nota tidak akan dipadam.").setPositiveButton("Padam",(a,b)->{ArrayList<String> c=categories();c.remove(old);storeCategories(c);for(String k:prefs.getAll().keySet())if(k.startsWith(maktabah?"m_":"n_")&&old.equals(prefs.getString("cat_"+k,"")))prefs.edit().putString("cat_"+k,"Tanpa kategori").apply();categoryFilter="Semua";openSection(maktabah);}).setNegativeButton("Batal",null).show();}).show();}
 void categoryDialog(String old){
  EditText field=new EditText(this);field.setSingleLine(true);
  field.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
  field.setHint("Nama kategori");if(old!=null)field.setText(old);
  new AlertDialog.Builder(this).setTitle(old==null?"Kategori baharu":"Ubah nama kategori")
   .setView(field).setPositiveButton("Simpan",(d,w)->{
    String name=field.getText().toString().trim().replace("|","");
    if(name.isEmpty()||name.equals("Semua")||name.equals("Tanpa kategori"))return;
    ArrayList<String> c=categories();
    if(c.contains(name)&&!name.equals(old))return;
    if(old!=null&&!old.equals(name)){
     ArrayList<String> updated=new ArrayList<>();
     for(String cat:c){
      String next=cat.equals(old)?name:((cat.startsWith(old+" / ")||cat.startsWith(old+" › "))?name+cat.substring(old.length()):cat);
      if(updated.contains(next)){Toast.makeText(this,"Nama kategori bertindih",Toast.LENGTH_LONG).show();return;}
      updated.add(next);
     }
     c=updated;
     android.content.SharedPreferences.Editor changes=prefs.edit();
     for(String k:prefs.getAll().keySet()){
      if(!k.startsWith(maktabah?"m_":"n_"))continue;
      String cat=prefs.getString("cat_"+k,"");
      if(cat.equals(old))changes.putString("cat_"+k,name);
      else if((cat.startsWith(old+" / ")||cat.startsWith(old+" › ")))changes.putString("cat_"+k,name+cat.substring(old.length()));
     }
     if(!changes.commit()){Toast.makeText(this,"Gagal mengemas kini kategori",Toast.LENGTH_LONG).show();return;}
    }else if(old==null)c.add(name);
    storeCategories(c);categoryFilter="Semua";if("board_management".equals(root.getTag()))manageCategories();else openSection(maktabah);
   }).setNegativeButton("Batal",null).show();
 }

 private static final int BACKUP_MAX_BYTES=200*1024*1024;
 // One-time conversion of legacy standalone heading markers. Never rewrite inline hashes,
 // rich-text color attributes, internal template markers, or existing double hashes.
 static final java.util.regex.Pattern LEGACY_HASH_HEADING=java.util.regex.Pattern.compile("(?m)^([ \\t]*(?:<(?:b|i|u|fsize=\\d+|color=#[0-9A-Fa-f]{6}|align=\\d+)>)*[ \\t]*)#(?!#)(?=[ \\t]*[^#\\r\\n \\t])");
 String migrateLegacyHashText(String value){
  return LEGACY_HASH_HEADING.matcher(value).replaceAll("$1##");
 }
 String migrateLegacyHashArray(String value,String[] fields) throws org.json.JSONException {
  org.json.JSONArray entries=new org.json.JSONArray(value);boolean changed=false;
  for(int i=0;i<entries.length();i++){
   org.json.JSONObject item=entries.optJSONObject(i);if(item==null)continue;
   for(String field:fields){Object old=item.opt(field);if(!(old instanceof String))continue;
    String next=migrateLegacyHashText((String)old);
    if(!next.equals(old)){item.put(field,next);changed=true;}
   }
  }
  return changed?entries.toString():value;
 }
 boolean migrateLegacyHashHeadings(){
  final String flag="double_hash_heading_migration_v1";
  if(prefs.getBoolean(flag,false))return true;
  java.util.Map<String,?> original=prefs.getAll();
  java.util.Map<String,Object> updated=new java.util.HashMap<>(original);
  int changed=0;
  try{
   for(java.util.Map.Entry<String,?> entry:original.entrySet()){
    String key=entry.getKey();if(!(entry.getValue() instanceof String))continue;
    String old=(String)entry.getValue();if(old.indexOf('#')<0)continue;
    String next=old;
    if(key.startsWith("m_")&&"matan-v1".equals(original.get("book_template_"+key))){
     next=migrateLegacyHashArray(old,new String[]{"arabic","translation","syarah","syarah_arab","notes","scroll_main","scroll_detail"});
    }else if(key.startsWith("n_")||key.startsWith("m_")||key.startsWith("tafsir_verse_")||key.startsWith("lecture_template_body_")||key.equals("lecture_original_body")){
     next=migrateLegacyHashText(old);
    }else if(key.startsWith("smart_collection_")&&original.containsKey("smart_collection_name_"+key.substring("smart_collection_".length()))){
     next=migrateLegacyHashArray(old,new String[]{"text"});
    }else if(key.startsWith("history_n_")||key.startsWith("history_m_")||key.startsWith("history_tafsir_verse_")){
     next=migrateLegacyHashArray(old,new String[]{"body"});
    }
    if(!old.equals(next)){updated.put(key,next);changed++;}
   }
   if(changed==0){
    if(!prefs.edit().putBoolean(flag,true).commit())throw new java.io.IOException("Penanda migrasi gagal disimpan");
    return true;
   }
   // Persist a verified, full pre-migration recovery file before changing any preference.
   java.io.File recovery=createPreRestoreRecovery(original);
   beginRestoreJournal(recovery,original);
   updated.put(flag,true);
   writeVerifiedPreferences(updated);
   clearRestoreJournal();
   Toast.makeText(this,"Migrasi # ke ## selesai: "+changed+" rekod. Sandaran asal tersedia di Recovery Center.",Toast.LENGTH_LONG).show();
   return true;
  }catch(Exception failure){
   android.util.Log.e("DinNote","Legacy hash migration failed",failure);
   if(restoreJournal().exists()&&!recoverInterruptedRestore())return false;
   // Do not continue editing unmigrated content: retry after freeing storage or exit.
   LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(24),dp(36),dp(24),dp(24));
   root=panel;setContentView(panel);
   panel.addView(text("Migrasi tajuk belum selesai",20));
   panel.addView(text("Data asal dikekalkan. Jangan padam data aplikasi. Pastikan storan mencukupi, kemudian cuba semula.",15));
   Button retry=new Button(this);retry.setText("Cuba semula");panel.addView(retry);retry.setOnClickListener(v->recreate());
   Button exit=new Button(this);exit.setText("Keluar");panel.addView(exit);exit.setOnClickListener(v->finish());
   return false;
  }
 }
 String backupJsonValue(Object value)throws org.json.JSONException{
  if(value==null||value==org.json.JSONObject.NULL)return "null";
  if(value instanceof String)return org.json.JSONObject.quote((String)value);
  if(value instanceof Number)return org.json.JSONObject.numberToString((Number)value);
  if(value instanceof Boolean)return value.toString();
  throw new org.json.JSONException("Jenis nilai sandaran tidak disokong");
 }
 String backupDigest(org.json.JSONObject values) throws Exception{
  java.util.ArrayList<String> keys=new java.util.ArrayList<>();
  java.util.Iterator<String> iterator=values.keys();
  while(iterator.hasNext())keys.add(iterator.next());
  java.util.Collections.sort(keys);
  java.security.MessageDigest digest=java.security.MessageDigest.getInstance("SHA-256");
  for(String key:keys){org.json.JSONArray pair=new org.json.JSONArray();pair.put(key);pair.put(values.get(key));digest.update(pair.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));digest.update((byte)';');}
  StringBuilder hex=new StringBuilder();for(byte b:digest.digest())hex.append(String.format(java.util.Locale.ROOT,"%02x",b&0xff));return hex.toString();
 }
 String sha256Hex(String value) throws java.security.NoSuchAlgorithmException{
  byte[] digest=java.security.MessageDigest.getInstance("SHA-256").digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
  StringBuilder result=new StringBuilder();
  for(byte b:digest)result.append(String.format(java.util.Locale.ROOT,"%02x",b&0xff));
  return result.toString();
 }
 void startBackup(){
  save();
  if(editor!=null&&selected==null&&editor.getText().length()>0){
   Toast.makeText(this,"Sila simpan nota dahulu sebelum membuat sandaran",Toast.LENGTH_LONG).show();
   return;
  }
  // Flush pending asynchronous preference writes before reading a consistent backup snapshot.
  if(!prefs.edit().commit()){
   Toast.makeText(this,"Backup dibatalkan: gagal menyimpan data terkini",Toast.LENGTH_LONG).show();
   return;
  }
  Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT);
  intent.addCategory(Intent.CATEGORY_OPENABLE);
  intent.setType("application/json");
  intent.putExtra(Intent.EXTRA_TITLE,"DinNote-backup.json");
  startActivityForResult(intent,BACKUP_CREATE);
 }
 void receiveBookShare(){
  Intent incoming=getIntent();
  if(incoming==null||!Intent.ACTION_SEND.equals(incoming.getAction()))return;
  CharSequence shared=incoming.getCharSequenceExtra(Intent.EXTRA_TEXT);
  String subject=incoming.getStringExtra(Intent.EXTRA_SUBJECT);
  incoming.setAction(Intent.ACTION_MAIN);incoming.removeExtra(Intent.EXTRA_TEXT);
  if(shared!=null)showSharedBookImport(shared.toString(),subject);
 }
 void showSharedBookImport(String content,String subject){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(16),dp(8),dp(16),dp(8));
  EditText title=new EditText(this);title.setSingleLine(true);title.setHint("Nama kitab");if(subject!=null)title.setText(subject);panel.addView(title);
  EditText source=new EditText(this);source.setSingleLine(true);source.setHint("Sumber / URL / jilid / halaman");panel.addView(source);
  EditText body=new EditText(this);body.setHint("Tampal teks kitab daripada Syamilah");body.setGravity(Gravity.TOP);body.setMinLines(5);body.setMaxLines(9);body.setText(content);panel.addView(body);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Import teks kitab").setView(panel).setNegativeButton("Batal",null).setPositiveButton("Simpan",null).create();
  dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(w->{
   String value=body.getText().toString().trim(),name=title.getText().toString().trim(),ref=source.getText().toString().trim();
   if(name.isEmpty()){title.setError("Masukkan nama kitab");return;}
   if(value.isEmpty()||value.length()>500000||value.matches("https?://\\\\S+")){body.setError("Masukkan teks kitab, bukan pautan sahaja (maksimum 500,000 aksara)");return;}
   String key="m_"+java.util.UUID.randomUUID().toString();
   if(!ref.isEmpty())value+="\n\nSumber: "+ref;
   boolean ok=prefs.edit().putString(key,value).putString("title_"+key,name).putString("cat_"+key,"Tanpa kategori").putLong("created_"+key,System.currentTimeMillis()).putLong("updated_"+key,System.currentTimeMillis()).commit();
   if(ok){dialog.dismiss();openSection(true);}else Toast.makeText(this,"Simpan gagal",Toast.LENGTH_LONG).show();
  }));dialog.show();
 }
 ArrayList<String> managedBooks(){
  ArrayList<String> books=new ArrayList<>();java.util.Map<String,?> snapshot=prefs.getAll();
  for(String k:snapshot.keySet())if(k.startsWith("m_")&&snapshot.get(k) instanceof String&&!prefs.getBoolean("deleted_"+k,false))books.add(k);
  java.util.Collections.sort(books,(a,b)->{int rank=Integer.compare(prefs.getInt("book_rank_"+a,Integer.MAX_VALUE),prefs.getInt("book_rank_"+b,Integer.MAX_VALUE));return rank!=0?rank:prefs.getString("title_"+a,"").compareToIgnoreCase(prefs.getString("title_"+b,""));});return books;
 }
 void showBookManagement(){
  ArrayList<String> books=managedBooks();String[] names=new String[books.size()];for(int i=0;i<names.length;i++)names[i]=prefs.getString("title_"+books.get(i),"Tanpa tajuk");
  new AlertDialog.Builder(this).setTitle("Urus kitab & tag").setItems(names,(dg,i)->editBookDetails(books.get(i))).setNeutralButton("Cari tag",(dg,w)->searchBookTags()).setNegativeButton("Tutup",null).show();
 }
 void editBookDetails(String key){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(16),dp(8),dp(16),dp(8));
  String[] fields={"Pengarang","Edisi / penerbit","Jilid / rujukan","Tag (pisahkan dengan koma)"};
  String[] prefixes={"book_author_","book_edition_","book_reference_","book_tags_"};
  EditText[] inputs=new EditText[fields.length];for(int i=0;i<fields.length;i++){inputs[i]=new EditText(this);inputs[i].setSingleLine(true);inputs[i].setHint(fields[i]);inputs[i].setText(prefs.getString(prefixes[i]+key,""));panel.addView(inputs[i]);}
  int words=0;boolean inWord=false;String source=selectedReadingText(key,0);for(int i=0;i<source.length();i++){boolean letter=Character.isLetterOrDigit(source.charAt(i));if(letter&&!inWord)words++;if(letter)inWord=true;else if(Character.getType(source.charAt(i))!=Character.NON_SPACING_MARK)inWord=false;}
  panel.addView(text("Anggaran bacaan: "+Math.max(1,(words+119)/120)+" minit (120 perkataan/minit)",13));
  new AlertDialog.Builder(this).setTitle(prefs.getString("title_"+key,"Kitab")).setView(panel).setPositiveButton("Simpan",(dg,w)->{android.content.SharedPreferences.Editor tx=prefs.edit();for(int i=0;i<inputs.length;i++)tx.putString(prefixes[i]+key,inputs[i].getText().toString().trim());tx.apply();}).setNegativeButton("Batal",null).show();
 }
 void searchBookTags(){
  java.util.TreeMap<String,ArrayList<String>> tags=new java.util.TreeMap<>(String.CASE_INSENSITIVE_ORDER);
  for(String key:managedBooks())for(String raw:prefs.getString("book_tags_"+key,"").split("[,،]")){String tag=raw.trim();if(tag.isEmpty())continue;if(!tags.containsKey(tag))tags.put(tag,new ArrayList<>());if(!tags.get(tag).contains(key))tags.get(tag).add(key);}
  String[] names=tags.keySet().toArray(new String[0]);new AlertDialog.Builder(this).setTitle("Tag kitab").setItems(names,(dg,i)->{ArrayList<String> keys=tags.get(names[i]);String[] titles=new String[keys.size()];for(int j=0;j<titles.length;j++)titles[j]=prefs.getString("title_"+keys.get(j),"Kitab");new AlertDialog.Builder(this).setTitle(names[i]).setItems(titles,(dd,j)->read(keys.get(j))).setNegativeButton("Tutup",null).show();}).setNegativeButton("Tutup",null).show();
 }
 void showManualBookOrder(){
  ArrayList<String> books=managedBooks();String[] names=new String[books.size()];for(int i=0;i<names.length;i++)names[i]=(i+1)+". "+prefs.getString("title_"+books.get(i),"Kitab");
  new AlertDialog.Builder(this).setTitle("Susun kitab manual").setItems(names,(dg,i)->new AlertDialog.Builder(this).setTitle(names[i]).setItems(new String[]{"Naik satu","Turun satu","Pindah ke teratas"},(dd,w)->{
   int dest=w==0?Math.max(0,i-1):w==1?Math.min(books.size()-1,i+1):0;books.add(dest,books.remove(i));android.content.SharedPreferences.Editor tx=prefs.edit();for(int j=0;j<books.size();j++)tx.putInt("book_rank_"+books.get(j),j);tx.putBoolean("book_manual_order",true).apply();showManualBookOrder();
  }).show()).setNeutralButton("Susunan asal",(dg,w)->{prefs.edit().putBoolean("book_manual_order",false).apply();notesPage();}).setNegativeButton("Selesai",(dg,w)->notesPage()).show();
 }
 void showHomeBookTemplates(){
  showCreationChoices("Pilih Template Kitab",new ArrayList<>(java.util.Arrays.asList("Kitab Interaktif","Import / urus kitab")),i->{
   maktabah=true;
   if(i==0)createMatanBook(true);
   else showBookAddMenu();
  });
 }
 void showBookAddMenu(){
  showCreationChoices("Tambah kitab",new ArrayList<>(java.util.Arrays.asList("Tulis / tampal teks","Import TXT / HTML / DOCX / EPUB / PDF","Import DinNote JSON","Buka Maktabah Syamilah","Banding dua kitab","Tampal petikan Syamilah","Koleksi petikan ulama","Penyusun Kuliah Pintar","Indeks Tematik Pintar","Urus kitab & tag","Susun kitab manual")),position->{
   int i=position;
   if(i==0)edit(null);
   else if(i==1){Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);intent.addCategory(Intent.CATEGORY_OPENABLE);intent.setType("*/*");intent.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"text/plain","text/html","application/vnd.openxmlformats-officedocument.wordprocessingml.document","application/epub+zip","application/pdf","application/zip","application/octet-stream"});startActivityForResult(intent,BOOK_TEXT_IMPORT);}
   else if(i==2)startContentImport();
   else if(i==3){try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://shamela.ws/")));}catch(Exception e){Toast.makeText(this,"Pelayar tidak tersedia",Toast.LENGTH_SHORT).show();}}
   else if(i==4)chooseComparison(null);
   else if(i==5)showSharedBookImport("",null);
   else if(i==6)showQuoteCollection();
   else if(i==7)showLectureComposer();
   else if(i==8)showThematicIndex();
   else if(i==9)showBookManagement();
   else if(i==10)showManualBookOrder();
  });
 }
 private org.json.JSONArray tafsirQuran;
 org.json.JSONArray loadTafsirQuran() throws Exception {
  if(tafsirQuran!=null)return tafsirQuran;
  java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();
  try(java.io.InputStream in=getAssets().open("quran/uthmani.json")){
   byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);
  }
  org.json.JSONArray chapters=new org.json.JSONArray(out.toString("UTF-8"));
  if(chapters.length()!=TafsirIndex.SURAH_COUNT)throw new java.io.IOException("Indeks surah tidak sah");
  for(int i=0;i<chapters.length();i++){
   org.json.JSONObject chapter=chapters.getJSONObject(i);
   org.json.JSONArray verses=chapter.getJSONArray("verses");
   if(chapter.getInt("id")!=i+1||verses.length()!=TafsirIndex.verseCount(i+1))throw new java.io.IOException("Indeks ayat tidak sah");
   for(int j=0;j<verses.length();j++){
    org.json.JSONObject verse=verses.getJSONObject(j);
    if(verse.getInt("id")!=j+1||verse.getString("text").trim().isEmpty())throw new java.io.IOException("Teks ayat tidak sah");
   }
  }
  tafsirQuran=chapters;return chapters;
 }
 private android.graphics.Typeface tafsirQuranFace;
 android.graphics.Typeface getTafsirQuranFace(){
  if(tafsirQuranFace==null){
   try{tafsirQuranFace=android.graphics.Typeface.createFromAsset(getAssets(),"amiriquran/AmiriQuran-Regular.ttf");}
   catch(Exception failure){android.util.Log.e("DinNote","Amiri Quran unavailable",failure);tafsirQuranFace=android.graphics.Typeface.DEFAULT;Toast.makeText(this,"Font Amiri Quran tidak tersedia",Toast.LENGTH_LONG).show();}
  }
  return tafsirQuranFace;
 }
 boolean isMatanBook(String key){return key!=null&&key.startsWith("m_")&&"matan-v1".equals(prefs.getString("book_template_"+key,""));}
 String[] dutDefaultLabels(String key){
  return isQuranDut(key)?new String[]{"Ayat demi Ayat","Membaca","Ayat al-Quran","Tafsir Melayu","Tafsir Arab","Catatan","Indeks Ayat","Ayat","Surah dan ayat","Terjemahan ayat","Rujukan"}:new String[]{"Topik ke Topik","Membaca","Matan","Syarah Melayu","Syarah Arab","Catatan","Indeks Matan","Matan","Tajuk matan","Terjemahan","Rujukan"};
 }
 String[] dutLabels(String key){
  String[] labels=dutDefaultLabels(key);
  try{org.json.JSONArray saved=new org.json.JSONArray(prefs.getString("dut_labels_"+key,"[]"));for(int i=0;i<labels.length;i++){String value=saved.optString(i,"").trim();if(!value.isEmpty())labels[i]=value;}}catch(Exception ignored){}
  return labels;
 }
 void showDutLabels(String key,int index){
  ScrollView scroll=new ScrollView(this);LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(16),dp(8),dp(16),dp(8));scroll.addView(panel);
  panel.addView(text("IDENTITI KOLEKSI",12));
  EditText name=matanField(panel,"Nama kitab",prefs.getString("title_"+key,"DUT baharu"),false);
  EditText author=matanField(panel,"Pengarang",prefs.getString("book_author_"+key,""),false);
  EditText category=matanField(panel,"Kategori",prefs.getString("cat_"+key,"Kitab-Kitab"),false);
  name.setSingleLine(true);author.setSingleLine(true);category.setSingleLine(true);
  panel.addView(text("PENAMAAN SUBJEK",12));
  String[] captions={"Mod satu topik","Mod membaca","Kandungan utama","Kandungan 3","Kandungan 2","Catatan","Indeks","Nama unit (contoh: Ayat)","Tajuk editor","Terjemahan","Rujukan"};
  String[] labels=dutLabels(key);EditText[] inputs=new EditText[labels.length];
  for(int i:new int[]{0,1,2,4,3,5,6,7,8,9,10}){inputs[i]=matanField(panel,captions[i],labels[i],false);inputs[i].setSingleLine(true);}
  new AlertDialog.Builder(this).setTitle("Penamaan Subjek").setView(scroll).setNegativeButton("Batal",null).setNeutralButton("Asal",(d,w)->{prefs.edit().remove("dut_labels_"+key).apply();showMatanBook(key,index);}).setPositiveButton("Simpan",(d,w)->{org.json.JSONArray values=new org.json.JSONArray();for(EditText input:inputs)values.put(input.getText().toString().trim());String title=name.getText().toString().trim(),cat=category.getText().toString().trim();if(title.isEmpty())title="DUT baharu";if(cat.isEmpty())cat="Kitab-Kitab";else if(!cat.equals("Kitab-Kitab")&&!cat.startsWith("Kitab-Kitab › "))cat="Kitab-Kitab › "+cat;
  if(prefs.edit().putString("dut_labels_"+key,values.toString()).putString("title_"+key,title).putString("book_author_"+key,author.getText().toString().trim()).putString("cat_"+key,cat).commit())showMatanBook(key,index);else Toast.makeText(this,"Simpan gagal",Toast.LENGTH_LONG).show();}).show();
 }
 void createMatanBook(){createMatanBook(false);}
 void createMatanBook(boolean continuous){
  String key="m_"+java.util.UUID.randomUUID().toString();
  org.json.JSONArray initial=new org.json.JSONArray();initial.put(new org.json.JSONObject());
  long now=System.currentTimeMillis();
  if(prefs.edit().putString(key,initial.toString()).putString("title_"+key,continuous?"Kitab Interaktif baharu":"DUT baharu").putBoolean("matan_scroll_"+key,continuous).putString("cat_"+key,"Kitab-Kitab").putString("book_author_"+key,"").putString("book_template_"+key,"matan-v1").putLong("created_"+key,now).putLong("updated_"+key,now).commit()){maktabah=true;showMatanBook(key,0);}else Toast.makeText(this,"Simpan gagal",Toast.LENGTH_LONG).show();
 }
 EditText matanField(LinearLayout panel,String label,String value,boolean arabic){
  TextView caption=text(label,12);caption.setTextColor(0xff666666);panel.addView(caption);
  EditText input=new EditText(this);collectionSelection(input,collectionSource);input.setTextSize(dutEditorSize());input.setTextColor(arabic?0xff176b47:0xff222222);input.setText(value);input.setGravity(Gravity.TOP|(arabic?Gravity.RIGHT:Gravity.LEFT));android.graphics.drawable.GradientDrawable border=new android.graphics.drawable.GradientDrawable();border.setColor(0xffffffff);border.setStroke(dp(1),0xffdddddd);border.setCornerRadius(dp(5));input.setBackground(border);input.setPadding(dp(8),dp(8),dp(8),dp(12));LinearLayout.LayoutParams fieldParams=new LinearLayout.LayoutParams(-1,-2);fieldParams.bottomMargin=dp(10);panel.addView(input,fieldParams);
  return input;
 }
 org.json.JSONArray matanEntries(String key){
  try{return new org.json.JSONArray(prefs.getString(key,"[]"));}catch(Exception e){return new org.json.JSONArray();}
 }
 void editMatanEntry(String key,int index){
  org.json.JSONArray entries=matanEntries(key);if(index==entries.length())prefs.edit().putInt("matan_edit_field_"+key,0).apply();
  if(index==entries.length()){entries.put(new org.json.JSONObject());if(!prefs.edit().putString(key,entries.toString()).commit())return;}
  prefs.edit().putBoolean("matan_reading_"+key,false).apply();showMatanBook(key,index,index);
 }
 void matanStyle(EditText field,int kind){
  if(field==null){Toast.makeText(this,"Pilih teks matan atau syarah dahulu",Toast.LENGTH_SHORT).show();return;}
  int a=Math.min(field.getSelectionStart(),field.getSelectionEnd()),b=Math.max(field.getSelectionStart(),field.getSelectionEnd());
  if(a<0||b<=a){Toast.makeText(this,"Tekan lama dan pilih teks dahulu",Toast.LENGTH_SHORT).show();return;}
  field.getText().setSpan(kind==4?new android.text.style.UnderlineSpan():new android.text.style.StyleSpan(kind),a,b,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
  if(field.getTag() instanceof Runnable)((Runnable)field.getTag()).run();
 }
 void matanColor(EditText field){
  if(field==null)return;
  int a=Math.min(field.getSelectionStart(),field.getSelectionEnd()),b=Math.max(field.getSelectionStart(),field.getSelectionEnd());
  if(a<0||b<=a){Toast.makeText(this,"Pilih teks dahulu",Toast.LENGTH_SHORT).show();return;}
  String[] labels={"Asal","Hitam","Merah","Biru","Hijau"};int[] colors={0,0xff222222,0xffa42e2e,0xff1565c0,0xff176b47};
  new AlertDialog.Builder(this).setTitle("Warna tulisan").setItems(labels,(d,w)->{
   android.text.Editable e=field.getText();if(b>e.length())return;
   for(UserFontColorSpan span:e.getSpans(a,b,UserFontColorSpan.class)){int x=e.getSpanStart(span),y=e.getSpanEnd(span),color=span.getForegroundColor();e.removeSpan(span);if(x<a)e.setSpan(new UserFontColorSpan(color),x,a,33);if(y>b)e.setSpan(new UserFontColorSpan(color),b,y,33);}
   if(colors[w]!=0)e.setSpan(new UserFontColorSpan(colors[w]),a,b,33);
   if(field.getTag() instanceof Runnable)((Runnable)field.getTag()).run();
  }).show();
 }
 void matanSize(EditText field){
  if(field==null){Toast.makeText(this,"Pilih teks dahulu",Toast.LENGTH_SHORT).show();return;}
  int a=Math.min(field.getSelectionStart(),field.getSelectionEnd()),b=Math.max(field.getSelectionStart(),field.getSelectionEnd());
  if(a<0||b<=a){Toast.makeText(this,"Pilih teks dahulu",Toast.LENGTH_SHORT).show();return;}
  String[] labels={"15","16 (Default)","18","20","22"};float[] scales={15f/16f,1f,18f/16f,20f/16f,22f/16f};
  new AlertDialog.Builder(this).setTitle("Saiz teks terpilih").setItems(labels,(d,w)->{
   android.text.Editable e=field.getText();if(b>e.length())return;
   for(android.text.style.RelativeSizeSpan span:e.getSpans(a,b,android.text.style.RelativeSizeSpan.class)){
    int x=e.getSpanStart(span),y=e.getSpanEnd(span);float z=span.getSizeChange();e.removeSpan(span);
    if(x<a)e.setSpan(new android.text.style.RelativeSizeSpan(z),x,a,33);
    if(y>b)e.setSpan(new android.text.style.RelativeSizeSpan(z),b,y,33);
   }
   if(scales[w]!=1f)e.setSpan(new android.text.style.RelativeSizeSpan(scales[w]),a,b,33);
   if(field.getTag() instanceof Runnable)((Runnable)field.getTag()).run();
  }).show();
 }
 String encodeMatanEditable(android.text.Editable e){
  StringBuilder out=new StringBuilder();int start=0;
  while(start<e.length()){
   int end=e.nextSpanTransition(start,e.length(),android.text.style.RelativeSizeSpan.class);
   android.text.style.RelativeSizeSpan[] spans=e.getSpans(start,end,android.text.style.RelativeSizeSpan.class);
   float scale=spans.length==0?1f:spans[0].getSizeChange();
   android.text.SpannableStringBuilder part=new android.text.SpannableStringBuilder(e,start,end);
   String encoded=encodeLectureEditable(part);
   if(scale!=1f)out.append("<msize=").append(Math.round(scale*100)).append(">").append(encoded).append("</msize>");else out.append(encoded);
   start=end;
  }return out.toString();
 }
 android.text.SpannableStringBuilder matanFormattedText(String value){
  android.text.SpannableStringBuilder out=formattedReadingText(value);
  java.util.regex.Matcher m=java.util.regex.Pattern.compile("<msize=([1-9][0-9]{0,2})>(.*?)</msize>",java.util.regex.Pattern.DOTALL).matcher(out.toString());
  java.util.ArrayList<int[]> ranges=new java.util.ArrayList<>();
  while(m.find())ranges.add(new int[]{m.start(),m.start(2),m.end(2),m.end(),Integer.parseInt(m.group(1))});
  for(int k=ranges.size()-1;k>=0;k--){int[] p=ranges.get(k);out.delete(p[2],p[3]);out.delete(p[0],p[1]);if(p[2]>p[1])out.setSpan(new android.text.style.RelativeSizeSpan(p[4]/100f),p[0],p[0]+p[2]-p[1],33);}
  return out;
 }
 TextView dutEditorIcon(String kind,String label,LinearLayout parent,Runnable run){
  TextView v=new TextView(this){
   @Override protected void onDraw(android.graphics.Canvas c){
    super.onDraw(c);c.save();c.translate((getWidth()-dp(22))/2f,(getHeight()-dp(22))/2f);c.scale(dp(22)/24f,dp(22)/24f);
    android.graphics.Paint p=new android.graphics.Paint(3);p.setColor(kind.equals("check")?0xff176b47:0xff737b80);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(1.8f);p.setStrokeCap(android.graphics.Paint.Cap.ROUND);p.setStrokeJoin(android.graphics.Paint.Join.ROUND);
    android.graphics.Path q=new android.graphics.Path();
    switch(kind){
     case "bold": q.moveTo(6,12);q.lineTo(13,12);q.cubicTo(21,12,21,21,13,21);q.lineTo(6,21);q.lineTo(6,3);q.lineTo(12,3);q.cubicTo(19,3,19,12,12,12);c.drawPath(q,p);break;
     case "italic": c.drawLine(10,4,20,4,p);c.drawLine(4,20,14,20,p);c.drawLine(15,4,9,20,p);break;
     case "underline": q.moveTo(5,3);q.lineTo(5,11);q.cubicTo(5,20,19,20,19,11);q.lineTo(19,3);c.drawPath(q,p);c.drawLine(4,22,20,22,p);break;
     case "color": q.moveTo(4,17);q.lineTo(12,3);q.lineTo(20,17);c.drawPath(q,p);c.drawLine(7,12,17,12,p);p.setColor(0xffa42e2e);c.drawLine(3,22,21,22,p);break;
     case "size": q.moveTo(2,18);q.lineTo(8,4);q.lineTo(14,18);c.drawPath(q,p);c.drawLine(4,13,12,13,p);q.reset();q.moveTo(15,18);q.lineTo(19,9);q.lineTo(23,18);c.drawPath(q,p);c.drawLine(17,15,21,15,p);break;
     case "list": case "numbering": for(int k=0;k<3;k++){float y=5+k*7;c.drawLine(9,y,22,y,p);if(kind.equals("list"))c.drawCircle(3,y,1,p);else{p.setStyle(android.graphics.Paint.Style.FILL);p.setTextSize(6);c.drawText(String.valueOf(k+1),1,y+2,p);p.setStyle(android.graphics.Paint.Style.STROKE);}}break;
     default: q.moveTo(4,12);q.lineTo(9,17);q.lineTo(20,6);c.drawPath(q,p);
    }c.restore();
   }
  };
  v.setContentDescription(label);v.setFocusable(false);v.setFocusableInTouchMode(false);v.setOnClickListener(w->run.run());android.graphics.drawable.GradientDrawable edge=new android.graphics.drawable.GradientDrawable();edge.setColor(0xffffffff);edge.setStroke(dp(1),0xffe0e0e0);edge.setCornerRadius(dp(6));v.setBackground(edge);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(40),1);lp.setMargins(dp(3),dp(2),dp(3),dp(2));parent.addView(v,lp);return v;
 }
 int dutEditorSize(){return 16;}
 void dutList(EditText field,boolean numbered){
  if(field==null){Toast.makeText(this,"Pilih ruangan kandungan dahulu",Toast.LENGTH_SHORT).show();return;}
  android.text.Editable e=field.getText();int a=Math.max(0,Math.min(field.getSelectionStart(),field.getSelectionEnd())),b=Math.max(a,Math.max(field.getSelectionStart(),field.getSelectionEnd()));
  int start=e.toString().lastIndexOf('\n',a-1)+1,end=e.toString().indexOf('\n',Math.max(a,b-1));if(end<0)end=e.length();
  String[] lines=e.subSequence(start,end).toString().split("\n",-1);boolean remove=true;String pattern=numbered?"^\\d+\\. ":"^• ";
  for(String line:lines)if(!line.matches(pattern+".*"))remove=false;
  int pos=start;
  for(int i=0;i<lines.length;i++){String line=lines[i];java.util.regex.Matcher m=java.util.regex.Pattern.compile("^(?:• |\\d+\\. )").matcher(line);int old=m.find()?m.end():0;String prefix=remove?"":numbered?(i+1)+". ":"• ";e.replace(pos,pos+old,prefix);pos+=prefix.length()+line.length()-old+1;}
  field.setSelection(Math.min(e.length(),Math.max(start,pos-1)));
 }
 void dutContinueList(EditText field,android.text.Editable e,int at){
  if(at<0||at>=e.length()||e.charAt(at)!='\n')return;
  int start=e.toString().lastIndexOf('\n',at-1)+1;String line=e.subSequence(start,at).toString();
  java.util.regex.Matcher m=java.util.regex.Pattern.compile("^(• |(\\d+)\\. )").matcher(line);
  if(!m.find())return;
  if(line.substring(m.end()).trim().isEmpty()){e.delete(start,at+1);field.setSelection(start);return;}
  String prefix="• ";if(m.group(2)!=null){try{prefix=(Integer.parseInt(m.group(2))+1)+". ";}catch(NumberFormatException ex){return;}}
  e.insert(at+1,prefix);field.setSelection(at+1+prefix.length());
 }
 void dutDivider(LinearLayout parent,int index){
  View line=new View(this);line.setBackgroundColor(0xffdddddd);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(1));lp.topMargin=dp(3);lp.bottomMargin=dp(3);parent.addView(line,index,lp);
 }
 void inlineMatanEditor(String key,int index,LinearLayout panel,LinearLayout fixedToolbar){
  org.json.JSONObject old=matanEntries(key).optJSONObject(index);
  String[] fields={"title","arabic","translation","source","syarah","syarah_arab","notes"};
  String[] dl=dutLabels(key);String[] labels={dl[8],dl[2],dl[9],dl[10],dl[3],dl[4],dl[5]};
  EditText[] inputs=new EditText[fields.length];
  final EditText[] active={null};
  LinearLayout tools=fixedToolbar;tools.setGravity(Gravity.CENTER_VERTICAL);
  TextView[] formatting={dutEditorIcon("bold","Tebal",tools,()->matanStyle(active[0],1)),dutEditorIcon("italic","Condong",tools,()->matanStyle(active[0],2)),dutEditorIcon("underline","Garis bawah",tools,()->matanStyle(active[0],4)),dutEditorIcon("size","Saiz teks terpilih",tools,()->matanSize(active[0])),dutEditorIcon("color","Warna tulisan",tools,()->matanColor(active[0])),dutEditorIcon("list","Senarai poin",tools,()->dutList(active[0],false)),dutEditorIcon("numbering","Senarai bernombor",tools,()->dutList(active[0],true))};
  for(TextView b:formatting){b.setFocusable(false);b.setFocusableInTouchMode(false);b.setClickable(true);}
  int editMode=prefs.getInt("matan_edit_field_"+key,0);
  for(int i=0;i<fields.length;i++){LinearLayout holder=new LinearLayout(this);holder.setOrientation(1);
   boolean visible=editMode==0?i<4:i==editMode+3;holder.setVisibility(visible?View.VISIBLE:View.GONE);
   panel.addView(holder);inputs[i]=matanField(holder,labels[i],old==null?"":old.optString(fields[i]),i==1||i==5);
   final EditText field=inputs[i];if(visible&&i>=4){field.setHint("Masukkan "+labels[i]);field.setMinLines(4);active[0]=field;}field.setOnFocusChangeListener((v,focused)->{if(focused)active[0]=field;});field.setOnTouchListener((v,event)->{active[0]=field;return false;});
  }
  Runnable save=()->{
   try{org.json.JSONArray entries=matanEntries(key);org.json.JSONObject item=entries.optJSONObject(index);if(item==null)item=new org.json.JSONObject();for(int i=0;i<fields.length;i++)item.put(fields[i],i==0||i==3?inputs[i].getText().toString():encodeMatanEditable(inputs[i].getText()));entries.put(index,item);
    if(!prefs.edit().putString(key,entries.toString()).putLong("updated_"+key,System.currentTimeMillis()).commit())Toast.makeText(this,"Simpan gagal",Toast.LENGTH_LONG).show();
   }catch(Exception e){Toast.makeText(this,"Simpan gagal",Toast.LENGTH_LONG).show();}
  };
  for(int n=0;n<inputs.length;n++)if(n!=0&&n!=3){EditText field=inputs[n];applySharedTextMetrics(field);field.setTextSize(dutEditorSize());configureDutAlignment(field,false);field.setText(matanFormattedText(field.getText().toString()));refreshEditorArabicFont(field.getText());}
  for(int fieldIndex=0;fieldIndex<inputs.length;fieldIndex++){EditText input=inputs[fieldIndex];configureDutAlignment(input,false);input.addTextChangedListener(new android.text.TextWatcher(){
   boolean busy=false;int newline=-1;
   public void beforeTextChanged(CharSequence s,int start,int count,int after){}
   public void onTextChanged(CharSequence s,int start,int before,int count){newline=!busy&&count==1&&s.charAt(start)=='\n'?start:-1;}
   public void afterTextChanged(android.text.Editable e){if(busy)return;busy=true;try{if(newline>=0)dutContinueList(input,e,newline);refreshEditorArabicFont(e);save.run();}finally{busy=false;}}
  });}
  dutEditorIcon("check","Selesai",tools,()->{save.run();showMatanBook(key,index);});
  for(int n=0;n<inputs.length;n++)if(n!=0&&n!=3){final EditText f=inputs[n];f.setTag(save);}
  inputs[0].setOnFocusChangeListener((v,focused)->{if(focused)active[0]=null;});inputs[3].setOnFocusChangeListener((v,focused)->{if(focused)active[0]=null;});
  for(int n:new int[]{0,3})inputs[n].setOnTouchListener((v,event)->{active[0]=null;return false;});
 }
 void leaveMatanIndex(){
  if(sideBookScroll!=null&&sideBookScroll.isAttachedToWindow()&&crossBack(sideBookKey))return;
  tafsirPageActive=false;tafsirPageBack=null;tafsirPageBook=null;selected=null;openHomeSafely();
 }
 void dutAddGroupedPage(String key,int current){
  org.json.JSONArray entries=matanEntries(key);org.json.JSONObject selected=entries.optJSONObject(current);
  String[] g=selected==null?new String[]{"",""}:dutPageGroups(key,selected);
  String firstLabel=prefs.getString("dut_tree_first_"+key,isQuranDut(key)?"Juzu'":"Bahagian"),secondLabel=prefs.getString("dut_tree_second_"+key,isQuranDut(key)?"Surah":"Bab"),leaf=dutLabels(key)[7];
  new AlertDialog.Builder(this).setTitle("Tambah kandungan").setItems(new String[]{"Tambah "+firstLabel,"Tambah "+secondLabel,"Tambah "+leaf},(d,choice)->{
   LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(16),dp(8),dp(16),dp(8));
   EditText a=new EditText(this),b=new EditText(this),t=new EditText(this);a.setSingleLine(true);b.setSingleLine(true);t.setSingleLine(true);
   a.setHint(firstLabel);b.setHint(secondLabel);t.setHint("Tajuk "+leaf);
   if(choice>0&&!g[0].contains("Belum disusun"))a.setText(g[0]);if(choice==2&&!g[1].contains("Belum disusun"))b.setText(g[1]);
   panel.addView(a);panel.addView(b);panel.addView(t);
   AlertDialog add=new AlertDialog.Builder(this).setTitle("Tambah "+(choice==0?firstLabel:choice==1?secondLabel:leaf)).setView(panel).setNegativeButton("Batal",null).setPositiveButton("Teruskan",null).create();
   add.show();add.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
    String x=a.getText().toString().trim(),y=b.getText().toString().trim(),z=t.getText().toString().trim();
    if(x.isEmpty()){a.setError("Diperlukan");return;}if(y.isEmpty()){b.setError("Diperlukan");return;}
    try{org.json.JSONArray latest=matanEntries(key);int at=latest.length();for(int i=0;i<latest.length();i++){org.json.JSONObject old=latest.optJSONObject(i);if(old!=null){String[] group=dutPageGroups(key,old);if(x.equals(group[0])&&y.equals(group[1]))at=i+1;}}
     org.json.JSONArray result=new org.json.JSONArray();org.json.JSONObject item=new org.json.JSONObject();item.put("tree_first",x);item.put("tree_second",y);item.put("title",z.isEmpty()?leaf:z);
     for(int i=0;i<=latest.length();i++){if(i==at)result.put(item);if(i<latest.length())result.put(latest.opt(i));}
     if(!prefs.edit().putString(key,result.toString()).putInt("matan_last_"+key,at).putInt("matan_edit_field_"+key,0).putLong("updated_"+key,System.currentTimeMillis()).commit()){Toast.makeText(this,"Simpan gagal",Toast.LENGTH_LONG).show();return;}
     add.dismiss();editMatanEntry(key,at);
    }catch(Exception ex){Toast.makeText(this,"Simpan gagal",Toast.LENGTH_LONG).show();}
   });
  }).show();
 }
 void dutAddPage(String key,int current,int count){if(prefs.getBoolean("dut_tree_"+key,isQuranDut(key)))dutAddGroupedPage(key,current);else editMatanEntry(key,count);}
 void dutIndexSettings(String key,int current){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(18),dp(8),dp(18),dp(8));
  android.widget.CheckBox enabled=new android.widget.CheckBox(this);enabled.setText("Indeks bertingkat");enabled.setChecked(prefs.getBoolean("dut_tree_"+key,isQuranDut(key)));panel.addView(enabled);
  EditText first=new EditText(this),second=new EditText(this);first.setSingleLine(true);second.setSingleLine(true);first.setHint("Nama peringkat 1");second.setHint("Nama peringkat 2");first.setText(prefs.getString("dut_tree_first_"+key,isQuranDut(key)?"Juzu'":"Bahagian"));second.setText(prefs.getString("dut_tree_second_"+key,isQuranDut(key)?"Surah":"Bab"));panel.addView(first);panel.addView(second);
  new AlertDialog.Builder(this).setTitle("Tetapan indeks").setView(panel).setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,w)->{prefs.edit().putBoolean("dut_tree_"+key,enabled.isChecked()).putString("dut_tree_first_"+key,first.getText().toString()).putString("dut_tree_second_"+key,second.getText().toString()).apply();showMatanBook(key,current);}).show();
 }
 String[] dutPageGroups(String key,org.json.JSONObject item){
  String first=item.optString("tree_first"),second=item.optString("tree_second");
  if(isQuranDut(key)){
   String title=item.optString("title");java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?i)^(.+?)\\s*[·:–-]\\s*ayat\\s*(\\d+)").matcher(title);
   if(m.find()){String surah=m.group(1).trim();int ayat=0;try{ayat=Integer.parseInt(m.group(2));}catch(Exception ignored){}
    if(second.isEmpty())second=surah;
    String normalized=surah.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z]","");
    if(first.isEmpty()&&(normalized.equals("alfatihah")||normalized.equals("alfaatihah")||normalized.equals("albaqarah")&&ayat<=141))first="Juzu' 1";
    if(first.isEmpty()&&normalized.equals("albaqarah")&&ayat>=142&&ayat<=252)first="Juzu' 2";
   }
  }
  return new String[]{first.isEmpty()?prefs.getString("dut_tree_first_"+key,"Bahagian")+" — Belum disusun":first,second.isEmpty()?prefs.getString("dut_tree_second_"+key,"Bab")+" — Belum disusun":second};
 }
 void dutGroupEditor(String key,org.json.JSONObject item,Runnable refresh){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(16),dp(8),dp(16),dp(8));EditText a=new EditText(this),b=new EditText(this);a.setSingleLine(true);b.setSingleLine(true);a.setHint(prefs.getString("dut_tree_first_"+key,isQuranDut(key)?"Juzu'":"Bahagian"));b.setHint(prefs.getString("dut_tree_second_"+key,isQuranDut(key)?"Surah":"Bab"));a.setText(item.optString("tree_first"));b.setText(item.optString("tree_second"));panel.addView(a);panel.addView(b);
  new AlertDialog.Builder(this).setTitle("Kumpulan halaman").setView(panel).setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,w)->{try{item.put("tree_first",a.getText().toString().trim());item.put("tree_second",b.getText().toString().trim());refresh.run();}catch(Exception ignored){}}).show();
 }
 void dutTreeMove(String key,int current,android.widget.PopupWindow popup,String first,String second,int pageIndex,int direction){
  try{
   org.json.JSONArray old=matanEntries(key);java.util.LinkedHashMap<String,java.util.ArrayList<Integer>> groups=new java.util.LinkedHashMap<>();
   for(int i=0;i<old.length();i++){org.json.JSONObject item=old.optJSONObject(i);if(item==null)continue;String[] g=dutPageGroups(key,item);
    if(pageIndex>=0&&(!first.equals(g[0])||!second.equals(g[1])))continue;
    if(pageIndex<0&&second!=null&&!first.equals(g[0]))continue;
    String id=pageIndex>=0?String.valueOf(i):second==null?g[0]:g[1];groups.computeIfAbsent(id,k->new java.util.ArrayList<>()).add(i);
   }
   java.util.ArrayList<String> order=new java.util.ArrayList<>(groups.keySet());String target=pageIndex>=0?String.valueOf(pageIndex):second==null?first:second;int pos=order.indexOf(target),dest=pos+direction;
   if(pos<0||dest<0||dest>=order.size()){Toast.makeText(this,"Sudah di hujung",Toast.LENGTH_SHORT).show();return;}
   java.util.Collections.swap(order,pos,dest);java.util.ArrayList<Integer> reordered=new java.util.ArrayList<>();java.util.HashSet<Integer> included=new java.util.HashSet<>();
   for(String id:order){reordered.addAll(groups.get(id));included.addAll(groups.get(id));}
   org.json.JSONArray result=new org.json.JSONArray();int cursor=0,next=0;
   for(int i=0;i<old.length();i++){int source=included.contains(i)?reordered.get(cursor++):i;if(source==current)next=i;result.put(old.opt(source));}
   if(!prefs.edit().putString(key,result.toString()).putInt("matan_last_"+key,next).putLong("updated_"+key,System.currentTimeMillis()).commit()){Toast.makeText(this,"Simpan gagal",Toast.LENGTH_LONG).show();return;}
   popup.dismiss();showMatanBook(key,next);
  }catch(Exception ex){Toast.makeText(this,"Simpan gagal",Toast.LENGTH_LONG).show();}
 }
 void dutTreeActions(String key,int current,android.widget.PopupWindow popup,String first,String second,int pageIndex,String name){
  new AlertDialog.Builder(this).setTitle(name).setItems(new String[]{"Pindah ke atas","Pindah ke bawah","Tukar Nama","Padam"},(d,choice)->{
   if(choice<2){dutTreeMove(key,current,popup,first,second,pageIndex,choice==0?-1:1);return;}
   if(choice==2){EditText input=new EditText(this);input.setSingleLine(true);input.setText(name);
    new AlertDialog.Builder(this).setTitle("Tukar Nama").setView(input).setNegativeButton("Batal",null).setPositiveButton("Simpan",(dd,w)->{String value=input.getText().toString().trim();if(!value.isEmpty())dutTreeChange(key,current,popup,first,second,pageIndex,value);}).show();
   }else new AlertDialog.Builder(this).setTitle("Padam "+name+"?").setMessage(pageIndex>=0?"Halaman ini akan dipadam secara kekal.":"Semua halaman dalam kumpulan ini akan dipadam secara kekal.").setNegativeButton("Batal",null).setPositiveButton("Padam",(dd,w)->dutTreeChange(key,current,popup,first,second,pageIndex,null)).show();
  }).show();
 }
 void dutTreeChange(String key,int current,android.widget.PopupWindow popup,String first,String second,int pageIndex,String rename){
  try{org.json.JSONArray old=matanEntries(key),result=new org.json.JSONArray();int next=0;
   for(int i=0;i<old.length();i++){org.json.JSONObject item=old.optJSONObject(i);if(item==null)continue;String[] group=dutPageGroups(key,item);
    boolean match=pageIndex>=0?i==pageIndex:first.equals(group[0])&&(second==null||second.equals(group[1]));
    if(match&&rename==null)continue;
    if(match){if(pageIndex>=0)item.put("title",rename);else if(second==null){item.put("tree_first",rename);item.put("tree_second",group[1]);}else{item.put("tree_first",group[0]);item.put("tree_second",rename);}}
    if(i<=current)next=result.length();result.put(item);
   }
   next=Math.max(0,Math.min(next,result.length()-1));
   if(!prefs.edit().putString(key,result.toString()).putInt("matan_last_"+key,next).putLong("updated_"+key,System.currentTimeMillis()).commit()){Toast.makeText(this,"Simpan gagal",Toast.LENGTH_LONG).show();return;}
   popup.dismiss();showMatanBook(key,next);
  }catch(Exception ex){Toast.makeText(this,"Simpan gagal",Toast.LENGTH_LONG).show();}
 }
 void dutTreeRows(String key,LinearLayout list,org.json.JSONArray entries,int current,android.widget.PopupWindow popup,String query,java.util.Set<String> expanded){
  list.removeAllViews();java.util.LinkedHashMap<String,java.util.LinkedHashMap<String,java.util.ArrayList<Integer>>> groups=new java.util.LinkedHashMap<>();
  for(int i=0;i<entries.length();i++){org.json.JSONObject item=entries.optJSONObject(i);if(item==null)continue;String[] g=dutPageGroups(key,item);if(!query.isEmpty()&&!(g[0]+" "+g[1]+" "+item.optString("title")).toLowerCase(java.util.Locale.ROOT).contains(query))continue;groups.computeIfAbsent(g[0],x->new java.util.LinkedHashMap<>()).computeIfAbsent(g[1],x->new java.util.ArrayList<>()).add(i);}
  for(String a:groups.keySet()){String ak="A:"+a;boolean open=expanded.contains(ak)||!query.isEmpty();TextView h=text((open?"▾  ":"▸  ")+a,15);h.setPadding(dp(8),dp(10),dp(8),dp(10));h.setTextColor(0xff176b47);list.addView(h);h.setOnLongClickListener(v->{dutTreeActions(key,current,popup,a,null,-1,a);return true;});h.setOnClickListener(v->{if(!expanded.add(ak))expanded.remove(ak);dutTreeRows(key,list,entries,current,popup,query,expanded);});if(!open)continue;
   for(String b:groups.get(a).keySet()){String bk=ak+" / "+b;boolean sub=expanded.contains(bk)||!query.isEmpty();TextView t=text((sub?"▾  ":"▸  ")+b,14);t.setPadding(dp(22),dp(8),dp(8),dp(8));list.addView(t);t.setOnLongClickListener(v->{dutTreeActions(key,current,popup,a,b,-1,b);return true;});t.setOnClickListener(v->{if(!expanded.add(bk))expanded.remove(bk);dutTreeRows(key,list,entries,current,popup,query,expanded);});if(!sub)continue;
    for(int p:groups.get(a).get(b)){org.json.JSONObject item=entries.optJSONObject(p);String leafTitle=item.optString("title").trim();TextView row=text(leafTitle.isEmpty()?dutLabels(key)[7]+" "+(p+1):leafTitle,14);row.setPadding(dp(36),dp(8),dp(8),dp(8));if(p==current)row.setBackgroundColor(0xffe7f2eb);list.addView(row);row.setOnLongClickListener(v->{dutTreeActions(key,current,popup,a,b,p,item.optString("title"));return true;});row.setOnClickListener(v->{popup.dismiss();showMatanBook(key,p);});}
   }
  }
 }
 void manageDutPages(String key,int current){
  org.json.JSONArray original=matanEntries(key);
  java.util.ArrayList<org.json.JSONObject> items=new java.util.ArrayList<>();
  for(int i=0;i<original.length();i++)items.add(original.optJSONObject(i));
  org.json.JSONObject active=original.optJSONObject(current);
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(12),dp(8),dp(12),dp(8));
  ScrollView scroll=new ScrollView(this);LinearLayout rows=new LinearLayout(this);rows.setOrientation(1);scroll.addView(rows);panel.addView(scroll,new LinearLayout.LayoutParams(-1,dp(320)));
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Susun Halaman").setView(panel).setNegativeButton("Batal",null).setPositiveButton("Selesai",null).create();
  Runnable[] refresh=new Runnable[1];
  java.util.function.IntConsumer save=(position)->{
   org.json.JSONArray result=new org.json.JSONArray();for(org.json.JSONObject item:items)result.put(item);
   int last=items.indexOf(active);if(last<0)last=0;
   if(!prefs.edit().putString(key,result.toString()).putInt("matan_last_"+key,last).putLong("updated_"+key,System.currentTimeMillis()).commit()){Toast.makeText(this,"Simpan gagal",Toast.LENGTH_LONG).show();return;}
   dialog.dismiss();if(position>=0){prefs.edit().putInt("matan_edit_field_"+key,0).apply();editMatanEntry(key,position);}else showMatanBook(key,last);
  };
  refresh[0]=()->{rows.removeAllViews();for(int i=0;i<items.size();i++){
   final int pos=i;org.json.JSONObject item=items.get(i);String title=item==null?"":item.optString("title");
   LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);rows.addView(row,new LinearLayout.LayoutParams(-1,-2));
   TextView label=text((i+1)+". "+(title.isEmpty()?dutLabels(key)[7]+" "+(i+1):title),14);label.setPadding(dp(4),dp(10),dp(4),dp(10));row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
   if(i>0)matanAction("↑","Pindah ke atas",row,()->{java.util.Collections.swap(items,pos,pos-1);refresh[0].run();});
   if(i+1<items.size())matanAction("↓","Pindah ke bawah",row,()->{java.util.Collections.swap(items,pos,pos+1);refresh[0].run();});
   if(prefs.getBoolean("dut_tree_"+key,isQuranDut(key))&&item!=null)matanAction("≡","Kumpulan halaman",row,()->dutGroupEditor(key,item,refresh[0]));
   matanAction("+","Sisip halaman",row,()->new AlertDialog.Builder(this).setTitle("Sisip halaman").setItems(new String[]{"Sebelum halaman ini","Selepas halaman ini"},(d,w)->{int at=pos+w;items.add(at,new org.json.JSONObject());save.accept(at);}).show());
  }};
  refresh[0].run();dialog.show();dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->save.accept(-1));
 }
 void showMatanIndex(String key){
  if(!isMatanBook(key)||prefs.getBoolean("deleted_"+key,false)){leaveMatanIndex();return;}
  org.json.JSONArray entries=matanEntries(key);
  LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setBackgroundColor(0xffffffff);page.setPadding(dp(16),0,dp(16),dp(8));
  LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);page.addView(top);
  TextView heading=text("Daftar Isi · "+entries.length()+" matan",14);heading.setTextColor(0xff777777);top.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
  matanAction("⚙","Tetapan bacaan",top,()->new AlertDialog.Builder(this).setTitle("Tetapan bacaan").setMultiChoiceItems(new String[]{"Open Last Read"},new boolean[]{prefs.getBoolean("matan_resume_"+key,false)},(d,w,checked)->prefs.edit().putBoolean("matan_resume_"+key,checked).apply()).setPositiveButton("Selesai",null).show());
  matanAction("+","Tambah matan",top,()->editMatanEntry(key,entries.length()));
  EditText search=new EditText(this);search.setSingleLine(true);search.setHint("Cari matan");search.setTextSize(14);page.addView(search,new LinearLayout.LayoutParams(-1,-2));
  ScrollView scroll=new ScrollView(this);page.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout list=new LinearLayout(this);list.setOrientation(1);scroll.addView(list);
  for(int n=0;n<entries.length();n++){final int pos=n;org.json.JSONObject item=entries.optJSONObject(n);String title=item==null?"":item.optString("title");TextView row=text((n+1)+". "+(title.isEmpty()?"Matan "+(n+1):title),16);row.setPadding(dp(8),dp(14),dp(8),dp(14));list.addView(row,new LinearLayout.LayoutParams(-1,-2));row.setOnClickListener(v->showMatanBook(key,pos));View line=new View(this);line.setBackgroundColor(0xffeeeeee);list.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));}
  search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence x,int a,int c,int f){}public void onTextChanged(CharSequence x,int a,int b,int c){for(int n=0;n<list.getChildCount();n+=2){TextView row=(TextView)list.getChildAt(n);int visible=row.getText().toString().toLowerCase(java.util.Locale.ROOT).contains(x.toString().toLowerCase(java.util.Locale.ROOT))?View.VISIBLE:View.GONE;row.setVisibility(visible);list.getChildAt(n+1).setVisibility(visible);}}public void afterTextChanged(android.text.Editable x){}});
  page.setFocusableInTouchMode(true);page.requestFocus();
  page.setTag("dut_frame");mountTafsirPage(prefs.getString("title_"+key,"Matan"),page,()->leaveMatanIndex());
 }
 void openMatanLastRead(String key){showMatanBook(key,prefs.getBoolean("matan_resume_"+key,false)?prefs.getInt("matan_last_"+key,0):0);}
 String publicationDates(String key){
  java.text.SimpleDateFormat format=new java.text.SimpleDateFormat("dd/MM/yyyy",java.util.Locale.getDefault());
  long created=prefs.getLong("created_"+key,0L),updated=prefs.getLong("updated_"+key,0L);
  return "Diterbitkan: "+(created>0?format.format(new java.util.Date(created)):"—")+"\nDikemas kini: "+(updated>0?format.format(new java.util.Date(updated)):"—");
 }
 void appendPublicationFooter(LinearLayout body,String key){appendInfoFooter(body,key,"");}
 void appendInfoFooter(LinearLayout body,String key,String extra){
  TextView toggle=text("Info ⌄",12);toggle.setTextColor(0xff687078);toggle.setGravity(Gravity.LEFT);toggle.setPadding(dp(4),dp(10),dp(4),dp(8));body.addView(toggle,new LinearLayout.LayoutParams(-1,-2));
  String details=(key.startsWith("m_")?"Maktabah":"Nota")+" · "+prefs.getString("cat_"+key,"Tanpa kategori")+"\n"+(extra.isEmpty()?"":extra+"\n")+publicationDates(key);
  TextView info=text(details,12);info.setTextColor(0xff687078);info.setGravity(Gravity.LEFT);info.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);info.setPadding(dp(4),0,dp(4),dp(8));info.setVisibility(View.GONE);body.addView(info,new LinearLayout.LayoutParams(-1,-2));
  toggle.setClickable(true);toggle.setFocusable(true);
  toggle.setOnClickListener(v->{
   boolean opening=info.getVisibility()!=View.VISIBLE;
   info.setVisibility(opening?View.VISIBLE:View.GONE);toggle.setText(opening?"Info ⌃":"Info ⌄");
   body.requestLayout();
   if(opening)info.postDelayed(()->{
    if(info.getVisibility()!=View.VISIBLE||!info.isAttachedToWindow())return;
    android.graphics.Rect visible=new android.graphics.Rect(0,0,info.getWidth(),info.getHeight());
    info.requestRectangleOnScreen(visible,false);
    android.view.ViewParent parent=info.getParent();
    while(parent!=null){if(parent instanceof ScrollView){((ScrollView)parent).fullScroll(View.FOCUS_DOWN);break;}parent=parent.getParent();}
   },120);
  });
 }
 void showMatanBook(String key,int requested){showMatanBook(key,requested,-1);}
 void showMatanBook(String key,int requested,int editing){
 if(prefs.getBoolean("matan_scroll_"+key,false)){if(editing>=0)editScrollMatan(key,editing,false);else showScrollMatan(key,requested);return;}
  collectionSource=key;
  if(!isMatanBook(key)||prefs.getBoolean("deleted_"+key,false)){leaveTafsirPage();return;}
  org.json.JSONArray entries=matanEntries(key);int count=entries.length();int index=Math.max(0,Math.min(requested,count-1));
  if(editing<0&&count>0){prefs.edit().putInt("matan_last_"+key,index).apply();recordMatanRead(key,index,entries.optJSONObject(index),prefs.getBoolean("matan_reading_"+key,false)?0:prefs.getInt("matan_active_section_"+key,0));}
  LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setBackgroundColor(0xffffffff);page.setPadding(dp(editing>=0?6:12),0,dp(editing>=0?6:12),dp(8));

  org.json.JSONObject current=entries.optJSONObject(index);
  String currentTitle=current==null?"":current.optString("title");
  String bookTitle=prefs.getString("title_"+key,"Matan");TextView indexTitle=text(bookTitle+" — "+(count==0?dutLabels(key)[6]:(index+1)+". "+(currentTitle.isEmpty()?dutLabels(key)[7]:currentTitle)),11);indexTitle.setTextColor(0xff999999);indexTitle.setMaxLines(1);indexTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);indexTitle.setPadding(dp(4),dp(3),dp(4),dp(3));
  LinearLayout dropdown=new LinearLayout(this);dropdown.setOrientation(1);android.graphics.drawable.GradientDrawable popupBg=pageGlow(0xfffdfcf9,0xffcbb77e,16);dropdown.setPadding(dp(12),dp(8),dp(12),dp(8));
  android.widget.PopupWindow popup=new android.widget.PopupWindow(dropdown,-1,-2,true);popup.setBackgroundDrawable(popupBg);popup.setOutsideTouchable(true);popup.setElevation(dp(5));popup.setInputMethodMode(android.widget.PopupWindow.INPUT_METHOD_NEEDED);
  
  LinearLayout indexBar=new LinearLayout(this);dropdown.addView(indexBar);TextView indexLabel=text((dutLabels(key)[6])+" ("+count+")",14);indexBar.addView(indexLabel,new LinearLayout.LayoutParams(0,-2,1));matanAction("⚙","Tetapan indeks",indexBar,()->{popup.dismiss();dutIndexSettings(key,index);});matanAction("↕","Susun Halaman",indexBar,()->{popup.dismiss();manageDutPages(key,index);});matanAction("+","Tambah "+dutLabels(key)[7],indexBar,()->{popup.dismiss();dutAddPage(key,index,count);});
  EditText search=new EditText(this);search.setSingleLine(true);search.setHint("Cari "+dutLabels(key)[7]);android.graphics.drawable.GradientDrawable searchBg=new android.graphics.drawable.GradientDrawable();searchBg.setColor(0xfff3f4f1);searchBg.setCornerRadius(dp(12));searchBg.setStroke(dp(1),0xffe5e8e3);search.setBackground(searchBg);search.setPadding(dp(12),dp(8),dp(12),dp(8));dropdown.addView(search);
  ScrollView indexScroll=new ScrollView(this);indexScroll.setVerticalScrollBarEnabled(false);dropdown.addView(indexScroll,new LinearLayout.LayoutParams(-1,dp(220)));LinearLayout list=new LinearLayout(this);list.setOrientation(1);indexScroll.addView(list);
  if(prefs.getBoolean("dut_tree_"+key,isQuranDut(key))){
   java.util.Set<String> expanded=new java.util.HashSet<>();org.json.JSONObject selectedItem=entries.optJSONObject(index);if(selectedItem!=null){String[] g=dutPageGroups(key,selectedItem);expanded.add("A:"+g[0]);expanded.add("A:"+g[0]+" / "+g[1]);}
   dutTreeRows(key,list,entries,index,popup,"",expanded);
   search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence x,int a,int c,int f){}public void onTextChanged(CharSequence x,int a,int b,int c){dutTreeRows(key,list,entries,index,popup,x.toString().toLowerCase(java.util.Locale.ROOT),expanded);}public void afterTextChanged(android.text.Editable x){}});
  }else{
  for(int n=0;n<count;n++){final int p=n;org.json.JSONObject entry=entries.optJSONObject(n);String title=entry==null?"":entry.optString("title");TextView row=text((n+1)+". "+(title.isEmpty()?dutLabels(key)[7]+" "+(n+1):title),15);android.graphics.drawable.GradientDrawable rowBg=new android.graphics.drawable.GradientDrawable();rowBg.setColor(n==index?0xffe7f2eb:0xfffdfcf9);rowBg.setCornerRadius(dp(8));rowBg.setStroke(dp(1),n==index?0xffdcebe0:0xfff0efeb);row.setBackground(rowBg);row.setPadding(dp(10),dp(7),dp(10),dp(7));LinearLayout.LayoutParams rowParams=new LinearLayout.LayoutParams(-1,-2);rowParams.topMargin=dp(2);list.addView(row,rowParams);row.setOnClickListener(v->{popup.dismiss();showMatanBook(key,p);});}
  search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence x,int a,int c,int f){}public void onTextChanged(CharSequence x,int a,int b,int c){for(int n=0;n<list.getChildCount();n++){TextView row=(TextView)list.getChildAt(n);row.setVisibility(row.getText().toString().toLowerCase(java.util.Locale.ROOT).contains(x.toString().toLowerCase(java.util.Locale.ROOT))?View.VISIBLE:View.GONE);}}public void afterTextChanged(android.text.Editable x){}});
  
  }
  LinearLayout modes=new LinearLayout(this);page.addView(modes);
  final boolean continuous=prefs.getBoolean("matan_scroll_"+key,false);
  boolean reading=continuous?editing<0:prefs.getBoolean("matan_reading_"+key,false);
  if(continuous)modes.setVisibility(View.GONE);
  String[] modeNames={"▤  "+dutLabels(key)[0],"▥  "+dutLabels(key)[1]};
  for(int m=0;m<2;m++){
   final boolean read=m==1;boolean active=reading==read;
   LinearLayout tab=new LinearLayout(this);tab.setOrientation(1);modes.addView(tab,new LinearLayout.LayoutParams(0,-2,1));
   TextView label=text(modeNames[m],14);label.setGravity(Gravity.CENTER);label.setPadding(0,dp(7),0,dp(7));label.setTextColor(active?0xff1684bd:0xff777777);tab.addView(label);
   View underline=new View(this);underline.setBackgroundColor(active?0xff1684bd:0xffeeeeee);tab.addView(underline,new LinearLayout.LayoutParams(-1,dp(2)));
   tab.setOnClickListener(v->{prefs.edit().putBoolean("matan_reading_"+key,read).apply();showMatanBook(key,index);});
  }
  page.addView(indexTitle,new LinearLayout.LayoutParams(-1,-2));
  LinearLayout fixedToolbar=new LinearLayout(this);if(editing>=0){page.addView(fixedToolbar,new LinearLayout.LayoutParams(-1,-2));View toolbarLine=new View(this);toolbarLine.setBackgroundColor(0xffeeeeee);page.addView(toolbarLine,new LinearLayout.LayoutParams(-1,dp(1)));}
  ScrollView scroll=new ScrollView(this){
   float startX,startY;long startTime;boolean eligible;
   @Override public boolean dispatchTouchEvent(android.view.MotionEvent e){
    int action=e.getActionMasked();
    if(action==android.view.MotionEvent.ACTION_DOWN){startX=e.getX();startY=e.getY();startTime=e.getEventTime();eligible=!reading&&editing<0&&!matanHasSelection(this);}
    if(action==android.view.MotionEvent.ACTION_POINTER_DOWN||action==android.view.MotionEvent.ACTION_CANCEL)eligible=false;
    if(action==android.view.MotionEvent.ACTION_MOVE&&Math.abs(e.getY()-startY)>dp(35)&&Math.abs(e.getY()-startY)>Math.abs(e.getX()-startX))eligible=false;
    if(action==android.view.MotionEvent.ACTION_UP&&eligible&&!matanHasSelection(this)&&e.getEventTime()-startTime<500){
     float dx=e.getX()-startX,dy=e.getY()-startY;int next=index+(dx<0?1:-1);
     if(Math.abs(dx)>dp(75)&&Math.abs(dx)>2*Math.abs(dy)&&next>=0&&next<count){
      android.view.MotionEvent cancel=android.view.MotionEvent.obtain(e);cancel.setAction(android.view.MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();post(()->showMatanBook(key,next));return true;
     }
    }
    return super.dispatchTouchEvent(e);
   }
  };page.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout body=new LinearLayout(this);body.setOrientation(1);scroll.addView(body);
  LinearLayout bottomActions=new LinearLayout(this);bottomActions.setGravity(Gravity.CENTER_VERTICAL);java.util.ArrayList<View> blocks=new java.util.ArrayList<>();java.util.ArrayList<Integer> positions=new java.util.ArrayList<>();final int[] visibleIndex={index};
  View target=null;
  if(count==0){body.addView(text("Belum ada topik. Tekan +.",16));}
  for(int n=0;n<count;n++){
   if(!reading&&n!=index&&n!=editing)continue;
   final int position=n;
   org.json.JSONObject item=entries.optJSONObject(n);if(item==null)continue;
   LinearLayout block=new LinearLayout(this);block.setOrientation(1);block.setPadding(dp(n==editing?2:8),dp(12),dp(n==editing?2:8),dp(12));body.addView(block);blocks.add(block);positions.add(n);
   if(continuous&&editing<0){block.setPadding(dp(8),dp(3),dp(8),dp(6));block.setBackground(rounded(0xfffcfdfa,0xffdce5dc,10));LinearLayout.LayoutParams cardParams=(LinearLayout.LayoutParams)block.getLayoutParams();cardParams.bottomMargin=dp(8);block.setLayoutParams(cardParams);}
   if(n==index)target=block;
   if(n==editing){inlineMatanEditor(key,n,block,fixedToolbar);continue;}
   LinearLayout header=reading?new LinearLayout(this):bottomActions;header.setGravity(Gravity.CENTER_VERTICAL);
   if(reading&&!continuous){TextView title=text((n+1)+". "+item.optString("title"),14);title.setTextColor(0xff222222);title.setTypeface(title.getTypeface(),android.graphics.Typeface.BOLD);block.addView(title,0,new LinearLayout.LayoutParams(-1,-2));}
   if(continuous&&editing<0){boolean green=n%2==0;LinearLayout tools=new LinearLayout(this);tools.setGravity(Gravity.CENTER_VERTICAL);tools.setPadding(dp(4),0,dp(2),0);block.addView(tools);TextView serial=text(String.format(java.util.Locale.US,"%02d",n+1),20);serial.setTypeface(serial.getTypeface(),android.graphics.Typeface.BOLD);serial.setTextColor(green?0xff47745d:0xff92743b);serial.setPadding(0,0,dp(6),0);tools.addView(serial,new LinearLayout.LayoutParams(-2,-2));TextView label=text(item.optString("title"),12);label.setTextColor(0xff748078);tools.addView(label,new LinearLayout.LayoutParams(0,-2,1));TextView mastery=text("",18);mastery.setGravity(Gravity.CENTER);mastery.setIncludeFontPadding(false);tools.addView(mastery,new LinearLayout.LayoutParams(dp(40),dp(33)));updateMyNoteMastery(mastery,item.optInt("mastery",0));mastery.setOnClickListener(v->{try{int next=(item.optInt("mastery",0)+1)%3;item.put("mastery",next);prefs.edit().putString(key,entries.toString()).apply();updateMyNoteMastery(mastery,next);}catch(org.json.JSONException ignored){}});View more=action("⋮",tools,()->new AlertDialog.Builder(this).setItems(new String[]{"Edit matan","Edit syarah Melayu","Edit syarah Arab","Edit nota","Susun / padam matan"},(d,w)->{if(w==4)manageDutPages(key,position);else{prefs.edit().putInt("matan_edit_field_"+key,w).apply();editMatanEntry(key,position);}}).show());more.setLayoutParams(new LinearLayout.LayoutParams(dp(32),dp(30)));myNoteFlatIcon(more,20);View accent=new View(this);accent.setBackgroundColor(green?0xfffd8c73:0xff00b0ff);LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,Math.max(1,Math.round(getResources().getDisplayMetrics().density*0.5f)));ap.setMargins(dp(4),0,dp(4),dp(3));block.addView(accent,ap);}
   LinearLayout content=new LinearLayout(this);content.setOrientation(1);block.addView(content);
   LinearLayout original=new LinearLayout(this);original.setOrientation(1);content.addView(original);
   TextView arabic=matanReadingText(item.optString("arabic"),true);original.addView(arabic);
   if(key.equals("m_demo_ajurrumiyyah_pdf_v1")){TextView heading=matanReadingText(item.optString("title"),true);heading.setTextColor(0xffa42e2e);heading.setGravity(Gravity.CENTER);heading.setTypeface(heading.getTypeface(),android.graphics.Typeface.BOLD);original.addView(heading,0);android.graphics.drawable.GradientDrawable matanBorder=new android.graphics.drawable.GradientDrawable();matanBorder.setColor(0xffffffff);matanBorder.setStroke(dp(1),0xffbbbbbb);arabic.setBackground(matanBorder);arabic.setTextColor(0xff2786b6);arabic.setPadding(dp(8),dp(8),dp(8),dp(8));TextView explanation=matanReadingText(item.optString("syarah_arab"),true);explanation.setTextColor(0xff222222);original.addView(explanation);}
   TextView translation=matanReadingText(item.optString("translation"),false);original.addView(translation);if(!item.optString("arabic").trim().isEmpty()&&!item.optString("translation").trim().isEmpty())dutDivider(original,original.indexOfChild(translation));if(item.optString("arabic").trim().isEmpty()&&item.optString("translation").trim().isEmpty()){arabic.setVisibility(View.GONE);translation.setVisibility(View.GONE);TextView empty=text("Belum diisi",12);empty.setPadding(0,dp(2),0,dp(4));original.addView(empty);}else{if(item.optString("arabic").trim().isEmpty())arabic.setVisibility(View.GONE);if(item.optString("translation").trim().isEmpty())translation.setVisibility(View.GONE);}
   if(!item.optString("source").trim().isEmpty()){TextView source=text(item.optString("source"),12);source.setTextColor(0xff666666);source.setGravity(reading?Gravity.CENTER:Gravity.RIGHT);if(!item.optString("arabic").trim().isEmpty()||!item.optString("translation").trim().isEmpty())dutDivider(original,original.getChildCount());original.addView(source);}
   String[] dl=dutLabels(key);String[] names={dl[2],dl[3],dl[4],dl[5]};
   String[] values={item.optString("arabic")+"\n"+item.optString("translation"),item.optString("syarah"),item.optString("syarah_arab"),item.optString("notes")};
   String[] glyphs={"matan-book","matan-translate","matan-arab","matan-note"};
   View[] panels=new View[4];panels[0]=original;
   for(int j=1;j<4;j++){LinearLayout detail=new LinearLayout(this);detail.setOrientation(1);TextView label=text(names[j],12);label.setTextColor(0xff777777);detail.addView(label);TextView detailText=matanReadingText(values[j].isEmpty()?"Belum diisi":values[j],j==2);if(key.equals("m_demo_ajurrumiyyah_pdf_v1")&&j==2)detailText.setTextColor(0xff222222);if(values[j].isEmpty()){detailText.setTextIsSelectable(false);detailText.setTextColor(0xff999999);final int mode=j;detailText.setOnClickListener(v->{prefs.edit().putInt("matan_edit_field_"+key,mode).apply();editMatanEntry(key,position);});}detail.addView(detailText);detail.setVisibility(View.GONE);content.addView(detail);panels[j]=detail;}
   if(continuous&&editing<0){
    LinearLayout tools=new LinearLayout(this);tools.setGravity(Gravity.CENTER_VERTICAL);block.addView(tools);
    TextView toggle=text("Huraian  ⌄",14);toggle.setTextColor(0xff216e4e);toggle.setPadding(dp(8),dp(10),dp(8),dp(10));tools.addView(toggle,new LinearLayout.LayoutParams(0,-2,1));
    toggle.setOnClickListener(v->{boolean open=panels[1].getVisibility()!=View.VISIBLE;for(int j=1;j<4;j++)panels[j].setVisibility(open?View.VISIBLE:View.GONE);toggle.setText(open?"Huraian  ⌃":"Huraian  ⌄");});
    for(TextView field:new TextView[]{arabic,translation}){field.setTextColor(0xff303c43);field.setPadding(dp(4),dp(4),dp(4),0);applySharedTextMetrics(field);}
    toggle.setPadding(dp(4),dp(4),dp(4),dp(4));
    continue;
   }
   final int[] active={reading?0:Math.max(0,Math.min(3,prefs.getInt("matan_active_section_"+key,0)))};TextView[] buttons=new TextView[4];
   for(int j:new int[]{0,2,1,3}){final int mode=j;buttons[j]=matanAction(glyphs[j],names[j],header,()->{active[0]=mode;if(!reading)prefs.edit().putInt("matan_active_section_"+key,mode).apply();recordMatanRead(key,position,item,mode);for(int k=0;k<4;k++){panels[k].setVisibility(k==mode?View.VISIBLE:View.GONE);buttons[k].setTextColor(k==mode?0xff1684bd:0xff999999);}});panels[j].setVisibility(j==active[0]?View.VISIBLE:View.GONE);buttons[j].setTextColor(j==active[0]?0xff1684bd:0xff999999);buttons[j].setMinWidth(dp(30));buttons[j].setPadding(0,0,0,0);buttons[j].setLayoutParams(new LinearLayout.LayoutParams(0,dp(44),1));}
   TextView copy=matanAction("matan-copy","Salin",header,()->{android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);clipboard.setPrimaryClip(android.content.ClipData.newPlainText(names[active[0]],values[active[0]]));});
   TextView edit=matanAction("matan-edit","Edit",header,()->{prefs.edit().putInt("matan_edit_field_"+key,active[0]).apply();editMatanEntry(key,position);});
   for(TextView v:new TextView[]{copy,edit}){v.setMinWidth(dp(30));v.setPadding(0,0,0,0);v.setLayoutParams(new LinearLayout.LayoutParams(0,dp(44),1));}
   if(reading){TextView more=matanAction("⋯","Pilihan "+dutLabels(key)[7],original,()->{String[] choices={"Salin "+dutLabels(key)[7],"Edit "+dutLabels(key)[7]};new AlertDialog.Builder(this).setItems(choices,(d,w)->{if(w==0)copy.performClick();else edit.performClick();}).show();});more.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);}
   View line=new View(this);line.setBackgroundColor(0xffdddddd);body.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));
  }
  if(editing<0)appendPublicationFooter(body,key);
  if(editing<0){
   View divider=new View(this);divider.setBackgroundColor(0xffeeeeee);page.addView(divider,new LinearLayout.LayoutParams(-1,dp(1)));
   if(!reading)page.addView(bottomActions,new LinearLayout.LayoutParams(-1,-2));
   LinearLayout navigation=new LinearLayout(this);navigation.setGravity(Gravity.CENTER_VERTICAL);page.addView(navigation,new LinearLayout.LayoutParams(-1,-2));
   android.widget.SeekBar slider=new android.widget.SeekBar(this);slider.setMax(reading?1000:Math.max(0,count-1));slider.setProgress(reading?0:index);slider.setProgressTintList(android.content.res.ColorStateList.valueOf(0xff1684bd));slider.setThumbTintList(android.content.res.ColorStateList.valueOf(0xff1684bd));slider.setContentDescription("Kedudukan bacaan");navigation.addView(slider,new LinearLayout.LayoutParams(0,dp(40),1));
   final boolean[] dragging={false};
   slider.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(android.widget.SeekBar b){dragging[0]=true;}public void onProgressChanged(android.widget.SeekBar b,int progress,boolean user){if(user&&reading)scroll.scrollTo(0,Math.round(Math.max(0,body.getHeight()-scroll.getHeight())*progress/1000f));}public void onStopTrackingTouch(android.widget.SeekBar b){dragging[0]=false;if(!reading&&count>0&&b.getProgress()!=index)showMatanBook(key,b.getProgress());}});
   if(reading)scroll.setOnScrollChangeListener((v,x,y,ox,oy)->{int range=Math.max(0,body.getHeight()-scroll.getHeight());if(!dragging[0])slider.setProgress(range==0?0:Math.round(1000f*y/range));int pos=0;for(int k=0;k<blocks.size();k++){if(matanScrollTop(blocks.get(k),body)>y+dp(12))break;pos=positions.get(k);}int previous=visibleIndex[0];visibleIndex[0]=pos;org.json.JSONObject item=entries.optJSONObject(pos);if(previous!=pos)recordMatanRead(key,pos,item,0);String title=item==null?"":item.optString("title");indexTitle.setText(bookTitle+" — "+(pos+1)+". "+(title.isEmpty()?dutLabels(key)[7]:title));});
   TextView zoom=matanAction("matan-size","Saiz bacaan: sekali besar, dua kali kecil",navigation,()->{});
   final android.os.Handler zoomHandler=new android.os.Handler(android.os.Looper.getMainLooper());
   final Runnable enlarge=()->changeDutReadingSize(body,1);
   final long[] lastTap={0};
   zoom.setOnClickListener(v->{long now=android.os.SystemClock.uptimeMillis();if(lastTap[0]!=0&&now-lastTap[0]<=android.view.ViewConfiguration.getDoubleTapTimeout()){zoomHandler.removeCallbacks(enlarge);lastTap[0]=0;changeDutReadingSize(body,-1);}else{lastTap[0]=now;zoomHandler.postDelayed(enlarge,android.view.ViewConfiguration.getDoubleTapTimeout());}});
   zoom.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){public void onViewAttachedToWindow(View v){}public void onViewDetachedFromWindow(View v){zoomHandler.removeCallbacks(enlarge);}});
   matanAction("⚙","Tetapan bacaan",navigation,()->new AlertDialog.Builder(this).setTitle("Tetapan DUT").setItems(new String[]{"Penamaan Subjek","Tetapan bacaan","Open Last Read","Latar belakang (BG)"},(d,w)->{if(w==0)showDutLabels(key,visibleIndex[0]);else if(w==1)showReaderSettings(key);else if(w==3)new AlertDialog.Builder(this).setTitle("Latar belakang DUT").setSingleChoiceItems(new String[]{"BG 1 — Putih (Default)","BG 2 — Nota"},prefs.getBoolean("dut_note_bg",false)?1:0,(dg,i)->{prefs.edit().putBoolean("dut_note_bg",i==1).apply();dg.dismiss();showMatanBook(key,visibleIndex[0]);}).setNegativeButton("Batal",null).show();else new AlertDialog.Builder(this).setTitle("Open Last Read").setMultiChoiceItems(new String[]{"Open Last Read"},new boolean[]{prefs.getBoolean("matan_resume_"+key,false)},(dg,i,checked)->prefs.edit().putBoolean("matan_resume_"+key,checked).apply()).setPositiveButton("Selesai",null).show();}).show());
   matanAction("☰",dutLabels(key)[6],navigation,()->{if(popup.isShowing())popup.dismiss();else{popup.setWidth(Math.min(page.getWidth(),dp(360)));popup.showAtLocation(page,Gravity.BOTTOM|Gravity.RIGHT,dp(12),dp(100)+Math.max(0,page.getRootView().getHeight()-page.getHeight()-page.getTop()));}});
   matanAction("+","Tambah "+dutLabels(key)[7],navigation,()->dutAddPage(key,visibleIndex[0],count));
  }
  if(continuous&&editing<0){
   final int[] columns={1};
   body.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
    int desired=(r-l)>=dp(440)?2:1;if(desired==columns[0])return;
    final int anchor=visibleIndex[0];columns[0]=desired;
    body.post(()->{if(!body.isAttachedToWindow())return;
     for(View card:blocks){android.view.ViewGroup parent=(android.view.ViewGroup)card.getParent();if(parent!=null)parent.removeView(card);}
     for(int k=body.getChildCount()-1;k>=0;k--)if("matan_scroll_row".equals(body.getChildAt(k).getTag()))body.removeViewAt(k);
     LinearLayout row=null;
     for(int k=0;k<blocks.size();k++){View card=blocks.get(k);if(desired==1){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);body.addView(card,k,lp);}else{if(k%2==0){row=new LinearLayout(this);row.setTag("matan_scroll_row");row.setGravity(Gravity.TOP);body.addView(row,k/2,new LinearLayout.LayoutParams(-1,-2));}LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(3),0,dp(3),dp(8));row.addView(card,lp);if(k==blocks.size()-1&&k%2==0)row.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));}}
     scroll.post(()->{int at=positions.indexOf(anchor);if(at>=0)scroll.scrollTo(0,matanScrollTop(blocks.get(at),body));});
    });
   });
  }
  final View jump=target;if(jump!=null&&index>0)scroll.post(()->scroll.scrollTo(0,matanScrollTop(jump,body)));
  if(continuous&&editing<0){page.setPadding(dp(12),0,dp(12),dp(12));indexTitle.setVisibility(View.GONE);page.setBackgroundColor(android.graphics.Color.TRANSPARENT);mountTafsirPage(bookTitle,page,()->leaveMatanIndex());return;}
  tafsirPageActive=true;tafsirPageBack=()->{if(editing>=0)showMatanBook(key,index);else leaveMatanIndex();};root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xffffffff);root.addView(dutPageFrame(page,editing<0&&prefs.getBoolean("dut_note_bg",false)),new LinearLayout.LayoutParams(-1,0,1));setContentView(root);applySystemBarInsets(root);
 }
 int matanScrollTop(View child,View ancestor){int top=0;View current=child;while(current!=ancestor){top+=current.getTop();if(!(current.getParent() instanceof View))break;current=(View)current.getParent();}return top;}
 LinearLayout dutPageFrame(LinearLayout page){return dutPageFrame(page,false);}
 LinearLayout dutPageFrame(LinearLayout page,boolean noteBg){
  LinearLayout outer=new LinearLayout(this);outer.setOrientation(1);outer.setPadding(dp(6),dp(6),dp(6),dp(6));outer.setBackgroundColor(0xffffffff);
  android.graphics.drawable.GradientDrawable border=noteBg?new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{0xffe6f2e9,0xfffdfdf9,0xfffff5d9}):new android.graphics.drawable.GradientDrawable();if(!noteBg)border.setColor(0xffffffff);border.setStroke(dp(1),0xffcbb77e);border.setCornerRadius(dp(5));
  page.setBackground(border);page.setClipToOutline(true);applyOuterFlare(page,5);
  hideDutVerticalScrollbars(page);
  outer.addView(page,new LinearLayout.LayoutParams(-1,0,1));return outer;
 }
 void changeDutReadingSize(View body,int delta){
  int old=Math.max(0,Math.min(4,prefs.getInt("dut_reader_font_level_v2",1))),next=Math.max(0,Math.min(4,old+delta));
  if(old==next)return;
  prefs.edit().putInt("dut_reader_font_level_v2",next).apply();
  int[] sizes={15,16,18,20,22};resizeDutReadingViews(body,(float)sizes[next]/sizes[old]);
 }
 void resizeDutReadingViews(View v,float ratio){
  if(v instanceof TextView&&"dut_reading_text".equals(v.getTag())){TextView t=(TextView)v;t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,t.getTextSize()*ratio);}
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++)resizeDutReadingViews(g.getChildAt(i),ratio);}
 }
 void hideDutVerticalScrollbars(View v){
  v.setVerticalScrollBarEnabled(false);
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++)hideDutVerticalScrollbars(g.getChildAt(i));}
 }
 boolean matanHasSelection(View v){
  if(v instanceof TextView){TextView t=(TextView)v;if(t.hasSelection())return true;}
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++)if(matanHasSelection(g.getChildAt(i)))return true;}
  return false;
 }
 void configureDutAlignment(TextView view,boolean arabicDefault){
  view.setGravity(Gravity.TOP|Gravity.START);
  view.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_START);
  view.setTextDirection(arabicDefault?View.TEXT_DIRECTION_FIRST_STRONG_RTL:View.TEXT_DIRECTION_FIRST_STRONG_LTR);
 }
 TextView matanReadingText(String value,boolean arabic){
  TextView v=text(value,16);v.setTag("dut_reading_text");applySharedTextMetrics(v);v.setTextSize(new int[]{15,16,18,20,22}[Math.max(0,Math.min(4,prefs.getInt("dut_reader_font_level_v2",1)))]);android.text.SpannableString styled=new android.text.SpannableString(matanFormattedText(value));applyReaderAmiri(styled);v.setText(styled);configureDutAlignment(v,arabic);v.setTextColor(arabic?0xff176b47:0xff222222);v.setTextIsSelectable(true);collectionSelection(v,collectionSource);v.setPadding(0,dp(12),0,dp(12));return v;
 }
 void matanPlaceholder(String kind,String label,LinearLayout parent){
  View icon=new View(this){
   @Override protected void onDraw(android.graphics.Canvas c){
    super.onDraw(c);c.save();c.translate((getWidth()-dp(20))/2f,(getHeight()-dp(20))/2f);c.scale(dp(20)/24f,dp(20)/24f);
    android.graphics.Paint p=new android.graphics.Paint(3);p.setColor(0xff999999);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(1.6f);p.setStrokeJoin(android.graphics.Paint.Join.ROUND);
    android.graphics.Path a=new android.graphics.Path();
    if(kind.equals("play")){a.moveTo(7,4);a.lineTo(19,12);a.lineTo(7,20);a.close();c.drawPath(a,p);}
    else if(kind.equals("bookmark")){a.moveTo(6,3);a.lineTo(18,3);a.lineTo(18,21);a.lineTo(12,17);a.lineTo(6,21);a.close();c.drawPath(a,p);c.drawLine(9,9,15,9,p);c.drawLine(12,6,12,12,p);}
    else if(kind.equals("share")){c.drawCircle(5,12,2.5f,p);c.drawCircle(19,5,2.5f,p);c.drawCircle(19,19,2.5f,p);c.drawLine(7,11,16,6,p);c.drawLine(7,13,16,18,p);}
    else {p.setStyle(android.graphics.Paint.Style.FILL);for(int x=5;x<=19;x+=7)c.drawCircle(x,12,1.6f,p);}
    c.restore();
   }
  };icon.setContentDescription(label+" (belum aktif)");parent.addView(icon,new LinearLayout.LayoutParams(dp(32),dp(44)));
 }
 TextView matanAction(String label,String description,LinearLayout parent,Runnable run){
  TextView v=label.startsWith("matan-")?new TextView(this){
   @Override protected void onDraw(android.graphics.Canvas c){
    super.onDraw(c);c.save();c.translate((getWidth()-dp(22))/2f,(getHeight()-dp(22))/2f);c.scale(dp(22)/24f,dp(22)/24f);
    android.graphics.Paint p=new android.graphics.Paint(3);p.setColor(getCurrentTextColor());p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(1.5f);p.setStrokeJoin(android.graphics.Paint.Join.ROUND);p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
    if(label.equals("matan-book")||label.equals("matan-arab")){c.drawRoundRect(3,4,21,20,2,2,p);c.drawLine(12,4,12,20,p);c.drawLine(6,8,9,8,p);c.drawLine(15,8,18,8,p);c.drawLine(6,12,9,12,p);c.drawLine(15,12,18,12,p);if(label.equals("matan-arab"))c.drawLine(15,16,18,16,p);}
    else if(label.equals("matan-translate")){android.graphics.Path q=new android.graphics.Path();q.moveTo(3,4);q.lineTo(21,4);q.lineTo(21,17);q.lineTo(9,17);q.lineTo(4,21);q.lineTo(4,17);q.lineTo(3,17);q.close();c.drawPath(q,p);c.drawLine(7,8,17,8,p);c.drawLine(7,11,17,11,p);c.drawLine(7,14,13,14,p);}
    else if(label.equals("matan-note")){c.drawRoundRect(5,3,20,21,2,2,p);c.drawLine(3,7,7,7,p);c.drawLine(3,12,7,12,p);c.drawLine(3,17,7,17,p);c.drawLine(10,8,16,8,p);c.drawLine(10,12,16,12,p);c.drawLine(10,16,14,16,p);}
    else if(label.equals("matan-size")){c.drawLine(2,19,7,6,p);c.drawLine(7,6,12,19,p);c.drawLine(4,14,10,14,p);c.drawLine(13,19,17,10,p);c.drawLine(17,10,21,19,p);c.drawLine(15,16,19,16,p);}
    else if(label.equals("matan-copy")){c.drawRoundRect(8,8,21,21,2,2,p);c.drawLine(3,15,3,3,p);c.drawLine(3,3,15,3,p);}
    else {c.drawLine(4,20,8,19,p);c.drawLine(8,19,21,6,p);c.drawLine(21,6,17,2,p);c.drawLine(17,2,4,15,p);c.drawLine(4,15,4,20,p);c.drawLine(14,5,18,9,p);}
    c.restore();
   }
  }:text(label,16);v.setTextColor(0xff777777);v.setGravity(Gravity.CENTER);v.setMinWidth(dp(44));v.setMinHeight(dp(44));v.setPadding(dp(8),0,dp(8),0);v.setContentDescription(description);v.setOnClickListener(w->run.run());parent.addView(v);return v;
 }
 boolean isTafsirBook(String key){return key!=null&&key.startsWith("m_")&&"tafsir-v1".equals(prefs.getString("book_template_"+key,""));}
 void showTafsirIndex(){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(16),dp(8),dp(16),dp(8));
  EditText name=new EditText(this);name.setSingleLine(true);name.setHint("Nama kitab");panel.addView(name);
  EditText author=new EditText(this);author.setSingleLine(true);author.setHint("Pengarang");panel.addView(author);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Cipta kitab Tafsir").setView(panel).setNeutralButton("Lihat indeks",(d,w)->showTafsirIndex(null)).setNegativeButton("Batal",null).setPositiveButton("Cipta",null).create();
  dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(w->{
   String title=name.getText().toString().trim();if(title.isEmpty()){name.setError("Masukkan nama kitab");return;}
   String key="m_"+java.util.UUID.randomUUID().toString();
   boolean ok=prefs.edit().putString(key,"").putString("title_"+key,title).putString("cat_"+key,"Kitab-Kitab › Tafsir").putString("book_author_"+key,author.getText().toString().trim()).putString("book_template_"+key,"tafsir-v1").putLong("created_"+key,System.currentTimeMillis()).putLong("updated_"+key,System.currentTimeMillis()).commit();
   if(ok){dialog.dismiss();openSection(true);showTafsirIndex(key);}else Toast.makeText(this,"Simpan gagal",Toast.LENGTH_LONG).show();
  }));dialog.show();
 }
 private boolean tafsirPageActive=false;
 private Runnable tafsirPageBack=null;
 private String tafsirPageBook=null;
 private int tafsirPageSurah=0;
 void mountTafsirPage(String title,LinearLayout content,Runnable back){
  tafsirPageActive=true;tafsirPageBack=back;
  root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xfffaf9f4);
  LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(12),dp(8),dp(12),dp(8));
  TextView backButton=text("‹",28);backButton.setContentDescription("Kembali");backButton.setPadding(dp(12),dp(4),dp(16),dp(4));backButton.setOnClickListener(v->back.run());bar.addView(backButton);
  TextView heading=text(title,19);heading.setTextColor(0xff176b47);bar.addView(heading,new LinearLayout.LayoutParams(0,-2,1));root.addView(bar);
  root.addView("dut_frame".equals(content.getTag())?dutPageFrame(content):content,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);applySystemBarInsets(root);
 }
 void leaveTafsirPage(){
  tafsirPageActive=false;tafsirPageBook=null;tafsirPageSurah=0;selected=null;openSection(true);
 }
 boolean isTafsirVerseKey(String key){return key!=null&&key.startsWith("tafsir_verse_")&&key.lastIndexOf('_')>13;}
 String tafsirParentKey(String key){return key.substring("tafsir_verse_".length(),key.lastIndexOf('_'));}
 String tafsirStorageKey(String bookKey,TafsirIndex.Verse verse){return "tafsir_verse_"+bookKey+"_"+verse.reference();}
 void editTafsirVerse(String key){
  if(!prefs.contains(key))prefs.edit().putString(key,"").apply();
  tafsirPageActive=false;
  edit(key);
 }
 void openSharedTafsirVerse(String key,boolean editing){
  String book=tafsirParentKey(key);if(!isTafsirBook(book)){openSection(true);return;}
  String[] parts=key.substring(key.lastIndexOf('_')+1).split(":");
  int surah=Integer.parseInt(parts[0]),verse=Integer.parseInt(parts[1]);
  if(!TafsirIndex.valid(surah,verse)){showTafsirIndex(book);return;}
  tafsirPageActive=false;
  if(editing)editTafsirVerse(key);else showTafsirReading(book,new TafsirIndex.Verse(surah,verse));
 }

 private record TafsirEntry(String key,int first,int last,String text) {}

 private int tafsirRangeEnd(String key,TafsirIndex.Verse first){
  int saved=prefs.getInt("tafsir_end_"+key,first.number());
  return saved>=first.number()&&TafsirIndex.valid(first.surah(),saved)?saved:first.number();
 }

 private TafsirEntry tafsirEntry(String bookKey,TafsirIndex.Verse verse){
  for(int n=verse.number();n>=1;n--){
   TafsirIndex.Verse first=new TafsirIndex.Verse(verse.surah(),n);
   String key=tafsirStorageKey(bookKey,first);
   int end=tafsirRangeEnd(key,first);
   if(end<verse.number())continue;
   String text=prefs.getString(key,"");
   if(!text.trim().isEmpty())return new TafsirEntry(key,n,end,text);
  }
  return new TafsirEntry(tafsirStorageKey(bookKey,verse),verse.number(),verse.number(),"");
 }

 void showTafsirReading(String bookKey,TafsirIndex.Verse verse){
  collectionSource=bookKey;
  if(!isTafsirBook(bookKey)||prefs.getBoolean("deleted_"+bookKey,false)){leaveTafsirPage();return;}
  TafsirEntry entry=tafsirEntry(bookKey,verse);
  LinearLayout page=new LinearLayout(this);page.setOrientation(LinearLayout.VERTICAL);
  LinearLayout nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER_VERTICAL);nav.setPadding(dp(12),0,dp(12),dp(4));
  TafsirIndex.Verse previous=verse.previous(),next=verse.next();
  Button previousButton=action("‹",nav,()->{if(previous!=null)showTafsirReading(bookKey,previous);});
  previousButton.setContentDescription("Ayat sebelumnya");previousButton.setEnabled(previous!=null);
  TextView reference=text("Ayat "+verse.reference(),15);reference.setGravity(Gravity.CENTER);
  reference.setTypeface(null,android.graphics.Typeface.BOLD);reference.setPadding(dp(4),0,dp(4),0);
  nav.addView(reference,new LinearLayout.LayoutParams(0,-2,1));
  Button nextButton=action("›",nav,()->{if(next!=null)showTafsirReading(bookKey,next);});
  nextButton.setContentDescription("Ayat seterusnya");nextButton.setEnabled(next!=null);
  page.addView(nav);

  ScrollView scroll=new ScrollView(this);page.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
  body.setPadding(dp(16),dp(4),dp(16),dp(22));scroll.addView(body);
  LinearLayout context=new LinearLayout(this);context.setOrientation(LinearLayout.VERTICAL);
  context.setPadding(dp(12),dp(10),dp(12),dp(10));context.setBackground(rounded(0xfffffefd,0xffd8c79d,10));
  body.addView(context,new LinearLayout.LayoutParams(-1,-2));

  String surahName=TafsirIndex.name(verse.surah());
  try{
   org.json.JSONObject surah=loadTafsirQuran().getJSONObject(verse.surah()-1);
   surahName=surah.optString("transliteration",surahName);
   String ayah=surah.getJSONArray("verses").getJSONObject(verse.number()-1).getString("text");
   TextView arabic=text(ayah,30);arabic.setTypeface(getTafsirQuranFace());
   arabic.setTextColor(0xff19362b);arabic.setTextDirection(View.TEXT_DIRECTION_RTL);
   arabic.setTextIsSelectable(true);arabic.setGravity(Gravity.RIGHT);arabic.setLineSpacing(dp(5),1f);
   arabic.setPadding(0,dp(2),0,dp(10));context.addView(arabic,new LinearLayout.LayoutParams(-1,-2));
  }catch(Exception failure){
   android.util.Log.e("DinNote","Unable to load verse "+verse.reference(),failure);
   context.addView(text("Teks ayat belum tersedia",14));
  }
  try{
   String translated=MalayQuranTranslation.verse(this,verse);
   TextView translation=text(translated,16);translation.setTextColor(0xff303c43);
   translation.setTextDirection(View.TEXT_DIRECTION_LTR);translation.setTextIsSelectable(true);
   translation.setPadding(0,0,0,dp(6));context.addView(translation,new LinearLayout.LayoutParams(-1,-2));
   TextView credit=text(MalayQuranTranslation.TRANSLATOR+" · "+MalayQuranTranslation.PUBLISHER
    +" · v"+MalayQuranTranslation.VERSION,11);
   credit.setPadding(0,dp(3),0,0);credit.setTextColor(0xff52645a);
   credit.setContentDescription(credit.getText()+". Buka sumber terjemahan");
   credit.setOnClickListener(v->{
    try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(MalayQuranTranslation.SOURCE)));}
    catch(ActivityNotFoundException ignored){Toast.makeText(this,MalayQuranTranslation.SOURCE,Toast.LENGTH_LONG).show();}
   });
   context.addView(credit);
  }catch(Exception failure){
   android.util.Log.e("DinNote","Unable to load Malay translation "+verse.reference(),failure);
   context.addView(text("Terjemahan Melayu belum tersedia",14));
  }

  TextView title=text("Tafsir · "+prefs.getString("title_"+bookKey,"Kitab Tafsir"),18);
  title.setTypeface(null,android.graphics.Typeface.BOLD);title.setPadding(0,dp(16),0,dp(4));body.addView(title);
  if(entry.last()>entry.first()){
   TextView range=text("Huraian ayat "+verse.surah()+":"+entry.first()+"–"+entry.last(),13);
   range.setTextColor(0xff52645a);range.setPadding(0,dp(2),0,dp(4));body.addView(range);
  }
  LinearLayout actions=new LinearLayout(this);actions.setGravity(Gravity.CENTER_VERTICAL);body.addView(actions);
  boolean filled=!entry.text().isEmpty();
  action(filled?"Sunting":"Tambah tafsir",actions,()->editTafsirVerse(entry.key()));
  if(filled){
   action("Julat ayat",actions,()->editTafsirRange(bookKey,verse,entry));
   action("Baca penuh",actions,()->{tafsirPageActive=false;read(entry.key());});
   int level=Math.max(0,Math.min(3,prefs.getInt("reader_font_level",1)));
   renderBoxReading(body,entry.text(),new int[]{14,16,18,22}[level],entry.key());
  }else{
   TextView empty=text("Belum ada huraian untuk ayat ini.",14);empty.setPadding(0,dp(6),0,0);body.addView(empty);
  }
  appendPublicationFooter(body,bookKey);
  selected=null;readerScroll=null;
  applyOuterFlare(page,10);
  mountTafsirPage(surahName,page,()->showTafsirIndex(bookKey,verse.surah()));
  root.setTag("tafsir_reading");
 }

 private void editTafsirRange(String bookKey,TafsirIndex.Verse verse,TafsirEntry entry){
  EditText end=new EditText(this);end.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
  end.setText(Integer.toString(entry.last()));end.setSelectAllOnFocus(true);
  end.setContentDescription("Nombor ayat akhir huraian");
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Ayat akhir untuk "+verse.surah()+":"+entry.first())
   .setView(end).setNegativeButton("Batal",null).setPositiveButton("Simpan",null).create();
  dialog.setOnShowListener(d->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
   int last;
   try{last=Integer.parseInt(end.getText().toString().trim());}
   catch(NumberFormatException failure){last=-1;}
   if(last<entry.first()||!TafsirIndex.valid(verse.surah(),last)){
    end.setError("Masukkan "+entry.first()+" hingga "+TafsirIndex.verseCount(verse.surah()));return;
   }
   for(int n=entry.first()+1;n<=last;n++){
    String other=tafsirStorageKey(bookKey,new TafsirIndex.Verse(verse.surah(),n));
    if(!prefs.getString(other,"").trim().isEmpty()){
     end.setError("Ayat "+n+" sudah mempunyai huraian");return;
    }
   }
   String storage="tafsir_end_"+entry.key();
   android.content.SharedPreferences.Editor update=prefs.edit();
   if(last==entry.first())update.remove(storage);else update.putInt(storage,last);
   if(!update.putLong("updated_"+bookKey,System.currentTimeMillis()).commit()){
    end.setError("Julat ayat gagal disimpan");return;
   }
   dialog.dismiss();showTafsirReading(bookKey,verse);
  }));
  dialog.show();
 }

 void showTafsirIndex(String bookKey){showTafsirIndex(bookKey,0);}
 void showTafsirIndex(String bookKey,int reopenSurah){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(12),dp(8),dp(12),dp(8));
  ScrollView scroll=new ScrollView(this);LinearLayout tree=new LinearLayout(this);tree.setOrientation(1);scroll.addView(tree);panel.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  if(bookKey!=null){Button compare=action("Tree Compare",panel,()->showTafsirIndex(null));compare.setContentDescription("Tree Compare Tafsir");}
  final LinearLayout[] expanded={null};final TextView[] activeArrow={null};
  View reopenRow=null;
  for(int n=1;n<=TafsirIndex.SURAH_COUNT;n++){
   final int surah=n;
   LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(8),dp(9),dp(8),dp(9));row.setBackground(rounded(0xfffffefd,0xffd7c69d,8));tree.addView(row,new LinearLayout.LayoutParams(-1,-2));
   if(surah==reopenSurah)reopenRow=row;
   TextView arrow=text("▸",16);arrow.setTextColor(0xffb59a55);row.addView(arrow);
   TextView number=text("  "+surah+"  ",13);number.setTextColor(0xffb59a55);row.addView(number);
   TextView name=text(TafsirIndex.name(surah),19);name.setTextColor(0xff176b47);name.setGravity(Gravity.RIGHT);row.addView(name,new LinearLayout.LayoutParams(0,-2,1));
   TextView count=text("  "+TafsirIndex.verseCount(surah)+" ayat",12);row.addView(count);
   LinearLayout children=new LinearLayout(this);children.setOrientation(1);children.setVisibility(View.GONE);tree.addView(children);
   row.setOnClickListener(v->{
    boolean wasOpen=expanded[0]==children;
    if(expanded[0]!=null){expanded[0].removeAllViews();expanded[0].setVisibility(View.GONE);activeArrow[0].setText("▸");expanded[0]=null;activeArrow[0]=null;}
    if(wasOpen)return;
    int groupEnd=0;
    for(int verse=1;verse<=TafsirIndex.verseCount(surah);verse++){
     LinearLayout verseRow=new LinearLayout(this);verseRow.setGravity(Gravity.CENTER_VERTICAL);verseRow.setPadding(dp(12),dp(8),dp(8),dp(8));children.addView(verseRow,new LinearLayout.LayoutParams(-1,-2));
     TextView num=text(String.valueOf(verse),14);num.setTextColor(0xffb59a55);verseRow.addView(num,new LinearLayout.LayoutParams(dp(30),-2));
     TextView dot=text("◦",14);dot.setTextColor(0xff8b9290);verseRow.addView(dot,new LinearLayout.LayoutParams(dp(18),-2));
     String ayah;
     try{ayah=loadTafsirQuran().getJSONObject(surah-1).getJSONArray("verses").getJSONObject(verse-1).getString("text");}
     catch(Exception failure){ayah="Ayat "+TafsirIndex.verseKey(surah,verse)+" · Teks belum tersedia";}
     TafsirIndex.Verse reference=new TafsirIndex.Verse(surah,verse);
     final String verseText=ayah;
     View.OnClickListener open;
     if(bookKey!=null){
      String storageKey=tafsirStorageKey(bookKey,reference);
      if(!prefs.getString(storageKey,"").trim().isEmpty())groupEnd=Math.max(groupEnd,tafsirRangeEnd(storageKey,reference));
      boolean filled=verse<=groupEnd;dot.setText(filled?"✓":"◦");dot.setTextColor(filled?0xff176b47:0xff8b9290);
      open=clicked->showTafsirReading(bookKey,reference);
     }else{
      open=clicked->showTafsirCompareTree(surah,reference.number(),verseText);
     }
     TextView entry=text(ayah,19);entry.setTypeface(getTafsirQuranFace());entry.setIncludeFontPadding(true);entry.setLineSpacing(dp(5),1f);entry.setTextColor(0xff176b47);entry.setGravity(Gravity.RIGHT);entry.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);entry.setTextIsSelectable(false);
     verseRow.addView(entry,new LinearLayout.LayoutParams(0,-2,1));
     verseRow.setOnClickListener(open);entry.setOnClickListener(open);
    }
    children.setVisibility(View.VISIBLE);arrow.setText("▾");expanded[0]=children;activeArrow[0]=arrow;
   });
  }
  tafsirPageBook=bookKey;tafsirPageSurah=reopenSurah;mountTafsirPage(bookKey==null?"Tree Compare · Indeks al-Quran":prefs.getString("title_"+bookKey,"Kitab Tafsir"),panel,()->leaveTafsirPage());
  if(reopenRow!=null){
   View activeRow=reopenRow;activeRow.performClick();scroll.post(()->scroll.scrollTo(0,activeRow.getTop()));
  }
 }
 void showTafsirCompareTree(int surah,int verse,String ayah){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(12),dp(8),dp(12),dp(8));
  TextView header=text(ayah,24);header.setTypeface(getTafsirQuranFace());header.setGravity(Gravity.CENTER);header.setTextColor(0xff176b47);panel.addView(header);
  ArrayList<String> books=new ArrayList<>();
  for(String k:prefs.getAll().keySet())if(k.startsWith("book_template_")){String book=k.substring("book_template_".length());if(isTafsirBook(book)&&!prefs.getBoolean("deleted_"+book,false))books.add(book);}
  java.util.Collections.sort(books,(a,b)->prefs.getString("title_"+a,a).compareToIgnoreCase(prefs.getString("title_"+b,b)));
  ArrayList<String> filled=new ArrayList<>();
  ScrollView scroll=new ScrollView(this);LinearLayout rows=new LinearLayout(this);rows.setOrientation(1);scroll.addView(rows);
  action("▥ Compare",panel,()->{
   if(filled.size()<2){Toast.makeText(this,"Perlu dua tafsir berisi",Toast.LENGTH_SHORT).show();return;}
   String[] names=new String[filled.size()];boolean[] checked=new boolean[filled.size()];
   for(int i=0;i<names.length;i++)names[i]=prefs.getString("title_"+filled.get(i),filled.get(i));
   new AlertDialog.Builder(this).setTitle("Pilih dua tafsir").setMultiChoiceItems(names,checked,(d,i,on)->checked[i]=on).setNegativeButton("Batal",null).setPositiveButton("Banding",(d,w)->{
    ArrayList<String> chosen=new ArrayList<>();for(int i=0;i<checked.length;i++)if(checked[i])chosen.add(filled.get(i));
    if(chosen.size()!=2){Toast.makeText(this,"Pilih tepat dua kitab",Toast.LENGTH_SHORT).show();return;}
    showTafsirCompareReading(surah,verse,ayah,chosen.get(0),chosen.get(1));
   }).show();
  });
  for(String book:books){
   TafsirIndex.Verse reference=new TafsirIndex.Verse(surah,verse);
   boolean has=!tafsirEntry(book,reference).text().isEmpty();if(has)filled.add(book);
   TextView item=text(prefs.getString("title_"+book,book)+(has?"  ✓":"  · Belum diisi")+"  ›",18);item.setPadding(dp(12),dp(16),dp(12),dp(16));item.setTextColor(0xff176b47);rows.addView(item);item.setOnClickListener(v->showTafsirReading(book,reference));
  }
  if(books.isEmpty())rows.addView(text("Cipta kitab menggunakan Template Tafsir dahulu.",16));
  panel.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  mountTafsirPage(TafsirIndex.name(surah)+" · Ayat "+verse,panel,()->showTafsirIndex(null));
 }
 void showTafsirCompareReading(int surah,int verse,String ayah,String first,String second){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);
  TextView header=text(ayah,22);header.setTypeface(getTafsirQuranFace());header.setGravity(Gravity.CENTER);panel.addView(header);
  LinearLayout columns=new LinearLayout(this);boolean wide=getResources().getConfiguration().screenWidthDp>=600;columns.setOrientation(wide?0:1);panel.addView(columns,new LinearLayout.LayoutParams(-1,0,1));
  for(String book:new String[]{first,second}){
   LinearLayout pane=new LinearLayout(this);pane.setOrientation(1);pane.setPadding(dp(8),dp(6),dp(8),dp(6));columns.addView(pane,wide?new LinearLayout.LayoutParams(0,-1,1):new LinearLayout.LayoutParams(-1,0,1));
   TextView title=text(prefs.getString("title_"+book,book),17);title.setTextColor(0xff176b47);pane.addView(title);
   android.widget.ListView scroll=new android.widget.ListView(this);scroll.setDivider(null);scroll.setDividerHeight(0);scroll.setCacheColorHint(android.graphics.Color.TRANSPARENT);pane.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
   mountTafsirCompareWindow(pane,scroll,tafsirEntry(book,new TafsirIndex.Verse(surah,verse)).text());
  }
  mountTafsirPage("Compare · Ayat "+verse,panel,()->showTafsirCompareTree(surah,verse,ayah));
 }
 // Compare only: recycle visible text blocks using native ListView scrolling.
 void mountTafsirCompareWindow(LinearLayout pane,android.widget.ListView scroll,String source){
  ArrayList<Integer> offsets=new ArrayList<>();offsets.add(0);
  int pos=0;
  while(pos<source.length()){
   int end=pos,words=0;boolean inWord=false;
   while(end<source.length()&&end-pos<4000){
    char c=source.charAt(end);
    if(Character.isWhitespace(c)){if(inWord){words++;inWord=false;}if(words>=250){end++;break;}}
    else inWord=true;
    end++;
   }
   if(end<source.length()&&!Character.isWhitespace(source.charAt(end-1))){
    int safe=end;while(safe>pos&&!Character.isWhitespace(source.charAt(safe-1)))safe--;
    if(safe>pos)end=safe;
    else if(Character.isHighSurrogate(source.charAt(end-1)))end--;
   }
   if(end<=pos)end=Math.min(source.length(),pos+1);
   offsets.add(end);pos=end;
  }
  if(offsets.size()==1)offsets.add(0);
  // Preserve supported inline formatting across window boundaries.
  ArrayList<String> prefixes=new ArrayList<>(),suffixes=new ArrayList<>();
  java.util.regex.Matcher tags=java.util.regex.Pattern.compile("</?([biu])>").matcher(source);
  int[] depth=new int[3];String[] names={"b","i","u"};boolean more=tags.find();
  for(int p=0;p<offsets.size()-1;p++){
   StringBuilder prefix=new StringBuilder(),suffix=new StringBuilder();
   for(int j=0;j<3;j++)if(depth[j]>0)prefix.append("<").append(names[j]).append(">");
   while(more&&tags.start()<offsets.get(p+1)){
    int j=tags.group(1).equals("b")?0:tags.group(1).equals("i")?1:2;
    depth[j]=Math.max(0,depth[j]+(tags.group().startsWith("</")?-1:1));more=tags.find();
   }
   for(int j=2;j>=0;j--)if(depth[j]>0)suffix.append("</").append(names[j]).append(">");
   prefixes.add(prefix.toString());suffixes.add(suffix.toString());
  }
  final int count=offsets.size()-1;
  final android.util.LruCache<Integer,CharSequence> cache=new android.util.LruCache<>(12);
  java.util.function.IntFunction<CharSequence> prepare=p->{
   CharSequence value=cache.get(p);
   if(value==null){value=readerLabelText(prefixes.get(p)+source.substring(offsets.get(p),offsets.get(p+1))+suffixes.get(p));cache.put(p,value);}
   return value;
  };
  scroll.setAdapter(new android.widget.BaseAdapter(){
   public int getCount(){return count;}
   public Object getItem(int p){return p;}
   public long getItemId(int p){return p;}
   public boolean isEnabled(int p){return false;}
   public View getView(int p,View recycled,android.view.ViewGroup parent){
    TextView body;
    if(recycled instanceof TextView)body=(TextView)recycled;
    else{
     body=text("",18);applySharedTextMetrics(body);body.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);body.setGravity(Gravity.RIGHT);
     body.setLayoutParams(new android.widget.AbsListView.LayoutParams(-1,-2));
     body.setPadding(0,0,0,0);
    }
    body.setText(prepare.apply(p));return body;
   }
  });
  LinearLayout nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER_VERTICAL);pane.addView(nav);
  Button previous=action("‹",nav,()->scroll.setSelection(Math.max(0,scroll.getFirstVisiblePosition()-4)));
  TextView counter=text("",12);counter.setGravity(Gravity.CENTER);nav.addView(counter,new LinearLayout.LayoutParams(0,-2,1));
  Button next=action("›",nav,()->scroll.setSelection(Math.min(count-1,scroll.getFirstVisiblePosition()+4)));
  previous.setContentDescription("Bahagian sebelumnya");next.setContentDescription("Bahagian seterusnya");
  scroll.setOnScrollListener(new android.widget.AbsListView.OnScrollListener(){
   public void onScrollStateChanged(android.widget.AbsListView view,int state){}
   public void onScroll(android.widget.AbsListView view,int first,int visible,int total){
    counter.setText((first/4+1)+" / "+Math.max(1,(count+3)/4));
    previous.setEnabled(first>0||scroll.canScrollVertically(-1));next.setEnabled(scroll.canScrollVertically(1)||first+visible<total);
   }
  });
 }
 String bookImportName(android.net.Uri uri){
  try(android.database.Cursor c=getContentResolver().query(uri,new String[]{android.provider.OpenableColumns.DISPLAY_NAME},null,null,null)){
   if(c!=null&&c.moveToFirst())return c.getString(0);
  }catch(Exception ignored){}
  return "";
 }
 java.util.Map<String,byte[]> readBookZip(byte[] raw)throws Exception{
  java.util.Map<String,byte[]> entries=new java.util.LinkedHashMap<>();int total=0,count=0;
  try(java.util.zip.ZipInputStream zip=new java.util.zip.ZipInputStream(new java.io.ByteArrayInputStream(raw))){
   java.util.zip.ZipEntry entry;byte[] buf=new byte[8192];
   while((entry=zip.getNextEntry())!=null){
    if(++count>3000)throw new java.io.IOException("Terlalu banyak fail");
    java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();int n;
    while((n=zip.read(buf))!=-1){total+=n;if(total>20*1024*1024)throw new java.io.IOException("Kandungan melebihi 20 MB");out.write(buf,0,n);}
    if(!entry.isDirectory())entries.put(entry.getName(),out.toByteArray());zip.closeEntry();
   }
  }return entries;
 }
 org.xmlpull.v1.XmlPullParser bookXml(byte[] data)throws Exception{
  if(data==null)throw new java.io.IOException("Struktur kitab tidak lengkap");
  org.xmlpull.v1.XmlPullParser p=android.util.Xml.newPullParser();p.setFeature(org.xmlpull.v1.XmlPullParser.FEATURE_PROCESS_NAMESPACES,true);p.setInput(new java.io.ByteArrayInputStream(data),null);return p;
 }
 String extractDocx(java.util.Map<String,byte[]> entries)throws Exception{
  org.xmlpull.v1.XmlPullParser p=bookXml(entries.get("word/document.xml"));StringBuilder out=new StringBuilder();
  for(int e=p.getEventType();e!=org.xmlpull.v1.XmlPullParser.END_DOCUMENT;e=p.next()){
   if(e==org.xmlpull.v1.XmlPullParser.START_TAG&&"t".equals(p.getName()))out.append(p.nextText());
   else if(e==org.xmlpull.v1.XmlPullParser.START_TAG&&"tab".equals(p.getName()))out.append('\t');
   else if(e==org.xmlpull.v1.XmlPullParser.START_TAG&&"br".equals(p.getName()))out.append('\n');
   else if(e==org.xmlpull.v1.XmlPullParser.END_TAG&&"p".equals(p.getName()))out.append('\n');
  }return out.toString();
 }
 String extractEpub(java.util.Map<String,byte[]> entries)throws Exception{
  org.xmlpull.v1.XmlPullParser p=bookXml(entries.get("META-INF/container.xml"));String opf=null;
  for(int e=p.getEventType();e!=org.xmlpull.v1.XmlPullParser.END_DOCUMENT;e=p.next())if(e==org.xmlpull.v1.XmlPullParser.START_TAG&&"rootfile".equals(p.getName())){opf=p.getAttributeValue(null,"full-path");break;}
  p=bookXml(entries.get(opf));java.util.Map<String,String> manifest=new java.util.HashMap<>();ArrayList<String> spine=new ArrayList<>();
  for(int e=p.getEventType();e!=org.xmlpull.v1.XmlPullParser.END_DOCUMENT;e=p.next())if(e==org.xmlpull.v1.XmlPullParser.START_TAG){
   if("item".equals(p.getName()))manifest.put(p.getAttributeValue(null,"id"),p.getAttributeValue(null,"href"));
   if("itemref".equals(p.getName()))spine.add(p.getAttributeValue(null,"idref"));
  }
  StringBuilder out=new StringBuilder();
  for(String id:spine){String href=manifest.get(id);if(href==null)throw new java.io.IOException("Bab EPUB tidak lengkap");
   String resolved=new java.net.URI(null,null,"/"+opf,null).resolve(href).normalize().getPath();
   byte[] chapter=entries.get(resolved.substring(1));if(chapter==null)throw new java.io.IOException("Bab EPUB tidak dapat dibaca");
   out.append(android.text.Html.fromHtml(new String(chapter,java.nio.charset.StandardCharsets.UTF_8),0).toString()).append("\n\n");
   if(out.length()>500000)throw new java.io.IOException("Pecahkan kitab kepada jilid lebih kecil");
  }return out.toString();
 }
 void saveOriginalPdf(byte[] bytes,String filename){
  EditText name=new EditText(this);name.setSingleLine(true);name.setText(filename.replaceFirst("\\.[^.]+$",""));
  new AlertDialog.Builder(this).setTitle("Simpan PDF asal").setView(name).setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,w)->{
   String key="m_"+java.util.UUID.randomUUID().toString();
   boolean ok=prefs.edit().putString(key,"Dokumen PDF asal · Bacaan offline").putString("pdf_original_"+key,android.util.Base64.encodeToString(bytes,android.util.Base64.NO_WRAP)).putString("title_"+key,name.getText().toString().trim()).putString("cat_"+key,"Tanpa kategori").putLong("created_"+key,System.currentTimeMillis()).putLong("updated_"+key,System.currentTimeMillis()).commit();
   if(ok)openSection(true);else Toast.makeText(this,"Simpan gagal",Toast.LENGTH_LONG).show();
  }).show();
 }
 void showOriginalPdf(String key){
  java.io.File tmp=null;
  android.os.ParcelFileDescriptor fd=null;
  android.graphics.pdf.PdfRenderer renderer=null;
  try{
   tmp=java.io.File.createTempFile("dinnote_pdf_",".pdf",getCacheDir());
   try(java.io.FileOutputStream out=new java.io.FileOutputStream(tmp)){out.write(android.util.Base64.decode(prefs.getString("pdf_original_"+key,""),android.util.Base64.NO_WRAP));}
   fd=android.os.ParcelFileDescriptor.open(tmp,android.os.ParcelFileDescriptor.MODE_READ_ONLY);
   renderer=new android.graphics.pdf.PdfRenderer(fd);fd=null;
   final android.graphics.pdf.PdfRenderer pdf=renderer;final java.io.File cache=tmp;
   if(pdf.getPageCount()==0)throw new java.io.IOException("PDF kosong");
   LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);
   LinearLayout controls=new LinearLayout(this);
   Button prev=new Button(this),next=new Button(this);prev.setText("‹");next.setText("›");
   TextView pageLabel=text("",13);pageLabel.setGravity(Gravity.CENTER);
   controls.addView(prev);controls.addView(pageLabel,new LinearLayout.LayoutParams(0,-2,1));controls.addView(next);panel.addView(controls);
   ImageView image=new ImageView(this);image.setAdjustViewBounds(true);image.setScaleType(ImageView.ScaleType.FIT_CENTER);
   ScrollView scroll=new ScrollView(this);scroll.addView(image,new ScrollView.LayoutParams(-1,-2));panel.addView(scroll,new LinearLayout.LayoutParams(-1,dp(480)));
   int[] index={Math.max(0,Math.min(pdf.getPageCount()-1,prefs.getInt("pdf_page_"+key,0)))};
   android.graphics.Bitmap[] current={null};
   Runnable draw=()->{
    try(android.graphics.pdf.PdfRenderer.Page page=pdf.openPage(index[0])){
     // Bound bitmap memory on large scanned pages and narrow Fold screens.
     float scale=Math.min(2.5f,1800f/Math.max(page.getWidth(),page.getHeight()));
     double pixels=(double)page.getWidth()*page.getHeight()*scale*scale;
     if(pixels>3000000d)scale*=(float)Math.sqrt(3000000d/pixels);
     android.graphics.Bitmap bmp=android.graphics.Bitmap.createBitmap(Math.max(1,Math.round(page.getWidth()*scale)),Math.max(1,Math.round(page.getHeight()*scale)),android.graphics.Bitmap.Config.ARGB_8888);
     bmp.eraseColor(android.graphics.Color.WHITE);page.render(bmp,null,null,android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
     image.setImageBitmap(bmp);if(current[0]!=null)current[0].recycle();current[0]=bmp;
     pageLabel.setText((index[0]+1)+" / "+pdf.getPageCount());prev.setEnabled(index[0]>0);next.setEnabled(index[0]+1<pdf.getPageCount());scroll.scrollTo(0,0);
     prefs.edit().putInt("pdf_page_"+key,index[0]).apply();
    }catch(Exception e){Toast.makeText(this,"Halaman gagal dibaca",Toast.LENGTH_SHORT).show();}
   };
   prev.setOnClickListener(v->{if(index[0]>0){index[0]--;draw.run();}});
   next.setOnClickListener(v->{if(index[0]+1<pdf.getPageCount()){index[0]++;draw.run();}});
   stopAutoReading();editor=null;titleEditor=null;readerScroll=null;sectionOpen=true;maktabah=true;selected=key;
   base("DinNote");
   LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);
   Button back=new Button(this),menu=new Button(this);back.setText("‹");menu.setText("⋮");
   TextView title=text(prefs.getString("title_"+key,"PDF asal"),16);title.setTypeface(null,android.graphics.Typeface.BOLD);
   bar.addView(back);bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));bar.addView(menu);root.addView(bar);
   back.setOnClickListener(v->returnFromReader());
   menu.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Urus PDF").setItems(new String[]{"Ubah tajuk","Ubah kategori","Alih ke tong sampah"},(d,w)->{
    if(w==0){EditText input=new EditText(this);input.setSingleLine(true);input.setText(prefs.getString("title_"+key,""));new AlertDialog.Builder(this).setTitle("Ubah tajuk").setView(input).setNegativeButton("Batal",null).setPositiveButton("Simpan",(x,y)->{prefs.edit().putString("title_"+key,input.getText().toString().trim()).apply();title.setText(input.getText().toString().trim());}).show();}
    else if(w==1){ArrayList<String> cats=new ArrayList<>(categories());if(!cats.contains("Tanpa kategori"))cats.add(0,"Tanpa kategori");new AlertDialog.Builder(this).setTitle("Ubah kategori").setItems(cats.toArray(new String[0]),(x,y)->prefs.edit().putString("cat_"+key,cats.get(y)).apply()).show();}
    else confirmDelete(key);
   }).show());
   scroll.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1));
   root.addView(panel,new LinearLayout.LayoutParams(-1,0,1));
   panel.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
    public void onViewAttachedToWindow(View v){}
    public void onViewDetachedFromWindow(View v){image.setImageDrawable(null);if(current[0]!=null){current[0].recycle();current[0]=null;}pdf.close();cache.delete();v.removeOnAttachStateChangeListener(this);}
   });
   draw.run();
  }catch(Exception e){if(renderer!=null)renderer.close();if(fd!=null)try{fd.close();}catch(Exception ignored){}if(tmp!=null)tmp.delete();Toast.makeText(this,"PDF gagal dibuka: "+e.getMessage(),Toast.LENGTH_LONG).show();}
 }
 void importBookText(android.net.Uri uri){importBookText(uri,false);}
 void importBookText(android.net.Uri uri,boolean extractPdf){
  try{
   java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();
   try(java.io.InputStream in=getContentResolver().openInputStream(uri)){
    if(in==null)throw new java.io.IOException("Fail tidak dapat dibaca");
    byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){if(out.size()+n>5*1024*1024)throw new java.io.IOException("Had fail 5 MB");out.write(buf,0,n);}
   }
   byte[] bytes=out.toByteArray();
   if(bytes.length==0)throw new java.io.IOException("Fail kosong; pilih dokumen yang mengandungi teks");
   String filename=bookImportName(uri);
   String mime=getContentResolver().getType(uri);
   final String body;
   int pdfPages=0,pdfSparsePages=0;
   if(bytes.length>=5&&bytes[0]==37&&bytes[1]==80&&bytes[2]==68&&bytes[3]==70&&bytes[4]==45){
    if(!extractPdf){
     new AlertDialog.Builder(this).setTitle("Cara import PDF").setItems(new String[]{"PDF asal · Kekalkan halaman dan tulisan Arab","Ekstrak teks · Boleh disunting"},(d,w)->{if(w==0)saveOriginalPdf(bytes,filename);else importBookText(uri,true);}).setNegativeButton("Batal",null).show();return;
    }
    com.tom_roush.pdfbox.android.PDFBoxResourceLoader.init(getApplicationContext());
    try(com.tom_roush.pdfbox.pdmodel.PDDocument doc=com.tom_roush.pdfbox.pdmodel.PDDocument.load(bytes)){
     if(!doc.getCurrentAccessPermission().canExtractContent())throw new java.io.IOException("PDF tidak membenarkan pengekstrakan teks");
     if(doc.getNumberOfPages()==0)throw new java.io.IOException("PDF tidak mempunyai halaman");
     if(doc.getNumberOfPages()>300)throw new java.io.IOException("Had 300 halaman; pecahkan PDF dahulu");
     com.tom_roush.pdfbox.text.PDFTextStripper stripper=new com.tom_roush.pdfbox.text.PDFTextStripper();
     stripper.setSortByPosition(true);
     StringBuilder extracted=new StringBuilder();
     pdfPages=doc.getNumberOfPages();
     for(int page=1;page<=pdfPages;page++){
      stripper.setStartPage(page);stripper.setEndPage(page);
      String pageText=stripper.getText(doc);
      if(pageText.trim().length()<25)pdfSparsePages++;
      extracted.append(pageText).append("\n\n");
      if(extracted.length()>500000)throw new java.io.IOException("Pecahkan kitab kepada jilid lebih kecil");
     }
     body=extracted.toString().trim();
     if(body.isEmpty())throw new java.io.IOException("Tiada teks PDF; fail imbasan memerlukan OCR");
    }
   }else if(bytes.length>=4&&bytes[0]==80&&bytes[1]==75){
    java.util.Map<String,byte[]> entries=readBookZip(bytes);
    if(entries.containsKey("word/document.xml"))body=extractDocx(entries);
    else if(entries.containsKey("META-INF/container.xml"))body=extractEpub(entries);
    else throw new java.io.IOException("Fail ZIP bukan DOCX atau EPUB");
   }else{
    String raw=new String(bytes,java.nio.charset.StandardCharsets.UTF_8);
    if(raw.indexOf(0)>=0||raw.indexOf('\uFFFD')>=0||raw.startsWith("%PDF"))throw new java.io.IOException("Format tidak disokong");
    body="text/html".equals(mime)||filename.toLowerCase(java.util.Locale.ROOT).endsWith(".html")?android.text.Html.fromHtml(raw,0).toString():raw;
   }
   if(filename.toLowerCase(java.util.Locale.ROOT).endsWith(".txt")&&looksLikeQuranVerses(body)){
    offerQuranSurahImport(body);return;
   }
   if(body.length()>500000)throw new java.io.IOException("Pecahkan kitab kepada jilid lebih kecil");
   if(body.trim().isEmpty())throw new java.io.IOException("Teks kosong");
   EditText name=new EditText(this);name.setHint("Nama kitab");name.setSingleLine(true);name.setText(filename.replaceFirst("\\.[^.]+$",""));
   LinearLayout importPanel=new LinearLayout(this);importPanel.setOrientation(1);importPanel.addView(name);
   if(extractPdf){String previewText=body.substring(0,Math.min(5000,body.length()));previewText=previewText.replace("\\r\\n","\n").replace("\\n","\n");TextView sample=text("Pratonton "+Math.min(5000,body.length())+" daripada "+body.length()+" aksara. Semak tulisan Arab/Jawi sebelum simpan:\n\n"+previewText,15);sample.setTextIsSelectable(true);sample.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);sample.setPadding(dp(12),dp(8),dp(12),dp(8));ScrollView preview=new ScrollView(this);preview.addView(sample);importPanel.addView(preview,new LinearLayout.LayoutParams(-1,dp(155)));TextView warning=text((pdfSparsePages>0?"Amaran: "+pdfSparsePages+" daripada "+pdfPages+" halaman mengandungi sangat sedikit teks yang dapat diekstrak. ":"")+"Jika Arab/Jawi rosak atau tidak lengkap, pilih Simpan PDF asal. Jangan simpan teks yang rosak.",12);warning.setTextColor(0xff875b25);warning.setPadding(dp(12),dp(6),dp(12),dp(8));importPanel.addView(warning);}
   AlertDialog.Builder importDialog=new AlertDialog.Builder(this).setTitle(extractPdf?"Semak ekstrak PDF":"Import kitab").setView(importPanel).setNegativeButton("Batal",null).setPositiveButton("Simpan teks",(d,w)->{
    String key="m_"+java.util.UUID.randomUUID().toString();
    boolean ok=prefs.edit().putString(key,body).putString("title_"+key,name.getText().toString().trim().isEmpty()?"Kitab import":name.getText().toString().trim()).putString("cat_"+key,"Tanpa kategori").putLong("created_"+key,System.currentTimeMillis()).putLong("updated_"+key,System.currentTimeMillis()).commit();
    if(ok)openSection(true);else Toast.makeText(this,"Simpan gagal",Toast.LENGTH_LONG).show();
   });
   if(extractPdf){
    LinearLayout choices=new LinearLayout(this);choices.setOrientation(LinearLayout.HORIZONTAL);
    choices.setPadding(dp(8),dp(4),dp(8),dp(4));
    Button original=new Button(this);original.setText("Simpan PDF asal");original.setAllCaps(false);original.setTextSize(12);
    original.setTextColor(0xff176b47);original.setBackground(rounded(0xffeaf4ee,0xffc5d9ce,9));
    LinearLayout.LayoutParams originalParams=new LinearLayout.LayoutParams(0,dp(42),1);originalParams.rightMargin=dp(8);
    choices.addView(original,originalParams);
    Button cancel=new Button(this);cancel.setText("Batal");cancel.setAllCaps(false);cancel.setTextSize(12);
    cancel.setBackground(rounded(0xfff6f8f7,0xffd9e5dd,9));
    choices.addView(cancel,new LinearLayout.LayoutParams(0,dp(42),1));
    importPanel.addView(choices);
    importDialog.setNegativeButton(null,null);
    AlertDialog previewDialog=importDialog.create();
    original.setOnClickListener(v->{previewDialog.dismiss();saveOriginalPdf(bytes,filename);});
    cancel.setOnClickListener(v->previewDialog.dismiss());
    previewDialog.show();
    // Explicit confirmation prevents accidental saving of broken Arabic/Jawi extraction.
    previewDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
     new AlertDialog.Builder(this).setTitle("Pastikan teks PDF betul")
      .setMessage("Pratonton hanya menunjukkan sebahagian teks PDF. Adakah teks yang diperiksa jelas dan betul? Jika ragu-ragu, pilih Simpan PDF asal supaya kandungan tidak hilang.")
      .setNegativeButton("Semak semula",null)
      .setPositiveButton("Ya, simpan teks",(confirm,which)->{
       String key="m_"+java.util.UUID.randomUUID().toString();
       boolean ok=prefs.edit().putString(key,body).putString("title_"+key,name.getText().toString().trim().isEmpty()?"Kitab import":name.getText().toString().trim()).putString("cat_"+key,"Tanpa kategori").putLong("created_"+key,System.currentTimeMillis()).putLong("updated_"+key,System.currentTimeMillis()).commit();
       if(ok){previewDialog.dismiss();openSection(true);}else Toast.makeText(this,"Simpan gagal",Toast.LENGTH_LONG).show();
      }).show();
    });
   }else importDialog.show();
  }catch(Exception e){Toast.makeText(this,"Import gagal: "+e.getMessage(),Toast.LENGTH_LONG).show();}
 }
 // Tanzil plain-text Quran import: 114 independent surahs; original verse text is never normalized.
 boolean looksLikeQuranVerses(String raw){
  String[] lines=raw.split("\\r?\\n");int found=0;
  for(String line:lines){
   if(line.startsWith("#")||line.trim().isEmpty())continue;
   if(!line.matches("[0-9]{1,3}\\|[0-9]{1,3}\\|.+"))return false;
   found++;
  }
  return found==6236;
 }
 void offerQuranSurahImport(String raw){
  final String[] surahNames={"الفاتحة","البقرة","آل عمران","النساء","المائدة","الأنعام","الأعراف","الأنفال","التوبة","يونس","هود","يوسف","الرعد","إبراهيم","الحجر","النحل","الإسراء","الكهف","مريم","طه","الأنبياء","الحج","المؤمنون","النور","الفرقان","الشعراء","النمل","القصص","العنكبوت","الروم","لقمان","السجدة","الأحزاب","سبأ","فاطر","يس","الصافات","ص","الزمر","غافر","فصلت","الشورى","الزخرف","الدخان","الجاثية","الأحقاف","محمد","الفتح","الحجرات","ق","الذاريات","الطور","النجم","القمر","الرحمن","الواقعة","الحديد","المجادلة","الحشر","الممتحنة","الصف","الجمعة","المنافقون","التغابن","الطلاق","التحريم","الملك","القلم","الحاقة","المعارج","نوح","الجن","المزمل","المدثر","القيامة","الإنسان","المرسلات","النبأ","النازعات","عبس","التكوير","الانفطار","المطففين","الانشقاق","البروج","الطارق","الأعلى","الغاشية","الفجر","البلد","الشمس","الليل","الضحى","الشرح","التين","العلق","القدر","البينة","الزلزلة","العاديات","القارعة","التكاثر","العصر","الهمزة","الفيل","قريش","الماعون","الكوثر","الكافرون","النصر","المسد","الإخلاص","الفلق","الناس"};
  final String[] lines=raw.split("\\r?\\n");
  final StringBuilder[] chapters=new StringBuilder[114];
  final int[] counts=new int[114];
  final StringBuilder credits=new StringBuilder();
  int total=0;boolean valid=true;
  for(String line:lines){
   if(line.startsWith("#")){credits.append(line).append('\n');continue;}
   if(line.trim().isEmpty())continue;
   int p=line.indexOf('|'),q=p<0?-1:line.indexOf('|',p+1);
   try{
    int chapter=Integer.parseInt(line.substring(0,p)),verse=Integer.parseInt(line.substring(p+1,q));
    if(chapter<1||chapter>114||verse!=counts[chapter-1]+1||q+1>=line.length())throw new IllegalArgumentException();
    if(chapters[chapter-1]==null)chapters[chapter-1]=new StringBuilder();
    chapters[chapter-1].append(verse).append("  ").append(line.substring(q+1)).append('\n');
    counts[chapter-1]++;total++;
   }catch(Exception e){valid=false;break;}
  }
  if(!valid||total!=6236||credits.indexOf("Tanzil")<0){
   new AlertDialog.Builder(this).setTitle("Import al-Quran dihentikan").setMessage("Format, turutan ayat atau maklumat sumber tidak lengkap. Tiada kandungan disimpan.").setPositiveButton("OK",null).show();return;
  }
  for(int i=0;i<114;i++)if(chapters[i]==null){Toast.makeText(this,"Surah tidak lengkap",Toast.LENGTH_LONG).show();return;}
  new AlertDialog.Builder(this).setTitle("Import al-Quran · 114 surah")
   .setMessage("6,236 ayat disahkan mengikut turutan fail. Setiap surah akan menjadi topik Maktabah. Teks ayat asal dikekalkan, bersama atribusi Tanzil. Surah sedia ada daripada import ini akan dikemas kini tanpa pendua.")
   .setNegativeButton("Batal",null)
   .setPositiveButton("Import 114 surah",(dialog,which)->{
    android.content.SharedPreferences.Editor batch=prefs.edit();
    long now=System.currentTimeMillis();
    for(int i=0;i<114;i++){
     String key=String.format(java.util.Locale.ROOT,"m_quran_tanzil_simple_%03d",i+1);
     String title=String.format(java.util.Locale.ROOT,"%03d · سورة %s",i+1,surahNames[i]);
     String content=chapters[i].toString().trim()+"\\n\\n— Sumber: Tanzil Quran Text (Simple). Lesen CC BY 3.0. https://tanzil.net\\n";
     batch.putString(key,content).putString("title_"+key,title).putString("cat_"+key,"Al-Quran")
       .putLong("updated_"+key,now).putBoolean("deleted_"+key,false);
    }
    batch.putString("quran_tanzil_source_notice",credits.toString());
    if(batch.commit()){Toast.makeText(this,"114 surah berjaya diimport",Toast.LENGTH_LONG).show();openSection(true);}
    else new AlertDialog.Builder(this).setTitle("Import gagal").setMessage("Tidak dapat menyimpan koleksi al-Quran. Cuba lagi selepas ruang storan dikosongkan.").setPositiveButton("OK",null).show();
   }).show();
 }
 void chooseComparison(String first){
  ArrayList<String> keys=new ArrayList<>(),names=new ArrayList<>();
  for(String k:prefs.getAll().keySet())if(k.startsWith("m_")&&prefs.getAll().get(k) instanceof String&&!prefs.getBoolean("deleted_"+k,false)&&!k.equals(first))keys.add(k);
  java.util.Collections.sort(keys,(a,b)->prefs.getString("title_"+a,"").compareToIgnoreCase(prefs.getString("title_"+b,"")));
  if(keys.isEmpty()||(first==null&&keys.size()<2)){Toast.makeText(this,"Perlu sekurang-kurangnya dua kitab",Toast.LENGTH_SHORT).show();return;}
  for(String k:keys)names.add(prefs.getString("title_"+k,"Tanpa tajuk"));
  new AlertDialog.Builder(this).setTitle(first==null?"Pilih kitab pertama":"Pilih kitab kedua").setItems(names.toArray(new String[0]),(d,i)->{if(first==null)chooseComparison(keys.get(i));else showComparison(first,keys.get(i));}).show();
 }
 void showGlobalBookSearch(){
  EditText query=new EditText(this);query.setSingleLine(true);query.setHint("Perkataan Arab atau Melayu");
  new AlertDialog.Builder(this).setTitle("Carian seluruh Maktabah").setView(query).setNegativeButton("Batal",null).setPositiveButton("Cari",(d,w)->{
   final String term=query.getText().toString().trim(),needle=normalizeCompareText(term);
   if(needle.isEmpty())return;
   final java.util.Map<String,?> snapshot=prefs.getAll();
   final LinearLayout currentRoot=root;
   final AlertDialog progress=new AlertDialog.Builder(this).setMessage("Mencari dalam semua kitab…").setCancelable(true).create();progress.show();
   new Thread(()->{
    ArrayList<String> keys=new ArrayList<>(),labels=new ArrayList<>();
    ArrayList<Integer> offsets=new ArrayList<>();
    ArrayList<String> sorted=new ArrayList<>(snapshot.keySet());java.util.Collections.sort(sorted);
    for(String k:sorted){
     if(!k.startsWith("m_")||!(snapshot.get(k) instanceof String)||Boolean.TRUE.equals(snapshot.get("deleted_"+k)))continue;
     String source=formattedReadingText((String)snapshot.get(k)).toString();
     StringBuilder normal=new StringBuilder();int[] map=new int[source.length()];int n=0;
     for(int j=0;j<source.length();j++){
      char c=normalizeSearchChar(source.charAt(j));if(c==0)continue;
      normal.append(c);map[n++]=j;
     }
     String title=String.valueOf(snapshot.containsKey("title_"+k)?snapshot.get("title_"+k):"Tanpa tajuk");
     int at=normal.indexOf(needle);
     if(at<0){if(normalizeCompareText(title).contains(needle)){keys.add(k);offsets.add(-1);labels.add(title);}}
     else{
      int count=0;while(at>=0&&count<20&&keys.size()<500){
       int pos=map[at];keys.add(k);offsets.add(pos);labels.add(title+"\n"+source.substring(Math.max(0,pos-25),Math.min(source.length(),pos+90)).replace('\n',' '));count++;at=normal.indexOf(needle,at+needle.length());
      }
     }
     if(keys.size()>=500)break;
    }
    runOnUiThread(()->{
     if(!progress.isShowing()||isFinishing()||isDestroyed()||root!=currentRoot)return;
     progress.dismiss();
     if(keys.isEmpty()){Toast.makeText(this,"Tiada padanan",Toast.LENGTH_SHORT).show();return;}
     new AlertDialog.Builder(this).setTitle("Hasil Maktabah ("+keys.size()+")").setItems(labels.toArray(new String[0]),(resultDialog,i)->{
      String key=keys.get(i);if(!prefs.contains(key)||prefs.getBoolean("deleted_"+key,false))return;
      if(offsets.get(i)<0){read(key);return;}
      showGlobalBookExcerpt(key,offsets.get(i));
     }).setNegativeButton("Tutup",null).show();
    });
   }).start();
  }).show();
 }
 void showGlobalBookExcerpt(String key,int offset){
  CharSequence source=formattedReadingText(prefs.getString(key,""));
  int pos=Math.min(offset,source.length());
  new AlertDialog.Builder(this).setTitle(prefs.getString("title_"+key,"Kitab")).setMessage(source.subSequence(Math.max(0,pos-100),Math.min(source.length(),pos+250))).setNegativeButton("Tutup",null).setNeutralButton("Simpan petikan",(d,w)->saveBookQuote(key,source.subSequence(Math.max(0,pos-100),Math.min(source.length(),pos+250)).toString())).setPositiveButton("Buka kitab",(d,w)->read(key)).show();
 }
 void saveBookQuote(String key,String excerpt){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(16),dp(8),dp(16),dp(8));
  EditText topic=new EditText(this);topic.setSingleLine(true);topic.setHint("Tajuk pengajian");panel.addView(topic);
  EditText ref=new EditText(this);ref.setSingleLine(true);ref.setHint("Jilid / halaman / rujukan");panel.addView(ref);
  EditText quote=new EditText(this);quote.setMinLines(4);quote.setMaxLines(8);quote.setText(excerpt);panel.addView(quote);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Simpan petikan ulama").setView(panel).setNegativeButton("Batal",null).setPositiveButton("Simpan",null).create();
  dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(w->{
   if(quote.getText().toString().trim().isEmpty()){quote.setError("Masukkan petikan");return;}
   try{
    org.json.JSONObject item=new org.json.JSONObject();
    item.put("book",key);item.put("title",prefs.getString("title_"+key,"Kitab"));item.put("topic",topic.getText().toString().trim());item.put("reference",ref.getText().toString().trim());item.put("text",quote.getText().toString());item.put("created",System.currentTimeMillis());
    if(!prefs.edit().putString("quote_"+java.util.UUID.randomUUID(),item.toString()).commit())throw new java.io.IOException();
    dialog.dismiss();Toast.makeText(this,"Petikan disimpan",Toast.LENGTH_SHORT).show();
   }catch(Exception e){Toast.makeText(this,"Simpan gagal",Toast.LENGTH_SHORT).show();}
  }));dialog.show();
 }
 void showLectureComposer(){
  ArrayList<org.json.JSONObject> items=new ArrayList<>();
  for(String key:prefs.getAll().keySet())if(key.startsWith("quote_"))try{items.add(new org.json.JSONObject(prefs.getString(key,"")));}catch(Exception ignored){}
  if(items.isEmpty()){new AlertDialog.Builder(this).setTitle("Penyusun Kuliah Pintar").setMessage("Simpan petikan ulama dahulu untuk membina nota kuliah.").setPositiveButton("Koleksi petikan",(d,w)->showQuoteCollection()).setNegativeButton("Tutup",null).show();return;}
  java.util.Collections.sort(items,(a,b)->Long.compare(a.optLong("created"),b.optLong("created")));
  String[] labels=new String[items.size()];boolean[] checked=new boolean[items.size()];ArrayList<Integer> order=new ArrayList<>();
  for(int i=0;i<items.size();i++){org.json.JSONObject item=items.get(i);String body=item.optString("text");labels[i]=item.optString("topic")+" · "+item.optString("title")+"\n"+body.substring(0,Math.min(90,body.length()));}
  new AlertDialog.Builder(this).setTitle("Pilih petikan mengikut urutan kuliah").setMultiChoiceItems(labels,checked,(d,i,on)->{if(on)order.add(i);else order.remove(Integer.valueOf(i));}).setNegativeButton("Batal",null).setPositiveButton("Susun",(d,w)->{
   if(order.isEmpty()){Toast.makeText(this,"Pilih sekurang-kurangnya satu petikan",Toast.LENGTH_SHORT).show();return;}
   StringBuilder draft=new StringBuilder();
   for(int j=0;j<order.size();j++){
    org.json.JSONObject item=items.get(order.get(j));
    if(j>0)draft.append("\n\n---CLASSIC---\n\n");
    draft.append(j+1).append(". ").append(item.optString("topic")).append("\n\n").append(item.optString("text")).append("\n\nSumber: ").append(item.optString("title"));
    if(!item.optString("reference").isEmpty())draft.append(" — ").append(item.optString("reference"));
    draft.append("\n\nHuraian:\n");
   }
   EditText title=new EditText(this);title.setSingleLine(true);title.setHint("Tajuk kuliah");
   AlertDialog confirm=new AlertDialog.Builder(this).setTitle("Cipta nota kuliah").setView(title).setNegativeButton("Batal",null).setPositiveButton("Cipta",null).create();
   confirm.setOnShowListener(v->confirm.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x->{
    String name=title.getText().toString().trim();if(name.isEmpty()){title.setError("Masukkan tajuk");return;}
    String key="n_"+java.util.UUID.randomUUID().toString();
    boolean ok=prefs.edit().putString(key,draft.toString()).putString("title_"+key,name).putString("cat_"+key,"Tanpa kategori").putLong("created_"+key,System.currentTimeMillis()).putLong("updated_"+key,System.currentTimeMillis()).commit();
    if(ok){confirm.dismiss();openSection(false);edit(key);}else Toast.makeText(this,"Simpan gagal",Toast.LENGTH_SHORT).show();
   }));confirm.show();
  }).show();
 }
 void showThematicIndex(){
  java.util.TreeMap<String,ArrayList<String>> topics=new java.util.TreeMap<>(String.CASE_INSENSITIVE_ORDER);
  for(String id:prefs.getAll().keySet())if(id.startsWith("quote_"))try{
   org.json.JSONObject q=new org.json.JSONObject(prefs.getString(id,""));String topic=q.optString("topic").trim();if(topic.isEmpty())topic="Tanpa tajuk";
   if(!topics.containsKey(topic))topics.put(topic,new ArrayList<>());topics.get(topic).add(id);
  }catch(Exception ignored){}
  if(topics.isEmpty()){new AlertDialog.Builder(this).setTitle("الفهرس الموضوعي").setMessage("Simpan petikan bertopik daripada carian Maktabah terlebih dahulu.").setPositiveButton("Cari petikan",(dg,w)->showGlobalBookSearch()).setNegativeButton("Tutup",null).show();return;}
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(16),dp(8),dp(16),dp(8));
  EditText query=new EditText(this);query.setSingleLine(true);query.setHint("Cari topik Arab atau Melayu");panel.addView(query);
  ScrollView scroll=new ScrollView(this);LinearLayout rows=new LinearLayout(this);rows.setOrientation(1);scroll.addView(rows);panel.addView(scroll,new LinearLayout.LayoutParams(-1,dp(330)));
  final AlertDialog dialog=new AlertDialog.Builder(this).setTitle("الفهرس الموضوعي · Indeks Tematik").setView(panel).setNegativeButton("Tutup",null).create();
  Runnable render=()->{rows.removeAllViews();String filter=normalizeCompareText(query.getText().toString().trim());
   for(String topic:topics.keySet()){if(!normalizeCompareText(topic).contains(filter))continue;
    ArrayList<String> ids=topics.get(topic);java.util.HashSet<String> books=new java.util.HashSet<>();for(String id:ids)try{books.add(new org.json.JSONObject(prefs.getString(id,"")).optString("book"));}catch(Exception ignored){}
    TextView row=text(topic+"   ·   "+ids.size()+" petikan / "+books.size()+" kitab",15);row.setPadding(dp(12),dp(14),dp(12),dp(14));row.setTextColor(0xff176b47);rows.addView(row);row.setOnClickListener(v->{dialog.dismiss();showThematicTopic(topic,ids);});
   }
  };
  query.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence c,int a,int n,int f){}public void onTextChanged(CharSequence c,int a,int b,int n){render.run();}public void afterTextChanged(android.text.Editable e){}});
  render.run();dialog.show();
 }
 void showThematicTopic(String topic,ArrayList<String> ids){
  ArrayList<org.json.JSONObject> quotes=new ArrayList<>();ArrayList<String> valid=new ArrayList<>();
  for(String id:ids)try{quotes.add(new org.json.JSONObject(prefs.getString(id,"")));valid.add(id);}catch(Exception ignored){}
  String[] labels=new String[quotes.size()];for(int i=0;i<labels.length;i++){org.json.JSONObject q=quotes.get(i);String body=q.optString("text");labels[i]=q.optString("title")+" · "+q.optString("reference")+"\n"+body.substring(0,Math.min(120,body.length()));}
  new AlertDialog.Builder(this).setTitle(topic).setItems(labels,(dg,i)->showSavedQuote(valid.get(i),quotes.get(i))).setNegativeButton("Kembali",(dg,w)->showThematicIndex()).show();
 }
 void showQuoteCollection(){
  ArrayList<String> ids=new ArrayList<>();for(String k:prefs.getAll().keySet())if(k.startsWith("quote_"))ids.add(k);
  ArrayList<org.json.JSONObject> items=new ArrayList<>();ArrayList<String> valid=new ArrayList<>();
  for(String id:ids)try{items.add(new org.json.JSONObject(prefs.getString(id,"")));valid.add(id);}catch(Exception ignored){}
  if(items.isEmpty()){new AlertDialog.Builder(this).setTitle("Koleksi petikan ulama").setMessage("Cari teks dalam Maktabah, buka petikan hasil carian dan pilih Simpan petikan.").setPositiveButton("Cari",(d,w)->showGlobalBookSearch()).setNegativeButton("Tutup",null).show();return;}
  java.util.TreeSet<String> topics=new java.util.TreeSet<>();
  for(org.json.JSONObject item:items)topics.add(item.optString("topic").isEmpty()?"Tanpa tajuk":item.optString("topic"));
  ArrayList<String> labels=new ArrayList<>(topics);labels.add(0,"Semua petikan");
  new AlertDialog.Builder(this).setTitle("Koleksi petikan ulama").setItems(labels.toArray(new String[0]),(d,w)->{
   ArrayList<Integer> positions=new ArrayList<>();ArrayList<String> rows=new ArrayList<>();
   for(int i=0;i<items.size();i++){org.json.JSONObject item=items.get(i);String t=item.optString("topic");if(w!=0&&!labels.get(w).equals(t.isEmpty()?"Tanpa tajuk":t))continue;
    String excerpt=item.optString("text");positions.add(i);rows.add(item.optString("title")+"\n"+excerpt.substring(0,Math.min(100,excerpt.length())));
   }
   new AlertDialog.Builder(this).setTitle(labels.get(w)).setItems(rows.toArray(new String[0]),(dd,i)->showSavedQuote(valid.get(positions.get(i)),items.get(positions.get(i)))).setNegativeButton("Kembali",(dd,i)->showQuoteCollection()).show();
  }).setNegativeButton("Tutup",null).show();
 }
 void showSavedQuote(String id,org.json.JSONObject item){
  String key=item.optString("book"),body=item.optString("text"),title=item.optString("title");
  new AlertDialog.Builder(this).setTitle(title).setMessage(body+"\n\n"+item.optString("reference")).setPositiveButton("Tindakan",(outer,action)->new AlertDialog.Builder(this).setTitle("Tindakan petikan").setItems(new String[]{"Buka kitab asal","Banding dengan kitab lain","Salin petikan dan sumber","Padam petikan"},(d,w)->{
   if(w<2){if(!prefs.contains(key)||prefs.getBoolean("deleted_"+key,false)){Toast.makeText(this,"Kitab asal tidak tersedia",Toast.LENGTH_SHORT).show();return;}if(w==0)read(key);else chooseComparison(key);}
   else if(w==2){android.content.ClipboardManager cb=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(cb!=null)cb.setPrimaryClip(android.content.ClipData.newPlainText(title,body+"\n\n"+title+" "+item.optString("reference")));}
   else new AlertDialog.Builder(this).setMessage("Padam petikan ini sahaja?").setNegativeButton("Batal",null).setPositiveButton("Padam",(dd,i)->{prefs.edit().remove(id).apply();showQuoteCollection();}).show();
  }).show()).setNegativeButton("Kembali",(d,w)->showQuoteCollection()).show();
 }
 String normalizeCompareText(String value){
  StringBuilder out=new StringBuilder(value.length());for(int i=0;i<value.length();i++){char ch=normalizeSearchChar(value.charAt(i));if(ch!=0)out.append(ch);}return out.toString();
 }
 char normalizeSearchChar(char c){
  if(c>=0x0610&&c<=0x061a||c>=0x064b&&c<=0x065f||c==0x0670||c==0x0640||c>=0x06d6&&c<=0x06dc||c>=0x06df&&c<=0x06e4||c>=0x06e7&&c<=0x06e8||c>=0x06ea&&c<=0x06ed)return 0;
  if(c=='أ'||c=='إ'||c=='آ'||c=='ٱ')return 'ا';
  if(c=='ى')return 'ي';
  return Character.toLowerCase(c);
 }
 boolean smartSearchMatches(String content,String query){String normalized=normalizeCompareText(query).trim();return !normalized.isEmpty()&&matchesSearch(content,normalized.split("\\s+"));
 }
 void showComparison(String a,String b){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.HORIZONTAL);panel.setBackgroundColor(0xfff8f7f0);
  final String[] active={a,b};
  for(int side=0;side<2;side++){
   final int index=side;
   LinearLayout column=new LinearLayout(this);column.setOrientation(LinearLayout.VERTICAL);column.setPadding(dp(6),dp(6),dp(6),dp(6));panel.addView(column,new LinearLayout.LayoutParams(0,-1,1));
   TextView title=text("",15);title.setTextColor(0xff176b47);title.setGravity(Gravity.CENTER);title.setTypeface(null,android.graphics.Typeface.BOLD);title.setMaxLines(2);column.addView(title);
   LinearLayout tools=new LinearLayout(this);column.addView(tools);
   Button change=new Button(this);change.setText("Tukar");tools.addView(change,new LinearLayout.LayoutParams(0,-2,1));
   Button find=new Button(this);find.setText("Cari");tools.addView(find,new LinearLayout.LayoutParams(0,-2,1));
   ScrollView scroll=new ScrollView(this);column.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
   TextView content=text("",15);applySharedTextMetrics(content);content.setTextColor(0xff26352d);content.setGravity(Gravity.START);content.setTextIsSelectable(true);scroll.addView(content);
   final boolean[] restoring={false};
   Runnable load=()->{
    restoring[0]=true;
    String key=active[index];int saved=prefs.getInt("compare_y_"+key,0);
    title.setText(prefs.getString("title_"+key,"Tanpa tajuk"));content.setText(formattedReadingText(prefs.getString(key,"")));
    scroll.post(()->{if(key.equals(active[index])){scroll.scrollTo(0,saved);restoring[0]=false;}});
   };
   scroll.setOnScrollChangeListener((v,x,y,ox,oy)->{if(!restoring[0])prefs.edit().putInt("compare_y_"+active[index],y).apply();});
   change.setOnClickListener(v->{
    ArrayList<String> keys=new ArrayList<>(),names=new ArrayList<>();
    for(String k:prefs.getAll().keySet())if(k.startsWith("m_")&&prefs.getAll().get(k) instanceof String&&!prefs.getBoolean("deleted_"+k,false)&&!k.equals(active[1-index]))keys.add(k);
    java.util.Collections.sort(keys,(x,y)->prefs.getString("title_"+x,"").compareToIgnoreCase(prefs.getString("title_"+y,"")));
    for(String k:keys)names.add(prefs.getString("title_"+k,"Tanpa tajuk"));
    new AlertDialog.Builder(this).setTitle("Tukar kitab").setItems(names.toArray(new String[0]),(d,i)->{active[index]=keys.get(i);load.run();}).show();
   });
   find.setOnClickListener(v->{
    EditText term=new EditText(this);term.setSingleLine(true);term.setHint("Arab atau Melayu");
    new AlertDialog.Builder(this).setTitle("Cari dalam kitab ini").setView(term).setNegativeButton("Batal",null).setPositiveButton("Cari",(d,w)->{
     String q=normalizeCompareText(term.getText().toString().trim());if(q.isEmpty())return;
     CharSequence original=formattedReadingText(prefs.getString(active[index],""));
     StringBuilder normalized=new StringBuilder();ArrayList<Integer> offsets=new ArrayList<>();
     for(int j=0;j<original.length();j++){String ch=normalizeCompareText(original.subSequence(j,j+1).toString());for(int z=0;z<ch.length();z++){normalized.append(ch.charAt(z));offsets.add(j);}}
     android.text.SpannableString marked=new android.text.SpannableString(original);ArrayList<Integer> hits=new ArrayList<>();int at=0;
     while((at=normalized.indexOf(q,at))>=0&&hits.size()<1000){int first=offsets.get(at),last=offsets.get(at+q.length()-1)+1;hits.add(first);marked.setSpan(new android.text.style.BackgroundColorSpan(0xffffe39b),first,last,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);at+=q.length();}
     if(hits.isEmpty()){Toast.makeText(this,"Tiada padanan",Toast.LENGTH_SHORT).show();return;}
     content.setText(marked);String[] results=new String[hits.size()];
     for(int j=0;j<hits.size();j++){int offset=hits.get(j);results[j]=original.subSequence(Math.max(0,offset-20),Math.min(original.length(),offset+70)).toString().replace('\n',' ');}
     new AlertDialog.Builder(this).setTitle("Padanan: "+hits.size()).setItems(results,(dialog,i)->content.post(()->{android.text.Layout layout=content.getLayout();if(layout!=null)scroll.scrollTo(0,layout.getLineTop(layout.getLineForOffset(hits.get(i)))+content.getTotalPaddingTop());})).show();
    }).show();
   });
   load.run();
   if(side==0){View divider=new View(this);divider.setBackgroundColor(0xffc5a66b);panel.addView(divider,new LinearLayout.LayoutParams(dp(1),-1));}
  }
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Perbandingan dua kitab").setView(panel).setPositiveButton("Tutup",null).create();
  dialog.show();if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,-1);
 }
 void startContentImport(){
  Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);
  intent.addCategory(Intent.CATEGORY_OPENABLE);
  intent.setType("application/json");
  startActivityForResult(intent,CONTENT_IMPORT);
 }
 void importContent(android.net.Uri uri){
  try{
   java.io.ByteArrayOutputStream buffer=new java.io.ByteArrayOutputStream();
   try(java.io.InputStream in=getContentResolver().openInputStream(uri)){
    if(in==null)throw new java.io.IOException("Fail tidak dapat dibaca");
    byte[] chunk=new byte[8192];int n,total=0;
    while((n=in.read(chunk))!=-1){total+=n;if(total>5*1024*1024)throw new java.io.IOException("Fail terlalu besar");buffer.write(chunk,0,n);}
   }
   org.json.JSONObject doc=new org.json.JSONObject(new String(buffer.toByteArray(),java.nio.charset.StandardCharsets.UTF_8));
   if(!"DinNote-content-v1".equals(doc.optString("format")))throw new java.io.IOException("Format JSON tidak disokong");
   org.json.JSONArray items=doc.getJSONArray("items");
   if(items.length()<1||items.length()>1000)throw new java.io.IOException("Had 1 hingga 1000 nota");
   java.util.ArrayList<org.json.JSONObject> checked=new java.util.ArrayList<>();
   for(int i=0;i<items.length();i++){
    org.json.JSONObject item=items.getJSONObject(i);
    String section=item.getString("section"),title=item.getString("title"),content=item.getString("content");
    if(!(section.equals("nota")||section.equals("maktabah"))||title.trim().isEmpty()||title.length()>300||content.trim().isEmpty()||content.length()>200000)throw new java.io.IOException("Item "+(i+1)+" tidak sah");
    checked.add(item);
   }
   android.content.SharedPreferences.Editor edit=prefs.edit();
   for(org.json.JSONObject item:checked){
    boolean book=item.getString("section").equals("maktabah");
    String id=(book?"m_":"n_")+java.util.UUID.randomUUID().toString();
    edit.putString(id,item.getString("content")).putLong("created_"+id,System.currentTimeMillis());
    edit.putString("title_"+id,item.getString("title"));
    edit.putString("cat_"+id,item.optString("category","Tanpa kategori"));
   }
   if(!edit.commit())throw new java.io.IOException("Simpanan gagal");
   Toast.makeText(this,checked.size()+" nota berjaya diimport",Toast.LENGTH_LONG).show();
   notesPage();
  }catch(Exception e){android.util.Log.e("DinNote","Import gagal",e);new AlertDialog.Builder(this).setTitle("Import gagal").setMessage(e.getMessage()).setPositiveButton("OK",null).show();}
 }
 void startRestore(){
  Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);
  intent.addCategory(Intent.CATEGORY_OPENABLE);
  intent.setType("application/json");
  startActivityForResult(intent,BACKUP_OPEN);
 }

 void startPdfExport(){
  if(editor==null)return;
  save();
  pdfExportTitle=titleEditor==null?"":titleEditor.getText().toString().trim();
  if(pdfExportTitle.isEmpty())pdfExportTitle=maktabah?"Kitab DinNote":"Nota DinNote";
  pdfExportBody=editor.getText().toString();
  if(pdfExportBody.trim().isEmpty()){Toast.makeText(this,"Tiada teks untuk dieksport",Toast.LENGTH_LONG).show();return;}
  String name=pdfExportTitle.replaceAll("[^\\p{L}\\p{N} ._-]","_");
  if(name.length()>70)name=name.substring(0,70);
  Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT);
  intent.addCategory(Intent.CATEGORY_OPENABLE);intent.setType("application/pdf");
  intent.putExtra(Intent.EXTRA_TITLE,name+".pdf");
  startActivityForResult(intent,PDF_EXPORT_CREATE);
 }
 void writePdfExport(android.net.Uri uri) throws java.io.IOException{
  final int width=595,height=842,margin=48,contentWidth=width-2*margin;
  android.graphics.pdf.PdfDocument pdf=new android.graphics.pdf.PdfDocument();
  android.text.TextPaint bodyPaint=new android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG);
  bodyPaint.setColor(0xff263e34);bodyPaint.setTextSize(12.5f);
  bodyPaint.setTypeface(android.graphics.Typeface.create("sans-serif",0));
  android.text.TextPaint titlePaint=new android.text.TextPaint(bodyPaint);
  titlePaint.setTextSize(19);titlePaint.setColor(0xff176b47);
  titlePaint.setTypeface(android.graphics.Typeface.create("sans-serif",1));
  android.graphics.pdf.PdfDocument.Page sheet=null;
  int page=0,y=0;
  try{
   String[] blocks=(pdfExportTitle+"\n\n"+pdfExportBody).split("\n",-1);
   for(int i=0;i<blocks.length;i++){
    String line=blocks[i].isEmpty()?" ":blocks[i];
    boolean arabicLine=line.matches(".*[\\u0600-\\u06FF].*"); android.text.TextPaint paint=i==0?titlePaint:(arabicLine?new android.text.TextPaint(bodyPaint):bodyPaint); if(i!=0&&arabicLine)paint.setTextSize(17f);
    android.text.StaticLayout layout=android.text.StaticLayout.Builder.obtain(line,0,line.length(),paint,contentWidth)
      .setAlignment(android.text.Layout.Alignment.ALIGN_NORMAL)
      .setTextDirection(android.text.TextDirectionHeuristics.FIRSTSTRONG_LTR)
      .setIncludePad(false).build();
    int first=0;
    while(first<layout.getLineCount()){
     if(sheet==null){
      sheet=pdf.startPage(new android.graphics.pdf.PdfDocument.PageInfo.Builder(width,height,++page).create());
      android.graphics.Paint accent=new android.graphics.Paint();
      accent.setColor(0xff176b47);sheet.getCanvas().drawRect(margin,28,width-margin,31,accent);
      y=margin+10;
     }
     int last=first,remaining=height-margin-40-y;
     while(last<layout.getLineCount()&&layout.getLineBottom(last)-layout.getLineTop(first)<=remaining)last++;
     if(last==first){finishPdfExportPage(pdf,sheet,page,width,height,margin);sheet=null;continue;}
     android.graphics.Canvas canvas=sheet.getCanvas();
     canvas.save();canvas.translate(margin,y-layout.getLineTop(first));
     canvas.clipRect(0,layout.getLineTop(first),contentWidth,layout.getLineBottom(last-1));
     layout.draw(canvas);canvas.restore();
     y+=layout.getLineBottom(last-1)-layout.getLineTop(first);
     first=last;
     if(first<layout.getLineCount()){finishPdfExportPage(pdf,sheet,page,width,height,margin);sheet=null;}
    }
    y+=i==0?16:8;
    if(sheet!=null&&y>height-margin-55){finishPdfExportPage(pdf,sheet,page,width,height,margin);sheet=null;}
   }
   if(sheet!=null){finishPdfExportPage(pdf,sheet,page,width,height,margin);sheet=null;}
   try(java.io.OutputStream out=getContentResolver().openOutputStream(uri)){
    if(out==null)throw new java.io.IOException("Tidak dapat membuka fail destinasi");
    pdf.writeTo(out);
   }
  }finally{if(sheet!=null)pdf.finishPage(sheet);pdf.close();}
 }
 void finishPdfExportPage(android.graphics.pdf.PdfDocument pdf,android.graphics.pdf.PdfDocument.Page sheet,int number,int width,int height,int margin){
  android.graphics.Paint footer=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
  footer.setColor(0xff75877e);footer.setTextSize(9);
  sheet.getCanvas().drawText("DinNote - Emerald Pearl",margin,height-27,footer);
  String numberText=String.valueOf(number);
  sheet.getCanvas().drawText(numberText,width-margin-footer.measureText(numberText),height-27,footer);
  pdf.finishPage(sheet);
 }
 static final int DIN_PHOTO_PICK=27181,DIN_PHOTO_CAMERA=27182;
 android.net.Uri pendingDinPhoto;
 void showPhotoLinks(boolean editing){
  String body=editing&&editor!=null?editor.getText().toString():selected==null?"":prefs.getString(selected,"");
  java.util.ArrayList<String> labels=new java.util.ArrayList<>(), links=new java.util.ArrayList<>();
  if(editing){labels.add("Tangkap gambar baharu");labels.add("Pilih gambar sedia ada");}
  java.util.regex.Matcher m=java.util.regex.Pattern.compile("DINPHOTO:([A-Za-z0-9_-]+)").matcher(body);
  while(m.find()){links.add(m.group());labels.add("Gambar "+links.size());}
  if(labels.isEmpty()){Toast.makeText(this,"Tiada gambar",Toast.LENGTH_SHORT).show();return;}
  new AlertDialog.Builder(this).setTitle("Catatan Bergambar").setItems(labels.toArray(new String[0]),(d,i)->{
   if(editing&&i==0){captureDinPhoto();return;}
   if(editing&&i==1){try{Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT);pick.setType("image/*");pick.addCategory(Intent.CATEGORY_OPENABLE);pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);startActivityForResult(pick,DIN_PHOTO_PICK);}catch(Exception e){Toast.makeText(this,"Galeri tidak tersedia",Toast.LENGTH_SHORT).show();}return;}
   String marker=links.get(i-(editing?2:0));showDinPhoto(marker,editing);
  }).setNegativeButton("Tutup",null).show();
 }
 void captureDinPhoto(){
  if(android.os.Build.VERSION.SDK_INT<29){Toast.makeText(this,"Kamera memerlukan Android 10 atau lebih baharu",Toast.LENGTH_SHORT).show();return;}
  try{
   android.content.ContentValues values=new android.content.ContentValues();
   values.put(android.provider.MediaStore.Images.Media.DISPLAY_NAME,"DinNote_"+System.currentTimeMillis()+".jpg");
   values.put(android.provider.MediaStore.Images.Media.MIME_TYPE,"image/jpeg");
   values.put(android.provider.MediaStore.Images.Media.RELATIVE_PATH,"Pictures/DinNote");
   pendingDinPhoto=getContentResolver().insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,values);
   if(pendingDinPhoto==null)throw new java.io.IOException();
   Intent camera=new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
   camera.putExtra(android.provider.MediaStore.EXTRA_OUTPUT,pendingDinPhoto);
   camera.setClipData(android.content.ClipData.newRawUri("DinNote",pendingDinPhoto));
   camera.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_READ_URI_PERMISSION);
   startActivityForResult(camera,DIN_PHOTO_CAMERA);
  }catch(Exception e){if(pendingDinPhoto!=null)try{getContentResolver().delete(pendingDinPhoto,null,null);}catch(Exception ignored){}pendingDinPhoto=null;Toast.makeText(this,"Kamera tidak tersedia",Toast.LENGTH_SHORT).show();}
 }
 void insertDinPhoto(android.net.Uri uri){
  if(editor==null||uri==null)return;
  String encoded=android.util.Base64.encodeToString(uri.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8),android.util.Base64.URL_SAFE|android.util.Base64.NO_WRAP|android.util.Base64.NO_PADDING);
  insertEditorText("\nDINPHOTO:"+encoded+"\n");
 }
 void showDinPhoto(String marker,boolean editing){
  android.widget.ImageView image=new android.widget.ImageView(this);image.setAdjustViewBounds(true);
  android.graphics.Bitmap bitmap=null;
  try{
   String address=new String(android.util.Base64.decode(marker.substring(9),android.util.Base64.URL_SAFE),java.nio.charset.StandardCharsets.UTF_8);
   android.net.Uri uri=android.net.Uri.parse(address);
   if(!"content".equals(uri.getScheme()))throw new java.io.IOException();
   android.graphics.BitmapFactory.Options opt=new android.graphics.BitmapFactory.Options();opt.inJustDecodeBounds=true;
   try(java.io.InputStream in=getContentResolver().openInputStream(uri)){android.graphics.BitmapFactory.decodeStream(in,null,opt);}
   opt.inSampleSize=1;while(Math.max(opt.outWidth,opt.outHeight)/opt.inSampleSize>2400)opt.inSampleSize*=2;
   opt.inJustDecodeBounds=false;
   try(java.io.InputStream in=getContentResolver().openInputStream(uri)){bitmap=android.graphics.BitmapFactory.decodeStream(in,null,opt);}
  }catch(Exception ignored){}
  AlertDialog.Builder dialog=new AlertDialog.Builder(this).setTitle("Gambar").setPositiveButton("Tutup",null);
  if(bitmap==null)dialog.setMessage("Gambar tidak ditemui atau akses tidak tersedia.");else{image.setImageBitmap(bitmap);image.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);image.setMinimumHeight(dp(280));final float[] zoom={1f};android.view.ScaleGestureDetector detector=new android.view.ScaleGestureDetector(this,new android.view.ScaleGestureDetector.SimpleOnScaleGestureListener(){@Override public boolean onScale(android.view.ScaleGestureDetector d){zoom[0]=Math.max(1f,Math.min(5f,zoom[0]*d.getScaleFactor()));image.setScaleX(zoom[0]);image.setScaleY(zoom[0]);return true;}});image.setOnTouchListener((v,event)->{detector.onTouchEvent(event);return true;});dialog.setView(image);}
  if(editing)dialog.setNeutralButton("Buang pautan",(d,w)->{if(editor!=null){int pos=editor.getText().toString().indexOf(marker);if(pos>=0)editor.getText().delete(pos,pos+marker.length());}});
  dialog.show();
 }
 @Override protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request==DIN_PHOTO_PICK){if(result==RESULT_OK&&data!=null&&data.getData()!=null){try{getContentResolver().takePersistableUriPermission(data.getData(),Intent.FLAG_GRANT_READ_URI_PERMISSION);insertDinPhoto(data.getData());}catch(Exception e){Toast.makeText(this,"Akses gambar tidak dapat disimpan",Toast.LENGTH_SHORT).show();}}return;}
  if(request==DIN_PHOTO_CAMERA){android.net.Uri uri=pendingDinPhoto;pendingDinPhoto=null;if(result==RESULT_OK)insertDinPhoto(uri);else if(uri!=null)try{getContentResolver().delete(uri,null,null);}catch(Exception ignored){}return;}
  if(result!=RESULT_OK||data==null||data.getData()==null)return;
  android.net.Uri uri=data.getData();
  if(request==4917){previewRestoreBackup(uri,true);return;}
  if(request==PDF_EXPORT_CREATE){try{writePdfExport(uri);Toast.makeText(this,"PDF berjaya disimpan",Toast.LENGTH_LONG).show();}catch(Exception e){android.util.Log.e("DinNote","PDF export failed",e);new AlertDialog.Builder(this).setTitle("Eksport PDF gagal").setMessage(String.valueOf(e.getMessage())).setPositiveButton("OK",null).show();}finally{pdfExportTitle="";pdfExportBody="";}return;} if(request==BOOK_TEXT_IMPORT){importBookText(uri);return;}
  if(request==BACKUP_CREATE){
   try{
    org.json.JSONObject obj=new org.json.JSONObject();
    obj.put("format","DinNote-backup-v1");
    // Informational metadata for future SQLite migration; v1 backups stay compatible.
    obj.put("storage","SharedPreferences");
    obj.put("exported_at",System.currentTimeMillis());
    obj.put("app_package",getPackageName());
    org.json.JSONObject values=new org.json.JSONObject();
    for(java.util.Map.Entry<String,?> entry:prefs.getAll().entrySet()){
     Object value=entry.getValue();
     if(value instanceof String||value instanceof Boolean||value instanceof Number)values.put(entry.getKey(),value);
    }
    if(values.length()==0)throw new java.io.IOException("Tiada data untuk disandarkan");
    obj.put("data",values);
    // Integrity digest covers the canonical JSON representation of the stored values.
    obj.put("data_sha256",backupDigest(values));
    // Write one JSON preference at a time, avoiding a second full-size serialized backup in RAM.
    java.security.MessageDigest expected=java.security.MessageDigest.getInstance("SHA-256");
    final long[] written={0};
    try(java.io.OutputStream raw=getContentResolver().openOutputStream(uri,"wt")){
     if(raw==null)throw new java.io.IOException("Tidak dapat membuka fail");
     java.io.OutputStream bounded=new java.io.OutputStream(){
      @Override public void write(int b)throws java.io.IOException{byte[] one={(byte)b};write(one,0,1);}
      @Override public void write(byte[] b,int off,int len)throws java.io.IOException{if(written[0]+len>BACKUP_MAX_BYTES)throw new java.io.IOException("Sandaran melebihi had 200 MB");raw.write(b,off,len);expected.update(b,off,len);written[0]+=len;}
      @Override public void flush()throws java.io.IOException{raw.flush();}
     };
     java.io.Writer writer=new java.io.BufferedWriter(new java.io.OutputStreamWriter(bounded,java.nio.charset.StandardCharsets.UTF_8));
     writer.write("{");java.util.Iterator<String> meta=obj.keys();boolean first=true;
     while(meta.hasNext()){String k=meta.next();if(k.equals("data"))continue;if(!first)writer.write(",");first=false;writer.write(org.json.JSONObject.quote(k));writer.write(":");writer.write(backupJsonValue(obj.get(k)));}
     writer.write(",\"data\":{");java.util.Iterator<String> dataKeys=values.keys();first=true;
     while(dataKeys.hasNext()){String k=dataKeys.next();if(!first)writer.write(",");first=false;writer.write(org.json.JSONObject.quote(k));writer.write(":");writer.write(backupJsonValue(values.get(k)));}
     writer.write("}}");writer.flush();
    }
    // Verify the saved document can be reopened and its bytes match the exported snapshot.
    java.security.MessageDigest verifier=java.security.MessageDigest.getInstance("SHA-256");
    int verifiedBytes=0;
    try(java.io.InputStream check=getContentResolver().openInputStream(uri)){
     if(check==null)throw new java.io.IOException("Fail sandaran tidak boleh dibaca semula");
     byte[] chunk=new byte[8192];int count;
     while((count=check.read(chunk))!=-1){
      verifiedBytes+=count;
      if(verifiedBytes>BACKUP_MAX_BYTES)throw new java.io.IOException("Fail sandaran terlalu besar");
      verifier.update(chunk,0,count);
     }
    }
    if(verifiedBytes!=written[0]||
       !java.util.Arrays.equals(expected.digest(),verifier.digest()))
     throw new java.io.IOException("Pengesahan fail sandaran gagal; sila buat sandaran semula");
    Toast.makeText(this,"Backup berjaya disimpan dan disahkan",Toast.LENGTH_LONG).show();
   }catch(Exception e){Toast.makeText(this,"Backup gagal: "+e.getMessage(),Toast.LENGTH_LONG).show();}
  }else if(request==CONTENT_IMPORT){
   importContent(uri);
  }else if(request==BACKUP_OPEN){
   previewRestoreBackup(uri);
  }
 }
 void previewRestoreBackup(android.net.Uri uri){previewRestoreBackup(uri,false);}
 void previewRestoreBackup(android.net.Uri uri,boolean inspectOnly){
  try{
   java.io.ByteArrayOutputStream buffer=new java.io.ByteArrayOutputStream();
   try(java.io.InputStream in=getContentResolver().openInputStream(uri)){
    if(in==null)throw new java.io.IOException("Fail tidak dapat dibaca");
    byte[] chunk=new byte[8192];int n,total=0;
    while((n=in.read(chunk))!=-1){total+=n;if(total>BACKUP_MAX_BYTES)throw new java.io.IOException("Fail melebihi had 200 MB");buffer.write(chunk,0,n);}
   }
   if(buffer.size()==0)throw new java.io.IOException("Fail sandaran kosong; data sedia ada tidak diubah");
   org.json.JSONObject backup=new org.json.JSONObject(new String(buffer.toByteArray(),java.nio.charset.StandardCharsets.UTF_8));
   if(!"DinNote-backup-v1".equals(backup.optString("format")))throw new java.io.IOException("Format sandaran tidak sah");
   if(backup.has("data_sha256")&&!(backup.opt("data_sha256") instanceof String))
    throw new java.io.IOException("Jenis checksum sandaran tidak sah; data sedia ada tidak diubah");
   if(backup.has("data_sha256")&&!backup.optString("data_sha256","").matches("[0-9a-fA-F]{64}"))
    throw new java.io.IOException("Format checksum sandaran tidak sah; data sedia ada tidak diubah");
   if(backup.has("app_package")&&(! (backup.opt("app_package") instanceof String)||!getPackageName().equals(backup.optString("app_package"))))
    throw new java.io.IOException("Sandaran bukan daripada DinNote");
   if(!backup.has("data")||!(backup.opt("data") instanceof org.json.JSONObject))
    throw new java.io.IOException("Kandungan sandaran tidak sah; data sedia ada tidak diubah");
   org.json.JSONObject values=backup.getJSONObject("data");
   if(backup.has("data_sha256")&&!backupDigest(values).equalsIgnoreCase(backup.getString("data_sha256")))
    throw new java.io.IOException("Integriti fail sandaran gagal");
   int notes=0,books=0,collections=0;
   java.util.Iterator<String> keys=values.keys();
   while(keys.hasNext()){
    String key=keys.next();
    Object value=values.get(key);
    if(key.startsWith("n_")&&!Boolean.TRUE.equals(values.opt("deleted_"+key)))notes++;
    if(key.startsWith("m_")&&!Boolean.TRUE.equals(values.opt("deleted_"+key)))books++;
    if(key.startsWith("smart_collection_name_")){
     if(!(value instanceof String))throw new java.io.IOException("Nama kumpulan MyNote tidak sah");
     String id=key.substring("smart_collection_name_".length());
     Object items=values.opt("smart_collection_"+id);
     if(items!=null){
      if(!(items instanceof String))throw new java.io.IOException("Jenis kandungan MyNote tidak sah: "+value);
      try{new org.json.JSONArray((String)items);}catch(org.json.JSONException ex){throw new java.io.IOException("Format kandungan MyNote tidak sah: "+value);}
     }
     if(items!=null)collections++;
    }
   }
   if(notes+books==0)throw new java.io.IOException("Tiada nota atau kitab dalam sandaran");
   // Validate essential types before presenting a restore confirmation.
   java.util.Iterator<String> previewKeys=values.keys();
   while(previewKeys.hasNext()){
    String itemKey=previewKeys.next();
    Object itemValue=values.get(itemKey);
    validateBackupReaderSetting(itemKey,itemValue);
    if(itemValue==null||itemValue==org.json.JSONObject.NULL||
       !(itemValue instanceof String||itemValue instanceof Boolean||itemValue instanceof Number))
     throw new java.io.IOException("Jenis data sandaran tidak disokong");
    if((itemKey.startsWith("title_n_")||itemKey.startsWith("title_m_")||
        itemKey.startsWith("cat_n_")||itemKey.startsWith("cat_m_")||
        itemKey.equals("categories_n")||itemKey.equals("categories_m"))&&!(itemValue instanceof String))
     throw new java.io.IOException("Tajuk atau kategori dalam sandaran tidak sah");
   }
   if(values.length()>100000)throw new java.io.IOException("Terlalu banyak rekod sandaran");
   final String verifiedDigest=backupDigest(values);
   String filename="Fail sandaran DinNote";
   try(android.database.Cursor cursor=getContentResolver().query(uri,new String[]{android.provider.OpenableColumns.DISPLAY_NAME},null,null,null)){
    if(cursor!=null&&cursor.moveToFirst()&&!cursor.isNull(0))filename=cursor.getString(0);
   }catch(Exception ignored){}

   LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(22),dp(12),dp(22),dp(12));
   TextView title=text("✓  Fail sandaran dikenal pasti",17);title.setTypeface(null,android.graphics.Typeface.BOLD);title.setTextColor(0xff566a70);panel.addView(title);
   TextView fileLabel=text(filename,14);panel.addView(fileLabel);
   TextView sizeLabel=text(String.format(java.util.Locale.US,"%.2f MB",buffer.size()/1000000.0),22);sizeLabel.setTextColor(0xff19694f);sizeLabel.setTypeface(null,android.graphics.Typeface.BOLD);panel.addView(sizeLabel);
   String[] stats={"Nota: "+notes,"Maktabah: "+books,"MyNote: "+collections,"Integriti: "+(backup.has("data_sha256")?"Sepadan":"Tiada checksum")};
   for(int i=0;i<4;i+=2){
    LinearLayout row=new LinearLayout(this);row.setOrientation(0);panel.addView(row);
    for(int j=i;j<i+2;j++){TextView tile=text(stats[j],14);tile.setTextColor(0xff19694f);tile.setPadding(dp(10),dp(12),dp(10),dp(12));tile.setBackground(rounded(0xffeaf2ed,0xffdbe9de,8));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);lp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(tile,lp);}
   }
   TextView details=text("✓ Format DinNote disokong\n"+(backup.has("app_package")?"✓ Identiti aplikasi sepadan":"Identiti aplikasi tidak direkodkan")+"\n"+(backup.has("data_sha256")?"✓ Checksum SHA-256 sepadan":"Perhatian: sandaran lama tanpa checksum")+"\n✓ Kandungan asas ditemui",14);
   details.setTextColor(0xff19694f);details.setPadding(dp(8),dp(12),dp(8),dp(8));panel.addView(details);
   if(inspectOnly){
    TextView notice=text("Tiada Restore dilakukan dan tiada data sedia ada diubah.",13);notice.setPadding(dp(8),dp(12),dp(8),dp(8));panel.addView(notice);
    ScrollView backupScroll=new ScrollView(this);backupScroll.addView(panel);
    new AlertDialog.Builder(this).setTitle("Laporan Pemeriksaan Backup").setView(backupScroll)
     .setNeutralButton("Restore Preview",(dialog,which)->showBackupSimulation(values))
     .setPositiveButton("Tutup",null).show();return;
   }
   TextView warning=text("Perhatian: Pemulihan akan menggantikan semua data sedia ada. Sandaran kecemasan data semasa mesti berjaya disimpan dan disahkan sebelum data diganti.",13);
   warning.setTextColor(0xff75572d);warning.setPadding(dp(8),dp(16),dp(8),dp(8));panel.addView(warning);
   new AlertDialog.Builder(this).setTitle("Pulihkan Data DinNote").setView(panel)
    .setNegativeButton("Batal",null)
    .setPositiveButton("Pulihkan Sekarang",(dialog,which)->restoreBackup(uri,verifiedDigest)).show();
  }catch(Exception e){
   new AlertDialog.Builder(this).setTitle(inspectOnly?"Pemeriksaan backup gagal":"Sandaran tidak dapat dipulihkan")
    .setMessage((e instanceof org.json.JSONException?"Format JSON fail sandaran tidak sah.":e.getMessage())+"\n\nData sedia ada tidak diubah.")
    .setPositiveButton("Tutup",null).show();
  }
 }
 void showPostRestoreReport(String report){
  LinearLayout content=new LinearLayout(this);content.setOrientation(1);content.setPadding(dp(20),dp(8),dp(20),dp(14));
  java.util.ArrayList<String> stats=new java.util.ArrayList<>();
  java.util.LinkedHashMap<String,java.util.ArrayList<String>> missingSources=new java.util.LinkedHashMap<>();
  java.util.ArrayList<String> other=new java.util.ArrayList<>();
  java.util.regex.Pattern missing=java.util.regex.Pattern.compile("^• (.*): Petikan ([0-9]+): amaran pautan sumber tidak tersedia \\(petikan dikekalkan\\)$");
  for(String line:report.split("\n")){
   if(line.trim().isEmpty())continue;
   if(line.matches("^(Nota|Maktabah|Kumpulan MyNote|Perhatian): [0-9]+$")){
    stats.add(line.replace("Kumpulan MyNote:","MyNote:"));continue;
   }
   java.util.regex.Matcher match=missing.matcher(line);
   if(match.matches()){
    String group=match.group(1);
    if(!missingSources.containsKey(group))missingSources.put(group,new java.util.ArrayList<>());
    missingSources.get(group).add(match.group(2));continue;
   }
   other.add(line);
  }
  for(int i=0;i<stats.size();i+=2){
   LinearLayout row=new LinearLayout(this);row.setOrientation(0);content.addView(row);
   for(int j=i;j<Math.min(i+2,stats.size());j++){
    String label=stats.get(j);boolean warning=label.startsWith("Perhatian:")&&!label.endsWith(": 0");
    TextView tile=text(label,14);tile.setTextColor(warning?0xff94691f:0xff19694f);
    tile.setPadding(dp(10),dp(10),dp(10),dp(10));
    tile.setBackground(rounded(warning?0xfffaf4e8:0xffeaf2ed,warning?0xffe7dbc2:0xffdbe9de,8));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);lp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(tile,lp);
   }
  }
  for(java.util.Map.Entry<String,java.util.ArrayList<String>> entry:missingSources.entrySet()){
   LinearLayout group=new LinearLayout(this);group.setOrientation(1);group.setPadding(dp(12),dp(9),dp(12),dp(9));
   group.setBackground(rounded(0xfffafbf7,0xffdbe9de,8));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(dp(3),dp(7),dp(3),0);content.addView(group,lp);
   TextView heading=text(entry.getKey()+" · "+entry.getValue().size()+" amaran",14);
   heading.setTypeface(null,android.graphics.Typeface.BOLD);heading.setTextColor(0xff94691f);group.addView(heading);
   TextView indices=text("Petikan "+android.text.TextUtils.join(", ",entry.getValue()),14);indices.setPadding(0,dp(5),0,0);group.addView(indices);
  }
  if(!missingSources.isEmpty()){
   TextView note=text("Pautan sumber tidak tersedia. Petikan berkenaan dikekalkan.",13);
   note.setTextColor(0xff566a70);note.setPadding(dp(3),dp(9),dp(3),dp(4));content.addView(note);
  }
  for(String line:other){
   TextView detail=text(line,13);detail.setTextColor(line.startsWith("•")?0xff94691f:0xff566a70);
   detail.setPadding(dp(3),dp(5),dp(3),dp(5));content.addView(detail);
  }
  TextView safe=text("Amaran kandungan tidak diubah secara automatik.",12);safe.setTextColor(0xff566a70);
  safe.setPadding(dp(3),dp(9),dp(3),0);content.addView(safe);
  ScrollView scroll=new ScrollView(this);scroll.addView(content);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Post-Restore Health Check").setView(scroll).setPositiveButton("Tutup",null).create();
  dialog.show();
  if(dialog.getWindow()!=null)dialog.getWindow().setLayout(Math.min(dp(600),getResources().getDisplayMetrics().widthPixels-dp(32)),-2);
 }
 void showBackupSimulation(org.json.JSONObject values){
  final java.util.Map<String,Object> snapshot=new java.util.HashMap<>();
  java.util.Iterator<String> keys=values.keys();
  while(keys.hasNext()){String key=keys.next();snapshot.put(key,values.opt(key));}
  final java.util.Map<String,?> current=prefs.getAll();
  final AlertDialog progress=new AlertDialog.Builder(this).setTitle("Restore Preview").setMessage("Memeriksa struktur sandaran…").setCancelable(false).create();
  progress.show();
  new Thread(()->{
   String report;
   try{
    int added=0,missing=0,changed=0,same=0;
    java.util.Set<String> all=new java.util.HashSet<>(snapshot.keySet());all.addAll(current.keySet());
    for(String key:all){
     if(!(key.startsWith("n_")||key.startsWith("m_")))continue;
     boolean a=current.containsKey(key)&&!Boolean.TRUE.equals(current.get("deleted_"+key));
     boolean b=snapshot.containsKey(key)&&!Boolean.TRUE.equals(snapshot.get("deleted_"+key));
     if(!a&&!b)continue;
     if(!a)added++;else if(!b)missing++;else{
      boolean equal=true;
      for(String prefix:new String[]{"","title_","cat_","book_template_"})if(!java.util.Objects.equals(current.get(prefix+key),snapshot.get(prefix+key)))equal=false;
      if(equal)same++;else changed++;
     }
    }
    String health=DataHealthCheck.inspect(snapshot);
    int footer=health.lastIndexOf("\nPemeriksaan ini turut");
    if(footer>=0)health=health.substring(0,footer);
    report="Perbandingan Nota dan Maktabah (rekod aktif)\nBaharu dalam backup: "+added+"\nTiada dalam backup: "+missing+"\nBerbeza: "+changed+"\nSepadan: "+same+"\n\nPemeriksaan struktur backup\n"+health+"\n\nSemakan Board, Matan, kotak, jadual dan pautan MyNote mengikut skop Health Check. Perbandingan meliputi ID, kandungan, tajuk, kategori dan jenis template sahaja. Ini bukan jaminan Restore sebenar.";
   }catch(Exception ex){report="Simulasi gagal. Struktur sandaran belum dapat disahkan.";}
   final String result=report;
   runOnUiThread(()->{
    if(isFinishing()||isDestroyed())return;
    progress.dismiss();
    LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(22),dp(12),dp(22),dp(12));
    java.util.ArrayList<String> tiles=new java.util.ArrayList<>();
    java.util.LinkedHashMap<String,java.util.ArrayList<String>> groups=new java.util.LinkedHashMap<>();
    LinearLayout warnings=new LinearLayout(this);warnings.setOrientation(1);
    for(String line:result.split("\n")){
     if(line.trim().isEmpty()||line.equals("Perbandingan Nota dan Maktabah (rekod aktif)")||line.equals("Pemeriksaan struktur backup"))continue;
     if(line.matches("^(Baharu dalam backup|Tiada dalam backup|Berbeza|Sepadan|Nota|Maktabah|Kumpulan MyNote|Perhatian): [0-9]+$")){
      tiles.add(line.replace("Kumpulan MyNote:","MyNote:").replace("Baharu dalam backup:","Baharu:").replace("Tiada dalam backup:","Tiada:"));continue;
     }
     if(line.startsWith("• ")&&line.contains(": Petikan ")){
      int split=line.indexOf(": Petikan ");
      String group=line.substring(2,split);
      if(!groups.containsKey(group))groups.put(group,new java.util.ArrayList<>());
      groups.get(group).add(line.substring(split+2));continue;
     }
     TextView detail=text(line,13);detail.setPadding(0,dp(6),0,dp(6));detail.setTextColor(line.startsWith("•")?0xff94691f:0xff566a70);warnings.addView(detail);
    }
    for(int i=0;i<tiles.size();i+=2){
     if(i==0||i==4){TextView section=text(i==0?"Perbandingan rekod aktif":"Struktur backup",13);section.setTextColor(0xff566a70);section.setPadding(dp(3),dp(6),dp(3),dp(3));content.addView(section);}
     LinearLayout row=new LinearLayout(this);row.setOrientation(0);content.addView(row);
     for(int j=i;j<Math.min(i+2,tiles.size());j++){
      String label=tiles.get(j);TextView tile=text(label,14);
      tile.setTextColor(label.startsWith("Perhatian:")&&!label.endsWith(": 0")?0xff94691f:0xff19694f);
      tile.setPadding(dp(10),dp(12),dp(10),dp(12));tile.setBackground(rounded(0xffeaf2ed,0xffdbe9de,8));
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);lp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(tile,lp);
     }
    }
    for(java.util.Map.Entry<String,java.util.ArrayList<String>> group:groups.entrySet()){
     LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(12),dp(8),dp(12),dp(8));box.setBackground(rounded(0xfffafbf7,0xffdbe9de,8));
     LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(8),0,0);content.addView(box,lp);
     TextView heading=text(group.getKey()+" · "+group.getValue().size()+" amaran",14);heading.setTypeface(null,android.graphics.Typeface.BOLD);heading.setTextColor(0xff94691f);box.addView(heading);
     java.util.ArrayList<String> missingSources=new java.util.ArrayList<>();
     for(String item:group.getValue()){
      if(item.matches("Petikan [0-9]+: amaran pautan sumber tidak tersedia \\(petikan dikekalkan\\)")){
       missingSources.add(item.substring(8,item.indexOf(':')));continue;
      }
      TextView detail=text(item,13);detail.setTextColor(0xff94691f);detail.setPadding(0,dp(6),0,dp(4));box.addView(detail);
     }
     if(!missingSources.isEmpty()){
      TextView items=text("Petikan "+android.text.TextUtils.join(", ",missingSources),14);items.setTextColor(0xff94691f);items.setPadding(0,dp(6),0,dp(4));box.addView(items);
      TextView note=text("Pautan sumber tidak tersedia. Petikan dikekalkan.",12);note.setTextColor(0xff566a70);box.addView(note);
     }
    }
    content.addView(warnings);
    TextView safe=text("Tiada Restore dilakukan. Tiada data diubah.",13);safe.setTextColor(0xff19694f);safe.setPadding(0,dp(12),0,0);content.addView(safe);
    ScrollView scroll=new ScrollView(this);scroll.addView(content);
    AlertDialog preview=new AlertDialog.Builder(this).setTitle("Restore Preview").setView(scroll).setPositiveButton("Tutup",null).create();
    preview.show();
    if(preview.getWindow()!=null)preview.getWindow().setLayout(Math.min(dp(600),getResources().getDisplayMetrics().widthPixels-dp(32)),-2);
   });
  }).start();
 }
 // JSON does not retain Java's Integer/Long distinction for small timestamps (including zero).
 static boolean backupLongKey(String key){
  return key.startsWith("pinned_at_")||key.startsWith("created_")||
    key.startsWith("updated_")||key.startsWith("viewed_")||
    key.startsWith("trashed_at_")||key.startsWith("smart_collection_created_")||
    key.startsWith("auto_history_at_");
 }
 static void validateBackupReaderSetting(String key,Object value) throws java.io.IOException {
    if(key.equals("screen_on_timer_index")&&(!(value instanceof Number)||((Number)value).doubleValue()%1!=0||((Number)value).doubleValue()<0||((Number)value).doubleValue()>6))throw new java.io.IOException("Tetapan tempoh skrin tidak sah");
    // Font levels are integer preferences; reject malformed backups before clearing local data.
    if((key.equals("reader_font_level")||key.equals("editor_font_level"))&&
       (!(value instanceof Number)||((Number)value).doubleValue()%1!=0||
        ((Number)value).doubleValue()<0||((Number)value).doubleValue()>3))
     throw new java.io.IOException("Saiz font dalam sandaran tidak sah; data sedia ada tidak diubah");
    if((key.equals("reader_two_columns")||key.equals("reader_wide_spacing")||
        key.equals("reader_clean_mode")||key.equals("reader_swipe_mode"))&&!(value instanceof Boolean))
     throw new java.io.IOException("Tetapan bacaan dalam sandaran tidak sah: "+key+"; data sedia ada tidak diubah");
    if(key.equals("reader_spacing_mode")&&(!(value instanceof Number)||((Number)value).doubleValue()%1!=0||((Number)value).doubleValue()<0||((Number)value).doubleValue()>2))
     throw new java.io.IOException("Tetapan jarak baris tidak sah (reader_spacing_mode); data sedia ada tidak diubah");
 }
 java.io.File createPreRestoreRecovery(java.util.Map<String,?> snapshot) throws Exception {
  if(!prefs.edit().commit())throw new java.io.IOException("Gagal menyimpan data semasa");
  org.json.JSONObject values=new org.json.JSONObject();
  for(java.util.Map.Entry<String,?> e:snapshot.entrySet()){
   Object v=e.getValue();
   if(!(v instanceof String||v instanceof Boolean||v instanceof Number))throw new java.io.IOException("Jenis data Recovery tidak disokong");
   values.put(e.getKey(),v);
  }
  if(values.length()==0)throw new java.io.IOException("Data semasa kosong");
  String digest=backupDigest(values);
  java.io.File dir=new java.io.File(getFilesDir(),"recovery");
  if(!dir.isDirectory()&&!dir.mkdirs())throw new java.io.IOException("Folder Recovery gagal diwujudkan");
  String name="DinNote-recovery-"+System.currentTimeMillis()+"-"+java.util.UUID.randomUUID()+".json";
  java.io.File target=new java.io.File(dir,name),temp=new java.io.File(dir,name+".tmp");
  boolean done=false;
  try{
   java.security.MessageDigest expected=java.security.MessageDigest.getInstance("SHA-256");
   try(java.io.FileOutputStream file=new java.io.FileOutputStream(temp);
       java.security.DigestOutputStream output=new java.security.DigestOutputStream(file,expected);
       java.io.Writer writer=new java.io.BufferedWriter(new java.io.OutputStreamWriter(output,java.nio.charset.StandardCharsets.UTF_8))){
    writer.write("{\"format\":\"DinNote-backup-v1\",\"storage\":\"SharedPreferences\",\"app_package\":");
    writer.write(org.json.JSONObject.quote(getPackageName()));
    writer.write(",\"exported_at\":"+System.currentTimeMillis()+",\"data_sha256\":");
    writer.write(org.json.JSONObject.quote(digest));writer.write(",\"data\":{");
    java.util.Iterator<String> keys=values.keys();boolean first=true;
    while(keys.hasNext()){
     String key=keys.next();if(!first)writer.write(",");first=false;
     writer.write(org.json.JSONObject.quote(key));writer.write(":");writer.write(backupJsonValue(values.get(key)));
    }
    writer.write("}}");writer.flush();file.getFD().sync();
   }
   if(temp.length()==0||temp.length()>BACKUP_MAX_BYTES)throw new java.io.IOException("Saiz fail Recovery tidak sah");
   java.security.MessageDigest actual=java.security.MessageDigest.getInstance("SHA-256");
   try(java.io.InputStream in=new java.io.FileInputStream(temp)){
    byte[] chunk=new byte[8192];int n;while((n=in.read(chunk))!=-1)actual.update(chunk,0,n);
   }
   if(!java.security.MessageDigest.isEqual(expected.digest(),actual.digest()))throw new java.io.IOException("Checksum Recovery tidak sepadan");
   if(target.exists()||!temp.renameTo(target))throw new java.io.IOException("Gagal memuktamadkan fail Recovery");
   done=true;return target;
  }finally{if(!done)temp.delete();}
 }
 // Recovery Center uses the same checksum verification and restore confirmation as external backups.
 void showRecoveryCenter(){
  java.io.File dir=new java.io.File(getFilesDir(),"recovery");
  java.io.File[] files=dir.listFiles(f->f.isFile()&&f.getName().matches("DinNote-recovery-[0-9]+-[0-9a-fA-F-]+\\.json"));
  if(files==null||files.length==0){
   new AlertDialog.Builder(this).setTitle("Recovery Center").setMessage("Tiada sandaran kecemasan tersedia dalam storan dalaman.").setPositiveButton("Tutup",null).show();return;
  }
  java.util.Arrays.sort(files,(a,b)->Long.compare(b.lastModified(),a.lastModified()));
  String[] labels=new String[files.length];
  java.text.SimpleDateFormat date=new java.text.SimpleDateFormat("dd/MM/yyyy · HH:mm:ss",java.util.Locale.getDefault());
  for(int i=0;i<files.length;i++)labels[i]=date.format(new java.util.Date(files[i].lastModified()))+" · "+String.format(java.util.Locale.US,"%.2f MB",files[i].length()/1000000.0);
  new AlertDialog.Builder(this).setTitle("Recovery Center · "+files.length+" sandaran")
   .setItems(labels,(d,i)->{
    java.io.File file=files[i];
    if(!file.isFile()){Toast.makeText(this,"Fail Recovery tidak tersedia",Toast.LENGTH_LONG).show();return;}
    android.net.Uri uri=android.net.Uri.fromFile(file);
    new AlertDialog.Builder(this).setTitle(labels[i]).setMessage("Sandaran kecemasan dalaman. Periksa dahulu atau pulihkan melalui pengesahan Restore biasa. Data semasa akan disandarkan semula sebelum pemulihan.")
     .setNeutralButton("Periksa",(a,b)->previewRestoreBackup(uri,true))
     .setNegativeButton("Batal",null).setPositiveButton("Pulihkan",(a,b)->previewRestoreBackup(uri,false)).show();
   }).setPositiveButton("Tutup",null).show();
 }
 static Object restoredPreferenceValue(String key,Object value){
  if(backupLongKey(key))return ((Number)value).longValue();
  if("board_split_ratio".equals(key)&&value instanceof Number)return ((Number)value).floatValue();
  if(value instanceof String||value instanceof Boolean||value instanceof Integer||value instanceof Long)return value;
  if(value instanceof Number)return ((Number)value).floatValue();
  throw new IllegalArgumentException("Jenis nilai tidak disokong");
 }
 void writeVerifiedPreferences(java.util.Map<String,?> snapshot) throws java.io.IOException {
  android.content.SharedPreferences.Editor tx=prefs.edit().clear();
  for(java.util.Map.Entry<String,?> entry:snapshot.entrySet()){
   String key=entry.getKey();Object value=entry.getValue();
   if(value instanceof String)tx.putString(key,(String)value);
   else if(value instanceof Boolean)tx.putBoolean(key,(Boolean)value);
   else if(value instanceof Integer)tx.putInt(key,(Integer)value);
   else if(value instanceof Long)tx.putLong(key,(Long)value);
   else if(value instanceof Float)tx.putFloat(key,(Float)value);
   else throw new java.io.IOException("Jenis data tidak disokong ("+key+")");
  }
  if(!tx.commit())throw new java.io.IOException("Gagal menyimpan data");
  if(!snapshot.equals(prefs.getAll()))throw new java.io.IOException("Data selepas simpan tidak sepadan dengan rekod yang dijangka");
 }
 void resetAfterRestore(){
  readerScroll=null;readerDetector=null;editor=null;titleEditor=null;saveIndicator=null;categoryPicker=null;
  selected=null;items=null;sectionOpen=false;
 }
 // Persistent restore journal. An unfinished transaction always rolls back on startup,
 // before migrations, demo installation or PIN checks can touch the preference store.
 java.io.File restoreJournal(){return new java.io.File(new java.io.File(getFilesDir(),"recovery"),"restore-pending.json");}
 void syncRecoveryDirectory(java.io.File dir) throws Exception {
  // O_DIRECTORY is not exposed by the public Android SDK. This is an app-private directory.
  if(dir==null||!dir.isDirectory())throw new java.io.IOException("Folder Recovery tidak sah");
  java.io.FileDescriptor fd=android.system.Os.open(dir.getAbsolutePath(),android.system.OsConstants.O_RDONLY,0);
  try{android.system.Os.fsync(fd);}finally{android.system.Os.close(fd);}
 }
 byte[] readRecoveryBytes(java.io.File file,int limit) throws java.io.IOException {
  if(!file.isFile()||file.length()<=0||file.length()>limit)throw new java.io.IOException("Saiz fail Recovery tidak sah");
  try(java.io.InputStream in=new java.io.FileInputStream(file);java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream()){
   byte[] chunk=new byte[8192];int n;while((n=in.read(chunk))!=-1){if((long)out.size()+n>limit)throw new java.io.IOException("Fail Recovery terlalu besar");out.write(chunk,0,n);}return out.toByteArray();
  }
 }
 String recoveryFileHash(byte[] bytes) throws Exception {
  byte[] digest=java.security.MessageDigest.getInstance("SHA-256").digest(bytes);
  StringBuilder hex=new StringBuilder();for(byte b:digest)hex.append(String.format(java.util.Locale.ROOT,"%02x",b&255));return hex.toString();
 }
 java.util.Map<String,Object> decodeJournalSnapshot(org.json.JSONObject journal) throws Exception {
  if(!"DinNote-restore-journal-v1".equals(journal.optString("format")))throw new java.io.IOException("Format penanda Restore tidak sah");
  String name=journal.getString("recovery");
  if(!name.matches("DinNote-recovery-[0-9]+-[0-9a-fA-F-]+\\.json"))throw new java.io.IOException("Nama fail Recovery tidak sah");
  byte[] bytes=readRecoveryBytes(new java.io.File(restoreJournal().getParentFile(),name),BACKUP_MAX_BYTES);
  if(!recoveryFileHash(bytes).equals(journal.getString("file_sha256")))throw new java.io.IOException("Checksum fail Recovery tidak sepadan");
  org.json.JSONObject backup=new org.json.JSONObject(new String(bytes,java.nio.charset.StandardCharsets.UTF_8));
  if(!"DinNote-backup-v1".equals(backup.optString("format"))||!getPackageName().equals(backup.optString("app_package")))throw new java.io.IOException("Identiti fail Recovery tidak sah");
  org.json.JSONObject values=backup.getJSONObject("data"),types=journal.getJSONObject("numeric_types");
  if(values.length()==0||!backupDigest(values).equalsIgnoreCase(backup.getString("data_sha256")))throw new java.io.IOException("Integriti data Recovery gagal");
  java.util.Map<String,Object> snapshot=new java.util.HashMap<>();
  java.util.Iterator<String> keys=values.keys();
  int numericCount=0;
  while(keys.hasNext()){
   String key=keys.next();Object value=values.get(key);
   if(value instanceof Number){
    numericCount++;
    String type=types.getString(key);
    if("I".equals(type)){
     if(!(value instanceof Integer))throw new java.io.IOException("Jenis Integer Recovery tidak sah");
    }else if("L".equals(type)){
     if(!(value instanceof Integer||value instanceof Long))throw new java.io.IOException("Jenis Long Recovery tidak sah");
     value=((Number)value).longValue();
    }else if("F".equals(type)){
     float f=((Number)value).floatValue();
     if(Float.isNaN(f)||Float.isInfinite(f))throw new java.io.IOException("Jenis Float Recovery tidak sah");
     value=f;
    }else throw new java.io.IOException("Jenis angka Recovery tidak sah");
   }else if(!(value instanceof String||value instanceof Boolean))throw new java.io.IOException("Jenis data Recovery tidak sah");
   snapshot.put(key,value);
  }
  if(numericCount!=types.length())throw new java.io.IOException("Metadata jenis data Recovery tidak sepadan");
  return snapshot;
 }
 void beginRestoreJournal(java.io.File recovery,java.util.Map<String,?> original) throws Exception {
  java.io.File marker=restoreJournal(),dir=marker.getParentFile();
  if(marker.exists())throw new java.io.IOException("Transaksi Restore terdahulu belum selesai");
  org.json.JSONObject types=new org.json.JSONObject();
  for(java.util.Map.Entry<String,?> e:original.entrySet()){
   Object v=e.getValue();
   if(v instanceof Integer)types.put(e.getKey(),"I");
   else if(v instanceof Long)types.put(e.getKey(),"L");
   else if(v instanceof Float)types.put(e.getKey(),"F");
   else if(!(v instanceof String||v instanceof Boolean))throw new java.io.IOException("Jenis data asal tidak disokong");
  }
  org.json.JSONObject journal=new org.json.JSONObject();
  journal.put("format","DinNote-restore-journal-v1");
  journal.put("recovery",recovery.getName());
  journal.put("file_sha256",recoveryFileHash(readRecoveryBytes(recovery,BACKUP_MAX_BYTES)));
  journal.put("numeric_types",types);
  // Prove the on-disk rollback snapshot reconstructs the exact typed original before replacing anything.
  if(!original.equals(decodeJournalSnapshot(journal)))throw new java.io.IOException("Data Recovery tidak sepadan dengan data asal");
  byte[] bytes=journal.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
  java.io.File temp=new java.io.File(dir,"restore-pending.tmp");
  try{
   try(java.io.FileOutputStream out=new java.io.FileOutputStream(temp)){out.write(bytes);out.flush();out.getFD().sync();}
   if(marker.exists()||!temp.renameTo(marker))throw new java.io.IOException("Penanda Restore gagal disimpan");
   syncRecoveryDirectory(dir);
   // Also persist the directory entry when the recovery folder was newly created.
   syncRecoveryDirectory(getFilesDir());
  }finally{if(temp.exists())temp.delete();}
 }
 void clearRestoreJournal() throws Exception {
  java.io.File marker=restoreJournal();
  if(marker.exists()&&!marker.delete())throw new java.io.IOException("Penanda Restore gagal ditutup");
  if(marker.getParentFile().isDirectory())syncRecoveryDirectory(marker.getParentFile());
 }
 void showInterruptedRestoreLock(){
  resetAfterRestore();tafsirPageActive=false;
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(24),dp(36),dp(24),dp(24));panel.setBackgroundColor(0xfffafbf7);
  root=panel;setContentView(panel);
  TextView title=text("DinNote · Crash Recovery",22);title.setTextColor(0xff176b47);panel.addView(title);
  TextView message=text("Pemulihan transaksi terdahulu belum dapat disahkan. Nota tidak dibuka bagi mengelakkan perubahan tambahan. Jangan uninstall atau padam data aplikasi. Simpan fail backup asal.",15);message.setPadding(0,dp(16),0,dp(16));panel.addView(message);
  Button retry=new Button(this);retry.setText("Cuba semula");panel.addView(retry);retry.setOnClickListener(v->recreate());
  Button exit=new Button(this);exit.setText("Keluar");panel.addView(exit);exit.setOnClickListener(v->finish());
 }
 boolean recoverInterruptedRestore(){
  java.io.File marker=restoreJournal();
  if(!marker.exists())return true;
  try{
   org.json.JSONObject journal=new org.json.JSONObject(new String(readRecoveryBytes(marker,BACKUP_MAX_BYTES),java.nio.charset.StandardCharsets.UTF_8));
   java.util.Map<String,Object> original=decodeJournalSnapshot(journal);
   writeVerifiedPreferences(original);
   clearRestoreJournal();
   Toast.makeText(this,"Crash Recovery: data asal dikembalikan dan disahkan",Toast.LENGTH_LONG).show();
   return true;
  }catch(Exception failure){
   android.util.Log.e("DinNote","Interrupted restore recovery failed",failure);
   showInterruptedRestoreLock();return false;
  }
 }
 void restoreBackup(android.net.Uri uri,String verifiedDigest){
  if(restoreJournal().exists()){showInterruptedRestoreLock();return;}
  java.util.Map<String,?> original=null;
  java.io.File recovery=null;
  boolean writeStarted=false;
  try{
   java.io.ByteArrayOutputStream buffer=new java.io.ByteArrayOutputStream();
   try(java.io.InputStream in=getContentResolver().openInputStream(uri)){
    if(in==null)throw new java.io.IOException("Fail tidak dapat dibaca");
    byte[] chunk=new byte[8192];int n;int total=0;
    while((n=in.read(chunk))!=-1){total+=n;if(total>BACKUP_MAX_BYTES)throw new java.io.IOException("Fail melebihi had 200 MB");buffer.write(chunk,0,n);}
   }
   org.json.JSONObject backup=new org.json.JSONObject(new String(buffer.toByteArray(),java.nio.charset.StandardCharsets.UTF_8));
   if(!"DinNote-backup-v1".equals(backup.optString("format")))throw new java.io.IOException("Format sandaran tidak sah");
   // Backups from a different installed application must not overwrite DinNote data.
   // Validate optional metadata types without rejecting older v1 backups.
   if(backup.has("app_package")&&!(backup.opt("app_package") instanceof String))
    throw new java.io.IOException("Identiti aplikasi dalam sandaran tidak sah");
   if(backup.has("storage")&&!(backup.opt("storage") instanceof String))
    throw new java.io.IOException("Maklumat storan dalam sandaran tidak sah");
   if(backup.has("exported_at")&&!(backup.opt("exported_at") instanceof Number))
    throw new java.io.IOException("Tarikh sandaran tidak sah");
   if(backup.has("exported_at")){
    double exportedAt=((Number)backup.opt("exported_at")).doubleValue();
    if(Double.isNaN(exportedAt)||Double.isInfinite(exportedAt)||exportedAt<0)
     throw new java.io.IOException("Tarikh sandaran tidak sah");
   }
   String backupPackage=backup.optString("app_package","");
   if(!backupPackage.isEmpty()&&!getPackageName().equals(backupPackage))
    throw new java.io.IOException("Sandaran daripada aplikasi lain; data sedia ada tidak diubah");
   org.json.JSONObject values=backup.getJSONObject("data");
   if(backup.has("data_sha256")&&!backupDigest(values).equalsIgnoreCase(backup.getString("data_sha256")))
    throw new java.io.IOException("Integriti fail sandaran gagal; data sedia ada tidak diubah");
   if(!backupDigest(values).equals(verifiedDigest))throw new java.io.IOException("Fail berubah selepas pemeriksaan; pilih semula fail");
   if(values.length()==0)throw new java.io.IOException("Sandaran kosong; data sedia ada tidak diubah");
   if(values.length()>100000)throw new java.io.IOException("Terlalu banyak rekod sandaran; data sedia ada tidak diubah");
   // Reject unrelated JSON before clearing the existing DinNote preferences.
   boolean recognized=false;
   java.util.Iterator<String> backupKeys=values.keys();
   while(backupKeys.hasNext()){
    String key=backupKeys.next();
    if(key.equals("categories_n")||key.equals("categories_m")||
      key.startsWith("n_")||key.startsWith("m_")||
      key.startsWith("title_n_")||key.startsWith("title_m_")){
     recognized=true;break;
    }
   }
   if(!recognized)throw new java.io.IOException("Fail tidak mengandungi data DinNote; data sedia ada tidak diubah");
   java.util.Iterator<String> validationKeys=values.keys();
   while(validationKeys.hasNext()){
    String key=validationKeys.next();
    Object value=values.get(key);
    if(key==null||key.trim().isEmpty()||value==null||value==org.json.JSONObject.NULL||
      !(value instanceof String||value instanceof Boolean||value instanceof Number))
     throw new java.io.IOException("Kandungan sandaran tidak disokong; data sedia ada tidak diubah");
    // Notes, titles, and category labels must remain text to avoid crashes after restore.
    if((key.startsWith("n_")||key.startsWith("m_")||
        key.startsWith("title_n_")||key.startsWith("title_m_")||
        key.startsWith("cat_n_")||key.startsWith("cat_m_")||
        key.equals("categories_n")||key.equals("categories_m"))&&!(value instanceof String))
     throw new java.io.IOException("Jenis data nota atau kategori tidak sah; data sedia ada tidak diubah");
    validateBackupReaderSetting(key,value);
    // Validate types of known settings to prevent runtime ClassCastException after restore.
    if(backupLongKey(key)&&(!(value instanceof Integer||value instanceof Long)||((Number)value).longValue()<0))
     throw new java.io.IOException("Tarikh nota dalam sandaran tidak sah ("+key+"); data sedia ada tidak diubah");
    // pinned_at_ is a timestamp, not the boolean pinned_ flag.
    if(((key.startsWith("pinned_")&&!key.startsWith("pinned_at_"))||key.startsWith("deleted_"))&&!(value instanceof Boolean))
     throw new java.io.IOException("Status nota dalam sandaran tidak sah ("+key+"); data sedia ada tidak diubah");
    if((key.startsWith("book_author_")||key.startsWith("book_edition_")||key.startsWith("book_reference_")||key.startsWith("book_tags_")||key.startsWith("named_stops_")||key.startsWith("footnotes_")||key.startsWith("quote_"))&&!(value instanceof String))throw new java.io.IOException("Metadata Maktabah tidak sah");
    if(key.equals("book_manual_order")&&!(value instanceof Boolean))throw new java.io.IOException("Susunan kitab tidak sah");
    if((key.startsWith("book_rank_")||key.startsWith("reading_filter_")||key.equals("auto_read_speed"))&&(!(value instanceof Number)||((Number)value).doubleValue()%1!=0||((Number)value).doubleValue()<0||((Number)value).doubleValue()>Integer.MAX_VALUE))throw new java.io.IOException("Tetapan Maktabah tidak sah");
    // Validate all numeric values before creating the destructive restore transaction.
    if(value instanceof Number&&!(value instanceof Integer)&&!(value instanceof Long)){
     double number=((Number)value).doubleValue();
     if(Double.isNaN(number)||Double.isInfinite(number)||number>Float.MAX_VALUE||number< -Float.MAX_VALUE)
      throw new java.io.IOException("Nombor sandaran di luar julat; data sedia ada tidak diubah");
    }
   }
   if(editor!=null)throw new java.io.IOException("Tutup editor sebelum Restore");
   java.util.Map<String,Object> expected=new java.util.HashMap<>();
   java.util.Iterator<String> keys=values.keys();
   while(keys.hasNext()){
    String key=keys.next();expected.put(key,restoredPreferenceValue(key,values.get(key)));
   }
   original=new java.util.HashMap<>(prefs.getAll());
   try{recovery=createPreRestoreRecovery(original);}catch(Exception failure){throw new java.io.IOException("Backup kecemasan gagal. Restore dibatalkan: "+failure.getMessage(),failure);}
   if(!original.equals(prefs.getAll()))throw new java.io.IOException("Data semasa berubah semasa sandaran. Cuba semula.");
   writeStarted=true;
   beginRestoreJournal(recovery,original);
   writeVerifiedPreferences(expected);
   // Existing content warnings are informational; never discard a restored snapshot for a missing link or draft.
   String health=DataHealthCheck.inspect(prefs.getAll());
   int footer=health.lastIndexOf("\nPemeriksaan ini turut");
   final String report=(footer>=0?health.substring(0,footer):health);
   resetAfterRestore();
   home();
   if(!prefs.edit().commit())throw new java.io.IOException("Gagal memuktamadkan data selepas Restore");
   clearRestoreJournal();
   writeStarted=false;
   String summary=report.split("\n\n",2)[0];
   new AlertDialog.Builder(this).setTitle("Data DinNote berjaya dipulihkan")
    .setMessage("✓ Data selepas Restore sepadan dengan rekod yang dijangka.\n✓ Sandaran kecemasan disahkan.\n✓ Transaksi Restore selesai.\n\n"+summary+"\n\nSandaran boleh diakses dalam Tetapan › Recovery Center.")
    .setNeutralButton("Laporan",(d,w)->showPostRestoreReport(report))
    .setPositiveButton("Tutup",null).show();
  }catch(Exception e){
   String reason=e.getMessage()==null?e.getClass().getSimpleName():e.getMessage();
   String result="Pemeriksaan gagal sebelum pemulihan. Data sedia ada tidak diubah.";
   if(writeStarted&&original!=null){
    try{
     writeVerifiedPreferences(original);
     clearRestoreJournal();
     result="Auto Rollback berjaya. Data asal telah dikembalikan dan disahkan.";
     resetAfterRestore();
     try{home();}catch(Exception uiFailure){showDataSafeRecovery(uiFailure);}
    }catch(Exception rollbackFailure){
     android.util.Log.e("DinNote","Restore rollback failed",rollbackFailure);
     result="Auto Rollback tidak dapat disahkan. Jangan padam data aplikasi. Gunakan sandaran kecemasan dalam Recovery Center.";
     showInterruptedRestoreLock();
     new AlertDialog.Builder(this).setTitle("Crash Recovery").setMessage(result+"\n\nJangan padam fail backup asal.").setPositiveButton("Faham",null).show();return;
    }
   }else if(recovery!=null&&original!=null&&!original.equals(prefs.getAll())){
    result="Data semasa berubah sebelum pemulihan. Tiada transaksi Restore dijalankan.";
   }
   new AlertDialog.Builder(this).setTitle("Restore DinNote gagal")
    .setMessage("Punca: "+reason+"\n\n"+result+(recovery==null?"":"\n\nFail Recovery: "+recovery.getName())+"\n\nJangan padam fail backup asal.")
    .setNeutralButton("Recovery Center",(d,w)->showRecoveryCenter())
    .setPositiveButton("Faham",null).show();
  }
 }
 @Override public void onConfigurationChanged(android.content.res.Configuration newConfig){
  super.onConfigurationChanged(newConfig);
  if(tafsirPageActive&&root!=null&&"tafsir_reading".equals(root.getTag()))return;
  // Rebuild only the home dashboard on Fold6 fold/unfold; retain active editor and reader.
  if(root!=null && root.findViewWithTag("dinnote_home")!=null){
   // Preserve proportional home scroll position when the Fold6 changes width.
   ScrollView oldScroll=null;
   for(int i=0;i<root.getChildCount();i++)if(root.getChildAt(i) instanceof ScrollView){oldScroll=(ScrollView)root.getChildAt(i);break;}
   float scrollFraction=0f;
   if(oldScroll!=null && oldScroll.getChildCount()>0){
    int oldRange=Math.max(1,oldScroll.getChildAt(0).getHeight()-oldScroll.getHeight());
    scrollFraction=Math.min(1f,Math.max(0f,(float)oldScroll.getScrollY()/oldRange));
   }
   final float restoreFraction=scrollFraction;
   home();
   for(int i=0;i<root.getChildCount();i++)if(root.getChildAt(i) instanceof ScrollView){
    final ScrollView newScroll=(ScrollView)root.getChildAt(i);
    newScroll.post(()->{
     if(!isFinishing()&&!isDestroyed()&&newScroll.getParent()!=null&&newScroll.getChildCount()>0){
      int range=Math.max(0,newScroll.getChildAt(0).getHeight()-newScroll.getHeight());
      newScroll.scrollTo(0,Math.round(restoreFraction*range));
     }
    });
    break;
   }
   return;
  }
  if(editor!=null){
   if(homeWindowWidthDp()<600)closeStudyReference();
   // Keep the active editor and unsaved typing intact across fold/unfold.
   // Reflow text using Android's new width without recreating the editor.
   final EditText activeEditor=editor;
   final int selectionStart=activeEditor.getSelectionStart();
   final int selectionEnd=activeEditor.getSelectionEnd();
   activeEditor.requestLayout();
   activeEditor.invalidate();
   if(titleEditor!=null){titleEditor.requestLayout();titleEditor.invalidate();}
   activeEditor.post(()->{
    // Do not steal focus or move the cursor if the user has resumed typing.
    if(editor==activeEditor&&activeEditor.getParent()!=null&&activeEditor.hasFocus()
      &&activeEditor.getSelectionStart()==selectionStart&&activeEditor.getSelectionEnd()==selectionEnd){
     int length=activeEditor.length();
     if(selectionStart>=0&&selectionEnd>=0)activeEditor.setSelection(Math.min(selectionStart,length),Math.min(selectionEnd,length));
    }
   });
   return;
  }
  if(sectionOpen&&selected==null){
   if(listScroll!=null){
    int y=listScroll.getScrollY();
    android.view.View listContent=listScroll.getChildAt(0);
    int extent=Math.max(1,(listContent==null?0:listContent.getHeight())-listScroll.getHeight());
    float fraction=Math.min(1f,Math.max(0f,(float)y/extent));
    if(maktabah)savedBooksScroll=y;else savedNotesScroll=y;
    final boolean currentSection=maktabah;
    root.post(()->{
     if(editor!=null||selected!=null||!sectionOpen||maktabah!=currentSection)return;
     notesPage();
     ScrollView target=listScroll;
     if(target!=null)target.post(()->{
      android.view.View targetContent=target.getChildAt(0);
      int max=Math.max(0,(targetContent==null?0:targetContent.getHeight())-target.getHeight());
      int restored=Math.round(fraction*max);
      target.scrollTo(0,restored);
      if(maktabah)savedBooksScroll=restored;else savedNotesScroll=restored;
     });
    });
   }else root.post(()->{if(editor==null&&selected==null&&sectionOpen)notesPage();});
   return;
  }
  if(root!=null&&"hafazan_reader".equals(root.getTag()))return;
  if(selected!=null&&!prefs.contains(selected)){
   selected=null;readerScroll=null;
   root.post(()->{if(!isFinishing()&&!isDestroyed()&&editor==null){if(sectionOpen)notesPage();else home();}});
   return;
  }
  if(selected!=null&&prefs.contains(selected)){
   String key=selected;
   saveReaderPosition(key);
   root.post(()->{if(!isFinishing()&&!isDestroyed()&&editor==null&&key.equals(selected)&&prefs.contains(key))read(key);});
  }
 }
 // Durable checkpoint when Android backgrounds the editor; protects recent autosaved text
 // if the process is later killed before asynchronous preference writes finish.
 void saveReaderPosition(String key){
  if(readerScroll==null||key==null||readerScroll.getChildCount()==0)return;
  int max=Math.max(0,readerScroll.getChildAt(0).getHeight()-readerScroll.getHeight());
  int y=Math.max(0,Math.min(max,readerScroll.getScrollY()));
  int permille=max==0?0:Math.max(0,Math.min(1000,Math.round(y*1000f/max)));
  prefs.edit().putInt("reading_scroll_"+key,y).putInt("reading_progress_permille_"+key,permille).apply();
 }
 private final String[] screenTimerLabels={"Ikut tetapan telefon","5 minit","10 minit","15 minit","30 minit","60 minit","Sentiasa hidup"};
 private final int[] screenTimerMinutes={0,5,10,15,30,60,-1};
 private final Handler screenTimerHandler=new Handler(Looper.getMainLooper());
 private final Runnable screenTimerEnd=()->getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
 private boolean screenTimerActive=false;
 private int screenTimerIndex(){Object v=prefs.getAll().get("screen_on_timer_index");return v instanceof Number?Math.max(0,Math.min(6,((Number)v).intValue())):3;}
 private void restartScreenTimer(){
  screenTimerHandler.removeCallbacks(screenTimerEnd);
  if(!screenTimerActive||prefs==null)return;
  int minutes=screenTimerMinutes[screenTimerIndex()];
  if(minutes==0){screenTimerEnd.run();return;}
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  if(minutes>0)screenTimerHandler.postDelayed(screenTimerEnd,minutes*60000L);
 }
 @Override protected void onResume(){super.onResume();screenTimerActive=true;restartScreenTimer();}
 @Override public void onUserInteraction(){super.onUserInteraction();restartScreenTimer();}
 @Override protected void onPause(){
  screenTimerActive=false;screenTimerHandler.removeCallbacks(screenTimerEnd);screenTimerEnd.run();
  if(editor==null&&selected!=null)saveReaderPosition(selected);
  if(editor!=null){
   save();
   if(!prefs.edit().commit()){
    android.util.Log.e("DinNote","Failed to flush editor data on pause");
    if(saveIndicator!=null)saveIndicator.setText("⚠ Simpan gagal");
   }
  }
  super.onPause();
 }
 @Override protected void onRestart(){
  super.onRestart();
  // Clipboard and other temporary system activities can stop this Activity.
  // Preserve the live screen; a fresh Activity still opens Home in onCreate.
 }
 @Override protected void onStop(){
  // Checkpoint the latest editor text before flushing when Android backgrounds the app.
  if(editor!=null){
   save();
   if(!prefs.edit().commit()){
    android.util.Log.e("DinNote","Failed to flush editor data on stop");
    if(saveIndicator!=null)saveIndicator.setText("⚠ Simpan gagal");
   }
  }else if(selected!=null){
   saveReaderPosition(selected);
  }
  super.onStop();
 }
 @Override public boolean onKeyDown(int keyCode,android.view.KeyEvent event){
  if(editor==null&&selected!=null&&readerScroll!=null&&readerScroll.isAttachedToWindow()&&prefs.getBoolean("reader_clean_mode",false)&&(keyCode==KeyEvent.KEYCODE_VOLUME_UP||keyCode==KeyEvent.KEYCODE_VOLUME_DOWN)){
   readerScroll.smoothScrollBy(0,(keyCode==KeyEvent.KEYCODE_VOLUME_DOWN?1:-1)*Math.max(dp(80),readerScroll.getHeight()*2/3));
   return true;
  }
  return super.onKeyDown(keyCode,event);
 }
 public void onBackPressed(){if(vocabularyScope!=null){vocabularyClearSelection();return;}if(root!=null&&"smart_collection_page".equals(root.getTag())){showCollections();return;}if(root!=null&&"smart_collection_index".equals(root.getTag())){home();return;}if(tafsirPageActive){if(tafsirPageBack!=null)tafsirPageBack.run();else leaveTafsirPage();return;}if(root!=null&&"hafazan_reader".equals(root.getTag())&&selected!=null){resumeReading(selected);return;}if(root!=null&&"board_management".equals(root.getTag())){openSection(maktabah);return;}if(editor!=null){finishEditingSafely();}else if(selected!=null){returnFromReader();}else if(sectionOpen){home();}else super.onBackPressed();}
}
